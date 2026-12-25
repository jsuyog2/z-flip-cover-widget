package com.jsuyog.zflipcoverwidget.service

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

/**
 * Lightweight Device Admin receiver used strictly for optional double-tap screen lock.
 * Replaces AccessibilityService so UPI & Banking apps (PhonePe, GPay, Paytm, BHIM, etc.)
 * are never blocked or flagged by security checks.
 */
class CoverDeviceAdminReceiver : DeviceAdminReceiver() {
    companion object {
        fun componentName(context: Context): ComponentName =
            ComponentName(context, CoverDeviceAdminReceiver::class.java)

        fun isAdminActive(context: Context): Boolean {
            val dpm = context.getSystemService(DevicePolicyManager::class.java) ?: return false
            return dpm.isAdminActive(componentName(context))
        }

        fun requestLockScreen(context: Context): Boolean {
            val dpm = context.getSystemService(DevicePolicyManager::class.java) ?: return false
            return if (dpm.isAdminActive(componentName(context))) {
                runCatching {
                    dpm.lockNow()
                    true
                }.getOrDefault(false)
            } else {
                false
            }
        }

        fun buildEnableIntent(context: Context): Intent {
            return Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, componentName(context))
                putExtra(
                    DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    "Allows Z Flip Cover Widget to lock the screen on double-tap without requiring Accessibility permission (safe for UPI & banking apps)."
                )
            }
        }
    }
}
