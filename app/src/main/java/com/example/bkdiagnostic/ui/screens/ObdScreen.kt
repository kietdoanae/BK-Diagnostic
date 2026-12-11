package com.example.bkdiagnostic.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bkdiagnostic.R
import com.example.bkdiagnostic.obd.J1979
import com.example.bkdiagnostic.obd.ObdSession
import com.example.bkdiagnostic.obd.ObdViewModel
import com.example.bkdiagnostic.obd.ObdViewModel.ModeResult
import com.example.bkdiagnostic.obd.ObdViewModel.Phase
import com.example.bkdiagnostic.obd.ObdViewModel.StepState
import com.example.bkdiagnostic.ui.components.TechColors
import com.example.bkdiagnostic.ui.components.TechGaugeRing
import com.example.bkdiagnostic.ui.components.TechHeader
import com.example.bkdiagnostic.ui.components.TechStatusChip
import com.example.bkdiagnostic.ui.components.hudCorners
import com.example.bkdiagnostic.ui.components.keepColorsUnderInversion
import com.example.bkdiagnostic.ui.theme.LocalAppColors

// ─────────────────────────────────────────────────────────────────────────────
//  Chẩn đoán OBD-II (SAE J1979) — giao diện "tech / mechanic"
//  (cùng bộ TechUi với Dashboard / Diagnostic Hub / Raw Monitor / Active Test).
//  Chỉ trình bày: mọi logic nằm trong ObdViewModel.
// ─────────────────────────────────────────────────────────────────────────────

// Màu chữ trạng thái trên nền sáng (LED sáng dùng TechColors)
private val OkText = Color(0xFF2E7D32)
private val WarnText = Color(0xFFB45309)
private val FailText = Color(0xFFC62828)

// Bảng dữ liệu tối (giống Raw Monitor)
private val TblBg = Color(0xFF060D14)
private val TblHead = Color(0xFF12243C)
private val TblRow = Color(0xFF0D1A26)
private val TblRowAlt = Color(0xFF091320)
private val TblText = Color(0xFFE0E6EB)
private val TblMuted = Color(0xFF78909C)
private val TblAccent = Color(0xFF5BC8F5)
private val TblValue = Color(0xFF00E676)

// Màu mã lỗi theo hệ thống
private val DtcP = Color(0xFFE65100)
private val DtcC = Color(0xFF7C3AED)
private val DtcB = Color(0xFF0277BD)
private val DtcU = Color(0xFF00897B)

private val CardShape = RoundedCornerShape(6.dp)

@Composable
fun ObdScreen(onBack: () -> Unit, vm: ObdViewModel = viewModel()) {
    val s by vm.ui.collectAsStateWithLifecycle()
    val c = LocalAppColors.current
    val mode = s.selectedMode.takeIf { s.phase == Phase.MODES }

    Column(Modifier.fillMaxSize().background(c.screenBackground)) {
        TechHeader(
            title = stringResource(R.string.obd_title),
            subtitle = stringResource(R.string.obd_subtitle) +
                (s.vehicle?.takeIf { s.phase == Phase.MODES }?.let { "  ·  ${it.ymme}" } ?: ""),
            code = mode?.let { "M-${it.code}" } ?: "OBD",
            onBack = onBack,
            bottomContent = {
                val phaseLed = when {
                    s.phase == Phase.IDENTIFYING -> TechColors.LedAmber
                    s.ecus.isNotEmpty() -> TechColors.LedGreen
                    else -> TechColors.LedRed
                }
                TechStatusChip("ECU", s.ecus.size.toString(), led = phaseLed, fontSize = 16)
                TechStatusChip("VIN", s.vehicle?.vin ?: "—", fontSize = 16)
                if (s.liveRunning) TechStatusChip("LIVE", "${s.liveCycleMs} ms", led = TechColors.LedGreen, fontSize = 16)
                if (s.demo) TechStatusChip("SIM", "DEMO", led = TechColors.LedAmber, valueColor = TechColors.LedAmber, fontSize = 16)
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.width(56.dp)) // chừa chỗ nút trợ năng nổi ở mép phải
            },
        )
        when (s.phase) {
            Phase.IDENTIFYING, Phase.RESULT -> IdentifyPanel(s, vm)
            Phase.MODES -> ModesPanel(s, vm)
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
//  Nhận dạng xe — đồng hồ tiến trình + danh sách bước + kết quả
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun IdentifyPanel(s: ObdViewModel.UiState, vm: ObdViewModel) {
    val c = LocalAppColors.current
    val progress by animateProgress(s.progress)
    val done = s.phase == Phase.RESULT
    val tone = when {
        !done -> TechColors.Blue
        s.identifyOk -> TechColors.LedGreen
        else -> TechColors.LedAmber
    }

    Row(
        Modifier.fillMaxSize().padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // ── Trái: đồng hồ tiến trình + kết quả ─────────────────────────────
        TechCard(Modifier.weight(0.42f).fillMaxHeight(), accent = tone) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                CardCodeRow("ID-01", stringResource(R.string.obd_progress_label), led = tone)
                if (done) {
                    ResultBlock(s, vm, progress, tone)
                } else {
                    Text(
                        stringResource(if (s.demo) R.string.obd_identifying_demo else R.string.obd_identifying),
                        fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = c.primaryText,
                        textAlign = TextAlign.Center,
                    )
                    ProgressDial(s, progress, tone, 250.dp)
                }
            }
        }

        // ── Phải: các bước ────────────────────────────────────────────────
        TechCard(Modifier.weight(0.58f).fillMaxHeight(), accent = TechColors.Blue) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CardCodeRow("ID-02", stringResource(R.string.obd_steps_title))
                s.steps.forEachIndexed { i, st -> StepRow(i, st, stepTitle(i, s.steps.size, st.title)) }
            }
        }
    }
}

