package com.example.bkdiagnostic.obd

/**
 * ISO 15765-2 (ISO-TP) tối giản cho OBD-II trên CAN 11-bit, dữ liệu 8 byte.
 *
 *  PCI (nibble cao byte 0):
 *    0 = Single Frame   [0L][data…]            L = 1..7
 *    1 = First Frame    [1L LL][data ×6]       độ dài 12 bit (8..4095)
 *    2 = Consecutive    [2N][data ×7]          N = sequence 1..F,0,1…
 *    3 = Flow Control   [3S][BS][STmin]        S: 0 = CTS, 1 = Wait, 2 = Overflow
 *
 * Request OBD luôn ≤ 7 byte → chỉ cần gửi Single Frame. Phía nhận phải ráp
 * First Frame + Consecutive (VIN 20 byte, CALID, nhiều DTC…).
 */
object IsoTp {

    /** Byte đệm cho phần trống của frame 8 byte. */
    const val PAD: Byte = 0x00

    /** Flow Control gửi cho ECU: CTS, BS = 0 (gửi hết), STmin = 10 ms. */
    val FLOW_CONTROL_CTS: ByteArray = byteArrayOf(0x30, 0x00, 0x0A, PAD, PAD, PAD, PAD, PAD)

    fun singleFrame(payload: ByteArray): ByteArray {
        require(payload.size in 1..7) { "Single Frame holds 1..7 bytes (got ${payload.size})" }
        val out = ByteArray(8) { PAD }
        out[0] = payload.size.toByte()
        payload.copyInto(out, 1)
        return out
    }

    /** Kết quả khi nạp 1 frame vào [Receiver]. */
    sealed class Event {
        /** Đã ráp xong 1 thông điệp. */
        class Complete(val payload: ByteArray) : Event()
        /** Nhận First Frame — phía gọi phải gửi Flow Control ngay. */
        object NeedFlowControl : Event()
        /** Consecutive Frame hợp lệ, chưa đủ. */
        object InProgress : Event()
        /** Lỗi chuỗi (sai SN, CF lạc…) — thông điệp bị huỷ. */
        class Error(val reason: String) : Event()
        /** Frame không phải ISO-TP mong đợi (FC từ ECU, frame rỗng…) — bỏ qua. */
        object Ignored : Event()
    }

    /** Bộ ráp thông điệp cho MỘT địa chỉ nguồn (1 ECU). Không thread-safe. */
    class Receiver {
        private var buf: ByteArray? = null
        private var expected = 0
        private var filled = 0
        private var nextSn = 1

        val isBusy: Boolean get() = buf != null

        fun reset() {
            buf = null; expected = 0; filled = 0; nextSn = 1
        }

        fun feed(data: ByteArray): Event {
            if (data.isEmpty()) return Event.Ignored
            val pci = (data[0].toInt() and 0xF0) ushr 4
            return when (pci) {
                0x0 -> {
                    val len = data[0].toInt() and 0x0F
                    if (len == 0 || len > 7 || len > data.size - 1) {
                        Event.Error("Single Frame has invalid length ($len)")
                    } else {
                        if (isBusy) reset()  // SF chen ngang → bỏ thông điệp dở
                        Event.Complete(data.copyOfRange(1, 1 + len))
                    }
                }
                0x1 -> {
                    if (data.size < 2) return Event.Error("First Frame too short")
                    val len = ((data[0].toInt() and 0x0F) shl 8) or (data[1].toInt() and 0xFF)
                    if (len < 8) return Event.Error("First Frame length $len < 8")
                    val b = ByteArray(len)
                    val n = minOf(6, data.size - 2, len)
                    data.copyInto(b, 0, 2, 2 + n)
                    buf = b; expected = len; filled = n; nextSn = 1
                    Event.NeedFlowControl
                }
                0x2 -> {
                    val b = buf ?: return Event.Ignored  // CF không có FF trước → bỏ
                    val sn = data[0].toInt() and 0x0F
                    if (sn != nextSn) {
                        reset()
                        return Event.Error("CF out of order: expected $nextSn, got $sn")
                    }
                    val n = minOf(7, data.size - 1, expected - filled)
                    data.copyInto(b, filled, 1, 1 + n)
                    filled += n
                    nextSn = (nextSn + 1) and 0x0F
                    if (filled >= expected) {
                        reset()
                        Event.Complete(b)
                    } else Event.InProgress
                }
                else -> Event.Ignored  // 0x3 FC từ ECU (không gửi multi-frame) hoặc rác
            }
        }
    }
}
