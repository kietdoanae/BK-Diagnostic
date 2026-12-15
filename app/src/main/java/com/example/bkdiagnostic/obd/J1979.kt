package com.example.bkdiagnostic.obd

import java.util.Locale

/**
 * Giải mã SAE J1979 (OBD-II) mức cơ bản — thuần Kotlin, không phụ thuộc Android.
 * Mode hỗ trợ: 01, 02, 03, 04, 07, 09, 0A. Mọi chữ hiển thị bằng tiếng Anh.
 */
object J1979 {

    // ════════════════════════════════════════════════════════════════════════
    //  Danh sách mode hiển thị trên màn hình OBD
    // ════════════════════════════════════════════════════════════════════════

    enum class Mode(val sid: Int, val code: String, val title: String, val subtitle: String) {
        CURRENT_DATA(0x01, "01", "Live Data", "Live PIDs, MIL status & readiness"),
        FREEZE_FRAME(0x02, "02", "Freeze Frame", "Data captured when the DTC was set"),
        STORED_DTC(0x03, "03", "Stored DTCs", "Confirmed DTCs that turn on the MIL"),
        CLEAR_DTC(0x04, "04", "Clear DTCs", "Clear DTCs, freeze frame and readiness"),
        PENDING_DTC(0x07, "07", "Pending DTCs", "Detected in the current drive cycle"),
        VEHICLE_INFO(0x09, "09", "Vehicle Info", "VIN, CALID, CVN, ECU name"),
        PERMANENT_DTC(0x0A, "0A", "Permanent DTCs", "Not cleared by Mode 04"),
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
    //  PID 01 / 41 — MIL, DTC count, readiness monitors
    // ════════════════════════════════════════════════════════════════════════

    data class Monitor(val name: String, val supported: Boolean, val complete: Boolean)

    data class MonitorStatus(
        val milOn: Boolean,
        val dtcCount: Int,
        val compressionIgnition: Boolean,
        val monitors: List<Monitor>,
    )

    private const val SPARE = "(reserved)"

