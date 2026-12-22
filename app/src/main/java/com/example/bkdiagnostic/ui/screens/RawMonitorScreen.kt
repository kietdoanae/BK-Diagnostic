package com.example.bkdiagnostic.ui.screens

import android.app.Application
import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bkdiagnostic.R
import com.example.bkdiagnostic.diagnostic.CanSendEntry
import com.example.bkdiagnostic.diagnostic.CanSenderViewModel
import com.example.bkdiagnostic.diagnostic.CanSenderViewModelFactory
import com.example.bkdiagnostic.diagnostic.DiagnosticViewModel
import com.example.bkdiagnostic.diagnostic.Direction
import com.example.bkdiagnostic.diagnostic.RawFrameEntry
import com.example.bkdiagnostic.diagnostic.SendStatus
import com.example.bkdiagnostic.supabaseClient
import com.example.bkdiagnostic.ui.components.TechColors
import com.example.bkdiagnostic.ui.components.TechGaugeRing
import com.example.bkdiagnostic.ui.components.TechHeader
import com.example.bkdiagnostic.ui.components.TechStatusChip
import com.example.bkdiagnostic.ui.components.keepColorsUnderInversion
import com.example.bkdiagnostic.communication.UsbSerialManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.text.TextStyle
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ── Màu sắc ─────────────────────────────────────────────────────────────────
// Dark "engineering terminal" look — phù hợp với hex bytes và monospace.
// Giữ tone đen-xanh đậm cho data area (đọc dễ trên ánh đèn workshop),
// thêm tone xanh navy cho chrome (top bar / tabs / stats) cho hiện đại hơn.
private val BgTerminal  = Color(0xFFF5F7FA)   // background data area
private val BgRow       = Color(0xFFFFFFFF)
private val BgRowAlt    = Color(0xFFF8FAFC)
private val BgHeader    = Color(0xFFEEF2F7)   // chrome chính (navy đậm)
private val BgChrome    = Color(0xFFFFFFFF)   // chrome thứ cấp (stats/tabs)
private val BgBottomBar = Color(0xFFFFFFFF)   // action bar
private val ColorGreen  = Color(0xFF2E7D32)
private val ColorYellow = Color(0xFFB26A00)
private val ColorGray   = Color(0xFF607D8B)
private val ColorTeal   = Color(0xFF00796B)
private val ColorRed    = Color(0xFFD32F2F)
private val ColorBlue   = Color(0xFF1565C0)
private val ColorOrange = Color(0xFFE64A19)
private val ColorMuted  = Color(0xFFCFD8DC)
private val ColorAccent = Color(0xFF1565C0)   // accent cho selected tab + stat values

// ── Column widths (chia sẻ giữa header và data rows) ────────────────────────
private val W_SEQ     = 92.dp  // đủ 7 chữ số, không xuống dòng
private val W_ADDR    = 112.dp
private val W_DELAY   = 110.dp
private val W_DECODED = 300.dp

// ════════════════════════════════════════════════════════════════════════════
//  RawMonitorScreen
// ════════════════════════════════════════════════════════════════════════════

@Composable
fun RawMonitorScreen(
    viewModel: DiagnosticViewModel,
    onBack: () -> Unit
) {
    val canSenderVm: CanSenderViewModel = viewModel(
        factory = CanSenderViewModelFactory(LocalContext.current.applicationContext as Application)
    )
    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
    val online = connectionState is UsbSerialManager.ConnectionState.Connected

    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgTerminal)
    ) {
        // ── Header kiểu máy chẩn đoán + tab chuyển chế độ ─────────────────────
        TechHeader(
            title = stringResource(R.string.raw_monitor_title),
            subtitle = viewModel.protocolConfig?.displayName ?: "${viewModel.brandId} ${viewModel.modelId}",
            onBack = onBack,
            trailing = {
                com.example.bkdiagnostic.ui.components.VciConnectChip(
                    state = connectionState,
                    onConnect = { viewModel.connectUsb() },
                    onDisconnect = { viewModel.disconnectUsb() }
                )
                ModernTabRow(selectedTab = selectedTab, onTabSelected = {
                    if (it != selectedTab) com.example.bkdiagnostic.ActivityLogger.event("raw_monitor", "RAW_TAB_OPEN",
                        mapOf("tab" to if (it == 0) "monitor" else "can_send"))
                    selectedTab = it
                })
            }
        )

        // ── Tab content ───────────────────────────────────────────────────────
        when (selectedTab) {
            0 -> MonitorTabContent(viewModel = viewModel)
            1 -> CanSendTab(vm = canSenderVm)
        }
    }
}

// ── Tab segmented control (nằm trong header) ────────────────────────────────

