package com.example.bkdiagnostic.obd

import java.util.Locale

/**
 * Giải mã SAE J1979 (OBD-II) mức cơ bản — thuần Kotlin, không phụ thuộc Android.
 * Mode hỗ trợ: 01, 02, 03, 04, 07, 09, 0A.
 */
object J1979 {

    // ════════════════════════════════════════════════════════════════════════
    //  Danh sách mode hiển thị trên màn hình OBD
    // ════════════════════════════════════════════════════════════════════════

    enum class Mode(val sid: Int, val code: String, val title: String, val subtitle: String) {
        CURRENT_DATA(0x01, "01", "Dữ liệu hiện tại", "Live data PID, trạng thái MIL & readiness"),
        FREEZE_FRAME(0x02, "02", "Freeze frame", "Dữ liệu chụp lại lúc phát sinh lỗi"),
        STORED_DTC(0x03, "03", "Mã lỗi đã lưu", "Confirmed DTC — làm sáng đèn MIL"),
        CLEAR_DTC(0x04, "04", "Xoá mã lỗi", "Xoá DTC, freeze frame và readiness"),
        PENDING_DTC(0x07, "07", "Mã lỗi chờ", "Pending DTC — lỗi phát hiện trong chu kỳ hiện tại"),
        VEHICLE_INFO(0x09, "09", "Thông tin xe", "VIN, Calibration ID, CVN, tên ECU"),
        PERMANENT_DTC(0x0A, "0A", "Mã lỗi vĩnh viễn", "Permanent DTC — không xoá được bằng Mode 04"),
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Supported PIDs (01 00 / 01 20 / …, 09 00, 02 00)
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Bitmap 4 byte sau [base] → tập PID được hỗ trợ trong (base+1..base+0x20).
     * Bit 7 của byte A = PID base+1.
     */
    fun parseSupported(base: Int, bitmap: ByteArray): Set<Int> {
        val out = sortedSetOf<Int>()
        for (i in 0 until minOf(4, bitmap.size)) {
            val b = bitmap[i].toInt() and 0xFF
            for (bit in 0 until 8) {
                if (b and (0x80 ushr bit) != 0) out += base + i * 8 + bit + 1
            }
        }
        return out
    }

    // ════════════════════════════════════════════════════════════════════════
    //  PID 01 — MIL, số DTC, readiness
    // ════════════════════════════════════════════════════════════════════════

    data class Monitor(val name: String, val supported: Boolean, val complete: Boolean)

    data class MonitorStatus(
        val milOn: Boolean,
        val dtcCount: Int,
        val compressionIgnition: Boolean,
        val monitors: List<Monitor>,
    )