    /** [a] = 4 byte A B C D của PID 01 (PID 41 cùng bố cục, byte A dự phòng). */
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
            Monitor("Fuel System", B and 0x02 != 0, B and 0x20 == 0),
            Monitor("Components", B and 0x04 != 0, B and 0x40 == 0),
        )
        val names = if (!diesel) listOf(
            "Catalyst", "Heated Catalyst", "EVAP System", "Secondary Air",
            SPARE, "O2 Sensor", "O2 Sensor Heater", "EGR / VVT",
        ) else listOf(
            "NMHC Catalyst", "NOx/SCR Monitor", SPARE, "Boost Pressure",
            SPARE, "Exhaust Gas Sensor", "PM Filter", "EGR / VVT",
        )
        for (bit in 0 until 8) {
            if (names[bit] == SPARE) continue
            mons += Monitor(names[bit], C and (1 shl bit) != 0, D and (1 shl bit) == 0)
        }
        return MonitorStatus(A and 0x80 != 0, A and 0x7F, diesel, mons)
    }

    private fun monitorSummary(x: IntArray, withMil: Boolean): String {
        val st = parseMonitorStatus(ByteArray(4) { x[it].toByte() }) ?: return "—"
        val sup = st.monitors.filter { it.supported }
        val done = sup.count { it.complete }
        val ready = "ready $done/${sup.size}"
        return if (withMil) "MIL ${if (st.milOn) "ON" else "OFF"}, ${st.dtcCount} DTC, $ready" else ready
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Bảng PID Mode 01/02 (SAE J1979 / ISO 15031-5)
    // ════════════════════════════════════════════════════════════════════════

    class Pid(
        val pid: Int,
        val name: String,
        val unit: String,
        val bytes: Int,
        val decode: (IntArray) -> String,
    )

    private fun ab(x: IntArray) = x[0] * 256 + x[1]
    private fun cd(x: IntArray) = x[2] * 256 + x[3]
    private fun s16(v: Int) = if (v >= 0x8000) v - 0x10000 else v
    private fun num(v: Double, dec: Int = 0) = String.format(Locale.US, "%.${dec}f", v)
    private fun pct(a: Int) = num(a * 100.0 / 255, 1)
    private fun trim(a: Int) = num((a - 128) * 100.0 / 128, 1)
    private fun hexBytes(x: IntArray) = x.joinToString(" ") { "%02X".format(it) }

    private val FUEL_SYSTEM = mapOf(
        0 to "Not present", 1 to "OL (warming up)", 2 to "CL (O2 feedback)",
        4 to "OL (load/decel)", 8 to "OL (system fault)", 16 to "CL (sensor fault)",
    )
    private val OBD_STANDARD = mapOf(
        1 to "OBD-II (CARB)", 2 to "OBD (EPA)", 3 to "OBD + OBD-II", 4 to "OBD-I",
        5 to "Not OBD compliant", 6 to "EOBD (Europe)", 7 to "EOBD + OBD-II", 8 to "EOBD + OBD",
        9 to "EOBD + OBD + OBD-II", 10 to "JOBD (Japan)", 11 to "JOBD + OBD-II", 12 to "JOBD + EOBD",
        13 to "JOBD + EOBD + OBD-II", 17 to "EMD", 18 to "EMD+", 19 to "HD OBD-C", 20 to "HD OBD",
        21 to "WWH OBD", 23 to "HD EOBD-I", 24 to "HD EOBD-I N", 25 to "HD EOBD-II", 26 to "HD EOBD-II N",
        28 to "OBDBr-1", 29 to "OBDBr-2", 30 to "KOBD (Korea)", 31 to "IOBD I", 32 to "IOBD II",
        33 to "HD EOBD-IV",
    )
    private val FUEL_TYPE = mapOf(
        1 to "Gasoline", 2 to "Methanol", 3 to "Ethanol", 4 to "Diesel", 5 to "LPG", 6 to "CNG",
        7 to "Propane", 8 to "Electric", 9 to "Bifuel gasoline", 10 to "Bifuel methanol",
        11 to "Bifuel ethanol", 12 to "Bifuel LPG", 13 to "Bifuel CNG", 14 to "Bifuel propane",
        15 to "Bifuel electric", 16 to "Bifuel electric/combustion", 17 to "Hybrid gasoline",
        18 to "Hybrid ethanol", 19 to "Hybrid diesel", 20 to "Hybrid electric",
        21 to "Hybrid electric/combustion", 22 to "Hybrid regenerative", 23 to "Bifuel diesel",
    )

    private fun fuelSystem(x: IntArray): String {
        val a = FUEL_SYSTEM[x[0]] ?: "0x%02X".format(x[0])
        return if (x.size > 1 && x[1] != 0) "$a / ${FUEL_SYSTEM[x[1]] ?: "0x%02X".format(x[1])}" else a
    }

    private fun secondaryAir(a: Int) = when (a) {
        1 -> "Upstream"; 2 -> "Downstream of catalyst"; 4 -> "Outside air / off"
        8 -> "Pump on for diagnostics"; else -> "0x%02X".format(a)
    }

    /** PID 13: 2 bank × 4 sensor; PID 1D: 4 bank × 2 sensor. */
    private fun o2Present(a: Int, fourBanks: Boolean): String {
        val list = (0 until 8).filter { a and (1 shl it) != 0 }.map {
            if (fourBanks) "B${it / 2 + 1}S${it % 2 + 1}" else "B${it / 4 + 1}S${it % 4 + 1}"
        }
        return list.joinToString(" ").ifEmpty { "None" }
    }

    /** O2 dải hẹp: A = điện áp (0.005 V/bit), B = STFT (0xFF = cảm biến không dùng cho trim). */
    private fun o2Narrow(x: IntArray): String {
        val v = num(x[0] / 200.0, 3) + " V"
        return if (x[1] == 0xFF) v else "$v, STFT ${trim(x[1])} %"
    }

    private fun o2Name(pid: Int, base: Int, what: String): String {
        val i = pid - base
        return "O2 B${i / 4 + 1}S${i % 4 + 1} $what"
    }

    private val PID_LIST: List<Pid> = buildList {
        add(Pid(0x01, "Monitor Status Since DTCs Cleared", "", 4) { monitorSummary(it, withMil = true) })
        add(Pid(0x02, "DTC That Caused Freeze Frame", "", 2) { decodeDtc(it[0], it[1]) ?: "None" })
        add(Pid(0x03, "Fuel System Status", "", 2) { fuelSystem(it) })
        add(Pid(0x04, "Calculated Engine Load", "%", 1) { pct(it[0]) })
        add(Pid(0x05, "Engine Coolant Temperature", "°C", 1) { num(it[0] - 40.0) })
        add(Pid(0x06, "Short Term Fuel Trim B1", "%", 1) { trim(it[0]) })
        add(Pid(0x07, "Long Term Fuel Trim B1", "%", 1) { trim(it[0]) })
        add(Pid(0x08, "Short Term Fuel Trim B2", "%", 1) { trim(it[0]) })
        add(Pid(0x09, "Long Term Fuel Trim B2", "%", 1) { trim(it[0]) })
        add(Pid(0x0A, "Fuel Pressure", "kPa", 1) { num(it[0] * 3.0) })
        add(Pid(0x0B, "Intake Manifold Pressure (MAP)", "kPa", 1) { num(it[0].toDouble()) })
        add(Pid(0x0C, "Engine Speed", "rpm", 2) { num(ab(it) / 4.0) })
        add(Pid(0x0D, "Vehicle Speed", "km/h", 1) { num(it[0].toDouble()) })
        add(Pid(0x0E, "Timing Advance", "°", 1) { num(it[0] / 2.0 - 64, 1) })
        add(Pid(0x0F, "Intake Air Temperature", "°C", 1) { num(it[0] - 40.0) })
        add(Pid(0x10, "Mass Air Flow (MAF)", "g/s", 2) { num(ab(it) / 100.0, 2) })
        add(Pid(0x11, "Throttle Position", "%", 1) { pct(it[0]) })
        add(Pid(0x12, "Commanded Secondary Air Status", "", 1) { secondaryAir(it[0]) })
        add(Pid(0x13, "O2 Sensors Present (2 banks)", "", 1) { o2Present(it[0], fourBanks = false) })
        for (p in 0x14..0x1B) add(Pid(p, o2Name(p, 0x14, "Voltage / STFT"), "", 2) { o2Narrow(it) })
        add(Pid(0x1C, "OBD Standard", "", 1) { OBD_STANDARD[it[0]] ?: "0x%02X".format(it[0]) })
        add(Pid(0x1D, "O2 Sensors Present (4 banks)", "", 1) { o2Present(it[0], fourBanks = true) })
        add(Pid(0x1E, "Auxiliary Input Status", "", 1) { if (it[0] and 0x01 != 0) "PTO active" else "PTO inactive" })
        add(Pid(0x1F, "Run Time Since Engine Start", "s", 2) { num(ab(it).toDouble()) })
        add(Pid(0x21, "Distance Traveled with MIL On", "km", 2) { num(ab(it).toDouble()) })
        add(Pid(0x22, "Fuel Rail Pressure (rel. vacuum)", "kPa", 2) { num(ab(it) * 0.079, 1) })
        add(Pid(0x23, "Fuel Rail Gauge Pressure", "kPa", 2) { num(ab(it) * 10.0) })
        for (p in 0x24..0x2B) add(Pid(p, o2Name(p, 0x24, "Lambda / Voltage"), "", 4) {
            "λ ${num(ab(it) * 2.0 / 65536, 3)}, ${num(cd(it) * 8.0 / 65536, 3)} V"
        })
        add(Pid(0x2C, "Commanded EGR", "%", 1) { pct(it[0]) })
        add(Pid(0x2D, "EGR Error", "%", 1) { trim(it[0]) })
        add(Pid(0x2E, "Commanded Evaporative Purge", "%", 1) { pct(it[0]) })
        add(Pid(0x2F, "Fuel Tank Level", "%", 1) { pct(it[0]) })
        add(Pid(0x30, "Warm-ups Since DTCs Cleared", "", 1) { num(it[0].toDouble()) })
        add(Pid(0x31, "Distance Since DTCs Cleared", "km", 2) { num(ab(it).toDouble()) })
        add(Pid(0x32, "EVAP System Vapor Pressure", "Pa", 2) { num(s16(ab(it)) / 4.0, 2) })
        add(Pid(0x33, "Barometric Pressure", "kPa", 1) { num(it[0].toDouble()) })
        for (p in 0x34..0x3B) add(Pid(p, o2Name(p, 0x34, "Lambda / Current"), "", 4) {
            "λ ${num(ab(it) * 2.0 / 65536, 3)}, ${num(cd(it) / 256.0 - 128, 2)} mA"
        })
        add(Pid(0x3C, "Catalyst Temperature B1S1", "°C", 2) { num(ab(it) / 10.0 - 40, 1) })
        add(Pid(0x3D, "Catalyst Temperature B2S1", "°C", 2) { num(ab(it) / 10.0 - 40, 1) })
        add(Pid(0x3E, "Catalyst Temperature B1S2", "°C", 2) { num(ab(it) / 10.0 - 40, 1) })
        add(Pid(0x3F, "Catalyst Temperature B2S2", "°C", 2) { num(ab(it) / 10.0 - 40, 1) })
        add(Pid(0x41, "Monitor Status This Drive Cycle", "", 4) { monitorSummary(it, withMil = false) })
        add(Pid(0x42, "Control Module Voltage", "V", 2) { num(ab(it) / 1000.0, 2) })
        add(Pid(0x43, "Absolute Load Value", "%", 2) { num(ab(it) * 100.0 / 255, 1) })
        add(Pid(0x44, "Commanded Air-Fuel Equivalence Ratio", "λ", 2) { num(ab(it) * 2.0 / 65536, 3) })
        add(Pid(0x45, "Relative Throttle Position", "%", 1) { pct(it[0]) })
        add(Pid(0x46, "Ambient Air Temperature", "°C", 1) { num(it[0] - 40.0) })
        add(Pid(0x47, "Absolute Throttle Position B", "%", 1) { pct(it[0]) })
        add(Pid(0x48, "Absolute Throttle Position C", "%", 1) { pct(it[0]) })
        add(Pid(0x49, "Accelerator Pedal Position D", "%", 1) { pct(it[0]) })
        add(Pid(0x4A, "Accelerator Pedal Position E", "%", 1) { pct(it[0]) })
        add(Pid(0x4B, "Accelerator Pedal Position F", "%", 1) { pct(it[0]) })
        add(Pid(0x4C, "Commanded Throttle Actuator", "%", 1) { pct(it[0]) })
        add(Pid(0x4D, "Time Run with MIL On", "min", 2) { num(ab(it).toDouble()) })
        add(Pid(0x4E, "Time Since DTCs Cleared", "min", 2) { num(ab(it).toDouble()) })
        add(Pid(0x4F, "Max Lambda / O2 V / O2 mA / MAP", "", 4) {
            "λ ${it[0]}, ${it[1]} V, ${it[2]} mA, ${it[3] * 10} kPa"
        })
        add(Pid(0x50, "Max Mass Air Flow", "g/s", 4) { num(it[0] * 10.0) })
        add(Pid(0x51, "Fuel Type", "", 1) { FUEL_TYPE[it[0]] ?: "0x%02X".format(it[0]) })
        add(Pid(0x52, "Ethanol Fuel", "%", 1) { pct(it[0]) })
        add(Pid(0x53, "Absolute EVAP Vapor Pressure", "kPa", 2) { num(ab(it) / 200.0, 3) })
        add(Pid(0x54, "EVAP System Vapor Pressure", "Pa", 2) { num(s16(ab(it)).toDouble()) })
        add(Pid(0x55, "Short Term Secondary O2 Trim B1/B3", "%", 1) { trim(it[0]) })
        add(Pid(0x56, "Long Term Secondary O2 Trim B1/B3", "%", 1) { trim(it[0]) })
        add(Pid(0x57, "Short Term Secondary O2 Trim B2/B4", "%", 1) { trim(it[0]) })
        add(Pid(0x58, "Long Term Secondary O2 Trim B2/B4", "%", 1) { trim(it[0]) })
        add(Pid(0x59, "Fuel Rail Absolute Pressure", "kPa", 2) { num(ab(it) * 10.0) })
        add(Pid(0x5A, "Relative Accelerator Pedal Position", "%", 1) { pct(it[0]) })
        add(Pid(0x5B, "Hybrid Battery Pack Remaining Life", "%", 1) { pct(it[0]) })
        add(Pid(0x5C, "Engine Oil Temperature", "°C", 1) { num(it[0] - 40.0) })
        add(Pid(0x5D, "Fuel Injection Timing", "°", 2) { num(ab(it) / 128.0 - 210, 2) })
        add(Pid(0x5E, "Engine Fuel Rate", "L/h", 2) { num(ab(it) / 20.0, 2) })
        add(Pid(0x5F, "Emission Requirements", "", 1) { "0x%02X".format(it[0]) })
        add(Pid(0x61, "Driver's Demand Engine Torque", "%", 1) { num(it[0] - 125.0) })
        add(Pid(0x62, "Actual Engine Torque", "%", 1) { num(it[0] - 125.0) })
        add(Pid(0x63, "Engine Reference Torque", "Nm", 2) { num(ab(it).toDouble()) })
        add(Pid(0x64, "Engine Percent Torque Data", "%", 5) {
            "idle ${it[0] - 125}, p1 ${it[1] - 125}, p2 ${it[2] - 125}, p3 ${it[3] - 125}, p4 ${it[4] - 125}"
        })
        add(Pid(0x65, "Auxiliary Input / Output", "", 2) { hexBytes(it) })
        add(Pid(0x66, "Mass Air Flow Sensor A", "g/s", 3) { num((it[1] * 256 + it[2]) / 32.0, 2) })
        add(Pid(0x67, "Engine Coolant Temperature Sensor 1", "°C", 2) { num(it[1] - 40.0) })
        add(Pid(0x68, "Intake Air Temperature Sensor 1", "°C", 2) { num(it[1] - 40.0) })
        add(Pid(0xA6, "Odometer", "km", 4) {
            num(((it[0].toLong() shl 24) or (it[1].toLong() shl 16) or (it[2].toLong() shl 8) or it[3].toLong()) / 10.0, 1)
        })
    }

    val PIDS: Map<Int, Pid> = PID_LIST.associateBy { it.pid }

    /** Giải mã giá trị PID; [data] = các byte sau PID. Trả về null nếu không biết/thiếu byte. */
    fun decodePid(pid: Int, data: ByteArray): String? {
        val def = PIDS[pid] ?: return null
        if (data.size < def.bytes) return null
        val x = IntArray(def.bytes) { data[it].toInt() and 0xFF }
        val v = runCatching { def.decode(x) }.getOrNull() ?: return null
        return if (def.unit.isEmpty()) v else "$v ${def.unit}"
    }

    fun pidName(pid: Int): String = PIDS[pid]?.name ?: "PID 0x%02X (manufacturer/other)".format(pid)

    /** PID bitmap (00/20/40…) — không hiển thị như live data. */
    fun isSupportBitmapPid(pid: Int) = pid % 0x20 == 0

    // ════════════════════════════════════════════════════════════════════════
    //  DTC (Mode 03 / 07 / 0A, freeze-frame PID 02)
    // ════════════════════════════════════════════════════════════════════════

    /** 2 byte → "P0301". Trả về null cho 00 00 (đệm / không có lỗi). */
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

    /** Mô tả ngắn cho một số DTC phổ biến (SAE J2012). Ngoài bảng → mô tả theo nhóm. */
    fun dtcHint(code: String): String = COMMON_DTC[code] ?: when {
        code.startsWith("P030") -> "Misfire detected"
        code.startsWith("P0") && code[2] == '1' -> "Group: fuel and air metering"
        code.startsWith("P0") && code[2] == '2' -> "Group: fuel and air metering (injectors, boost)"
        code.startsWith("P0") && code[2] == '3' -> "Group: ignition system / misfire"
        code.startsWith("P0") && code[2] == '4' -> "Group: auxiliary emission controls"
        code.startsWith("P0") && code[2] == '5' -> "Group: vehicle speed / idle control"
        code.startsWith("P0") && code[2] == '6' -> "Group: computer and output circuits"
        code.startsWith("P0") && (code[2] == '7' || code[2] == '8' || code[2] == '9') -> "Group: transmission"
        code.startsWith("U0") -> "Group: network communication lost"
        code.length == 5 && code[1] == '1' -> "Manufacturer-specific code — see OEM service data"
        else -> ""
    }

    private val COMMON_DTC = mapOf(
        "P0100" to "MAF sensor circuit", "P0101" to "MAF sensor range/performance",
        "P0106" to "MAP sensor range/performance", "P0110" to "IAT sensor circuit",
        "P0115" to "ECT sensor circuit", "P0120" to "Throttle position sensor A circuit",
        "P0128" to "Coolant temperature below thermostat regulating temperature",
        "P0234" to "Turbo/supercharger overboost", "P0299" to "Turbo/supercharger underboost",
        "P0087" to "Fuel rail pressure too low", "P0088" to "Fuel rail pressure too high",
        "P0730" to "Incorrect gear ratio", "P0715" to "Input/turbine speed sensor circuit",
        "P0130" to "O2 sensor circuit B1S1",
        "P0171" to "System too lean B1", "P0172" to "System too rich B1",
        "P0300" to "Random/multiple cylinder misfire", "P0335" to "Crankshaft position sensor A circuit",
        "P0340" to "Camshaft position sensor A circuit", "P0400" to "EGR flow",
        "P0401" to "EGR flow insufficient", "P0420" to "Catalyst efficiency below threshold B1",
        "P0440" to "EVAP system", "P0455" to "EVAP system large leak", "P0500" to "Vehicle speed sensor",
        "P0505" to "Idle air control system", "P0562" to "System voltage low",
        "P0563" to "System voltage high", "P0600" to "Serial communication link",
        "P0700" to "Transmission control system (TCM DTC present)", "P2002" to "DPF efficiency below threshold B1",
        "P2463" to "DPF soot accumulation", "U0001" to "High speed CAN bus",
        "U0073" to "Control module communication bus A off", "U0100" to "Lost communication with ECM/PCM",
        "U0101" to "Lost communication with TCM", "U0121" to "Lost communication with ABS",
        "U0140" to "Lost communication with BCM", "U0155" to "Lost communication with IPC",
    )

    // ════════════════════════════════════════════════════════════════════════
    //  Mode 09 — vehicle information
    // ════════════════════════════════════════════════════════════════════════

    data class InfoType(val id: Int, val name: String)

    val INFO_TYPES = listOf(
        InfoType(0x02, "VIN"),
        InfoType(0x04, "Calibration ID (CALID)"),
        InfoType(0x06, "Calibration Verification Number (CVN)"),
        InfoType(0x0A, "ECU Name"),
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
        0x7E8 -> "ECM/PCM (engine)"
        0x7E9 -> "TCM (transmission)"
        else -> "ECU #%d".format(responseId - 0x7E8 + 1)
    }

    // ════════════════════════════════════════════════════════════════════════
    //  NRC (ISO 14229 / J1979)
    // ════════════════════════════════════════════════════════════════════════

    fun nrcText(nrc: Int): String = when (nrc) {
        0x10 -> "generalReject"
        0x11 -> "serviceNotSupported — ECU does not support this mode"
        0x12 -> "subFunctionNotSupported — PID/InfoType not supported"
        0x13 -> "incorrectMessageLength"
        0x21 -> "busyRepeatRequest — ECU busy, retry"
        0x22 -> "conditionsNotCorrect — e.g. engine running"
        0x31 -> "requestOutOfRange"
        0x33 -> "securityAccessDenied"
        0x78 -> "responsePending — ECU still processing"
        else -> "NRC 0x%02X".format(nrc)
    }
}
