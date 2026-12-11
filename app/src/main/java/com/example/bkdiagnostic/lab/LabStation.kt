package com.example.bkdiagnostic.lab

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.example.bkdiagnostic.ActivityLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put
import java.io.File
import java.time.Instant
import java.util.UUID

/** Trạng thái lượt thực hành đang chạy trên trạm (1 nhóm tại 1 thời điểm). */
data class ActiveRunState(
    val session: ClassSession,
    val lab: LabInfo,
    val classLabel: String,
    val steps: List<LabStep>,
    val run: GroupRun,
    val evidence: List<EvidenceItem>,
    val memberNames: List<String> = emptyList(),
) {
    val sortedSteps: List<LabStep> get() = steps.sortedBy { it.stepOrder }
    val currentStep: LabStep?
        get() = steps.firstOrNull { it.id == run.currentStepId && it.id !in run.completedStepIds }
            ?: LabRules.firstIncompleteStep(steps, run.completedStepIds)
    val currentIndex: Int get() = currentStep?.let { s -> sortedSteps.indexOfFirst { it.id == s.id } } ?: steps.size
    val allStepsDone: Boolean get() = currentStep == null
    val isLastStep: Boolean get() = currentStep != null && sortedSteps.lastOrNull()?.id == currentStep?.id
    fun evidenceFor(step: LabStep) = evidence.filter { it.stepId == step.id }
}

sealed class CaptureState {
    data object Idle : CaptureState()
    data class RecordingFrames(val seconds: Int, val startedAtMs: Long) : CaptureState()
    data object Screenshot : CaptureState()
}

/**
 * Điều phối lượt thực hành nhóm (Lab v3): bắt đầu / tạm dừng / xong bước / bằng chứng / báo cáo.
 * Mọi ghi DB đi qua [LabOfflineQueue] (offline-safe, idempotent).
 */
object LabStation {

    private const val TAG = "LabStation"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var appContext: Context? = null

    private val _active = MutableStateFlow<ActiveRunState?>(null)
    val active: StateFlow<ActiveRunState?> = _active.asStateFlow()

    private val _capture = MutableStateFlow<CaptureState>(CaptureState.Idle)
    val capture: StateFlow<CaptureState> = _capture.asStateFlow()

    /** Sự kiện 1 lần cho UI (vd "đã ghi 340 frame"). */
    private val _toast = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast.asStateFlow()
    fun clearToast() { _toast.value = null }

    fun init(context: Context) {
        if (appContext != null) return
        appContext = context.applicationContext
        LabOfflineQueue.init(context.applicationContext)
    }

    private fun now() = Instant.now().toString()

    private fun runDir(runId: String): File? =
        appContext?.let { File(it.filesDir, "lab/runs/$runId").apply { mkdirs() } }

