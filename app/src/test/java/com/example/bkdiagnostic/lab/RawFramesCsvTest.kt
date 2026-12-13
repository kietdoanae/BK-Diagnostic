package com.example.bkdiagnostic.lab

import com.example.bkdiagnostic.diagnostic.Direction
import com.example.bkdiagnostic.diagnostic.RawFrameEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RawFramesCsvTest {

    private fun e(seq: Int, ts: Long, dir: Direction, id: Int, bytes: IntArray, decoded: String = "", src: String = "bus") =
        RawFrameEntry(seq, ts, dir, id, ByteArray(bytes.size) { bytes[it].toByte() }, decoded, src)

    @Test fun build_headerRowsAndEscaping() {
        val csv = RawFramesCsv.build(listOf(
            e(1, 1000, Direction.TX, 0x7DF, intArrayOf(0x02, 0x01, 0x0C), "Live \"RPM\"", "live_data"),
            e(2, 1012, Direction.RX, 0x7E8, intArrayOf(0x04, 0x41, 0x0C, 0x1A, 0xF8)),
        ))
        assertTrue(csv.startsWith("﻿" + RawFramesCsv.HEADER + "\n"))
        val lines = csv.removePrefix("﻿").trimEnd('\n').split('\n')
        assertEquals(3, lines.size)
        assertEquals("1,1000,TX,\"live_data\",0x7DF,\"02 01 0C\",0,\"Live \"\"RPM\"\"\"", lines[1])
        assertEquals("2,1012,RX,\"bus\",0x7E8,\"04 41 0C 1A F8\",0,\"\"", lines[2])
    }

    @Test fun build_delayIsPerCanIdAndDirection() {
        val csv = RawFramesCsv.build(listOf(
            e(1, 1000, Direction.TX, 0x421, intArrayOf(0)),
            e(2, 1003, Direction.TX, 0x416, intArrayOf(0)),
            e(3, 1010, Direction.TX, 0x421, intArrayOf(0)),
            e(4, 1011, Direction.RX, 0x421, intArrayOf(0)),
            e(5, 1013, Direction.TX, 0x416, intArrayOf(0)),
        ))
        val delays = csv.removePrefix("﻿").trimEnd('\n').split('\n').drop(1).map { it.split(',')[6] }
        assertEquals(listOf("0", "0", "10", "0", "10"), delays)
    }

    @Test fun summarize_countsDirectionsAndIds() {
        val frames = listOf(
            e(1, 0, Direction.TX, 0x100, intArrayOf(1)),
            e(2, 5, Direction.RX, 0x100, intArrayOf(1)),
            e(3, 9, Direction.RX, 0x200, intArrayOf(1)),
        )
        val s = RawFramesCsv.summarize(frames, durationMs = 10_000)
        assertEquals(3, s.frames)
        assertEquals(2, s.uniqueIds)
        assertEquals(1, s.tx)
        assertEquals(2, s.rx)
        assertEquals(10_000, s.durationMs)
        assertEquals(9, RawFramesCsv.summarize(frames).durationMs)
        assertEquals(0, RawFramesCsv.summarize(emptyList()).frames)
    }

    @Test fun formatId_pads() {
        assertEquals("0x081", RawFramesCsv.formatId(0x81))
        assertEquals("0x7DF", RawFramesCsv.formatId(0x7DF))
    }
}
