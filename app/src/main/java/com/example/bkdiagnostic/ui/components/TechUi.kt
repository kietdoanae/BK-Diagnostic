package com.example.bkdiagnostic.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bkdiagnostic.R
import com.example.bkdiagnostic.ui.theme.imageColorFilter

// ─────────────────────────────────────────────────────────────────────────────
//  Bộ thành phần giao diện "tech / mechanic" dùng chung:
//  Dashboard, Diagnostic Hub, Raw Monitor, Active Test.
// ─────────────────────────────────────────────────────────────────────────────

object TechColors {
    val Navy      = Color(0xFF0A1E6E)
    val Blue      = Color(0xFF1565C0)
    val BlueLight = Color(0xFF1E88E5)
    val Cyan      = Color(0xFF00B0FF)
    val LedGreen  = Color(0xFF00C853)
    val LedRed    = Color(0xFFFF5252)
    val LedAmber  = Color(0xFFFFB300)
    /** Cam đậm cho chữ cảnh báo trên nền sáng (LedAmber chỉ dùng cho đèn/viền). */
    val AmberText = Color(0xFFB26A00)
    val LockGrey  = Color(0xFF78909C)
    val Violet    = Color(0xFF7C3AED)
}

/** Lưới mờ kiểu bản vẽ kỹ thuật + vạch sáng cyan ở đáy. */
fun Modifier.blueprintGrid(
    step: Dp = 28.dp,
    lineAlpha: Float = 0.06f,
    underline: Boolean = true,
): Modifier = drawBehind {
    val s = step.toPx()
    val line = Color.White.copy(alpha = lineAlpha)
    var x = 0f
    while (x < size.width) { drawLine(line, Offset(x, 0f), Offset(x, size.height), 1f); x += s }
    var y = 0f
    while (y < size.height) { drawLine(line, Offset(0f, y), Offset(size.width, y), 1f); y += s }
    if (underline) {
        drawLine(
            TechColors.Cyan.copy(alpha = 0.7f),
            Offset(0f, size.height - 1.5f), Offset(size.width * 0.35f, size.height - 1.5f), 3f
        )
    }
}

/**
 * 4 góc khung kiểu HUD — đã tắt theo góp ý 14/12/2026 (bỏ 4 góc xanh trên các nút/thẻ).
 * Giữ hàm để không phải sửa các nơi gọi.
 */
@Suppress("UNUSED_PARAMETER")
fun Modifier.hudCorners(color: Color, length: Dp = 22.dp, width: Dp = 3.dp): Modifier = this

/** Áp ColorFilter lên toàn bộ nội dung (vẽ qua 1 layer). null → không làm gì. */
fun Modifier.colorFiltered(filter: ColorFilter?): Modifier =
    if (filter == null) this else drawWithContent {
        val paint = Paint().apply { colorFilter = filter }
        drawIntoCanvas { canvas ->
            canvas.saveLayer(Rect(Offset.Zero, size), paint)
            drawContent()
            canvas.restore()
        }
    }

/**
 * Giữ nguyên màu thiết kế cho cả vùng khi Android bật "Đảo màu":
 * dùng cho màn hình tối / màn hình ảnh (Active Test, Raw Monitor).
 */
@Composable
fun Modifier.keepColorsUnderInversion(): Modifier = colorFiltered(imageColorFilter())

/** Nền tròn nhạt sau icon (bản tối giản, bỏ vạch chia trang trí). */
@Composable
fun TechGaugeRing(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        drawCircle(color.copy(alpha = 0.10f), radius = size.minDimension / 2f * 0.80f, center = center)
    }
}

/** Ô trạng thái kiểu máy đo: [LED] NHÃN  GIÁ TRỊ */
@Composable
fun TechStatusChip(
    label: String,
    value: String,
    led: Color? = null,
    valueColor: Color = Color.White,
    fontSize: Int = 14,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color.Black.copy(alpha = 0.22f))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (led != null) Box(Modifier.size(10.dp).clip(CircleShape).background(led))
        Text(label, color = Color.White.copy(alpha = 0.6f), fontSize = fontSize.sp, fontFamily = FontFamily.Monospace)
        Text(value, color = valueColor, fontSize = fontSize.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    }
}

/** Nút back vuông viền cyan. */
@Composable
fun TechBackButton(onBack: () -> Unit, size: Dp = 48.dp) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color.Transparent
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(size)) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

/**
 * Header tối giản: nền xanh đặc, nút back, tiêu đề, dòng phụ ngắn, slot bên phải.
 * Tham số code giữ lại để không phải sửa nơi gọi, không còn hiển thị.
 */
@Composable
fun TechHeader(
    title: String,
    subtitle: String? = null,
    code: String? = null,
    onBack: (() -> Unit)? = null,
    bottomContent: (@Composable RowScope.() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(TechColors.Blue)
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (onBack != null) TechBackButton(onBack)
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            title,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 22.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (subtitle != null) {
                        Text(
                            subtitle,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (trailing != null) trailing()
            }
            if (bottomContent != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    content = bottomContent
                )
            }
        }
    }
}

/**
 * Trạng thái VCI + nút Connect/Disconnect, dùng chung cho header Raw Monitor, Active Test, Hub.
 * Khi chưa kết nối, bấm vào cả ô cũng là Connect.
 */
@Composable
fun VciConnectChip(
    state: com.example.bkdiagnostic.communication.UsbSerialManager.ConnectionState,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
) {
    val connected = state is com.example.bkdiagnostic.communication.UsbSerialManager.ConnectionState.Connected
    val busy = state is com.example.bkdiagnostic.communication.UsbSerialManager.ConnectionState.Searching ||
        state is com.example.bkdiagnostic.communication.UsbSerialManager.ConnectionState.AwaitingPermission
    val error = state is com.example.bkdiagnostic.communication.UsbSerialManager.ConnectionState.Error
    val led = when {
        connected -> TechColors.LedGreen
        busy -> TechColors.LedAmber
        error -> TechColors.LedRed
        else -> TechColors.LockGrey
    }
    val status = when {
        connected -> "Online"
        busy -> "Connecting…"
        error -> "Error"
        else -> "Offline"
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color.Black.copy(alpha = 0.18f))
            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(led))
        Text("VCI $status", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        if (!busy) {
            Surface(
                onClick = if (connected) onDisconnect else onConnect,
                shape = RoundedCornerShape(4.dp),
                color = if (connected) Color.White.copy(alpha = 0.15f) else Color.White
            ) {
                Text(
                    if (connected) "Disconnect" else "Connect",
                    color = if (connected) Color.White else TechColors.Blue,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}
