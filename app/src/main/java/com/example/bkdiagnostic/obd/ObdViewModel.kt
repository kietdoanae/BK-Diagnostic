package com.example.bkdiagnostic.obd

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bkdiagnostic.ActivityLogger
import com.example.bkdiagnostic.BKDiagnosticApp
import com.example.bkdiagnostic.communication.ActiveTransmitters
import com.example.bkdiagnostic.communication.CanFrame
import com.example.bkdiagnostic.communication.UsbSerialManager
import com.example.bkdiagnostic.communication.UsbSerialManager.FilterResult
import com.example.bkdiagnostic.diagnostic.UnifiedRawFrameStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Màn OBD: (1) nhận dạng xe — VIN → YMME có thanh tiến trình, (2) báo kết quả,
 * (3) danh sách mode J1979 để kiểm tra như máy chẩn đoán thông thường.
 *
 * An toàn:
 *  • Vào màn → dừng mọi luồng Active Test / gauge / CAN Sender lặp.
 *  • Bật bộ lọc VCI 0x7E8/0x7F8 (chỉ nhận phản hồi OBD) — firmware cũ thì app tự lọc.
 *  • Rời màn → tắt lọc + trả baud về mặc định, để Raw Monitor/Active Test như cũ.
 */
class ObdViewModel(application: Application) : AndroidViewModel(application) {

    private val usb: UsbSerialManager = (application as BKDiagnosticApp).usbSerialManager

    // ── CAN link + log vào Raw Monitor ───────────────────────────────────────

    private val link = object : CanLink {
        override val incoming: SharedFlow<CanFrame> get() = usb.canFrames
        override suspend fun send(frame: CanFrame) { usb.sendFrame(frame) }
    }
    private val logger = object : ObdLogger {
        override fun tx(frame: CanFrame, desc: String) = UnifiedRawFrameStore.addTx(frame, "obd", desc)
        override fun rx(frame: CanFrame, desc: String) = UnifiedRawFrameStore.addRx(frame, desc)
    }
    private val realSession = ObdSession(ObdClient(link, logger))
    private var session = realSession

    // ── Trạng thái UI ─────────────────────────────────────────────────────────

    enum class StepState { WAITING, RUNNING, OK, WARN, FAIL, SKIPPED }

    data class Step(val title: String, val state: StepState = StepState.WAITING, val detail: String = "")

    enum class Phase { IDENTIFYING, RESULT, MODES }

    data class Vehicle(
        val vin: String?,
        val vinEcu: Int?,
        val offline: VinDecoder.Offline?,
        val online: NhtsaVpic.Result?,
    ) {
        val make get() = online?.make ?: offline?.make
        val model get() = online?.model
        val year get() = online?.year ?: offline?.modelYear
        val engine get() = online?.engine
        val ymme: String
            get() = listOfNotNull(year?.toString(), make, model, engine).joinToString(" ").ifEmpty { "Unknown" }
    }

    sealed class ModeResult {
        class Monitor(val data: ObdSession.PerEcu<J1979.MonitorStatus>) : ModeResult()
        class Dtcs(val mode: J1979.Mode, val data: ObdSession.PerEcu<List<String>>) : ModeResult()
        class Freeze(val data: ObdSession.PerEcu<ObdSession.FreezeFrame>) : ModeResult()
        class Cleared(val data: ObdSession.PerEcu<Boolean>) : ModeResult()
        class Info(val rows: List<InfoRow>, val notes: List<ObdSession.EcuNote>) : ModeResult()
    }

    data class InfoRow(val ecu: Int, val label: String, val value: String)

