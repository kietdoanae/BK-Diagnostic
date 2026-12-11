package com.example.bkdiagnostic.activitylog

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Một sự kiện trong hàng đợi (dạng lưu file JSON-lines trong filesDir).
 * Thuần Kotlin — không phụ thuộc Android để unit test được.
 */
@Serializable
data class LogEvent(
    /** Id duy nhất: "<sessionId>-<counter>" — dùng để khử trùng lặp khi đọc lại file. */
    val id: String,
    val action: String,
    val category: String,
    val level: String,
    val details: JsonObject = JsonObject(emptyMap()),
    val screen: String? = null,
    /** ISO-8601 UTC, thời điểm trên thiết bị. */
    @SerialName("ts") val clientTs: String,
    @SerialName("sid") val sessionId: String,
    val error: String? = null,
    /** User đăng nhập lúc sự kiện xảy ra (null = trước đăng nhập). */
    @SerialName("uid") val userId: String? = null,
    @SerialName("uname") val username: String? = null,
)

/** Dòng insert vào public.activity_logs. */
@Serializable
data class LogRow(
    @SerialName("user_id") val userId: String,
    val username: String,
    val action: String,
    val category: String,
    val level: String,
    val details: JsonObject,
    val platform: String = "app",
    @SerialName("app_session_id") val appSessionId: String,
    val device: JsonObject? = null,
    val screen: String? = null,
    @SerialName("client_ts") val clientTs: String,
    val error: String? = null,
)

object LogEventCodec {

    const val MAX_STRING = 2_000
    const val MAX_ITEMS = 100
    const val MAX_DEPTH = 4
    const val MAX_ERROR = 16_000

    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    fun encode(e: LogEvent): String = json.encodeToString(LogEvent.serializer(), e)

    /** Trả null cho dòng hỏng (file bị cắt khi crash / mất điện). */
    fun decode(line: String): LogEvent? {
        val t = line.trim()
        if (t.isEmpty()) return null
        return runCatching { json.decodeFromString(LogEvent.serializer(), t) }.getOrNull()
    }

    /** Map tuỳ ý → JsonObject (giới hạn độ sâu / độ dài để log không phình). */
    fun detailsOf(map: Map<String, Any?>): JsonObject =
        JsonObject(map.entries.take(MAX_ITEMS).associate { (k, v) -> k.take(64) to toJson(v, 0) })

    fun toJson(v: Any?, depth: Int): JsonElement {
        if (depth > MAX_DEPTH) return JsonPrimitive(v?.toString()?.take(MAX_STRING))
        return when (v) {
            null -> JsonNull
            is JsonElement -> v
            is String -> JsonPrimitive(v.take(MAX_STRING))
            is Boolean -> JsonPrimitive(v)
            is Int, is Long, is Short, is Byte -> JsonPrimitive(v as Number)
            is Float -> if (v.isFinite()) JsonPrimitive(v) else JsonPrimitive(v.toString())
            is Double -> if (v.isFinite()) JsonPrimitive(v) else JsonPrimitive(v.toString())
            is Number -> JsonPrimitive(v.toString())
            is Char -> JsonPrimitive(v.toString())
            is Enum<*> -> JsonPrimitive(v.name)
            is Map<*, *> -> JsonObject(v.entries.take(MAX_ITEMS)
                .associate { (k, x) -> k.toString().take(64) to toJson(x, depth + 1) })
            is Iterable<*> -> JsonArray(v.take(MAX_ITEMS).map { toJson(it, depth + 1) })
            is Array<*> -> JsonArray(v.take(MAX_ITEMS).map { toJson(it, depth + 1) })
            is IntArray -> JsonArray(v.take(MAX_ITEMS).map { JsonPrimitive(it) })
            is LongArray -> JsonArray(v.take(MAX_ITEMS).map { JsonPrimitive(it) })
            is ByteArray -> JsonPrimitive(v.take(64).joinToString(" ") { "%02X".format(it) })
            is Throwable -> JsonPrimitive("${v.javaClass.simpleName}: ${v.message}".take(MAX_STRING))
            else -> JsonPrimitive(v.toString().take(MAX_STRING))
        }
    }

    /**
     * Chuyển sự kiện → dòng insert cho user đang đăng nhập [currentUserId].
     *  - sự kiện trước đăng nhập (userId null) → details.pre_login = true
     *  - sự kiện của user khác (đổi tài khoản trước khi kịp gửi) → details.orig_user_id
     */
    fun toRow(e: LogEvent, currentUserId: String, currentUsername: String?, device: JsonObject?): LogRow {
        var details = e.details
        if (e.userId == null) {
            details = JsonObject(details + ("pre_login" to JsonPrimitive(true)))
        } else if (e.userId != currentUserId) {
            details = JsonObject(details + ("orig_user_id" to JsonPrimitive(e.userId)))
        }
        val username = when {
            e.userId == currentUserId && !e.username.isNullOrBlank() -> e.username
            !currentUsername.isNullOrBlank() -> currentUsername
            else -> "unknown"   // trigger DB tự lấy từ profiles
        }
        return LogRow(
            userId = currentUserId,
            username = username,
            action = e.action,
            category = e.category,
            level = e.level,
            details = details,
            appSessionId = e.sessionId,
            device = device,
            screen = e.screen,
            clientTs = e.clientTs,
            error = e.error,
        )
    }

    /** Category mặc định cho action cũ (giống activity_log_default_category trong SQL). */
    fun defaultCategory(action: String): String = when {
        action in setOf("LOGIN", "LOGIN_FAILED", "LOGOUT", "REGISTER", "PASSWORD_RESET") -> "auth"
        action in setOf("FEATURE_OPEN", "BRAND_SELECTED", "BRAND_COMING_SOON", "MODEL_SELECTED", "SCREEN_VIEW") -> "nav"
        action == "ACTIVE_TEST_RUN" -> "active_test"
        action in setOf("DIAGNOSTIC_START", "DIAGNOSTIC_STOP", "LIVE_DATA_START", "LIVE_DATA_STOP",
            "DTC_READ", "DTC_CLEAR") -> "diagnostic"
        action == "RAW_EXPORT" -> "raw_monitor"
        action.startsWith("LAB_") -> "lab"
        action.startsWith("OBD_") -> "obd"
        action.startsWith("USB_") -> "usb"
        else -> "other"
    }
}
