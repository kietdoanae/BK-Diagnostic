package com.example.bkdiagnostic.lab

import com.example.bkdiagnostic.kiosk.KioskPin
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LabQueueCodecTest {

    @Test fun roundTrip_allOpTypes() {
        val ops = listOf(
            LabPendingOp.RunUpsert("o1", 1L, 0, "r1", buildJsonObject {
                put("id", "r1"); put("group_no", 2)
                put("present_student_ids", JsonArray(listOf(JsonPrimitive("a"), JsonPrimitive("b"))))
                put("current_step_id", JsonNull)
            }),
            LabPendingOp.RunPatch("o2", 2L, 3, "r1", buildJsonObject { put("status", "PAUSED") }),
            LabPendingOp.Evidence("o3", 3L, 1, clientId = "c1", runId = "r1", stepId = "s1",
                evidenceType = EvidenceType.RAW_FRAMES,
                summary = buildJsonObject { put("frames", 340); put("unique_ids", 12) },
                localPath = "/data/x.csv", storagePath = "s/r1/s1/x.csv", contentType = "text/csv", uploaded = true),
        )
        val text = LabQueueCodec.encode(ops)
        assertTrue(text.contains("\"op\":\"evidence\""))
        assertEquals(ops, LabQueueCodec.decode(text))
    }

    @Test fun decode_garbageIsEmpty() {
        assertEquals(emptyList<LabPendingOp>(), LabQueueCodec.decode(""))
        assertEquals(emptyList<LabPendingOp>(), LabQueueCodec.decode("{not json"))
    }

    @Test fun withAttempt_increments() {
        val op = LabPendingOp.RunPatch("o", 0L, 4, "r", buildJsonObject {})
        assertEquals(5, op.withAttempt().attempts)
    }

    @Test fun kioskPin_hashAndVerify() {
        val stored = KioskPin.hash("1234")
        assertTrue(KioskPin.verify("1234", stored))
        assertFalse(KioskPin.verify("1235", stored))
        assertFalse(KioskPin.verify("1234", null))
        assertFalse(KioskPin.verify("1234", "garbage"))
        // salt ngẫu nhiên → 2 lần băm khác nhau
        assertTrue(stored != KioskPin.hash("1234"))
        assertTrue(KioskPin.isValidFormat("123456"))
        assertFalse(KioskPin.isValidFormat("12a4"))
        assertFalse(KioskPin.isValidFormat("123"))
    }
}
