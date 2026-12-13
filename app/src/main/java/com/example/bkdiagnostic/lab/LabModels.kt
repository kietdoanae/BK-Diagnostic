package com.example.bkdiagnostic.lab

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

// ─────────────────────────────────────────────────────────────────────────────
//  Lab v3 — mô hình dữ liệu khớp schema sql/migrations/2026-12-11-lab-v3.sql
//  (trạm thực hành dùng chung: tablet đăng nhập tài khoản GV, SV không có tài khoản)
// ─────────────────────────────────────────────────────────────────────────────

@Serializable
data class LabInfo(
    val id: String,
    val code: String = "",
    val title: String = "",
    @SerialName("pre_quiz_pass_threshold") val preQuizPassThreshold: Int = 70,
    @SerialName("max_quiz_attempts") val maxQuizAttempts: Int = 3,
)

@Serializable
data class ClassInfo(
    val id: String,
    val code: String = "",
    val name: String = "",
    val semester: String? = null,
    @SerialName("group_count") val groupCount: Int = 4,
)

@Serializable
data class ClassStudent(
    val id: String,
    @SerialName("class_id") val classId: String = "",
    val mssv: String = "",
    @SerialName("full_name") val fullName: String = "",
    @SerialName("group_no") val groupNo: Int? = null,
)

@Serializable
data class ClassSession(
    val id: String,
    @SerialName("class_id") val classId: String,
    @SerialName("lab_id") val labId: String,
    val status: String = "OPEN",
    @SerialName("pre_quiz_open") val preQuizOpen: Boolean = false,
    @SerialName("post_quiz_open") val postQuizOpen: Boolean = false,
    @SerialName("pre_quiz_threshold") val preQuizThreshold: Int = 70,
    @SerialName("opened_at") val openedAt: String? = null,
    /** Embed PostgREST: classes(code,name,group_count) */
    val classes: ClassInfoRef? = null,
    /** Embed PostgREST: labs(code,title) */
    val labs: LabRef? = null,
)

@Serializable
data class ClassInfoRef(
    val code: String = "",
    val name: String = "",
    @SerialName("group_count") val groupCount: Int = 4,
)

@Serializable
data class LabRef(val code: String = "", val title: String = "")

@Serializable
data class LabStep(
    val id: String,
    @SerialName("lab_id") val labId: String = "",
    @SerialName("step_order") val stepOrder: Int = 0,
    val title: String = "",
    val instruction: String = "",
    @SerialName("evidence_type") val evidenceType: String = "none",
    @SerialName("required_count") val requiredCount: Int? = 0,
    val hint: String? = null,
)

/** Câu hỏi — KHÔNG bao giờ select correct_answer lên app. */
@Serializable
data class LabQuestion(
    val id: String,
    @SerialName("question_order") val questionOrder: Int = 0,
    @SerialName("question_type") val questionType: String = "multiple_choice",
    @SerialName("question_text") val questionText: String = "",
    val options: JsonElement? = null,
    val points: Int = 1,
)

/** Đề đã bốc cho 1 lượt làm quiz (RPC start_quiz_attempt). */
@Serializable
data class QuizDraw(
    @SerialName("draw_id") val drawId: String,
    val questions: List<LabQuestion> = emptyList(),
)

@Serializable
data class QuizAttempt(
    val id: String = "",
    @SerialName("session_id") val sessionId: String = "",
    @SerialName("student_id") val studentId: String = "",
    val phase: String = "pre",
    @SerialName("score_percent") val scorePercent: Double = 0.0,
    val passed: Boolean = false,
    @SerialName("attempt_no") val attemptNo: Int = 1,
)

@Serializable
data class GroupRun(
    val id: String,
    @SerialName("session_id") val sessionId: String,
    @SerialName("group_no") val groupNo: Int,
    @SerialName("present_student_ids") val presentStudentIds: List<String> = emptyList(),
    val status: String = RunStatus.NOT_STARTED,
    @SerialName("current_step_id") val currentStepId: String? = null,
    @SerialName("completed_step_ids") val completedStepIds: List<String> = emptyList(),
    @SerialName("report_answers") val reportAnswers: JsonObject = JsonObject(emptyMap()),
    @SerialName("started_at") val startedAt: String? = null,
    @SerialName("finished_at") val finishedAt: String? = null,
)

object RunStatus {
    const val NOT_STARTED = "NOT_STARTED"
    const val RUNNING = "RUNNING"
    const val PAUSED = "PAUSED"
    const val DONE = "DONE"
}

object EvidenceType {
    const val RAW_FRAMES = "raw_frames"
    const val ACTIVE_TEST = "active_test"
    const val SCREENSHOT = "screenshot"
    const val NONE = "none"
}

@Serializable
data class RunEvidenceRow(
    @SerialName("run_id") val runId: String,
    @SerialName("step_id") val stepId: String? = null,
    @SerialName("evidence_type") val evidenceType: String,
    val summary: JsonObject = JsonObject(emptyMap()),
    @SerialName("storage_path") val storagePath: String? = null,
    @SerialName("client_id") val clientId: String? = null,
)

/** Bằng chứng đã có của 1 lượt (cả bản đã gửi lẫn bản đang chờ trong hàng đợi). */
data class EvidenceItem(
    val clientId: String,
    val stepId: String?,
    val type: String,
    /** Số frame (raw_frames); 0 với loại khác. */
    val frames: Int = 0,
    val storagePath: String? = null,
    val localPath: String? = null,
    val pending: Boolean = false,
    val createdAtMs: Long = 0L,
)
