package com.example.bkdiagnostic.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bkdiagnostic.DiagnosticsSettings
import com.example.bkdiagnostic.R
import com.example.bkdiagnostic.communication.UsbSerialManager
import com.example.bkdiagnostic.diagnostic.DiagnosticViewModel
import com.example.bkdiagnostic.ui.components.TechColors
import com.example.bkdiagnostic.ui.components.TechGaugeRing
import com.example.bkdiagnostic.ui.components.TechHeader
import com.example.bkdiagnostic.ui.components.TechStatusChip
import com.example.bkdiagnostic.ui.components.hudCorners
import com.example.bkdiagnostic.ui.theme.LocalAppColors

// ─────────────────────────────────────────────────────────────────────────────
//  Màn hình Hub Chẩn đoán — quản lý sub-screens bằng internal state
//  DiagnosticViewModel được chia sẻ cho tất cả sub-views
// ─────────────────────────────────────────────────────────────────────────────

private enum class DiagView { HUB, RAW_MONITOR, ACTIVE_TEST, LIVE_DATA }

@Composable
fun DiagnosticScreen(
    brandId: String,
    modelId: String,
    onBack: () -> Unit,
    application: android.app.Application,
    isAdmin: Boolean = false,
    diagSettings: DiagnosticsSettings = DiagnosticsSettings(),
    /** Lab v3: mở thẳng sub-view ("RAW_MONITOR" | "ACTIVE_TEST"); null = hub. */
    initialView: String? = null,
    /** Mở thẳng từ màn hình chính: Back ở sub-view thoát ra ngoài, không về hub. */
    directView: Boolean = false
) {
    val viewModel: DiagnosticViewModel = viewModel(
        factory = DiagnosticViewModel.Factory(application, brandId, modelId, diagSettings)
    )

    var currentView by remember {
        mutableStateOf(initialView?.let { v -> DiagView.entries.firstOrNull { it.name == v } } ?: DiagView.HUB)
    }
    // Lab v3: panel bước yêu cầu chuyển sub-view khi hub đang mở
    LaunchedEffect(Unit) {
        com.example.bkdiagnostic.lab.LabToolNavigator.requests.collect { v ->
            DiagView.entries.firstOrNull { it.name == v }?.let { currentView = it }
        }
    }

    // Activity log: phiên chẩn đoán (vào/ra màn hình) + sub-view đang mở
    androidx.compose.runtime.DisposableEffect(brandId, modelId) {
        val enteredAt = System.currentTimeMillis()
        com.example.bkdiagnostic.ActivityLogger.event("diagnostic",
            com.example.bkdiagnostic.ActivityLogger.DIAGNOSTIC_START,
            mapOf("brand" to brandId, "model" to modelId, "initial_view" to initialView))
        onDispose {
            com.example.bkdiagnostic.ActivityLogger.event("diagnostic",
                com.example.bkdiagnostic.ActivityLogger.DIAGNOSTIC_STOP,
                mapOf("brand" to brandId, "model" to modelId,
                      "duration_ms" to (System.currentTimeMillis() - enteredAt)))
        }
    }
    LaunchedEffect(currentView) {
        com.example.bkdiagnostic.ActivityLogger.setScreen(
            "diagnostic/{brandId}/{modelId}" + if (currentView == DiagView.HUB) "" else "#${currentView.name}",
            log = false)
        com.example.bkdiagnostic.ActivityLogger.event("diagnostic", "DIAG_VIEW_OPEN",
            mapOf("view" to currentView.name, "brand" to brandId, "model" to modelId))
    }

    // Nút back hệ thống → về hub (nếu đang ở sub-view) hoặc ra ngoài (từ hub)
    BackHandler(enabled = currentView != DiagView.HUB) {
        if (directView) onBack() else currentView = DiagView.HUB
    }
    val backToHub: () -> Unit = { if (directView) onBack() else currentView = DiagView.HUB }

    when (currentView) {
        DiagView.HUB ->
            DiagnosticHub(
                viewModel      = viewModel,
                brandId        = brandId,
                onBack         = onBack,
                onNavigate     = { currentView = it },
                isAdmin        = isAdmin
            )
        DiagView.RAW_MONITOR ->
            RawMonitorScreen(
                viewModel = viewModel,
                onBack = backToHub
            )
        DiagView.ACTIVE_TEST ->
            ActiveTestScreen(
                viewModel = viewModel,
                brandId   = brandId,
                modelId   = modelId,
                onBack    = backToHub
            )
        // DiagView.LIVE_DATA branch giữ lại để khi cần bật lại tính năng chỉ
        // việc thêm card vào Hub — màn hình đã sẵn sàng, không bị xoá.
        DiagView.LIVE_DATA ->
            LiveDataScreen(
                viewModel = viewModel,
                onBack = { currentView = DiagView.HUB }
            )
    }
}