    data class UiState(
        val phase: Phase = Phase.IDENTIFYING,
        val steps: List<Step> = emptyList(),
        val identifyOk: Boolean = false,
        val resultTitle: String = "",
        val resultMessage: String = "",
        val vehicle: Vehicle? = null,
        /** ECU trả lời → tên hiển thị. */
        val ecus: Map<Int, String> = emptyMap(),
        val supported01: Map<Int, Set<Int>> = emptyMap(),
        val filterNote: String = "",
        val stoppedSources: List<String> = emptyList(),
        val selectedMode: J1979.Mode? = null,
        val busy: Boolean = false,
        val modeResult: ModeResult? = null,
        val modeError: String? = null,
        val liveRunning: Boolean = false,
        /** pid → (ecu → giá trị đã giải mã). */
        val liveValues: Map<Int, Map<Int, String>> = emptyMap(),
        val liveCycleMs: Long = 0,
        /** Đang chạy ECU giả lập (bản debug, demo UI). */
        val demo: Boolean = false,
    ) {
        val progress: Float
            get() = if (steps.isEmpty()) 0f
                    else steps.count { it.state != StepState.WAITING && it.state != StepState.RUNNING }
                        .toFloat() / steps.size
        fun ecuName(id: Int) = ecus[id] ?: J1979.defaultEcuName(id)
    }

    private val _ui = MutableStateFlow(UiState())
    val ui: StateFlow<UiState> = _ui.asStateFlow()

    private var identifyJob: Job? = null
    private var modeJob: Job? = null
    private var liveJob: Job? = null

    private object S {
        const val VCI = 0; const val STOP = 1; const val FILTER = 2
        const val ECU = 3; const val VIN = 4; const val YMME = 5
    }

    init { startIdentify() }

    // ════════════════════════════════════════════════════════════════════════
    //  1. Nhận dạng xe
    // ════════════════════════════════════════════════════════════════════════

    /** Bản debug: chạy toàn bộ luồng với ECU ảo để kiểm tra UI khi không có VCI/xe. */
    fun startDemo() {
        // ECU ảo chạy trên Dispatchers.Default — không phụ thuộc main thread
        val simScope = CoroutineScope(viewModelScope.coroutineContext + SupervisorJob(viewModelScope.coroutineContext[Job]) + Dispatchers.Default)
        session = ObdSession(ObdClient(SimulatedEcuLink(simScope), logger))
        ActivityLogger.event("obd", "OBD_DEMO_START")
        startIdentify(demo = true)
    }

    fun startIdentify() {
        session = realSession
        startIdentify(demo = false)
    }

    private fun startIdentify(demo: Boolean) {
        identifyJob?.cancel()
        stopLive()
        _ui.value = UiState(
            steps = listOf(
                Step("Connect VCI"),
                Step("Stop Active Test"),
                Step("CAN filter 0x7E8–0x7EF"),
                Step("Find OBD ECUs (500 kbps)"),
                Step("Read VIN (Mode 09)"),
                Step("Decode YMME"),
            ),
            demo = demo,
        )
        identifyStartedAt = System.currentTimeMillis()
        ActivityLogger.event("obd", "OBD_IDENTIFY_START", mapOf("demo" to demo))
        identifyJob = viewModelScope.launch(Dispatchers.IO) { runIdentify(demo) }
    }

    // ── Activity log ─────────────────────────────────────────────────────────
    private var identifyStartedAt = 0L
    private var liveStartedAt = 0L
    private var liveCycles = 0

    private fun notesOf(notes: List<ObdSession.EcuNote>) =
        notes.take(20).map { "0x%03X: %s".format(it.ecu, it.text) }

