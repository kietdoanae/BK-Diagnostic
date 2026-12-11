package com.example.bkdiagnostic.ui.screens.lab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.bkdiagnostic.R
import com.example.bkdiagnostic.lab.ActiveRunState
import com.example.bkdiagnostic.lab.CaptureState
import com.example.bkdiagnostic.lab.EvidenceType
import com.example.bkdiagnostic.lab.LabOfflineQueue
import com.example.bkdiagnostic.lab.LabPendingOp
import com.example.bkdiagnostic.lab.LabRules
import com.example.bkdiagnostic.lab.LabStation
import com.example.bkdiagnostic.lab.LabStep
import com.example.bkdiagnostic.lab.LabToolNavigator
import com.example.bkdiagnostic.ui.components.TechColors
import com.example.bkdiagnostic.ui.components.blueprintGrid
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Các route KHÔNG hiện panel (màn quản lý lab / đăng nhập). */
private val HIDDEN_ROUTE_PREFIXES = listOf(
    "lab_home", "lab_session", "lab_quiz", "lab_checkin", "lab_report",
    "splash", "login", "register", "forgot_password", "reset_password", "settings",
)

/**
 * Panel bước Lab nổi ở cạnh phải, hiển thị trên mọi màn công cụ (Raw Monitor / Active Test / OBD)
 * khi có lượt nhóm đang chạy. Gọi 1 lần trong MainActivity, phía trên NavHost.
 */