    fun parseMonitorStatus(a: ByteArray): MonitorStatus? {
        if (a.size < 4) return null
        val A = a[0].toInt() and 0xFF
        val B = a[1].toInt() and 0xFF
        val C = a[2].toInt() and 0xFF
        val D = a[3].toInt() and 0xFF
        val diesel = B and 0x08 != 0
        val mons = mutableListOf(
            // Byte B: bit 0..2 supported, bit 4..6 incomplete
            Monitor("Misfire", B and 0x01 != 0, B and 0x10 == 0),
            Monitor("Hệ thống nhiên liệu", B and 0x02 != 0, B and 0x20 == 0),
            Monitor("Linh kiện (CCM)", B and 0x04 != 0, B and 0x40 == 0),
        )
        val names = if (!diesel) listOf(
            "Bộ xúc tác", "Bộ xúc tác sấy", "Hệ thống bay hơi (EVAP)", "Khí phụ (AIR)",
            "(dự phòng)", "Cảm biến O2", "Sấy cảm biến O2", "EGR / VVT",
        ) else listOf(
            "Xúc tác NMHC", "Xúc tác NOx/SCR", "(dự phòng)", "Áp suất tăng áp",
            "(dự phòng)", "Cảm biến khí thải", "Lọc hạt (DPF)", "EGR / VVT",
        )
        for (bit in 0 until 8) {
            if (names[bit] == "(dự phòng)") continue
            mons += Monitor(names[bit], C and (1 shl bit) != 0, D and (1 shl bit) == 0)
        }
        return MonitorStatus(A and 0x80 != 0, A and 0x7F, diesel, mons)
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Bảng PID Mode 01/02
    // ════════════════════════════════════════════════════════════════════════

    class Pid(
        val pid: Int,
        val name: String,
        val unit: String,
        val bytes: Int,
        val decode: (IntArray) -> String,
    )

    private fun ab(x: IntArray) = x[0] * 256 + x[1]
    private fun num(v: Double, dec: Int = 0) = String.format(Locale.US, "%.${dec}f", v)

    private val FUEL_SYSTEM = mapOf(
        0 to "—", 1 to "Vòng hở (chưa đủ nhiệt)", 2 to "Vòng kín (O2)",
        4 to "Vòng hở (tải/giảm tốc)", 8 to "Vòng hở (lỗi hệ thống)", 16 to "Vòng kín (lỗi cảm biến)",
    )
    private val OBD_STANDARD = mapOf(
        1 to "OBD-II (CARB)", 2 to "OBD (EPA)", 3 to "OBD + OBD-II", 4 to "OBD-I",
        5 to "Không OBD", 6 to "EOBD (Châu Âu)", 7 to "EOBD + OBD-II", 8 to "EOBD + OBD",
        9 to "EOBD + OBD + OBD-II", 10 to "JOBD (Nhật)", 13 to "JOBD + EOBD + OBD-II",
        17 to "EMD", 18 to "EMD+", 19 to "HD OBD-C", 20 to "HD OBD", 21 to "WWH OBD",
        23 to "HD EOBD-I", 25 to "HD EOBD-II", 28 to "OBDBr-1", 29 to "OBDBr-2",
        30 to "KOBD (Hàn Quốc)", 31 to "IOBD I", 32 to "IOBD II", 33 to "HD EOBD-IV",
    )
    private val FUEL_TYPE = mapOf(
        1 to "Xăng", 2 to "Methanol", 3 to "Ethanol", 4 to "Diesel", 5 to "LPG", 6 to "CNG",
        7 to "Propane", 8 to "Điện", 9 to "Bi-fuel xăng", 17 to "Hybrid xăng", 19 to "Hybrid diesel",
        20 to "Hybrid điện", 23 to "Hybrid xăng-điện",
    )

    val PIDS: Map<Int, Pid> = listOf(
        Pid(0x03, "Trạng thái hệ thống nhiên liệu", "", 2) { FUEL_SYSTEM[it[0]] ?: "0x%02X".format(it[0]) },
        Pid(0x04, "Tải động cơ", "%", 1) { num(it[0] * 100.0 / 255, 1) },
        Pid(0x05, "Nhiệt độ nước làm mát", "°C", 1) { num(it[0] - 40.0) },
        Pid(0x06, "Fuel trim ngắn hạn B1", "%", 1) { num((it[0] - 128) * 100.0 / 128, 1) },
        Pid(0x07, "Fuel trim dài hạn B1", "%", 1) { num((it[0] - 128) * 100.0 / 128, 1) },
        Pid(0x08, "Fuel trim ngắn hạn B2", "%", 1) { num((it[0] - 128) * 100.0 / 128, 1) },
        Pid(0x09, "Fuel trim dài hạn B2", "%", 1) { num((it[0] - 128) * 100.0 / 128, 1) },
        Pid(0x0A, "Áp suất nhiên liệu", "kPa", 1) { num(it[0] * 3.0) },
        Pid(0x0B, "Áp suất cổ hút (MAP)", "kPa", 1) { num(it[0].toDouble()) },
        Pid(0x0C, "Tốc độ động cơ", "rpm", 2) { num(ab(it) / 4.0) },
        Pid(0x0D, "Tốc độ xe", "km/h", 1) { num(it[0].toDouble()) },
        Pid(0x0E, "Góc đánh lửa sớm", "°", 1) { num(it[0] / 2.0 - 64, 1) },
        Pid(0x0F, "Nhiệt độ khí nạp", "°C", 1) { num(it[0] - 40.0) },
        Pid(0x10, "Lưu lượng khí nạp (MAF)", "g/s", 2) { num(ab(it) / 100.0, 2) },
        Pid(0x11, "Vị trí bướm ga", "%", 1) { num(it[0] * 100.0 / 255, 1) },
        Pid(0x1C, "Chuẩn OBD của xe", "", 1) { OBD_STANDARD[it[0]] ?: "0x%02X".format(it[0]) },
        Pid(0x1F, "Thời gian từ khi nổ máy", "s", 2) { num(ab(it).toDouble()) },
        Pid(0x21, "Quãng đường khi MIL sáng", "km", 2) { num(ab(it).toDouble()) },
        Pid(0x22, "Áp suất ray nhiên liệu (tương đối)", "kPa", 2) { num(ab(it) * 0.079, 1) },
        Pid(0x23, "Áp suất ray nhiên liệu", "kPa", 2) { num(ab(it) * 10.0) },
        Pid(0x2C, "EGR yêu cầu", "%", 1) { num(it[0] * 100.0 / 255, 1) },
        Pid(0x2F, "Mức nhiên liệu", "%", 1) { num(it[0] * 100.0 / 255, 1) },
        Pid(0x30, "Số lần hâm nóng từ khi xoá lỗi", "", 1) { num(it[0].toDouble()) },
        Pid(0x31, "Quãng đường từ khi xoá lỗi", "km", 2) { num(ab(it).toDouble()) },
        Pid(0x33, "Áp suất khí quyển", "kPa", 1) { num(it[0].toDouble()) },
        Pid(0x3C, "Nhiệt độ xúc tác B1S1", "°C", 2) { num(ab(it) / 10.0 - 40, 1) },
        Pid(0x42, "Điện áp module điều khiển", "V", 2) { num(ab(it) / 1000.0, 2) },
        Pid(0x43, "Tải tuyệt đối", "%", 2) { num(ab(it) * 100.0 / 255, 1) },
        Pid(0x44, "Tỉ lệ tương đương yêu cầu (λ)", "", 2) { num(ab(it) / 32768.0, 3) },
        Pid(0x45, "Vị trí bướm ga tương đối", "%", 1) { num(it[0] * 100.0 / 255, 1) },
        Pid(0x46, "Nhiệt độ môi trường", "°C", 1) { num(it[0] - 40.0) },
        Pid(0x49, "Vị trí bàn đạp ga D", "%", 1) { num(it[0] * 100.0 / 255, 1) },
        Pid(0x4C, "Bướm ga điều khiển", "%", 1) { num(it[0] * 100.0 / 255, 1) },
        Pid(0x4D, "Thời gian chạy khi MIL sáng", "phút", 2) { num(ab(it).toDouble()) },
        Pid(0x4E, "Thời gian từ khi xoá lỗi", "phút", 2) { num(ab(it).toDouble()) },
        Pid(0x51, "Loại nhiên liệu", "", 1) { FUEL_TYPE[it[0]] ?: "0x%02X".format(it[0]) },
        Pid(0x5C, "Nhiệt độ dầu động cơ", "°C", 1) { num(it[0] - 40.0) },
        Pid(0x5E, "Lượng tiêu thụ nhiên liệu", "L/h", 2) { num(ab(it) / 20.0, 2) },
    ).associateBy { it.pid }

    /** Giải mã giá trị PID; [data] = các byte sau PID. Trả về null nếu không biết/thiếu byte. */
    fun decodePid(pid: Int, data: ByteArray): String? {
        val def = PIDS[pid] ?: return null
        if (data.size < def.bytes) return null
        val x = IntArray(def.bytes) { data[it].toInt() and 0xFF }
        val v = runCatching { def.decode(x) }.getOrNull() ?: return null
        return if (def.unit.isEmpty()) v else "$v ${def.unit}"
    }

    fun pidName(pid: Int): String = PIDS[pid]?.name ?: "PID 0x%02X".format(pid)

    /** PID bitmap (00/20/40…) — không hiển thị như live data. */
    fun isSupportBitmapPid(pid: Int) = pid % 0x20 == 0

    // ════════════════════════════════════════════════════════════════════════
    //  DTC (Mode 03 / 07 / 0A, freeze-frame PID 02)
    // ════════════════════════════════════════════════════════════════════════

    /** 2 byte → "P0301". Trả về null cho 00 00 (đệm). */
    fun decodeDtc(hi: Int, lo: Int): String? {
        if (hi == 0 && lo == 0) return null
        val letter = "PCBU"[(hi ushr 6) and 0x03]
        val d1 = (hi ushr 4) and 0x03
        return "%c%d%X%02X".format(letter, d1, hi and 0x0F, lo)
    }

    /**
     * Phản hồi Mode 03/07/0A trên CAN: [SID+0x40][N][DTC1 hi lo]…[DTCn hi lo].
     * Nếu byte đếm không khớp độ dài (ECU cũ không gửi N) → đọc theo cặp sau SID.
     */
    fun parseDtcResponse(resp: ByteArray): List<String> {
        if (resp.size < 2) return emptyList()
        val n = resp[1].toInt() and 0xFF
        val start = if (resp.size - 2 >= n * 2 && (resp.size - 2) % 2 == 0) 2 else 1
        val pairs = if (start == 2) n else (resp.size - 1) / 2
        val out = ArrayList<String>()
        for (i in 0 until pairs) {
            val o = start + i * 2
            if (o + 1 >= resp.size) break
            decodeDtc(resp[o].toInt() and 0xFF, resp[o + 1].toInt() and 0xFF)?.let { out += it }
        }
        return out
    }

    /** Nhóm hệ thống theo ký tự đầu. */
    fun dtcSystem(code: String): String = when (code.firstOrNull()) {
        'P' -> "Powertrain"
        'C' -> "Chassis"
        'B' -> "Body"
        'U' -> "Network"
        else -> ""
    }

    /** Mô tả ngắn cho một số DTC phổ biến (chuẩn SAE J2012). Ngoài bảng → chuỗi rỗng. */
    fun dtcHint(code: String): String = COMMON_DTC[code] ?: when {
        code.startsWith("P030") -> "Bỏ máy (misfire)"
        code.startsWith("P0") && code[2] == '1' -> "Nhóm: đo nhiên liệu / khí nạp"
        code.startsWith("P0") && code[2] == '2' -> "Nhóm: nhiên liệu / khí nạp (kim phun, tăng áp)"
        code.startsWith("P0") && code[2] == '3' -> "Nhóm: đánh lửa / bỏ máy"
        code.startsWith("P0") && code[2] == '4' -> "Nhóm: kiểm soát khí thải phụ"
        code.startsWith("P0") && code[2] == '5' -> "Nhóm: tốc độ xe / không tải"
        code.startsWith("P0") && code[2] == '6' -> "Nhóm: máy tính / mạch ra"
        code.startsWith("P0") && (code[2] == '7' || code[2] == '8' || code[2] == '9') -> "Nhóm: hộp số"
        code.startsWith("U0") -> "Nhóm: mất giao tiếp mạng"
        code.length == 5 && code[1] == '1' -> "Mã riêng của hãng — tra tài liệu OEM"
        else -> ""
    }

    private val COMMON_DTC = mapOf(
        "P0100" to "Mạch cảm biến MAF", "P0101" to "MAF ngoài dải/hiệu suất",
        "P0106" to "MAP ngoài dải/hiệu suất", "P0110" to "Mạch cảm biến nhiệt khí nạp",
        "P0115" to "Mạch cảm biến nhiệt nước", "P0120" to "Mạch cảm biến bướm ga A",
        "P0128" to "Nhiệt độ nước dưới ngưỡng điều nhiệt",
        "P0234" to "Tăng áp quá mức (overboost)", "P0299" to "Tăng áp thấp (underboost)",
        "P0087" to "Áp suất ray nhiên liệu quá thấp", "P0088" to "Áp suất ray nhiên liệu quá cao",
        "P0730" to "Sai tỉ số truyền", "P0715" to "Mạch cảm biến tốc độ trục sơ cấp", "P0130" to "Mạch cảm biến O2 B1S1",
        "P0171" to "Hỗn hợp quá nghèo B1", "P0172" to "Hỗn hợp quá giàu B1",
        "P0300" to "Bỏ máy ngẫu nhiên/nhiều xy-lanh", "P0335" to "Mạch cảm biến trục khuỷu A",
        "P0340" to "Mạch cảm biến trục cam A", "P0400" to "Lưu lượng EGR",
        "P0401" to "Lưu lượng EGR không đủ", "P0420" to "Hiệu suất xúc tác thấp B1",
        "P0440" to "Hệ thống EVAP", "P0455" to "EVAP rò lớn", "P0500" to "Cảm biến tốc độ xe",
        "P0505" to "Hệ thống điều khiển không tải", "P0562" to "Điện áp hệ thống thấp",
        "P0563" to "Điện áp hệ thống cao", "P0600" to "Lỗi liên kết dữ liệu nối tiếp",
        "P0700" to "Hệ thống điều khiển hộp số (có lỗi TCM)", "P2002" to "Hiệu suất DPF thấp B1",
        "P2463" to "Tích tụ muội DPF", "U0001" to "Bus CAN tốc độ cao",
        "U0073" to "Bus điều khiển A tắt", "U0100" to "Mất giao tiếp với ECM/PCM",
        "U0101" to "Mất giao tiếp với TCM", "U0121" to "Mất giao tiếp với ABS",
        "U0140" to "Mất giao tiếp với BCM", "U0155" to "Mất giao tiếp với cụm đồng hồ (IPC)",
    )

    // ════════════════════════════════════════════════════════════════════════
    //  Mode 09 — thông tin xe
    // ════════════════════════════════════════════════════════════════════════

    data class InfoType(val id: Int, val name: String)

    val INFO_TYPES = listOf(
        InfoType(0x02, "VIN"),
        InfoType(0x04, "Calibration ID (CALID)"),
        InfoType(0x06, "Calibration Verification Number (CVN)"),
        InfoType(0x0A, "Tên ECU"),
    )

    /** Phần dữ liệu sau [49][InfoType] (có thể có byte đếm NODI ở đầu). */
    private fun infoBody(resp: ByteArray): ByteArray =
        if (resp.size > 2) resp.copyOfRange(2, resp.size) else ByteArray(0)

    /**
     * VIN: [49 02][01][17 ký tự ASCII]. ECU đời cũ có thể bỏ byte NODI hoặc
     * đệm 00 → lấy 17 ký tự hợp lệ cuối cùng.
     */
    fun parseVin(resp: ByteArray): String? {
        val chars = infoBody(resp)
            .map { (it.toInt() and 0xFF).toChar() }
            .filter { it in '0'..'9' || it in 'A'..'Z' }
            .joinToString("")
        if (chars.length < 17) return null
        return chars.takeLast(17)
    }

    /** CALID: [49 04][N][16 byte ASCII × N]. */
    fun parseCalIds(resp: ByteArray): List<String> {
        val body = infoBody(resp)
        if (body.isEmpty()) return emptyList()
        val n = body[0].toInt() and 0xFF
        val data = if (body.size - 1 == n * 16) body.copyOfRange(1, body.size) else body
        return data.toList().chunked(16).map { chunk ->
            chunk.map { (it.toInt() and 0xFF) }
                .filter { it in 0x20..0x7E }
                .joinToString("") { it.toChar().toString() }
                .trim()
        }.filter { it.isNotEmpty() }
    }

    /** CVN: [49 06][N][4 byte × N] → hex. */
    fun parseCvns(resp: ByteArray): List<String> {
        val body = infoBody(resp)
        if (body.isEmpty()) return emptyList()
        val n = body[0].toInt() and 0xFF
        val data = if (body.size - 1 == n * 4) body.copyOfRange(1, body.size) else body
        return data.toList().chunked(4).filter { it.size == 4 }
            .map { c -> c.joinToString("") { "%02X".format(it) } }
    }

    /** Tên ECU: [49 0A][01][20 byte ASCII], dạng "ECM-EngineControl". */
    fun parseEcuName(resp: ByteArray): String? {
        val body = infoBody(resp)
        val data = if (body.isNotEmpty() && body[0].toInt() == 1 && body.size > 1)
            body.copyOfRange(1, body.size) else body
        val s = data.map { it.toInt() and 0xFF }
            .map { if (it == 0) ' ' else if (it in 0x20..0x7E) it.toChar() else ' ' }
            .joinToString("").trim().replace(Regex("\\s+"), " ")
        if (s.isEmpty()) return null
        // Định dạng J1979: "ECM\0-EngineControl" → "ECM (EngineControl)"
        val m = Regex("^(\\S+)\\s*-\\s*(.+)$").find(s)
        return if (m != null) "${m.groupValues[1]} (${m.groupValues[2]})" else s
    }

    /** Tên mặc định theo ID phản hồi (ISO 15765-4 khuyến nghị). */
    fun defaultEcuName(responseId: Int): String = when (responseId) {
        0x7E8 -> "ECM/PCM (động cơ)"
        0x7E9 -> "TCM (hộp số)"
        0x7EA -> "ECU #3"
        else -> "ECU #%d".format(responseId - 0x7E8 + 1)
    }

    // ════════════════════════════════════════════════════════════════════════
    //  NRC (ISO 14229 / J1979)
    // ════════════════════════════════════════════════════════════════════════

    fun nrcText(nrc: Int): String = when (nrc) {
        0x10 -> "generalReject"
        0x11 -> "serviceNotSupported — ECU không hỗ trợ mode này"
        0x12 -> "subFunctionNotSupported — không hỗ trợ PID/InfoType"
        0x13 -> "incorrectMessageLength"
        0x21 -> "busyRepeatRequest — ECU bận, thử lại"
        0x22 -> "conditionsNotCorrect — điều kiện chưa đúng (vd động cơ đang chạy)"
        0x31 -> "requestOutOfRange"
        0x33 -> "securityAccessDenied"
        0x78 -> "responsePending — ECU đang xử lý"
        else -> "NRC 0x%02X".format(nrc)
    }
}
