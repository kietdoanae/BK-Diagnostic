package com.example.bkdiagnostic.diagnostic

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bkdiagnostic.ActivityLogger
import com.example.bkdiagnostic.BKDiagnosticApp
import com.example.bkdiagnostic.lab.LabStation
import com.example.bkdiagnostic.DiagnosticsSettings
import com.example.bkdiagnostic.communication.ActiveTransmitters
import com.example.bkdiagnostic.communication.CanFrame
import com.example.bkdiagnostic.communication.UsbSerialManager
import com.example.bkdiagnostic.protocol.DashboardCanConfig
import com.example.bkdiagnostic.protocol.ProtocolConfig
import com.example.bkdiagnostic.protocol.ProtocolRegistry
import com.example.bkdiagnostic.protocol.obd2.DtcCode
import com.example.bkdiagnostic.protocol.obd2.OBD2PidDef
import com.example.bkdiagnostic.protocol.obd2.OBD2Protocol
import com.example.bkdiagnostic.protocol.obd2.SensorReading
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap

/**
 * Một entry trong Raw Frame Monitor log (unified TX + RX).
 *
 *  @param direction TX = Android gửi ra, RX = nhận về từ bus
 *  @param source    Phân loại nguồn TX/RX:
 *                     - RX: "bus"
 *                     - TX: "live_data" / "dtc_read" / "dtc_clear" / "active_test"
 *                            / "manual" / "gauge_event" / "gauge_stream"
 */
data class RawFrameEntry(
    val seq: Int,
    val timestampMs: Long,
    val direction: Direction,
    val canId: Int,
    val rawBytes: ByteArray,
    val decoded: String,
    val source: String = "",
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is RawFrameEntry) return false
        return seq == other.seq
    }
    override fun hashCode(): Int = seq
}

