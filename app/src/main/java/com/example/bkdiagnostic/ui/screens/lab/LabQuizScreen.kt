package com.example.bkdiagnostic.ui.screens.lab

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bkdiagnostic.R
import com.example.bkdiagnostic.lab.ClassStudent
import com.example.bkdiagnostic.lab.LabQuizViewModel
import com.example.bkdiagnostic.lab.LabRules
import com.example.bkdiagnostic.lab.QuizStage
import com.example.bkdiagnostic.lab.QuizUi
import com.example.bkdiagnostic.ui.components.TechColors
import com.example.bkdiagnostic.ui.components.TechHeader
import com.example.bkdiagnostic.ui.components.TechStatusChip
import com.example.bkdiagnostic.ui.theme.LocalAppColors

/** Quiz kiosk: SV lần lượt chọn nhóm → tên → 3 số cuối MSSV → làm bài → kết quả. */
@Composable
fun LabQuizScreen(
    sessionId: String,
    phase: String,
    onExit: () -> Unit,
) {
    val vm: LabQuizViewModel = viewModel(key = "quiz-$sessionId-$phase", factory = LabQuizViewModel.Factory(sessionId, phase))
    val ui by vm.ui.collectAsStateWithLifecycle()
    val c = LocalAppColors.current
    val title = stringResource(if (phase == "pre") R.string.lab_pre_quiz else R.string.lab_post_quiz)

    BackHandler(enabled = ui.stage != QuizStage.PICK_GROUP && ui.stage != QuizStage.QUESTIONS) { vm.back() }
    var confirmLeave by remember { mutableStateOf(false) }
    BackHandler(enabled = ui.stage == QuizStage.QUESTIONS) { confirmLeave = true }

    val backAction: () -> Unit = when (ui.stage) {
        QuizStage.PICK_GROUP -> onExit
        QuizStage.QUESTIONS -> ({ confirmLeave = true })
        else -> ({ vm.back() })
    }

    Column(Modifier.fillMaxSize().background(c.screenBackground)) {
        TechHeader(
            title = title,
            subtitle = listOfNotNull(ui.lab?.code, ui.lab?.title, ui.cls?.code).joinToString(" · "),
            code = if (phase == "pre") "PRE" else "POST",
            onBack = backAction,
            trailing = {
                ui.student?.let { TechStatusChip(stringResource(R.string.lab_chip_student), it.fullName, fontSize = 16) }
                if (ui.stage == QuizStage.QUESTIONS) {
                    TechStatusChip(stringResource(R.string.lab_chip_answered), "${ui.answers.size}/${ui.drawn.size}", fontSize = 16)
                }
                Spacer(Modifier.width(56.dp))
            }
        )
        when {
            ui.loading -> LabLoading()
            ui.loadError != null && ui.session == null -> LabCenterMessage(labErrorText(ui.loadError!!)) {
                LabBigButton(stringResource(R.string.lab_retry), { vm.load() })
            }
            ui.questions.isEmpty() -> LabCenterMessage(
                labErrorText(if (phase == "pre") com.example.bkdiagnostic.lab.LabErrorCode.NO_PRE_QUESTIONS
                             else com.example.bkdiagnostic.lab.LabErrorCode.NO_POST_QUESTIONS)
            ) { LabBigButton(stringResource(R.string.lab_back), onExit) }
            else -> when (ui.stage) {
                QuizStage.PICK_GROUP -> PickGroup(ui, vm::pickGroup)
                QuizStage.PICK_NAME -> PickName(ui, phase, vm::pickStudent)
                QuizStage.CONFIRM -> ConfirmMssv(ui, vm::confirm)
                QuizStage.QUESTIONS -> Questions(ui, vm)
                QuizStage.RESULT -> Result(ui, phase, vm::nextStudent)
            }
        }
    }

    if (confirmLeave) {
        LabConfirmDialog(
            title = stringResource(R.string.lab_quiz_leave_title),
            text = stringResource(R.string.lab_quiz_leave_body),
            confirmText = stringResource(R.string.lab_quiz_leave_confirm),
            danger = true,
            onConfirm = { confirmLeave = false; vm.back() },
            onDismiss = { confirmLeave = false },
        )
    }
}

@Composable
private fun StageTitle(text: String) {
    Text(text, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = LocalAppColors.current.primaryText,
        modifier = Modifier.padding(start = 24.dp, top = 20.dp, end = 24.dp))
}

@Composable
private fun PickGroup(ui: QuizUi, onPick: (Int) -> Unit) {
    val c = LocalAppColors.current
    Column {
        StageTitle(stringResource(R.string.lab_quiz_pick_group))
        val groups = ui.groupNos + (if (ui.students.any { it.groupNo == null }) listOf(0) else emptyList())
        LazyVerticalGrid(
            columns = GridCells.Adaptive(240.dp),
            contentPadding = PaddingValues(24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(groups) { g ->
                val members = ui.students.filter { (it.groupNo ?: 0) == g }
                Card(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp).clickable { onPick(g) },
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = c.cardSurface),
                    border = BorderStroke(2.dp, TechColors.Blue),
                ) {
                    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            if (g == 0) stringResource(R.string.lab_ungrouped) else stringResource(R.string.lab_group_n, g),
                            fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = c.primaryText
                        )
                        Text(stringResource(R.string.lab_n_students, members.size), fontSize = 17.sp, color = c.secondaryText)
                    }
                }
            }
        }
    }
}