    private fun logModeResult(mode: J1979.Mode, result: Result<ModeResult>, durationMs: Long) {
        val base = mapOf("mode" to mode.code, "name" to mode.name, "duration_ms" to durationMs,
            "demo" to _ui.value.demo)
        val r = result.getOrNull()
        if (r == null) {
            ActivityLogger.error("obd", "OBD_MODE_ERROR", result.exceptionOrNull(), base)
            return
        }
        when (r) {
            is ModeResult.Dtcs -> ActivityLogger.event("obd", "OBD_DTC_READ", base + mapOf(
                "count" to r.data.values.values.sumOf { it.size },
                "codes" to r.data.values.entries.associate { "0x%03X".format(it.key) to it.value.take(50) },
                "nrc" to notesOf(r.data.notes),
            ))
            is ModeResult.Cleared -> ActivityLogger.event("obd", "OBD_DTC_CLEAR", base + mapOf(
                "confirmed" to true,
                "results" to r.data.values.entries.associate { "0x%03X".format(it.key) to it.value },
                "nrc" to notesOf(r.data.notes),
            ), if (r.data.values.values.all { it } && r.data.values.isNotEmpty())
                ActivityLogger.Level.INFO else ActivityLogger.Level.WARN)
            is ModeResult.Freeze -> ActivityLogger.event("obd", "OBD_FREEZE_FRAME", base + mapOf(
                "ecus" to r.data.values.size,
                "dtc" to r.data.values.entries.associate { "0x%03X".format(it.key) to it.value.dtc },
                "pids" to r.data.values.values.sumOf { it.values.size },
                "nrc" to notesOf(r.data.notes),
            ))
            is ModeResult.Monitor -> ActivityLogger.event("obd", "OBD_MONITOR_STATUS", base + mapOf(
                "mil" to r.data.values.entries.associate { "0x%03X".format(it.key) to it.value.milOn },
                "dtc_count" to r.data.values.values.sumOf { it.dtcCount },
                "nrc" to notesOf(r.data.notes),
            ))
            is ModeResult.Info -> ActivityLogger.event("obd", "OBD_VEHICLE_INFO", base + mapOf(
                "rows" to r.rows.size,
                "nrc" to notesOf(r.notes),
            ))
        }
    }

    private fun step(i: Int, state: StepState, detail: String = "") =
        _ui.update { s -> s.copy(steps = s.steps.mapIndexed { k, st -> if (k == i) st.copy(state = state, detail = detail) else st }) }

    private fun finishIdentify(ok: Boolean, title: String, msg: String) {
        runCatching {
            val st = _ui.value
            ActivityLogger.event("obd", "OBD_IDENTIFY_FINISH", mapOf(
                "ok" to ok, "title" to title, "demo" to st.demo,
                "duration_ms" to (System.currentTimeMillis() - identifyStartedAt),
                "ecus" to st.ecus.entries.map { "0x%03X %s".format(it.key, it.value) },
                "ymme" to st.vehicle?.ymme,
                "failed_steps" to st.steps.filter { it.state == StepState.FAIL || it.state == StepState.WARN }
                    .map { "${it.title} [${it.state}]: ${it.detail}" },
                "filter" to st.filterNote,
                "stopped_sources" to st.stoppedSources,
            ), if (ok) ActivityLogger.Level.INFO else ActivityLogger.Level.WARN)
        }
        // Bước chưa chạy tới → "Bỏ qua" để thanh tiến trình đầy
        _ui.update { s -> s.copy(steps = s.steps.map {
            if (it.state == StepState.WAITING || it.state == StepState.RUNNING) it.copy(state = StepState.SKIPPED, detail = "Skipped") else it
        }) }
        _ui.update { it.copy(phase = Phase.RESULT, identifyOk = ok, resultTitle = title, resultMessage = msg) }
    }

    private suspend fun runIdentify(demo: Boolean) {
        if (demo) {
            step(S.VCI, StepState.OK, "Simulated ECU (DEMO — data is not real)")
            step(S.STOP, StepState.OK, "Nothing is sent to the real bus")
            step(S.FILTER, StepState.OK, "Not applicable")
            _ui.update { it.copy(filterNote = "DEMO — VCI not used") }
        } else if (!runVciSteps()) return
        runEcuAndVin(demo)
    }

