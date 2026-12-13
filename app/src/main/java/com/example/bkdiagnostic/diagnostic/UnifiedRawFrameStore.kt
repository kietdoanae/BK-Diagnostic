package com.example.bkdiagnostic.diagnostic

import com.example.bkdiagnostic.communication.CanFrame
import com.example.bkdiagnostic.lab.LabFrameTap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentLinkedDeque
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * Hướng (chiều) của 1 CAN frame trong log thống nhất.
 *
 *  - [TX] = Android **gửi** ra bus (Live Data request, DTC, Active Test, Gauge stream, manual)
 *  - [RX] = Android **nhận** từ bus (response của ECU, broadcast khác)
 */
enum class Direction { TX, RX }

/**
 * Singleton lưu trữ tất cả CAN frames đã đi qua app (cả 2 chiều).
 *
 *  Dùng làm **single source of truth** cho:
 *    - RawMonitor UI (Monitor tab + Send CAN tab)
 *    - CSV export
 *    - Supabase upload
 *
 *  Thread-safe: dùng `ConcurrentLinkedDeque` + `AtomicInteger`.
 *  Memory: 50,000 entries × ~100 byte/entry ≈ 5 MB RAM.
 *
 *  2026-12-13: ghi **mọi** frame TX (Active Test 10 ms, gauge 100 ms) để Raw Monitor
 *  đo được chu kỳ gửi trong bài thí nghiệm. Trước đây chỉ ghi khi nội dung đổi.
 *  UI được cập nhật tối đa mỗi [EMIT_INTERVAL_MS] để không giật khi ~300 frame/s.
 */
object UnifiedRawFrameStore {

    /** Maximum entries giữ trong ring buffer */
    const val MAX_LOG = 50_000

    /** Khoảng tối thiểu giữa 2 lần emit snapshot cho UI (ms). */
    private const val EMIT_INTERVAL_MS = 100L

    // ── Storage ──────────────────────────────────────────────────────────────

    private val deque = ConcurrentLinkedDeque<RawFrameEntry>()
    private val _flow = MutableStateFlow<List<RawFrameEntry>>(emptyList())
    val flow: StateFlow<List<RawFrameEntry>> = _flow.asStateFlow()

    private val seqCounter = AtomicInteger(0)
    /** Đếm phần tử deque (ConcurrentLinkedDeque.size là O(n)). */
    private val sizeCounter = AtomicInteger(0)

    // ── Emit throttle ────────────────────────────────────────────────────────
    private val flushScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val flushScheduled = AtomicBoolean(false)
    @Volatile private var lastEmitAt = 0L

    // ── Public API ───────────────────────────────────────────────────────────

    /**
     * Ghi 1 frame nhận về từ CAN bus (chiều RX).
     */
    fun addRx(frame: CanFrame, decoded: String = "") {
        addEntry(
            direction = Direction.RX,
            canId     = frame.id,
            rawBytes  = frame.effectiveData(),
            decoded   = decoded,
            source    = "bus"
        )
    }

    /**
     * Ghi 1 frame Android gửi ra (chiều TX).
     *
     * @param source  Phân loại nguồn gốc: "live_data" / "dtc_read" / "dtc_clear"
     *                / "active_test" / "manual" / "gauge_start" / "gauge_stop"
     */
    fun addTx(frame: CanFrame, source: String, decoded: String = "") {
        addEntry(
            direction = Direction.TX,
            canId     = frame.id,
            rawBytes  = frame.effectiveData(),
            decoded   = decoded,
            source    = source
        )
    }

    /**
     * Ghi 1 frame gauge (RPM / Speed / Coolant). Mọi frame đều được ghi.
     *  - force = true: frame START / STOP / reset → source "gauge_event"
     *  - còn lại: frame stream định kỳ → source "gauge_stream"
     */
    fun addGaugeFrame(
        frame: CanFrame,
        kind: GaugeKind,
        currentValue: Int,
        force: Boolean = false,
    ): Boolean {
        val label = when (kind) {
            GaugeKind.RPM     -> "Gauge RPM=$currentValue"
            GaugeKind.SPEED   -> "Gauge SPEED=$currentValue km/h"
            GaugeKind.COOLANT -> "Gauge COOLANT=$currentValue °C"
        }
        addEntry(
            direction = Direction.TX,
            canId     = frame.id,
            rawBytes  = frame.effectiveData(),
            decoded   = label,
            source    = if (force) "gauge_event" else "gauge_stream"
        )
        return true
    }

    /** Giữ cho tương thích (trước đây reset delta logging). */
    fun resetGaugeDelta() = Unit

    /** Xoá toàn bộ log. Gọi từ UI khi user nhấn CLEAR. */
    fun clear() {
        deque.clear()
        sizeCounter.set(0)
        seqCounter.set(0)
        _flow.value = emptyList()
    }

    /** Snapshot list hiện tại (thread-safe). */
    fun snapshot(): List<RawFrameEntry> = deque.toList()

    // ── Internal ─────────────────────────────────────────────────────────────

    private fun addEntry(
        direction: Direction,
        canId: Int,
        rawBytes: ByteArray,
        decoded: String,
        source: String,
    ) {
        val entry = RawFrameEntry(
            seq         = seqCounter.incrementAndGet(),
            timestampMs = System.currentTimeMillis(),
            direction   = direction,
            canId       = canId,
            rawBytes    = rawBytes,
            decoded     = decoded,
            source      = source
        )
        // O(1) trim oldest if at capacity
        while (sizeCounter.get() >= MAX_LOG) {
            if (deque.pollFirst() == null) { sizeCounter.set(0); break }
            sizeCounter.decrementAndGet()
        }
        deque.addLast(entry)
        sizeCounter.incrementAndGet()

        // Emit snapshot tối đa mỗi EMIT_INTERVAL_MS; frame cuối luôn được emit nhờ flush hẹn giờ
        val now = entry.timestampMs
        if (_flow.value.isEmpty() || now - lastEmitAt >= EMIT_INTERVAL_MS) {
            emitNow(now)
        } else if (flushScheduled.compareAndSet(false, true)) {
            flushScope.launch {
                delay(EMIT_INTERVAL_MS)
                flushScheduled.set(false)
                emitNow(System.currentTimeMillis())
            }
        }

        // Lab v3: chỉ thu frame khi trạm Lab đang "Ghi N giây" (không stream lên DB).
        LabFrameTap.onEntry(entry)
    }

    private fun emitNow(now: Long) {
        lastEmitAt = now
        _flow.value = deque.toList()
    }

    /** Force emit snapshot — dùng khi UI cần fresh data ngay (vd: trước export). */
    fun forceEmitSnapshot() {
        emitNow(System.currentTimeMillis())
    }
}

enum class GaugeKind { RPM, SPEED, COOLANT }
