package com.example.bkdiagnostic.communication

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * Sổ đăng ký các luồng đang phát CAN liên tục (Active Test icon, gauge, gear,
 * CAN Sender lặp…). Màn OBD gọi [stopAll] khi vào để bus chỉ còn request
 * chẩn đoán — tránh frame giả lập chen vào phiên ISO-TP và tránh cụm đồng hồ
 * hiển thị sai trong lúc đọc lỗi.
 *
 * ViewModel đăng ký trong init, huỷ đăng ký trong onCleared.
 */
object ActiveTransmitters {

    class Handle internal constructor(internal val key: Long)

    private val seq = AtomicLong(0)
    private val stoppers = ConcurrentHashMap<Long, Pair<String, () -> Unit>>()

    fun register(name: String, stop: () -> Unit): Handle {
        val h = Handle(seq.incrementAndGet())
        stoppers[h.key] = name to stop
        return h
    }

    fun unregister(handle: Handle) {
        stoppers.remove(handle.key)
    }

    /** Dừng mọi luồng phát; trả về tên các nguồn đã dừng (để log). */
    fun stopAll(): List<String> = stoppers.values.map { (name, stop) ->
        runCatching { stop() }
        name
    }
}
