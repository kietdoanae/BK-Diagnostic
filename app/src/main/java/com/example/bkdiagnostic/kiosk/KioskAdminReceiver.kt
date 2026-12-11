package com.example.bkdiagnostic.kiosk

import android.app.admin.DeviceAdminReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Device admin cho chế độ trạm (kiosk). Chỉ có tác dụng khi được cấp quyền chủ thiết bị:
 *   adb shell dpm set-device-owner com.example.bkdiagnostic/.kiosk.KioskAdminReceiver
 * Gỡ: trong app → Cài đặt → Chế độ trạm → "Gỡ quyền chủ thiết bị".
 */
class KioskAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        Log.i(TAG, "Device admin enabled")
    }

    override fun onDisabled(context: Context, intent: Intent) {
        Log.i(TAG, "Device admin disabled")
    }

    override fun onLockTaskModeEntering(context: Context, intent: Intent, pkg: String) {
        Log.i(TAG, "Lock task entering: $pkg")
    }

    override fun onLockTaskModeExiting(context: Context, intent: Intent) {
        Log.i(TAG, "Lock task exiting")
    }

    companion object {
        private const val TAG = "KioskAdmin"
        fun component(context: Context) = ComponentName(context, KioskAdminReceiver::class.java)
    }
}