class DiagnosticViewModel(
    application: Application,
    val brandId: String,
    val modelId: String,
    val diagSettings: DiagnosticsSettings = DiagnosticsSettings()
) : AndroidViewModel(application) {

    // ── Protocol config ──────────────────────────────────────────────────────

    val protocolConfig: ProtocolConfig? = ProtocolRegistry.get(brandId, modelId)

    // ── USB Serial Manager (singleton từ Application) ────────────────────────

    private val usbManager: UsbSerialManager =
        (application as BKDiagnosticApp).usbSerialManager

    val connectionState = usbManager.connectionState

    // ── Live Data ────────────────────────────────────────────────────────────
    // Use ConcurrentHashMap to avoid creating a new immutable Map on every PID reading.
    // Emit snapshots only when UI needs to observe.
    private val _liveDataMap = ConcurrentHashMap<OBD2PidDef, SensorReading>()
    private val _liveData = MutableStateFlow<Map<OBD2PidDef, SensorReading>>(emptyMap())
    val liveData: StateFlow<Map<OBD2PidDef, SensorReading>> = _liveData.asStateFlow()

    private val _isLiveDataRunning = MutableStateFlow(false)
    val isLiveDataRunning: StateFlow<Boolean> = _isLiveDataRunning.asStateFlow()

    // ── DTCs ─────────────────────────────────────────────────────────────────

    private val _dtcList = MutableStateFlow<List<DtcCode>>(emptyList())
    val dtcList: StateFlow<List<DtcCode>> = _dtcList.asStateFlow()

    private val _isDtcLoading = MutableStateFlow(false)
    val isDtcLoading: StateFlow<Boolean> = _isDtcLoading.asStateFlow()

    // ── Thông báo ─────────────────────────────────────────────────────────────

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    // ── Update rate (số reading/giây) ────────────────────────────────────────

    private val _updateRate = MutableStateFlow(0f)
    val updateRate: StateFlow<Float> = _updateRate.asStateFlow()
    private val rateTimestamps = ArrayDeque<Long>()

    // ── Raw Frame Monitor ────────────────────────────────────────────────────
    // Delegate to UnifiedRawFrameStore singleton (shared with CanSenderViewModel,
    // CSV export, and Supabase upload). See UnifiedRawFrameStore.kt for ring
    // buffer (20,000 entries) and gauge delta logging.
    val rawFrameLog: StateFlow<List<RawFrameEntry>> = UnifiedRawFrameStore.flow

    // ── Nội bộ ───────────────────────────────────────────────────────────────

    /** Lưu các Deferred chờ response theo PID (key = pid code) */
    private val pendingRequests = ConcurrentHashMap<Int, CompletableDeferred<CanFrame?>>()
    /** Deferred chờ DTC response */
    private var pendingDtcRequest: CompletableDeferred<CanFrame?>? = null

    private var liveDataJob: Job? = null

    init {
        // Lắng nghe CAN frames đến từ STM32. addToRawLog() ghi vào
        // UnifiedRawFrameStore (trạm Lab v3 chỉ thu khi đang "Ghi N giây").
        viewModelScope.launch {
            usbManager.canFrames.collect { frame ->
                dispatchFrame(frame)
                addToRawLog(frame)
            }
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  USB Connection
    // ════════════════════════════════════════════════════════════════════════

    fun connectUsb() = usbManager.connect()

    fun disconnectUsb() {
        stopLiveData()
        usbManager.disconnect()
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Live Data — đọc liên tục từng PID theo vòng lặp
    // ════════════════════════════════════════════════════════════════════════

    fun startLiveData() {
        val config = protocolConfig ?: return
        if (_isLiveDataRunning.value) return

        ActivityLogger.liveDataStart(brandId, modelId)
        _isLiveDataRunning.value = true
        liveDataJob = viewModelScope.launch(Dispatchers.IO) {
            // Thông báo STM32 tốc độ CAN bus
            usbManager.setCanBaud(config.canBaudKbps)
            delay(300)

            // Dùng pollIntervalMs từ settings nếu user đã cấu hình, fallback về protocol default
            val pollMs = diagSettings.pollIntervalMs

            while (isActive) {
                for (pid in config.livePids) {
                    if (!isActive) break
                    val reading = requestPid(pid, config)
                    if (reading != null) {
                        _liveDataMap[pid] = reading
                        _liveData.value = _liveDataMap.toMap()
                    }
                    delay(pollMs)
                }
            }
        }
    }

    fun stopLiveData() {
        if (_isLiveDataRunning.value) ActivityLogger.liveDataStop(brandId, modelId)
        liveDataJob?.cancel()
        liveDataJob = null
        _isLiveDataRunning.value = false
    }

    /** Gửi request 1 PID và chờ response (có timeout) */
    private suspend fun requestPid(pid: OBD2PidDef, config: ProtocolConfig): SensorReading? {
        val deferred = CompletableDeferred<CanFrame?>()
        pendingRequests[pid.pid] = deferred

        val requestFrame = OBD2Protocol.buildLiveDataRequest(pid, config.requestCanId)
        // Log TX trước khi gửi để Raw Monitor thấy chiều "request"
        logTxFrame(requestFrame, source = "live_data",
            decoded = "Live Data request: ${pid.name} (PID=0x%02X)".format(pid.pid))
        usbManager.sendFrame(requestFrame)

        val response = withTimeoutOrNull(diagSettings.responseTimeoutMs) { deferred.await() }
        pendingRequests.remove(pid.pid)

        return response?.let {
            OBD2Protocol.decodeLiveData(it, config.responseCanId, config.livePids)
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  DTC — đọc mã lỗi
    // ════════════════════════════════════════════════════════════════════════

    fun readDtcs() {
        val config = protocolConfig ?: return
        viewModelScope.launch(Dispatchers.IO) {
            _isDtcLoading.value = true
            _dtcList.value = emptyList()

            val deferred = CompletableDeferred<CanFrame?>()
            pendingDtcRequest = deferred

            val dtcReq = OBD2Protocol.buildDtcRequest(config.requestCanId)
            logTxFrame(dtcReq, source = "dtc_read", decoded = "DTC read request (Mode 03)")
            usbManager.sendFrame(dtcReq)

            val response = withTimeoutOrNull(1500L) { deferred.await() }
            pendingDtcRequest = null

            if (response != null) {
                val dtcs = OBD2Protocol.decodeDtcResponse(response, config.responseCanId)
                _dtcList.value = dtcs ?: emptyList()
                ActivityLogger.event("diagnostic", ActivityLogger.DTC_READ, mapOf(
                    "brand" to brandId, "model" to modelId,
                    "dtc_count" to (dtcs?.size ?: 0),
                    "codes" to dtcs?.map { it.code }?.take(50),
                    "auto_clear" to diagSettings.autoClearDtc,
                ))
                if (dtcs.isNullOrEmpty()) {
                    _message.value = "There is no error code."
                } else {
                    _message.value = "Found ${dtcs.size} error codes."
                    if (diagSettings.autoClearDtc) {
                        delay(300)
                        clearDtcs()
                    }
                }
            } else {
                ActivityLogger.event("diagnostic", "DTC_READ_TIMEOUT",
                    mapOf("brand" to brandId, "model" to modelId), ActivityLogger.Level.WARN)
                _message.value = "No response from the ECU."
            }

            _isDtcLoading.value = false
        }
    }

    fun clearDtcs() {
        val config = protocolConfig ?: return
        ActivityLogger.dtcClear(brandId, modelId)
        viewModelScope.launch(Dispatchers.IO) {
            val clearReq = OBD2Protocol.buildClearDtcRequest(config.requestCanId)
            logTxFrame(clearReq, source = "dtc_clear", decoded = "DTC clear request (Mode 04)")
            usbManager.sendFrame(clearReq)
            delay(500)
            _dtcList.value = emptyList()
            _message.value = "Sent command to clear the error code."
        }
    }

    fun clearMessage() { _message.value = null }

    // ════════════════════════════════════════════════════════════════════════
    //  Active Test — gửi lệnh kích hoạt cơ cấu chấp hành
    // ════════════════════════════════════════════════════════════════════════

    fun sendActiveTestCommand(canId: Int, data: ByteArray) {
        viewModelScope.launch(Dispatchers.IO) {
            val frame = CanFrame(
                id  = canId,
                dlc = data.size.coerceAtMost(8),
                data = ByteArray(8).also { buf -> data.copyInto(buf) }
            )
            // Log TX vào unified store trước khi gửi
            logTxFrame(frame, source = "active_test",
                decoded = "Active Test: CAN 0x%03X".format(canId))
            usbManager.sendFrame(frame)
            ActivityLogger.event("active_test", "ACTIVE_TEST_SEND", mapOf(
                "brand" to brandId, "model" to modelId,
                "can_id" to "0x%03X".format(canId), "data" to data,
            ))
            // Lab v3: ghi bằng chứng active_test nếu có lượt nhóm đang chạy
            LabStation.onActiveTestCommand(canId, data)
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Icon streaming — toggle ON↔OFF liên tục (vd: Hazard flashers)
    //  Khác với sendActiveTestCommand một-shot: streaming chạy trong loop
    //  cho đến khi user dừng bằng cách bấm icon lần nữa.
    // ════════════════════════════════════════════════════════════════════════

    /** ID của icon đang streaming (nếu có). null = không có icon nào đang stream. */
    // ── Quản lý trạng thái Active Test Icons ──────────────────────────────────
    // Lưu danh sách ID các icon đang được bật
    private val _activeIcons = MutableStateFlow<Set<String>>(emptySet())
    val activeIcons: StateFlow<Set<String>> = _activeIcons.asStateFlow()

    // ── Gộp nhiều icon trên cùng 1 CAN ID ─────────────────────────────────────
    // Nhiều đèn báo dùng chung 1 CAN ID (vd ESP + ABS + Traction cùng 0x416).
    // Mỗi CAN ID chỉ có 1 luồng gửi, nhưng frame của luồng đó là frame GỘP
    // của tất cả icon đang bật trên CAN ID ấy:
    //   • Frame nền   = frame OFF của icon được bật sớm nhất (khi chỉ bật 1 icon,
    //                   frame gửi ra giống hệt frame ON/OFF đã đo của icon đó).
    //   • Mỗi icon    = "sở hữu" các bit khác nhau giữa ON và OFF của nó
    //                   (mask = ON xor OFF) → ghi bit ON của nó vào frame nền.
    //   • Icon nháy   = chỉ ghi bit ON trong nửa chu kỳ sáng.
    //   • Tắt hết     = tiếp tục gửi frame OFF của icon vừa tắt (giữ đèn tắt).
    // Vd: ESP ON (B5=50) + ABS ON (B6=80) → 40 00 02 12 00 50 80 02.

    private class ActiveIcon(
        val iconId: String,
        val canId: Int,
        val on: ByteArray,
        val off: ByteArray?,
        val blinkMs: Long?,        // null = sáng liên tục
        val order: Long,           // thứ tự bật (sớm nhất = frame nền)
        val startedAt: Long,
    )

    /** Các icon đang bật, key = iconId. */
    private val activeIconSpecs = ConcurrentHashMap<String, ActiveIcon>()
    /** Frame OFF cuối cùng của mỗi CAN ID — gửi khi không còn icon nào bật. */
    private val idleFrames = ConcurrentHashMap<Int, ByteArray>()
    private val iconOrder = java.util.concurrent.atomic.AtomicLong(0)

    // Map quản lý các Job gửi CAN theo canId — 1 luồng / CAN ID
    private val activeStreamJobs = ConcurrentHashMap<Int, Job>()

    /**
     * Xử lý bật/tắt (toggle) icon. Icon bật thêm trên cùng CAN ID được gộp vào
     * frame đang gửi, không thay thế icon trước đó.
     */
    fun toggleIconState(
        iconId: String,
        canId: Int,
        onData: ByteArray,
        offData: ByteArray?,
        streamMode: String?,
        streamIntervalMs: Long
    ) {
        val isCurrentlyOn = _activeIcons.value.contains(iconId)
        if (isCurrentlyOn) {
            _activeIcons.update { it - iconId }
            activeIconSpecs.remove(iconId)
            if (offData != null) idleFrames[canId] = offData.copyOf()
        } else {
            _activeIcons.update { it + iconId }
            LabStation.onActiveTestCommand(canId, onData, iconId)   // Lab v3 evidence hook
            activeIconSpecs[iconId] = ActiveIcon(
                iconId    = iconId,
                canId     = canId,
                on        = onData.copyOf(),
                off       = offData?.copyOf(),
                blinkMs   = if (streamMode == "blink_toggle")
                                (if (streamIntervalMs > 0) streamIntervalMs else 500L) else null,
                order     = iconOrder.incrementAndGet(),
                startedAt = System.currentTimeMillis(),
            )
        }
        ensureCanStream(canId)
        ActivityLogger.event("active_test", if (isCurrentlyOn) "ICON_OFF" else "ICON_ON", mapOf(
            "brand" to brandId, "model" to modelId,
            "icon" to iconId, "can_id" to "0x%03X".format(canId),
            "mode" to (streamMode ?: "steady"),
            "active_icons" to _activeIcons.value.size,
        ))
    }

    /** Tính frame gộp cho [canId] tại thời điểm [now]. null = không có gì để gửi. */
    private fun composeCanFrame(canId: Int, now: Long): Pair<ByteArray, List<String>>? {
        val actives = activeIconSpecs.values.filter { it.canId == canId }.sortedBy { it.order }
        if (actives.isEmpty()) {
            val idle = idleFrames[canId] ?: return null
            return idle.copyOf() to emptyList()
        }
        val out = (actives.first().off ?: idleFrames[canId] ?: ByteArray(8)).copyOf()
        val lit = mutableListOf<String>()
        for (a in actives) {
            if (a.blinkMs != null && ((now - a.startedAt) / a.blinkMs) % 2L == 1L) continue
            val ref = a.off ?: out
            for (i in 0 until 8) {
                val mask = (a.on[i].toInt() xor ref[i].toInt()) and 0xFF
                out[i] = ((out[i].toInt() and mask.inv()) or (a.on[i].toInt() and mask)).toByte()
            }
            lit += a.iconId
        }
        return out to lit
    }

    /** Đảm bảo có đúng 1 luồng gửi cho [canId]; luồng tự đọc trạng thái mới nhất mỗi 10 ms. */
    private fun ensureCanStream(canId: Int) {
        if (activeStreamJobs[canId]?.isActive == true) return
        activeStreamJobs[canId] = viewModelScope.launch(Dispatchers.IO) {
            var lastLit: List<String>? = null
            var desc = ""
            while (isActive) {
                val composed = composeCanFrame(canId, System.currentTimeMillis())
                if (composed != null) {
                    val (data, lit) = composed
                    val frame = CanFrame(canId, 8, data)
                    // Ghi mọi frame gửi đi (mỗi 10 ms) để Raw Monitor đo được chu kỳ; mô tả chỉ dựng lại khi đổi
                    if (lit != lastLit) {
                        desc = if (lit.isEmpty()) "Icon OFF (0x%03X)".format(canId)
                               else "Icon ON (0x%03X): %s".format(canId, lit.joinToString(" + "))
                        lastLit = lit
                    }
                    logTxFrame(frame, "active_test", desc)
                    usbManager.sendFrame(frame)
                }
                delay(10L)
            }
        }
    }

    /**
     * Gửi chuỗi CAN frame "đánh thức" cụm đồng hồ ngay sau khi USB-CAN kết
     * nối thành công.  Các frame được lấy hoàn toàn từ JSON config
     * (`wakeUpSequence.frames`) — KHÔNG hardcode trong code.
     *
     * Cluster Ford Ranger sau khi mất nguồn / từ trạng thái sleep cần:
     *   • 1 frame "kick" trên 0x3B3 để các module nội bộ vào trạng thái Active.
     *   • (tuỳ xe) thêm các frame khác để bật đèn nền kim, cài đặt brightness…
     *
     * Để bổ sung frame mới: edit
     *   app/src/main/assets/can_config/{brand}_{model}_dashboard.json
     *   → wakeUpSequence.frames[] → thêm entry { canId, canData }.
     *
     * @param sequence  Chuỗi frame từ JSON. Nếu rỗng, không gửi gì (caller nên
     *                  fallback). Caller nên gọi đúng 1 lần khi state chuyển
     *                  sang Connected (xem LaunchedEffect trong [ActiveTestScreen]).
     */
    fun wakeUpCluster(sequence: DashboardCanConfig.WakeUpSequence) {
        if (sequence.isEmpty) return
        viewModelScope.launch(Dispatchers.IO) {
            sequence.frames.forEachIndexed { idx, wf ->
                val frame = CanFrame(id = wf.canId, dlc = 8, data = wf.canData)
                val label = if (wf.label.isNotBlank()) wf.label else "Wake-Up frame"
                logTxFrame(frame, source = "active_test",
                    decoded = "Cluster Wake-Up [${idx + 1}/${sequence.frames.size}]: $label · CAN 0x%03X".format(wf.canId))
                usbManager.sendFrame(frame)
                if (idx < sequence.frames.lastIndex) delay(sequence.intervalMs)
            }
            _message.value = "Cluster wake-up sent"
            ActivityLogger.event("active_test", "CLUSTER_WAKE_UP", mapOf(
                "brand" to brandId, "model" to modelId, "frames" to sequence.frames.size,
            ))
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Gauge Streaming — gửi CAN frame liên tục để điều khiển kim đồng hồ
    //  (RPM, Speed). Cluster cần stream liên tục mỗi 50-100ms để kim không
    //  reset về 0 do timeout watchdog.
    // ════════════════════════════════════════════════════════════════════════

    /** True khi luồng gửi gauge đang chạy */
    private val _gaugeStreamActive = MutableStateFlow(false)
    val gaugeStreamActive: StateFlow<Boolean> = _gaugeStreamActive.asStateFlow()

    /** Giá trị RPM hiện tại (0..maxValue) — UI cập nhật khi kéo slider */
    val gaugeRpm = MutableStateFlow(0)

    /** Giá trị Speed hiện tại (km/h) — UI cập nhật khi kéo slider */
    val gaugeSpeed = MutableStateFlow(0)

    /** Nhiệt độ nước làm mát hiện tại (°C, 60..120) — UI cập nhật khi kéo slider.
     *  Mặc định 60 (giá trị "lạnh / chốt an toàn") để kim không văng cơ. */
    val gaugeCoolant = MutableStateFlow(60)

    /** Số frame đã gửi trong session streaming hiện tại — debug counter */
    private val _gaugeFrameCount = MutableStateFlow(0)
    val gaugeFrameCount: StateFlow<Int> = _gaugeFrameCount.asStateFlow()

    private var gaugeStreamJob: Job? = null

    /**
     * Bắt đầu stream RPM + Speed liên tục theo chu kỳ [intervalMs].
     * Mỗi frame encode bằng [DashboardCanConfig.GaugeEntry.encode] — vị trí byte
     * & scaleFactor được lấy hoàn toàn từ JSON config.
     *
     * Gọi [updateGaugeRpm] / [updateGaugeSpeed] để thay đổi giá trị real-time.
     */
    fun startGaugeStream(
        rpm: DashboardCanConfig.GaugeEntry?,
        speed: DashboardCanConfig.GaugeEntry?,
        coolant: DashboardCanConfig.CoolantEntry? = null,
        intervalMs: Long = 100L,
    ) {
        if (_gaugeStreamActive.value) return
        if (rpm == null && speed == null && coolant == null) {
            _message.value = "No CAN ID configured for RPM, speed or coolant"
            return
        }
        _gaugeStreamActive.value = true
        _gaugeFrameCount.value = 0
        gaugeStartedAt = System.currentTimeMillis()
        gaugeMax = intArrayOf(gaugeRpm.value, gaugeSpeed.value, gaugeCoolant.value)
        ActivityLogger.event("active_test", "GAUGE_STREAM_START", mapOf(
            "brand" to brandId, "model" to modelId,
            "rpm" to (rpm != null), "speed" to (speed != null), "coolant" to (coolant != null),
            "interval_ms" to intervalMs,
        ))
        // Reset delta tracking — START event sẽ được log như force-event
        UnifiedRawFrameStore.resetGaugeDelta()
        gaugeStreamJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                var firstTick = true
                // Deadline-based scheduling: bù trừ GC pause + USB write jitter.
                // Nếu tick trễ, vẫn giữ trung bình đúng intervalMs để cluster
                // watchdog không reset kim về 0.
                var nextDeadline = System.currentTimeMillis()
                while (isActive) {
                    val rpmVal     = gaugeRpm.value
                    val speedVal   = gaugeSpeed.value
                    val coolantVal = gaugeCoolant.value

                    // ── RPM frame ─ encode theo template trong config ──
                    if (rpm != null) {
                        val rpmFrame = CanFrame(id = rpm.canId, dlc = 8, data = rpm.encode(rpmVal))
                        UnifiedRawFrameStore.addGaugeFrame(
                            rpmFrame, GaugeKind.RPM, currentValue = rpmVal,
                            force = firstTick
                        )
                        usbManager.sendFrame(rpmFrame)
                    }

                    // ── Speed frame ─ encode theo template trong config ──
                    if (speed != null) {
                        val speedFrame = CanFrame(id = speed.canId, dlc = 8, data = speed.encode(speedVal))
                        UnifiedRawFrameStore.addGaugeFrame(
                            speedFrame, GaugeKind.SPEED, currentValue = speedVal,
                            force = firstTick
                        )
                        usbManager.sendFrame(speedFrame)
                    }

                    // ── Coolant frame ─ piecewise transform, 1 byte tại tempByteIndex (byte 0) ──
                    if (coolant != null) {
                        val coolantFrame = CanFrame(
                            id = coolant.canId, dlc = 8, data = coolant.encode(coolantVal)
                        )
                        UnifiedRawFrameStore.addGaugeFrame(
                            coolantFrame, GaugeKind.COOLANT, currentValue = coolantVal,
                            force = firstTick
                        )
                        usbManager.sendFrame(coolantFrame)
                    }

                    firstTick = false
                    _gaugeFrameCount.value = _gaugeFrameCount.value + 1

                    nextDeadline += intervalMs
                    val sleepMs = nextDeadline - System.currentTimeMillis()
                    if (sleepMs > 0) {
                        delay(sleepMs)
                    } else {
                        // Tick trễ quá 1 chu kỳ — bỏ qua các deadline đã qua
                        // để không spam frame liên tục khi vừa khôi phục từ stall.
                        nextDeadline = System.currentTimeMillis()
                    }
                }
            } finally {
                _gaugeStreamActive.value = false
            }
        }
    }

    /**
     * Dừng stream và gửi 1 frame "lạnh / 0" để cluster reset kim.
     */
    fun stopGaugeStream(
        rpmCanId: Int? = null,
        speedCanId: Int? = null,
        coolantCanId: Int? = null,
        coolantSafe: ByteArray? = null,
    ) {
        if (_gaugeStreamActive.value || gaugeStreamJob != null) {
            ActivityLogger.event("active_test", "GAUGE_STREAM_STOP", mapOf(
                "brand" to brandId, "model" to modelId,
                "frames_sent" to _gaugeFrameCount.value,
                "duration_ms" to (System.currentTimeMillis() - gaugeStartedAt),
                "last_rpm" to gaugeRpm.value, "last_speed" to gaugeSpeed.value,
                "last_coolant" to gaugeCoolant.value,
                "max_rpm" to gaugeMax[0], "max_speed" to gaugeMax[1], "max_coolant" to gaugeMax[2],
            ))
        }
        gaugeStreamJob?.cancel()
        gaugeStreamJob = null
        _gaugeStreamActive.value = false
        // Gửi frame "tắt" (zero) để cluster reset kim ngay lập tức, log như STOP event
        viewModelScope.launch(Dispatchers.IO) {
            if (rpmCanId != null) {
                val zero = CanFrame(id = rpmCanId, dlc = 8, data = ByteArray(8))
                UnifiedRawFrameStore.addGaugeFrame(zero, GaugeKind.RPM, currentValue = 0, force = true)
                usbManager.sendFrame(zero)
            }
            if (speedCanId != null) {
                val zero = CanFrame(id = speedCanId, dlc = 8, data = ByteArray(8))
                UnifiedRawFrameStore.addGaugeFrame(zero, GaugeKind.SPEED, currentValue = 0, force = true)
                usbManager.sendFrame(zero)
            }
            if (coolantCanId != null) {
                // Frame "an toàn" cho coolant: byte nhiệt độ (byte 0) = 110 (chốt cold-end để kim không
                // văng cơ). Caller truyền coolantSafe = coolant.encode(60).
                val data = coolantSafe ?: ByteArray(8)
                val stop = CanFrame(id = coolantCanId, dlc = 8, data = data)
                UnifiedRawFrameStore.addGaugeFrame(stop, GaugeKind.COOLANT, currentValue = 60, force = true)
                usbManager.sendFrame(stop)
            }
        }
        gaugeRpm.value = 0
        gaugeSpeed.value = 0
        gaugeCoolant.value = 60
        UnifiedRawFrameStore.resetGaugeDelta()
    }

    fun updateGaugeRpm(value: Int) { gaugeRpm.value = value.coerceAtLeast(0); trackGaugeMax(0, gaugeRpm.value) }
    fun updateGaugeSpeed(value: Int) { gaugeSpeed.value = value.coerceAtLeast(0); trackGaugeMax(1, gaugeSpeed.value) }
    fun updateGaugeCoolant(value: Int) { gaugeCoolant.value = value.coerceIn(60, 120); trackGaugeMax(2, gaugeCoolant.value) }

    // Activity log: tóm tắt giá trị gauge của phiên stream (chỉ đếm, không ảnh hưởng frame gửi)
    private var gaugeStartedAt = 0L
    private var gaugeMax = intArrayOf(0, 0, 60)
    private fun trackGaugeMax(i: Int, v: Int) { if (v > gaugeMax[i]) gaugeMax[i] = v }

    fun clearRawLog() {
        UnifiedRawFrameStore.clear()
    }

    /** Ghi RX frame vào unified store (gọi từ usbManager.canFrames collector). */
    private fun addToRawLog(frame: CanFrame) {
        val decoded = protocolConfig?.let { tryDecodeFrame(frame, it) } ?: "—"
        UnifiedRawFrameStore.addRx(frame, decoded)
    }

    /**
     * Ghi TX frame vào unified store. Gọi từ requestPid / readDtcs / clearDtcs
     * / sendActiveTestCommand / gauge stream.
     */
    private fun logTxFrame(frame: CanFrame, source: String, decoded: String) {
        UnifiedRawFrameStore.addTx(frame, source, decoded)
    }

    /** Cố giải mã frame thành chuỗi mô tả, trả về "—" nếu không nhận dạng được */
    private fun tryDecodeFrame(frame: CanFrame, config: com.example.bkdiagnostic.protocol.ProtocolConfig): String {
        val reading = OBD2Protocol.decodeLiveData(frame, config.responseCanId, config.livePids)
        if (reading != null) return "${reading.pid.name} = ${reading.formatted()}"

        val data = frame.effectiveData()
        if (data.size < 2) return "—"
        return when (data[1].toUByte().toInt()) {
            0x41 -> if (data.size >= 3)
                "Mode 01, PID=0x${data[2].toUByte().toInt().toString(16).uppercase().padStart(2, '0')}"
                else "Mode 01 response"
            0x62 -> if (data.size >= 4) {
                val did = (data[2].toUByte().toInt() shl 8) or data[3].toUByte().toInt()
                "Mode 22, DID=0x${did.toString(16).uppercase().padStart(4, '0')}"
            } else "Mode 22 response"
            0x43 -> "DTC Response (Mode 03)"
            0x44 -> "DTC cleared successfully (Mode 04)"
            0x7F -> "Negative response (NRC)"
            else -> "—"
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Frame dispatcher — route CAN frame đến đúng handler
    // ════════════════════════════════════════════════════════════════════════

    private fun dispatchFrame(frame: CanFrame) {
        val config = protocolConfig ?: return
        if (frame.id != config.responseCanId) return
        if (frame.data.size < 3) return  // Need at least [len][mode][data]

        val byte1 = frame.data[1].toUByte().toInt()
        when (byte1) {
            // Mode 01 live data response (0x41)
            0x41 -> {
                val pid = frame.data[2].toUByte().toInt()
                pendingRequests[pid]?.complete(frame)
                trackUpdateRate()
            }

            // Mode 22 (UDS) live data response (0x62)
            0x62 -> {
                val did = (frame.data[2].toUByte().toInt() shl 8) or frame.data[3].toUByte().toInt()
                pendingRequests[did]?.complete(frame)
                trackUpdateRate()
            }

            // Mode 03 DTC response (0x43)
            0x43 -> pendingDtcRequest?.complete(frame)

            // Mode 04 clear DTC ACK (0x44)
            0x44 -> _message.value = "Error code cleared successfully!"
        }
    }

    private fun trackUpdateRate() {
        val now = System.currentTimeMillis()
        rateTimestamps.addLast(now)
        while (rateTimestamps.isNotEmpty() && now - rateTimestamps.first() > 3000L)
            rateTimestamps.removeFirst()
        _updateRate.value = rateTimestamps.size / 3f
    }

    /**
     * Dừng MỌI luồng phát CAN của ViewModel này (icon Active Test, gauge, gear,
     * live data). Gọi bởi [ActiveTransmitters.stopAll] khi vào màn OBD.
     * Không gửi frame OFF/zero — mục tiêu là để bus im lặng cho phiên chẩn đoán.
     */
    fun stopAllTransmissions() {
        val activeCount = activeStreamJobs.size + (if (gaugeStreamJob != null) 1 else 0) +
            (if (gearJob != null) 1 else 0) + (if (_isLiveDataRunning.value) 1 else 0)
        if (activeCount > 0) {
            ActivityLogger.event("active_test", "TRANSMISSIONS_STOPPED", mapOf(
                "brand" to brandId, "model" to modelId,
                "can_streams" to activeStreamJobs.size, "icons_on" to _activeIcons.value.size,
                "gauge" to (gaugeStreamJob != null), "gear" to (gearJob != null),
                "live_data" to _isLiveDataRunning.value,
            ))
        }
        activeStreamJobs.values.forEach { it.cancel() }
        activeStreamJobs.clear()
        activeIconSpecs.clear()
        idleFrames.clear()
        _activeIcons.value = emptySet()
        gaugeStreamJob?.cancel()
        gaugeStreamJob = null
        _gaugeStreamActive.value = false
        gearJob?.cancel()
        gearJob = null
        stopLiveData()
    }

    private val transmitterHandle = ActiveTransmitters.register("Active Test ($brandId/$modelId)") {
        stopAllTransmissions()
    }

    override fun onCleared() {
        super.onCleared()
        ActiveTransmitters.unregister(transmitterHandle)
        stopAllTransmissions()
    }

    private var gearJob: Job? = null
    fun sendGearCommand(gear: String) {
        gearJob?.cancel()
        gearJob = viewModelScope.launch(Dispatchers.IO) {
            val payload = com.example.bkdiagnostic.protocol.ford.FordRangerActiveTests.buildGearPayload(gear)
            val gearCanId = 0x171
            LabStation.onActiveTestCommand(gearCanId, payload, "Gear $gear")   // Lab v3 evidence hook
            ActivityLogger.event("active_test", "GEAR_COMMAND",
                mapOf("brand" to brandId, "model" to modelId, "gear" to gear))
            while (isActive) {
                // Ghi mọi khung gửi đi (như luồng kim đồng hồ) để Raw Monitor đo được chu kỳ 0x171.
                val frame = CanFrame(gearCanId, 8, payload)
                logTxFrame(frame = frame, source = "active_test", decoded = "Gear command: $gear")
                usbManager.sendFrame(frame)
                delay(100L) // Bơm liên tục mỗi 100ms
            }
        }
    }
    fun sendNavCommand(direction: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val navCanId = 0x081
            val pressPayload = com.example.bkdiagnostic.protocol.ford.FordRangerActiveTests.buildNavPayload(direction)
            logTxFrame(
                frame = CanFrame(navCanId, 8, pressPayload),
                source = "active_test",
                decoded = "Nav PRESS: $direction"
            )
            LabStation.onActiveTestCommand(navCanId, pressPayload, "Nav $direction")   // Lab v3 evidence hook
            ActivityLogger.event("active_test", "NAV_COMMAND",
                mapOf("brand" to brandId, "model" to modelId, "direction" to direction))
            usbManager.sendFrame(CanFrame(navCanId, 8, pressPayload))
            delay(100)
            val releasePayload = com.example.bkdiagnostic.protocol.ford.FordRangerActiveTests.buildNavPayload("RELEASE")
            logTxFrame(
                frame = CanFrame(navCanId, 8, releasePayload),
                source = "active_test",
                decoded = "Nav RELEASE"
            )
            usbManager.sendFrame(CanFrame(navCanId, 8, releasePayload))
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Factory
    // ════════════════════════════════════════════════════════════════════════

    class Factory(
        private val application: Application,
        private val brandId: String,
        private val modelId: String,
        private val diagSettings: DiagnosticsSettings = DiagnosticsSettings()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
            DiagnosticViewModel(application, brandId, modelId, diagSettings) as T
    }
}