    /** Bước 1–3 với VCI thật. false = đã kết thúc (lỗi). */
    private suspend fun runVciSteps(): Boolean {
        // ── 1. VCI ─────────────────────────────────────────────────────────
        step(S.VCI, StepState.RUNNING)
        if (!usb.isConnected) {
            usb.connect()
            withTimeoutOrNull(6000) {
                usb.connectionState.first {
                    it is UsbSerialManager.ConnectionState.Connected || it is UsbSerialManager.ConnectionState.Error
                }
            }
        }
        val cs = usb.connectionState.value
        if (cs !is UsbSerialManager.ConnectionState.Connected) {
            val why = ((cs as? UsbSerialManager.ConnectionState.Error)?.message ?: "VCI not plugged in or USB permission not granted")
                .trimEnd('.')
            step(S.VCI, StepState.FAIL, why)
            finishIdentify(false, "Cannot connect to VCI", "$why.\nPlug in the VCI (CP2102), then tap \"Retry\".")
            return false
        }
        step(S.VCI, StepState.OK, cs.deviceName)

        // ── 2. Dừng luồng phát CAN khác ────────────────────────────────────
        step(S.STOP, StepState.RUNNING)
        val stopped = withContext(Dispatchers.Main) { ActiveTransmitters.stopAll() }
        _ui.update { it.copy(stoppedSources = stopped) }
        step(S.STOP, StepState.OK, if (stopped.isEmpty()) "No active transmitter" else "Stopped: ${stopped.joinToString()}")

        // ── 3. Bộ lọc ─────────────────────────────────────────────────────
        step(S.FILTER, StepState.RUNNING)
        usb.setCanBaud(500)
        delay(50)
        val fr = usb.setCanFilter(0x7E8, 0x7F8)
        val filterNote = when (fr) {
            FilterResult.APPLIED -> "VCI accepts 0x7E8–0x7EF only"
            FilterResult.UNSUPPORTED -> "Old firmware has no filter command — app filters (UART may overflow on a real vehicle)"
            FilterResult.FAILED -> "VCI rejected the filter — app filters"
            FilterResult.TIMEOUT -> "VCI did not answer the filter command — app filters"
            FilterResult.NOT_CONNECTED -> "VCI disconnected"
        }
        _ui.update { it.copy(filterNote = filterNote) }
        step(S.FILTER, if (fr == FilterResult.APPLIED) StepState.OK else StepState.WARN, filterNote)
        if (fr == FilterResult.NOT_CONNECTED) {
            finishIdentify(false, "VCI disconnected", filterNote); return false
        }
        return true
    }

    private suspend fun runEcuAndVin(demo: Boolean) {

        // ── 4. Tìm ECU ────────────────────────────────────────────────────
        step(S.ECU, StepState.RUNNING)
        val sup = session.supportedPids(0x01)
        if (sup.values.isEmpty()) {
            val nrc = sup.notes.joinToString { "0x%03X: %s".format(it.ecu, it.text) }
            val detail = if (nrc.isNotEmpty()) nrc else "No ECU answered 01 00"
            step(S.ECU, StepState.FAIL, detail)
            finishIdentify(false, "No OBD ECU found",
                "No ECU answered the OBD-II request (0x7DF) at 500 kbps.\n" +
                "• Turn the ignition ON (or start the engine).\n" +
                "• A bench with only IPC/BCM will not answer — J1979 is answered by engine/transmission ECUs (PCM/TCM).\n" +
                "• Vehicles with a gateway blocking the OBD port, or CAN 250 kbps/29-bit, are not supported by this VCI yet.")
            return
        }
        val ecuNames = sup.values.keys.sorted().associateWith { J1979.defaultEcuName(it) }.toMutableMap()
        // Tên ECU thật (Mode 09 0A) — không bắt buộc
        runCatching { session.readInfo(0x0A) }.getOrNull()?.values?.forEach { (ecu, data) ->
            J1979.parseEcuName(data)?.let { ecuNames[ecu] = it }
        }
        _ui.update { it.copy(ecus = ecuNames, supported01 = sup.values) }
        step(S.ECU, StepState.OK, ecuNames.entries.joinToString { "0x%03X %s".format(it.key, it.value) })

        // ── 5. VIN ────────────────────────────────────────────────────────
        step(S.VIN, StepState.RUNNING)
        val vin = session.readVin()
        if (vin == null) {
            step(S.VIN, StepState.FAIL, "No ECU returned the VIN (09 02)")
            ActivityLogger.event("obd", "OBD_VIN_FAILED", mapOf("ecus" to ecuNames.size),
                ActivityLogger.Level.WARN)
            step(S.YMME, StepState.FAIL, "No VIN")
            _ui.update { it.copy(vehicle = Vehicle(null, null, null, null)) }
            finishIdentify(false, "Cannot read VIN",
                "Found ${ecuNames.size} ECU(s) but none returned a VIN.\n" +
                "Older vehicles (before ~2005) may not support Mode 09. The other modes can still be used.")
            return
        }
        step(S.VIN, StepState.OK, "${vin.second} (from 0x%03X)".format(vin.first))

        // ── 6. YMME ───────────────────────────────────────────────────────
        step(S.YMME, StepState.RUNNING, "Offline decode + NHTSA vPIC…")
        val offline = VinDecoder.decode(vin.second)
        val online = if (demo) null else NhtsaVpic.decode(offline.vin)
        val vehicle = Vehicle(vin.second, vin.first, offline, online?.takeIf { it.make != null || it.model != null })
        _ui.update { it.copy(vehicle = vehicle) }
        val src = if (demo) "offline (DEMO)" else if (vehicle.online != null) "offline + NHTSA" else "offline (no network / no NHTSA data)"
        val ymmeState = if (vehicle.make != null && vehicle.year != null) StepState.OK else StepState.WARN
        step(S.YMME, ymmeState, "${vehicle.ymme} — $src")
        ActivityLogger.event("obd", "OBD_VIN_READ", mapOf(
            "vin" to vin.second, "ecu" to "0x%03X".format(vin.first),
            "make" to vehicle.make, "model" to vehicle.model, "year" to vehicle.year,
            "engine" to vehicle.engine, "source" to src, "demo" to demo,
        ))
        finishIdentify(true, if (demo) "Vehicle identified (DEMO)" else "Vehicle identified", vehicle.ymme)
    }

