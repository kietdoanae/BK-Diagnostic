package com.example.bkdiagnostic.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bkdiagnostic.R
import com.example.bkdiagnostic.ui.components.TechGaugeRing
import com.example.bkdiagnostic.ui.components.TechStatusChip
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bkdiagnostic.ActivityLogger
import com.example.bkdiagnostic.AuthUiState
import com.example.bkdiagnostic.AuthViewModel
import com.example.bkdiagnostic.BKDiagnosticApp
import com.example.bkdiagnostic.communication.UsbSerialManager
import com.example.bkdiagnostic.ui.theme.LocalAppColors

// ── Bảng màu "tech" — cùng tông navy/xanh dương của header cũ ────────────────
private val Navy       = Color(0xFF0A1E6E)
private val Blue       = Color(0xFF1565C0)
private val BlueLight  = Color(0xFF1E88E5)
private val Cyan       = Color(0xFF00B0FF)
private val LedGreen   = Color(0xFF00C853)
private val LedRed     = Color(0xFFFF5252)
private val LockGrey   = Color(0xFF78909C)

private data class DashboardFeature(
    val id: String,
    val code: String,
    val title: String,
    val desc: String,
    val icon: ImageVector,
    val isEnabled: Boolean = false
)

@Composable
fun DashboardScreen(
    onLogout: () -> Unit,
    onDiagnosticsClick: () -> Unit = {},
    onLabModeClick: () -> Unit = {},
    onFaultHistoryClick: () -> Unit = {},
    onObdClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    authViewModel: AuthViewModel = viewModel()
) {
    // Lấy profile sớm để biết quyền truy cập Lab Mode khi build features list
    val userProfile by authViewModel.userProfile.collectAsStateWithLifecycle()
    val canAccessLab = userProfile?.canAccessLabMode ?: false

    val sDiagnostics   = stringResource(R.string.feature_diagnostics)
    val sLabMode       = stringResource(R.string.feature_lab_mode)
    val sDataManager   = stringResource(R.string.feature_data_manager)
    val sSettings      = stringResource(R.string.feature_settings)
    val sUpdate        = stringResource(R.string.feature_update)
    val sRemoteDesktop = stringResource(R.string.feature_remote_desktop)
    val sObd           = stringResource(R.string.feature_obd)
    val sSupport       = stringResource(R.string.feature_support)
    val dDiagnostics   = stringResource(R.string.feature_diagnostics_desc)
    val dLabMode       = stringResource(R.string.feature_lab_mode_desc)
    val dDataManager   = stringResource(R.string.feature_data_manager_desc)
    val dSettings      = stringResource(R.string.feature_settings_desc)
    val dUpdate        = stringResource(R.string.feature_update_desc)
    val dRemoteDesktop = stringResource(R.string.feature_remote_desktop_desc)
    val dObd           = stringResource(R.string.feature_obd_desc)
    val dSupport       = stringResource(R.string.feature_support_desc)

    // Hàng 1 = các chức năng đang dùng được; hàng 2 = sắp có
    val features = remember(sDiagnostics, sObd, canAccessLab) {
        listOf(
            DashboardFeature("diagnostics",    "01", sDiagnostics,   dDiagnostics,   Icons.Filled.CarRepair,       isEnabled = true),
            DashboardFeature("obd",            "02", sObd,           dObd,           Icons.Filled.Speed,           isEnabled = true),
            DashboardFeature("lab_mode",       "03", sLabMode,       dLabMode,       Icons.Filled.Science,         isEnabled = canAccessLab),
            DashboardFeature("settings",       "04", sSettings,      dSettings,      Icons.Filled.Settings,        isEnabled = true),
            DashboardFeature("data_manager",   "05", sDataManager,   dDataManager,   Icons.Filled.Storage),
            DashboardFeature("update",         "06", sUpdate,        dUpdate,        Icons.Filled.SystemUpdateAlt),
            DashboardFeature("remote_desktop", "07", sRemoteDesktop, dRemoteDesktop, Icons.Filled.DesktopWindows),
            DashboardFeature("support",        "08", sSupport,       dSupport,       Icons.Filled.SupportAgent),
        )
    }
    val featureRows = remember(features) { features.chunked(4) }

    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val isLoading = uiState is AuthUiState.Loading

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.LoggedOut) {
            authViewModel.resetState()
            onLogout()
        }
    }

    val username     = userProfile?.username     ?: "User"
    val isAdmin      = userProfile?.isAdmin      ?: false
    val isModerator  = userProfile?.isModerator  ?: false
    val isInstructor = userProfile?.isInstructor ?: false
    val isStudent    = userProfile?.isStudent    ?: false
    val roleLabel = when {
        isAdmin      -> "ADMIN"
        isModerator  -> "MODERATOR"
        isInstructor -> "INSTRUCTOR"
        isStudent    -> "STUDENT"
        else         -> "USER"
    }
    val roleIcon = when {
        isAdmin     -> Icons.Filled.Security
        isModerator -> Icons.Filled.Shield
        else        -> Icons.Filled.Person
    }
    val roleBgColor   = if (isAdmin) Color(0xFFFFB300) else Color.White.copy(alpha = 0.18f)
    val roleTextColor = if (isAdmin) Color(0xFF1A1A2E) else Color.White
    val initials = username.take(2).uppercase()
    val currentHour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
    val greeting = when (currentHour) {
        in 5..11  -> stringResource(R.string.greeting_morning)
        in 12..17 -> stringResource(R.string.greeting_afternoon)
        else      -> stringResource(R.string.greeting_evening)
    }

    // Trạng thái VCI cho dải trạng thái
    val context = LocalContext.current
    val usb = remember { (context.applicationContext as BKDiagnosticApp).usbSerialManager }
    val conn by usb.connectionState.collectAsStateWithLifecycle()
    val vciOnline = conn is UsbSerialManager.ConnectionState.Connected

    val appColors = LocalAppColors.current
    val headerBrush = remember { Brush.linearGradient(listOf(Navy, Blue, BlueLight)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.screenBackground)
    ) {
        // ─── Header: nền lưới kiểu bản vẽ kỹ thuật ───────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerBrush)
                .drawBehind {
                    val step = 28.dp.toPx()
                    val line = Color.White.copy(alpha = 0.06f)
                    var x = 0f
                    while (x < size.width) { drawLine(line, Offset(x, 0f), Offset(x, size.height), 1f); x += step }
                    var y = 0f
                    while (y < size.height) { drawLine(line, Offset(0f, y), Offset(size.width, y), 1f); y += step }
                    // vạch sáng dưới đáy header
                    drawLine(Cyan.copy(alpha = 0.7f), Offset(0f, size.height - 1.5f), Offset(size.width * 0.35f, size.height - 1.5f), 3f)
                }
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Logo: khung vuông viền cyan
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.10f))
                            .border(1.5.dp, Cyan.copy(alpha = 0.8f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.DirectionsCar, null, tint = Color.White, modifier = Modifier.size(34.dp))
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.app_name).uppercase(),
                            fontWeight = FontWeight.Black,
                            fontSize = 28.sp,
                            color = Color.White,
                            letterSpacing = 2.sp
                        )
                        Text(
                            stringResource(R.string.app_tagline),
                            fontSize = 15.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color.White.copy(alpha = 0.70f)
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = greeting,
                            fontSize = 15.sp,
                            color = Color.White.copy(alpha = 0.70f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(username, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(roleBgColor)
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(roleIcon, null, tint = roleTextColor, modifier = Modifier.size(14.dp))
                                Text(roleLabel, color = roleTextColor, fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(2.dp, Cyan.copy(alpha = 0.8f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(initials, color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        IconButton(
                            onClick = { authViewModel.logout() },
                            enabled = !isLoading,
                            modifier = Modifier.size(56.dp)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(Modifier.size(24.dp), color = Color.White, strokeWidth = 2.5.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = stringResource(R.string.dashboard_btn_sign_out),
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // ── Dải trạng thái kiểu máy chẩn đoán ─────────────────────────
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TechStatusChip(
                        label = stringResource(R.string.dash_status_vci),
                        value = stringResource(if (vciOnline) R.string.dash_status_online else R.string.dash_status_offline),
                        led = if (vciOnline) LedGreen else LedRed,
                    )
                    TechStatusChip(label = "CAN", value = "${usb.preferredCanKbps} kbps")
                    TechStatusChip(label = "UART", value = "${usb.preferredBaudRate}")
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${stringResource(R.string.dash_modules)} · ${features.count { it.isEnabled }}/${features.size}",
                        color = Color.White.copy(alpha = 0.7f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp
                    )
                    // chừa chỗ cho nút đổi theme nổi ở mép phải màn hình
                    Spacer(Modifier.width(56.dp))
                }
            }
        }

        // ─── Lưới chức năng ─────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            featureRows.forEach { rowFeatures ->
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    rowFeatures.forEach { feature ->
                        FeatureCard(
                            feature = feature,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            onClick = {
                                ActivityLogger.featureOpen(feature.title)
                                when (feature.id) {
                                    "diagnostics" -> onDiagnosticsClick()
                                    "lab_mode"    -> onLabModeClick()
                                    "settings"    -> onSettingsClick()
                                    "obd"         -> onObdClick()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureCard(
    feature: DashboardFeature,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val appColors = LocalAppColors.current
    val accent = if (feature.isEnabled) Blue else LockGrey
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    Card(
        modifier = modifier
            .alpha(if (feature.isEnabled) 1f else 0.55f)
            .clickable(
                enabled = feature.isEnabled,
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick,
            )
            // Khung góc kiểu HUD
            .drawBehind {
                val l = 22.dp.toPx()
                val w = 3.dp.toPx()
                val c = if (pressed) Cyan else accent
                val r = size.width; val b = size.height
                drawLine(c, Offset(0f, 0f), Offset(l, 0f), w); drawLine(c, Offset(0f, 0f), Offset(0f, l), w)
                drawLine(c, Offset(r, 0f), Offset(r - l, 0f), w); drawLine(c, Offset(r, 0f), Offset(r, l), w)
                drawLine(c, Offset(0f, b), Offset(l, b), w); drawLine(c, Offset(0f, b), Offset(0f, b - l), w)
                drawLine(c, Offset(r, b), Offset(r - l, b), w); drawLine(c, Offset(r, b), Offset(r, b - l), w)
            },
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = appColors.cardSurface),
        border = BorderStroke(1.dp, if (pressed) Cyan else appColors.dividerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (feature.isEnabled) 3.dp else 0.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp)) {
            // Hàng trên: mã module + đèn trạng thái
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "M-${feature.code}",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = accent
                )
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(10.dp).clip(CircleShape).background(if (feature.isEnabled) LedGreen else LockGrey))
                Spacer(Modifier.width(6.dp))
                if (!feature.isEnabled) {
                    Icon(Icons.Filled.Lock, null, tint = LockGrey, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    stringResource(if (feature.isEnabled) R.string.dash_status_ready else R.string.dash_status_locked),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    color = appColors.secondaryText
                )
            }

            // Icon trong vòng chia vạch như mặt đồng hồ đo
            BoxWithConstraints(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val dial = minOf(maxWidth, maxHeight, 170.dp)
                Box(Modifier.size(dial), contentAlignment = Alignment.Center) {
                    TechGaugeRing(accent, Modifier.fillMaxSize())
                    Icon(
                        imageVector = feature.icon,
                        contentDescription = feature.title,
                        tint = accent,
                        modifier = Modifier.size(dial * 0.50f)
                    )
                }
            }

            Text(
                text = feature.title,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                lineHeight = 30.sp,
                color = appColors.primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = feature.desc,
                fontSize = 15.sp,
                fontFamily = FontFamily.Monospace,
                color = appColors.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