@Composable
private fun ProgressDial(s: ObdViewModel.UiState, progress: Float, tone: Color, size: Dp) {
    val c = LocalAppColors.current
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        TechGaugeRing(tone, Modifier.fillMaxSize())
        ValueArc(progress, tone, Modifier.fillMaxSize())
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "${(progress * 100).toInt()}%",
                fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black,
                fontSize = if (size < 160.dp) 26.sp else 48.sp, color = c.primaryText,
            )
            Text(
                "${s.steps.count { it.state != StepState.WAITING && it.state != StepState.RUNNING }}/${s.steps.size}",
                fontFamily = FontFamily.Monospace, fontSize = if (size < 160.dp) 15.sp else 18.sp, color = c.secondaryText,
            )
        }
    }
}

@Composable
private fun ResultBlock(s: ObdViewModel.UiState, vm: ObdViewModel, progress: Float, tone: Color) {
    val c = LocalAppColors.current
    val ok = s.identifyOk
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        ProgressDial(s, progress, tone, 120.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(
                    if (ok) Icons.Filled.CheckCircle else Icons.Filled.Warning, null,
                    tint = if (ok) OkText else WarnText, modifier = Modifier.size(28.dp),
                )
                Text(
                    stringResource(if (ok) R.string.obd_result_ok else R.string.obd_result_warn),
                    fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                    color = if (ok) OkText else WarnText,
                )
            }
            Text(s.resultTitle, fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.ExtraBold, color = c.primaryText)
        }
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background((if (ok) TechColors.LedGreen else TechColors.LedAmber).copy(alpha = 0.10f))
            .border(1.5.dp, if (ok) OkText else WarnText, CardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        s.vehicle?.vin?.let { VinStrip(it) }
        if (s.resultMessage.isNotBlank()) Text(s.resultMessage, fontSize = 17.sp, lineHeight = 23.sp, color = c.primaryText)
    }
    BigButton(
        text = stringResource(R.string.obd_btn_enter_modes),
        icon = Icons.AutoMirrored.Filled.ArrowForward,
        color = TechColors.Blue,
        onClick = vm::enterModes,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        if (!s.identifyOk && !s.demo && com.example.bkdiagnostic.BuildConfig.DEBUG) {
            OutlineAction(stringResource(R.string.obd_btn_demo), Icons.Filled.Science, TechColors.Violet,
                Modifier.weight(1f)) { vm.startDemo() }
        }
        OutlineAction(stringResource(R.string.obd_btn_retry), Icons.Filled.Refresh, TechColors.Blue,
            Modifier.weight(1f)) { vm.startIdentify() }
    }
}

@Composable
private fun animateProgress(target: Float): State<Float> =
    androidx.compose.animation.core.animateFloatAsState(target, label = "obd-progress")

@Composable
private fun stepTitle(i: Int, count: Int, fallback: String): String {
    if (count != 6) return fallback
    return stringResource(
        when (i) {
            0 -> R.string.obd_step_vci
            1 -> R.string.obd_step_stop_at
            2 -> R.string.obd_step_filter
            3 -> R.string.obd_step_ecu
            4 -> R.string.obd_step_vin
            else -> R.string.obd_step_ymme
        }
    )
}

