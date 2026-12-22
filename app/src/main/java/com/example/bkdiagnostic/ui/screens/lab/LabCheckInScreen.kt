package com.example.bkdiagnostic.ui.screens.lab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bkdiagnostic.ActivityLogger
import com.example.bkdiagnostic.R
import com.example.bkdiagnostic.lab.LabSessionViewModel
import com.example.bkdiagnostic.lab.LabStation
import com.example.bkdiagnostic.lab.RunStatus
import com.example.bkdiagnostic.ui.components.TechColors
import com.example.bkdiagnostic.ui.components.TechHeader
import com.example.bkdiagnostic.ui.components.TechStatusChip
import com.example.bkdiagnostic.ui.theme.LocalAppColors

/** Điểm danh nhóm trước khi thực hành: chỉ SV đạt pre-quiz mới tick được. */
@Composable
fun LabCheckInScreen(
    sessionId: String,
    groupNo: Int,
    onBack: () -> Unit,
    onStarted: () -> Unit,
) {
    val vm: LabSessionViewModel = viewModel(key = "checkin-$sessionId-$groupNo", factory = LabSessionViewModel.Factory(sessionId))
    val ui by vm.ui.collectAsStateWithLifecycle()
    val active by LabStation.active.collectAsStateWithLifecycle()
    val c = LocalAppColors.current
    var present by remember { mutableStateOf<Set<String>>(emptySet()) }
    var initialized by remember { mutableStateOf(false) }
    var teacherAllow by remember { mutableStateOf(false) }
    var confirmAllow by remember { mutableStateOf(false) }

    val members = ui.members(groupNo)
    val run = ui.run(groupNo)
    val otherActive = active?.takeIf { it.run.groupNo != groupNo || it.session.id != sessionId }

    LaunchedEffect(ui.session?.id, ui.attempts.size, run?.id) {
        if (ui.session != null && !initialized) {
            // Gợi ý: những SV đã có mặt lần trước; nếu chưa có → tất cả SV đủ điều kiện
            val prev = run?.presentStudentIds?.toSet().orEmpty()
            present = if (prev.isNotEmpty()) prev else members.filter { ui.canPractice(it.id) }.map { it.id }.toSet()
            initialized = true
        }
    }

    Column(Modifier.fillMaxSize().background(c.screenBackground)) {
        TechHeader(
            title = stringResource(R.string.lab_group_n, groupNo),
            subtitle = listOfNotNull(ui.lab?.code, ui.lab?.title, ui.cls?.code).joinToString(" · "),
            code = "G-%02d".format(groupNo),
            onBack = onBack,
            trailing = {
                run?.let { TechStatusChip(stringResource(R.string.lab_chip_status), runStatusText(it.status), fontSize = 16) }
                TechStatusChip(stringResource(R.string.lab_chip_steps), "${run?.completedStepIds?.size ?: 0}/${ui.steps.size}", fontSize = 16)
                Spacer(Modifier.width(56.dp))
            }
        )
        when {
            ui.loading -> LabLoading()
            ui.session == null -> LabCenterMessage(ui.error?.let { labErrorText(it) } ?: stringResource(R.string.lab_session_not_found)) {
                LabBigButton(stringResource(R.string.lab_retry), { vm.refresh() })
            }
            run?.status == RunStatus.DONE -> LabCenterMessage(
                stringResource(R.string.lab_group_already_done),
                stringResource(R.string.lab_group_done_hint),
            ) { LabBigButton(stringResource(R.string.lab_back), onBack) }
            ui.steps.isEmpty() -> LabCenterMessage(stringResource(R.string.lab_no_steps)) {
                LabBigButton(stringResource(R.string.lab_back), onBack)
            }
            else -> Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(R.string.lab_checkin_title), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = c.primaryText)
                if (ui.preQuizRequired) {
                    Text(stringResource(R.string.lab_checkin_rule), fontSize = 17.sp, color = c.secondaryText)
                }
                otherActive?.let {
                    Text(stringResource(R.string.lab_checkin_other_active, it.run.groupNo), fontSize = 17.sp,
                        color = TechColors.AmberText, fontWeight = FontWeight.Bold)
                }
                if (members.isEmpty()) Text(stringResource(R.string.lab_group_empty), fontSize = 18.sp, color = c.secondaryText)
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(340.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(members, key = { it.id }) { st ->
                        val allowed = teacherAllow || ui.canPractice(st.id)
                        val checked = st.id in present && allowed
                        Card(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 88.dp)
                                .clickable(enabled = allowed) {
                                    present = if (st.id in present) present - st.id else present + st.id
                                },
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (allowed) c.cardSurface else c.cardSurface.copy(alpha = 0.5f)),
                            border = BorderStroke(if (checked) 2.dp else 1.dp, if (checked) TechColors.LedGreen else c.dividerColor),
                        ) {
                            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = checked, enabled = allowed, onCheckedChange = {
                                    present = if (it) present + st.id else present - st.id
                                }, modifier = Modifier.size(48.dp))
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(st.fullName, fontSize = 22.sp, fontWeight = FontWeight.Bold,
                                        color = if (allowed) c.primaryText else c.secondaryText)
                                    Text(st.mssv, fontSize = 15.sp, fontFamily = FontFamily.Monospace, color = c.secondaryText)
                                }
                                if (!ui.canPractice(st.id)) {
                                    LabTag("⚠ " + stringResource(R.string.lab_quiz_not_passed_short),
                                        if (teacherAllow) TechColors.LockGrey else TechColors.AmberText)
                                }
                            }
                        }
                    }
                }
                val chosen = present.filter { id -> members.any { it.id == id } && (teacherAllow || ui.canPractice(id)) }
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (ui.preQuizRequired && !teacherAllow && members.any { !ui.canPractice(it.id) }) {
                        LabBigButton(stringResource(R.string.lab_teacher_allow_all), { confirmAllow = true },
                            outlined = true, color = TechColors.AmberText, height = 64.dp, fontSize = 18)
                    }
                    Spacer(Modifier.weight(1f))
                    Text(stringResource(R.string.lab_checkin_count, chosen.size), fontSize = 20.sp, color = c.primaryText,
                        fontFamily = FontFamily.Monospace)
                    LabBigButton(
                        stringResource(
                            if (run != null && run.status != RunStatus.NOT_STARTED) R.string.lab_resume else R.string.lab_start
                        ),
                        { vm.startRun(groupNo, chosen, onStarted) },
                        enabled = chosen.isNotEmpty() && !ui.busy,
                        icon = Icons.Filled.PlayArrow,
                        color = TechColors.LedGreen.copy(alpha = 0.95f),
                        height = 80.dp, fontSize = 24,
                        modifier = Modifier.width(360.dp),
                    )
                }
            }
        }
    }

    if (confirmAllow) {
        LabConfirmDialog(
            title = stringResource(R.string.lab_teacher_allow_all),
            text = stringResource(R.string.lab_teacher_allow_all_confirm),
            confirmText = stringResource(R.string.lab_ok),
            onConfirm = {
                confirmAllow = false; teacherAllow = true
                ActivityLogger.event("lab", "CHECKIN_TEACHER_ALLOW",
                    mapOf("session" to sessionId, "group" to groupNo), level = ActivityLogger.Level.WARN)
            },
            onDismiss = { confirmAllow = false },
        )
    }
}