@Composable
private fun ModernTabRow(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val tabs = listOf(
        Triple("MONITOR",  Icons.Filled.Visibility, 0),
        Triple("SEND",     Icons.AutoMirrored.Filled.Send, 1)
    )
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color.Black.copy(alpha = 0.28f))
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(6.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        tabs.forEach { (label, icon, idx) ->
            val selected = selectedTab == idx
            Surface(
                modifier = Modifier.height(48.dp),
                color = if (selected) TechColors.Cyan.copy(alpha = 0.28f) else Color.Transparent,
                shape = RoundedCornerShape(4.dp),
                border = if (selected) BorderStroke(1.5.dp, TechColors.Cyan) else null,
                onClick = { onTabSelected(idx) }
            ) {
                Row(
                    modifier = Modifier.fillMaxHeight().padding(horizontal = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) Color.White else Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = label,
                        color = if (selected) Color.White else Color.White.copy(alpha = 0.6f),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
//  Monitor tab (existing content)
// ════════════════════════════════════════════════════════════════════════════

/** Filter chiều cho Monitor tab + CSV export */
private enum class DirFilter { BOTH, TX, RX }

@Composable
private fun MonitorTabContent(viewModel: DiagnosticViewModel) {
    val rawLog by viewModel.rawFrameLog.collectAsStateWithLifecycle()
    val responseCanId = viewModel.protocolConfig?.responseCanId
    val context = LocalContext.current

    var paused by remember { mutableStateOf(false) }
    var frozenLog by remember { mutableStateOf<List<RawFrameEntry>>(emptyList()) }
    // Khi tạm dừng: giữ toàn bộ buffer (cho export) và số đếm tại thời điểm dừng
    var frozenFull by remember { mutableStateOf<List<RawFrameEntry>>(emptyList()) }
    var frozenCounts by remember { mutableStateOf(0 to 0) }
    var dirFilter by remember { mutableStateOf(DirFilter.BOTH) }

    // Lấy data đang hiển thị: pause → frozen, không pause → live
    val sourceLog = if (paused) frozenLog else rawLog
    // Áp filter direction (chỉ ảnh hưởng hiển thị + export, NOT Supabase upload)
    val displayLog = remember(sourceLog, dirFilter) {
        when (dirFilter) {
            DirFilter.BOTH -> sourceLog
            DirFilter.TX   -> sourceLog.filter { it.direction == Direction.TX }
            DirFilter.RX   -> sourceLog.filter { it.direction == Direction.RX }
        }
    }
    // DELAY = thời gian từ frame trước CÙNG CAN ID và cùng chiều (đo chu kỳ gửi của từng ID)
    val delays = remember(displayLog) { perIdDelays(displayLog) }
    // Số TX / RX trên toàn buffer (store đếm sẵn, không duyệt lại list)
    val (txCount, rxCount) = remember(sourceLog, paused) {
        if (paused) frozenCounts else com.example.bkdiagnostic.diagnostic.UnifiedRawFrameStore.counts()
    }
    val bufferCount = when (dirFilter) {
        DirFilter.BOTH -> txCount + rxCount
        DirFilter.TX   -> txCount
        DirFilter.RX   -> rxCount
    }
    // Export lấy toàn bộ buffer, không chỉ cửa sổ đang hiển thị
    fun exportFrames(): List<RawFrameEntry> {
        val all = if (paused) frozenFull else com.example.bkdiagnostic.diagnostic.UnifiedRawFrameStore.snapshot()
        return when (dirFilter) {
            DirFilter.BOTH -> all
            DirFilter.TX   -> all.filter { it.direction == Direction.TX }
            DirFilter.RX   -> all.filter { it.direction == Direction.RX }
        }
    }

    var exportMessage by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    // Resolve strings needed inside non-composable lambdas
    val strExportSuccess = stringResource(R.string.raw_monitor_export_success)
    val strExportError   = stringResource(R.string.raw_monitor_export_error)

    // Auto-scroll xuống cuối khi có frame mới (chỉ khi đang live)
    LaunchedEffect(displayLog.lastOrNull()?.seq, paused) {
        if (!paused && displayLog.isNotEmpty()) {
            listState.scrollToItem(displayLog.size - 1)
        }
    }

    // Tự ẩn toast sau 3 giây
    LaunchedEffect(exportMessage) {
        if (exportMessage != null) {
            delay(3000)
            exportMessage = null
        }
    }

    // Tính frame rate trong 2 giây gần nhất
    val nowMs = remember(displayLog) { System.currentTimeMillis() }
    val recentRate = remember(displayLog, paused) {
        if (displayLog.size < 2) 0
        else {
            val cutoff = nowMs - 2000
            displayLog.count { it.timestampMs >= cutoff } / 2
        }
    }
    val uniqueIds = remember(displayLog) { displayLog.distinctBy { it.canId }.size }

    Column(modifier = Modifier.fillMaxSize()) {
        // ── Stats strip ──────────────────────────────────────────────────────
        StatsStrip(
            paused = paused,
            frameCount = bufferCount,
            framesPerSec = recentRate,
            uniqueIds = uniqueIds
        )

        // ── Direction filter segmented control ───────────────────────────────
        DirectionFilterBar(
            current  = dirFilter,
            txCount  = txCount,
            rxCount  = rxCount,
            onChange = {
                if (it != dirFilter) com.example.bkdiagnostic.ActivityLogger.event("raw_monitor", "RAW_FILTER_CHANGE",
                    mapOf("direction" to it.name, "frames" to txCount + rxCount))
                dirFilter = it
            }
        )

        // ── Header cột cố định ───────────────────────────────────────────────
        FrameTableHeader()

        // ── Danh sách frame + empty state ────────────────────────────────────
        Box(modifier = Modifier.weight(1f)) {
            if (displayLog.isEmpty()) {
                EmptyState()
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 4.dp)
                ) {
                    itemsIndexed(
                        items = displayLog,
                        key = { _, entry -> entry.seq }
                    ) { index, entry ->
                        val delayMs = delays.getOrElse(index) { 0L }
                        RawFrameRow(
                            entry = entry,
                            delayMs = delayMs,
                            responseCanId = responseCanId,
                            isEven = index % 2 == 0
                        )
                    }
                }
            }

            // Toast thông báo export
            exportMessage?.let { msg ->
                val isSuccess = msg.startsWith("✓")
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = if (isSuccess) Color(0xFF1B5E20) else Color(0xFF7F0000),
                    shadowElevation = 8.dp
                ) {
                    Text(
                        text = msg,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
                    )
                }
            }
        }

        // ── Bottom action bar ─────────────────────────────────────────────────
        BottomActionBar(
            paused = paused,
            frameCount = bufferCount,
            onTogglePause = {
                if (!paused) {
                    frozenLog = rawLog
                    frozenFull = com.example.bkdiagnostic.diagnostic.UnifiedRawFrameStore.snapshot()
                    frozenCounts = com.example.bkdiagnostic.diagnostic.UnifiedRawFrameStore.counts()
                }
                paused = !paused
                com.example.bkdiagnostic.ActivityLogger.event("raw_monitor", if (paused) "RAW_PAUSE" else "RAW_RESUME",
                    mapOf("frames" to txCount + rxCount))
            },
            onClear = {
                com.example.bkdiagnostic.ActivityLogger.event("raw_monitor", "RAW_CLEAR", mapOf("frames_cleared" to txCount + rxCount))
                viewModel.clearRawLog()
                if (paused) { frozenLog = emptyList(); frozenFull = emptyList(); frozenCounts = 0 to 0 }
            },
            onExport = {
                val toExport = exportFrames()
                val result = exportToCsv(context, toExport, viewModel.brandId, viewModel.modelId)
                if (result == null) {
                    com.example.bkdiagnostic.ActivityLogger.event("raw_monitor", "RAW_EXPORT_FAILED", mapOf(
                        "frames" to toExport.size, "direction" to dirFilter.name,
                    ), com.example.bkdiagnostic.ActivityLogger.Level.WARN)
                    exportMessage = strExportError
                } else {
                    // Bước 1: báo lưu cục bộ thành công, đang tải lên
                    exportMessage = "$strExportSuccess ${result.filename} · Uploading…"
                    // Upload lên Supabase Storage + ghi record — cập nhật toast sau khi xong
                    CoroutineScope(Dispatchers.IO).launch {
                        val uploaded = uploadExportToStorage(
                            filename     = result.filename,
                            bytes        = result.bytes,
                            brandId      = viewModel.brandId,
                            modelId      = viewModel.modelId,
                            displayName  = viewModel.protocolConfig?.displayName
                                           ?: "${viewModel.brandId} ${viewModel.modelId}",
                            frameCount   = toExport.size
                        )
                        // Cập nhật toast từ background thread (Compose State là thread-safe)
                        com.example.bkdiagnostic.ActivityLogger.event("raw_monitor", com.example.bkdiagnostic.ActivityLogger.RAW_EXPORT, mapOf(
                            "brand" to viewModel.brandId, "model" to viewModel.modelId,
                            "frames" to toExport.size, "direction" to dirFilter.name,
                            "filename" to result.filename, "bytes" to result.bytes.size,
                            "uploaded" to uploaded,
                        ), if (uploaded) com.example.bkdiagnostic.ActivityLogger.Level.INFO else com.example.bkdiagnostic.ActivityLogger.Level.WARN)
                        exportMessage = if (uploaded)
                            "${result.filename} · Uploaded"
                        else
                            "Saved. Upload failed."
                        // Lab v3: bằng chứng raw_frames ghi qua panel Lab ("Ghi N giây"), không qua export.
                    }
                }
            }
        )
    }
}

// ════════════════════════════════════════════════════════════════════════════
//  Direction filter bar — TX / RX / Both
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun DirectionFilterBar(
    current: DirFilter,
    txCount: Int,
    rxCount: Int,
    onChange: (DirFilter) -> Unit,
) {
    val options = listOf(
        Triple(DirFilter.BOTH, "ALL",           txCount + rxCount),
        Triple(DirFilter.TX,   "▲ REQUEST",     txCount),
        Triple(DirFilter.RX,   "▼ RESPONSE",    rxCount),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgChrome)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "FILTER",
            color = ColorGray,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.5.sp,
        )
        Spacer(Modifier.width(4.dp))
        options.forEach { (value, label, count) ->
            val selected = current == value
            val accent = when (value) {
                DirFilter.TX -> ColorBlue
                DirFilter.RX -> ColorGreen
                DirFilter.BOTH -> ColorAccent
            }
            Surface(
                modifier = Modifier.height(44.dp),
                color = if (selected) accent.copy(alpha = 0.20f) else BgRow,
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, if (selected) accent else ColorMuted),
                onClick = { onChange(value) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = label,
                        color = if (selected) accent else ColorTeal.copy(alpha = 0.8f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                    )
                    Text(
                        text = "$count",
                        color = if (selected) Color.White else ColorGray,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(3.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        // Chú giải màu
        LegendDot(ColorBlue, "TX")
        LegendDot(ColorGreen, "DECODED")
        LegendDot(ColorYellow, "ECU RSP")
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Text(label, color = ColorGray, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
    }
}

// ════════════════════════════════════════════════════════════════════════════
//  CAN Sender tab
// ════════════════════════════════════════════════════════════════════════════

@Composable
fun CanSendTab(vm: CanSenderViewModel) {
    val canIdInput by vm.canIdInput.collectAsState()
    val dataBytesInput by vm.dataBytesInput.collectAsState()
    val intervalMs by vm.intervalMs.collectAsState()
    val isRepeating by vm.isRepeating.collectAsState()
    val dlcPreview by vm.dlcPreview.collectAsState()
    val inputError by vm.inputError.collectAsState()
    val usbConnected by vm.usbConnected.collectAsState()
    val sendLog by vm.sendLog.collectAsState()

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color(0xFF263238),
        unfocusedTextColor = Color(0xFF263238),
        focusedBorderColor = ColorAccent,
        unfocusedBorderColor = ColorGray,
        focusedLabelColor = ColorAccent,
        unfocusedLabelColor = ColorGray,
        cursorColor = ColorAccent
    )
    val fieldText = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 22.sp, fontWeight = FontWeight.Bold)

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(BgTerminal)
    ) {
        // ── Cột trái: soạn frame ──────────────────────────────────────────────
        Column(
            modifier = Modifier
                .weight(0.42f)
                .fillMaxHeight()
                .background(BgHeader)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionLabel(text = "FRAME COMPOSER")
            }

            OutlinedTextField(
                value = canIdInput,
                onValueChange = { vm.onCanIdChanged(it.uppercase()) },
                label = { Text("CAN ID (hex)", fontSize = 15.sp) },
                trailingIcon = { Text("/ 7FF", fontSize = 16.sp, color = ColorGray, fontFamily = FontFamily.Monospace) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                singleLine = true,
                textStyle = fieldText,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors
            )

            OutlinedTextField(
                value = dataBytesInput,
                onValueChange = { vm.onDataBytesChanged(it) },
                label = { Text("Data (hex, space-separated)", fontSize = 15.sp) },
                placeholder = { Text("02 01 0C", color = ColorGray, style = fieldText) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                singleLine = true,
                textStyle = fieldText,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = fieldColors
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "DLC  $dlcPreview",
                    color = ColorTeal,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .border(1.dp, ColorTeal.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
                if (isRepeating) {
                    Text(
                        text = "REPEATING @ ${intervalMs}ms",
                        color = ColorOrange,
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(ColorOrange.copy(alpha = 0.18f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (inputError != null) {
                Text(
                    text = inputError!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 15.sp
                )
            }

            if (!isRepeating) {
                OutlinedTextField(
                    value = intervalMs,
                    onValueChange = { vm.onIntervalChanged(it) },
                    label = { Text("Interval (ms)", fontSize = 15.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    textStyle = fieldText,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )
            }

            ActionButton(
                label = "SEND ONCE",
                icon = Icons.AutoMirrored.Filled.Send,
                color = ColorBlue,
                modifier = Modifier.fillMaxWidth(),
                onClick = { vm.sendOnce() },
                enabled = inputError == null && usbConnected
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionButton(
                    label = if (isRepeating) "STOP" else "REPEAT",
                    icon = if (isRepeating) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    color = if (isRepeating) ColorRed else ColorGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { vm.toggleRepeat() },
                    enabled = isRepeating || (inputError == null && usbConnected)
                )
                ActionButton(
                    label = "CLEAR LOG",
                    icon = Icons.Filled.Delete,
                    color = ColorOrange,
                    modifier = Modifier.weight(1f),
                    onClick = { vm.clearLog() }
                )
            }
        }

        // ── Cột phải: nhật ký gửi ─────────────────────────────────────────────
        Column(Modifier.weight(0.58f).fillMaxHeight()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgChrome)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionLabel(text = "SEND LOG")
                Spacer(Modifier.width(10.dp))
                Text(
                    text = sendLog.size.toString(),
                    color = ColorAccent,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(ColorAccent.copy(alpha = 0.14f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(ColorMuted.copy(alpha = 0.30f))
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp)
            ) {
                items(
                    items = sendLog,
                    key = { it.seq }
                ) { entry ->
                    CanSendEntryRow(entry = entry)
                    Spacer(Modifier.height(6.dp))
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
//  Section label
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = ColorAccent,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 1.8.sp
    )
}

// ════════════════════════════════════════════════════════════════════════════
//  CanSendEntryRow
// ════════════════════════════════════════════════════════════════════════════

@Composable
fun CanSendEntryRow(entry: CanSendEntry) {
    val sdf = remember { SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()) }
    val timeStr = sdf.format(Date(entry.timestampMs))
    val idStr = "ID: ${entry.canId.toString(16).uppercase().padStart(3, '0')}"
    val dataStr = "[${entry.dlc}] ${entry.dataBytes.joinToString(" ") { "%02X".format(it) }}"

    val (statusColor, statusText) = when (entry.status) {
        SendStatus.PENDING -> ColorGray to "PENDING"
        SendStatus.ACK     -> ColorGreen to "ACK ${entry.roundTripMs}ms"
        SendStatus.ERROR   -> ColorRed to "ERROR: ${entry.errorMsg}"
        SendStatus.TIMEOUT -> ColorOrange to "TIMEOUT"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgRow, shape = RoundedCornerShape(6.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        // Main send row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = timeStr,
                color = ColorGray,
                fontSize = 15.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = idStr,
                color = ColorTeal,
                fontSize = 15.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = dataStr,
                color = Color(0xFF263238),
                fontSize = 15.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = statusColor.copy(alpha = 0.18f)
            ) {
                Text(
                    text = statusText,
                    color = statusColor,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        // Response sub-rows
        entry.responses.forEach { resp ->
            val respIdHex = resp.canId.toString(16).uppercase().padStart(3, '0')
            val respDataStr = resp.dataBytes.joinToString(" ") { "%02X".format(it) }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 3.dp),
                shape = RoundedCornerShape(4.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = "↳ RESPONSE ID: $respIdHex [${resp.dataBytes.size}] $respDataStr (+${resp.receivedAfterMs}ms)",
                    color = ColorYellow,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
//  Stats strip — frame count / rate / unique IDs / status
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun StatsStrip(
    paused: Boolean,
    frameCount: Int,
    framesPerSec: Int,
    uniqueIds: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgChrome)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatPill(
            icon  = Icons.Filled.History,
            label = "FRAMES",
            value = frameCount.toString(),
            color = ColorAccent,
            modifier = Modifier.weight(1f)
        )
        StatPill(
            icon  = Icons.Filled.Timeline,
            label = "RATE",
            value = if (paused) "—" else "$framesPerSec/s",
            color = if (paused) ColorGray else ColorGreen,
            modifier = Modifier.weight(1f)
        )
        StatPill(
            icon  = Icons.Filled.Cable,
            label = "UNIQUE IDs",
            value = uniqueIds.toString(),
            color = ColorTeal,
            modifier = Modifier.weight(1f)
        )
        // Live/Paused indicator
        val stateColor = if (paused) ColorOrange else ColorGreen
        Surface(
            modifier = Modifier
                .weight(0.8f)
                .height(76.dp),
            shape = RoundedCornerShape(4.dp),
            color = stateColor.copy(alpha = 0.14f),
            border = BorderStroke(1.5.dp, stateColor.copy(alpha = 0.7f))
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.FiberManualRecord,
                    contentDescription = null,
                    tint = stateColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (paused) "PAUSED" else "LIVE",
                    color = stateColor,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
private fun StatPill(
    icon: ImageVector,
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(76.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(BgRow)
            .border(1.dp, ColorMuted.copy(alpha = 0.6f), RoundedCornerShape(4.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // vạch màu bên trái như nhãn đồng hồ đo
        Box(Modifier.width(5.dp).fillMaxHeight().background(color))
        Spacer(Modifier.width(14.dp))
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(32.dp)
        )
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                text = label,
                color = ColorGray,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = value,
                color = color,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
//  Header cột cố định
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun FrameTableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgHeader)
            .padding(start = 14.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeaderCell(text = stringResource(R.string.raw_monitor_col_seq),       modifier = Modifier.width(W_SEQ),    align = TextAlign.End)
        Spacer(Modifier.width(16.dp))
        HeaderCell(text = stringResource(R.string.raw_monitor_col_address),   modifier = Modifier.width(W_ADDR))
        HeaderCell(text = stringResource(R.string.raw_monitor_col_can_frame), modifier = Modifier.weight(1f))
        HeaderCell(text = stringResource(R.string.raw_monitor_col_delay),     modifier = Modifier.width(W_DELAY),  align = TextAlign.End)
        Spacer(Modifier.width(18.dp))
        HeaderCell(text = stringResource(R.string.raw_monitor_col_decoded),   modifier = Modifier.width(W_DECODED))
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp)
            .background(ColorAccent.copy(alpha = 0.35f))
    )
}

@Composable
private fun HeaderCell(
    text: String,
    modifier: Modifier = Modifier,
    align: TextAlign = TextAlign.Start
) {
    Text(
        text = text,
        color = ColorAccent.copy(alpha = 0.85f),
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 1.5.sp,
        textAlign = align,
        modifier = modifier
    )
}

// ════════════════════════════════════════════════════════════════════════════
//  Một hàng dữ liệu
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun RawFrameRow(
    entry: RawFrameEntry,
    delayMs: Long,
    responseCanId: Int?,
    isEven: Boolean
) {
    val isTx          = entry.direction == Direction.TX
    val isEcuResponse = responseCanId != null && entry.canId == responseCanId && !isTx
    val isDecoded     = entry.decoded.isNotEmpty() && entry.decoded != "—"

    val accentColor = when {
        isTx          -> ColorBlue
        isDecoded     -> ColorGreen
        isEcuResponse -> ColorYellow
        else          -> ColorGray
    }

    val hexStr = entry.rawBytes.joinToString(" ") {
        it.toUByte().toInt().toString(16).uppercase().padStart(2, '0')
    }
    val idStr    = "0x${entry.canId.toString(16).uppercase().padStart(3, '0')}"
    val delayStr = formatDelay(delayMs)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isEven) BgRow else BgRowAlt)
            .padding(end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Vạch màu chỉ thị chiều / trạng thái
        Box(
            Modifier
                .width(4.dp)
                .height(34.dp)
                .background(accentColor.copy(alpha = if (isDecoded || isEcuResponse || isTx) 1f else 0.3f))
        )
        Spacer(Modifier.width(10.dp))

        Text(
            text = if (isTx) "▲" else "▼",
            color = accentColor,
            fontSize = 14.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(16.dp)
        )

        Text(
            text = entry.seq.toString(),
            color = ColorGray,
            fontSize = 14.sp,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.End,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.width(W_SEQ - 30.dp)
        )
        Spacer(Modifier.width(16.dp))

        Text(
            text = idStr,
            color = if (isEcuResponse) ColorYellow else ColorTeal,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.width(W_ADDR)
        )

        Text(
            text = hexStr,
            color = Color(0xFF263238),
            fontSize = 16.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.5.sp,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = delayStr,
            color = when {
                delayMs == 0L -> ColorMuted
                delayMs > 500 -> ColorOrange
                else          -> ColorGray
            },
            fontSize = 14.sp,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.End,
            modifier = Modifier.width(W_DELAY)
        )
        Spacer(Modifier.width(18.dp))

        Text(
            text = if (isDecoded) entry.decoded else "",
            color = accentColor,
            fontSize = 14.sp,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            modifier = Modifier.width(W_DECODED)
        )
    }
}

private fun formatDelay(ms: Long): String = when {
    ms <= 0L  -> "—"
    ms < 1000 -> "${ms} ms"
    else      -> "${"%.1f".format(ms / 1000.0)} s"
}

// ════════════════════════════════════════════════════════════════════════════
//  Empty state
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun EmptyState() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(150.dp)) {
                TechGaugeRing(ColorAccent, Modifier.fillMaxSize())
                Icon(
                    imageVector = Icons.Filled.TableChart,
                    contentDescription = null,
                    tint = ColorAccent.copy(alpha = 0.8f),
                    modifier = Modifier.size(64.dp)
                )
            }
            Text(
                stringResource(R.string.raw_monitor_empty_title).uppercase(),
                color = Color(0xFF455A64),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.5.sp
            )
            Text(
                stringResource(R.string.raw_monitor_empty_message),
                color = ColorGray,
                fontSize = 17.sp,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
//  Bottom action bar
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun BottomActionBar(
    paused: Boolean,
    frameCount: Int,
    onTogglePause: () -> Unit,
    onClear: () -> Unit,
    onExport: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(ColorMuted.copy(alpha = 0.40f))
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgBottomBar)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ActionButton(
            label = if (paused) stringResource(R.string.raw_monitor_btn_resume) else stringResource(R.string.raw_monitor_btn_stop),
            icon = if (paused) Icons.Filled.PlayArrow else Icons.Filled.Stop,
            color = if (paused) ColorGreen else ColorRed,
            modifier = Modifier.weight(1.8f),
            onClick = onTogglePause
        )
        ActionButton(
            label = stringResource(R.string.raw_monitor_btn_clear),
            icon = Icons.Filled.Delete,
            color = ColorOrange,
            modifier = Modifier.weight(1f),
            onClick = onClear,
            enabled = frameCount > 0
        )
        ActionButton(
            label = stringResource(R.string.raw_monitor_btn_export),
            icon = Icons.Filled.FileDownload,
            color = ColorBlue,
            modifier = Modifier.weight(1.4f),
            onClick = onExport,
            enabled = frameCount > 0
        )
    }
}

@Composable
private fun ActionButton(
    label: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.5.dp, if (enabled) color.copy(alpha = 0.8f) else ColorMuted),
        colors = ButtonDefaults.buttonColors(
            containerColor = color.copy(alpha = 0.16f),
            contentColor = color,
            disabledContainerColor = Color.Black.copy(alpha = 0.04f),
            disabledContentColor = ColorGray
        )
    ) {
        Icon(icon, null, modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.5.sp
        )
    }
}

// ════════════════════════════════════════════════════════════════════════════
//  Export to CSV
// ════════════════════════════════════════════════════════════════════════════

private data class ExportResult(val filename: String, val bytes: ByteArray)

private fun exportToCsv(
    context: Context,
    frames: List<RawFrameEntry>,
    brandId: String = "",
    modelId: String = ""
): ExportResult? {
    if (frames.isEmpty()) return null
    val sdfFilename = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US)
    val datePart = sdfFilename.format(Date())
    // CAN_FORD_RANGER_2026-04-09_14-30-22.csv
    val brandPart = brandId.uppercase().ifBlank { "UNKNOWN" }
    val modelPart = modelId.uppercase().ifBlank { "UNKNOWN" }
    val filename = "CAN_${brandPart}_${modelPart}_${datePart}.csv"

    // Định dạng timestamp thành chuỗi đọc được — dùng Locale.US tránh lỗi AM/PM một số locale
    val sdfExport = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)

    val sb = StringBuilder()
    // UTF-8 BOM — bắt buộc để Excel trên Windows nhận đúng encoding UTF-8
    sb.append('\uFEFF')
    // Phase 2: thêm DIRECTION + SOURCE để phân biệt TX/RX và phân loại nguồn
    sb.appendLine("SEQ,TIME,TIMESTAMP_MS,DIRECTION,SOURCE,ADDRESS,CAN_FRAME_HEX,DELAY_MS,DECODED")
    val delays = perIdDelays(frames)
    frames.forEachIndexed { i, e ->
        val delay = delays[i]
        val id    = "0x${e.canId.toString(16).uppercase().padStart(3, '0')}"
        val hex   = e.rawBytes.joinToString(" ") {
            it.toUByte().toInt().toString(16).uppercase().padStart(2, '0')
        }
        val timeStr = sdfExport.format(Date(e.timestampMs))
        val dir     = e.direction.name           // TX hoặc RX
        val srcEsc  = e.source.replace("\"", "\"\"")
        // Bọc TIME, SOURCE và DECODED trong dấu nháy kép; escape dấu nháy kép bên trong
        val decodedEscaped = e.decoded.replace("\"", "\"\"")
        sb.appendLine("${e.seq},\"$timeStr\",${e.timestampMs},$dir,\"$srcEsc\",$id,\"$hex\",$delay,\"$decodedEscaped\"")
    }
    // Xuất UTF-8 — BOM ở đầu đã giúp Excel nhận đúng
    val csvBytes = sb.toString().toByteArray(Charsets.UTF_8)

    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val cv = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, filename)
                put(MediaStore.Downloads.MIME_TYPE, "text/csv")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv
            ) ?: return null
            context.contentResolver.openOutputStream(uri)?.use { it.write(csvBytes) }
            cv.clear()
            cv.put(MediaStore.Downloads.IS_PENDING, 0)
            context.contentResolver.update(uri, cv, null, null)
        } else {
            @Suppress("DEPRECATION")
            val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            dir.mkdirs()
            java.io.File(dir, filename).writeBytes(csvBytes)
        }
        ExportResult(filename, csvBytes)
    } catch (e: Exception) {
        null
    }
}

// ════════════════════════════════════════════════════════════════════════════
//  Upload to Supabase Storage + ghi export_records
// ════════════════════════════════════════════════════════════════════════════

@kotlinx.serialization.Serializable
private data class ExportRecord(
    @kotlinx.serialization.SerialName("user_id")         val userId:       String,
    val username:      String,
    val filename:      String,
    @kotlinx.serialization.SerialName("brand_id")        val brandId:      String,
    @kotlinx.serialization.SerialName("model_id")        val modelId:      String,
    @kotlinx.serialization.SerialName("display_name")    val displayName:  String,
    @kotlinx.serialization.SerialName("frame_count")     val frameCount:   Int,
    @kotlinx.serialization.SerialName("file_size_bytes") val fileSizeBytes: Long,
    @kotlinx.serialization.SerialName("storage_path")    val storagePath:  String
)

/** Trả về true nếu cả upload lẫn insert record đều thành công. */
private suspend fun uploadExportToStorage(
    filename:     String,
    bytes:        ByteArray,
    brandId:      String,
    modelId:      String,
    displayName:  String,
    frameCount:   Int,
    labSessionId: String? = null
): Boolean {
    val user = supabaseClient.auth.currentUserOrNull()
    if (user == null) {
        android.util.Log.w("RawMonitor", "Upload skipped: no active session")
        return false
    }
    val path = "${user.id}/$filename"

    return try {
        // 1. Upload file — khai báo content type rõ ràng để khớp whitelist bucket
        android.util.Log.d("RawMonitor", "Uploading $filename (${bytes.size} bytes) → $path")
        supabaseClient.storage.from("exports").upload(path, bytes) {
            upsert = true          // tránh lỗi nếu file cùng tên đã tồn tại
            contentType = io.ktor.http.ContentType.parse("text/csv")
        }
        android.util.Log.d("RawMonitor", "✓ Uploaded $filename to Storage")

        // 2. Lấy username từ JWT metadata
        val meta = user.userMetadata?.toString() ?: ""
        val username = Regex(""""username"\s*:\s*"([^"]+)"""")
            .find(meta)?.groupValues?.get(1)
            ?: user.email?.substringBefore("@")
            ?: "unknown"

        // 3. Insert record vào bảng export_records
        android.util.Log.d("RawMonitor", "Inserting export_record for user=$username file=$filename")
        supabaseClient.postgrest["export_records"].insert(
            ExportRecord(
                userId        = user.id,
                username      = username,
                filename      = filename,
                brandId       = brandId,
                modelId       = modelId,
                displayName   = displayName,
                frameCount    = frameCount,
                fileSizeBytes = bytes.size.toLong(),
                storagePath   = path
            )
        )
        android.util.Log.d("RawMonitor", "✓ Saved export_record: $displayName / $filename")
        true
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e   // không nuốt CancellationException
    } catch (e: Exception) {
        android.util.Log.e("RawMonitor", "✗ Export upload/record failed: ${e.message}", e)
        com.example.bkdiagnostic.ActivityLogger.error("raw_monitor", "RAW_EXPORT_UPLOAD_FAILED", e,
            mapOf("filename" to filename, "bytes" to bytes.size))
        false
    }
}

/** Khoảng thời gian (ms) từ frame trước có cùng CAN ID và cùng chiều; 0 nếu là frame đầu tiên của ID đó. */
private fun perIdDelays(frames: List<RawFrameEntry>): LongArray {
    val last = HashMap<Long, Long>(64)
    val out = LongArray(frames.size)
    frames.forEachIndexed { i, e ->
        val key = (e.canId.toLong() shl 1) or (if (e.direction == Direction.TX) 1L else 0L)
        val prev = last.put(key, e.timestampMs)
        out[i] = if (prev != null) e.timestampMs - prev else 0L
    }
    return out
}
