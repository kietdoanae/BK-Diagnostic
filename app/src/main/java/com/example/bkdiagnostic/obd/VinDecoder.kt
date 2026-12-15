package com.example.bkdiagnostic.obd

import java.util.Calendar

/**
 * Giải mã VIN (ISO 3779 / 49 CFR 565) ra YMME cơ bản — offline.
 *
 *  Vị trí 1–3  WMI  → hãng + quốc gia sản xuất
 *  Vị trí 4–8  VDS  → model/động cơ (mỗi hãng tự định nghĩa → cần NHTSA/OEM)
 *  Vị trí 9    Check digit (bắt buộc với xe Bắc Mỹ; xe thị trường khác có thể không đúng)
 *  Vị trí 10   Năm model (chu kỳ 30 năm; vị trí 7 là chữ → 2010+, với xe Bắc Mỹ)
 *  Vị trí 11   Nhà máy lắp ráp
 */
object VinDecoder {

    private fun thisYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    data class Offline(
        val vin: String,
        val valid: Boolean,
        val problems: List<String>,
        val wmi: String,
        val make: String?,
        val country: String?,
        val modelYear: Int?,
        /** null = không áp dụng/không tính được; false = sai (chỉ cảnh báo). */
        val checkDigitOk: Boolean?,
        val plantCode: Char?,
        val serial: String,
    )

    private val ALLOWED = Regex("^[A-HJ-NPR-Z0-9]{17}$")

    private val TRANSLIT: Map<Char, Int> = buildMap {
        "ABCDEFGH".forEachIndexed { i, c -> put(c, i + 1) }
        "JKLMN".forEachIndexed { i, c -> put(c, i + 1) }
        put('P', 7); put('R', 9)
        "STUVWXYZ".forEachIndexed { i, c -> put(c, i + 2) }
        ('0'..'9').forEach { put(it, it - '0') }
    }
    private val WEIGHTS = intArrayOf(8, 7, 6, 5, 4, 3, 2, 10, 0, 9, 8, 7, 6, 5, 4, 3, 2)

    /** Ký tự năm theo thứ tự chu kỳ (A=1980/2010 … 9=2009/2039). */
    private const val YEAR_CODES = "ABCDEFGHJKLMNPRSTVWXY123456789"

    fun computeCheckDigit(vin: String): Char? {
        if (vin.length != 17) return null
        var sum = 0
        for (i in 0 until 17) {
            val v = TRANSLIT[vin[i]] ?: return null
            sum += v * WEIGHTS[i]
        }
        val r = sum % 11
        return if (r == 10) 'X' else ('0' + r)
    }

    /**
     * Năm model từ vị trí 10. Với xe Bắc Mỹ (WMI bắt đầu 1–5), vị trí 7 là chữ
     * → chu kỳ 2010–2039, là số → 1980–2009. Xe thị trường khác: chọn năm gần
     * nhất không vượt quá năm hiện tại + 1.
     */
    fun modelYear(vin: String, currentYear: Int = thisYear()): Int? {
        if (vin.length != 17) return null
        val idx = YEAR_CODES.indexOf(vin[9])
        if (idx < 0) return null
        val y1 = 1980 + idx
        val y2 = 2010 + idx
        val northAmerica = vin[0] in '1'..'5'
        if (northAmerica) {
            return if (vin[6].isLetter()) y2 else y1
        }
        return if (y2 <= currentYear + 1) y2 else y1
    }

    fun decode(raw: String, currentYear: Int = thisYear()): Offline {
        val vin = raw.trim().uppercase()
        val problems = mutableListOf<String>()
        if (vin.length != 17) problems += "VIN has ${vin.length} characters (standard is 17)"
        if (vin.any { it == 'I' || it == 'O' || it == 'Q' }) problems += "VIN contains I/O/Q (invalid)"
        val formatOk = ALLOWED.matches(vin)
        if (!formatOk && problems.isEmpty()) problems += "VIN contains invalid characters"

        val wmi = vin.take(3)
        val check = if (formatOk) computeCheckDigit(vin) else null
        val checkOk = check?.let { it == vin[8] }
        if (checkOk == false) {
            problems += if (vin[0] in '1'..'5')
                "Check digit mismatch (position 9 = ${vin[8]}, computed $check)"
            else
                "Check digit mismatch — normal for vehicles outside North America"
        }

        return Offline(
            vin = vin,
            valid = formatOk,
            problems = problems,
            wmi = wmi,
            make = makeFor(wmi),
            country = countryFor(vin),
            modelYear = if (formatOk) modelYear(vin, currentYear) else null,
            checkDigitOk = checkOk,
            plantCode = vin.getOrNull(10),
            serial = if (vin.length >= 17) vin.substring(11) else "",
        )
    }

