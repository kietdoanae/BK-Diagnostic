package com.example.bkdiagnostic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bkdiagnostic.obd.J1979
import com.example.bkdiagnostic.obd.ObdSession
import com.example.bkdiagnostic.obd.ObdViewModel
import com.example.bkdiagnostic.obd.ObdViewModel.ModeResult
import com.example.bkdiagnostic.obd.ObdViewModel.Phase
import com.example.bkdiagnostic.obd.ObdViewModel.StepState
import com.example.bkdiagnostic.ui.components.AppTopBar
import com.example.bkdiagnostic.ui.theme.LocalAppColors

private val OkGreen = Color(0xFF2E7D32)
private val WarnAmber = Color(0xFFF59E0B)
private val FailRed = Color(0xFFC62828)

@Composable
fun ObdScreen(onBack: () -> Unit, vm: ObdViewModel = viewModel()) {
    val s by vm.ui.collectAsStateWithLifecycle()
    val c = LocalAppColors.current

    Column(Modifier.fillMaxSize().background(c.screenBackground)) {
        AppTopBar(
            title = "Chẩn đoán OBD-II",
            subtitle = "SAE J1979 · CAN 11-bit 500 kbps",
            onBack = onBack,
        )
        when (s.phase) {
            Phase.IDENTIFYING, Phase.RESULT -> IdentifyPanel(s)
            Phase.MODES -> ModesPanel(s, vm)
        }
    }

    if (s.phase == Phase.RESULT) {
        AlertDialog(
            onDismissRequest = {},
            icon = {
                Icon(
                    if (s.identifyOk) Icons.Filled.CheckCircle else Icons.Filled.Warning, null,
                    tint = if (s.identifyOk) OkGreen else WarnAmber,
                )
            },
            title = { Text(s.resultTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    s.vehicle?.vin?.let { Text("VIN: $it", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold) }
                    Text(s.resultMessage)
                }
            },
            confirmButton = { Button(onClick = vm::enterModes) { Text("Vào các mode") } },
            dismissButton = {
                Row {
                    if (!s.identifyOk && !s.demo && com.example.bkdiagnostic.BuildConfig.DEBUG) {
                        TextButton(onClick = vm::startDemo) { Text("Chạy giả lập (demo)") }
                    }
                    TextButton(onClick = { vm.startIdentify() }) { Text("Thử lại") }
                }
            },
        )
    }
}

// ════════════════════════════════════════════════════════════════════════════
//  Nhận dạng xe — thanh tiến trình + các bước
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun IdentifyPanel(s: ObdViewModel.UiState) {
    val c = LocalAppColors.current
    val progress by animateProgress(s.progress)
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.TopCenter) {
        Card(
            modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = c.cardSurface),
        ) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(if (s.demo) "Đang nhận dạng xe… (DEMO)" else "Đang nhận dạng xe…", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.primaryText)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                )
                Text("${(progress * 100).toInt()}%", color = c.secondaryText, fontSize = 13.sp)
                s.steps.forEach { st -> StepRow(st) }
            }
        }
    }
}

@Composable
private fun animateProgress(target: Float): State<Float> =
    androidx.compose.animation.core.animateFloatAsState(target, label = "obd-progress")