// ════════════════════════════════════════════════════════════════════════════
//  Hub — bảng chức năng kiểu máy chẩn đoán (tech / mechanic)
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun DiagnosticHub(
    viewModel: DiagnosticViewModel,
    brandId: String,
    onBack: () -> Unit,
    onNavigate: (DiagView) -> Unit,
    @Suppress("UNUSED_PARAMETER") isAdmin: Boolean = false
) {
    // Active Test hiện chỉ hỗ trợ Ford (CAN frame map trong ford_ranger_dashboard.json).
    val isFord = brandId.equals("ford", ignoreCase = true)
    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val appColors = LocalAppColors.current
    val config = viewModel.protocolConfig

    val snackbarHost = remember { SnackbarHostState() }
    LaunchedEffect(message) {
        message?.let {
            snackbarHost.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHost) },
        containerColor = appColors.screenBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
        ) {
            TechHeader(
                title = config?.displayName ?: stringResource(R.string.diagnostic_hub_title),
                subtitle = stringResource(R.string.diagnostic_hub_subtitle),
                code = "DIAG",
                onBack = onBack,
                bottomContent = {
                    VciStatusStrip(
                        state = connectionState,
                        onConnect = { viewModel.connectUsb() },
                        onDisconnect = { viewModel.disconnectUsb() }
                    )
                    config?.let {
                        TechStatusChip("REQ", "0x%03X".format(it.requestCanId))
                        TechStatusChip("RSP", "0x%03X".format(it.responseCanId))
                    }
                    Spacer(Modifier.width(56.dp)) // chừa chỗ nút trợ năng nổi ở mép phải
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // ── 2 chức năng chính ──────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    HubFunctionCard(
                        code = "D-01",
                        icon = Icons.Filled.Terminal,
                        title = stringResource(R.string.diagnostic_raw_monitor_title),
                        description = stringResource(R.string.diagnostic_raw_monitor_desc),
                        specs = listOf("CAN 2.0A · 11-bit", "TX / RX · HEX", "DECODE · CSV"),
                        accent = TechColors.Blue,
                        enabled = true,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { onNavigate(DiagView.RAW_MONITOR) }
                    )
                    HubFunctionCard(
                        code = "D-02",
                        icon = Icons.Filled.Bolt,
                        title = stringResource(R.string.diagnostic_active_test_title),
                        description = stringResource(R.string.diagnostic_active_test_desc) +
                            if (!isFord) " — chỉ hỗ trợ Ford" else "",
                        specs = listOf("BCM / IPC", "LAMPS · GAUGES", "GEAR · DOORS"),
                        accent = TechColors.Violet,
                        enabled = isFord,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { if (isFord) onNavigate(DiagView.ACTIVE_TEST) }
                    )
                }

                // ── Sắp có ────────────────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth().height(132.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    ComingSoonTile(Modifier.weight(1f), "D-03", Icons.Filled.Info, stringResource(R.string.diagnostic_coming_soon_ecu))
                    ComingSoonTile(Modifier.weight(1f), "D-04", Icons.Filled.ShowChart, stringResource(R.string.diagnostic_coming_soon_graph))
                    ComingSoonTile(Modifier.weight(1f), "D-05", Icons.Filled.Cable, stringResource(R.string.diagnostic_coming_soon_sensor))
                    ComingSoonTile(Modifier.weight(1f), "D-06", Icons.Filled.SaveAlt, stringResource(R.string.diagnostic_coming_soon_logger))
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Sub-composables
// ─────────────────────────────────────────────────────────────────────────────

/** Trạng thái VCI + nút Connect/Disconnect, đặt trong header. */
@Composable
private fun VciStatusStrip(
    state: UsbSerialManager.ConnectionState,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    val strConnected  = stringResource(R.string.diagnostic_status_connected)
    val strSearching  = stringResource(R.string.diagnostic_status_searching)
    val strNoDevice   = stringResource(R.string.diagnostic_status_no_device)
    val strError      = stringResource(R.string.diagnostic_status_error)

    val (led, text) = when (state) {
        is UsbSerialManager.ConnectionState.Connected ->
            TechColors.LedGreen to "$strConnected ${state.deviceName}"
        is UsbSerialManager.ConnectionState.Searching,
        is UsbSerialManager.ConnectionState.AwaitingPermission ->
            TechColors.LedAmber to strSearching
        is UsbSerialManager.ConnectionState.Error ->
            TechColors.LedRed to "$strError ${state.message}"
        UsbSerialManager.ConnectionState.Disconnected ->
            TechColors.LockGrey to strNoDevice
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color.Black.copy(alpha = 0.22f))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
            .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(led))
        Text("VCI", color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp, fontFamily = FontFamily.Monospace)
        Text(
            text,
            color = Color.White,
            fontSize = 14.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        when (state) {
            is UsbSerialManager.ConnectionState.Disconnected,
            is UsbSerialManager.ConnectionState.Error ->
                HeaderActionButton(stringResource(R.string.diagnostic_btn_connect), TechColors.Cyan, onConnect)
            is UsbSerialManager.ConnectionState.Connected ->
                HeaderActionButton(stringResource(R.string.diagnostic_btn_disconnect), TechColors.LedRed, onDisconnect)
            else -> {}
        }
    }
}

