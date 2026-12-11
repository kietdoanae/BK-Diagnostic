package com.example.bkdiagnostic.activitylog

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class ActivityLogQueueTest {

    private fun ev(n: Int, level: String = "INFO", uid: String? = "u1", action: String = "A$n") = LogEvent(
        id = "s-$n", action = action, category = "test", level = level,
        details = JsonObject(mapOf("n" to JsonPrimitive(n))),
        clientTs = "2026-12-11T00:00:00.000Z", sessionId = "s", userId = uid, username = "alice",
    )

    // ── LogQueue ────────────────────────────────────────────────────────────

    @Test fun queue_keepsOrder_andPeekDoesNotRemove() {
        val q = LogQueue(10)
        (1..5).forEach { q.add(ev(it)) }
        assertEquals(listOf("s-1", "s-2", "s-3"), q.peek(3).map { it.id })
        assertEquals(5, q.size)
    }

    @Test fun queue_ignoresDuplicateIds() {
        val q = LogQueue(10)
        q.add(ev(1)); q.add(ev(1))
        q.addAll(listOf(ev(1), ev(2)))
        assertEquals(2, q.size)
    }

    @Test fun queue_removeSent() {
        val q = LogQueue(10)
        (1..5).forEach { q.add(ev(it)) }
        q.remove(listOf("s-1", "s-3"))
        assertEquals(listOf("s-2", "s-4", "s-5"), q.snapshot().map { it.id })
        // id đã xoá có thể thêm lại (vd đọc lại từ file)
        q.add(ev(1))
        assertEquals(4, q.size)
    }

    @Test fun queue_dropsOldestDebugFirst() {
        val q = LogQueue(4)
        q.add(ev(1, "INFO")); q.add(ev(2, "DEBUG")); q.add(ev(3, "ERROR")); q.add(ev(4, "DEBUG"))
        val dropped = q.add(ev(5, "WARN"))
        assertEquals(listOf("s-2"), dropped.map { it.id })
        assertEquals(listOf("s-1", "s-3", "s-4", "s-5"), q.snapshot().map { it.id })
        assertEquals(1L, q.droppedCount)
    }

    @Test fun queue_thenInfo_thenWarn_keepsErrorsLongest() {
        val q = LogQueue(2)
        q.add(ev(1, "ERROR")); q.add(ev(2, "WARN")); q.add(ev(3, "INFO"))
        assertEquals(listOf("s-1", "s-2"), q.snapshot().map { it.id })   // INFO bị bỏ
        q.add(ev(4, "ERROR"))
        assertEquals(listOf("s-1", "s-4"), q.snapshot().map { it.id })   // rồi WARN
        q.add(ev(5, "ERROR"))
        assertEquals(listOf("s-4", "s-5"), q.snapshot().map { it.id })   // cuối cùng ERROR cũ nhất
    }

    // ── FlushPolicy ─────────────────────────────────────────────────────────

    @Test fun flushPolicy_batchOrInterval() {
        assertFalse(FlushPolicy.shouldFlush(0, 60_000))
        assertFalse(FlushPolicy.shouldFlush(10, 1_000))
        assertTrue(FlushPolicy.shouldFlush(10, 5_000))
        assertTrue(FlushPolicy.shouldFlush(50, 0))
    }

    @Test fun flushPolicy_backoffDoublesAndCaps() {
        assertEquals(5_000L, FlushPolicy.backoffMs(1))
        assertEquals(10_000L, FlushPolicy.backoffMs(2))
        assertEquals(20_000L, FlushPolicy.backoffMs(3))
        assertEquals(FlushPolicy.MAX_BACKOFF_MS, FlushPolicy.backoffMs(10))
        assertEquals(FlushPolicy.MAX_BACKOFF_MS, FlushPolicy.backoffMs(1000))
    }

    // ── RateGuard ───────────────────────────────────────────────────────────

    @Test fun rateGuard_suppressesBurst_andReportsCount() {
        val g = RateGuard(maxPerWindow = 3, windowMs = 1_000)
        repeat(3) { assertTrue(g.check("k", 100).allowed) }
        assertFalse(g.check("k", 200).allowed)
        assertFalse(g.check("k", 300).allowed)
        assertTrue(g.check("other", 300).allowed)
        val next = g.check("k", 1_200)
        assertTrue(next.allowed)
        assertEquals(2, next.suppressedBefore)
        assertEquals(0, g.check("k", 1_300).suppressedBefore)
    }

    // ── Codec ───────────────────────────────────────────────────────────────

    @Test fun codec_roundTrip() {
        val e = ev(7).copy(screen = "obd", error = "stack\nline", userId = null)
        val back = LogEventCodec.decode(LogEventCodec.encode(e))
        assertEquals(e, back)
        assertFalse(LogEventCodec.encode(e).contains('\n'.toString() + "line"))  // 1 dòng / sự kiện
    }

    @Test fun codec_corruptLinesReturnNull() {
        assertNull(LogEventCodec.decode(""))
        assertNull(LogEventCodec.decode("{\"id\":\"x\",\"acti"))
        assertNull(LogEventCodec.decode("not json"))
    }

    @Test fun codec_detailsConversion() {
        val d = LogEventCodec.detailsOf(mapOf(
            "s" to "x".repeat(5_000),
            "i" to 3, "b" to true, "n" to null, "d" to 1.5, "nan" to Double.NaN,
            "list" to listOf(1, "a"), "map" to mapOf("k" to 2),
            "bytes" to byteArrayOf(0x0A, 0xFF.toByte()),
            "enum" to Thread.State.NEW,
        ))
        assertEquals(LogEventCodec.MAX_STRING, d["s"]!!.jsonPrimitive.content.length)
        assertEquals(3, d["i"]!!.jsonPrimitive.int)
        assertTrue(d["b"]!!.jsonPrimitive.boolean)
        assertEquals(JsonNull, d["n"])
        assertEquals("NaN", d["nan"]!!.jsonPrimitive.content)
        assertEquals(2, (d["list"] as JsonArray).size)
        assertEquals(2, d["map"]!!.jsonObject["k"]!!.jsonPrimitive.int)
        assertEquals("0A FF", d["bytes"]!!.jsonPrimitive.content)
        assertEquals("NEW", d["enum"]!!.jsonPrimitive.content)
    }

    @Test fun codec_toRow_attachesPreLoginAndForeignUser() {
        val own = LogEventCodec.toRow(ev(1, uid = "u1"), "u1", "bob", null)
        assertEquals("u1", own.userId)
        assertEquals("alice", own.username)                     // username lúc sự kiện xảy ra
        assertNull(own.details["pre_login"])

        val anon = LogEventCodec.toRow(ev(2, uid = null).copy(username = null), "u1", "bob", null)
        assertEquals("u1", anon.userId)
        assertEquals("bob", anon.username)
        assertTrue(anon.details["pre_login"]!!.jsonPrimitive.boolean)

        val foreign = LogEventCodec.toRow(ev(3, uid = "u0"), "u1", null, null)
        assertEquals("u0", foreign.details["orig_user_id"]!!.jsonPrimitive.content)
        assertEquals("unknown", foreign.username)              // trigger DB sẽ lấy từ profiles
        assertEquals("s", foreign.appSessionId)
        assertEquals("app", foreign.platform)
    }

    @Test fun codec_defaultCategory() {
        assertEquals("auth", LogEventCodec.defaultCategory("LOGIN_FAILED"))
        assertEquals("nav", LogEventCodec.defaultCategory("BRAND_SELECTED"))
        assertEquals("diagnostic", LogEventCodec.defaultCategory("DTC_READ"))
        assertEquals("obd", LogEventCodec.defaultCategory("OBD_VIN_READ"))
        assertEquals("other", LogEventCodec.defaultCategory("SOMETHING"))
    }

    // ── LogFileStore ────────────────────────────────────────────────────────

    @Test fun fileStore_appendRewriteLoad_skipsCorruptAndDuplicates() {
        val dir = Files.createTempDirectory("alog").toFile()
        try {
            val f = File(dir, "q.jsonl")
            val store = LogFileStore(f)
            assertTrue(store.load().isEmpty())
            store.append(listOf(ev(1), ev(2)))
            store.append(listOf(ev(2), ev(3)))         // trùng id 2
            f.appendText("{\"id\":\"broken")           // dòng bị cắt khi crash
            assertEquals(listOf("s-1", "s-2", "s-3"), store.load().map { it.id })

            store.rewrite(listOf(ev(3)))
            assertEquals(listOf("s-3"), store.load().map { it.id })
            store.rewrite(emptyList())
            assertTrue(store.load().isEmpty())
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test fun fileStore_restoreIntoQueue_respectsCap() {
        val dir = Files.createTempDirectory("alog").toFile()
        try {
            val store = LogFileStore(File(dir, "q.jsonl"))
            store.append((1..10).map { ev(it, if (it % 2 == 0) "DEBUG" else "INFO") })
            val q = LogQueue(6)
            q.addAll(store.load())
            assertEquals(6, q.size)
            // DEBUG (2,4,6,8) bỏ trước → còn 1,3,5,7,9 + DEBUG mới nhất (10)
            assertEquals(listOf("s-1", "s-3", "s-5", "s-7", "s-9", "s-10"), q.snapshot().map { it.id })
        } finally {
            dir.deleteRecursively()
        }
    }
}
