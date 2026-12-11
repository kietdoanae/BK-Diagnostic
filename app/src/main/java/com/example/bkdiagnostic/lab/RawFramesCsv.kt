package com.example.bkdiagnostic.lab

import com.example.bkdiagnostic.diagnostic.Direction
import com.example.bkdiagnostic.diagnostic.RawFrameEntry

/** Tóm tắt 1 lần ghi raw frame — lưu vào run_evidence.summary. */
data class RawFramesSummary(
    val frames: Int,
    val uniqueIds: Int,
    val durationMs: Long,
    val tx: Int,
    val rx: Int,
)

/**
 * Ghi CSV cho bằng chứng raw_frames (cùng định dạng cột với Raw Monitor export,
 * thêm BOM UTF-8 để Excel đọc đúng).
 */
object RawFramesCsv {

    const val HEADER = "SEQ,TIMESTAMP_MS,DIRECTION,SOURCE,ADDRESS,CAN_FRAME_HEX,DELAY_MS,DECODED"

    fun build(entries: List<RawFrameEntry>): String {
        val sb = StringBuilder()
        sb.append('﻿')
        sb.append(HEADER).append('\n')
        entries.forEachIndexed { i, e ->
            val delay = if (i > 0) e.timestampMs - entries[i - 1].timestampMs else 0L
            sb.append(e.seq).append(',')
                .append(e.timestampMs).append(',')
                .append(e.direction.name).append(',')
                .append(quote(e.source)).append(',')
                .append(formatId(e.canId)).append(',')
                .append(quote(hex(e.rawBytes))).append(',')
                .append(delay).append(',')
                .append(quote(e.decoded)).append('\n')
        }
        return sb.toString()
    }

    /** [durationMs] = thời lượng cửa sổ ghi; nếu null dùng khoảng thời gian giữa frame đầu và cuối. */
    fun summarize(entries: List<RawFrameEntry>, durationMs: Long? = null): RawFramesSummary =
        RawFramesSummary(
            frames = entries.size,
            uniqueIds = entries.map { it.canId }.toSet().size,
            durationMs = durationMs
                ?: if (entries.size >= 2) entries.last().timestampMs - entries.first().timestampMs else 0L,
            tx = entries.count { it.direction == Direction.TX },
            rx = entries.count { it.direction == Direction.RX },
        )

    fun formatId(id: Int): String = "0x" + id.toString(16).uppercase().padStart(3, '0')

    fun hex(bytes: ByteArray): String =
        bytes.joinToString(" ") { (it.toInt() and 0xFF).toString(16).uppercase().padStart(2, '0') }

    private fun quote(s: String): String = "\"" + s.replace("\"", "\"\"") + "\""
}
