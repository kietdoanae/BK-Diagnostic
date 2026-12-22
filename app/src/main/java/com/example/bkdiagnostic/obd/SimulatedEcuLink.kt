package com.example.bkdiagnostic.obd

import com.example.bkdiagnostic.communication.CanFrame
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.sin

/**
 * ECU ảo (CHỈ DÙNG ĐỂ DEMO UI khi không có VCI/xe). Đi qua đúng đường
 * ObdClient → ISO-TP → J1979 như xe thật, chỉ thay USB bằng bộ giả lập.
 *
 *  0x7E8 ECM (diesel): VIN đa khung, 2 DTC đã lưu + 1 chờ, freeze frame, live data dao động.
 *  0x7E9 TCM: 1 DTC, không hỗ trợ Mode 09 VIN (NRC 0x12).
 * Dữ liệu là bịa — VIN demo không thuộc xe thật nào.
 */
class SimulatedEcuLink(private val scope: CoroutineScope) : CanLink {

    companion object { const val DEMO_VIN = "MNCDEM00XKW000001" }

    private val flow = MutableSharedFlow<CanFrame>(extraBufferCapacity = 256)
    override val incoming: SharedFlow<CanFrame> = flow
    private val fcWaiters = HashMap<Int, CompletableDeferred<Unit>>()
    private val t0 = System.currentTimeMillis()
    @Volatile private var dtcCleared = false

    private fun b(vararg v: Int) = ByteArray(v.size) { v[it].toByte() }

    override suspend fun send(frame: CanFrame) {
        val d = frame.data
        if ((d[0].toInt() and 0xF0) == 0x30) {
            synchronized(fcWaiters) { fcWaiters.remove(frame.id) }?.complete(Unit)
            return
        }
        val len = d[0].toInt() and 0x0F
        if (len == 0 || len > 7) return
        val req = d.copyOfRange(1, 1 + len)
        for ((respId, handler) in mapOf(0x7E8 to ::ecm, 0x7E9 to ::tcm)) {
            if (frame.id != 0x7DF && frame.id != respId - 8) continue
            val replies = handler(req)
            if (replies.isEmpty()) continue
            scope.launch {
                delay(if (respId == 0x7E8) 8 else 15)
                for (r in replies) { transmit(respId, r); delay(20) }
            }
        }
    }

    private suspend fun transmit(id: Int, msg: ByteArray) {
        if (msg.size <= 7) { flow.emit(CanFrame(id, 8, IsoTp.singleFrame(msg))); return }
        val fc = CompletableDeferred<Unit>()
        synchronized(fcWaiters) { fcWaiters[id - 8] = fc }
        val ff = ByteArray(8)
        ff[0] = (0x10 or (msg.size shr 8)).toByte(); ff[1] = msg.size.toByte()
        msg.copyInto(ff, 2, 0, 6)
        flow.emit(CanFrame(id, 8, ff))
        withTimeoutOrNull(1000) { fc.await() } ?: return
        var off = 6; var sn = 1
        while (off < msg.size) {
            val cf = ByteArray(8)
            cf[0] = (0x20 or sn).toByte()
            val n = minOf(7, msg.size - off)
            msg.copyInto(cf, 1, off, off + n)
            off += n; sn = (sn + 1) and 0x0F
            delay(10)   // STmin 10 ms như FC yêu cầu
            flow.emit(CanFrame(id, 8, cf))
        }
    }

    private fun wave(period: Double, lo: Double, hi: Double): Double {
        val t = (System.currentTimeMillis() - t0) / 1000.0
        return lo + (hi - lo) * (0.5 + 0.5 * sin(2 * Math.PI * t / period))
    }

    private fun u16(v: Int) = intArrayOf((v shr 8) and 0xFF, v and 0xFF)

