package com.example.bkdiagnostic.lab

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

/** Mã lỗi để UI hiển thị bằng chuỗi đã bản địa hoá (R.string.lab_err_*). */
enum class LabErrorCode {
    NO_ATTEMPTS_LEFT,
    QUIZ_NOT_OPEN,
    NO_PRE_QUESTIONS,
    NO_POST_QUESTIONS,
    SESSION_CLOSED,
    NOT_ALLOWED,
    STUDENT_NOT_IN_CLASS,
    CLASS_ALREADY_OPEN,
    NETWORK,
    UNKNOWN,
}

/**
 * Luật nghiệp vụ thuần (không phụ thuộc Android / Supabase) để unit test được.
 */
object LabRules {

    // ── Bước & bằng chứng ────────────────────────────────────────────────────

    /** Số lượng cần đạt của 1 bước (raw_frames: số FRAME; active_test / screenshot: số bản ghi, tối thiểu 1). */
    fun requiredAmount(step: LabStep): Int = when (step.evidenceType) {
        EvidenceType.NONE -> 0
        else -> maxOf(step.requiredCount ?: 0, 1)
    }

    /** Số lượng hiện có của bước theo loại bằng chứng. */
    fun currentAmount(step: LabStep, evidence: List<EvidenceItem>): Int {
        val mine = evidence.filter { it.stepId == step.id && it.type == step.evidenceType }
        return when (step.evidenceType) {
            EvidenceType.RAW_FRAMES -> mine.sumOf { it.frames }
            EvidenceType.NONE -> 0
            else -> mine.size
        }
    }

    fun isStepSatisfied(step: LabStep, evidence: List<EvidenceItem>): Boolean =
        step.evidenceType == EvidenceType.NONE ||
            currentAmount(step, evidence) >= requiredAmount(step)

    /** Bước đầu tiên (theo step_order) chưa hoàn thành; null = đã xong hết. */
    fun firstIncompleteStep(steps: List<LabStep>, completed: Collection<String>): LabStep? =
        steps.sortedBy { it.stepOrder }.firstOrNull { it.id !in completed }

    /** Danh sách completed mới sau khi xong [stepId] (không trùng, giữ thứ tự). */
    fun markCompleted(completed: List<String>, stepId: String): List<String> =
        if (stepId in completed) completed else completed + stepId

    // ── Quiz ─────────────────────────────────────────────────────────────────

    /**
     * Chuyển options jsonb thành danh sách (key, text) sắp theo key.
     * Hỗ trợ: {"A":"..","B":".."} (chuẩn của seed), ["..",".."] (gán A,B,C…),
     * [{"key":"A","text":".."}].
     */
    fun parseOptions(options: JsonElement?): List<Pair<String, String>> {
        return when (options) {
            is JsonObject -> options.entries
                .map { (k, v) -> k.trim().uppercase() to v.textValue() }
                .sortedBy { it.first }
            is JsonArray -> options.mapIndexed { i, el ->
                if (el is JsonObject) {
                    val key = (el["key"] ?: el["id"] ?: el["label"])?.textValue()?.uppercase()
                        ?: ('A' + i).toString()
                    val text = (el["text"] ?: el["value"] ?: el["content"])?.textValue() ?: ""
                    key to text
                } else {
                    ('A' + i).toString() to el.textValue()
                }
            }
            else -> emptyList()
        }
    }

    /**
     * Trộn thứ tự đáp án để hiển thị. Trả về (chữ gốc, nội dung) theo thứ tự mới;
     * vị trí i hiển thị là chữ 'A'+i, đáp án gửi lên server là chữ gốc.
     */
    fun shuffledOptions(options: JsonElement?, seed: Long): List<Pair<String, String>> =
        parseOptions(options).shuffled(kotlin.random.Random(seed))

    private fun JsonElement.textValue(): String =
        (this as? JsonPrimitive)?.contentOrNull ?: runCatching { jsonPrimitive.content }.getOrElse { toString() }

    /** So khớp 3 số cuối MSSV (bỏ khoảng trắng). */
    fun mssvSuffixMatches(mssv: String, input: String): Boolean {
        val m = mssv.filter { !it.isWhitespace() }
        val i = input.filter { !it.isWhitespace() }
        if (i.length != 3 || m.length < 3) return false
        return m.takeLast(3).equals(i, ignoreCase = true)
    }

    fun attemptsLeft(maxAttempts: Int, attemptNo: Int): Int = (maxAttempts - attemptNo).coerceAtLeast(0)

    /** SV đã đạt pre-quiz trong buổi (bất kỳ lần nào passed). */
    fun prePassed(attempts: List<QuizAttempt>, studentId: String): Boolean =
        attempts.any { it.studentId == studentId && it.phase == "pre" && it.passed }

    fun attemptsUsed(attempts: List<QuizAttempt>, studentId: String, phase: String): Int =
        attempts.count { it.studentId == studentId && it.phase == phase }

    fun bestScore(attempts: List<QuizAttempt>, studentId: String, phase: String): Double? =
        attempts.filter { it.studentId == studentId && it.phase == phase }.maxOfOrNull { it.scorePercent }

    // ── Lỗi RPC / mạng ───────────────────────────────────────────────────────

    fun mapError(message: String?, phase: String? = null): LabErrorCode {
        val m = message?.lowercase() ?: return LabErrorCode.UNKNOWN
        return when {
            "no attempts left" in m -> LabErrorCode.NO_ATTEMPTS_LEFT
            "quiz is not open" in m -> LabErrorCode.QUIZ_NOT_OPEN
            "has no pre quiz" in m -> LabErrorCode.NO_PRE_QUESTIONS
            "has no post quiz" in m -> LabErrorCode.NO_POST_QUESTIONS
            "has no" in m && "quiz questions" in m ->
                if (phase == "pre") LabErrorCode.NO_PRE_QUESTIONS else LabErrorCode.NO_POST_QUESTIONS
            "session is closed" in m -> LabErrorCode.SESSION_CLOSED
            "student not in class" in m -> LabErrorCode.STUDENT_NOT_IN_CLASS
            "idx_class_sessions_one_open" in m ||
                ("duplicate key" in m && "class_sessions" in m) -> LabErrorCode.CLASS_ALREADY_OPEN
            "not allowed" in m || "row-level security" in m || "permission denied" in m -> LabErrorCode.NOT_ALLOWED
            "unable to resolve host" in m || "timeout" in m || "timed out" in m ||
                "failed to connect" in m || "network" in m || "connection" in m -> LabErrorCode.NETWORK
            else -> LabErrorCode.UNKNOWN
        }
    }

    // ── Đường dẫn Storage ────────────────────────────────────────────────────

    fun evidencePath(sessionId: String, runId: String, stepId: String?, fileName: String): String =
        "$sessionId/$runId/${stepId ?: "run"}/$fileName"
}
