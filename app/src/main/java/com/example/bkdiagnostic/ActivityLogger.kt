package com.example.bkdiagnostic

import android.app.Activity
import android.app.Application
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Log
import com.example.bkdiagnostic.activitylog.FlushPolicy
import com.example.bkdiagnostic.activitylog.LogEvent
import com.example.bkdiagnostic.activitylog.LogEventCodec
import com.example.bkdiagnostic.activitylog.LogFileStore
import com.example.bkdiagnostic.activitylog.LogQueue
import com.example.bkdiagnostic.activitylog.RateGuard
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong
import kotlin.system.exitProcess

/**
 * Nhật ký hoạt động → bảng public.activity_logs (Supabase).
 *
 *  - Hàng đợi trong bộ nhớ + lưu file JSON-lines (filesDir) → không mất log khi offline / bị kill.
 *  - Gửi theo lô: mỗi ~5 s hoặc khi đủ 50 sự kiện; lỗi mạng → thử lại với backoff (tối đa 5 phút).
 *  - Tự gắn metadata: category, level, app_session_id (mỗi lần mở app), thiết bị, phiên bản app,
 *    màn hình hiện tại, client_ts.
 *  - Sự kiện trước đăng nhập được giữ lại và gửi kèm lần flush đầu tiên sau khi đăng nhập
 *    (details.pre_login = true) — RLS vẫn chỉ cho user ghi dòng của chính mình.
 *  - Crash: handler ghi APP_CRASH (ERROR + stack trace) vào file đồng bộ, gửi ở lần mở app sau.
 *
 * KHÔNG ghi mật khẩu / token / từng CAN frame.
 */
object ActivityLogger {

    private const val TAG = "ActivityLogger"
    private const val QUEUE_FILE = "activity_log_queue.jsonl"
    private const val MAX_BATCHES_PER_TICK = 10

    // ── Hằng số action (giữ tương thích) ─────────────────────────────────────
    const val LOGIN              = "LOGIN"
    const val LOGIN_FAILED       = "LOGIN_FAILED"
    const val LOGOUT             = "LOGOUT"
    const val REGISTER           = "REGISTER"
    const val PASSWORD_RESET     = "PASSWORD_RESET"
    // Navigation / Feature
    const val FEATURE_OPEN       = "FEATURE_OPEN"
    const val BRAND_SELECTED     = "BRAND_SELECTED"
    const val BRAND_COMING_SOON  = "BRAND_COMING_SOON"
    const val MODEL_SELECTED     = "MODEL_SELECTED"
    // Diagnostic
    const val DIAGNOSTIC_START   = "DIAGNOSTIC_START"
    const val DIAGNOSTIC_STOP    = "DIAGNOSTIC_STOP"
    const val LIVE_DATA_START    = "LIVE_DATA_START"
    const val LIVE_DATA_STOP     = "LIVE_DATA_STOP"
    const val DTC_READ           = "DTC_READ"
    const val DTC_CLEAR          = "DTC_CLEAR"
    const val ACTIVE_TEST_RUN    = "ACTIVE_TEST_RUN"
    const val RAW_EXPORT         = "RAW_EXPORT"

    // ── API chung (hợp đồng giữa các module) ─────────────────────────────────
    enum class Level { DEBUG, INFO, WARN, ERROR }

    // ── Trạng thái ───────────────────────────────────────────────────────────
    /** Một id cho mỗi lần khởi động process. */
    val appSessionId: String = UUID.randomUUID().toString().replace("-", "").take(16)

    private val counter = AtomicLong(0)
    private val queue = LogQueue(maxSize = 2_000)
    private val rateGuard = RateGuard(maxPerWindow = 30, windowMs = 10_000)
    private val lock = Any()
    /** Sự kiện đã vào hàng đợi nhưng chưa ghi xuống file. */
    private val unpersisted = ArrayList<LogEvent>()
    @Volatile private var compactNeeded = false

    @Volatile private var store: LogFileStore? = null
    @Volatile private var device: JsonObject? = null
    @Volatile private var initialized = false

    @Volatile var currentScreen: String? = null
        private set
    @Volatile private var screenSince: Long = 0L

    @Volatile private var cachedUserId: String? = null
    @Volatile private var cachedUsername: String? = null

