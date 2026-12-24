package com.jsuyog.zflipcoverwidget.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.AlarmClock
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.jsuyog.zflipcoverwidget.MainActivity
import com.jsuyog.zflipcoverwidget.R
import com.jsuyog.zflipcoverwidget.ZFlipCoverApp
import com.jsuyog.zflipcoverwidget.data.StorageHelper
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import com.jsuyog.zflipcoverwidget.service.BatteryMonitor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class CoverWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgetsInternal(context, appWidgetManager, appWidgetIds)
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

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_WIDGET) {
            updateAllWidgets(context)
        }
    }

    private fun updateWidgetsInternal(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val config = runCatching {
            runBlocking {
                (context.applicationContext as ZFlipCoverApp).settingsRepository.configFlow.first()
            }
        }.getOrDefault(WidgetConfig())

        val battery = runCatching { BatteryMonitor.readCurrent(context) }
            .getOrDefault(com.jsuyog.zflipcoverwidget.data.BatteryState(100, false))

        // RGB_565 bitmap <= 420px keeps RemoteViews well under Android's 1MB Binder limit
        val bgBitmap = if (config.hasCustomBackground) {
            StorageHelper.loadWidgetSafeBackground(context, maxDim = 420)
        } else null

        for (appWidgetId in appWidgetIds) {
            runCatching {
                val views = RemoteViews(context.packageName, R.layout.widget_cover)

                if (bgBitmap != null) {
                    views.setImageViewBitmap(R.id.widget_bg_image, bgBitmap)
                    views.setViewVisibility(R.id.widget_bg_image, View.VISIBLE)
                } else {
                    views.setViewVisibility(R.id.widget_bg_image, View.GONE)
                }

                val dimAlpha = (config.bgDimming.coerceIn(0f, 0.75f) * 255).toInt()
                views.setInt(R.id.widget_dim_scrim, "setBackgroundColor", Color.argb(dimAlpha, 0, 0, 0))

                if (config.showTime) {
                    views.setViewVisibility(R.id.widget_clock, View.VISIBLE)
                    views.setTextColor(R.id.widget_clock, config.timeColor.toInt())
                    views.setTextViewTextSize(
                        R.id.widget_clock,
                        TypedValue.COMPLEX_UNIT_SP,
                        config.timeSizeSp.coerceIn(28f, 68f)
                    )
                } else {
                    views.setViewVisibility(R.id.widget_clock, View.GONE)
                }

                if (config.showDate) {
                    views.setViewVisibility(R.id.widget_date, View.VISIBLE)
                    views.setTextColor(R.id.widget_date, config.dateColor.toInt())
                    views.setTextViewTextSize(
                        R.id.widget_date,
                        TypedValue.COMPLEX_UNIT_SP,
                        config.dateSizeSp.coerceIn(11f, 22f)
                    )
                } else {
                    views.setViewVisibility(R.id.widget_date, View.GONE)
                }

                if (config.showBattery) {
                    views.setViewVisibility(R.id.widget_battery, View.VISIBLE)
                    val label = if (battery.isCharging) "⚡ ${battery.level}%" else "${battery.level}%"
                    views.setTextViewText(R.id.widget_battery, label)
                    views.setTextColor(R.id.widget_battery, config.batteryColor.toInt())
                } else {
                    views.setViewVisibility(R.id.widget_battery, View.GONE)
                }

                if (config.showTime || config.showDate) {
                    val tapIntent = when (config.singleTapAction) {
                        com.jsuyog.zflipcoverwidget.data.GestureAction.ALARM ->
                            Intent(AlarmClock.ACTION_SHOW_ALARMS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                        com.jsuyog.zflipcoverwidget.data.GestureAction.CAMERA ->
                            Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                        com.jsuyog.zflipcoverwidget.data.GestureAction.OPEN_APP ->
                            (if (config.singleTapAppPackage.isNotBlank()) {
                                context.packageManager.getLaunchIntentForPackage(config.singleTapAppPackage)
                            } else null)?.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                                ?: Intent(AlarmClock.ACTION_SHOW_ALARMS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                        com.jsuyog.zflipcoverwidget.data.GestureAction.NONE -> null
                        else -> Intent(context, MainActivity::class.java).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    }
                    val pi = tapIntent?.let {
                        PendingIntent.getActivity(
                            context,
                            appWidgetId,
                            it,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                    }
                    views.setOnClickPendingIntent(R.id.widget_clock_date_group, pi)
                } else {
                    val openApp = Intent(context, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    val pi = PendingIntent.getActivity(
                        context,
                        appWidgetId + 1000,
                        openApp,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    views.setOnClickPendingIntent(R.id.widget_root, pi)
                }

                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.jsuyog.zflipcoverwidget.ACTION_REFRESH_WIDGET"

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
    }
}