@Composable
private fun StepRow(index: Int, st: ObdViewModel.Step, title: String) {
    val c = LocalAppColors.current
    val (led, textColor, label) = when (st.state) {
        StepState.WAITING -> Triple(TechColors.LockGrey, c.secondaryText, R.string.obd_state_waiting)
        StepState.RUNNING -> Triple(TechColors.Cyan, TechColors.Blue, R.string.obd_state_running)
        StepState.OK -> Triple(TechColors.LedGreen, OkText, R.string.obd_state_ok)
        StepState.WARN -> Triple(TechColors.LedAmber, WarnText, R.string.obd_state_warn)
        StepState.FAIL -> Triple(TechColors.LedRed, FailText, R.string.obd_state_fail)
        StepState.SKIPPED -> Triple(TechColors.LockGrey, c.secondaryText, R.string.obd_state_skipped)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (st.state == StepState.RUNNING) TechColors.Cyan.copy(alpha = 0.08f) else Color.Transparent)
            .border(1.dp, if (st.state == StepState.RUNNING) TechColors.Cyan else c.dividerColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            "S-%02d".format(index + 1),
            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp,
            color = TechColors.Blue,
        )
        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
            if (st.state == StepState.RUNNING) CircularProgressIndicator(Modifier.size(22.dp), color = TechColors.Cyan, strokeWidth = 3.dp)
            else Led(led, 14.dp)
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = c.primaryText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            if (st.detail.isNotBlank()) Text(st.detail, color = c.secondaryText, fontSize = 15.sp, lineHeight = 20.sp)
        }
        Text(
            stringResource(label),
            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 15.sp,
            color = textColor,
            modifier = Modifier
                .border(1.dp, textColor.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

// ════════════════════════════════════════════════════════════════════════════
//  Màn hình các mode — trái: hồ sơ xe + danh sách mode; phải: chi tiết mode
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun ModesPanel(s: ObdViewModel.UiState, vm: ObdViewModel) {
    Row(Modifier.fillMaxSize().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        // ── Trái: thẻ xe + danh sách mode (điều hướng) ───────────────────
        Column(
            Modifier.weight(0.34f).fillMaxHeight().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            NavTile(
                code = "VEH",
                title = stringResource(R.string.obd_vehicle_title),
                subtitle = s.vehicle?.vin ?: s.vehicle?.ymme ?: stringResource(R.string.obd_not_identified),
                monoSubtitle = s.vehicle?.vin != null,
                accent = TechColors.Blue,
                selected = s.selectedMode == null,
                enabled = true,
                led = if (s.ecus.isNotEmpty()) TechColors.LedGreen else TechColors.LedRed,
                onClick = { if (s.selectedMode != null) vm.closeMode() },
            )
            J1979.Mode.entries.forEach { m ->
                val enabled = s.ecus.isNotEmpty()
                NavTile(
                    code = m.code,
                    title = stringResource(modeTitle(m)),
                    subtitle = stringResource(modeSubtitle(m)),
                    accent = if (m == J1979.Mode.CLEAR_DTC) TechColors.LedRed else TechColors.Blue,
                    selected = s.selectedMode == m,
                    enabled = enabled,
                    led = when {
                        !enabled -> TechColors.LockGrey
                        s.selectedMode == m -> TechColors.Cyan
                        else -> TechColors.LedGreen
                    },
                    onClick = { vm.openMode(m) },
                )
            }
        }
        // ── Phải: hồ sơ xe hoặc chi tiết mode ──────────────────────────
        Box(Modifier.weight(0.66f).fillMaxHeight()) {
            ModeDetail(s, vm)
        }
    }
}

/** Hồ sơ xe dạng "spec sheet" — hiện ở khung phải khi chưa chọn mode. */
@Composable
private fun VehicleSheet(s: ObdViewModel.UiState, vm: ObdViewModel) {
    val c = LocalAppColors.current
    val v = s.vehicle
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CardCodeRow("VEH", stringResource(R.string.obd_vehicle_title),
            led = if (s.ecus.isNotEmpty()) TechColors.LedGreen else TechColors.LedRed)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(Icons.Filled.DirectionsCar, null, tint = TechColors.Blue, modifier = Modifier.size(40.dp))
            Text(
                v?.ymme ?: stringResource(R.string.obd_not_identified),
                fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, lineHeight = 34.sp,
                color = c.primaryText, modifier = Modifier.weight(1f),
            )
        }
        if (s.demo) {
            Text(
                stringResource(R.string.obd_demo_banner),
                color = WarnText, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(TechColors.LedAmber.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
        VinStrip(v?.vin ?: "—")
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            // Thông số xe
            Column(Modifier.weight(0.55f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionLabel(stringResource(R.string.obd_spec_title))
                v?.offline?.let { o ->
                    SpecRow("WMI", o.wmi, mono = true)
                    o.make?.let { SpecRow(stringResource(R.string.obd_label_make), it) }
                    o.country?.let { SpecRow(stringResource(R.string.obd_label_country), it) }
                }
                v?.year?.let { SpecRow(stringResource(R.string.obd_label_year), it.toString(), mono = true) }
                v?.model?.let { SpecRow(stringResource(R.string.obd_label_model), it) }
                v?.engine?.let { SpecRow(stringResource(R.string.obd_label_engine), it) }
                v?.online?.let { n ->
                    listOfNotNull(n.trim, n.body, n.drive, n.fuel, n.transmission).takeIf { it.isNotEmpty() }
                        ?.let { SpecRow("NHTSA", it.joinToString(" · ")) }
                }
                v?.offline?.problems?.forEach { p ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Warning, null, tint = WarnText, modifier = Modifier.size(20.dp))
                        Text(p, color = WarnText, fontSize = 16.sp)
                    }
                }
            }
            // ECU + VCI
            Column(Modifier.weight(0.45f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionLabel("ECU")
                if (s.ecus.isEmpty()) {
                    Text(stringResource(R.string.obd_ecu_none), fontSize = 17.sp, color = c.secondaryText)
                } else {
                    s.ecus.toSortedMap().forEach { (id, name) ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Led(TechColors.LedGreen, 10.dp)
                            Text("0x%03X".format(id), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                                fontSize = 17.sp, color = TechColors.Blue)
                            Text(name, fontSize = 17.sp, color = c.primaryText)
                        }
                    }
                }
                if (s.filterNote.isNotBlank()) SpecRow(stringResource(R.string.obd_label_filter), s.filterNote)
                if (s.stoppedSources.isNotEmpty()) SpecRow(stringResource(R.string.obd_label_stopped), s.stoppedSources.joinToString())
            }
        }
        HorizontalDivider(color = c.dividerColor)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Icon(Icons.Filled.TouchApp, null, tint = TechColors.LockGrey, modifier = Modifier.size(30.dp))
            Text(
                if (s.ecus.isEmpty())
                    stringResource(R.string.obd_detail_no_ecu, s.resultTitle.ifBlank { stringResource(R.string.obd_no_ecu_default) })
                else stringResource(R.string.obd_detail_pick),
                color = c.secondaryText, fontSize = 18.sp, modifier = Modifier.weight(1f),
            )
            OutlineAction(stringResource(R.string.obd_btn_reidentify), Icons.Filled.Refresh, TechColors.Blue, Modifier) {
                vm.startIdentify()
            }
        }
    }
}

