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

/** 4 góc khung kiểu HUD. */
fun Modifier.hudCorners(color: Color, length: Dp = 22.dp, width: Dp = 3.dp): Modifier = drawBehind {
    val l = length.toPx(); val w = width.toPx()
    val r = size.width; val b = size.height
    drawLine(color, Offset(0f, 0f), Offset(l, 0f), w); drawLine(color, Offset(0f, 0f), Offset(0f, l), w)
    drawLine(color, Offset(r, 0f), Offset(r - l, 0f), w); drawLine(color, Offset(r, 0f), Offset(r, l), w)
    drawLine(color, Offset(0f, b), Offset(l, b), w); drawLine(color, Offset(0f, b), Offset(0f, b - l), w)
    drawLine(color, Offset(r, b), Offset(r - l, b), w); drawLine(color, Offset(r, b), Offset(r, b - l), w)
}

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

/** Vòng chia vạch như mặt đồng hồ đo (36 vạch, vạch chính mỗi 90°) + cung 270°. */
@Composable
fun TechGaugeRing(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val r = size.minDimension / 2f
        val c = center
        drawCircle(color.copy(alpha = 0.07f), radius = r * 0.80f, center = c)
        drawCircle(color.copy(alpha = 0.35f), radius = r * 0.80f, center = c, style = Stroke(width = 1.5.dp.toPx()))
        for (i in 0 until 36) {
            val major = i % 9 == 0
            val len = if (major) r * 0.14f else r * 0.07f
            rotate(i * 10f, c) {
                drawLine(
                    color.copy(alpha = if (major) 0.9f else 0.35f),
                    Offset(c.x, c.y - r),
                    Offset(c.x, c.y - r + len),
                    strokeWidth = if (major) 3.dp.toPx() else 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        val inset = r * 0.88f
        drawArc(
            color = color.copy(alpha = 0.55f),
            startAngle = 135f, sweepAngle = 270f, useCenter = false,
            topLeft = Offset(c.x - inset, c.y - inset),
            size = androidx.compose.ui.geometry.Size(inset * 2, inset * 2),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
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
fun TechBackButton(onBack: () -> Unit, size: Dp = 52.dp) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color.White.copy(alpha = 0.10f),
        border = BorderStroke(1.5.dp, TechColors.Cyan.copy(alpha = 0.8f))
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
 * Header gọn kiểu máy chẩn đoán: nền gradient xanh + lưới bản vẽ,
 * mã module (vd "M-01"), tiêu đề lớn, dòng phụ monospace, slot bên phải.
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
    val brush = remember { Brush.linearGradient(listOf(TechColors.Navy, TechColors.Blue, TechColors.BlueLight)) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(brush)
            .blueprintGrid()
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (onBack != null) TechBackButton(onBack)
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (code != null) {
                            Text(
                                code,
                                color = TechColors.Cyan,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                modifier = Modifier
                                    .border(1.dp, TechColors.Cyan.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            title.uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 26.sp,
                            letterSpacing = 1.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (subtitle != null) {
                        Text(
                            subtitle,
                            color = Color.White.copy(alpha = 0.72f),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 15.sp,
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