    // ════════════════════════════════════════════════════════════════════════
    //  2. Các mode
    // ════════════════════════════════════════════════════════════════════════

    fun enterModes() = _ui.update { it.copy(phase = Phase.MODES) }

    fun openMode(mode: J1979.Mode) {
        ActivityLogger.event("obd", "OBD_MODE_OPEN", mapOf("mode" to mode.code, "name" to mode.name))
        stopLive()
        _ui.update { it.copy(selectedMode = mode, modeResult = null, modeError = null, liveValues = emptyMap()) }
        // Mode 04 chờ người dùng xác nhận trên UI; Mode 01 tự chạy live data (không có nút Start)
        when (mode) {
            J1979.Mode.CLEAR_DTC -> Unit
            J1979.Mode.CURRENT_DATA -> startLive()
            else -> runMode(mode)
        }
    }

    fun closeMode() {
        stopLive()
        modeJob?.cancel()
        _ui.update { it.copy(selectedMode = null, modeResult = null, modeError = null, busy = false) }
    }

    fun confirmClearDtc() = runMode(J1979.Mode.CLEAR_DTC)

    fun refreshMode() {
        val m = _ui.value.selectedMode ?: return
        if (m == J1979.Mode.CURRENT_DATA) { stopLive(); startLive() } else runMode(m)
    }

    private fun runMode(mode: J1979.Mode) {
        modeJob?.cancel()
        _ui.update { it.copy(busy = true, modeError = null) }
        modeJob = viewModelScope.launch(Dispatchers.IO) {
            val modeStartedAt = System.currentTimeMillis()
            val result = runCatching {
                when (mode) {
                    J1979.Mode.CURRENT_DATA -> ModeResult.Monitor(session.readMonitorStatus())
                    J1979.Mode.FREEZE_FRAME -> ModeResult.Freeze(session.readFreezeFrame(session.readDtcs(0x03).values))
                    J1979.Mode.STORED_DTC, J1979.Mode.PENDING_DTC, J1979.Mode.PERMANENT_DTC ->
                        ModeResult.Dtcs(mode, session.readDtcs(mode.sid))
                    J1979.Mode.CLEAR_DTC -> ModeResult.Cleared(session.clearDtcs())
                    J1979.Mode.VEHICLE_INFO -> readVehicleInfo()
                }
            }
            if (result.exceptionOrNull() !is kotlinx.coroutines.CancellationException) {
                logModeResult(mode, result, System.currentTimeMillis() - modeStartedAt)
            }
            _ui.update {
                if (it.selectedMode != mode) it.copy(busy = false)
                else it.copy(
                    busy = false,
                    modeResult = result.getOrNull(),
                    modeError = result.exceptionOrNull()?.let { e -> "Error: ${e.message ?: e.javaClass.simpleName}" },
                )
            }
        }
    }