@Composable
private fun HeaderActionButton(label: String, color: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(4.dp),
        color = color.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, color)
    ) {
        Text(
            label.uppercase(),
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}

/** Thẻ chức năng lớn: mặt đồng hồ + icon bên trái, tên/mô tả/thông số bên phải. */
@Composable
private fun HubFunctionCard(
    code: String,
    icon: ImageVector,
    title: String,
    description: String,
    specs: List<String>,
    accent: Color,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val appColors = LocalAppColors.current
    val tone = if (enabled) accent else TechColors.LockGrey
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    Card(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.55f)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .hudCorners(if (pressed) TechColors.Cyan else tone),
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = appColors.cardSurface),
        border = BorderStroke(1.dp, if (pressed) TechColors.Cyan else appColors.dividerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (enabled) 3.dp else 0.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 18.dp)) {
            // Mã + đèn trạng thái
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(code, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = tone)
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(12.dp).clip(CircleShape).background(if (enabled) TechColors.LedGreen else TechColors.LockGrey))
                Spacer(Modifier.width(8.dp))
                if (!enabled) {
                    Icon(Icons.Filled.Lock, null, tint = TechColors.LockGrey, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    stringResource(if (enabled) R.string.dash_status_ready else R.string.dash_status_locked),
                    fontFamily = FontFamily.Monospace, fontSize = 15.sp, color = appColors.secondaryText
                )
            }

            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxHeight().weight(0.42f),
                    contentAlignment = Alignment.Center
                ) {
                    val dial = minOf(maxWidth, maxHeight, 220.dp)
                    Box(Modifier.size(dial), contentAlignment = Alignment.Center) {
                        TechGaugeRing(tone, Modifier.fillMaxSize())
                        Icon(icon, contentDescription = title, tint = tone, modifier = Modifier.size(dial * 0.48f))
                    }
                }
                Column(Modifier.weight(0.58f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 30.sp,
                        lineHeight = 34.sp,
                        color = appColors.primaryText
                    )
                    Text(
                        description,
                        fontSize = 17.sp,
                        lineHeight = 23.sp,
                        color = appColors.secondaryText
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        specs.forEach { spec ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(width = 10.dp, height = 3.dp).background(tone))
                                Spacer(Modifier.width(10.dp))
                                Text(spec, fontFamily = FontFamily.Monospace, fontSize = 15.sp, color = appColors.primaryText.copy(alpha = 0.8f))
                            }
                        }
                    }
                }
            }

            // Nút mở lớn
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (enabled) tone else TechColors.LockGrey.copy(alpha = 0.4f))
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.diagnostic_btn_open).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    letterSpacing = 2.sp,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(Modifier.weight(1f))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White, modifier = Modifier.size(30.dp))
            }
        }
    }
}

@Composable
private fun ComingSoonTile(modifier: Modifier, code: String, icon: ImageVector, title: String) {
    val appColors = LocalAppColors.current
    Card(
        modifier = modifier.fillMaxHeight().alpha(0.6f),
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = appColors.cardSurface),
        border = BorderStroke(1.dp, appColors.dividerColor),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                TechGaugeRing(TechColors.LockGrey, Modifier.fillMaxSize())
                Icon(icon, null, tint = TechColors.LockGrey, modifier = Modifier.size(34.dp))
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(code, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TechColors.LockGrey)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.Lock, null, tint = TechColors.LockGrey, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(stringResource(R.string.dash_status_locked), fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = TechColors.LockGrey)
                }
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = appColors.primaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
