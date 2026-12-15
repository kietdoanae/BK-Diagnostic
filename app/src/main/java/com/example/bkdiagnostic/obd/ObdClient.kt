package com.example.bkdiagnostic.obd

import com.example.bkdiagnostic.communication.CanFrame
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.onSubscription
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

/** Đường CAN tối thiểu mà [ObdClient] cần — tách khỏi USB để test JVM được. */
interface CanLink {
    val incoming: SharedFlow<CanFrame>
    suspend fun send(frame: CanFrame)
}

/** Ghi log TX/RX (vd vào UnifiedRawFrameStore để Raw Monitor thấy phiên OBD). */
interface ObdLogger {
    fun tx(frame: CanFrame, desc: String) {}
    fun rx(frame: CanFrame, desc: String) {}

    companion object { val NONE = object : ObdLogger {} }
}

/** Phản hồi của 1 ECU cho 1 request. [ecu] = CAN ID phản hồi (0x7E8..0x7EF). */
sealed class ObdReply {
    abstract val ecu: Int

    /** [data] bắt đầu bằng SID+0x40 (vd 0x41, 0x49…). */
    class Positive(override val ecu: Int, val data: ByteArray) : ObdReply()
    class Negative(override val ecu: Int, val sid: Int, val nrc: Int) : ObdReply()
}

/**
 * Client SAE J1979 / ISO 15765-4 trên CAN 11-bit.
 *
 *  • Request chức năng (functional) gửi tới 0x7DF — mọi ECU OBD trả lời.
 *  • Phản hồi trên 0x7E8..0x7EF; địa chỉ vật lý của ECU = ID phản hồi − 8.
 *  • Thông điệp dài (VIN, CALID, nhiều DTC) đến dạng First Frame → client gửi
 *    Flow Control tới địa chỉ vật lý của đúng ECU đó.
 *  • NRC 0x78 (response pending) → chờ thêm [Timing.pendingMs].
 *
 * Mỗi lúc chỉ 1 request (Mutex) — J1979 không cho phép chồng request.
 */
