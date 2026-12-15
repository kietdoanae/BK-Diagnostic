package com.example.bkdiagnostic.obd

/**
 * Các thao tác J1979 cấp cao trên [ObdClient]. Không phụ thuộc Android.
 * Mọi request đều functional (0x7DF) → kết quả theo từng ECU (key = ID phản hồi).
 */
class ObdSession(private val client: ObdClient) {

    /** Lỗi/ghi chú theo ECU (NRC) để UI hiển thị. */
    data class EcuNote(val ecu: Int, val text: String)

    data class PerEcu<T>(val values: Map<Int, T>, val notes: List<EcuNote> = emptyList()) {
        val isEmpty get() = values.isEmpty() && notes.isEmpty()
    }

    private fun nrcNotes(replies: List<ObdReply>) = replies.filterIsInstance<ObdReply.Negative>()
        .map { EcuNote(it.ecu, "NRC 0x%02X — %s".format(it.nrc, J1979.nrcText(it.nrc))) }

    // ── Supported PIDs ──────────────────────────────────────────────────────

    /**
     * Đọc bitmap PID hỗ trợ (00, 20, 40…) cho [sid] 0x01 hoặc 0x09 (0x02 dùng thêm byte frame).
     * Dừng khi không ECU nào báo hỗ trợ bitmap kế tiếp.
     */
    suspend fun supportedPids(sid: Int = 0x01, maxBase: Int = 0xA0): PerEcu<Set<Int>> {
        val result = HashMap<Int, MutableSet<Int>>()
        val notes = mutableListOf<EcuNote>()
        var base = 0x00
        while (base <= maxBase) {
            val req = if (sid == 0x02) byteArrayOf(0x02, base.toByte(), 0x00)
                      else byteArrayOf(sid.toByte(), base.toByte())
            val replies = client.request(req, desc = "Mode %02X PID %02X (supported)".format(sid, base))
            if (base == 0) notes += nrcNotes(replies)
            val skip = if (sid == 0x02) 3 else 2
            for (r in replies.filterIsInstance<ObdReply.Positive>()) {
                if (r.data.size < skip + 4 || (r.data[1].toInt() and 0xFF) != base) continue
                val set = J1979.parseSupported(base, r.data.copyOfRange(skip, skip + 4))
                result.getOrPut(r.ecu) { sortedSetOf() } += set
            }
            val next = base + 0x20
            if (result.values.none { next in it }) break
            base = next
        }
        return PerEcu(result, notes)
    }

    // ── Mode 01 ─────────────────────────────────────────────────────────────

    /** Đọc 1 PID Mode 01 → giá trị đã giải mã theo ECU (byte thô nếu PID chưa có trong bảng). */
    suspend fun readPid(pid: Int): PerEcu<String> {
        val replies = client.request(byteArrayOf(0x01, pid.toByte()),
            desc = "Mode 01 PID %02X %s".format(pid, J1979.pidName(pid)))
        val values = replies.filterIsInstance<ObdReply.Positive>()
            .filter { it.data.size >= 3 && (it.data[1].toInt() and 0xFF) == pid }
            .associate { r ->
                val body = r.data.copyOfRange(2, r.data.size)
                r.ecu to (J1979.decodePid(pid, body) ?: hex(body))
            }
        return PerEcu(values, nrcNotes(replies))
    }

    suspend fun readMonitorStatus(): PerEcu<J1979.MonitorStatus> {
        val replies = client.request(byteArrayOf(0x01, 0x01), desc = "Mode 01 PID 01 (MIL/readiness)")
        val values = replies.filterIsInstance<ObdReply.Positive>()
            .filter { it.data.size >= 6 && it.data[1].toInt() == 0x01 }
            .mapNotNull { r -> J1979.parseMonitorStatus(r.data.copyOfRange(2, 6))?.let { r.ecu to it } }
            .toMap()
        return PerEcu(values, nrcNotes(replies))
    }

    // ── Mode 02 ─────────────────────────────────────────────────────────────

    data class FreezeFrame(val dtc: String?, val values: List<Pair<Int, String>>, val note: String? = null)

