package com.jsuyog.zflipcoverwidget.service

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.view.WindowManager
import android.widget.Toast

/**
 * Locks the screen by letting Android trigger its natural screen-off timeout
 * (temporarily lowered to 1 second via WRITE_SETTINGS) instead of calling
 * DevicePolicyManager.lockNow().
 *
 * Why this matters:
 * - DevicePolicyManager.lockNow() forces PIN/pattern and DISABLES fingerprint unlock.
 * - AccessibilityService preserves fingerprint, but blocks UPI & banking apps.
 * - Natural screen timeout with WRITE_SETTINGS keeps BOTH fingerprint unlock AND
 *   UPI/banking apps working cleanly.
 */
class FingerprintSafeLockActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private var receiverRegistered = false
    private var cleanedUp = false

    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                restoreAndFinish()
            }
        }
    }

    private val safetyTimeoutRunnable = Runnable {
        restoreAndFinish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!canWriteSettings(this)) {
            Toast.makeText(
                this,
                "Enable 'Modify system settings' in app Settings for fingerprint-safe lock",
                Toast.LENGTH_LONG
            ).show()
            finish()
            return
        }

        // Pure black, minimum brightness, and explicitly NO FLAG_KEEP_SCREEN_ON
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
        window.attributes = window.attributes.apply {
            screenBrightness = 0.0f
        }

        val blackView = View(this).apply {
            setBackgroundColor(Color.BLACK)
            // Tap anywhere during the brief dim to cancel without locking
            setOnClickListener { restoreAndFinish() }
        }
        setContentView(blackView)

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        // Only save original timeout if not already saved from an interrupted lock
        if (!prefs.contains(KEY_SAVED_TIMEOUT)) {
            val currentTimeout = runCatching {
                Settings.System.getInt(contentResolver, Settings.System.SCREEN_OFF_TIMEOUT)
            }.getOrDefault(30_000)
            prefs.edit().putInt(KEY_SAVED_TIMEOUT, currentTimeout).commit()
        }

        runCatching {
            Settings.System.putInt(contentResolver, Settings.System.SCREEN_OFF_TIMEOUT, SOFT_LOCK_TIMEOUT_MS)
        }

        val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        runCatching {
            registerReceiver(screenOffReceiver, filter)
            receiverRegistered = true
        }

        // Always restore the user's timeout even if ACTION_SCREEN_OFF is delayed
        handler.postDelayed(safetyTimeoutRunnable, SAFETY_RESTORE_MS)
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        restoreAndFinish()
    }

    override fun onDestroy() {
        cleanup()
        super.onDestroy()
    }

    private fun restoreAndFinish() {
        cleanup()
        if (!isFinishing) {
            finish()
            overridePendingTransition(0, 0)
        }
    }

    private fun cleanup() {
        if (cleanedUp) return
        cleanedUp = true
        handler.removeCallbacks(safetyTimeoutRunnable)
        if (receiverRegistered) {
            runCatching { unregisterReceiver(screenOffReceiver) }
            receiverRegistered = false
        }
        restoreTimeoutIfNeeded(this)
    }

    companion object {
        private const val PREFS_NAME = "soft_lock_prefs"
        private const val KEY_SAVED_TIMEOUT = "saved_timeout_ms"
        private const val SOFT_LOCK_TIMEOUT_MS = 1_000
        private const val SAFETY_RESTORE_MS = 6_000L

        fun canWriteSettings(context: Context): Boolean =
            runCatching { Settings.System.canWrite(context) }.getOrDefault(false)

        fun buildSettingsIntent(context: Context): Intent =
            Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

        fun restoreTimeoutIfNeeded(context: Context) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            if (!prefs.contains(KEY_SAVED_TIMEOUT)) return
            val saved = prefs.getInt(KEY_SAVED_TIMEOUT, 30_000).coerceAtLeast(15_000)
            if (canWriteSettings(context)) {
                runCatching {
                    Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_OFF_TIMEOUT, saved)
                }
            }
            prefs.edit().remove(KEY_SAVED_TIMEOUT).commit()
        }

        fun requestLockScreen(context: Context): Boolean {
            if (!canWriteSettings(context)) return false
            return runCatching {
                val intent = Intent(context, FingerprintSafeLockActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_NO_ANIMATION or
                            Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                    )
                }
                context.startActivity(intent)
                true
            }.getOrDefault(false)
        }
    }
}
