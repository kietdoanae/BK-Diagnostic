package com.example.bkdiagnostic.kiosk

import android.app.Activity
import android.app.ActivityManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import com.example.bkdiagnostic.ActivityLogger
import java.security.MessageDigest
import java.security.SecureRandom

/** Băm PIN GV (thuần, unit-test được): SHA-256(salt + pin), lưu "saltHex:hashHex". */
object KioskPin {
    fun isValidFormat(pin: String) = pin.length in 4..8 && pin.all { it.isDigit() }

    fun hash(pin: String, salt: ByteArray = ByteArray(16).also { SecureRandom().nextBytes(it) }): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        md.update(pin.toByteArray(Charsets.UTF_8))
        return salt.toHex() + ":" + md.digest().toHex()
    }

    fun verify(pin: String, stored: String?): Boolean {
        if (stored.isNullOrBlank() || ':' !in stored) return false
        val salt = stored.substringBefore(':').hexToBytes() ?: return false
        return MessageDigest.isEqual(hash(pin, salt).toByteArray(), stored.toByteArray())
    }

    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }
    private fun String.hexToBytes(): ByteArray? = runCatching {
        ByteArray(length / 2) { i -> substring(i * 2, i * 2 + 2).toInt(16).toByte() }
    }.getOrNull()
}

/**
 * Chế độ trạm (kiosk) dựa trên Lock Task của Device Owner.
 *  - Chỉ hoạt động khi app là chủ thiết bị (provision bằng adb, xem [PROVISION_CMD]).
 *  - Bật: khoá app (startLockTask), đặt app làm Home mặc định, tắt thanh trạng thái.
 *  - "Thoát tạm thời": stopLockTask đến khi mở lại app (không đổi cài đặt).
 *  - Gỡ quyền chủ thiết bị: tắt kiosk rồi clearDeviceOwnerApp → tablet về bình thường, không cần reset.
 */
object KioskManager {

    private const val TAG = "Kiosk"
    private const val PREFS = "bk_kiosk"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_PIN = "pin_hash"
    const val HOME_ALIAS = "com.example.bkdiagnostic.kiosk.KioskHomeAlias"

    fun provisionCommand(context: Context) =
        "adb shell dpm set-device-owner ${context.packageName}/.kiosk.KioskAdminReceiver"

    /** Tạm thoát (không khoá lại khi onResume) cho đến khi tiến trình khởi động lại. */
    @Volatile private var suspended = false

    private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private fun dpm(c: Context) = c.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    private fun admin(c: Context) = KioskAdminReceiver.component(c)

    fun isDeviceOwner(c: Context): Boolean = runCatching { dpm(c).isDeviceOwnerApp(c.packageName) }.getOrDefault(false)
    fun isEnabled(c: Context): Boolean = prefs(c).getBoolean(KEY_ENABLED, false)

    fun hasPin(c: Context): Boolean = !prefs(c).getString(KEY_PIN, null).isNullOrBlank()
    fun setPin(c: Context, pin: String) { prefs(c).edit().putString(KEY_PIN, KioskPin.hash(pin)).apply() }
    fun checkPin(c: Context, pin: String): Boolean = KioskPin.verify(pin, prefs(c).getString(KEY_PIN, null))

    fun isInLockTask(c: Context): Boolean = runCatching {
        val am = c.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        am.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE
    }.getOrDefault(false)

    /** Gọi trong MainActivity.onResume. */
    fun onResume(activity: Activity) {
        if (suspended || !isEnabled(activity) || !isDeviceOwner(activity)) return
        if (isInLockTask(activity)) return
        runCatching {
            applyPolicies(activity, true)
            activity.startLockTask()
        }.onFailure { Log.e(TAG, "startLockTask failed: ${it.message}") }
    }