@Composable
private fun StepRow(st: ObdViewModel.Step) {
    val c = LocalAppColors.current
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) {
            when (st.state) {
                StepState.RUNNING -> CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                StepState.WAITING -> Icon(Icons.Filled.HourglassEmpty, null, tint = c.secondaryText, modifier = Modifier.size(18.dp))
                StepState.OK -> Icon(Icons.Filled.CheckCircle, null, tint = OkGreen)
                StepState.WARN -> Icon(Icons.Filled.Warning, null, tint = WarnAmber)
                StepState.FAIL -> Icon(Icons.Filled.Error, null, tint = FailRed)
                StepState.SKIPPED -> Icon(Icons.Filled.Clear, null, tint = c.secondaryText, modifier = Modifier.size(18.dp))
            }
        }
        Column {
            Text(st.title, color = c.primaryText, fontWeight = FontWeight.Medium)
            if (st.detail.isNotBlank()) Text(st.detail, color = c.secondaryText, fontSize = 13.sp)
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
//  Màn hình các mode
// ════════════════════════════════════════════════════════════════════════════

@Composable
private fun ModesPanel(s: ObdViewModel.UiState, vm: ObdViewModel) {
    Row(Modifier.fillMaxSize().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(
            Modifier.weight(0.38f).fillMaxHeight().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            VehicleCard(s, vm)
            J1979.Mode.entries.forEach { m ->
                ModeItem(m, selected = s.selectedMode == m, enabled = s.ecus.isNotEmpty()) { vm.openMode(m) }
            }
        }
        Box(Modifier.weight(0.62f).fillMaxHeight()) {
            ModeDetail(s, vm)
        }
    }
}

@Composable
private fun VehicleCard(s: ObdViewModel.UiState, vm: ObdViewModel) {
    val c = LocalAppColors.current
    val v = s.vehicle
    Card(colors = CardDefaults.cardColors(containerColor = c.cardSurface)) {
        Column(Modifier.padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(v?.ymme ?: "Chưa nhận dạng", fontWeight = FontWeight.Bold, fontSize = 17.sp,
                    color = c.primaryText, modifier = Modifier.weight(1f))
                IconButton(onClick = { vm.startIdentify() }) { Icon(Icons.Filled.Refresh, "Nhận dạng lại", tint = c.primaryText) }
            }
            if (s.demo) Text("DEMO — ECU giả lập, dữ liệu không thật", color = WarnAmber,
                fontWeight = FontWeight.Bold, fontSize = 13.sp)
            KV("VIN", v?.vin ?: "—", mono = true)
            v?.offline?.let { o ->
                KV("WMI", listOfNotNull(o.wmi, o.make, o.country).joinToString(" · "))
                o.problems.forEach { Text("⚠ $it", color = WarnAmber, fontSize = 12.sp) }
            }
            v?.online?.let { n ->
                listOfNotNull(n.trim, n.body, n.drive, n.fuel, n.transmission).takeIf { it.isNotEmpty() }
                    ?.let { KV("NHTSA", it.joinToString(" · ")) }
            }
            KV("ECU", if (s.ecus.isEmpty()) "Không có" else s.ecus.entries.joinToString { "0x%03X %s".format(it.key, it.value) })
            if (s.filterNote.isNotBlank()) KV("Bộ lọc", s.filterNote)
            if (s.stoppedSources.isNotEmpty()) KV("Đã dừng", s.stoppedSources.joinToString())
        }
    }
}

@Composable
private fun KV(k: String, v: String, mono: Boolean = false) {
    val c = LocalAppColors.current
    Row {
        Text("$k: ", color = c.secondaryText, fontSize = 13.sp)
        Text(v, color = c.primaryText, fontSize = 13.sp, fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default)
    }
}

@Composable
private fun ModeItem(m: J1979.Mode, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val c = LocalAppColors.current
    val border = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    Card(
        modifier = Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = if (selected) border.copy(alpha = 0.12f) else c.cardSurface),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, border),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).background(
                    (if (m == J1979.Mode.CLEAR_DTC) FailRed else MaterialTheme.colorScheme.primary).copy(alpha = 0.15f),
                    RoundedCornerShape(10.dp),
                ),
                contentAlignment = Alignment.Center,
            ) {
                Text(m.code, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace,
                    color = if (m == J1979.Mode.CLEAR_DTC) FailRed else MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(m.title, fontWeight = FontWeight.SemiBold, color = c.primaryText.copy(alpha = if (enabled) 1f else 0.4f))
                Text(m.subtitle, fontSize = 12.sp, color = c.secondaryText)
            }
        }
    }
}

// ── Chi tiết mode ──────────────────────────────────────────────────────────

