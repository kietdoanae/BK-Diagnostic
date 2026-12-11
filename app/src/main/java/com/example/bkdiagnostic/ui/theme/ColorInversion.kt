package com.example.bkdiagnostic.ui.theme

import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.platform.LocalContext

// ─────────────────────────────────────────────────────────────────────────────
//  Bù "Đảo màu" (Color Inversion) của Android cho ẢNH.
//
//  Khi người dùng bật Color Inversion (nút trợ năng ◑), hệ thống đảo màu toàn
//  màn hình → giao diện thành nền tối (đẹp) nhưng logo hãng / ảnh xe cũng bị
//  đảo theo. Ma trận đảo của Android (ColorDisplayService.MATRIX_INVERT_COLOR)
//  là phép đảo độ sáng giữ nguyên sắc độ và là phép "tự nghịch đảo" (M∘M = I),
//  nên áp đúng ma trận đó lên ảnh trước khi hệ thống đảo → ảnh hiện màu gốc.
// ─────────────────────────────────────────────────────────────────────────────

private const val KEY_INVERSION = "accessibility_display_inversion_enabled"

/** true khi Color Inversion của hệ thống đang bật. */
val LocalSystemColorInversion = staticCompositionLocalOf { false }

private val InvertCompensation: ColorFilter = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            0.402f, -1.174f, -0.228f, 0f, 255f,
            -0.598f, -0.174f, -0.228f, 0f, 255f,
            -0.599f, -1.175f, 0.772f, 0f, 255f,
            0f, 0f, 0f, 1f, 0f
        )
    )
)

/** ColorFilter cho Image/AsyncImage (ảnh màu, logo): null nếu không cần bù. */
@Composable
fun imageColorFilter(): ColorFilter? =
    if (LocalSystemColorInversion.current) InvertCompensation else null

/** Theo dõi cài đặt Color Inversion, cập nhật ngay khi người dùng bấm nút ◑. */
@Composable
fun rememberSystemColorInversion(): Boolean {
    val context = LocalContext.current
    val resolver = context.contentResolver
    fun read(): Boolean =
        runCatching { Settings.Secure.getInt(resolver, KEY_INVERSION, 0) == 1 }.getOrDefault(false)

    var enabled by remember { mutableStateOf(read()) }
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean, uri: Uri?) { enabled = read() }
        }
        runCatching {
            resolver.registerContentObserver(Settings.Secure.getUriFor(KEY_INVERSION), false, observer)
        }
        enabled = read()
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return enabled
}
