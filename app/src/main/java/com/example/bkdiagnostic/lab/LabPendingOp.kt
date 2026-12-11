package com.example.bkdiagnostic.lab

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * 1 thao tác ghi lên Supabase đang chờ gửi (hàng đợi offline của trạm Lab).
 * Hàng đợi lưu dạng JSON trong filesDir; xử lý tuần tự theo thứ tự thêm vào.
 */
@Serializable
sealed class LabPendingOp {
    abstract val opId: String
    abstract val createdAtMs: Long
    abstract val attempts: Int

    /** Tạo / cập nhật cả dòng group_runs (upsert theo id). */
    @Serializable
    @SerialName("run_upsert")
    data class RunUpsert(
        override val opId: String,
        override val createdAtMs: Long,
        override val attempts: Int = 0,
        val runId: String,
        val row: JsonObject,
    ) : LabPendingOp()

    /** UPDATE group_runs SET <patch> WHERE id = runId. */
    @Serializable
    @SerialName("run_patch")
    data class RunPatch(
        override val opId: String,
        override val createdAtMs: Long,
        override val attempts: Int = 0,
        val runId: String,
        val patch: JsonObject,
    ) : LabPendingOp()

    /**
     * Bằng chứng: (tuỳ chọn) upload file [localPath] → Storage 'lab-evidence' [storagePath],
     * rồi upsert run_evidence với client_id = [clientId] (bỏ qua nếu trùng).
     */
    @Serializable
    @SerialName("evidence")
    data class Evidence(
        override val opId: String,
        override val createdAtMs: Long,
        override val attempts: Int = 0,
        val clientId: String,
        val runId: String,
        val stepId: String? = null,
        val evidenceType: String,
        val summary: JsonObject,
        val localPath: String? = null,
        val storagePath: String? = null,
        val contentType: String? = null,
        val uploaded: Boolean = false,
    ) : LabPendingOp()

    fun withAttempt(): LabPendingOp = when (this) {
        is RunUpsert -> copy(attempts = attempts + 1)
        is RunPatch -> copy(attempts = attempts + 1)
        is Evidence -> copy(attempts = attempts + 1)
    }
}

/** Mã hoá / giải mã hàng đợi (thuần, unit-test được). */
object LabQueueCodec {
    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        classDiscriminator = "op"
    }

    private val listSerializer = ListSerializer(LabPendingOp.serializer())

    fun encode(ops: List<LabPendingOp>): String = json.encodeToString(listSerializer, ops)

    fun decode(text: String): List<LabPendingOp> =
        if (text.isBlank()) emptyList()
        else runCatching { json.decodeFromString(listSerializer, text) }.getOrElse { emptyList() }
}
