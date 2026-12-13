package com.example.bkdiagnostic.lab

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LabRulesTest {

    private fun step(id: String, order: Int, type: String, req: Int? = 0) =
        LabStep(id = id, stepOrder = order, evidenceType = type, requiredCount = req)

    private fun ev(stepId: String, type: String, frames: Int = 0) =
        EvidenceItem(clientId = java.util.UUID.randomUUID().toString(), stepId = stepId, type = type, frames = frames)

    @Test fun none_isAlwaysSatisfied() {
        assertTrue(LabRules.isStepSatisfied(step("s", 1, EvidenceType.NONE, 5), emptyList()))
    }

    @Test fun rawFrames_countsFramesNotRows() {
        val s = step("s", 1, EvidenceType.RAW_FRAMES, 200)
        assertFalse(LabRules.isStepSatisfied(s, listOf(ev("s", EvidenceType.RAW_FRAMES, 150))))
        assertTrue(LabRules.isStepSatisfied(s, listOf(
            ev("s", EvidenceType.RAW_FRAMES, 150), ev("s", EvidenceType.RAW_FRAMES, 60))))
        // frame của bước khác không tính
        assertFalse(LabRules.isStepSatisfied(s, listOf(ev("other", EvidenceType.RAW_FRAMES, 999))))
    }

    @Test fun rawFrames_zeroRequiredNeedsAtLeastOneFrame() {
        val s = step("s", 1, EvidenceType.RAW_FRAMES, 0)
        assertFalse(LabRules.isStepSatisfied(s, emptyList()))
        assertTrue(LabRules.isStepSatisfied(s, listOf(ev("s", EvidenceType.RAW_FRAMES, 1))))
    }

    @Test fun activeTest_minOne() {
        val s = step("s", 1, EvidenceType.ACTIVE_TEST, null)
        assertEquals(1, LabRules.requiredAmount(s))
        assertFalse(LabRules.isStepSatisfied(s, emptyList()))
        assertTrue(LabRules.isStepSatisfied(s, listOf(ev("s", EvidenceType.ACTIVE_TEST))))
    }

    @Test fun screenshot_requiredCount() {
        val s = step("s", 1, EvidenceType.SCREENSHOT, 2)
        assertFalse(LabRules.isStepSatisfied(s, listOf(ev("s", EvidenceType.SCREENSHOT))))
        assertTrue(LabRules.isStepSatisfied(s, listOf(ev("s", EvidenceType.SCREENSHOT), ev("s", EvidenceType.SCREENSHOT))))
        // active_test evidence không tính cho bước screenshot
        assertFalse(LabRules.isStepSatisfied(s, listOf(ev("s", EvidenceType.ACTIVE_TEST), ev("s", EvidenceType.ACTIVE_TEST))))
    }

    @Test fun firstIncomplete_followsStepOrder() {
        val steps = listOf(step("c", 3, EvidenceType.NONE), step("a", 1, EvidenceType.NONE), step("b", 2, EvidenceType.NONE))
        assertEquals("a", LabRules.firstIncompleteStep(steps, emptyList())?.id)
        assertEquals("b", LabRules.firstIncompleteStep(steps, listOf("a"))?.id)
        assertEquals("b", LabRules.firstIncompleteStep(steps, listOf("a", "c"))?.id)
        assertNull(LabRules.firstIncompleteStep(steps, listOf("a", "b", "c")))
    }

    @Test fun markCompleted_noDuplicates() {
        assertEquals(listOf("a", "b"), LabRules.markCompleted(listOf("a"), "b"))
        assertEquals(listOf("a"), LabRules.markCompleted(listOf("a"), "a"))
    }

    @Test fun parseOptions_objectFormatFromSeed() {
        val el: JsonElement = Json.parseToJsonElement("""{"C":"2048","A":"256","D":"4096","B":"1024"}""")
        assertEquals(listOf("A" to "256", "B" to "1024", "C" to "2048", "D" to "4096"), LabRules.parseOptions(el))
    }

    @Test fun parseOptions_arrayFormats() {
        assertEquals(listOf("A" to "x", "B" to "y"), LabRules.parseOptions(Json.parseToJsonElement("""["x","y"]""")))
        assertEquals(listOf("A" to "x", "B" to "y"),
            LabRules.parseOptions(Json.parseToJsonElement("""[{"key":"a","text":"x"},{"key":"B","text":"y"}]""")))
        assertTrue(LabRules.parseOptions(null).isEmpty())
    }

    @Test fun shuffledOptions_keepsOriginalKeysAndIsStable() {
        val el: JsonElement = Json.parseToJsonElement("""{"A":"a","B":"b","C":"c","D":"d"}""")
        val s1 = LabRules.shuffledOptions(el, 42L)
        assertEquals(LabRules.parseOptions(el).toSet(), s1.toSet())   // cùng cặp (chữ gốc, nội dung)
        assertEquals(s1, LabRules.shuffledOptions(el, 42L))            // cùng seed -> cùng thứ tự
        val orders = (1L..30L).map { LabRules.shuffledOptions(el, it).map { p -> p.first } }.toSet()
        assertTrue(orders.size > 1)                                    // seed khác -> thứ tự khác
    }

    @Test fun mssvSuffix() {
        assertTrue(LabRules.mssvSuffixMatches("2012345", "345"))
        assertTrue(LabRules.mssvSuffixMatches(" 2012345 ", "3 45"))
        assertFalse(LabRules.mssvSuffixMatches("2012345", "344"))
        assertFalse(LabRules.mssvSuffixMatches("2012345", "45"))
        assertFalse(LabRules.mssvSuffixMatches("12", "012"))
    }

    @Test fun attempts() {
        val a = listOf(
            QuizAttempt(studentId = "s1", phase = "pre", passed = false, scorePercent = 40.0, attemptNo = 1),
            QuizAttempt(studentId = "s1", phase = "pre", passed = true, scorePercent = 80.0, attemptNo = 2),
            QuizAttempt(studentId = "s2", phase = "pre", passed = false, scorePercent = 20.0, attemptNo = 1),
            QuizAttempt(studentId = "s1", phase = "post", passed = true, scorePercent = 60.0, attemptNo = 1),
        )
        assertTrue(LabRules.prePassed(a, "s1"))
        assertFalse(LabRules.prePassed(a, "s2"))
        assertEquals(2, LabRules.attemptsUsed(a, "s1", "pre"))
        assertEquals(80.0, LabRules.bestScore(a, "s1", "pre")!!, 0.001)
        assertEquals(1, LabRules.attemptsLeft(3, 2))
        assertEquals(0, LabRules.attemptsLeft(3, 5))
    }

    @Test fun mapError_rpcMessages() {
        assertEquals(LabErrorCode.NO_ATTEMPTS_LEFT, LabRules.mapError("P0001: No attempts left"))
        assertEquals(LabErrorCode.QUIZ_NOT_OPEN, LabRules.mapError("Pre-quiz is not open"))
        assertEquals(LabErrorCode.QUIZ_NOT_OPEN, LabRules.mapError("Post-quiz is not open"))
        assertEquals(LabErrorCode.NO_POST_QUESTIONS, LabRules.mapError("Lab has no post quiz questions"))
        assertEquals(LabErrorCode.NO_PRE_QUESTIONS, LabRules.mapError("Lab has no pre quiz questions"))
        assertEquals(LabErrorCode.SESSION_CLOSED, LabRules.mapError("Session is closed"))
        assertEquals(LabErrorCode.CLASS_ALREADY_OPEN,
            LabRules.mapError("duplicate key value violates unique constraint \"idx_class_sessions_one_open\""))
        assertEquals(LabErrorCode.NETWORK, LabRules.mapError("Unable to resolve host \"x.supabase.co\""))
        assertEquals(LabErrorCode.UNKNOWN, LabRules.mapError(null))
    }

    @Test fun evidencePath() {
        assertEquals("s/r/st/1.csv", LabRules.evidencePath("s", "r", "st", "1.csv"))
        assertEquals("s/r/run/1.png", LabRules.evidencePath("s", "r", null, "1.png"))
    }
}
