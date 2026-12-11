package com.example.bkdiagnostic.ui.screens.lab

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bkdiagnostic.R
import com.example.bkdiagnostic.lab.LabErrorCode
import com.example.bkdiagnostic.ui.components.TechColors
import com.example.bkdiagnostic.ui.theme.LocalAppColors

// ─────────────────────────────────────────────────────────────────────────────
//  Thành phần UI dùng chung cho trạm Lab v3 (chữ lớn, nút ≥ 56dp — tablet 2000×1200)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun LabBigButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = TechColors.Blue,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    height: Dp = 64.dp,
    outlined: Boolean = false,
    fontSize: Int = 20,
) {
    val content: @Composable () -> Unit = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, null, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
            }
            Text(text, fontSize = fontSize.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
    if (outlined) {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier.heightIn(min = height),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(2.dp, if (enabled) color else TechColors.LockGrey),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = color),
        ) { content() }
    } else {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier.heightIn(min = height),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = color, contentColor = Color.White,
                disabledContainerColor = TechColors.LockGrey.copy(alpha = 0.35f),
                disabledContentColor = Color.White.copy(alpha = 0.8f),
            ),
        ) { content() }
    }
}

@Composable
fun LabCenterMessage(
    title: String,
    body: String? = null,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {},
) {
    val c = LocalAppColors.current
    Box(modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(title, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = c.primaryText, textAlign = TextAlign.Center)
            if (body != null) Text(body, fontSize = 18.sp, color = c.secondaryText, textAlign = TextAlign.Center)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) { actions() }
        }
    }
}

@Composable
fun LabLoading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.size(64.dp), color = TechColors.Blue)
    }
}

@Composable
fun labErrorText(code: LabErrorCode): String = stringResource(
    when (code) {
        LabErrorCode.NO_ATTEMPTS_LEFT -> R.string.lab_err_no_attempts
        LabErrorCode.QUIZ_NOT_OPEN -> R.string.lab_err_quiz_not_open
        LabErrorCode.NO_PRE_QUESTIONS -> R.string.lab_err_no_pre_questions
        LabErrorCode.NO_POST_QUESTIONS -> R.string.lab_err_no_post_questions
        LabErrorCode.SESSION_CLOSED -> R.string.lab_err_session_closed
        LabErrorCode.NOT_ALLOWED -> R.string.lab_err_not_allowed
        LabErrorCode.STUDENT_NOT_IN_CLASS -> R.string.lab_err_student_not_in_class
        LabErrorCode.CLASS_ALREADY_OPEN -> R.string.lab_err_class_already_open
        LabErrorCode.NETWORK -> R.string.lab_err_network
        LabErrorCode.UNKNOWN -> R.string.lab_err_unknown
    }
)

@Composable
fun LabConfirmDialog(
    title: String,
    text: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    danger: Boolean = false,
) {
    val c = LocalAppColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.cardSurface,
        title = { Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = c.primaryText) },
        text = { Text(text, fontSize = 18.sp, color = c.secondaryText) },
        confirmButton = {
            TextButton(onClick = onConfirm, modifier = Modifier.heightIn(min = 56.dp)) {
                Text(confirmText, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                    color = if (danger) TechColors.LedRed else TechColors.Blue)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 56.dp)) {
                Text(stringResource(R.string.lab_cancel), fontSize = 18.sp, color = c.secondaryText)
            }
        }
    )
}

/** Chip trạng thái nhỏ có màu (monospace). */
@Composable
fun LabTag(text: String, color: Color, modifier: Modifier = Modifier) {
    androidx.compose.material3.Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = color.copy(alpha = 0.15f),
        border = BorderStroke(1.dp, color),
    ) {
        Text(
            text, color = color, fontSize = 15.sp, fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

fun Context.findActivity(): Activity? {
    var c: Context? = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}