@Composable
private fun ModeDetail(s: ObdViewModel.UiState, vm: ObdViewModel) {
    val c = LocalAppColors.current
    val mode = s.selectedMode
    Card(Modifier.fillMaxSize(), colors = CardDefaults.cardColors(containerColor = c.cardSurface)) {
        if (mode == null) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    if (s.ecus.isEmpty()) "${s.resultTitle.ifBlank { "Chưa có ECU OBD" }} — bấm ⟳ để nhận dạng lại."
                    else "Chọn một mode bên trái để kiểm tra.",
                    color = c.secondaryText,
                )
            }
            return@Card
        }
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Mode ${mode.code} — ${mode.title}", fontWeight = FontWeight.Bold, fontSize = 18.sp,
                    color = c.primaryText, modifier = Modifier.weight(1f))
                if (s.busy) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                else if (mode != J1979.Mode.CLEAR_DTC) {
                    IconButton(onClick = vm::refreshMode) { Icon(Icons.Filled.Refresh, "Đọc lại", tint = c.primaryText) }
                }
            }
            HorizontalDivider(Modifier.padding(vertical = 8.dp), color = c.dividerColor)
            s.modeError?.let { Text(it, color = FailRed) }
            when (mode) {
                J1979.Mode.CLEAR_DTC -> ClearDtcPanel(s, vm)
                J1979.Mode.CURRENT_DATA -> CurrentDataPanel(s, vm)
                else -> when (val r = s.modeResult) {
                    is ModeResult.Dtcs -> DtcPanel(s, r)
                    is ModeResult.Freeze -> FreezePanel(s, r)
                    is ModeResult.Info -> InfoPanel(s, r)
                    else -> if (!s.busy) Text("Chưa có dữ liệu", color = c.secondaryText)
                }
            }
        }
    }
}

@Composable
private fun Notes(s: ObdViewModel.UiState, notes: List<ObdSession.EcuNote>) {
    notes.forEach { n -> Text("${s.ecuName(n.ecu)} (0x${"%03X".format(n.ecu)}): ${n.text}", color = WarnAmber, fontSize = 13.sp) }
}

