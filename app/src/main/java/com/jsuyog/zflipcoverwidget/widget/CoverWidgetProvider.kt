package com.jsuyog.zflipcoverwidget.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.RemoteViews
import androidx.core.content.FileProvider
import com.jsuyog.zflipcoverwidget.R
import com.jsuyog.zflipcoverwidget.ZFlipCoverApp
import com.jsuyog.zflipcoverwidget.data.BatteryState
import com.jsuyog.zflipcoverwidget.data.ButtonCorner
import com.jsuyog.zflipcoverwidget.data.GestureAction
import com.jsuyog.zflipcoverwidget.data.ShortcutIconType
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.service.BatteryMonitor
import com.jsuyog.zflipcoverwidget.service.CoverAccessibilityService
import com.jsuyog.zflipcoverwidget.service.CoverActionExecutor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

class CoverWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgetsInternal(context, appWidgetManager, appWidgetIds)
        scheduleNextMinuteTick(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle?
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateWidgetsInternal(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        scheduleNextMinuteTick(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        cancelMinuteTick(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val appCtx = context.applicationContext
        when (intent.action) {
            ACTION_REFRESH_WIDGET, ACTION_MINUTE_TICK -> {
                updateAllWidgets(appCtx)
                scheduleNextMinuteTick(appCtx)
            }
            ACTION_WIDGET_BG_TAP -> handleBackgroundTap(appCtx)
            ACTION_WIDGET_CLOCK_TAP -> handleClockTap(appCtx)
            ACTION_WIDGET_SHORTCUT_1 -> launchShortcut(appCtx, 1)
            ACTION_WIDGET_SHORTCUT_2 -> launchShortcut(appCtx, 2)
        }
    }

    private fun handleClockTap(context: Context) {
        val config = readConfig(context)
        if (config.showTime || config.showDate) {
            executeWidgetAction(context, config.singleTapAction, config.singleTapAppPackage)
        }
    }

    private fun launchShortcut(context: Context, slot: Int) {
        val config = readConfig(context)
        val requiredTaps = when (config.shortcutTriggerMode) {
            com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode.DOUBLE_TAP -> 2
            com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode.TRIPLE_TAP -> 3
            else -> 1
        }
        if (requiredTaps > 1) {
            val prefs = context.getSharedPreferences(TAP_PREFS, Context.MODE_PRIVATE)
            val keyMs = "sc_${slot}_last_ms"
            val keyCnt = "sc_${slot}_cnt"
            val now = System.currentTimeMillis()
            val lastMs = prefs.getLong(keyMs, 0L)
            val count = if (now - lastMs <= MULTI_TAP_WINDOW_MS) prefs.getInt(keyCnt, 0) + 1 else 1
            if (count >= requiredTaps) {
                prefs.edit().putInt(keyCnt, 0).putLong(keyMs, 0L).commit()
            } else {
                prefs.edit().putInt(keyCnt, count).putLong(keyMs, now).commit()
                return
            }
        }
        val pkg = if (slot == 1) config.button1Package else config.button2Package
        val icon = if (slot == 1) config.button1Icon else config.button2Icon
        if (pkg.isNotBlank()) {
            CoverActionExecutor.launchApp(context, pkg)
        } else if (icon == ShortcutIconType.CAMERA) {
            CoverActionExecutor.openCamera(context)
        } else if (icon == ShortcutIconType.FLASHLIGHT) {
            CoverActionExecutor.toggleFlashlight(context)
        } else {
            CoverActionExecutor.openCamera(context)
        }
    }

    /**
     * Background taps ONLY trigger Double Tap or Triple Tap — single tap does NOTHING!
     * Uses synchronous commit(), a 700ms One UI-friendly window, and goAsync() so the
     * delayed triple-tap disambiguation runnable is never dropped by Android.
     */
    private fun handleBackgroundTap(context: Context) {
        val prefs = context.getSharedPreferences(TAP_PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val lastMs = prefs.getLong(KEY_LAST_TAP_MS, 0L)
        val prevCount = prefs.getInt(KEY_TAP_COUNT, 0)

        val newCount = if (now - lastMs <= MULTI_TAP_WINDOW_MS) prevCount + 1 else 1
        prefs.edit()
            .putLong(KEY_LAST_TAP_MS, now)
            .putInt(KEY_TAP_COUNT, newCount)
            .commit()

        val config = readConfig(context)
        cancelScheduledTap()

        if (newCount >= 3) {
            prefs.edit().putInt(KEY_TAP_COUNT, 0).putLong(KEY_LAST_TAP_MS, 0L).commit()
            executeWidgetAction(context, config.tripleTapAction, config.tripleTapAppPackage)
        } else if (newCount == 2) {
            if (config.tripleTapAction == GestureAction.NONE) {
                prefs.edit().putInt(KEY_TAP_COUNT, 0).putLong(KEY_LAST_TAP_MS, 0L).commit()
                executeWidgetAction(context, config.doubleTapAction, config.doubleTapAppPackage)
            } else {
                val pendingResult = goAsync()
                scheduledPendingResult = pendingResult
                val r = Runnable {
                    try {
                        val count = prefs.getInt(KEY_TAP_COUNT, 0)
                        if (count == 2) {
                            prefs.edit().putInt(KEY_TAP_COUNT, 0).putLong(KEY_LAST_TAP_MS, 0L).commit()
                            executeWidgetAction(context, config.doubleTapAction, config.doubleTapAppPackage)
                        }
                    } finally {
                        scheduledTapRunnable = null
                        if (scheduledPendingResult === pendingResult) {
                            scheduledPendingResult = null
                        }
                        runCatching { pendingResult.finish() }
                    }
                }
                scheduledTapRunnable = r
                mainHandler.postDelayed(r, TRIPLE_TAP_WAIT_MS)
            }
        } else {
            // Single tap on background: do nothing, just let the multi-tap window expire
            val r = Runnable {
                val elapsed = System.currentTimeMillis() - prefs.getLong(KEY_LAST_TAP_MS, 0L)
                if (elapsed >= MULTI_TAP_WINDOW_MS) {
                    prefs.edit().putInt(KEY_TAP_COUNT, 0).commit()
                }
            }
            scheduledTapRunnable = r
            mainHandler.postDelayed(r, MULTI_TAP_WINDOW_MS + 60L)
        }
    }

    private fun executeWidgetAction(context: Context, action: GestureAction, pkg: String) {
        if (action == GestureAction.LOCK_SCREEN) {
            val locked = com.jsuyog.zflipcoverwidget.service.CoverDeviceAdminReceiver.requestLockScreen(context)
            if (!locked) {
                android.widget.Toast.makeText(
                    context,
                    "Activate Lock Screen Admin (UPI-safe) to enable double-tap lock",
                    android.widget.Toast.LENGTH_LONG
                ).show()
                runCatching {
                    val enableIntent = com.jsuyog.zflipcoverwidget.service.CoverDeviceAdminReceiver
                        .buildEnableIntent(context)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(enableIntent)
                }
            }
            return
        }
        CoverActionExecutor.executeAction(
            context = context,
            action = action,
            targetPackage = pkg,
            onLockScreen = { com.jsuyog.zflipcoverwidget.service.CoverDeviceAdminReceiver.requestLockScreen(context) }
        )
    }

    private fun updateWidgetsInternal(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val config = readConfig(context)
        val battery = runCatching { BatteryMonitor.readCurrent(context) }
            .getOrDefault(BatteryState(100, false))

        // Render CRISP high-res 900x900 ARGB_8888 1:1 PNG served via FileProvider
        val hdBitmap = runCatching {
            WidgetRenderer.renderWidgetBitmap(context, config, battery, widthPx = 900, heightPx = 900)
        }.getOrNull()

        val imageUri = hdBitmap?.let { saveRenderPngAndGrantUri(context, it) }

        for (appWidgetId in appWidgetIds) {
            runCatching {
                val views = RemoteViews(context.packageName, R.layout.widget_cover)

                if (imageUri != null) {
                    views.setImageViewUri(R.id.widget_bg_image, imageUri)
                } else if (hdBitmap != null) {
                    val small = Bitmap.createScaledBitmap(hdBitmap, 420, 420, true)
                    views.setImageViewBitmap(R.id.widget_bg_image, small)
                }

                // Wire 3x3 invisible hit-zone grid
                val cellIds = intArrayOf(
                    R.id.hit_cell_0, R.id.hit_cell_1, R.id.hit_cell_2,
                    R.id.hit_cell_3, R.id.hit_cell_4, R.id.hit_cell_5,
                    R.id.hit_cell_6, R.id.hit_cell_7, R.id.hit_cell_8
                )

                val bgPi = makeBroadcastPi(context, ACTION_WIDGET_BG_TAP, 10)
                val clockPi = makeBroadcastPi(context, ACTION_WIDGET_CLOCK_TAP, 11)
                val sc1Pi = makeBroadcastPi(context, ACTION_WIDGET_SHORTCUT_1, 12)
                val sc2Pi = makeBroadcastPi(context, ACTION_WIDGET_SHORTCUT_2, 13)

                val clockCells = mutableSetOf<Int>()
                if (config.showTime) {
                    clockCells.add(offsetToCellIndex(config.timeOffsetX, config.timeOffsetY))
                }
                if (config.showDate) {
                    clockCells.add(offsetToCellIndex(config.dateOffsetX, config.dateOffsetY))
                }

                val sc1Cell = if (config.button1Enabled) {
                    offsetToCellIndex(config.button1OffsetX, config.button1OffsetY)
                } else -1
                val sc2Cell = if (config.button2Enabled) {
                    offsetToCellIndex(config.button2OffsetX, config.button2OffsetY)
                } else -1

                for (i in cellIds.indices) {
                    val pi = when {
                        i == sc1Cell -> sc1Pi
                        i == sc2Cell -> sc2Pi
                        i in clockCells -> clockPi
                        else -> bgPi
                    }
                    views.setOnClickPendingIntent(cellIds[i], pi)
                }

                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
        hdBitmap?.recycle()
    }

    private fun offsetToCellIndex(offsetX: Float, offsetY: Float): Int {
        val col = when {
            offsetX < -0.28f -> 0
            offsetX > 0.28f -> 2
            else -> 1
        }
        val row = when {
            offsetY < -0.28f -> 0
            offsetY > 0.28f -> 2
            else -> 1
        }
        return row * 3 + col
    }

    private fun saveRenderPngAndGrantUri(context: Context, bitmap: Bitmap): android.net.Uri? {
        return runCatching {
            // Use timestamped filename so launcher ImageView always refreshes cache!
            val dir = File(context.cacheDir, "widgets").apply { mkdirs() }
            dir.listFiles()?.forEach { old -> if (old.name.startsWith("render_")) old.delete() }
            val outFile = File(dir, "render_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            // Grant URI read permission to home launcher packages (Samsung One UI, Pixel, etc.)
            val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val launchers = context.packageManager.queryIntentActivities(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            for (ri in launchers) {
                context.grantUriPermission(
                    ri.activityInfo.packageName,
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            context.grantUriPermission("com.sec.android.app.launcher", uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            context.grantUriPermission("com.android.systemui", uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            uri
        }.getOrNull()
    }

    private fun makeBroadcastPi(context: Context, action: String, reqCode: Int): PendingIntent {
        val intent = Intent(context, CoverWidgetProvider::class.java).apply { this.action = action }
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun readConfig(context: Context): WidgetConfig {
        return runCatching {
            runBlocking {
                (context.applicationContext as ZFlipCoverApp).settingsRepository.configFlow.first()
            }
        }.getOrDefault(WidgetConfig())
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.jsuyog.zflipcoverwidget.ACTION_REFRESH_WIDGET"
        const val ACTION_MINUTE_TICK = "com.jsuyog.zflipcoverwidget.ACTION_MINUTE_TICK"
        const val ACTION_WIDGET_BG_TAP = "com.jsuyog.zflipcoverwidget.ACTION_WIDGET_BG_TAP"
        const val ACTION_WIDGET_CLOCK_TAP = "com.jsuyog.zflipcoverwidget.ACTION_WIDGET_CLOCK_TAP"
        const val ACTION_WIDGET_SHORTCUT_1 = "com.jsuyog.zflipcoverwidget.ACTION_WIDGET_SHORTCUT_1"
        const val ACTION_WIDGET_SHORTCUT_2 = "com.jsuyog.zflipcoverwidget.ACTION_WIDGET_SHORTCUT_2"

        private const val TAP_PREFS = "widget_tap_prefs"
        private const val KEY_LAST_TAP_MS = "last_tap_ms"
        private const val KEY_TAP_COUNT = "tap_count"
        private const val MULTI_TAP_WINDOW_MS = 700L
        private const val TRIPLE_TAP_WAIT_MS = 450L

        private val mainHandler = Handler(Looper.getMainLooper())
        private var scheduledTapRunnable: Runnable? = null
        private var scheduledPendingResult: PendingResult? = null

        private fun cancelScheduledTap() {
            scheduledTapRunnable?.let { mainHandler.removeCallbacks(it) }
            scheduledTapRunnable = null
            scheduledPendingResult?.let { pr ->
                scheduledPendingResult = null
                runCatching { pr.finish() }
            }
        }

        fun updateAllWidgets(context: Context) {
            runCatching {
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, CoverWidgetProvider::class.java))
                if (ids.isNotEmpty()) {
                    val intent = Intent(context, CoverWidgetProvider::class.java).apply {
                        action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                    }
                    context.sendBroadcast(intent)
                }
            }
        }

        private fun scheduleNextMinuteTick(context: Context) {
            runCatching {
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, CoverWidgetProvider::class.java))
                if (ids.isEmpty()) return

                val am = context.getSystemService(AlarmManager::class.java) ?: return
                val intent = Intent(context, CoverWidgetProvider::class.java).apply {
                    action = ACTION_MINUTE_TICK
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    901,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val cal = Calendar.getInstance()
                val secondsUntilNextMin = 60 - cal.get(Calendar.SECOND)
                val triggerAt = SystemClock.elapsedRealtime() + (secondsUntilNextMin * 1000L) + 150L
                am.set(AlarmManager.ELAPSED_REALTIME, triggerAt, pi)
            }
        }

        private fun cancelMinuteTick(context: Context) {
            runCatching {
                val am = context.getSystemService(AlarmManager::class.java) ?: return
                val intent = Intent(context, CoverWidgetProvider::class.java).apply {
                    action = ACTION_MINUTE_TICK
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    901,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                am.cancel(pi)
            }
        }
    }
}
