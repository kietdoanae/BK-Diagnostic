package com.example.bkdiagnostic.ui.screens.lab

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bkdiagnostic.R
import com.example.bkdiagnostic.lab.EvidenceItem
import com.example.bkdiagnostic.lab.EvidenceType
import com.example.bkdiagnostic.lab.LabQuestion
import com.example.bkdiagnostic.lab.LabRepository
import com.example.bkdiagnostic.lab.LabStation
import com.example.bkdiagnostic.ui.components.TechColors
import com.example.bkdiagnostic.ui.components.TechHeader
import com.example.bkdiagnostic.ui.theme.LocalAppColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.contentOrNull

/** Báo cáo nhóm (1 lần / nhóm) sau bước cuối: tự luận + chọn ảnh chụp trong lượt. */
@Composable
fun LabReportScreen(
    onBackToTools: () -> Unit,
    onDone: (sessionId: String) -> Unit,
) {
    val st by LabStation.active.collectAsStateWithLifecycle()
    val c = LocalAppColors.current
    val run = st
    var doneSession by remember { mutableStateOf<String?>(null) }

    if (run == null) {
        Column(Modifier.fillMaxSize().background(c.screenBackground)) {
            TechHeader(title = stringResource(R.string.lab_report_title), code = "RPT", onBack = onBackToTools)
            LabCenterMessage(
                if (doneSession != null) stringResource(R.string.lab_report_saved) else stringResource(R.string.lab_report_no_run)
            ) {
                doneSession?.let { sid -> LabBigButton(stringResource(R.string.lab_back_to_session), { onDone(sid) }) }
            }
        }
        return
    }

    var questions by remember { mutableStateOf<List<LabQuestion>?>(null) }
    var loadError by remember { mutableStateOf(false) }
    val answers = remember { mutableStateMapOf<String, String>() }
    var confirmFinish by remember { mutableStateOf(false) }

    LaunchedEffect(run.lab.id) {
        // điền lại câu trả lời đã lưu (nếu có)
        run.run.reportAnswers.forEach { (k, v) -> (v as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull?.let { answers[k] = it } }
        runCatching { withContext(Dispatchers.IO) { LabRepository.questions(run.lab.id, "report") } }
            .onSuccess { questions = it }
            .onFailure { loadError = true; questions = emptyList() }
    }

    val screenshots = run.evidence.filter { it.type == EvidenceType.SCREENSHOT && it.storagePath != null }

    Column(Modifier.fillMaxSize().background(c.screenBackground)) {
        TechHeader(
            title = stringResource(R.string.lab_report_title) + " · " + stringResource(R.string.lab_group_n, run.run.groupNo),
            subtitle = listOfNotNull(run.lab.code, run.lab.title, run.classLabel).joinToString(" · "),
            code = "RPT",
            onBack = onBackToTools,
            trailing = { Spacer(Modifier.width(56.dp)) }
        )
        val qs = questions
        if (qs == null) { LabLoading(); return@Column }

        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (loadError) item {
                Text(stringResource(R.string.lab_report_load_error), color = TechColors.AmberText, fontSize = 18.sp)
            }
            if (qs.isEmpty() && !loadError) item {
                Text(stringResource(R.string.lab_report_no_questions), color = c.secondaryText, fontSize = 20.sp)
            }
            itemsIndexed(qs, key = { _, q -> q.id }) { i, q ->
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = c.cardSurface),
                    border = BorderStroke(1.dp, c.dividerColor),
                ) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.lab_quiz_question_n, i + 1, qs.size), color = TechColors.Blue,
                            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(q.questionText, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.primaryText, lineHeight = 30.sp)
                        if (q.questionType == "image_upload") {
                            ImagePicker(screenshots, answers[q.id]) { answers[q.id] = it }
                            Text(stringResource(R.string.lab_report_image_hint), fontSize = 15.sp, color = c.secondaryText)
                        } else {
                            OutlinedTextField(
                                value = answers[q.id] ?: "",
                                onValueChange = { answers[q.id] = it },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp),
                                textStyle = TextStyle(fontSize = 20.sp, color = c.primaryText),
                                placeholder = { Text(stringResource(R.string.lab_report_answer_placeholder), fontSize = 18.sp) },
                            )
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            LabBigButton(stringResource(R.string.lab_report_back_tools), onBackToTools, outlined = true)
            Spacer(Modifier.weight(1f))
            val answered = qs.count { !answers[it.id].isNullOrBlank() }
            Text(stringResource(R.string.lab_report_answered, answered, qs.size), fontSize = 18.sp,
                fontFamily = FontFamily.Monospace, color = c.primaryText)
            LabBigButton(stringResource(R.string.lab_report_finish), { confirmFinish = true },
                icon = Icons.Filled.CheckCircle, color = TechColors.LedGreen.copy(alpha = 0.95f),
                height = 72.dp, modifier = Modifier.width(380.dp))
        }
    }

    if (confirmFinish) {
        val missing = (questions ?: emptyList()).count { answers[it.id].isNullOrBlank() }
        LabConfirmDialog(
            title = stringResource(R.string.lab_report_finish),
            text = if (missing > 0) stringResource(R.string.lab_report_finish_missing, missing)
                   else stringResource(R.string.lab_report_finish_confirm),
            confirmText = stringResource(R.string.lab_report_finish),
            onConfirm = {
                confirmFinish = false
                val sid = run.session.id
                LabStation.finishWithReport(answers.filterValues { it.isNotBlank() }.toMap())
                doneSession = sid
                onDone(sid)
            },
            onDismiss = { confirmFinish = false },
        )
    }
}

@Composable
private fun ImagePicker(shots: List<EvidenceItem>, selected: String?, onPick: (String) -> Unit) {
    val c = LocalAppColors.current
    if (shots.isEmpty()) {
        Text(stringResource(R.string.lab_report_no_screenshots), fontSize = 17.sp, color = TechColors.AmberText)
        return
    }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(shots, key = { it.clientId }) { shot ->
            val sel = shot.storagePath == selected
            Box(
                Modifier.size(width = 240.dp, height = 150.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(c.cardSurface)
                    .border(if (sel) 4.dp else 1.dp, if (sel) TechColors.LedGreen else c.dividerColor, RoundedCornerShape(8.dp))
                    .clickable { shot.storagePath?.let(onPick) },
                contentAlignment = Alignment.Center
            ) {
                val bmp = rememberThumbnail(shot.localPath)
                if (bmp != null) {
                    Image(bmp, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Image, null, tint = c.secondaryText, modifier = Modifier.size(40.dp))
                        Text(shot.storagePath?.substringAfterLast('/') ?: "", fontSize = 12.sp, color = c.secondaryText)
                    }
                }
                if (sel) Icon(Icons.Filled.CheckCircle, null, tint = TechColors.LedGreen,
                    modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(36.dp))
            }
        }
    }
}

@Composable
private fun rememberThumbnail(path: String?): ImageBitmap? {
    val state = produceState<ImageBitmap?>(initialValue = null, path) {
        value = if (path == null) null else withContext(Dispatchers.IO) {
            runCatching {
                val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                BitmapFactory.decodeFile(path, opts)?.asImageBitmap()
            }.getOrNull()
        }
    }
    return state.value
}