@Composable
private fun EcuHeader(s: ObdViewModel.UiState, ecu: Int) {
    Text("${s.ecuName(ecu)} · 0x${"%03X".format(ecu)}", fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
}

@Composable
private fun DtcPanel(s: ObdViewModel.UiState, r: ModeResult.Dtcs) {
    val c = LocalAppColors.current
    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (r.data.isEmpty) item { Text("Không ECU nào trả lời.", color = c.secondaryText) }
        item { Notes(s, r.data.notes) }
        r.data.values.toSortedMap().forEach { (ecu, codes) ->
            item { EcuHeader(s, ecu) }
            if (codes.isEmpty()) item { Text("✓ Không có mã lỗi", color = OkGreen) }
            items(codes) { code ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(code, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                        color = FailRed, modifier = Modifier.width(90.dp))
                    Column {
                        Text(J1979.dtcHint(code).ifEmpty { "—" }, color = c.primaryText)
                        Text(J1979.dtcSystem(code), color = c.secondaryText, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun FreezePanel(s: ObdViewModel.UiState, r: ModeResult.Freeze) {
    val c = LocalAppColors.current
    LazyColumn {
        if (r.data.isEmpty) item { Text("Không ECU nào trả lời Mode 02.", color = c.secondaryText) }
        item { Notes(s, r.data.notes) }
        r.data.values.toSortedMap().forEach { (ecu, ff) ->
            item { EcuHeader(s, ecu) }
            item { KV("DTC gây ra freeze frame", ff.dtc ?: "—", mono = true) }
            items(ff.values) { (pid, v) -> PidRow(pid, v) }
        }
    }
}

@Composable
private fun InfoPanel(s: ObdViewModel.UiState, r: ModeResult.Info) {
    val c = LocalAppColors.current
    LazyColumn {
        if (r.rows.isEmpty()) item { Text("Không có thông tin Mode 09.", color = c.secondaryText) }
        item { Notes(s, r.notes) }
        r.rows.groupBy { it.ecu }.toSortedMap().forEach { (ecu, rows) ->
            item { EcuHeader(s, ecu) }
            items(rows) { row -> KV(row.label, row.value, mono = true) }
        }
    }
}

@Composable
private fun PidRow(pid: Int, value: String) {
    val c = LocalAppColors.current
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text("%02X".format(pid), fontFamily = FontFamily.Monospace, color = c.secondaryText,
            fontSize = 12.sp, modifier = Modifier.width(32.dp))
        Text(J1979.pidName(pid), color = c.primaryText, modifier = Modifier.weight(1f))
        Text(value, color = c.primaryText, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun CurrentDataPanel(s: ObdViewModel.UiState, vm: ObdViewModel) {
    val c = LocalAppColors.current
    val monitor = s.modeResult as? ModeResult.Monitor
    LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        monitor?.let { m ->
            item { Notes(s, m.data.notes) }
            m.data.values.toSortedMap().forEach { (ecu, st) ->
                item {
                    EcuHeader(s, ecu)
                    Text(
                        if (st.milOn) "● MIL SÁNG — ${st.dtcCount} DTC" else "○ MIL tắt — ${st.dtcCount} DTC",
                        color = if (st.milOn) FailRed else OkGreen, fontWeight = FontWeight.SemiBold,
                    )
                    Text("Động cơ ${if (st.compressionIgnition) "diesel" else "xăng"} · Readiness:",
                        color = c.secondaryText, fontSize = 13.sp)
                    st.monitors.filter { it.supported }.forEach { mon ->
                        Text("  ${if (mon.complete) "✓" else "✗"} ${mon.name}",
                            color = if (mon.complete) OkGreen else WarnAmber, fontSize = 13.sp)
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Live data (${vm.livePids().size} PID)", fontWeight = FontWeight.SemiBold,
                    color = c.primaryText, modifier = Modifier.weight(1f))
                if (s.liveRunning && s.liveCycleMs > 0) {
                    Text("chu kỳ ${s.liveCycleMs} ms  ", color = c.secondaryText, fontSize = 12.sp)
                }
                Button(
                    onClick = vm::toggleLive,
                    colors = if (s.liveRunning) ButtonDefaults.buttonColors(containerColor = FailRed) else ButtonDefaults.buttonColors(),
                ) { Text(if (s.liveRunning) "Dừng" else "Bắt đầu") }
            }
            HorizontalDivider(Modifier.padding(vertical = 6.dp), color = c.dividerColor)
        }
        items(vm.livePids()) { pid ->
            val per = s.liveValues[pid]
            val text = when {
                per.isNullOrEmpty() -> "—"
                per.size > 1 -> per.entries.joinToString("  ") { "${it.value} (${"%X".format(it.key - 0x7E0)})" }
                else -> per.values.first()
            }
            PidRow(pid, text)
        }
    }
}

@Composable
private fun ClearDtcPanel(s: ObdViewModel.UiState, vm: ObdViewModel) {
    val c = LocalAppColors.current
    val r = s.modeResult as? ModeResult.Cleared
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "Mode 04 sẽ xoá: mã lỗi đã lưu & chờ, freeze frame, kết quả readiness (monitor về \"chưa hoàn tất\"). " +
            "Đèn MIL tắt nhưng lỗi thật sẽ quay lại. Mã lỗi vĩnh viễn (Mode 0A) KHÔNG bị xoá.\n\n" +
            "Điều kiện: khoá điện ON, động cơ TẮT (nhiều ECU trả NRC 0x22 nếu máy đang chạy).",
            color = c.primaryText,
        )
        var ask by remember { mutableStateOf(false) }
        Button(
            onClick = { ask = true },
            enabled = !s.busy,
            colors = ButtonDefaults.buttonColors(containerColor = FailRed),
        ) { Text("Xác nhận xoá mã lỗi") }
        if (ask) {
            AlertDialog(
                onDismissRequest = { ask = false },
                icon = { Icon(Icons.Filled.Warning, null, tint = FailRed) },
                title = { Text("Xoá mã lỗi trên ${s.ecus.size} ECU?") },
                text = { Text("Gửi Mode 04 tới tất cả ECU OBD${s.vehicle?.vin?.let { " của xe $it" } ?: ""}. Không thể hoàn tác.") },
                confirmButton = {
                    Button(
                        onClick = { ask = false; vm.confirmClearDtc() },
                        colors = ButtonDefaults.buttonColors(containerColor = FailRed),
                    ) { Text("Xoá") }
                },
                dismissButton = { TextButton(onClick = { ask = false }) { Text("Huỷ") } },
            )
        }
        r?.let { res ->
            res.data.values.keys.sorted().forEach { ecu ->
                Text("✓ ${s.ecuName(ecu)} (0x${"%03X".format(ecu)}): đã xoá", color = OkGreen)
            }
            Notes(s, res.data.notes)
            if (res.data.isEmpty) Text("Không ECU nào xác nhận xoá.", color = WarnAmber)
        }
    }
}
