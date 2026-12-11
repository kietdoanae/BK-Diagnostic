package com.example.bkdiagnostic.lab

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.util.Log
import com.example.bkdiagnostic.ActivityLogger
import io.github.jan.supabase.exceptions.RestException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

/**
 * Hàng đợi offline đơn giản (file JSON trong filesDir/lab/queue.json).
 *
 *  - Mọi ghi dữ liệu lượt nhóm (group_runs) và bằng chứng (run_evidence + Storage)
 *    đều đi qua đây → mất mạng vẫn làm tiếp, có mạng tự gửi lại.
 *  - Xử lý tuần tự; lỗi mạng → dừng, thử lại sau (15 s hoặc khi có mạng lại).
 *  - Lỗi 4xx vĩnh viễn (vd vi phạm ràng buộc) → bỏ op, ghi log ERROR.
 *  - run_evidence.client_id UNIQUE → gửi lại không bị trùng.
 */
object LabOfflineQueue {

    private const val TAG = "LabQueue"
    private const val RETRY_MS = 15_000L
    private const val MAX_ATTEMPTS = 50

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()
    private var file: File? = null
    private var loopJob: Job? = null
    private val ops = mutableListOf<LabPendingOp>()

    private val _pending = MutableStateFlow<List<LabPendingOp>>(emptyList())
    val pending: StateFlow<List<LabPendingOp>> = _pending.asStateFlow()

    private val kick = MutableStateFlow(0L)

    fun init(context: Context) {
        if (file != null) return
        val dir = File(context.filesDir, "lab").apply { mkdirs() }
        val f = File(dir, "queue.json")
        file = f
        synchronized(ops) {
            ops.clear()
            ops.addAll(LabQueueCodec.decode(runCatching { f.readText() }.getOrDefault("")))
            _pending.value = ops.toList()
        }
        registerNetworkCallback(context)
        loopJob = scope.launch {
            while (isActive) {
                processOnce()
                // chờ tới lần kick tiếp theo hoặc hết RETRY_MS
                val start = kick.value
                var waited = 0L
                while (isActive && waited < RETRY_MS && kick.value == start) {
                    delay(250); waited += 250
                }
            }
        }
    }

    fun enqueue(op: LabPendingOp) {
        synchronized(ops) {
            ops.add(op)
            persistLocked()
        }
        trigger()
    }

    fun trigger() { kick.value = System.nanoTime() }

    private fun persistLocked() {
        _pending.value = ops.toList()
        val f = file ?: return
        runCatching {
            val tmp = File(f.parentFile, f.name + ".tmp")
            tmp.writeText(LabQueueCodec.encode(ops))
            if (!tmp.renameTo(f)) { f.delete(); tmp.renameTo(f) }
        }.onFailure { Log.e(TAG, "persist failed: ${it.message}") }
    }

    private fun replace(old: LabPendingOp, new: LabPendingOp?) {
        synchronized(ops) {
            val i = ops.indexOfFirst { it.opId == old.opId }
            if (i >= 0) { if (new == null) ops.removeAt(i) else ops[i] = new }
            persistLocked()
        }
    }

    private suspend fun processOnce() = mutex.withLock {
        while (true) {
            val op = synchronized(ops) { ops.firstOrNull() } ?: return@withLock
            val result = runCatching { execute(op) }
            if (result.isSuccess) {
                replace(op, result.getOrNull())
                continue
            }
            val e = result.exceptionOrNull()
            val permanent = e is RestException && e.statusCode in 400..499 &&
                e.statusCode !in setOf(401, 403, 408, 429)
            val next = op.withAttempt()
            if (permanent || next.attempts >= MAX_ATTEMPTS) {
                Log.e(TAG, "drop op ${op.opId} (${op::class.simpleName}): ${e?.message}")
                ActivityLogger.event(
                    category = "lab", action = "EVIDENCE_UPLOAD_FAILED",
                    details = mapOf("op" to op::class.simpleName, "op_id" to op.opId,
                        "error" to e?.message?.take(300), "dropped" to true),
                    level = ActivityLogger.Level.ERROR
                )
                replace(op, null)
                continue
            }
            if (next.attempts == 1 || next.attempts % 10 == 0) {
                ActivityLogger.event(
                    category = "lab", action = "EVIDENCE_UPLOAD_FAILED",
                    details = mapOf("op" to op::class.simpleName, "op_id" to op.opId,
                        "attempts" to next.attempts, "error" to e?.message?.take(300)),
                    level = ActivityLogger.Level.WARN
                )
            }
            Log.w(TAG, "op ${op.opId} failed (attempt ${next.attempts}): ${e?.message}")
            replace(op, next)
            return@withLock   // dừng, chờ lần thử sau
        }
    }

    /** Thực thi 1 op. Trả về op cần giữ lại (vd đã upload file nhưng chưa ghi row) hoặc null = xong. */
    private suspend fun execute(op: LabPendingOp): LabPendingOp? = when (op) {
        is LabPendingOp.RunUpsert -> { LabRepository.upsertRun(op.row); null }
        is LabPendingOp.RunPatch -> { LabRepository.patchRun(op.runId, op.patch); null }
        is LabPendingOp.Evidence -> {
            var cur = op
            if (!cur.uploaded && cur.localPath != null && cur.storagePath != null) {
                val f = File(cur.localPath!!)
                if (f.exists()) {
                    LabRepository.uploadFile(cur.storagePath!!, f.readBytes(), cur.contentType ?: "application/octet-stream")
                }
                cur = cur.copy(uploaded = true)
                replace(op, cur)
            }
            LabRepository.insertEvidence(
                RunEvidenceRow(
                    runId = cur.runId,
                    stepId = cur.stepId,
                    evidenceType = cur.evidenceType,
                    summary = cur.summary,
                    storagePath = cur.storagePath,
                    clientId = cur.clientId,
                )
            )
            // CSV không cần giữ lại sau khi gửi; ảnh chụp giữ để chọn cho báo cáo nhóm.
            if (cur.evidenceType == EvidenceType.RAW_FRAMES) cur.localPath?.let { File(it).delete() }
            LabStation.onEvidenceSynced(cur.clientId)
            null
        }
    }

    private fun registerNetworkCallback(context: Context) {
        runCatching {
            val cm = context.getSystemService(ConnectivityManager::class.java) ?: return
            cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) { trigger() }
            })
        }.onFailure { Log.w(TAG, "network callback unavailable: ${it.message}") }
    }

    /** Số op đang chờ của 1 lượt nhóm. */
    fun pendingForRun(runId: String): Int = _pending.value.count {
        when (it) {
            is LabPendingOp.RunUpsert -> it.runId == runId
            is LabPendingOp.RunPatch -> it.runId == runId
            is LabPendingOp.Evidence -> it.runId == runId
        }
    }
}
