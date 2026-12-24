package com.jsuyog.zflipcoverwidget.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.provider.AlarmClock
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.jsuyog.zflipcoverwidget.R
import com.jsuyog.zflipcoverwidget.ZFlipCoverApp
import com.jsuyog.zflipcoverwidget.data.StorageHelper
import com.jsuyog.zflipcoverwidget.service.BatteryMonitor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class CoverWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val config = runBlocking {
            (context.applicationContext as ZFlipCoverApp).settingsRepository.configFlow.first()
        }
        val battery = BatteryMonitor.readCurrent(context)
        val bgBitmap = if (config.hasCustomBackground) {
            StorageHelper.loadFlattenedBackground(context, maxDim = 640)
        } else null

        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_cover)

            // Background photo (downscaled safely for Binder transaction limit)
            if (bgBitmap != null) {
                views.setImageViewBitmap(R.id.widget_bg_image, bgBitmap)
                views.setViewVisibility(R.id.widget_bg_image, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.widget_bg_image, View.GONE)
            }

            // Dim scrim alpha
            val dimAlpha = (config.bgDimming.coerceIn(0f, 0.75f) * 255).toInt()
            views.setInt(R.id.widget_dim_scrim, "setBackgroundColor", Color.argb(dimAlpha, 0, 0, 0))

            // Time visibility & style
            if (config.showTime) {
                views.setViewVisibility(R.id.widget_clock, View.VISIBLE)
                views.setTextColor(R.id.widget_clock, config.timeColor.toInt())
                views.setTextViewTextSize(
                    R.id.widget_clock,
                    TypedValue.COMPLEX_UNIT_SP,
                    config.timeSizeSp.coerceIn(28f, 72f)
                )
            } else {
                views.setViewVisibility(R.id.widget_clock, View.GONE)
            }

            // Date visibility & style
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

            // Battery visibility & snapshot (no polling!)
            if (config.showBattery) {
                views.setViewVisibility(R.id.widget_battery, View.VISIBLE)
                val label = if (battery.isCharging) "⚡ ${battery.level}%" else "${battery.level}%"
                views.setTextViewText(R.id.widget_battery, label)
                views.setTextColor(R.id.widget_battery, config.batteryColor.toInt())
            } else {
                views.setViewVisibility(R.id.widget_battery, View.GONE)
            }

            // Alarm tap disabled if both time and date are hidden
            if (config.showTime || config.showDate) {
                val alarmIntent = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val pi = PendingIntent.getActivity(
                    context,
                    appWidgetId,
                    alarmIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_clock_date_group, pi)
            } else {
                views.setOnClickPendingIntent(R.id.widget_clock_date_group, null)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_WIDGET) {
            updateAllWidgets(context)
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.jsuyog.zflipcoverwidget.ACTION_REFRESH_WIDGET"

        fun updateAllWidgets(context: Context) {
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
