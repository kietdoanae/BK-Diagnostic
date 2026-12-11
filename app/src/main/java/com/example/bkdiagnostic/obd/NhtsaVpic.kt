package com.example.bkdiagnostic.obd

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Tra VIN qua NHTSA vPIC (miễn phí, không cần key):
 *   https://vpic.nhtsa.dot.gov/api/vehicles/DecodeVinValues/{VIN}?format=json
 *
 * Chỉ gửi VIN đi (không gửi thông tin người dùng). Dữ liệu đầy đủ nhất cho xe
 * bán tại Mỹ; xe thị trường khác (vd Ranger Thái Lan) thường chỉ có Make/Year.
 */
object NhtsaVpic {

    data class Result(
        val make: String?,
        val model: String?,
        val year: Int?,
        val trim: String?,
        val engine: String?,
        val fuel: String?,
        val body: String?,
        val drive: String?,
        val transmission: String?,
        val plantCountry: String?,
        /** ErrorCode của vPIC; "0" = giải mã sạch. */
        val errorCode: String?,
        val errorText: String?,
    )

    suspend fun decode(vin: String, timeoutMs: Int = 6000): Result? = withContext(Dispatchers.IO) {
        runCatching {
            val url = URL("https://vpic.nhtsa.dot.gov/api/vehicles/DecodeVinValues/$vin?format=json")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
            }
            try {
                if (conn.responseCode != 200) return@runCatching null
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val r = JSONObject(body).getJSONArray("Results").getJSONObject(0)
                fun s(k: String): String? = r.optString(k, "").trim().takeIf { it.isNotEmpty() && it != "Not Applicable" }

                val engine = listOfNotNull(
                    s("DisplacementL")?.let { d -> d.toDoubleOrNull()?.let { "%.1fL".format(it) } ?: "${d}L" },
                    s("EngineConfiguration")?.let { cfg -> s("EngineCylinders")?.let { "$cfg $it" } ?: cfg },
                    s("EngineModel"),
                ).joinToString(" ").ifEmpty { null }

                Result(
                    make = s("Make")?.lowercase()?.replaceFirstChar { it.uppercase() },
                    model = s("Model"),
                    year = s("ModelYear")?.toIntOrNull(),
                    trim = s("Trim") ?: s("Series"),
                    engine = engine,
                    fuel = s("FuelTypePrimary"),
                    body = s("BodyClass"),
                    drive = s("DriveType"),
                    transmission = s("TransmissionStyle"),
                    plantCountry = s("PlantCountry"),
                    errorCode = s("ErrorCode"),
                    errorText = s("ErrorText"),
                )
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }
}