@Composable
private fun PickName(ui: QuizUi, phase: String, onPick: (ClassStudent) -> Unit) {
    val c = LocalAppColors.current
    val members = ui.students.filter { (it.groupNo ?: 0) == (ui.groupNo ?: 0) }
    Column {
        StageTitle(stringResource(R.string.lab_quiz_pick_name))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(320.dp),
            contentPadding = PaddingValues(24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(members, key = { it.id }) { st ->
                val used = LabRules.attemptsUsed(ui.attempts, st.id, phase)
                val passedPre = phase == "pre" && LabRules.prePassed(ui.attempts, st.id)
                val noLeft = used >= ui.maxAttempts
                val best = LabRules.bestScore(ui.attempts, st.id, phase)
                val enabled = !noLeft && !passedPre
                val (statusText, statusColor) = when {
                    passedPre -> stringResource(R.string.lab_quiz_already_passed) to TechColors.LedGreen
                    noLeft -> stringResource(R.string.lab_err_no_attempts) to TechColors.LedRed
                    phase == "post" && used > 0 -> stringResource(R.string.lab_quiz_done_post) to TechColors.Violet
                    used > 0 -> stringResource(R.string.lab_quiz_not_passed) to TechColors.AmberText
                    else -> stringResource(R.string.lab_quiz_not_taken) to c.secondaryText
                }
                Card(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp).clickable(enabled = enabled) { onPick(st) },
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = if (enabled) c.cardSurface else c.cardSurface.copy(alpha = 0.5f)),
                    border = BorderStroke(if (enabled) 2.dp else 1.dp, if (enabled) TechColors.Blue else c.dividerColor),
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(st.fullName, fontSize = 24.sp, fontWeight = FontWeight.Bold,
                            color = if (enabled) c.primaryText else c.secondaryText)
                        // Che 3 số cuối (dùng để xác nhận danh tính)
                        Text("MSSV " + st.mssv.dropLast(3) + "•••", fontSize = 15.sp,
                            fontFamily = FontFamily.Monospace, color = c.secondaryText)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LabTag(statusText, statusColor)
                            LabTag(stringResource(R.string.lab_quiz_attempts_fmt, used, ui.maxAttempts), TechColors.LockGrey)
                            best?.let { LabTag("${"%.0f".format(it)}%", TechColors.Blue) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfirmMssv(ui: QuizUi, onConfirm: (String) -> Unit) {
    val c = LocalAppColors.current
    var input by remember(ui.student?.id) { mutableStateOf("") }
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.width(560.dp)) {
            Text(ui.student?.fullName ?: "", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = c.primaryText,
                textAlign = TextAlign.Center)
            Text(stringResource(R.string.lab_quiz_confirm_mssv), fontSize = 20.sp, color = c.secondaryText,
                textAlign = TextAlign.Center)
            OutlinedTextField(
                value = input,
                onValueChange = { v -> input = v.filter { it.isLetterOrDigit() }.take(3) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = androidx.compose.ui.text.input.ImeAction.Go),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onGo = { if (input.length == 3) onConfirm(input) }, onDone = { if (input.length == 3) onConfirm(input) }),
                textStyle = TextStyle(fontSize = 40.sp, fontFamily = FontFamily.Monospace, textAlign = TextAlign.Center,
                    color = c.primaryText, letterSpacing = 12.sp),
                isError = ui.confirmError,
                modifier = Modifier.width(260.dp),
            )
            if (ui.confirmError) Text(stringResource(R.string.lab_quiz_confirm_wrong), color = TechColors.LedRed, fontSize = 18.sp)
            ui.startError?.let { Text(labErrorText(it), color = TechColors.LedRed, fontSize = 18.sp, textAlign = TextAlign.Center) }
            LabBigButton(stringResource(R.string.lab_quiz_start), { onConfirm(input) }, enabled = input.length == 3 && !ui.starting,
                modifier = Modifier.fillMaxWidth(), height = 72.dp, color = TechColors.LedGreen.copy(alpha = 0.95f))
        }
    }
}

@Composable
private fun Questions(ui: QuizUi, vm: LabQuizViewModel) {
    val c = LocalAppColors.current
    val q = ui.drawn.getOrNull(ui.index) ?: return
    // (chữ gốc, nội dung) đã trộn; hiển thị theo vị trí A, B, C, D
    val options = ui.drawnOptions[q.id] ?: LabRules.parseOptions(q.options)
    var confirmSubmit by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Thanh điều hướng câu hỏi
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(ui.drawn) { i, qq ->
                val answered = ui.answers.containsKey(qq.id)
                val current = i == ui.index
                Box(
                    Modifier.size(56.dp).clip(CircleShape)
                        .background(if (current) TechColors.Blue else if (answered) TechColors.LedGreen.copy(alpha = 0.25f) else Color.Transparent)
                        .border(2.dp, if (current) TechColors.Blue else if (answered) TechColors.LedGreen else c.dividerColor, CircleShape)
                        .clickable { vm.goTo(i) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("${i + 1}", fontSize = 20.sp, fontWeight = FontWeight.Bold,
                        color = if (current) Color.White else c.primaryText)
                }
            }
        }

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(stringResource(R.string.lab_quiz_question_n, ui.index + 1, ui.drawn.size),
                fontSize = 18.sp, fontFamily = FontFamily.Monospace, color = TechColors.Blue, fontWeight = FontWeight.Bold)
            Text(q.questionText, fontSize = 26.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, color = c.primaryText)
            options.forEachIndexed { pos, (key, text) ->
                val label = ('A' + pos).toString()
                val sel = ui.answers[q.id] == key
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 72.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (sel) TechColors.Blue else c.cardSurface)
                        .border(2.dp, if (sel) TechColors.Blue else c.dividerColor, RoundedCornerShape(10.dp))
                        .clickable { vm.answer(q.id, key) }
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(52.dp).clip(CircleShape)
                            .background(if (sel) Color.White else TechColors.Blue.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, fontSize = 26.sp, fontWeight = FontWeight.Black, color = TechColors.Blue)
                    }
                    Spacer(Modifier.width(18.dp))
                    Text(text, fontSize = 22.sp, color = if (sel) Color.White else c.primaryText, modifier = Modifier.weight(1f))
                    if (sel) Icon(Icons.Filled.CheckCircle, null, tint = Color.White, modifier = Modifier.size(32.dp))
                }
            }
        }

        if (ui.submitError != null) {
            Text(labErrorText(ui.submitError!!), color = TechColors.LedRed, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
            LabBigButton(stringResource(R.string.lab_prev), { vm.goTo(ui.index - 1) }, enabled = ui.index > 0,
                icon = Icons.AutoMirrored.Filled.ArrowBack, outlined = true, modifier = Modifier.weight(1f))
            if (ui.index < ui.drawn.size - 1) {
                LabBigButton(stringResource(R.string.lab_next), { vm.goTo(ui.index + 1) },
                    icon = Icons.AutoMirrored.Filled.ArrowForward, modifier = Modifier.weight(1f))
            } else {
                LabBigButton(stringResource(R.string.lab_quiz_submit), { confirmSubmit = true }, enabled = !ui.submitting,
                    icon = Icons.Filled.Send, color = TechColors.LedGreen.copy(alpha = 0.95f), modifier = Modifier.weight(1f))
            }
        }
    }

    if (confirmSubmit) {
        val missing = ui.drawn.size - ui.answers.size
        LabConfirmDialog(
            title = stringResource(R.string.lab_quiz_submit),
            text = if (missing > 0) stringResource(R.string.lab_quiz_submit_missing, missing)
                   else stringResource(R.string.lab_quiz_submit_confirm),
            confirmText = stringResource(R.string.lab_quiz_submit),
            onConfirm = { confirmSubmit = false; vm.submit() },
            onDismiss = { confirmSubmit = false },
        )
    }
}

