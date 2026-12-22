package com.example.bkdiagnostic.communication

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import com.example.bkdiagnostic.ActivityLogger
import com.hoho.android.usbserial.driver.UsbSerialPort
import com.hoho.android.usbserial.driver.UsbSerialProber
import android.content.pm.ApplicationInfo
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onSubscription
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.async

/**
 * Quản lý kết nối USB Serial với module CP2102 (STM32 → CP2102 → USB → Android).
 *
 * Sử dụng singleton qua [getInstance] — lấy từ [BKDiagnosticApp.usbSerialManager].
 *
 * Luồng sử dụng:
 *   1. Gọi [connect] khi thiết bị USB được cắm vào hoặc khi người dùng nhấn "Kết nối"
 *   2. Lắng nghe [connectionState] để biết trạng thái
 *   3. Lắng nghe [canFrames] để nhận CAN frame từ STM32
 *   4. Gọi [sendFrame] để gửi lệnh lên STM32 (ví dụ: OBD2 request)
 *   5. Gọi [disconnect] khi không cần nữa
 */
class UsbSerialManager private constructor(private val context: Context) {

    // ── Trạng thái kết nối ──────────────────────────────────────────────────

    sealed class ConnectionState {
        object Disconnected : ConnectionState()
        object Searching : ConnectionState()
        data class AwaitingPermission(val device: UsbDevice) : ConnectionState()
        data class Connected(val deviceName: String, val baudRate: Int) : ConnectionState()
        data class Error(val message: String) : ConnectionState()
    }

    private val _state = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _state.asStateFlow()

    val isConnected get() = _state.value is ConnectionState.Connected

    // ── Luồng CAN frames đến ────────────────────────────────────────────────