/** Ô điều hướng bên trái (xe / từng mode): mã monospace + tên + LED. Cao ≥ 60dp. */
@Composable
private fun NavTile(
    code: String,
    title: String,
    subtitle: String,
    accent: Color,
    selected: Boolean,
    enabled: Boolean,
    led: Color,
    monoSubtitle: Boolean = false,
    onClick: () -> Unit,
) {
    val c = LocalAppColors.current
    val tone = if (enabled) accent else TechColors.LockGrey
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .clickable(enabled = enabled, interactionSource = interaction, indication = ripple(), onClick = onClick)
            .then(if (selected) Modifier.hudCorners(TechColors.Cyan, length = 14.dp) else Modifier),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) TechColors.Cyan.copy(alpha = 0.10f) else c.cardSurface
        ),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (pressed || selected) TechColors.Cyan else c.dividerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 3.dp else 1.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(tone.copy(alpha = 0.12f))
                    .border(1.5.dp, tone, RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(code, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace,
                    fontSize = if (code.length > 2) 16.sp else 21.sp, color = tone)
            }
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = c.primaryText,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, fontSize = 14.sp, color = c.secondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    fontFamily = if (monoSubtitle) FontFamily.Monospace else FontFamily.Default)
            }
            Led(led, 12.dp)
        }
    }
}

@StringRes
private fun modeTitle(m: J1979.Mode): Int = when (m) {
    J1979.Mode.CURRENT_DATA -> R.string.obd_mode_01_title
    J1979.Mode.FREEZE_FRAME -> R.string.obd_mode_02_title
    J1979.Mode.STORED_DTC -> R.string.obd_mode_03_title
    J1979.Mode.CLEAR_DTC -> R.string.obd_mode_04_title
    J1979.Mode.PENDING_DTC -> R.string.obd_mode_07_title
    J1979.Mode.VEHICLE_INFO -> R.string.obd_mode_09_title
    J1979.Mode.PERMANENT_DTC -> R.string.obd_mode_0a_title
}

@StringRes
private fun modeSubtitle(m: J1979.Mode): Int = when (m) {
    J1979.Mode.CURRENT_DATA -> R.string.obd_mode_01_sub
    J1979.Mode.FREEZE_FRAME -> R.string.obd_mode_02_sub
    J1979.Mode.STORED_DTC -> R.string.obd_mode_03_sub
    J1979.Mode.CLEAR_DTC -> R.string.obd_mode_04_sub
    J1979.Mode.PENDING_DTC -> R.string.obd_mode_07_sub
    J1979.Mode.VEHICLE_INFO -> R.string.obd_mode_09_sub
    J1979.Mode.PERMANENT_DTC -> R.string.obd_mode_0a_sub
}

// ── Chi tiết mode ──────────────────────────────────────────────────────────

