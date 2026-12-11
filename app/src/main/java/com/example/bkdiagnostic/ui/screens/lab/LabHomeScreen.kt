package com.example.bkdiagnostic.ui.screens.lab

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bkdiagnostic.R
import com.example.bkdiagnostic.lab.ClassInfo
import com.example.bkdiagnostic.lab.LabHomeViewModel
import com.example.bkdiagnostic.lab.LabInfo
import com.example.bkdiagnostic.ui.components.TechColors
import com.example.bkdiagnostic.ui.components.TechHeader
import com.example.bkdiagnostic.ui.components.TechStatusChip
import com.example.bkdiagnostic.ui.components.hudCorners
import com.example.bkdiagnostic.ui.theme.LocalAppColors

/** Trang chủ trạm Lab: buổi học đang mở của các lớp GV thấy được (RLS). */
@Composable
fun LabHomeScreen(
    isTeacher: Boolean,
    onBack: () -> Unit,
    onOpenSession: (String) -> Unit,
) {
    val vm: LabHomeViewModel = viewModel()
    val ui by vm.ui.collectAsStateWithLifecycle()
    val c = LocalAppColors.current
    var showOpenDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.refresh() }

    Column(Modifier.fillMaxSize().background(c.screenBackground)) {
        TechHeader(
            title = stringResource(R.string.lab_home_title),
            subtitle = stringResource(R.string.lab_home_subtitle),
            code = "LAB",
            onBack = onBack,
            trailing = {
                TechStatusChip(stringResource(R.string.lab_chip_open), ui.sessions.size.toString(),
                    led = if (ui.sessions.isNotEmpty()) TechColors.LedGreen else TechColors.LockGrey, fontSize = 16)
                Spacer(Modifier.width(56.dp))
            }
        )

        when {
            !isTeacher -> LabCenterMessage(
                title = stringResource(R.string.lab_need_teacher_title),
                body = stringResource(R.string.lab_need_teacher_body),
            )
            ui.loading -> LabLoading()
            ui.sessions.isEmpty() -> LabCenterMessage(
                title = stringResource(R.string.lab_no_open_session),
                body = ui.error?.let { labErrorText(it) } ?: stringResource(R.string.lab_no_open_session_body),
            ) {
                LabBigButton(stringResource(R.string.lab_open_session), {
                    vm.loadPickers(); showOpenDialog = true
                }, icon = Icons.Filled.Add, color = TechColors.LedGreen.copy(alpha = 0.9f))
                LabBigButton(stringResource(R.string.lab_refresh), { vm.refresh() },
                    icon = Icons.Filled.Refresh, outlined = true)
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (ui.error != null) item {
                    Text(labErrorText(ui.error!!), color = TechColors.LedRed, fontSize = 18.sp)
                }
                items(ui.sessions, key = { it.id }) { s ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenSession(s.id) }
                            .hudCorners(TechColors.Blue),
                        shape = RoundedCornerShape(6.dp),
                        colors = CardDefaults.cardColors(containerColor = c.cardSurface),
                        border = BorderStroke(1.dp, c.dividerColor),
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(24.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Icon(Icons.Filled.Science, null, tint = TechColors.Blue, modifier = Modifier.size(48.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    listOfNotNull(s.labs?.code, s.labs?.title).joinToString(" · "),
                                    fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = c.primaryText
                                )
                                Text(
                                    stringResource(R.string.lab_class_label) + ": " +
                                        listOfNotNull(s.classes?.code, s.classes?.name).joinToString(" · "),
                                    fontSize = 18.sp, color = c.secondaryText
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                    if (s.preQuizOpen) LabTag(stringResource(R.string.lab_tag_pre_open), TechColors.LedGreen)
                                    if (s.postQuizOpen) LabTag(stringResource(R.string.lab_tag_post_open), TechColors.Violet)
                                    s.openedAt?.let { LabTag(localTime(it), TechColors.LockGrey) }
                                }
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = TechColors.Blue, modifier = Modifier.size(40.dp))
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        LabBigButton(stringResource(R.string.lab_open_session), {
                            vm.loadPickers(); showOpenDialog = true
                        }, icon = Icons.Filled.Add, outlined = true)
                        LabBigButton(stringResource(R.string.lab_refresh), { vm.refresh() },
                            icon = Icons.Filled.Refresh, outlined = true)
                    }
                }
            }
        }
    }

    if (showOpenDialog) {
        OpenSessionDialog(
            classes = ui.classes,
            labs = ui.labs,
            loading = ui.pickersLoading || ui.opening,
            error = ui.error?.let { labErrorText(it) },
            onDismiss = { showOpenDialog = false; vm.clearError() },
            onOpen = { cls, lab ->
                vm.openSession(cls.id, lab) { sid -> showOpenDialog = false; onOpenSession(sid) }
            }
        )
    }
}

@Composable
private fun OpenSessionDialog(
    classes: List<ClassInfo>,
    labs: List<LabInfo>,
    loading: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onOpen: (ClassInfo, LabInfo) -> Unit,
) {
    val c = LocalAppColors.current
    var cls by remember { mutableStateOf<ClassInfo?>(null) }
    var lab by remember { mutableStateOf<LabInfo?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.cardSurface,
        title = { Text(stringResource(R.string.lab_open_session), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = c.primaryText) },
        text = {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.heightIn(max = 460.dp)) {
                PickList(stringResource(R.string.lab_pick_class), classes, cls, { "${it.code} · ${it.name}" }, { cls = it }, Modifier.weight(1f))
                PickList(stringResource(R.string.lab_pick_lab), labs, lab, { "${it.code} · ${it.title}" }, { lab = it }, Modifier.weight(1f))
            }
            if (error != null) {
                Box(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text(error, color = TechColors.LedRed, fontSize = 16.sp)
                }
            }
        },
        confirmButton = {
            LabBigButton(
                stringResource(R.string.lab_open_session_confirm),
                { val a = cls; val b = lab; if (a != null && b != null) onOpen(a, b) },
                enabled = cls != null && lab != null && !loading,
                height = 56.dp, fontSize = 18,
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 56.dp)) {
                Text(stringResource(R.string.lab_cancel), fontSize = 18.sp)
            }
        }
    )
}

@Composable
private fun <T> PickList(
    title: String,
    items: List<T>,
    selected: T?,
    label: (T) -> String,
    onPick: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalAppColors.current
    Column(modifier) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.primaryText, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.size(8.dp))
        if (items.isEmpty()) {
            Text(stringResource(R.string.lab_empty_list), fontSize = 16.sp, color = c.secondaryText)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items) { it ->
                val sel = it == selected
                Text(
                    label(it),
                    fontSize = 18.sp,
                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                    color = if (sel) Color.White else c.primaryText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (sel) TechColors.Blue else Color.Transparent)
                        .border(1.dp, if (sel) TechColors.Blue else c.dividerColor, RoundedCornerShape(6.dp))
                        .clickable { onPick(it) }
                        .heightIn(min = 56.dp)
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                )
            }
        }
    }
}


/** "2026-12-11T09:18:00.123+00:00" (UTC) → "2026-12-11 16:18" theo múi giờ máy. */
private fun localTime(iso: String): String = try {
    val base = iso.take(19)
    val inFmt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US).apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
    val outFmt = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
    outFmt.format(inFmt.parse(base)!!)
} catch (_: Exception) { iso.take(16).replace('T', ' ') }