    private suspend fun readVehicleInfo(): ModeResult.Info {
        val rows = mutableListOf<InfoRow>()
        val notes = mutableListOf<ObdSession.EcuNote>()
        for (t in J1979.INFO_TYPES) {
            val r = session.readInfo(t.id)
            notes += r.notes
            for ((ecu, data) in r.values.toSortedMap()) {
                val values: List<String> = when (t.id) {
                    0x02 -> listOfNotNull(J1979.parseVin(data))
                    0x04 -> J1979.parseCalIds(data)
                    0x06 -> J1979.parseCvns(data)
                    0x0A -> listOfNotNull(J1979.parseEcuName(data))
                    else -> listOf(hex(data))
                }
                values.forEach { rows += InfoRow(ecu, t.name, it) }
            }
        }
        return ModeResult.Info(rows, notes.distinct())
    }

    // ── Live data (Mode 01) ─────────────────────────────────────────────────

    /** PID live data = PID mà ECU báo hỗ trợ, trừ bitmap và PID 01 (đã có ở readiness). */
    fun livePids(): List<Int> = _ui.value.supported01.values.flatten().toSortedSet()
        .filter { !J1979.isSupportBitmapPid(it) && it != 0x01 && it != 0x13 && it != 0x1D }

    fun toggleLive() { if (_ui.value.liveRunning) stopLive() else startLive() }

    private fun startLive() {
        val pids = livePids()
        if (pids.isEmpty()) {
            _ui.update { it.copy(modeError = "The ECU reports no live data PIDs") }
            return
        }
        _ui.update { it.copy(liveRunning = true, modeError = null) }
        liveStartedAt = System.currentTimeMillis()
        liveCycles = 0
        ActivityLogger.event("obd", "OBD_LIVE_START", mapOf("pids" to pids.size, "demo" to _ui.value.demo))
        liveJob = viewModelScope.launch(Dispatchers.IO) {
            try {
                while (isActive) {
                    val t0 = System.currentTimeMillis()
                    // MIL/readiness cũng cập nhật mỗi chu kỳ
                    val mon = session.readMonitorStatus()
                    if (mon.values.isNotEmpty()) _ui.update { s ->
                        if (s.selectedMode == J1979.Mode.CURRENT_DATA) s.copy(modeResult = ModeResult.Monitor(mon)) else s
                    }
                    for (pid in pids) {
                        if (!isActive) break
                        val r = session.readPid(pid)
                        if (r.values.isNotEmpty()) {
                            _ui.update { s -> s.copy(liveValues = s.liveValues + (pid to r.values)) }
                        }
                    }
                    _ui.update { it.copy(liveCycleMs = System.currentTimeMillis() - t0) }
                    liveCycles++
                    delay(50)
                }
            } finally {
                _ui.update { it.copy(liveRunning = false) }
            }
        }
    }

    fun stopLive() {
        if (liveJob != null) {
            ActivityLogger.event("obd", "OBD_LIVE_STOP", mapOf(
                "duration_ms" to (System.currentTimeMillis() - liveStartedAt),
                "cycles" to liveCycles, "last_cycle_ms" to _ui.value.liveCycleMs,
                "pids_with_values" to _ui.value.liveValues.size,
            ))
        }
        liveJob?.cancel()
        liveJob = null
        _ui.update { it.copy(liveRunning = false) }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Rời màn OBD → trả VCI về trạng thái cho Raw Monitor / Active Test
    // ════════════════════════════════════════════════════════════════════════

    override fun onCleared() {
        identifyJob?.cancel()
        modeJob?.cancel()
        liveJob?.cancel()
        super.onCleared()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            withContext(NonCancellable) {
                if (usb.isConnected) {
                    usb.clearCanFilter()
                    usb.setCanBaud(usb.preferredCanKbps)
                }
            }
        }
    }
}
