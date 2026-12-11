package com.example.bkdiagnostic.activitylog

import java.io.File

/**
 * Hàng đợi sự kiện trong bộ nhớ, có giới hạn kích thước.
 * Khi đầy: bỏ sự kiện cũ nhất theo thứ tự ưu tiên DEBUG → INFO → WARN → ERROR
 * (giữ lỗi lâu nhất có thể). Thread-safe.
 */
class LogQueue(val maxSize: Int = 2_000) {

    private val items = ArrayDeque<LogEvent>()
    private val ids = HashSet<String>()

    /** Tổng số sự kiện đã bỏ do đầy hàng đợi (từ lúc khởi tạo). */
    @Volatile var droppedCount: Long = 0
        private set

    val size: Int @Synchronized get() = items.size

    /** Thêm 1 sự kiện. Trả về các sự kiện bị bỏ để giữ đúng giới hạn. */
    @Synchronized
    fun add(e: LogEvent): List<LogEvent> {
        if (!ids.add(e.id)) return emptyList()
        items.addLast(e)
        return trim()
    }

    /** Thêm nhiều sự kiện (vd: đọc lại từ file) — bỏ trùng id, giữ thứ tự. */
    @Synchronized
    fun addAll(list: List<LogEvent>): List<LogEvent> {
        list.forEach { if (ids.add(it.id)) items.addLast(it) }
        return trim()
    }

    /** Lấy tối đa [n] sự kiện đầu hàng (không xoá). */
    @Synchronized
    fun peek(n: Int): List<LogEvent> = items.take(n)

    /** Xoá các sự kiện đã gửi thành công. */
    @Synchronized
    fun remove(sentIds: Collection<String>) {
        if (sentIds.isEmpty()) return
        val set = sentIds.toHashSet()
        items.removeAll { it.id in set }
        ids.removeAll(set)
    }

    @Synchronized
    fun snapshot(): List<LogEvent> = items.toList()

    private fun trim(): List<LogEvent> {
        if (items.size <= maxSize) return emptyList()
        val dropped = ArrayList<LogEvent>()
        for (lvl in DROP_ORDER) {
            if (items.size <= maxSize) break
            val it = items.iterator()
            while (items.size > maxSize && it.hasNext()) {
                val e = it.next()
                if (e.level == lvl) { it.remove(); ids.remove(e.id); dropped += e }
            }
        }
        // level lạ (không thuộc DROP_ORDER) — bỏ cũ nhất
        while (items.size > maxSize) {
            val e = items.removeFirst(); ids.remove(e.id); dropped += e
        }
        droppedCount += dropped.size
        return dropped
    }

    companion object {
        val DROP_ORDER = listOf("DEBUG", "INFO", "WARN", "ERROR")
    }
}

/** Chính sách gửi theo lô + backoff khi lỗi mạng. */
object FlushPolicy {
    const val BATCH_SIZE = 50
    const val INTERVAL_MS = 5_000L
    const val MAX_BACKOFF_MS = 5 * 60_000L

    fun shouldFlush(queued: Int, msSinceLastFlush: Long): Boolean =
        queued >= BATCH_SIZE || (queued > 0 && msSinceLastFlush >= INTERVAL_MS)

    /** attempt = số lần thất bại liên tiếp (1,2,3…) → 5s, 10s, 20s … tối đa 5 phút. */
    fun backoffMs(attempt: Int): Long {
        if (attempt <= 0) return INTERVAL_MS
        val shift = (attempt - 1).coerceAtMost(16)
        return (INTERVAL_MS shl shift).coerceAtMost(MAX_BACKOFF_MS)
    }
}

/**
 * Chặn bão log: tối đa [maxPerWindow] sự kiện cùng key trong [windowMs].
 * Sự kiện kế tiếp được phép sẽ mang theo số sự kiện đã bị chặn.
 */
class RateGuard(private val maxPerWindow: Int = 30, private val windowMs: Long = 10_000) {

    data class Decision(val allowed: Boolean, val suppressedBefore: Int)

    private class Bucket(var windowStart: Long, var count: Int, var suppressed: Int)

    private val buckets = HashMap<String, Bucket>()

    @Synchronized
    fun check(key: String, nowMs: Long): Decision {
        val b = buckets.getOrPut(key) { Bucket(nowMs, 0, 0) }
        if (nowMs - b.windowStart >= windowMs) { b.windowStart = nowMs; b.count = 0 }
        if (b.count >= maxPerWindow) { b.suppressed++; return Decision(false, 0) }
        b.count++
        val s = b.suppressed
        b.suppressed = 0
        if (buckets.size > 500) buckets.entries.removeAll { nowMs - it.value.windowStart > windowMs * 6 }
        return Decision(true, s)
    }
}

/**
 * Lưu hàng đợi ra file JSON-lines (filesDir) để không mất log khi offline / bị kill / crash.
 * append = ghi thêm; rewrite = nén lại bằng ảnh chụp hàng đợi hiện tại.
 */
class LogFileStore(private val file: File, private val maxBytes: Long = 4L * 1024 * 1024) {

    @Synchronized
    fun append(events: List<LogEvent>) {
        if (events.isEmpty()) return
        runCatching {
            file.parentFile?.mkdirs()
            if (file.length() > maxBytes) return@runCatching   // sẽ được rewrite (nén) ở lần flush tới
            file.appendText(events.joinToString("") { LogEventCodec.encode(it) + "\n" })
        }
    }

    @Synchronized
    fun rewrite(events: List<LogEvent>) {
        runCatching {
            file.parentFile?.mkdirs()
            val tmp = File(file.parentFile, file.name + ".tmp")
            tmp.writeText(events.joinToString("") { LogEventCodec.encode(it) + "\n" })
            if (!tmp.renameTo(file)) {
                file.delete()
                tmp.renameTo(file)
            }
        }
    }

    /** Đọc lại hàng đợi; dòng hỏng bị bỏ qua, trùng id bị bỏ. */
    @Synchronized
    fun load(): List<LogEvent> {
        if (!file.exists()) return emptyList()
        return runCatching {
            val seen = HashSet<String>()
            file.readLines().mapNotNull { LogEventCodec.decode(it) }.filter { seen.add(it.id) }
        }.getOrDefault(emptyList())
    }
}