    private fun ecm(r: ByteArray): List<ByteArray> {
        val sid = r[0].toInt() and 0xFF
        val p = if (r.size > 1) r[1].toInt() and 0xFF else -1
        return when (sid) {
            0x01 -> listOf(when (p) {
                // 01,03,04,05,0B,0C,0D,0F,10,11,1C,1F,20
                0x00 -> b(0x41, 0x00, 0xB8, 0x3B, 0x80, 0x13)
                0x20 -> b(0x41, 0x20, 0x80, 0x01, 0x80, 0x01)   // 21,30,31,40
                0x40 -> b(0x41, 0x40, 0x40, 0x00, 0x00, 0x00)   // 42
                0x01 -> if (dtcCleared) b(0x41, 0x01, 0x00, 0x0F, 0x00, 0x00)
                        else b(0x41, 0x01, 0x82, 0x0F, 0xE2, 0x20)
                0x03 -> b(0x41, 0x03, 0x02, 0x00)
                0x04 -> b(0x41, 0x04, wave(7.0, 40.0, 90.0).toInt())
                0x05 -> b(0x41, 0x05, (wave(60.0, 80.0, 92.0) + 40).toInt())
                0x0B -> b(0x41, 0x0B, wave(5.0, 100.0, 180.0).toInt())
                0x0C -> u16((wave(6.0, 780.0, 2600.0) * 4).toInt()).let { b(0x41, 0x0C, it[0], it[1]) }
                0x0D -> b(0x41, 0x0D, wave(20.0, 0.0, 60.0).toInt())
                0x0F -> b(0x41, 0x0F, 32 + 40)
                0x10 -> u16((wave(6.0, 8.0, 45.0) * 100).toInt()).let { b(0x41, 0x10, it[0], it[1]) }
                0x11 -> b(0x41, 0x11, wave(6.0, 15.0, 120.0).toInt())
                0x1C -> b(0x41, 0x1C, 0x06)
                0x1F -> u16(((System.currentTimeMillis() - t0) / 1000).toInt()).let { b(0x41, 0x1F, it[0], it[1]) }
                0x21 -> b(0x41, 0x21, 0x00, if (dtcCleared) 0 else 37)
                0x30 -> b(0x41, 0x30, if (dtcCleared) 0 else 12)
                0x31 -> b(0x41, 0x31, 0x04, if (dtcCleared) 0 else 0xD2)
                0x42 -> u16(wave(9.0, 13600.0, 14200.0).toInt()).let { b(0x41, 0x42, it[0], it[1]) }
                else -> b(0x7F, 0x01, 0x12)
            })
            0x02 -> {
                val frameNo = if (r.size > 2) r[2].toInt() and 0xFF else 0
                if (frameNo != 0) listOf(b(0x7F, 0x02, 0x12))
                else listOf(when (p) {
                    0x00 -> b(0x42, 0x00, 0x00, 0x58, 0x18, 0x00, 0x00) // 02,04,05,0C,0D
                    0x02 -> if (dtcCleared) b(0x42, 0x02, 0x00, 0x00, 0x00) else b(0x42, 0x02, 0x00, 0x04, 0x01)
                    0x04 -> b(0x42, 0x04, 0x00, 0xB3)
                    0x05 -> b(0x42, 0x05, 0x00, 0x7B)
                    0x0C -> b(0x42, 0x0C, 0x00, 0x2E, 0xE0)
                    0x0D -> b(0x42, 0x0D, 0x00, 0x2A)
                    else -> b(0x7F, 0x02, 0x12)
                })
            }
            0x03 -> listOf(if (dtcCleared) b(0x43, 0x00) else b(0x43, 0x02, 0x04, 0x01, 0x24, 0x63))  // P0401 P2463
            0x07 -> listOf(if (dtcCleared) b(0x47, 0x00) else b(0x47, 0x01, 0x02, 0x99))              // P0299
            0x0A -> listOf(b(0x4A, 0x00))
            0x04 -> { dtcCleared = true; listOf(b(0x7F, 0x04, 0x78), b(0x44)) }
            0x09 -> listOf(when (p) {
                0x00 -> b(0x49, 0x00, 0x55, 0x40, 0x00, 0x00)
                0x02 -> b(0x49, 0x02, 0x01) + DEMO_VIN.toByteArray()
                0x04 -> b(0x49, 0x04, 0x01) + "DEMO-CAL-ECM-001".toByteArray()
                0x06 -> b(0x49, 0x06, 0x01, 0x1A, 0x2B, 0x3C, 0x4D)
                0x0A -> b(0x49, 0x0A, 0x01) + "ECM\u0000-EngineControl".padEnd(20, '\u0000').toByteArray()
                else -> b(0x7F, 0x09, 0x12)
            })
            else -> listOf(b(0x7F, sid, 0x11))
        }
    }

    private fun tcm(r: ByteArray): List<ByteArray> {
        val sid = r[0].toInt() and 0xFF
        val p = if (r.size > 1) r[1].toInt() and 0xFF else -1
        return when (sid) {
            0x01 -> when (p) {
                0x00 -> listOf(b(0x41, 0x00, 0x80, 0x00, 0x00, 0x00))
                0x01 -> listOf(b(0x41, 0x01, if (dtcCleared) 0x00 else 0x01, 0x0C, 0x00, 0x00))   // B bit 3 = diesel, cùng loại động cơ với ECM
                else -> emptyList()
            }
            0x03 -> listOf(if (dtcCleared) b(0x43, 0x00) else b(0x43, 0x01, 0x07, 0x30))   // P0730
            0x07, 0x0A -> listOf(b(sid + 0x40, 0x00))
            0x04 -> listOf(b(0x44))
            0x09 -> listOf(when (p) {
                0x0A -> b(0x49, 0x0A, 0x01) + "TCM\u0000-TransmissionCtl".take(20).padEnd(20, '\u0000').toByteArray()
                0x04 -> b(0x49, 0x04, 0x01) + "DEMO-CAL-TCM-001".toByteArray()
                else -> b(0x7F, 0x09, 0x12)
            })
            else -> emptyList()
        }
    }
}