    // ════════════════════════════════════════════════════════════════════════
    //  Bắt đầu / tiếp tục / tạm dừng
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Bắt đầu hoặc tiếp tục lượt của nhóm [groupNo]. Nếu đang có nhóm khác chạy → tạm dừng nhóm đó.
     */
    suspend fun startOrResume(
        session: ClassSession,
        lab: LabInfo,
        classLabel: String,
        steps: List<LabStep>,
        existing: GroupRun?,
        groupNo: Int,
        presentIds: List<String>,
        memberNames: List<String>,
    ) {
        _active.value?.let { cur ->
            if (cur.run.id != existing?.id) pause()
        }
        val runId = existing?.id ?: UUID.randomUUID().toString()
        val completed = existing?.completedStepIds ?: emptyList()
        val current = LabRules.firstIncompleteStep(steps, completed)
        val startedAt = existing?.startedAt ?: now()
        val resumed = existing != null && existing.status != RunStatus.NOT_STARTED

        val run = GroupRun(
            id = runId,
            sessionId = session.id,
            groupNo = groupNo,
            presentStudentIds = presentIds,
            status = RunStatus.RUNNING,
            currentStepId = current?.id,
            completedStepIds = completed,
            reportAnswers = existing?.reportAnswers ?: JsonObject(emptyMap()),
            startedAt = startedAt,
        )
        LabOfflineQueue.enqueue(
            LabPendingOp.RunUpsert(
                opId = UUID.randomUUID().toString(),
                createdAtMs = System.currentTimeMillis(),
                runId = runId,
                row = buildJsonObject {
                    put("id", runId)
                    put("session_id", session.id)
                    put("group_no", groupNo)
                    put("present_student_ids", JsonArray(presentIds.map { JsonPrimitive(it) }))
                    put("status", RunStatus.RUNNING)
                    put("current_step_id", current?.id?.let { JsonPrimitive(it) } ?: JsonNull)
                    put("started_at", startedAt)
                }
            )
        )

        // Bằng chứng đã có (server + đang chờ trong hàng đợi)
        val serverEvidence = if (existing != null) runCatching {
            withContext(Dispatchers.IO) { LabRepository.evidence(runId) }
        }.getOrElse { emptyList() } else emptyList()
        val items = serverEvidence.map {
            EvidenceItem(
                clientId = it.clientId ?: UUID.randomUUID().toString(),
                stepId = it.stepId,
                type = it.evidenceType,
                frames = (it.summary["frames"] as? JsonPrimitive)?.intOrNull ?: 0,
                storagePath = it.storagePath,
                localPath = localFileFor(runId, it.storagePath),
                pending = false,
            )
        }
        val pendingItems = LabOfflineQueue.pending.value
            .filterIsInstance<LabPendingOp.Evidence>()
            .filter { it.runId == runId && items.none { s -> s.clientId == it.clientId } }
            .map {
                EvidenceItem(
                    clientId = it.clientId, stepId = it.stepId, type = it.evidenceType,
                    frames = (it.summary["frames"] as? JsonPrimitive)?.intOrNull ?: 0,
                    storagePath = it.storagePath, localPath = it.localPath, pending = true,
                    createdAtMs = it.createdAtMs,
                )
            }

        _active.value = ActiveRunState(
            session = session, lab = lab, classLabel = classLabel, steps = steps,
            run = run, evidence = items + pendingItems, memberNames = memberNames,
        )
        ActivityLogger.event(
            "lab", if (resumed) "RUN_RESUME" else "RUN_START",
            mapOf("session" to session.id, "run" to runId, "group" to groupNo,
                "present" to presentIds.size, "step" to current?.stepOrder)
        )
    }

    private fun localFileFor(runId: String, storagePath: String?): String? {
        val name = storagePath?.substringAfterLast('/') ?: return null
        val f = File(runDir(runId) ?: return null, name)
        return if (f.exists()) f.absolutePath else null
    }

    /** Tạm dừng lượt hiện tại (nhóm khác có thể vào). */
    fun pause() {
        val st = _active.value ?: return
        stopRecordingIfAny()
        LabOfflineQueue.enqueue(
            LabPendingOp.RunPatch(
                opId = UUID.randomUUID().toString(), createdAtMs = System.currentTimeMillis(),
                runId = st.run.id,
                patch = buildJsonObject {
                    put("status", RunStatus.PAUSED)
                    put("current_step_id", st.currentStep?.id?.let { JsonPrimitive(it) } ?: JsonNull)
                }
            )
        )
        ActivityLogger.event("lab", "RUN_PAUSE",
            mapOf("session" to st.session.id, "run" to st.run.id, "group" to st.run.groupNo,
                "step" to st.currentStep?.stepOrder))
        _active.value = null
    }

