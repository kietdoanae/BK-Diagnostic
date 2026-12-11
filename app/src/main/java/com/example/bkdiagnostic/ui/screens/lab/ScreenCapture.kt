package com.example.bkdiagnostic.ui.screens.lab

import android.app.Activity
import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import androidx.core.view.drawToBitmap
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/** Chụp cửa sổ app: PixelCopy (API 26+), dự phòng View.drawToBitmap. */
object ScreenCapture {

    suspend fun capture(activity: Activity): Bitmap? {
        val decor = activity.window?.decorView ?: return null
        if (decor.width <= 0 || decor.height <= 0) return null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val viaPixelCopy = suspendCancellableCoroutine<Bitmap?> { cont ->
                val bmp = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
                try {
                    PixelCopy.request(activity.window, bmp, { result ->
                        if (cont.isActive) cont.resume(if (result == PixelCopy.SUCCESS) bmp else null)
                    }, Handler(Looper.getMainLooper()))
                } catch (e: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
            if (viaPixelCopy != null) return viaPixelCopy
        }
        return runCatching { decor.drawToBitmap() }.getOrNull()
    }
}