    // ── WMI → hãng ─────────────────────────────────────────────────────────
    // Danh sách rút gọn các WMI phổ biến; ngoài danh sách → hãng = null
    // (NHTSA vPIC sẽ bổ sung khi có mạng).
    private val WMI_MAKE: Map<String, String> = mapOf(
        // Ford
        "1FA" to "Ford", "1FB" to "Ford", "1FC" to "Ford", "1FD" to "Ford", "1FM" to "Ford",
        "1FT" to "Ford", "1FV" to "Freightliner", "2FA" to "Ford", "2FM" to "Ford", "2FT" to "Ford",
        "3FA" to "Ford", "3FE" to "Ford", "3FT" to "Ford", "1ZV" to "Ford", "1LN" to "Lincoln",
        "5LM" to "Lincoln", "WF0" to "Ford (Germany)", "WF1" to "Ford (Germany)", "6FP" to "Ford (Australia)",
        "MNB" to "Ford (Thailand)", "MNC" to "Ford (Thailand)", "MPB" to "Ford (Thailand)",
        "NM0" to "Ford (Turkey)", "LVS" to "Ford (China)", "MAJ" to "Ford (India)",
        "AFA" to "Ford (South Africa)", "9BF" to "Ford (Brazil)", "RL0" to "Ford (Vietnam)",
        // GM
        "1G1" to "Chevrolet", "1GC" to "Chevrolet", "1GN" to "Chevrolet", "2G1" to "Chevrolet",
        "3GN" to "Chevrolet", "1G4" to "Buick", "1G6" to "Cadillac", "1GT" to "GMC",
        "1GK" to "GMC", "KL1" to "Chevrolet (Korea)", "MMM" to "Chevrolet (Thailand)",
        // Stellantis
        "1C3" to "Chrysler", "1C4" to "Chrysler/Jeep", "1C6" to "Ram", "2C3" to "Chrysler",
        "1J4" to "Jeep", "1J8" to "Jeep", "1D7" to "Dodge", "2B3" to "Dodge", "3C6" to "Ram",
        // Toyota / Lexus
        "JT2" to "Toyota", "JT3" to "Toyota", "JTD" to "Toyota", "JTE" to "Toyota",
        "JTM" to "Toyota", "JTN" to "Toyota", "JTH" to "Lexus", "JTJ" to "Lexus",
        "2T1" to "Toyota", "2T3" to "Toyota", "4T1" to "Toyota", "4T3" to "Toyota",
        "5TD" to "Toyota", "5TF" to "Toyota", "MR0" to "Toyota (Thailand)", "MR1" to "Toyota (Thailand)",
        "MR2" to "Toyota (Thailand)", "RL4" to "Toyota (Vietnam)",
        // Honda / Acura
        "JHM" to "Honda", "JHL" to "Honda", "1HG" to "Honda", "2HG" to "Honda", "2HK" to "Honda",
        "5FN" to "Honda", "5J6" to "Honda", "19U" to "Acura", "JH4" to "Acura",
        "MRH" to "Honda (Thailand)", "RLH" to "Honda (Vietnam)",
        // Nissan / Infiniti
        "JN1" to "Nissan", "JN8" to "Nissan", "1N4" to "Nissan", "1N6" to "Nissan",
        "3N1" to "Nissan", "5N1" to "Nissan", "JNK" to "Infiniti", "MNT" to "Nissan (Thailand)",
        // Mazda / Mitsubishi / Subaru / Suzuki / Isuzu
        "JM1" to "Mazda", "JM3" to "Mazda", "MM0" to "Mazda (Thailand)", "MM6" to "Mazda (Thailand)",
        "MM7" to "Mazda (Thailand)", "MM8" to "Mazda (Thailand)",
        "JA3" to "Mitsubishi", "JA4" to "Mitsubishi", "MMB" to "Mitsubishi (Thailand)",
        "MMC" to "Mitsubishi (Thailand)", "JF1" to "Subaru", "JF2" to "Subaru", "4S3" to "Subaru",
        "4S4" to "Subaru", "JS2" to "Suzuki", "JS3" to "Suzuki", "MPA" to "Isuzu (Thailand)",
        "JAL" to "Isuzu",
        // Hyundai / Kia
        "KMH" to "Hyundai", "KM8" to "Hyundai", "5NP" to "Hyundai", "5NM" to "Hyundai",
        "KNA" to "Kia", "KND" to "Kia", "5XY" to "Kia", "3KP" to "Kia",
        // Châu Âu
        "WBA" to "BMW", "WBS" to "BMW M", "WBX" to "BMW", "5UX" to "BMW", "WMW" to "MINI",
        "WDB" to "Mercedes-Benz", "WDD" to "Mercedes-Benz", "WDC" to "Mercedes-Benz",
        "W1K" to "Mercedes-Benz", "W1N" to "Mercedes-Benz", "4JG" to "Mercedes-Benz",
        "WVW" to "Volkswagen", "WVG" to "Volkswagen", "WV1" to "Volkswagen", "WV2" to "Volkswagen",
        "3VW" to "Volkswagen", "1VW" to "Volkswagen", "WAU" to "Audi", "WA1" to "Audi",
        "WP0" to "Porsche", "WP1" to "Porsche", "TMB" to "Škoda", "VSS" to "SEAT",
        "YV1" to "Volvo", "YV4" to "Volvo", "SAL" to "Land Rover", "SAJ" to "Jaguar",
        "VF1" to "Renault", "VF3" to "Peugeot", "VF7" to "Citroën", "ZFA" to "Fiat",
        "ZAR" to "Alfa Romeo", "ZFF" to "Ferrari",
        // Khác
        "5YJ" to "Tesla", "7SA" to "Tesla", "LRW" to "Tesla (China)",
        "RLL" to "VinFast", "LFV" to "FAW-Volkswagen", "LSV" to "SAIC-Volkswagen",
    )