    private val dispatcher = Executors.newSingleThreadExecutor { r ->
        Thread(r, "ActivityLogger").apply { isDaemon = true; priority = Thread.MIN_PRIORITY }
    }.asCoroutineDispatcher()
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val flushKick = Channel<Unit>(Channel.CONFLATED)
    private val writeKick = Channel<Unit>(Channel.CONFLATED)
    private val flushMutex = Mutex()
    @Volatile private var lastFlushAt = System.currentTimeMillis()

    // ════════════════════════════════════════════════════════════════════════
    //  Khởi tạo — gọi 1 lần trong Application.onCreate
    // ════════════════════════════════════════════════════════════════════════
    fun init(app: Application) {
        if (initialized) return
        initialized = true
        device = buildDevice(app)
        val fileStore = LogFileStore(File(app.filesDir, QUEUE_FILE))
        store = fileStore
        installCrashHandler()
        registerAppCallbacks(app)

        scope.launch {
            // 1. Nạp hàng đợi còn lại từ lần chạy trước (gồm APP_CRASH nếu có)
            val restored = fileStore.load()
            val hadCrash = restored.any { it.action == "APP_CRASH" }
            synchronized(lock) {
                val memory = queue.snapshot()
                queue.remove(memory.map { it.id })
                queue.addAll(restored)
                queue.addAll(memory)
                unpersisted.clear()
                compactNeeded = true
            }
            fileStore.rewrite(queue.snapshot())
            compactNeeded = false

            event("system", "APP_START", mapOf(
                "cold_start" to true,
                "restored_events" to restored.size,
                "previous_crash" to hadCrash,
                "version" to BuildConfig.VERSION_NAME,
                "build" to BuildConfig.VERSION_CODE,
            ))
        }
        // 2. Theo dõi đăng nhập / đăng xuất để gắn user_id
        scope.launch {
            runCatching {
                supabaseClient.auth.sessionStatus.collect { refreshUser() }
            }.onFailure { Log.w(TAG, "sessionStatus: ${it.message}") }
        }
        // 3. Ghi file nền
        scope.launch {
            for (u in writeKick) persistPending()
        }
        // 4. Vòng gửi theo lô
        scope.launch { flushLoop() }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  API chính
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Ghi 1 sự kiện có phân loại. Đây là API mà mọi module dùng
     * (diagnostic / obd / lab / settings / auth / nav / system / usb …).
     *
     * @param category  "auth" | "nav" | "diagnostic" | "active_test" | "raw_monitor" |
     *                  "obd" | "lab" | "settings" | "usb" | "system"
     * @param action    UPPER_SNAKE, vd "OBD_VIN_READ", "LAB_STEP_DONE"
     * @param details   giá trị đơn giản (String/Number/Boolean/null/List/Map) — KHÔNG ghi mật khẩu/token
     */
    fun event(
        category: String,
        action: String,
        details: Map<String, Any?> = emptyMap(),
        level: Level = Level.INFO,
    ) {
        enqueue(category, action, runCatching { LogEventCodec.detailsOf(details) }
            .getOrDefault(JsonObject(emptyMap())), level, error = null)
    }

    /** Ghi lỗi kèm stack trace (level ERROR). */
    fun error(
        category: String,
        action: String,
        throwable: Throwable?,
        details: Map<String, Any?> = emptyMap(),
    ) {
        val d = LinkedHashMap<String, Any?>(details)
        if (throwable != null) {
            d["exception"] = throwable.javaClass.name
            d["message"] = throwable.message
        }
        enqueue(category, action, runCatching { LogEventCodec.detailsOf(d) }
            .getOrDefault(JsonObject(emptyMap())), Level.ERROR,
            error = throwable?.stackTraceToString()?.take(LogEventCodec.MAX_ERROR))
    }

    /**
     * Cập nhật màn hình hiện tại (route pattern, không chứa id).
     * [log] = true → ghi thêm nav/SCREEN_VIEW (kèm màn trước + thời gian ở màn trước).
     */
    fun setScreen(route: String?, log: Boolean = true) {
        val r = route?.take(120) ?: return
        val prev = currentScreen
        if (r == prev) return
        val now = System.currentTimeMillis()
        val dwell = if (prev != null && screenSince > 0) now - screenSince else null
        currentScreen = r
        screenSince = now
        if (log) event("nav", "SCREEN_VIEW", mapOf("route" to r, "from" to prev, "prev_dwell_ms" to dwell))
    }

    /** Gửi ngay (vd: trước khi đăng xuất). Chờ tối đa [timeoutMs]. */
    suspend fun flushNow(timeoutMs: Long = 3_000) {
        withTimeoutOrNull(timeoutMs) {
            withContext(dispatcher) {
                refreshUser()
                flushMutex.withLock { flushAll() }
            }
        }
    }

    /** Số sự kiện đang chờ gửi (debug / UI). */
    val pendingCount: Int get() = queue.size

    // ════════════════════════════════════════════════════════════════════════
    //  API cũ — giữ nguyên chữ ký, đi qua hàng đợi mới
    // ════════════════════════════════════════════════════════════════════════

    /** Ghi log với user_id và username tường minh (vd: ngay sau login thành công). */
    fun log(
        userId: String,
        username: String,
        action: String,
        details: JsonObject = buildJsonObject {}
    ) {
        cachedUserId = userId
        if (username.isNotBlank()) cachedUsername = username
        enqueue(LogEventCodec.defaultCategory(action), action, details, Level.INFO, null,
            userIdOverride = userId, usernameOverride = username)
    }

    /** Ghi log cho user của session hiện tại (chưa login → giữ lại, gửi sau khi login). */
    fun logCurrent(
        action: String,
        details: JsonObject = buildJsonObject {}
    ) {
        enqueue(LogEventCodec.defaultCategory(action), action, details, Level.INFO, null)
    }

    /** Sự kiện trước đăng nhập — giữ lại cục bộ, gửi kèm lần flush sau khi đăng nhập (pre_login). */
    fun logAnonymous(action: String, details: JsonObject = buildJsonObject {}) {
        val level = if (action == LOGIN_FAILED) Level.WARN else Level.INFO
        enqueue(LogEventCodec.defaultCategory(action), action, details, level, null,
            forceAnonymous = true)
    }

    // ── Helper builders (giữ nguyên) ─────────────────────────────────────────

    fun diagnosticStart(userId: String, username: String, brand: String, model: String) =
        log(userId, username, DIAGNOSTIC_START, buildJsonObject {
            put("brand", brand)
            put("model", model)
        })

    fun diagnosticStop(userId: String, username: String, brand: String, model: String) =
        log(userId, username, DIAGNOSTIC_STOP, buildJsonObject {
            put("brand", brand)
            put("model", model)
        })

    fun activeTestRun(userId: String, username: String, testName: String, result: String) =
        log(userId, username, ACTIVE_TEST_RUN, buildJsonObject {
            put("test", testName)
            put("result", result)
        })

    fun rawExport(userId: String, username: String, frameCount: Int) =
        log(userId, username, RAW_EXPORT, buildJsonObject {
            put("frames", frameCount)
        })

    fun featureOpen(featureName: String) =
        logCurrent(FEATURE_OPEN, buildJsonObject { put("feature", featureName) })

    fun brandSelected(brandName: String) =
        logCurrent(BRAND_SELECTED, buildJsonObject { put("brand", brandName) })

    fun brandComingSoon(brandName: String) =
        logCurrent(BRAND_COMING_SOON, buildJsonObject { put("brand", brandName) })

    fun modelSelected(brandName: String, modelName: String, category: String, years: String) =
        logCurrent(MODEL_SELECTED, buildJsonObject {
            put("brand", brandName)
            put("model", modelName)
            put("category", category)
            put("years", years)
        })

    fun liveDataStart(brandId: String, modelId: String) =
        logCurrent(LIVE_DATA_START, buildJsonObject {
            put("brand", brandId)
            put("model", modelId)
        })

    fun liveDataStop(brandId: String, modelId: String) =
        logCurrent(LIVE_DATA_STOP, buildJsonObject {
            put("brand", brandId)
            put("model", modelId)
        })

    fun dtcRead(brandId: String, modelId: String, dtcCount: Int) =
        logCurrent(DTC_READ, buildJsonObject {
            put("brand", brandId)
            put("model", modelId)
            put("dtc_count", dtcCount)
        })

    fun dtcClear(brandId: String, modelId: String) =
        logCurrent(DTC_CLEAR, buildJsonObject {
            put("brand", brandId)
            put("model", modelId)
        })

    fun activeTest(brandId: String, modelId: String, testName: String) =
        logCurrent(ACTIVE_TEST_RUN, buildJsonObject {
            put("brand", brandId)
            put("model", modelId)
            put("test", testName)
        })

    // ════════════════════════════════════════════════════════════════════════
    //  Nội bộ
    // ════════════════════════════════════════════════════════════════════════

    private fun nowIso(): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .format(Date())

    private fun buildEvent(
        category: String, action: String, details: JsonObject, level: Level, error: String?,
        userId: String?, username: String?,
    ) = LogEvent(
        id = "$appSessionId-${counter.incrementAndGet()}",
        action = action.take(120),
        category = category.lowercase(Locale.ROOT).take(40),
        level = level.name,
        details = details,
        screen = currentScreen,
        clientTs = nowIso(),
        sessionId = appSessionId,
        error = error,
        userId = userId,
        username = username,
    )

    private fun enqueue(
        category: String, action: String, details: JsonObject, level: Level, error: String?,
        userIdOverride: String? = null, usernameOverride: String? = null,
        forceAnonymous: Boolean = false,
    ) {
        try {
            val decision = rateGuard.check("$category/$action", System.currentTimeMillis())
            if (!decision.allowed) return
            val d = if (decision.suppressedBefore > 0)
                JsonObject(details + ("_suppressed" to JsonPrimitive(decision.suppressedBefore)))
            else details
            val uid = if (forceAnonymous) null else userIdOverride ?: cachedUserId
            val uname = if (forceAnonymous) null else usernameOverride ?: cachedUsername
            val e = buildEvent(category, action, d, level, error, uid, uname)
            synchronized(lock) {
                val dropped = queue.add(e)
                if (dropped.isNotEmpty()) {
                    compactNeeded = true
                    val droppedIds = dropped.map { it.id }.toHashSet()
                    unpersisted.removeAll { it.id in droppedIds }
                }
                if (dropped.none { it.id == e.id }) unpersisted.add(e)
            }
            if (level >= Level.WARN) Log.w(TAG, "[$category] $action $d")
            else Log.d(TAG, "[$category] $action")
            if (initialized) {
                writeKick.trySend(Unit)
                if (queue.size >= FlushPolicy.BATCH_SIZE) flushKick.trySend(Unit)
            }
        } catch (t: Throwable) {
            Log.e(TAG, "enqueue failed: ${t.message}")
        }
    }

    private fun persistPending() {
        val s = store ?: return
        if (compactNeeded) {
            val snap = synchronized(lock) { unpersisted.clear(); compactNeeded = false; queue.snapshot() }
            s.rewrite(snap)
            return
        }
        val batch = synchronized(lock) { ArrayList(unpersisted).also { unpersisted.clear() } }
        s.append(batch)
    }

    private fun refreshUser() {
        runCatching {
            val user = supabaseClient.auth.currentUserOrNull()
            cachedUserId = user?.id
            if (user == null) {
                cachedUsername = null
            } else {
                val meta = user.userMetadata?.toString() ?: ""
                val name = Regex(""""username"\s*:\s*"([^"]+)"""").find(meta)?.groupValues?.get(1)
                if (!name.isNullOrBlank()) cachedUsername = name
            }
        }
    }

    private suspend fun flushLoop() {
        var failures = 0
        while (scope.isActive) {
            if (failures == 0) {
                withTimeoutOrNull(FlushPolicy.INTERVAL_MS) { flushKick.receive() }
            } else {
                delay(FlushPolicy.backoffMs(failures))
                while (flushKick.tryReceive().isSuccess) { /* drain */ }
            }
            val ok = flushMutex.withLock { flushAll() }
            failures = if (ok) 0 else (failures + 1).coerceAtMost(30)
        }
    }

    /** @return false khi lỗi mạng/server (cần backoff); true khi xong hoặc chưa đăng nhập. */
    private suspend fun flushAll(): Boolean {
        if (queue.size == 0) return true
        val user = runCatching { supabaseClient.auth.currentUserOrNull() }.getOrNull()
            ?: return true      // chưa đăng nhập → giữ lại, chờ login
        cachedUserId = user.id
        var batches = 0
        while (queue.size > 0 && batches < MAX_BATCHES_PER_TICK) {
            val batch = queue.peek(FlushPolicy.BATCH_SIZE)
            val rows = batch.map { LogEventCodec.toRow(it, user.id, cachedUsername, device) }
            val result = runCatching {
                supabaseClient.postgrest["activity_logs"].insert(rows)
            }
            if (result.isFailure) {
                val e = result.exceptionOrNull()
                val status = (e as? RestException)?.statusCode
                val msg = when (e) {
                    is RestException        -> "HTTP ${e.statusCode}: ${e.error} — ${e.description}"
                    is HttpRequestException -> "Network: ${e.cause?.message ?: e.message}"
                    else                    -> e?.message
                }
                Log.w(TAG, "flush failed (${batch.size} events): $msg")
                // Dòng sai định dạng (400/422…) sẽ không bao giờ thành công → bỏ lô để không kẹt hàng đợi
                if (status != null && status in 400..499 && status !in setOf(401, 403, 408, 429)) {
                    queue.remove(batch.map { it.id })
                    compactNeeded = true
                    persistPending()
                }
                return false
            }
            queue.remove(batch.map { it.id })
            synchronized(lock) { compactNeeded = true }
            batches++
        }
        lastFlushAt = System.currentTimeMillis()
        persistPending()
        Log.d(TAG, "flushed $batches batch(es), pending=${queue.size}")
        return true
    }

    // ── Crash handler ────────────────────────────────────────────────────────
    private fun installCrashHandler() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val details = LogEventCodec.detailsOf(mapOf(
                    "thread" to thread.name,
                    "exception" to throwable.javaClass.name,
                    "message" to throwable.message,
                    "cause" to throwable.cause?.javaClass?.name,
                    "screen" to currentScreen,
                ))
                val e = buildEvent("system", "APP_CRASH", details, Level.ERROR,
                    throwable.stackTraceToString().take(LogEventCodec.MAX_ERROR),
                    cachedUserId, cachedUsername)
                val snap = synchronized(lock) {
                    queue.add(e)
                    unpersisted.clear()
                    queue.snapshot()
                }
                store?.rewrite(snap)      // đồng bộ, trước khi process chết
            } catch (_: Throwable) {
                // không được ném lỗi trong crash handler
            }
            if (previous != null) previous.uncaughtException(thread, throwable)
            else exitProcess(2)
        }
    }

    // ── Vòng đời app: nền / tiền cảnh / thiếu bộ nhớ ──────────────────────────
    private fun registerAppCallbacks(app: Application) {
        app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            private var started = 0
            override fun onActivityStarted(activity: Activity) {
                if (started++ == 0) event("system", "APP_FOREGROUND", level = Level.DEBUG)
            }
            override fun onActivityStopped(activity: Activity) {
                started = (started - 1).coerceAtLeast(0)
                if (started == 0) {
                    event("system", "APP_BACKGROUND", level = Level.DEBUG)
                    flushKick.trySend(Unit)
                }
            }
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
        app.registerComponentCallbacks(object : ComponentCallbacks2 {
            private var lastLowMemAt = 0L
            @Suppress("DEPRECATION")
            override fun onTrimMemory(level: Int) {
                if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL &&
                    level != ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN &&
                    level < ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) {
                    report(level)
                }
            }
            @Deprecated("Deprecated in Java")
            override fun onLowMemory() = report(-1)
            override fun onConfigurationChanged(newConfig: Configuration) {}
            private fun report(level: Int) {
                val now = System.currentTimeMillis()
                if (now - lastLowMemAt < 60_000) return
                lastLowMemAt = now
                val rt = Runtime.getRuntime()
                event("system", "LOW_MEMORY", mapOf(
                    "trim_level" to level,
                    "heap_used_mb" to (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024),
                    "heap_max_mb" to rt.maxMemory() / (1024 * 1024),
                ), Level.WARN)
            }
        })
    }

    private fun buildDevice(context: Context): JsonObject = runCatching {
        val dm = context.resources.displayMetrics
        val cfg = context.resources.configuration
        buildJsonObject {
            put("os", "android")
            put("manufacturer", Build.MANUFACTURER)
            put("model", Build.MODEL)
            put("android", Build.VERSION.RELEASE)
            put("sdk", Build.VERSION.SDK_INT)
            put("app_version", BuildConfig.VERSION_NAME)
            put("build", BuildConfig.VERSION_CODE)
            put("build_type", BuildConfig.BUILD_TYPE)
            put("screen", "${dm.widthPixels}x${dm.heightPixels}@${dm.densityDpi}dpi")
            put("screen_dp", "${cfg.screenWidthDp}x${cfg.screenHeightDp}")
            put("locale", Locale.getDefault().toLanguageTag())
        }
    }.getOrDefault(buildJsonObject { put("os", "android") })
}
