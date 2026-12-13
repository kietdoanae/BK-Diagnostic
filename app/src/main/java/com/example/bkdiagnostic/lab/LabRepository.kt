package com.example.bkdiagnostic.lab

import com.example.bkdiagnostic.supabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Truy cập Supabase cho Lab v3 (RLS: GV chỉ thấy lớp của mình). */
object LabRepository {

    const val BUCKET = "lab-evidence"

    private val db get() = supabaseClient.postgrest

    // ── Buổi học ─────────────────────────────────────────────────────────────

    private val SESSION_COLUMNS = Columns.raw(
        "id,class_id,lab_id,status,pre_quiz_open,post_quiz_open,pre_quiz_threshold,opened_at," +
            "classes(code,name,group_count),labs(code,title)"
    )

    suspend fun openSessions(): List<ClassSession> =
        db.from("class_sessions").select(SESSION_COLUMNS) {
            filter { eq("status", "OPEN") }
            order("opened_at", Order.DESCENDING)
        }.decodeList()

    suspend fun session(sessionId: String): ClassSession? =
        db.from("class_sessions").select(SESSION_COLUMNS) {
            filter { eq("id", sessionId) }
            limit(1)
        }.decodeList<ClassSession>().firstOrNull()

    suspend fun classes(): List<ClassInfo> =
        db.from("classes").select(Columns.list("id", "code", "name", "semester", "group_count")) {
            order("code", Order.ASCENDING)
        }.decodeList()

    suspend fun classInfo(classId: String): ClassInfo? =
        db.from("classes").select(Columns.list("id", "code", "name", "semester", "group_count")) {
            filter { eq("id", classId) }
            limit(1)
        }.decodeList<ClassInfo>().firstOrNull()

    suspend fun labs(): List<LabInfo> =
        db.from("labs").select(Columns.list("id", "code", "title", "pre_quiz_pass_threshold", "max_quiz_attempts")) {
            order("order_index", Order.ASCENDING)
        }.decodeList()

    suspend fun lab(labId: String): LabInfo? =
        db.from("labs").select(Columns.list("id", "code", "title", "pre_quiz_pass_threshold", "max_quiz_attempts")) {
            filter { eq("id", labId) }
            limit(1)
        }.decodeList<LabInfo>().firstOrNull()

    @Serializable
    private data class NewSession(
        @SerialName("class_id") val classId: String,
        @SerialName("lab_id") val labId: String,
        @SerialName("pre_quiz_threshold") val preQuizThreshold: Int,
    )

    suspend fun openSession(classId: String, lab: LabInfo): ClassSession {
        val inserted = db.from("class_sessions").insert(
            NewSession(classId, lab.id, lab.preQuizPassThreshold)
        ) { select(Columns.list("id")) }.decodeSingle<IdOnly>()
        return session(inserted.id) ?: error("Session not found")
    }

    @Serializable
    private data class IdOnly(val id: String)

    suspend fun updateSession(sessionId: String, patch: JsonObject) {
        db.from("class_sessions").update(patch) { filter { eq("id", sessionId) } }
    }

    suspend fun closeSession(sessionId: String) = updateSession(sessionId, buildJsonObject {
        put("status", "CLOSED")
        put("pre_quiz_open", false)
        put("post_quiz_open", false)
        put("closed_at", java.time.Instant.now().toString())
    })

    // ── Sinh viên / quiz ─────────────────────────────────────────────────────

    suspend fun students(classId: String): List<ClassStudent> =
        db.from("class_students").select(Columns.list("id", "class_id", "mssv", "full_name", "group_no")) {
            filter { eq("class_id", classId) }
            order("full_name", Order.ASCENDING)
        }.decodeList()

    suspend fun attempts(sessionId: String): List<QuizAttempt> =
        db.from("quiz_attempts").select(
            Columns.list("id", "session_id", "student_id", "phase", "score_percent", "passed", "attempt_no")
        ) {
            filter { eq("session_id", sessionId) }
        }.decodeList()

    /** Câu hỏi của lab theo phase ('pre_lab' | 'post_lab' | 'report'). KHÔNG lấy correct_answer. */
    suspend fun questions(labId: String, phase: String): List<LabQuestion> =
        db.from("lab_questions").select(
            Columns.list("id", "question_order", "question_type", "question_text", "options", "points")
        ) {
            filter {
                eq("lab_id", labId)
                eq("phase", phase)
                neq("status", "archived")
            }
            order("question_order", Order.ASCENDING)
        }.decodeList()

    /** Bốc đề ngẫu nhiên trên server (quiz_*_count câu active của lab). KHÔNG có đáp án. */
    suspend fun startQuiz(sessionId: String, studentId: String, phase: String): QuizDraw =
        db.rpc("start_quiz_attempt", buildJsonObject {
            put("p_session_id", sessionId)
            put("p_student_id", studentId)
            put("p_phase", phase)
        }).decodeAs()

    suspend fun submitQuiz(sessionId: String, studentId: String, phase: String, answers: Map<String, String>, drawId: String): QuizAttempt =
        db.rpc("submit_quiz_attempt", buildJsonObject {
            put("p_session_id", sessionId)
            put("p_student_id", studentId)
            put("p_phase", phase)
            put("p_answers", buildJsonObject { answers.forEach { (k, v) -> put(k, v) } })
            put("p_draw_id", drawId)
        }).decodeAs()

    // ── Bước / lượt nhóm / bằng chứng ────────────────────────────────────────

    suspend fun steps(labId: String): List<LabStep> =
        db.from("lab_steps").select(
            Columns.list("id", "lab_id", "step_order", "title", "instruction", "evidence_type", "required_count", "hint")
        ) {
            filter { eq("lab_id", labId) }
            order("step_order", Order.ASCENDING)
        }.decodeList()

    private val RUN_COLUMNS = Columns.list(
        "id", "session_id", "group_no", "present_student_ids", "status", "current_step_id",
        "completed_step_ids", "report_answers", "started_at", "finished_at"
    )

    suspend fun runs(sessionId: String): List<GroupRun> =
        db.from("group_runs").select(RUN_COLUMNS) {
            filter { eq("session_id", sessionId) }
        }.decodeList()

    suspend fun upsertRun(row: JsonObject) {
        db.from("group_runs").upsert(row) { onConflict = "id" }
    }

    suspend fun patchRun(runId: String, patch: JsonObject) {
        db.from("group_runs").update(patch) { filter { eq("id", runId) } }
    }

    @Serializable
    data class EvidenceRowIn(
        @SerialName("step_id") val stepId: String? = null,
        @SerialName("evidence_type") val evidenceType: String,
        val summary: JsonObject = JsonObject(emptyMap()),
        @SerialName("storage_path") val storagePath: String? = null,
        @SerialName("client_id") val clientId: String? = null,
        @SerialName("created_at") val createdAt: String? = null,
    )

    suspend fun evidence(runId: String): List<EvidenceRowIn> =
        db.from("run_evidence").select(
            Columns.list("step_id", "evidence_type", "summary", "storage_path", "client_id", "created_at")
        ) {
            filter { eq("run_id", runId) }
            order("created_at", Order.ASCENDING)
        }.decodeList()

    suspend fun insertEvidence(row: RunEvidenceRow) {
        db.from("run_evidence").upsert(row) {
            onConflict = "client_id"
            ignoreDuplicates = true
        }
    }

    suspend fun uploadFile(path: String, bytes: ByteArray, contentType: String) {
        supabaseClient.storage.from(BUCKET).upload(path, bytes) {
            upsert = true
            this.contentType = ContentType.parse(contentType)
        }
    }
}