@Composable
private fun ModeDetail(s: ObdViewModel.UiState, vm: ObdViewModel) {
    val c = LocalAppColors.current
    val mode = s.selectedMode
    val accent = if (mode == J1979.Mode.CLEAR_DTC) TechColors.LedRed else TechColors.Blue
    TechCard(Modifier.fillMaxSize(), accent = if (mode == null) TechColors.Blue else accent) {
        if (mode == null) {
            VehicleSheet(s, vm)
            return@TechCard
        }
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    "M-${mode.code}",
                    color = accent, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 20.sp,
                    modifier = Modifier
                        .border(1.5.dp, accent, RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
                Column(Modifier.weight(1f)) {
                    Text(stringResource(modeTitle(mode)), fontWeight = FontWeight.ExtraBold, fontSize = 28.sp,
                        color = c.primaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(stringResource(modeSubtitle(mode)), fontSize = 16.sp, color = c.secondaryText,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (s.busy) {
                    CircularProgressIndicator(Modifier.size(36.dp), color = TechColors.Blue, strokeWidth = 3.dp)
                } else if (mode != J1979.Mode.CLEAR_DTC) {
                    OutlineAction(stringResource(R.string.obd_btn_read_again), Icons.Filled.Refresh, TechColors.Blue,
                        Modifier, onClick = vm::refreshMode)
                }
            }
            HorizontalDivider(Modifier.padding(vertical = 12.dp), color = c.dividerColor)
            s.modeError?.let { ErrorBanner(it) }
            when (mode) {
                J1979.Mode.CLEAR_DTC -> ClearDtcPanel(s, vm)
                J1979.Mode.CURRENT_DATA -> CurrentDataPanel(s, vm)
                else -> when (val r = s.modeResult) {
                    is ModeResult.Dtcs -> DtcPanel(s, r, mode)
                    is ModeResult.Freeze -> FreezePanel(s, r)
                    is ModeResult.Info -> InfoPanel(s, r)
                    else -> if (!s.busy) EmptyText(stringResource(R.string.obd_no_data))
                }
            }
        }
    }
}

@Composable
private fun Notes(s: ObdViewModel.UiState, notes: List<ObdSession.EcuNote>) {
    if (notes.isEmpty()) return
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(TechColors.LedAmber.copy(alpha = 0.12f))
            .border(1.dp, WarnText.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        notes.forEach { n ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Led(TechColors.LedAmber, 10.dp)
                Text("0x%03X".format(n.ecu), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                    fontSize = 15.sp, color = WarnText)
                Text("${s.ecuName(n.ecu)}: ${n.text}", color = WarnText, fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun EcuHeader(s: ObdViewModel.UiState, ecu: Int, trailing: String? = null) {
    val c = LocalAppColors.current
    Row(
        Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(width = 4.dp, height = 26.dp).background(TechColors.Blue))
        Text(
            "0x%03X".format(ecu),
            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TechColors.Blue,
            modifier = Modifier
                .border(1.dp, TechColors.Blue.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp),
        )
        Text(s.ecuName(ecu), fontWeight = FontWeight.Bold, fontSize = 19.sp, color = c.primaryText, modifier = Modifier.weight(1f))
        if (trailing != null) {
            Text(trailing, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = c.secondaryText)
        }
    }
}

// ── Mode 03 / 07 / 0A — danh sách mã lỗi ───────────────────────────────────

@Composable
private fun DtcPanel(s: ObdViewModel.UiState, r: ModeResult.Dtcs, mode: J1979.Mode) {
    val (statusRes, statusColor) = when (mode) {
        J1979.Mode.PENDING_DTC -> R.string.obd_dtc_status_pending to TechColors.LedAmber
        J1979.Mode.PERMANENT_DTC -> R.string.obd_dtc_status_permanent to TechColors.Violet
        else -> R.string.obd_dtc_status_stored to TechColors.LedRed
    }
    val status = stringResource(statusRes)
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (r.data.isEmpty) item { EmptyText(stringResource(R.string.obd_no_ecu_answer)) }
        item { Notes(s, r.data.notes) }
        r.data.values.toSortedMap().forEach { (ecu, codes) ->
            item { EcuHeader(s, ecu, stringResource(R.string.obd_dtc_count, codes.size)) }
            if (codes.isEmpty()) item { OkRow(stringResource(R.string.obd_no_dtc)) }
            items(codes) { code -> DtcRow(code, status, statusColor) }
        }
    }
}

@Composable
private fun DtcRow(code: String, status: String, statusColor: Color) {
    val c = LocalAppColors.current
    val (sysColor, sysRes) = when (code.firstOrNull()) {
        'P' -> DtcP to R.string.obd_sys_p
        'C' -> DtcC to R.string.obd_sys_c
        'B' -> DtcB to R.string.obd_sys_b
        'U' -> DtcU to R.string.obd_sys_u
        else -> TechColors.LockGrey to null
    }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clip(CardShape)
            .background(c.cardSurface)
            .border(1.dp, c.dividerColor, CardShape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(Modifier.size(width = 5.dp, height = 48.dp).background(sysColor))
        Text(
            code,
            color = Color.White, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black, fontSize = 24.sp,
            letterSpacing = 1.sp,
            modifier = Modifier
                .widthIn(min = 120.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(sysColor)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            textAlign = TextAlign.Center,
        )
        Column(Modifier.weight(1f)) {
            Text(J1979.dtcHint(code).ifEmpty { "—" }, color = c.primaryText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text(
                sysRes?.let { stringResource(it) } ?: "—",
                color = sysColor, fontFamily = FontFamily.Monospace, fontSize = 15.sp,
            )
        }
        Row(
            Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(statusColor.copy(alpha = 0.14f))
                .border(1.dp, statusColor, RoundedCornerShape(4.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Led(statusColor, 10.dp)
            Text(status, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = c.primaryText)
        }
    }
}

// ── Mode 02 — freeze frame ─────────────────────────────────────────────────

@Composable
private fun FreezePanel(s: ObdViewModel.UiState, r: ModeResult.Freeze) {
    val c = LocalAppColors.current
    LazyColumn {
        if (r.data.isEmpty) item { EmptyText(stringResource(R.string.obd_ff_no_answer)) }
        item { Notes(s, r.data.notes) }
        r.data.values.toSortedMap().forEach { (ecu, ff) ->
            item { EcuHeader(s, ecu) }
            item {
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(stringResource(R.string.obd_ff_dtc), fontSize = 17.sp, color = c.secondaryText)
                    val dtc = ff.dtc
                    if (dtc != null) {
                        Text(
                            dtc, color = Color.White, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black,
                            fontSize = 22.sp,
                            modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(dtcColor(dtc))
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                        Text(J1979.dtcHint(dtc), fontSize = 17.sp, color = c.primaryText)
                    } else {
                        Text("—", fontFamily = FontFamily.Monospace, fontSize = 22.sp, color = c.primaryText)
                    }
                }
            }
            item { TableHeader() }
            itemsIndexed(ff.values) { i, (pid, v) -> DataRow(i, pid, v) }
            item { TableFooter() }
        }
    }
}

private fun dtcColor(code: String): Color = when (code.firstOrNull()) {
    'P' -> DtcP; 'C' -> DtcC; 'B' -> DtcB; 'U' -> DtcU; else -> TechColors.LockGrey
}

// ── Mode 09 — thông tin xe (spec sheet) ────────────────────────────────────

@Composable
private fun InfoPanel(s: ObdViewModel.UiState, r: ModeResult.Info) {
    val c = LocalAppColors.current
    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (r.rows.isEmpty()) item { EmptyText(stringResource(R.string.obd_info_none)) }
        item { Notes(s, r.notes) }
        r.rows.groupBy { it.ecu }.toSortedMap().forEach { (ecu, rows) ->
            item { EcuHeader(s, ecu) }
            items(rows) { row ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(c.cardSurface)
                        .border(1.dp, c.dividerColor, RoundedCornerShape(4.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(row.label.uppercase(), fontFamily = FontFamily.Monospace, fontSize = 15.sp,
                        color = c.secondaryText, modifier = Modifier.weight(0.42f))
                    Text(row.value, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 20.sp,
                        color = c.primaryText, modifier = Modifier.weight(0.58f))
                }
            }
        }
    }
}

// ── Bảng dữ liệu tối (PID | tên | giá trị) ─────────────────────────────────

@Composable
private fun TableHeader() {
    Row(
        Modifier
            .fillMaxWidth()
            .keepColorsUnderInversion()
            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
            .background(TblHead)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("PID", color = TblAccent, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 15.sp,
            modifier = Modifier.width(72.dp))
        Text(stringResource(R.string.obd_col_name).uppercase(), color = TblMuted, fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text(stringResource(R.string.obd_col_value).uppercase(), color = TblMuted, fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
private fun TableFooter() {
    Box(
        Modifier
            .fillMaxWidth()
            .keepColorsUnderInversion()
            .height(6.dp)
            .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
            .background(TblBg)
    )
}

@Composable
private fun DataRow(index: Int, pid: Int, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .keepColorsUnderInversion()
            .background(if (index % 2 == 0) TblRow else TblRowAlt)
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("%02X".format(pid), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = TblAccent,
            fontSize = 18.sp, modifier = Modifier.width(72.dp))
        Text(J1979.pidName(pid), color = TblText, fontSize = 17.sp, modifier = Modifier.weight(1f))
        Text(
            value,
            color = if (value == "—") TblMuted else TblValue,
            fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 20.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(min = 120.dp),
        )
    }
}

// ── Mode 01 — trạng thái MIL/readiness + live data ─────────────────────────

private class GaugeSpec(val pid: Int, val tag: String, val min: Double, val max: Double, val warnAbove: Double? = null)

private val KEY_GAUGES = listOf(
    GaugeSpec(0x0C, "RPM", 0.0, 8000.0, warnAbove = 6000.0),
    GaugeSpec(0x0D, "VSS", 0.0, 240.0),
    GaugeSpec(0x05, "ECT", -40.0, 130.0, warnAbove = 105.0),
    GaugeSpec(0x04, "LOAD", 0.0, 100.0, warnAbove = 90.0),
    GaugeSpec(0x11, "TPS", 0.0, 100.0),
    GaugeSpec(0x42, "VPWR", 0.0, 18.0),
    GaugeSpec(0x2F, "FUEL", 0.0, 100.0),
    GaugeSpec(0x0F, "IAT", -40.0, 100.0),
    GaugeSpec(0x10, "MAF", 0.0, 300.0),
)

@Composable
private fun CurrentDataPanel(s: ObdViewModel.UiState, vm: ObdViewModel) {
    val c = LocalAppColors.current
    val monitor = s.modeResult as? ModeResult.Monitor
    val pids = vm.livePids()
    val gauges = KEY_GAUGES.filter { it.pid in pids }.take(6)

    fun liveText(pid: Int): String {
        val per = s.liveValues[pid]
        return when {
            per.isNullOrEmpty() -> "—"
            per.size > 1 -> per.entries.joinToString("  ") { "${it.value} (${"%X".format(it.key - 0x7E0)})" }
            else -> per.values.first()
        }
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        // ── Thanh điều khiển live data ─────────────────────────────────
        item {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.obd_live_title), fontWeight = FontWeight.ExtraBold, fontSize = 22.sp,
                        color = c.primaryText)
                    Text(
                        stringResource(R.string.obd_live_pids, pids.size) +
                            if (s.liveRunning && s.liveCycleMs > 0) "  ·  ${stringResource(R.string.obd_live_cycle, s.liveCycleMs.toInt())}" else "",
                        fontFamily = FontFamily.Monospace, fontSize = 16.sp, color = c.secondaryText,
                    )
                }
                if (s.liveRunning) Led(TechColors.LedGreen, 14.dp)
                Button(
                    onClick = vm::toggleLive,
                    modifier = Modifier.height(58.dp).widthIn(min = 180.dp),
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (s.liveRunning) TechColors.LedRed else TechColors.Blue,
                        contentColor = Color.White,
                    ),
                ) {
                    Icon(if (s.liveRunning) Icons.Filled.Stop else Icons.Filled.PlayArrow, null, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(if (s.liveRunning) R.string.obd_btn_stop else R.string.obd_btn_start).uppercase(),
                        fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black, fontSize = 18.sp, letterSpacing = 1.sp,
                    )
                }
            }
        }
        // ── Đồng hồ thông số chính ─────────────────────────────────────
        if (gauges.isNotEmpty()) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    gauges.forEach { g -> GaugeTile(g, liveText(g.pid), s.liveRunning, Modifier.weight(1f)) }
                    repeat(maxOf(0, 3 - gauges.size)) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        monitor?.let { m ->
            item { Notes(s, m.data.notes) }
            m.data.values.toSortedMap().forEach { (ecu, st) ->
                item {
                    EcuHeader(s, ecu)
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        val mil = if (st.milOn) TechColors.LedRed else TechColors.LedGreen
                        Row(
                            Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(mil.copy(alpha = 0.14f))
                                .border(1.5.dp, mil, RoundedCornerShape(4.dp))
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Led(mil, 14.dp)
                            Text(
                                stringResource(if (st.milOn) R.string.obd_mil_on else R.string.obd_mil_off),
                                fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black, fontSize = 18.sp,
                                color = if (st.milOn) FailText else OkText,
                            )
                        }
                        Text(
                            stringResource(R.string.obd_dtc_count, st.dtcCount),
                            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                            color = c.primaryText,
                        )
                        Text(
                            stringResource(if (st.compressionIgnition) R.string.obd_engine_diesel else R.string.obd_engine_petrol),
                            fontSize = 17.sp, color = c.secondaryText,
                        )
                    }
                    Text(stringResource(R.string.obd_readiness).uppercase(), fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp, fontWeight = FontWeight.Bold, color = c.secondaryText)
                    // Readiness: chia hàng 4 ô (không dùng FlowRow — tránh lệch phiên bản compose-foundation)
                    Column(
                        Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        st.monitors.filter { it.supported }.chunked(4).forEach { rowMons ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                rowMons.forEach { mon ->
                                    val col = if (mon.complete) OkText else WarnText
                                    Row(
                                        Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(4.dp))
                                            .border(1.dp, col.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Led(if (mon.complete) TechColors.LedGreen else TechColors.LedAmber, 10.dp)
                                        Text(mon.name, fontSize = 15.sp, color = col, fontWeight = FontWeight.SemiBold,
                                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                repeat(4 - rowMons.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
        }
        if (!s.liveRunning && s.liveValues.isEmpty()) {
            item { EmptyText(stringResource(R.string.obd_live_idle_hint)) }
        }
        item { TableHeader() }
        itemsIndexed(pids) { i, pid -> DataRow(i, pid, liveText(pid)) }
        item { TableFooter() }
    }
}

@Composable
private fun GaugeTile(g: GaugeSpec, text: String, running: Boolean, modifier: Modifier) {
    val c = LocalAppColors.current
    val number = text.substringBefore(' ').toDoubleOrNull()
    val unit = if (number != null) text.substringAfter(' ', "").substringBefore("  ").substringBefore(" (") else ""
    val frac = number?.let { ((it - g.min) / (g.max - g.min)).toFloat().coerceIn(0f, 1f) } ?: 0f
    val tone = when {
        number == null -> TechColors.LockGrey
        g.warnAbove != null && number > g.warnAbove -> TechColors.LedRed
        else -> TechColors.Blue
    }
    val animated by androidx.compose.animation.core.animateFloatAsState(frac, label = "gauge-${g.pid}")
    Column(
        modifier
            .clip(CardShape)
            .background(c.cardSurface)
            .border(1.dp, if (running) tone.copy(alpha = 0.6f) else c.dividerColor, CardShape)
            .hudCorners(tone, length = 12.dp, width = 2.dp)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(g.tag, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = tone)
            Spacer(Modifier.weight(1f))
            Text("%02X".format(g.pid), fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = c.secondaryText)
        }
        BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val dial = minOf(maxWidth, 130.dp)
            Box(Modifier.size(dial), contentAlignment = Alignment.Center) {
                TechGaugeRing(tone, Modifier.fillMaxSize())
                ValueArc(animated, tone, Modifier.fillMaxSize())
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        if (number != null) text.substringBefore(' ') else "—",
                        fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black,
                        fontSize = if (dial < 110.dp) 20.sp else 24.sp, color = c.primaryText, maxLines = 1,
                    )
                    if (unit.isNotBlank()) Text(unit, fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = c.secondaryText)
                }
            }
        }
        Text(
            J1979.pidName(g.pid), fontSize = 14.sp, lineHeight = 17.sp, color = c.primaryText,
            textAlign = TextAlign.Center, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis,
        )
    }
}

// ── Mode 04 — xoá mã lỗi ───────────────────────────────────────────────────

@Composable
private fun ClearDtcPanel(s: ObdViewModel.UiState, vm: ObdViewModel) {
    val c = LocalAppColors.current
    val r = s.modeResult as? ModeResult.Cleared
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(CardShape)
                .background(TechColors.LedAmber.copy(alpha = 0.10f))
                .border(1.5.dp, WarnText, CardShape)
                .padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                TechGaugeRing(WarnText, Modifier.fillMaxSize())
                Icon(Icons.Filled.Warning, null, tint = WarnText, modifier = Modifier.size(32.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.obd_clear_warning_title).uppercase(), fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black, fontSize = 18.sp, color = WarnText)
                Text(stringResource(R.string.obd_clear_desc), fontSize = 18.sp, lineHeight = 25.sp, color = c.primaryText)
                Text(stringResource(R.string.obd_clear_cond), fontSize = 18.sp, lineHeight = 25.sp,
                    fontWeight = FontWeight.SemiBold, color = c.primaryText)
            }
        }
        var ask by remember { mutableStateOf(false) }
        BigButton(
            text = stringResource(R.string.obd_clear_btn),
            icon = Icons.Filled.DeleteForever,
            color = TechColors.LedRed.takeIf { !s.busy } ?: TechColors.LockGrey,
            onClick = { if (!s.busy) ask = true },
        )
        if (ask) {
            AlertDialog(
                onDismissRequest = { ask = false },
                icon = { Icon(Icons.Filled.Warning, null, tint = FailText, modifier = Modifier.size(36.dp)) },
                title = { Text(stringResource(R.string.obd_clear_dialog_title, s.ecus.size), fontWeight = FontWeight.ExtraBold, fontSize = 24.sp) },
                text = {
                    Text(
                        stringResource(R.string.obd_clear_dialog_text,
                            s.vehicle?.vin?.let { stringResource(R.string.obd_clear_dialog_vin, it) } ?: ""),
                        fontSize = 18.sp, lineHeight = 24.sp,
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { ask = false; vm.confirmClearDtc() },
                        modifier = Modifier.heightIn(min = 56.dp),
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FailText),
                    ) { Text(stringResource(R.string.obd_clear_confirm), fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                },
                dismissButton = {
                    TextButton(onClick = { ask = false }, modifier = Modifier.heightIn(min = 56.dp)) {
                        Text(stringResource(R.string.obd_cancel), fontSize = 18.sp)
                    }
                },
            )
        }
        r?.let { res ->
            res.data.values.keys.sorted().forEach { ecu ->
                OkRow(stringResource(R.string.obd_cleared, s.ecuName(ecu), "%03X".format(ecu)))
            }
            Notes(s, res.data.notes)
            if (res.data.isEmpty) Text(stringResource(R.string.obd_clear_none), color = WarnText, fontSize = 17.sp)
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
//  Thành phần nhỏ dùng chung trong màn OBD
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun TechCard(modifier: Modifier, accent: Color, content: @Composable () -> Unit) {
    val c = LocalAppColors.current
    Card(
        modifier = modifier.hudCorners(accent),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = c.cardSurface),
        border = BorderStroke(1.dp, c.dividerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) { content() }
}

@Composable
private fun CardCodeRow(code: String, label: String, led: Color? = null) {
    val c = LocalAppColors.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(code, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TechColors.Blue)
        Text(label.uppercase(), fontFamily = FontFamily.Monospace, fontSize = 15.sp, color = c.secondaryText,
            modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (led != null) Led(led, 12.dp)
    }
}

@Composable
private fun SectionLabel(text: String) {
    val c = LocalAppColors.current
    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(width = 10.dp, height = 3.dp).background(TechColors.Blue))
        Spacer(Modifier.width(10.dp))
        Text(text.uppercase(), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 15.sp,
            letterSpacing = 1.sp, color = c.secondaryText)
    }
}

@Composable
private fun Led(color: Color, size: Dp) {
    Box(Modifier.size(size).clip(CircleShape).background(color))
}

@Composable
private fun VinStrip(vin: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .keepColorsUnderInversion()
            .clip(RoundedCornerShape(4.dp))
            .background(TblBg)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("VIN", fontFamily = FontFamily.Monospace, fontSize = 14.sp, color = TblMuted)
        Text(vin, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 21.sp,
            letterSpacing = 1.5.sp, color = TblAccent, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SpecRow(label: String, value: String, mono: Boolean = false) {
    val c = LocalAppColors.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(label.uppercase(), fontFamily = FontFamily.Monospace, fontSize = 14.sp, color = c.secondaryText,
            modifier = Modifier.width(110.dp).padding(top = 2.dp))
        Text(value, fontSize = 17.sp, color = c.primaryText, fontWeight = FontWeight.SemiBold,
            fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun OkRow(text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(TechColors.LedGreen.copy(alpha = 0.10f))
            .border(1.dp, OkText.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(Icons.Filled.CheckCircle, null, tint = OkText, modifier = Modifier.size(26.dp))
        Text(text, color = OkText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}

@Composable
private fun EmptyText(text: String) {
    val c = LocalAppColors.current
    Text(text, color = c.secondaryText, fontSize = 18.sp, modifier = Modifier.padding(vertical = 10.dp))
}

@Composable
private fun ErrorBanner(text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(TechColors.LedRed.copy(alpha = 0.12f))
            .border(1.dp, FailText, RoundedCornerShape(4.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Led(TechColors.LedRed, 12.dp)
        Text(text, color = FailText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Nút lớn kiểu "OPEN →" của Diagnostic Hub (cao 58dp). */
@Composable
private fun BigButton(text: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(color)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text.uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 19.sp,
            letterSpacing = 1.5.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f),
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun OutlineAction(text: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.5.dp, color),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color),
    ) {
        Icon(icon, null, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(8.dp))
        Text(text.uppercase(), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Cung giá trị 270° vẽ chồng lên TechGaugeRing (cùng bán kính cung của ring). */
@Composable
private fun ValueArc(fraction: Float, color: Color, modifier: Modifier) {
    Canvas(modifier) {
        val r = size.minDimension / 2f * 0.88f
        drawArc(
            color = color,
            startAngle = 135f, sweepAngle = 270f * fraction.coerceIn(0f, 1f), useCenter = false,
            topLeft = Offset(center.x - r, center.y - r),
            size = Size(r * 2, r * 2),
            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}
