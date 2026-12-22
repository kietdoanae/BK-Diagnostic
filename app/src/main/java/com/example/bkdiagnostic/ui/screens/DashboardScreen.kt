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
import androidx.compose.ui.text.style.TextAlign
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
    onCanMonitorClick: () -> Unit = {},
    onActiveTestClick: () -> Unit = {},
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
    val sCanMonitor    = stringResource(R.string.feature_can_monitor)
    val sActiveTest    = stringResource(R.string.feature_active_test)
    val sSettings      = stringResource(R.string.feature_settings)
    val sUpdate        = stringResource(R.string.feature_update)
    val sRemoteDesktop = stringResource(R.string.feature_remote_desktop)
    val sObd           = stringResource(R.string.feature_obd)
    val sSupport       = stringResource(R.string.feature_support)
    val dDiagnostics   = stringResource(R.string.feature_diagnostics_desc)
    val dLabMode       = stringResource(R.string.feature_lab_mode_desc)
    val dSettings      = stringResource(R.string.feature_settings_desc)
    val dUpdate        = stringResource(R.string.feature_update_desc)
    val dRemoteDesktop = stringResource(R.string.feature_remote_desktop_desc)
    val dObd           = stringResource(R.string.feature_obd_desc)
    val dSupport       = stringResource(R.string.feature_support_desc)

    val features = remember(sCanMonitor, sActiveTest, sObd, canAccessLab) {
        listOf(
            DashboardFeature("can_monitor",    "01", sCanMonitor,    dDiagnostics,   Icons.Filled.Storage,         isEnabled = true),
            DashboardFeature("active_test",    "02", sActiveTest,    dDiagnostics,   Icons.Filled.CarRepair,       isEnabled = true),
            DashboardFeature("obd",            "03", sObd,           dObd,           Icons.Filled.Speed,           isEnabled = true),
            DashboardFeature("lab_mode",       "04", sLabMode,       dLabMode,       Icons.Filled.Science,         isEnabled = canAccessLab),
            DashboardFeature("settings",       "05", sSettings,      dSettings,      Icons.Filled.Settings,        isEnabled = true),
        ).filter { it.isEnabled }   // chỉ hiện chức năng dùng được; chức năng chưa làm không hiện
    }
    val featureRows = remember(features) { features.chunked(3) }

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
        isAdmin      -> "Admin"
        isModerator  -> "Moderator"
        isInstructor -> "Instructor"
        isStudent    -> "Student"
        else         -> ""
    }
    val initials = username.take(2).uppercase()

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
                .background(Blue)
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Logo: khung vuông viền cyan
                    Box(
                        modifier = Modifier
                            .size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.DirectionsCar, null, tint = Color.White, modifier = Modifier.size(34.dp))
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.app_name),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 24.sp,
                            color = Color.White
                        )
                    }

                    // Tên người dùng, vai trò ghi nhỏ bên dưới (không dùng huy hiệu màu)
                    Column(horizontalAlignment = Alignment.End) {
                        Text(username, fontWeight = FontWeight.Medium, fontSize = 18.sp, color = Color.White)
                        Text(roleLabel, fontSize = 14.sp, color = Color.White.copy(alpha = 0.75f))
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Transparent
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

                Spacer(Modifier.height(8.dp))

                // ── Dải trạng thái ─────────────────────────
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
                                    "can_monitor" -> onCanMonitorClick()
                                    "active_test" -> onActiveTestClick()
                                    "lab_mode"    -> onLabModeClick()
                                    "settings"    -> onSettingsClick()
                                    "obd"         -> onObdClick()
                                }
                            }
                        )
                    }
                    repeat(3 - rowFeatures.size) { Spacer(Modifier.weight(1f)) }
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
            .clickable(
                enabled = feature.isEnabled,
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick,
            ),
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = appColors.cardSurface),
        border = BorderStroke(1.dp, if (pressed) Cyan else appColors.dividerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (feature.isEnabled) 3.dp else 0.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp)) {
            // Icon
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
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                color = appColors.primaryText,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