    // Buffer lớn + DROP_OLDEST: subscriber chậm sẽ mất frame cũ nhất thay vì
    // suspend read loop. Tránh CP2102 FIFO overflow khi UI/Supabase upload chậm.
    private val _canFrames = MutableSharedFlow<CanFrame>(
        extraBufferCapacity = 1024,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val canFrames: SharedFlow<CanFrame> = _canFrames.asSharedFlow()

    // ACK/ERROR/STATUS: tần suất thấp nhưng vẫn DROP_OLDEST để không block parser
    private val _rawFrames = MutableSharedFlow<ParsedFrame>(
        extraBufferCapacity = 256,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val rawFrames: SharedFlow<ParsedFrame> = _rawFrames.asSharedFlow()

    // ── Nội bộ ──────────────────────────────────────────────────────────────

    // ── Preferred settings (updated by SettingsViewModel) ───────────────────

    /** Tốc độ UART giữa Android → CP2102 → STM32. Cố định 460800 baud 8N1. */
    val preferredBaudRate: Int = 460800

    /** Tốc độ CAN bus gửi cho STM32 ngay sau khi kết nối. Mặc định 500 kbps. */
    var preferredCanKbps: Int = 500

    /**
     * Tự kết nối lại khi cổng serial bị ngắt (transient disconnect).
     * Lưu ý: chỉ hoạt động khi thiết bị vẫn còn cắm — không phát hiện
     * unplug/replug (cần ACTION_USB_DEVICE_ATTACHED cho trường hợp đó).
     */
    var autoReconnect: Boolean = true

    // ── Internal ─────────────────────────────────────────────────────────────

    private val usbManager = context.getSystemService(Context.USB_SERVICE) as UsbManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var serialPort: UsbSerialPort? = null
    private val parser = FrameProtocol.StreamParser()
    private var receiverRegistered = false

    // Serialize tất cả write lên cổng serial. usb-serial-for-android KHÔNG
    // thread-safe — concurrent write từ gauge stream + active test + DTC sẽ
    // interleave byte → STM32 thấy BAD_FRAME → drop lệnh.
    private val writeMutex = Mutex()

    private val ACTION_USB_PERMISSION = "com.example.bkdiagnostic.USB_PERMISSION"

    private val permissionReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context, intent: Intent) {
            if (intent.action != ACTION_USB_PERMISSION) return
            val granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
            val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
            }
            if (granted && device != null) {
                openPort(device)
            } else {
                ActivityLogger.event("usb", "USB_PERMISSION_DENIED",
                    mapOf("vid" to device?.vendorId, "pid" to device?.productId), ActivityLogger.Level.WARN)
                _state.value = ConnectionState.Error("USB permission denied.")
            }
        }
    }

    // ── Public API ───────────────────────────────────────────────────────────

    /**
     * Tìm CP2102 đang cắm và yêu cầu kết nối.
     * Nếu chưa có quyền USB → hộp thoại hệ thống sẽ xuất hiện.
     * Nếu không tìm thấy thiết bị tương thích → [ConnectionState.Error].
     */
    fun connect(baudRate: Int = preferredBaudRate, canBaudKbps: Int = preferredCanKbps) {
        if (simEnabled()) { startSim(); return }
        _state.value = ConnectionState.Searching

        val drivers = UsbSerialProber.getDefaultProber().findAllDrivers(usbManager)
        if (drivers.isEmpty()) {
            ActivityLogger.event("usb", "USB_NOT_FOUND", level = ActivityLogger.Level.WARN)
            _state.value = ConnectionState.Error("VCI not found. Check the USB OTG cable.")
            return
        }

        val driver = drivers.first()
        val device = driver.device

        registerPermissionReceiver()

        if (usbManager.hasPermission(device)) {
            openPort(device, baudRate, canBaudKbps)
        } else {
            _state.value = ConnectionState.AwaitingPermission(device)
            ActivityLogger.event("usb", "USB_PERMISSION_REQUEST",
                mapOf("vid" to device.vendorId, "pid" to device.productId))
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                PendingIntent.FLAG_MUTABLE else 0
            val pi = PendingIntent.getBroadcast(context, 0,
                Intent(ACTION_USB_PERMISSION), flags)
            usbManager.requestPermission(device, pi)
        }
    }

    /** Ngắt kết nối và dọn dẹp */
    fun disconnect() {
        ActivityLogger.event("usb", "USB_DISCONNECT", mapOf("was_connected" to isConnected))
        simJob?.cancel(); simJob = null
        runCatching { serialPort?.close() }
        serialPort = null
        parser.reset()
        _state.value = ConnectionState.Disconnected
        if (receiverRegistered) {
            runCatching { context.unregisterReceiver(permissionReceiver) }
            receiverRegistered = false
        }
    }

    /**
     * Gửi 1 CAN frame lên STM32 (sẽ được STM32 đặt lên CAN bus).
     * Không chờ phản hồi — phản hồi sẽ đến qua [canFrames].
     *
     * Thread-safe: tất cả call serialize qua [writeMutex] để tránh byte-level
     * interleaving giữa gauge stream / active test / DTC request.
     */
    suspend fun sendFrame(frame: CanFrame) = withContext(Dispatchers.IO) {
        if (isSimulated) {
            delay(2)
            _rawFrames.emit(ParsedFrame(FrameProtocol.TYPE_ACK, byteArrayOf(FrameProtocol.CMD_SEND_CAN)))
            return@withContext
        }
        val bytes = FrameProtocol.encodeSendCan(frame)
        writeMutex.withLock {
            runCatching { serialPort?.write(bytes, 200) }
        }
    }

    /** Gửi lệnh đặt tốc độ CAN bus cho STM32 (gọi trước khi bắt đầu chẩn đoán) */
    suspend fun setCanBaud(baudKbps: Int) = withContext(Dispatchers.IO) {
        if (isSimulated) return@withContext
        val bytes = FrameProtocol.encodeSetBaud(baudKbps)
        writeMutex.withLock {
            runCatching { serialPort?.write(bytes, 200) }
        }.also { r ->
            ActivityLogger.event("usb", "USB_SET_CAN_BAUD", mapOf(
                "kbps" to baudKbps,
                "connected" to (serialPort != null),
                "ok" to r.isSuccess,
                "error" to r.exceptionOrNull()?.message,
            ), if (r.isSuccess) ActivityLogger.Level.INFO else ActivityLogger.Level.WARN)
        }
    }

    // ── Bộ lọc RX phần cứng (lệnh 0x21, firmware 2026-12-11+) ───────────────

    enum class FilterResult {
        /** Firmware xác nhận ACK — bộ lọc đã áp dụng. */
        APPLIED,
        /** Firmware cũ không biết lệnh 0x21 (ERROR UNKNOWN_TYPE) — vẫn nhận tất cả. */
        UNSUPPORTED,
        /** Firmware báo lỗi khi đổi mode MCP2515. */
        FAILED,
        /** Không có phản hồi (mất kết nối / firmware treo). */
        TIMEOUT,
        NOT_CONNECTED,
    }

    /** Bộ lọc đang bật trên VCI (null = nhận tất cả / không rõ). Raw Monitor có thể hiển thị. */
    private val _canFilter = MutableStateFlow<Pair<Int, Int>?>(null)
    val canFilter: StateFlow<Pair<Int, Int>?> = _canFilter.asStateFlow()

    /**
     * Đặt bộ lọc RX của MCP2515 và CHỜ phản hồi (ACK 0x21 hoặc ERROR).
     * mask = 0 → tắt lọc. An toàn với firmware cũ: trả [FilterResult.UNSUPPORTED].
     */
    suspend fun setCanFilter(id: Int, mask: Int, timeoutMs: Long = 500): FilterResult =
        withContext(Dispatchers.IO) {
            if (isSimulated) {
                _canFilter.value = if ((mask and 0x7FF) == 0) null else (id and 0x7FF) to (mask and 0x7FF)
                return@withContext FilterResult.APPLIED
            }
            val port = serialPort ?: return@withContext FilterResult.NOT_CONNECTED
            val bytes = FrameProtocol.encodeSetFilter(id, mask)
            val result = withTimeoutOrNull(timeoutMs) {
                // Subscribe TRƯỚC khi gửi để không lỡ phản hồi nhanh
                val ready = CompletableDeferred<Unit>()
                val answer = async {
                    rawFrames
                        .onSubscription { ready.complete(Unit) }
                        .first { pf ->
                            (pf.type == FrameProtocol.TYPE_ACK &&
                                pf.payload.firstOrNull() == FrameProtocol.CMD_SET_FILTER) ||
                            (pf.type == FrameProtocol.TYPE_ERROR &&
                                pf.payload.firstOrNull()?.toInt()?.and(0xFF).let {
                                    it == FrameProtocol.ErrorCode.UNKNOWN_TYPE ||
                                    it == FrameProtocol.ErrorCode.FILTER_FAIL ||
                                    it == FrameProtocol.ErrorCode.BAD_LENGTH
                                })
                        }
                }
                ready.await()
                writeMutex.withLock { runCatching { port.write(bytes, 200) } }
                val pf = answer.await()
                when {
                    pf.type == FrameProtocol.TYPE_ACK -> FilterResult.APPLIED
                    (pf.payload[0].toInt() and 0xFF) == FrameProtocol.ErrorCode.UNKNOWN_TYPE ->
                        FilterResult.UNSUPPORTED
                    else -> FilterResult.FAILED
                }
            } ?: FilterResult.TIMEOUT
            if (result == FilterResult.APPLIED) {
                _canFilter.value = if ((mask and 0x7FF) == 0) null else (id and 0x7FF) to (mask and 0x7FF)
            }
            ActivityLogger.event("usb", "USB_SET_FILTER", mapOf(
                "id" to "0x%03X".format(id and 0x7FF),
                "mask" to "0x%03X".format(mask and 0x7FF),
                "result" to result.name,
            ), if (result == FilterResult.FAILED || result == FilterResult.TIMEOUT)
                ActivityLogger.Level.WARN else ActivityLogger.Level.INFO)
            result
        }

    /** Tắt lọc (nhận tất cả) — gọi khi rời màn OBD. */
    suspend fun clearCanFilter(): FilterResult = setCanFilter(0, 0)

    // ── Nội bộ ──────────────────────────────────────────────────────────────

    private fun openPort(device: UsbDevice, baudRate: Int = preferredBaudRate,
                          canBaudKbps: Int = preferredCanKbps) {
        scope.launch {
            runCatching {
                val drivers = UsbSerialProber.getDefaultProber().findAllDrivers(usbManager)
                val driver = drivers.firstOrNull { it.device == device }
                    ?: throw Exception("No driver for this USB device.")

                val connection = usbManager.openDevice(driver.device)
                    ?: throw Exception("Cannot open the USB connection.")

                val port = driver.ports[0]
                port.open(connection)
                port.setParameters(baudRate, 8, UsbSerialPort.STOPBITS_1, UsbSerialPort.PARITY_NONE)
                serialPort = port

                _state.value = ConnectionState.Connected(
                    deviceName = device.productName ?: "CP2102",
                    baudRate = baudRate
                )

                // Đặt tốc độ CAN bus theo setting (mặc định 500 kbps)
                delay(200)
                val baudCmd = FrameProtocol.encodeSetBaud(canBaudKbps)
                port.write(baudCmd, 500)
                // VCI có thể còn giữ bộ lọc OBD từ phiên trước (app bị kill giữa
                // chừng) → luôn đưa về "nhận tất cả" cho Raw Monitor/Active Test.
                // Firmware cũ trả ERROR 0x04 — vô hại, không ai đang chờ.
                delay(20)
                port.write(FrameProtocol.encodeSetFilter(0, 0), 500)
                _canFilter.value = null

                ActivityLogger.event("usb", "USB_CONNECTED", mapOf(
                    "device" to (device.productName ?: "CP2102"),
                    "vid" to device.vendorId,
                    "pid" to device.productId,
                    "uart_baud" to baudRate,
                    "can_kbps" to canBaudKbps,
                ))

                // Bắt đầu vòng lặp đọc
                startReadLoop(port)
            }.onFailure { e ->
                ActivityLogger.error("usb", "USB_CONNECT_FAILED", e,
                    mapOf("vid" to device.vendorId, "pid" to device.productId))
                _state.value = ConnectionState.Error(e.message ?: "USB connection error.")
            }
        }
    }

    private fun startReadLoop(port: UsbSerialPort) {
        scope.launch {
            // 1024 bytes = ~78 CAN frame (13 byte/frame) mỗi lần đọc — 4x so với 256
            val buf = ByteArray(1024)
            while (isActive && serialPort != null) {
                runCatching {
                    // Timeout 50ms: polling nhanh hơn, giảm tích lũy trong UART FIFO
                    val len = port.read(buf, 50)
                    if (len > 0) {
                        // coerceAtMost đảm bảo len không vượt quá buf.size nếu USB driver vi phạm contract
                        val frames = parser.feed(buf, len.coerceAtMost(buf.size))
                        frames.forEach { pf -> handleParsedFrame(pf) }
                    }
                }.onFailure { e ->
                    ActivityLogger.event("usb", "USB_LINK_LOST", mapOf(
                        "error" to (e.message ?: e.javaClass.simpleName),
                        "auto_reconnect" to autoReconnect,
                    ), ActivityLogger.Level.WARN)
                    serialPort = null
                    _state.value = ConnectionState.Disconnected
                    if (autoReconnect) {
                        delay(2000)
                        connect()
                    }
                    return@launch
                }
            }
        }
    }

    private suspend fun handleParsedFrame(pf: ParsedFrame) {
        _rawFrames.emit(pf)          // emit all frames for external observers (e.g. CanSenderViewModel)
        when (pf.type) {
            FrameProtocol.TYPE_CAN_RX -> {
                val frame = FrameProtocol.parseCanPayload(pf.payload) ?: return
                _canFrames.emit(frame)
            }
            FrameProtocol.TYPE_ERROR -> {
                // Handled by rawFrames subscribers (e.g. CanSenderViewModel)
                logFirmwareError(pf.payload.firstOrNull()?.toInt()?.and(0xFF) ?: -1)
            }
            // ACK and STATUS: handled by rawFrames subscribers
        }
    }

    // ── VCI giả lập, chỉ có ở bản debug ─────────────────────────────────────
    // Dùng để chụp ảnh tài liệu khi không có bench. Bật/tắt bằng adb:
    //   adb shell run-as com.example.bkdiagnostic touch files/sim_vci
    //   adb shell run-as com.example.bkdiagnostic rm files/sim_vci
    // Phát lại khung RX thật ghi trên bench (src/debug/assets/sim/bench_capture.csv) đúng nhịp thời gian,
    // lặp vòng; mỗi lệnh gửi nhận ACK như firmware thật. Bản release không có tệp này nên không bật được.
    private var simJob: Job? = null
    val isSimulated get() = simJob?.isActive == true

    private fun simEnabled(): Boolean {
        val debuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        return debuggable && java.io.File(context.filesDir, "sim_vci").exists()
    }

    private fun startSim() {
        if (isSimulated) return
        val lines = runCatching {
            context.assets.open("sim/bench_capture.csv").bufferedReader().readLines()
        }.getOrNull()?.filter { it.isNotBlank() && !it.startsWith("#") }
        if (lines.isNullOrEmpty()) {
            _state.value = ConnectionState.Error("Simulated VCI: capture file missing.")
            return
        }
        val frames = lines.map { ln ->
            val (dt, id, hex) = ln.split(",")
            val data = ByteArray(8)
            val n = hex.length / 2
            for (i in 0 until n) data[i] = hex.substring(2 * i, 2 * i + 2).toInt(16).toByte()
            Triple(dt.toLong(), id.toInt(16), n to data)
        }
        _state.value = ConnectionState.Connected("Simulated VCI", preferredBaudRate)
        ActivityLogger.event("usb", "USB_SIM_START", mapOf("frames" to frames.size))
        simJob = scope.launch {
            while (isActive) {
                for ((dt, id, d) in frames) {
                    if (!isActive) break
                    if (dt > 0) delay(dt)
                    val f = _canFilter.value
                    if (f != null && (id and f.second) != (f.first and f.second)) continue
                    val payload = ByteArray(13)
                    payload[0] = (id ushr 24).toByte(); payload[1] = (id ushr 16).toByte()
                    payload[2] = (id ushr 8).toByte(); payload[3] = id.toByte()
                    payload[4] = d.first.toByte(); d.second.copyInto(payload, 5)
                    handleParsedFrame(ParsedFrame(FrameProtocol.TYPE_CAN_RX, payload))
                }
            }
        }
    }

    // ── Activity log: lỗi firmware ──────────────────────────────────────────
    // Chuyển trạng thái bus (warning/passive/off/recovered) → ghi ngay.
    // Lỗi lặp lại (send fail, bad frame, overflow…) → gộp, tối đa 1 dòng / 10 s.
    private val fwErrorCounts = HashMap<Int, Int>()
    private var fwErrorWindowStart = 0L

    private fun logFirmwareError(code: Int) {
        val busEvent = when (code) {
            FrameProtocol.ErrorCode.BUS_OFF       -> "CAN_BUS_OFF"
            FrameProtocol.ErrorCode.BUS_RECOVERED -> "CAN_BUS_RECOVERED"
            FrameProtocol.ErrorCode.BUS_PASSIVE   -> "CAN_BUS_PASSIVE"
            FrameProtocol.ErrorCode.BUS_WARNING   -> "CAN_BUS_WARNING"
            else -> null
        }
        if (busEvent != null) {
            ActivityLogger.event("usb", busEvent, mapOf("code" to "0x%02X".format(code)),
                if (code == FrameProtocol.ErrorCode.BUS_RECOVERED) ActivityLogger.Level.INFO
                else ActivityLogger.Level.WARN)
            return
        }
        val now = System.currentTimeMillis()
        fwErrorCounts[code] = (fwErrorCounts[code] ?: 0) + 1
        // Lỗi đầu tiên sau ≥10 s yên tĩnh → ghi ngay (kèm số lỗi tích luỹ từ cửa sổ trước)
        if (now - fwErrorWindowStart >= 10_000) {
            ActivityLogger.event("usb", "USB_FW_ERRORS", mapOf(
                "window_ms" to if (fwErrorWindowStart == 0L) 0 else (now - fwErrorWindowStart),
                "counts" to fwErrorCounts.entries.associate { "0x%02X".format(it.key) to it.value },
            ), ActivityLogger.Level.WARN)
            fwErrorCounts.clear()
            fwErrorWindowStart = now
        }
    }

    private fun registerPermissionReceiver() {
        if (receiverRegistered) return
        val filter = IntentFilter(ACTION_USB_PERMISSION)
        androidx.core.content.ContextCompat.registerReceiver(
            context, permissionReceiver, filter,
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
        )
        receiverRegistered = true
    }

    fun destroy() {
        disconnect()
        scope.cancel()
    }

    // ── Singleton ────────────────────────────────────────────────────────────

    companion object {
        @Volatile private var INSTANCE: UsbSerialManager? = null

        fun getInstance(context: Context): UsbSerialManager =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: UsbSerialManager(context.applicationContext).also { INSTANCE = it }
            }
    }
}
