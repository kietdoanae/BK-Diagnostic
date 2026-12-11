package com.example.bkdiagnostic.lab

import com.example.bkdiagnostic.diagnostic.RawFrameEntry

/**
 * Móc nhẹ từ UnifiedRawFrameStore: chỉ thu frame khi trạm Lab đang "Ghi N giây".
 * Khi không ghi, [onEntry] chỉ là 1 phép đọc biến volatile.
 */
object LabFrameTap {

    /** Giới hạn an toàn bộ nhớ cho 1 lần ghi (30 s × ~3.000 frame/s). */
    private const val MAX_FRAMES = 100_000

    @Volatile private var buffer: ArrayList<RawFrameEntry>? = null

    fun onEntry(entry: RawFrameEntry) {
        val b = buffer ?: return
        synchronized(b) { if (b.size < MAX_FRAMES) b.add(entry) }
    }

    fun start() { buffer = ArrayList(4096) }

    fun stop(): List<RawFrameEntry> {
        val b = buffer ?: return emptyList()
        buffer = null
        return synchronized(b) { b.toList() }
    }

    val isRecording: Boolean get() = buffer != null
}
