package com.example.bkdiagnostic.ui.screens.lab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bkdiagnostic.R
import com.example.bkdiagnostic.lab.LabRules
import com.example.bkdiagnostic.lab.LabSessionViewModel
import com.example.bkdiagnostic.lab.LabStation
import com.example.bkdiagnostic.lab.RunStatus
import com.example.bkdiagnostic.lab.SessionUi
import com.example.bkdiagnostic.ui.components.TechColors
import com.example.bkdiagnostic.ui.components.TechHeader
import com.example.bkdiagnostic.ui.components.TechStatusChip
import com.example.bkdiagnostic.ui.components.hudCorners
import com.example.bkdiagnostic.ui.theme.LocalAppColors

/** Màn hình buổi học: điều khiển của GV + thẻ nhóm. */
@Composable
fun LabSessionScreen(
    sessionId: String,
    onBack: () -> Unit,
    onQuiz: (phase: String) -> Unit,
    onGroup: (groupNo: Int) -> Unit,
    onReport: () -> Unit,
    onClosed: () -> Unit,
) {
    val vm: LabSessionViewModel = viewModel(key = "session-$sessionId", factory = LabSessionViewModel.Factory(sessionId))
    val ui by vm.ui.collectAsStateWithLifecycle()
    val active by LabStation.active.collectAsStateWithLifecycle()
    val c = LocalAppColors.current
    var confirmClose by remember { mutableStateOf(false) }
    var confirmToggle by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    LaunchedEffect(Unit) {
        vm.onShown()
        // Tự tải lại định kỳ để thấy kết quả quiz, trạng thái nhóm thay đổi từ tablet hay web khác.
        while (true) { kotlinx.coroutines.delay(10_000); vm.refresh() }
    }

    val s = ui.session
    Column(Modifier.fillMaxSize().background(c.screenBackground)) {
        TechHeader(
            title = listOfNotNull(ui.lab?.code, ui.lab?.title).joinToString(" · ").ifBlank { stringResource(R.string.lab_session_title) },
            subtitle = stringResource(R.string.lab_class_label) + ": " + ui.classLabel,
            code = "LAB",
            onBack = onBack,
            bottomContent = if (s == null) null else ({
                TechStatusChip(stringResource(R.string.lab_chip_status), s.status,
                    led = if (s.status == "OPEN") TechColors.LedGreen else TechColors.LockGrey, fontSize = 16)
                TechStatusChip(stringResource(R.string.lab_chip_threshold), "${s.preQuizThreshold}%", fontSize = 16)
                TechStatusChip(stringResource(R.string.lab_chip_students), ui.students.size.toString(), fontSize = 16)
                TechStatusChip(stringResource(R.string.lab_chip_steps), ui.steps.size.toString(), fontSize = 16)
            }),
            trailing = {
                LabBigButton(stringResource(R.string.lab_refresh), { vm.refresh() }, icon = Icons.Filled.Refresh,
                    color = Color.White, outlined = true, height = 56.dp, fontSize = 16)
                Spacer(Modifier.width(56.dp))
            }
        )

        when {
            ui.loading -> LabLoading()
            s == null -> LabCenterMessage(
                title = stringResource(R.string.lab_session_not_found),
                body = ui.error?.let { labErrorText(it) },
            ) { LabBigButton(stringResource(R.string.lab_refresh), { vm.refresh() }) }
            else -> Row(Modifier.fillMaxSize().padding(20.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                // ── Cột trái: quiz + điều khiển GV ─────────────────────────────
                Column(
                    Modifier.width(380.dp).fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (ui.error != null) Text(labErrorText(ui.error!!), color = TechColors.LedRed, fontSize = 17.sp)

                    LabBigButton(
                        stringResource(R.string.lab_take_pre_quiz), { onQuiz("pre") },
                        enabled = s.preQuizOpen && s.status == "OPEN", icon = Icons.Filled.Quiz,
                        color = TechColors.LedGreen.copy(alpha = 0.95f), modifier = Modifier.fillMaxWidth(), height = 72.dp,
                    )
                    LabBigButton(
                        stringResource(R.string.lab_take_post_quiz), { onQuiz("post") },
                        enabled = s.postQuizOpen && s.status == "OPEN", icon = Icons.Filled.Quiz,
                        color = TechColors.Violet, modifier = Modifier.fillMaxWidth(), height = 72.dp,
                    )
                    if (!s.preQuizOpen && !s.postQuizOpen) {
                        Text(stringResource(R.string.lab_quiz_closed_hint), fontSize = 16.sp, color = c.secondaryText)
                    }

                    Card(
                        shape = RoundedCornerShape(6.dp),
                        colors = CardDefaults.cardColors(containerColor = c.cardSurface),
                        border = BorderStroke(1.dp, c.dividerColor),
                    ) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Lock, null, tint = TechColors.LedAmber, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.lab_teacher_controls), fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold, color = c.primaryText)
                            }
                            ToggleRow(stringResource(R.string.lab_toggle_pre), s.preQuizOpen, !ui.busy) {
                                confirmToggle = "pre" to it
                            }
                            ToggleRow(stringResource(R.string.lab_toggle_post), s.postQuizOpen, !ui.busy) {
                                confirmToggle = "post" to it
                            }
                            LabBigButton(
                                stringResource(R.string.lab_close_session), { confirmClose = true },
                                color = TechColors.LedRed, outlined = true, enabled = !ui.busy,
                                modifier = Modifier.fillMaxWidth(), height = 56.dp, fontSize = 18,
                            )
                        }
                    }
                    if (ui.ungrouped.isNotEmpty()) {
                        Text(stringResource(R.string.lab_ungrouped_warning, ui.ungrouped.size),
                            fontSize = 16.sp, color = TechColors.AmberText)
                    }
                }

                // ── Thẻ nhóm ───────────────────────────────────────────────────
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 300.dp),
                    modifier = Modifier.weight(1f).fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    items(ui.groupNos) { g ->
                        val isActiveHere = active?.run?.groupNo == g && active?.session?.id == s.id
                        GroupCard(ui, g, isActiveHere) {
                            if (isActiveHere && active?.allStepsDone == true) onReport() else onGroup(g)
                        }
                    }
                }
            }
        }
    }

    confirmToggle?.let { (phase, open) ->
        LabConfirmDialog(
            title = stringResource(if (phase == "pre") R.string.lab_toggle_pre else R.string.lab_toggle_post),
            text = stringResource(if (open) R.string.lab_toggle_confirm_open else R.string.lab_toggle_confirm_close),
            confirmText = stringResource(R.string.lab_ok),
            onConfirm = { vm.setQuizOpen(phase, open); confirmToggle = null },
            onDismiss = { confirmToggle = null },
        )
    }
    if (confirmClose) {
        LabConfirmDialog(
            title = stringResource(R.string.lab_close_session),
            text = stringResource(R.string.lab_close_session_confirm),
            confirmText = stringResource(R.string.lab_close_session),
            danger = true,
            onConfirm = { confirmClose = false; vm.closeSession(onClosed) },
            onDismiss = { confirmClose = false },
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    val c = LocalAppColors.current
    Row(
        Modifier.fillMaxWidth().height(56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 18.sp, color = c.primaryText, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}

@Composable
private fun GroupCard(ui: SessionUi, groupNo: Int, isActiveHere: Boolean, onClick: () -> Unit) {
    val c = LocalAppColors.current
    val run = ui.run(groupNo)
    val members = ui.members(groupNo)
    val status = if (isActiveHere) RunStatus.RUNNING else run?.status ?: RunStatus.NOT_STARTED
    val statusColor = when (status) {
        RunStatus.RUNNING -> TechColors.LedGreen
        RunStatus.PAUSED -> TechColors.AmberText
        RunStatus.DONE -> TechColors.Blue
        else -> TechColors.LockGrey
    }
    val done = run?.completedStepIds?.size ?: 0
    val total = ui.steps.size
    val passed = members.count { LabRules.prePassed(ui.attempts, it.id) }

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).hudCorners(statusColor),
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = c.cardSurface),
        border = BorderStroke(if (isActiveHere) 2.dp else 1.dp, if (isActiveHere) statusColor else c.dividerColor),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Groups, null, tint = statusColor, modifier = Modifier.size(32.dp))
                Spacer(Modifier.width(10.dp))
                Text(stringResource(R.string.lab_group_n, groupNo), fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold, color = c.primaryText, modifier = Modifier.weight(1f))
                LabTag(runStatusText(status), statusColor)
            }
            Text(
                stringResource(R.string.lab_group_summary, passed, members.size, done, total),
                fontSize = 16.sp, fontFamily = FontFamily.Monospace, color = c.secondaryText
            )
            LinearProgressIndicator(
                progress = { if (total == 0) 0f else done.toFloat() / total },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = statusColor,
            )
            if (members.isEmpty()) {
                Text(stringResource(R.string.lab_group_empty), fontSize = 16.sp, color = c.secondaryText)
            }
            members.forEach { st ->
                val pre = when {
                    LabRules.prePassed(ui.attempts, st.id) -> "✓"
                    LabRules.attemptsUsed(ui.attempts, st.id, "pre") > 0 -> "✗"
                    else -> "—"
                }
                val preColor = when (pre) { "✓" -> TechColors.LedGreen; "✗" -> TechColors.LedRed; else -> c.secondaryText }
                val present = run?.presentStudentIds?.contains(st.id) == true
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(pre, color = preColor, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(28.dp))
                    Text(st.fullName, fontSize = 17.sp, color = c.primaryText, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
                        fontWeight = if (present) FontWeight.Bold else FontWeight.Normal)
                    Text(st.mssv, fontSize = 14.sp, fontFamily = FontFamily.Monospace, color = c.secondaryText)
                }
            }
            Text(
                stringResource(
                    when {
                        status == RunStatus.DONE -> R.string.lab_group_done_hint
                        isActiveHere && status == RunStatus.RUNNING -> R.string.lab_group_running_hint
                        status == RunStatus.PAUSED || status == RunStatus.RUNNING -> R.string.lab_group_resume_hint
                        else -> R.string.lab_group_start_hint
                    }
                ),
                fontSize = 15.sp, color = statusColor, fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun runStatusText(status: String): String = stringResource(
    when (status) {
        RunStatus.RUNNING -> R.string.lab_run_running
        RunStatus.PAUSED -> R.string.lab_run_paused
        RunStatus.DONE -> R.string.lab_run_done
        else -> R.string.lab_run_not_started
    }
)