class ObdClient(
    private val link: CanLink,
    private val log: ObdLogger = ObdLogger.NONE,
    private val timing: Timing = Timing(),
) {
    data class Timing(
        /** Chờ phản hồi đầu tiên. J1979 P2 = 50 ms; cộng độ trễ USB/UART → 300 ms. */
        val firstResponseMs: Long = 300,
        /** Sau phản hồi hoàn chỉnh, chờ thêm để ECU khác kịp trả lời. */
        val settleMs: Long = 80,
        /** Chờ giữa các Consecutive Frame (ISO 15765-2 N_Cr = 1000 ms). */
        val consecutiveMs: Long = 1000,
        /** Sau NRC 0x78 (J1979 P2* = 5000 ms). */
        val pendingMs: Long = 5000,
    )

    companion object {
        const val FUNCTIONAL_ID = 0x7DF
        const val FIRST_RESPONSE_ID = 0x7E8
        const val LAST_RESPONSE_ID = 0x7EF
        const val NRC_RESPONSE_PENDING = 0x78

        fun isObdResponseId(id: Int) = id in FIRST_RESPONSE_ID..LAST_RESPONSE_ID
        fun physicalRequestId(responseId: Int) = responseId - 8
    }

    private val mutex = Mutex()

    /**
     * Gửi [payload] (SID + tham số, 1..7 byte) và gom phản hồi.
     * @param target 0x7DF (functional) hoặc 0x7E0..0x7E7 (physical, chỉ chờ target+8).
     * @return mỗi ECU tối đa 1 phản hồi cuối (Positive/Negative); rỗng = không ECU nào trả lời.
     */
    suspend fun request(payload: ByteArray, target: Int = FUNCTIONAL_ID, desc: String = ""): List<ObdReply> =
        mutex.withLock { doRequest(payload, target, desc) }

    private suspend fun doRequest(payload: ByteArray, target: Int, desc: String): List<ObdReply> = coroutineScope {
        val sid = payload[0].toInt() and 0xFF
        val physicalEcu = if (target == FUNCTIONAL_ID) null else target + 8

        val inbox = Channel<CanFrame>(Channel.UNLIMITED)
        val subscribed = CompletableDeferred<Unit>()
        val collector = launch {
            link.incoming
                .onSubscription { subscribed.complete(Unit) }
                .collect { f -> if (isObdResponseId(f.id)) inbox.trySend(f) }
        }
        subscribed.await()

        val receivers = HashMap<Int, IsoTp.Receiver>()
        val replies = LinkedHashMap<Int, ObdReply>()
        val pending = HashSet<Int>()

        try {
            val req = CanFrame(target, 8, IsoTp.singleFrame(payload))
            log.tx(req, desc.ifBlank { "OBD request ${hex(payload)}" })
            link.send(req)

            var deadline = now() + timing.firstResponseMs
            while (true) {
                val remaining = deadline - now()
                if (remaining <= 0) break
                val frame = withTimeoutOrNull(remaining) { inbox.receive() } ?: break
                if (physicalEcu != null && frame.id != physicalEcu) continue
                val rx = receivers.getOrPut(frame.id) { IsoTp.Receiver() }

                when (val ev = rx.feed(frame.effectiveData())) {
                    is IsoTp.Event.NeedFlowControl -> {
                        log.rx(frame, "ISO-TP First Frame from 0x%03X".format(frame.id))
                        val fc = CanFrame(physicalRequestId(frame.id), 8, IsoTp.FLOW_CONTROL_CTS.copyOf())
                        log.tx(fc, "ISO-TP Flow Control → 0x%03X".format(fc.id))
                        link.send(fc)
                        deadline = maxOf(deadline, now() + timing.consecutiveMs)
                    }
                    is IsoTp.Event.InProgress -> {
                        log.rx(frame, "ISO-TP Consecutive Frame")
                        deadline = maxOf(deadline, now() + timing.consecutiveMs)
                    }
                    is IsoTp.Event.Error -> log.rx(frame, "ISO-TP error: ${ev.reason}")
                    is IsoTp.Event.Ignored -> log.rx(frame, "—")
                    is IsoTp.Event.Complete -> {
                        val p = ev.payload
                        val first = p[0].toInt() and 0xFF
                        when {
                            first == 0x7F && p.size >= 3 && (p[1].toInt() and 0xFF) == sid -> {
                                val nrc = p[2].toInt() and 0xFF
                                log.rx(frame, "NRC 0x%02X %s".format(nrc, J1979.nrcText(nrc)))
                                if (nrc == NRC_RESPONSE_PENDING) {
                                    pending += frame.id
                                    deadline = maxOf(deadline, now() + timing.pendingMs)
                                    continue
                                }
                                pending -= frame.id
                                replies[frame.id] = ObdReply.Negative(frame.id, sid, nrc)
                            }
                            first == sid + 0x40 -> {
                                log.rx(frame, "Response ${hex(p, 8)} (${p.size} bytes)")
                                pending -= frame.id
                                replies[frame.id] = ObdReply.Positive(frame.id, p)
                            }
                            else -> {
                                log.rx(frame, "Response does not match SID 0x%02X".format(sid))
                                continue
                            }
                        }
                        if (physicalEcu != null) break
                        // Functional: chờ thêm settleMs cho ECU khác, trừ khi còn ECU đang dở
                        val busy = pending.isNotEmpty() || receivers.values.any { it.isBusy }
                        if (!busy) deadline = now() + timing.settleMs
                    }
                }
            }
        } finally {
            collector.cancel()
            inbox.close()
        }
        replies.values.toList()
    }

    private fun now() = System.currentTimeMillis()
}

internal fun hex(b: ByteArray, max: Int = Int.MAX_VALUE): String {
    val s = b.take(max).joinToString(" ") { "%02X".format(it) }
    return if (b.size > max) "$s …" else s
}
