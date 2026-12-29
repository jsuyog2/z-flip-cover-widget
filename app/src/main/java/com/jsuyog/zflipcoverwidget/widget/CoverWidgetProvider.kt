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

open class CoverWidgetProvider : AppWidgetProvider() {

    open val isWide4x2: Boolean = false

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
        cancelMinuteTickIfNoWidgets(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val appCtx = context.applicationContext
        when (intent.action) {
            ACTION_REFRESH_WIDGET,
            ACTION_MINUTE_TICK,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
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
                prefs.edit().putInt(keyCnt, 0).putLong(keyMs, 0L).apply()
            } else {
                prefs.edit().putInt(keyCnt, count).putLong(keyMs, now).apply()
                return
            }
        }
        val action = if (slot == 1) config.button1Action else config.button2Action
        val pkg = if (slot == 1) config.button1Package else config.button2Package
        val icon = if (slot == 1) config.button1Icon else config.button2Icon
        if (action == GestureAction.OPEN_APP) {
            if (pkg.isNotBlank()) {
                CoverActionExecutor.launchApp(context, pkg)
            } else if (icon == ShortcutIconType.CAMERA) {
                CoverActionExecutor.openCamera(context)
            } else if (icon == ShortcutIconType.FLASHLIGHT) {
                CoverActionExecutor.toggleFlashlight(context)
            } else {
                CoverActionExecutor.openCamera(context)
            }
        } else {
            executeWidgetAction(context, action, pkg)
        }
    }

    /**
     * Background taps ONLY trigger Double Tap or Triple Tap — single tap does NOTHING!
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
            .apply()

        val config = readConfig(context)
        scheduledTapRunnable?.let { mainHandler.removeCallbacks(it) }

        if (newCount >= 3) {
            prefs.edit().putInt(KEY_TAP_COUNT, 0).apply()
            scheduledTapRunnable = null
            executeWidgetAction(context, config.tripleTapAction, config.tripleTapAppPackage)
        } else if (newCount == 2) {
            if (config.tripleTapAction == GestureAction.NONE) {
                prefs.edit().putInt(KEY_TAP_COUNT, 0).apply()
                scheduledTapRunnable = null
                executeWidgetAction(context, config.doubleTapAction, config.doubleTapAppPackage)
            } else {
                val r = Runnable {
                    val count = prefs.getInt(KEY_TAP_COUNT, 0)
                    prefs.edit().putInt(KEY_TAP_COUNT, 0).apply()
                    if (count == 2) {
                        executeWidgetAction(context, config.doubleTapAction, config.doubleTapAppPackage)
                    }
                }
                scheduledTapRunnable = r
                mainHandler.postDelayed(r, TRIPLE_TAP_WAIT_MS)
            }
        } else {
            // Single tap on background: reset after multi-tap window, DO NOT open any app!
            val r = Runnable {
                prefs.edit().putInt(KEY_TAP_COUNT, 0).apply()
            }
            scheduledTapRunnable = r
            mainHandler.postDelayed(r, MULTI_TAP_WINDOW_MS + 40L)
        }
    }

    private fun executeWidgetAction(context: Context, action: GestureAction, pkg: String) {
        CoverActionExecutor.executeAction(
            context = context,
            action = action,
            targetPackage = pkg,
            onLockScreen = {
                val ok = com.jsuyog.zflipcoverwidget.service.FingerprintSafeLockActivity.requestLockScreen(context)
                if (!ok) {
                    android.widget.Toast.makeText(
                        context,
                        "Enable 'Fingerprint-Safe Lock' in app Settings (Modify system settings)",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
                ok
            }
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

        // Cache rendered bitmaps per orientation (4x4 vs 4x2) to avoid redundant rendering
        val uriCache = mutableMapOf<Boolean, android.net.Uri?>()
        val bitmapCache = mutableMapOf<Boolean, Bitmap?>()

        for (appWidgetId in appWidgetIds) {
            runCatching {
                val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
                val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
                val maxH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0)
                val isWide = isWide4x2 || (minW > 0 && maxH > 0 && minW.toFloat() > maxH.toFloat() * 1.35f)

                val renderW = 900
                val renderH = if (isWide) 450 else 900
                val prefix = if (isWide) "render_4x2_" else "render_4x4_"

                val hdBitmap = bitmapCache.getOrPut(isWide) {
                    runCatching {
                        WidgetRenderer.renderWidgetBitmap(context, config, battery, widthPx = renderW, heightPx = renderH)
                    }.getOrNull()
                }
                val imageUri = uriCache.getOrPut(isWide) {
                    hdBitmap?.let { saveRenderPngAndGrantUri(context, it, prefix) }
                }

                val views = RemoteViews(context.packageName, R.layout.widget_cover)

                if (imageUri != null) {
                    views.setImageViewUri(R.id.widget_bg_image, imageUri)
                } else if (hdBitmap != null) {
                    val smallW = 420
                    val smallH = if (isWide) 210 else 420
                    val small = Bitmap.createScaledBitmap(hdBitmap, smallW, smallH, true)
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
        bitmapCache.values.forEach { it?.recycle() }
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

    private fun saveRenderPngAndGrantUri(context: Context, bitmap: Bitmap, prefix: String = "render_4x4_"): android.net.Uri? {
        return runCatching {
            // Use timestamped filename so launcher ImageView always refreshes cache!
            val dir = File(context.cacheDir, "widgets").apply { mkdirs() }
            dir.listFiles()?.forEach { old -> if (old.name.startsWith(prefix)) old.delete() }
            val outFile = File(dir, "${prefix}${System.currentTimeMillis()}.png")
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
        private const val MULTI_TAP_WINDOW_MS = 480L
        private const val TRIPLE_TAP_WAIT_MS = 360L

        private val mainHandler = Handler(Looper.getMainLooper())
        private var scheduledTapRunnable: Runnable? = null

        fun updateAllWidgets(context: Context) {
            runCatching {
                val mgr = AppWidgetManager.getInstance(context)
                val providers = listOf(CoverWidgetProvider::class.java, CoverWidget4x2Provider::class.java)
                for (cls in providers) {
                    val ids = mgr.getAppWidgetIds(ComponentName(context, cls))
                    if (ids.isNotEmpty()) {
                        val intent = Intent(context, cls).apply {
                            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                            putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                        }
                        context.sendBroadcast(intent)
                    }
                }
            }
        }

        private fun hasAnyActiveWidgets(context: Context): Boolean {
            val mgr = AppWidgetManager.getInstance(context)
            return mgr.getAppWidgetIds(ComponentName(context, CoverWidgetProvider::class.java)).isNotEmpty() ||
                mgr.getAppWidgetIds(ComponentName(context, CoverWidget4x2Provider::class.java)).isNotEmpty()
        }

        private fun scheduleNextMinuteTick(context: Context) {
            runCatching {
                if (!hasAnyActiveWidgets(context)) return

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
                val now = System.currentTimeMillis()
                val nextMinuteWallMs = now + (60_000L - (now % 60_000L)) + 50L
                val canExact = android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S ||
                    am.canScheduleExactAlarms()
                if (canExact) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC, nextMinuteWallMs, pi)
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC, nextMinuteWallMs, pi)
                }
            }
        }

        private fun cancelMinuteTickIfNoWidgets(context: Context) {
            runCatching {
                if (hasAnyActiveWidgets(context)) return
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