    /** Bật/tắt kiosk (đã kiểm PIN ở UI). */
    fun setEnabled(activity: Activity, enabled: Boolean) {
        prefs(activity).edit().putBoolean(KEY_ENABLED, enabled).apply()
        suspended = false
        ActivityLogger.event("system", if (enabled) "KIOSK_ENABLE" else "KIOSK_DISABLE",
            mapOf("device_owner" to isDeviceOwner(activity)))
        if (!isDeviceOwner(activity)) return
        if (enabled) {
            onResume(activity)
        } else {
            runCatching { if (isInLockTask(activity)) activity.stopLockTask() }
            applyPolicies(activity, false)
        }
    }

    /** Thoát khoá tạm thời (vd GV cần vào Cài đặt hệ thống). Mở lại app sẽ khoá lại. */
    fun exitTemporarily(activity: Activity) {
        suspended = true
        runCatching { if (isInLockTask(activity)) activity.stopLockTask() }
            .onFailure { Log.e(TAG, "stopLockTask failed: ${it.message}") }
        ActivityLogger.event("system", "KIOSK_EXIT_TEMP")
    }

    /** Gỡ quyền chủ thiết bị: tablet trở lại bình thường (không cần factory reset). */
    @Suppress("DEPRECATION")
    fun removeDeviceOwner(activity: Activity): Boolean {
        prefs(activity).edit().putBoolean(KEY_ENABLED, false).apply()
        if (!isDeviceOwner(activity)) return false
        runCatching { if (isInLockTask(activity)) activity.stopLockTask() }
        applyPolicies(activity, false)
        return runCatching {
            dpm(activity).clearDeviceOwnerApp(activity.packageName)
            ActivityLogger.event("system", "KIOSK_DEVICE_OWNER_REMOVED", level = ActivityLogger.Level.WARN)
            true
        }.getOrElse { Log.e(TAG, "clearDeviceOwnerApp failed: ${it.message}"); false }
    }

    private fun applyPolicies(c: Context, on: Boolean) {
        val dpm = dpm(c)
        val admin = admin(c)
        runCatching {
            dpm.setLockTaskPackages(admin, if (on) arrayOf(c.packageName) else emptyArray())
        }.onFailure { Log.w(TAG, "setLockTaskPackages: ${it.message}") }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching {
                // Chỉ cho menu nguồn (tắt máy/khởi động lại) — không Home/Recents/thông báo
                dpm.setLockTaskFeatures(admin,
                    if (on) DevicePolicyManager.LOCK_TASK_FEATURE_GLOBAL_ACTIONS
                    else DevicePolicyManager.LOCK_TASK_FEATURE_GLOBAL_ACTIONS or
                        DevicePolicyManager.LOCK_TASK_FEATURE_HOME or
                        DevicePolicyManager.LOCK_TASK_FEATURE_NOTIFICATIONS or
                        DevicePolicyManager.LOCK_TASK_FEATURE_SYSTEM_INFO or
                        DevicePolicyManager.LOCK_TASK_FEATURE_OVERVIEW)
            }.onFailure { Log.w(TAG, "setLockTaskFeatures: ${it.message}") }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching { dpm.setStatusBarDisabled(admin, on) }
                .onFailure { Log.w(TAG, "setStatusBarDisabled: ${it.message}") }
        }
        // App làm Home mặc định (alias HOME chỉ bật khi kiosk bật → máy thường không bị hỏi chọn launcher)
        val alias = ComponentName(c.packageName, HOME_ALIAS)
        runCatching {
            c.packageManager.setComponentEnabledSetting(
                alias,
                if (on) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
        }.onFailure { Log.w(TAG, "alias toggle: ${it.message}") }
        runCatching {
            if (on) {
                val filter = IntentFilter(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    addCategory(Intent.CATEGORY_DEFAULT)
                }
                dpm.addPersistentPreferredActivity(admin, filter, alias)
            } else {
                dpm.clearPackagePersistentPreferredActivities(admin, c.packageName)
            }
        }.onFailure { Log.w(TAG, "persistent preferred activity: ${it.message}") }
    }
}
