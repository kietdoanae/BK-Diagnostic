package com.example.bkdiagnostic.ui.screens.lab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bkdiagnostic.R
import com.example.bkdiagnostic.kiosk.KioskManager
import com.example.bkdiagnostic.kiosk.KioskPin
import com.example.bkdiagnostic.ui.components.TechColors
import com.example.bkdiagnostic.ui.theme.LocalAppColors

private enum class PinPurpose { ENABLE, DISABLE, EXIT_TEMP, REMOVE_OWNER }

/** Mục "Chế độ trạm (Kiosk)" trong Cài đặt — chỉ hiện cho GV / admin. */
@Composable
fun KioskSettingsSection() {
    val context = LocalContext.current
    val activity = context.findActivity()
    val c = LocalAppColors.current
    var refresh by remember { mutableIntStateOf(0) }
    val isOwner = remember(refresh) { KioskManager.isDeviceOwner(context) }
    val enabled = remember(refresh) { KioskManager.isEnabled(context) }
    val locked = remember(refresh) { KioskManager.isInLockTask(context) }
    var pinFor by remember { mutableStateOf<PinPurpose?>(null) }
    var confirmRemove by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf<String?>(null) }

    Text(
        stringResource(R.string.kiosk_section_title).uppercase(),
        fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = c.sectionLabelColor,
        letterSpacing = 1.sp, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
    )
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = c.cardSurface),
        border = BorderStroke(1.dp, c.dividerColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.kiosk_device_owner), fontSize = 16.sp, color = c.primaryText, modifier = Modifier.weight(1f))
                LabTag(
                    stringResource(if (isOwner) R.string.kiosk_owner_yes else R.string.kiosk_owner_no),
                    if (isOwner) TechColors.LedGreen else TechColors.LockGrey
                )
            }
            if (!isOwner) {
                Text(stringResource(R.string.kiosk_provision_hint), fontSize = 14.sp, color = c.secondaryText)
                SelectionContainer {
                    Text(KioskManager.provisionCommand(context), fontSize = 14.sp, fontFamily = FontFamily.Monospace,
                        color = c.primaryText)
                }
                Text(stringResource(R.string.kiosk_provision_note), fontSize = 13.sp, color = c.secondaryText)
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 56.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.kiosk_toggle), fontSize = 16.sp, color = c.primaryText)
                    Text(
                        stringResource(if (locked) R.string.kiosk_state_locked else R.string.kiosk_state_unlocked),
                        fontSize = 13.sp, color = c.secondaryText
                    )
                }
                Switch(
                    checked = enabled,
                    enabled = isOwner || enabled,
                    onCheckedChange = { on -> pinFor = if (on) PinPurpose.ENABLE else PinPurpose.DISABLE }
                )
            }
            if (isOwner && enabled) {
                TextButton(onClick = { pinFor = PinPurpose.EXIT_TEMP }, modifier = Modifier.heightIn(min = 56.dp)) {
                    Text(stringResource(R.string.kiosk_exit_temp), fontSize = 16.sp, color = TechColors.Blue)
                }
            }
            if (isOwner) {
                TextButton(onClick = { confirmRemove = true }, modifier = Modifier.heightIn(min = 56.dp)) {
                    Text(stringResource(R.string.kiosk_remove_owner), fontSize = 16.sp, color = TechColors.LedRed,
                        fontWeight = FontWeight.Bold)
                }
            }
            info?.let { Text(it, fontSize = 14.sp, color = TechColors.Blue) }
        }
    }

    if (confirmRemove) {
        LabConfirmDialog(
            title = stringResource(R.string.kiosk_remove_owner),
            text = stringResource(R.string.kiosk_remove_owner_confirm),
            confirmText = stringResource(R.string.kiosk_remove_owner_btn),
            danger = true,
            onConfirm = { confirmRemove = false; pinFor = PinPurpose.REMOVE_OWNER },
            onDismiss = { confirmRemove = false },
        )
    }

    pinFor?.let { purpose ->
        val creating = !KioskManager.hasPin(context)
        PinDialog(
            creating = creating,
            onDismiss = { pinFor = null },
            onPin = { pin ->
                if (creating) KioskManager.setPin(context, pin)
                if (!creating && !KioskManager.checkPin(context, pin)) return@PinDialog false
                pinFor = null
                if (activity != null) when (purpose) {
                    PinPurpose.ENABLE -> KioskManager.setEnabled(activity, true)
                    PinPurpose.DISABLE -> KioskManager.setEnabled(activity, false)
                    PinPurpose.EXIT_TEMP -> KioskManager.exitTemporarily(activity)
                    PinPurpose.REMOVE_OWNER -> {
                        val ok = KioskManager.removeDeviceOwner(activity)
                        info = context.getString(if (ok) R.string.kiosk_removed else R.string.kiosk_remove_failed)
                    }
                }
                refresh++
                true
            }
        )
    }
}

@Composable
private fun PinDialog(creating: Boolean, onDismiss: () -> Unit, onPin: (String) -> Boolean) {
    val c = LocalAppColors.current
    var pin by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val strWrong = stringResource(R.string.kiosk_pin_wrong)
    val strMismatch = stringResource(R.string.kiosk_pin_mismatch)
    val strFormat = stringResource(R.string.kiosk_pin_format)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.cardSurface,
        title = {
            Text(stringResource(if (creating) R.string.kiosk_pin_create else R.string.kiosk_pin_enter),
                fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.primaryText)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = pin, onValueChange = { pin = it.filter(Char::isDigit).take(8); error = null },
                    label = { Text(stringResource(R.string.kiosk_pin_label)) },
                    singleLine = true, visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                )
                if (creating) {
                    OutlinedTextField(
                        value = pin2, onValueChange = { pin2 = it.filter(Char::isDigit).take(8); error = null },
                        label = { Text(stringResource(R.string.kiosk_pin_repeat)) },
                        singleLine = true, visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    )
                }
                error?.let { Text(it, color = TechColors.LedRed, fontSize = 14.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                when {
                    !KioskPin.isValidFormat(pin) -> error = strFormat
                    creating && pin != pin2 -> error = strMismatch
                    !onPin(pin) -> error = strWrong
                }
            }, modifier = Modifier.heightIn(min = 56.dp)) {
                Text(stringResource(R.string.lab_ok), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 56.dp)) {
                Text(stringResource(R.string.lab_cancel), fontSize = 18.sp)
            }
        }
    )
}
