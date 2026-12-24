package com.jsuyog.zflipcoverwidget.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.RemoteViews
import com.jsuyog.zflipcoverwidget.R
import com.jsuyog.zflipcoverwidget.ZFlipCoverApp
import com.jsuyog.zflipcoverwidget.data.BatteryState
import com.jsuyog.zflipcoverwidget.data.GestureAction
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.service.BatteryMonitor
import com.jsuyog.zflipcoverwidget.service.CoverAccessibilityService
import com.jsuyog.zflipcoverwidget.service.CoverActionExecutor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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
        when (intent.action) {
            ACTION_REFRESH_WIDGET, ACTION_MINUTE_TICK -> {
                updateAllWidgets(context)
                scheduleNextMinuteTick(context)
            }
            ACTION_WIDGET_TAP -> {
                handleWidgetTap(context.applicationContext)
            }
        }
    }

    private fun handleWidgetTap(context: Context) {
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
        val pendingRunnable = Runnable {
            val currentCount = prefs.getInt(KEY_TAP_COUNT, 0)
            prefs.edit().putInt(KEY_TAP_COUNT, 0).apply()
            when (currentCount) {
                1 -> {
                    if (config.showTime || config.showDate) {
                        executeWidgetAction(context, config.singleTapAction, config.singleTapAppPackage)
                    }
                }
                2 -> executeWidgetAction(context, config.doubleTapAction, config.doubleTapAppPackage)
                else -> if (currentCount >= 3) {
                    executeWidgetAction(context, config.tripleTapAction, config.tripleTapAppPackage)
                }
            }
        }

        scheduledTapRunnable?.let { mainHandler.removeCallbacks(it) }
        scheduledTapRunnable = pendingRunnable

        if (newCount >= 3) {
            prefs.edit().putInt(KEY_TAP_COUNT, 0).apply()
            scheduledTapRunnable = null
            executeWidgetAction(context, config.tripleTapAction, config.tripleTapAppPackage)
        } else if (newCount == 2 && config.tripleTapAction == GestureAction.NONE) {
            prefs.edit().putInt(KEY_TAP_COUNT, 0).apply()
            scheduledTapRunnable = null
            executeWidgetAction(context, config.doubleTapAction, config.doubleTapAppPackage)
        } else {
            val delayMs = if (newCount == 1) SINGLE_TAP_WAIT_MS else TRIPLE_TAP_WAIT_MS
            mainHandler.postDelayed(pendingRunnable, delayMs)
        }
    }

    private fun executeWidgetAction(context: Context, action: GestureAction, pkg: String) {
        CoverActionExecutor.executeAction(
            context = context,
            action = action,
            targetPackage = pkg,
            onLockScreen = { CoverAccessibilityService.requestLockScreen() }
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

        val rendered = runCatching {
            WidgetRenderer.renderWidgetBitmap(context, config, battery, widthPx = 440, heightPx = 420)
        }.getOrNull()

        for (appWidgetId in appWidgetIds) {
            runCatching {
                val views = RemoteViews(context.packageName, R.layout.widget_cover)
                if (rendered != null) {
                    views.setImageViewBitmap(R.id.widget_bg_image, rendered)
                }

                // Multi-tap broadcast PendingIntent (handles single, double & triple tap!)
                val tapIntent = Intent(context, CoverWidgetProvider::class.java).apply {
                    action = ACTION_WIDGET_TAP
                }
                val tapPi = PendingIntent.getBroadcast(
                    context,
                    0,
                    tapIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_root, tapPi)
                views.setOnClickPendingIntent(R.id.widget_bg_image, tapPi)

                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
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
        const val ACTION_WIDGET_TAP = "com.jsuyog.zflipcoverwidget.ACTION_WIDGET_TAP"

        private const val TAP_PREFS = "widget_tap_prefs"
        private const val KEY_LAST_TAP_MS = "last_tap_ms"
        private const val KEY_TAP_COUNT = "tap_count"
        private const val MULTI_TAP_WINDOW_MS = 480L
        private const val SINGLE_TAP_WAIT_MS = 380L
        private const val TRIPLE_TAP_WAIT_MS = 360L

        private val mainHandler = Handler(Looper.getMainLooper())
        private var scheduledTapRunnable: Runnable? = null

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
                // ELAPSED_REALTIME does NOT wake a sleeping phone — battery friendly!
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