    /** Bỏ lượt khỏi trạm mà không ghi gì (vd buổi bị đóng). */
    fun detach() {
        stopRecordingIfAny()
        _active.value = null
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Bước
    // ════════════════════════════════════════════════════════════════════════

    /** Xong bước hiện tại. [override] = GV cho qua khi chưa đủ bằng chứng. */
    fun completeCurrentStep(override: Boolean = false): Boolean {
        val st = _active.value ?: return false
        val step = st.currentStep ?: return false
        val ok = LabRules.isStepSatisfied(step, st.evidence)
        if (!ok && !override) return false
        val completed = LabRules.markCompleted(st.run.completedStepIds, step.id)
        val next = LabRules.firstIncompleteStep(st.steps, completed)
        val run = st.run.copy(completedStepIds = completed, currentStepId = next?.id)
        _active.value = st.copy(run = run)
        LabOfflineQueue.enqueue(
            LabPendingOp.RunPatch(
                opId = UUID.randomUUID().toString(), createdAtMs = System.currentTimeMillis(),
                runId = run.id,
                patch = buildJsonObject {
                    put("completed_step_ids", JsonArray(completed.map { JsonPrimitive(it) }))
                    put("current_step_id", next?.id?.let { JsonPrimitive(it) } ?: JsonNull)
                }
            )
        )
        ActivityLogger.event("lab", if (override && !ok) "STEP_OVERRIDE" else "STEP_DONE",
            mapOf("session" to st.session.id, "run" to run.id, "group" to run.groupNo,
                "step" to step.stepOrder, "step_id" to step.id,
                "evidence" to LabRules.currentAmount(step, st.evidence),
                "required" to LabRules.requiredAmount(step)),
            level = if (override && !ok) ActivityLogger.Level.WARN else ActivityLogger.Level.INFO)
        return true
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Bằng chứng
    // ════════════════════════════════════════════════════════════════════════

    private var lastActiveTestKey: String? = null
    private var lastActiveTestAt = 0L

    /** Móc từ DiagnosticViewModel: mỗi lệnh Active Test gửi đi trong lúc lượt đang chạy. */
    fun onActiveTestCommand(canId: Int, data: ByteArray, label: String? = null) {
        val st = _active.value ?: return
        if (st.run.status != RunStatus.RUNNING) return
        val step = st.currentStep
        val hex = RawFramesCsv.hex(data)
        val key = "$canId|$hex|$label"
        val t = System.currentTimeMillis()
        synchronized(this) {
            if (key == lastActiveTestKey && t - lastActiveTestAt < 300) return // chống lặp do double-tap
            lastActiveTestKey = key; lastActiveTestAt = t
        }
        val summary = buildJsonObject {
            put("can_id", RawFramesCsv.formatId(canId))
            put("data", hex)
            if (!label.isNullOrBlank()) put("label", label)
        }
        // Gọi từ luồng UI / IO của Active Test → ghi hàng đợi ở luồng IO riêng, không chặn gửi CAN.
        scope.launch {
            addEvidence(st, step?.id, EvidenceType.ACTIVE_TEST, summary, frames = 0, localPath = null,
                storagePath = null, contentType = null)
        }
    }

    /** Ghi raw frame trong [seconds] giây → CSV → hàng đợi. */
    fun recordFrames(seconds: Int) {
        val st = _active.value ?: return
        if (_capture.value != CaptureState.Idle) return
        val step = st.currentStep
        val startedAt = System.currentTimeMillis()
        _capture.value = CaptureState.RecordingFrames(seconds, startedAt)
        LabFrameTap.start()
        scope.launch {
            delay(seconds * 1000L)
            if (_capture.value !is CaptureState.RecordingFrames) return@launch
            val frames = LabFrameTap.stop()
            _capture.value = CaptureState.Idle
            val cur = _active.value ?: return@launch
            if (cur.run.id != st.run.id) return@launch
            val duration = System.currentTimeMillis() - startedAt
            val sum = RawFramesCsv.summarize(frames, duration)
            if (frames.isEmpty()) {
                _toast.value = "0"
                ActivityLogger.event("lab", "EVIDENCE_EMPTY",
                    mapOf("run" to st.run.id, "step" to step?.stepOrder, "seconds" to seconds),
                    level = ActivityLogger.Level.WARN)
                return@launch
            }
            val ts = System.currentTimeMillis()
            val name = "$ts.csv"
            val dir = runDir(st.run.id) ?: return@launch
            val file = File(dir, name)
            runCatching { file.writeText(RawFramesCsv.build(frames), Charsets.UTF_8) }
                .onFailure { Log.e(TAG, "write csv failed: ${it.message}"); return@launch }
            val summary = buildJsonObject {
                put("frames", sum.frames)
                put("unique_ids", sum.uniqueIds)
                put("duration_ms", sum.durationMs)
                put("tx", sum.tx)
                put("rx", sum.rx)
            }
            addEvidence(cur, step?.id, EvidenceType.RAW_FRAMES, summary, frames = sum.frames,
                localPath = file.absolutePath,
                storagePath = LabRules.evidencePath(st.session.id, st.run.id, step?.id, name),
                contentType = "text/csv")
            _toast.value = sum.frames.toString()
        }
    }

    fun cancelRecording() = stopRecordingIfAny()

    private fun stopRecordingIfAny() {
        if (_capture.value is CaptureState.RecordingFrames) {
            LabFrameTap.stop()
            _capture.value = CaptureState.Idle
        }
    }

    /** UI báo bắt đầu/kết thúc chụp màn hình (để ẩn panel). */
    fun setScreenshotMode(on: Boolean) {
        if (on && _capture.value == CaptureState.Idle) _capture.value = CaptureState.Screenshot
        if (!on && _capture.value == CaptureState.Screenshot) _capture.value = CaptureState.Idle
    }

    /** Lưu ảnh chụp (PNG) làm bằng chứng của bước hiện tại. Trả về đường dẫn file cục bộ. */
    suspend fun addScreenshot(bitmap: Bitmap): EvidenceItem? = withContext(Dispatchers.IO) {
        val st = _active.value ?: return@withContext null
        val step = st.currentStep
        val ts = System.currentTimeMillis()
        val name = "$ts.png"
        val dir = runDir(st.run.id) ?: return@withContext null
        val file = File(dir, name)
        val ok = runCatching {
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }.isSuccess
        if (!ok) return@withContext null
        val summary = buildJsonObject {
            put("width", bitmap.width)
            put("height", bitmap.height)
            put("bytes", file.length())
        }
        addEvidence(st, step?.id, EvidenceType.SCREENSHOT, summary, frames = 0,
            localPath = file.absolutePath,
            storagePath = LabRules.evidencePath(st.session.id, st.run.id, step?.id, name),
            contentType = "image/png")
    }

    private fun addEvidence(
        st: ActiveRunState,
        stepId: String?,
        type: String,
        summary: JsonObject,
        frames: Int,
        localPath: String?,
        storagePath: String?,
        contentType: String?,
    ): EvidenceItem {
        val clientId = UUID.randomUUID().toString()
        val item = EvidenceItem(
            clientId = clientId, stepId = stepId, type = type, frames = frames,
            storagePath = storagePath, localPath = localPath, pending = true,
            createdAtMs = System.currentTimeMillis(),
        )
        _active.update { cur -> if (cur?.run?.id == st.run.id) cur.copy(evidence = cur.evidence + item) else cur }
        LabOfflineQueue.enqueue(
            LabPendingOp.Evidence(
                opId = UUID.randomUUID().toString(), createdAtMs = item.createdAtMs,
                clientId = clientId, runId = st.run.id, stepId = stepId, evidenceType = type,
                summary = summary, localPath = localPath, storagePath = storagePath,
                contentType = contentType,
            )
        )
        val step = st.steps.firstOrNull { it.id == stepId }
        ActivityLogger.event("lab", "EVIDENCE_CAPTURED",
            mapOf("session" to st.session.id, "run" to st.run.id, "group" to st.run.groupNo,
                "step" to step?.stepOrder, "type" to type, "frames" to frames.takeIf { it > 0 }))
        return item
    }

    /** Gọi từ hàng đợi khi 1 bằng chứng đã lên server. */
    fun onEvidenceSynced(clientId: String) {
        _active.update { cur ->
            cur?.copy(evidence = cur.evidence.map { if (it.clientId == clientId) it.copy(pending = false) else it })
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Báo cáo nhóm & kết thúc
    // ════════════════════════════════════════════════════════════════════════

    /** Lưu câu trả lời báo cáo nhóm, đánh dấu DONE và rời trạm. */
    fun finishWithReport(answers: Map<String, String>) {
        val st = _active.value ?: return
        stopRecordingIfAny()
        val finishedAt = now()
        LabOfflineQueue.enqueue(
            LabPendingOp.RunPatch(
                opId = UUID.randomUUID().toString(), createdAtMs = System.currentTimeMillis(),
                runId = st.run.id,
                patch = buildJsonObject {
                    put("report_answers", buildJsonObject { answers.forEach { (k, v) -> put(k, v) } })
                    put("status", RunStatus.DONE)
                    put("current_step_id", JsonNull)
                    put("finished_at", finishedAt)
                }
            )
        )
        ActivityLogger.event("lab", "RUN_DONE",
            mapOf("session" to st.session.id, "run" to st.run.id, "group" to st.run.groupNo,
                "completed" to st.run.completedStepIds.size, "steps" to st.steps.size,
                "report_answers" to answers.size))
        _active.value = null
    }
}