    /**
     * Freeze frame #0: DTC gây ra (PID 02) + các PID mà ECU báo hỗ trợ trong Mode 02.
     * J1979: PID 02 = 00 00 nghĩa là KHÔNG có freeze frame — khi đó các PID còn lại
     * chỉ là giá trị đệm, không hiển thị như dữ liệu thật.
     * [storedDtcs] = DTC Mode 03 theo ECU, để báo khi freeze frame thuộc lỗi không nằm trong Mode 03.
     */
    suspend fun readFreezeFrame(storedDtcs: Map<Int, List<String>> = emptyMap()): PerEcu<FreezeFrame> {
        val supported = supportedPids(0x02)
        val out = HashMap<Int, FreezeFrame>()
        val notes = supported.notes.toMutableList()
        for ((ecu, pids) in supported.values) {
            var dtc: String? = null
            var dtcRead = false
            val vals = mutableListOf<Pair<Int, String>>()
            for (pid in pids) {
                if (J1979.isSupportBitmapPid(pid)) continue
                val replies = client.request(byteArrayOf(0x02, pid.toByte(), 0x00),
                    target = ObdClient.physicalRequestId(ecu),
                    desc = "Mode 02 PID %02X frame 0".format(pid))
                val r = replies.filterIsInstance<ObdReply.Positive>().firstOrNull() ?: continue
                if (r.data.size < 4 || (r.data[1].toInt() and 0xFF) != pid) continue
                val body = r.data.copyOfRange(3, r.data.size)
                if (pid == 0x02) {
                    dtcRead = body.size >= 2
                    dtc = if (body.size >= 2) J1979.decodeDtc(body[0].toInt() and 0xFF, body[1].toInt() and 0xFF) else null
                } else {
                    vals += pid to (J1979.decodePid(pid, body) ?: hex(body))
                }
            }
            when {
                dtcRead && dtc == null ->
                    notes += EcuNote(ecu, "No freeze frame stored (PID 02 = 0000). ${vals.size} PID(s) returned placeholder data only.")
                dtc == null && vals.isEmpty() ->
                    notes += EcuNote(ecu, "No freeze frame stored")
                else -> {
                    val stored = storedDtcs[ecu].orEmpty()
                    val note = if (dtc != null && dtc !in stored)
                        "$dtc is not in Mode 03 (stored DTCs). It may be a pending DTC (check Mode 07) " +
                            "or the DTC has healed while the freeze frame is still kept."
                    else null
                    out[ecu] = FreezeFrame(dtc, vals, note)
                }
            }
        }
        return PerEcu(out, notes)
    }

    // ── Mode 03 / 07 / 0A ───────────────────────────────────────────────────

    suspend fun readDtcs(sid: Int): PerEcu<List<String>> {
        val replies = client.request(byteArrayOf(sid.toByte()), desc = "Mode %02X (read DTCs)".format(sid))
        val values = replies.filterIsInstance<ObdReply.Positive>()
            .associate { it.ecu to J1979.parseDtcResponse(it.data) }
        return PerEcu(values, nrcNotes(replies))
    }

    // ── Mode 04 ─────────────────────────────────────────────────────────────

    /** Xoá DTC. Trả về danh sách ECU đã xác nhận (0x44) + NRC (vd 0x22 khi động cơ đang chạy). */
    suspend fun clearDtcs(): PerEcu<Boolean> {
        val replies = client.request(byteArrayOf(0x04), desc = "Mode 04 (clear DTCs)")
        val values = replies.filterIsInstance<ObdReply.Positive>().associate { it.ecu to true }
        return PerEcu(values, nrcNotes(replies))
    }

    // ── Mode 09 ─────────────────────────────────────────────────────────────

    suspend fun readInfo(infoType: Int): PerEcu<ByteArray> {
        val replies = client.request(byteArrayOf(0x09, infoType.toByte()),
            desc = "Mode 09 InfoType %02X".format(infoType))
        val values = replies.filterIsInstance<ObdReply.Positive>()
            .filter { it.data.size >= 2 && (it.data[1].toInt() and 0xFF) == infoType }
            .associate { it.ecu to it.data }
        return PerEcu(values, nrcNotes(replies))
    }

    /** VIN từ ECU đầu tiên trả lời hợp lệ (thường là ECM 0x7E8). */
    suspend fun readVin(): Pair<Int, String>? {
        val info = readInfo(0x02)
        return info.values.entries.sortedBy { it.key }
            .firstNotNullOfOrNull { (ecu, data) -> J1979.parseVin(data)?.let { ecu to it } }
    }
}