    fun makeFor(wmi: String): String? = WMI_MAKE[wmi]

    /** Quốc gia theo 2 ký tự đầu (bảng ISO 3780 rút gọn). */
    fun countryFor(vin: String): String? {
        if (vin.isEmpty()) return null
        val c0 = vin[0]
        val c1 = vin.getOrNull(1) ?: 'A'
        return when (c0) {
            '1', '4', '5' -> "United States"
            '2' -> "Canada"
            '3' -> if (c1 in 'A'..'W') "Mexico" else "Mexico/Costa Rica"
            '6' -> "Australia"
            '7' -> "New Zealand"
            '8' -> if (c1 in 'A'..'E') "Argentina" else if (c1 in 'F'..'K') "Chile" else "South America"
            '9' -> if (c1 in 'A'..'E' || c1 in '3'..'9') "Brazil" else "South America"
            'J' -> "Japan"
            'K' -> if (c1 in 'L'..'R') "South Korea" else "Asia"
            'L' -> "China"
            'M' -> when (c1) {
                in 'A'..'E' -> "India"
                in 'F'..'K' -> "Indonesia"
                in 'L'..'R' -> "Thailand"
                else -> "Asia"
            }
            'N' -> if (c1 in 'L'..'R') "Turkey" else "Asia"
            'P' -> if (c1 in 'A'..'E') "Philippines" else if (c1 in 'L'..'R') "Malaysia" else "Asia"
            'R' -> if (c1 in 'L'..'M') "Vietnam" else if (c1 in 'F'..'K') "Taiwan" else "Asia"
            'S' -> if (c1 in 'A'..'M') "United Kingdom" else "Europe"
            'T' -> if (c1 in 'M'..'V') "Czech Republic" else "Europe"
            'V' -> if (c1 in 'F'..'R') "France" else if (c1 in 'S'..'W') "Spain" else "Europe"
            'W' -> "Germany"
            'Y' -> if (c1 in 'S'..'W') "Sweden" else "Europe"
            'Z' -> if (c1 in 'A'..'R') "Italy" else "Europe"
            'A' -> if (c1 in 'A'..'H') "Nam Phi" else "Africa"
            else -> null
        }
    }
}