@Composable
private fun Result(ui: QuizUi, phase: String, onNext: () -> Unit) {
    val c = LocalAppColors.current
    val r = ui.result ?: return
    val passed = r.passed
    val color = if (phase == "post") TechColors.Blue else if (passed) TechColors.LedGreen else TechColors.LedRed
    val left = LabRules.attemptsLeft(ui.maxAttempts, r.attemptNo)
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Text(ui.student?.fullName ?: "", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = c.primaryText)
            Text(
                if (phase == "post") stringResource(R.string.lab_quiz_submitted)
                else stringResource(if (passed) R.string.lab_quiz_passed else R.string.lab_quiz_failed),
                fontSize = 48.sp, fontWeight = FontWeight.Black, color = color
            )
            Text("${"%.0f".format(r.scorePercent)}%", fontSize = 72.sp, fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace, color = color)
            if (phase == "pre") {
                Text(stringResource(R.string.lab_quiz_threshold, ui.session?.preQuizThreshold ?: 0),
                    fontSize = 18.sp, color = c.secondaryText)
            }
            Text(stringResource(R.string.lab_quiz_attempts_left, left), fontSize = 20.sp, color = c.secondaryText)
            if (phase == "pre" && !passed && left > 0) {
                Text(stringResource(R.string.lab_quiz_retry_hint), fontSize = 18.sp, color = TechColors.AmberText)
            }
            LabBigButton(stringResource(R.string.lab_quiz_next_student), onNext, height = 80.dp,
                modifier = Modifier.width(560.dp), fontSize = 22)
        }
    }
}