@Composable
fun LabStepPanelHost(navController: NavHostController) {
    val st by LabStation.active.collectAsStateWithLifecycle()
    val capture by LabStation.capture.collectAsStateWithLifecycle()
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val run = st ?: return
    if (route == null || HIDDEN_ROUTE_PREFIXES.any { route.startsWith(it) }) return
    // Khi chụp màn hình: giữ panel trong composition (để coroutine chụp không bị huỷ) nhưng ẩn bằng alpha 0.
    val hiddenForCapture = capture == CaptureState.Screenshot

    fun openTool(view: String) {
        if (route.startsWith("diagnostic/") || route.startsWith("lab_tool/")) {
            LabToolNavigator.request(view)
        } else {
            navController.navigate("lab_tool/$view") { launchSingleTop = true }
        }
    }

    LabStepPanel(
        hidden = hiddenForCapture,
        st = run,
        capture = capture,
        onOpenRaw = { openTool(LabToolNavigator.RAW_MONITOR) },
        onOpenActive = { openTool(LabToolNavigator.ACTIVE_TEST) },
        onOpenObd = { navController.navigate("obd") { launchSingleTop = true } },
        onPause = {
            val sid = run.session.id
            LabStation.pause()
            if (!navController.popBackStack("lab_session/{sessionId}", inclusive = false)) {
                navController.navigate("lab_session/$sid") { launchSingleTop = true }
            }
        },
        onReport = { navController.navigate("lab_report") { launchSingleTop = true } },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LabStepPanel(
    hidden: Boolean,
    st: ActiveRunState,
    capture: CaptureState,
    onOpenRaw: () -> Unit,
    onOpenActive: () -> Unit,
    onOpenObd: () -> Unit,
    onPause: () -> Unit,
    onReport: () -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(true) }
    var confirmOverride by remember { mutableStateOf(false) }
    var confirmPause by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val pendingOps by LabOfflineQueue.pending.collectAsStateWithLifecycle()
    val toast by LabStation.toast.collectAsStateWithLifecycle()
    val pending = pendingOps.count {
        when (it) {
            is LabPendingOp.Evidence -> it.runId == st.run.id
            is LabPendingOp.RunPatch -> it.runId == st.run.id
            is LabPendingOp.RunUpsert -> it.runId == st.run.id
        }
    }
    val step = st.currentStep
    val total = st.steps.size
    val k = (st.currentIndex + 1).coerceAtMost(total)

    val strNoFrames = stringResource(R.string.lab_panel_no_frames)
    val strFramesFmt = stringResource(R.string.lab_panel_frames_recorded)
    LaunchedEffect(toast) {
        toast?.let {
            message = if (it == "0") strNoFrames else strFramesFmt.format(it.toIntOrNull() ?: 0)
            LabStation.clearToast()
            delay(5000)
            message = null
        }
    }

    Box(Modifier.fillMaxSize().systemBarsPadding().alpha(if (hidden) 0f else 1f), contentAlignment = Alignment.CenterEnd) {
        if (!expanded) {
            // Tab thu gọn ở mép phải
            Column(
                Modifier
                    .width(76.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                    .background(TechColors.Navy.copy(alpha = 0.95f))
                    .border(2.dp, TechColors.Cyan, RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                    .clickable { expanded = true }
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = Color.White, modifier = Modifier.size(36.dp))
                Icon(Icons.Filled.Science, null, tint = TechColors.Cyan, modifier = Modifier.size(28.dp))
                Text(if (step == null) "✓" else "$k/$total", color = Color.White, fontSize = 20.sp,
                    fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                if (capture is CaptureState.RecordingFrames) {
                    Icon(Icons.Filled.FiberManualRecord, null, tint = TechColors.LedRed, modifier = Modifier.size(20.dp))
                }
                if (pending > 0) Text("⇡$pending", color = TechColors.LedAmber, fontSize = 15.sp, fontFamily = FontFamily.Monospace)
            }
            return@Box
        }

        Column(
            Modifier
                .width(420.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                .background(TechColors.Navy.copy(alpha = 0.97f))
                .border(2.dp, TechColors.Cyan.copy(alpha = 0.8f), RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
        ) {
            // ── Header ────────────────────────────────────────────────────
            Row(
                Modifier.fillMaxWidth().blueprintGrid().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "LAB · " + stringResource(R.string.lab_group_n, st.run.groupNo).uppercase(),
                        color = TechColors.Cyan, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 15.sp
                    )
                    Text(
                        if (step == null) stringResource(R.string.lab_panel_all_done_short)
                        else stringResource(R.string.lab_panel_step_k_n, k, total),
                        color = Color.White, fontWeight = FontWeight.Black, fontSize = 26.sp
                    )
                }
                if (pending > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CloudUpload, null, tint = TechColors.LedAmber, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(pending.toString(), color = TechColors.LedAmber, fontFamily = FontFamily.Monospace, fontSize = 16.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                }
                Surface(
                    onClick = { expanded = false },
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, TechColors.Cyan),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.lab_panel_collapse),
                            tint = Color.White, modifier = Modifier.size(36.dp))
                    }
                }
            }
            LinearProgressIndicator(
                progress = { if (total == 0) 0f else st.run.completedStepIds.size.toFloat() / total },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = TechColors.LedGreen, trackColor = Color.White.copy(alpha = 0.15f),
            )

            if (step == null) {
                Column(Modifier.fillMaxWidth().weight(1f).padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Icon(Icons.Filled.CheckCircle, null, tint = TechColors.LedGreen, modifier = Modifier.size(64.dp))
                    Text(stringResource(R.string.lab_panel_all_done), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    LabBigButton(stringResource(R.string.lab_panel_go_report), onReport,
                        color = TechColors.LedGreen.copy(alpha = 0.95f), modifier = Modifier.fillMaxWidth())
                }
            } else {
                // ── Nội dung bước (cuộn) ───────────────────────────────────
                Column(
                    Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(step.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 28.sp)
                    Text(labMarkdown(step.instruction), color = Color.White.copy(alpha = 0.88f), fontSize = 17.sp, lineHeight = 24.sp)
                    if (!step.hint.isNullOrBlank()) {
                        Text(labMarkdown("💡 " + step.hint), color = TechColors.LedAmber, fontSize = 16.sp, lineHeight = 22.sp)
                    }
                    EvidenceBox(st, step, capture,
                        onRecord = { LabStation.recordFrames(it) },
                        onCancelRecord = { LabStation.cancelRecording() },
                        onScreenshot = {
                            val activity = context.findActivity() ?: return@EvidenceBox
                            scope.launch {
                                LabStation.setScreenshotMode(true)
                                delay(350)   // chờ panel ẩn khỏi khung hình
                                val bmp = ScreenCapture.capture(activity)
                                LabStation.setScreenshotMode(false)
                                if (bmp == null) message = context.getString(R.string.lab_panel_screenshot_failed)
                                else {
                                    LabStation.addScreenshot(bmp)
                                    message = context.getString(R.string.lab_panel_screenshot_saved)
                                }
                            }
                        }
                    )
                    message?.let { Text(it, color = TechColors.Cyan, fontSize = 16.sp, fontWeight = FontWeight.Bold) }

                    // Công cụ
                    Text(stringResource(R.string.lab_panel_tools), color = Color.White.copy(alpha = 0.6f),
                        fontSize = 14.sp, fontFamily = FontFamily.Monospace)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ToolButton(stringResource(R.string.lab_panel_open_raw), Icons.Filled.Terminal, Modifier.weight(1f), onOpenRaw)
                        ToolButton(stringResource(R.string.lab_panel_open_active), Icons.Filled.Bolt, Modifier.weight(1f), onOpenActive)
                        ToolButton(stringResource(R.string.lab_panel_open_obd), Icons.Filled.Speed, Modifier.weight(1f), onOpenObd)
                    }
                }

                // ── Nút hành động ──────────────────────────────────────────
                val satisfied = LabRules.isStepSatisfied(step, st.evidence)
                val strNotEnough = stringResource(R.string.lab_panel_not_enough)
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 68.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (satisfied) TechColors.LedGreen else TechColors.LockGrey.copy(alpha = 0.45f))
                            .combinedClickable(
                                onClick = {
                                    if (satisfied) {
                                        val wasLast = st.isLastStep
                                        LabStation.completeCurrentStep(false)
                                        if (wasLast) onReport()
                                    } else message = strNotEnough
                                },
                                onLongClick = { if (!satisfied) confirmOverride = true }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            stringResource(if (st.isLastStep) R.string.lab_panel_finish else R.string.lab_panel_step_done),
                            color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!satisfied) {
                            TextButton(onClick = { confirmOverride = true }, modifier = Modifier.heightIn(min = 56.dp)) {
                                Text(stringResource(R.string.lab_panel_teacher_override), color = TechColors.LedAmber, fontSize = 16.sp)
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = { confirmPause = true }, modifier = Modifier.heightIn(min = 56.dp)) {
                            Icon(Icons.Filled.Pause, null, tint = Color.White, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.lab_panel_pause), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (confirmOverride) {
        LabConfirmDialog(
            title = stringResource(R.string.lab_panel_teacher_override),
            text = stringResource(R.string.lab_panel_override_confirm),
            confirmText = stringResource(R.string.lab_ok),
            onConfirm = {
                confirmOverride = false
                val wasLast = st.isLastStep
                LabStation.completeCurrentStep(override = true)
                if (wasLast) onReport()
            },
            onDismiss = { confirmOverride = false },
        )
    }
    if (confirmPause) {
        LabConfirmDialog(
            title = stringResource(R.string.lab_panel_pause),
            text = stringResource(R.string.lab_panel_pause_confirm),
            confirmText = stringResource(R.string.lab_panel_pause),
            onConfirm = { confirmPause = false; onPause() },
            onDismiss = { confirmPause = false },
        )
    }
}

@Composable
private fun EvidenceBox(
    st: ActiveRunState,
    step: LabStep,
    capture: CaptureState,
    onRecord: (Int) -> Unit,
    onCancelRecord: () -> Unit,
    onScreenshot: () -> Unit,
) {
    val have = LabRules.currentAmount(step, st.evidence)
    val need = LabRules.requiredAmount(step)
    val ok = LabRules.isStepSatisfied(step, st.evidence)
    val color = if (ok) TechColors.LedGreen else TechColors.LedAmber
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .border(1.dp, color.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val (req, unit) = when (step.evidenceType) {
            EvidenceType.RAW_FRAMES -> stringResource(R.string.lab_ev_raw_frames, need) to stringResource(R.string.lab_unit_frames)
            EvidenceType.ACTIVE_TEST -> stringResource(R.string.lab_ev_active_test, need) to stringResource(R.string.lab_unit_commands)
            EvidenceType.SCREENSHOT -> stringResource(R.string.lab_ev_screenshot, need) to stringResource(R.string.lab_unit_images)
            else -> stringResource(R.string.lab_ev_none) to ""
        }
        Text(req, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        if (step.evidenceType != EvidenceType.NONE) {
            Text("${if (ok) "✓" else "•"} $have / $need $unit", color = color, fontSize = 20.sp,
                fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
        }
        when (step.evidenceType) {
            EvidenceType.RAW_FRAMES -> {
                if (capture is CaptureState.RecordingFrames) {
                    var left by remember(capture.startedAtMs) { mutableIntStateOf(capture.seconds) }
                    LaunchedEffect(capture.startedAtMs) {
                        while (left > 0) {
                            delay(250)
                            left = (capture.seconds - ((System.currentTimeMillis() - capture.startedAtMs) / 1000).toInt()).coerceAtLeast(0)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.FiberManualRecord, null, tint = TechColors.LedRed, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.lab_panel_recording, left), color = Color.White, fontSize = 18.sp,
                            fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        TextButton(onClick = onCancelRecord, modifier = Modifier.heightIn(min = 56.dp)) {
                            Text(stringResource(R.string.lab_cancel), color = TechColors.LedRed, fontSize = 16.sp)
                        }
                    }
                } else {
                    var seconds by rememberSaveable { mutableIntStateOf(10) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf(5, 10, 30).forEach { s ->
                            val sel = s == seconds
                            Box(
                                Modifier.size(width = 64.dp, height = 56.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (sel) TechColors.Cyan else Color.Transparent)
                                    .border(1.5.dp, TechColors.Cyan, RoundedCornerShape(6.dp))
                                    .clickable { seconds = s },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${s}s", color = if (sel) TechColors.Navy else Color.White, fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                    LabBigButton(stringResource(R.string.lab_panel_record_n, seconds), { onRecord(seconds) },
                        icon = Icons.Filled.FiberManualRecord, color = TechColors.LedRed, height = 60.dp,
                        modifier = Modifier.fillMaxWidth(), fontSize = 18)
                    Text(stringResource(R.string.lab_panel_record_hint), color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
                }
            }
            EvidenceType.ACTIVE_TEST ->
                Text(stringResource(R.string.lab_panel_active_hint), color = Color.White.copy(alpha = 0.7f), fontSize = 15.sp)
            EvidenceType.SCREENSHOT ->
                LabBigButton(stringResource(R.string.lab_panel_screenshot), onScreenshot,
                    icon = Icons.Filled.CameraAlt, color = TechColors.Violet, height = 60.dp,
                    modifier = Modifier.fillMaxWidth(), fontSize = 18)
            else -> {}
        }
    }
}

@Composable
private fun ToolButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 72.dp),
        shape = RoundedCornerShape(8.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.5.dp, TechColors.Cyan.copy(alpha = 0.8f)),
    ) {
        Column(Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, null, tint = TechColors.Cyan, modifier = Modifier.size(28.dp))
            Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 16.sp)
        }
    }
}


/** Markdown tối giản cho nội dung bước lab: "### tiêu đề" → in đậm, "**x**" → in đậm, "- " → "• ". */
internal fun labMarkdown(src: String): androidx.compose.ui.text.AnnotatedString =
    androidx.compose.ui.text.buildAnnotatedString {
        val bold = androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold)
        val headingRe = Regex("^\\s*#{1,6}\\s+")
        val bulletRe = Regex("^(\\s*)[-*]\\s+")
        src.replace("\r", "").lines().forEachIndexed { i, raw ->
            if (i > 0) append('\n')
            var line = raw
            val heading = headingRe.find(line)
            if (heading != null) {
                line = line.substring(heading.range.last + 1)
                pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.ExtraBold, color = TechColors.Cyan))
                append(line.replace("**", ""))
                pop()
                return@forEachIndexed
            }
            bulletRe.find(line)?.let { line = it.groupValues[1] + "• " + line.substring(it.range.last + 1) }
            val parts = line.split("**")
            parts.forEachIndexed { j, part ->
                if (j % 2 == 1 && j < parts.size - 1) { pushStyle(bold); append(part); pop() } else append(part)
            }
        }
    }
