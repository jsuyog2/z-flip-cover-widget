package com.jsuyog.zflipcoverwidget.service

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import android.util.TypedValue
import android.view.Display
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextClock
import android.widget.TextView
import com.jsuyog.zflipcoverwidget.ZFlipCoverApp
import com.jsuyog.zflipcoverwidget.data.BatteryState
import com.jsuyog.zflipcoverwidget.data.ButtonCorner
import com.jsuyog.zflipcoverwidget.data.ClockFontOption
import com.jsuyog.zflipcoverwidget.data.GestureAction
import com.jsuyog.zflipcoverwidget.data.OpeningAnimation
import com.jsuyog.zflipcoverwidget.data.ShortcutIconType
import com.jsuyog.zflipcoverwidget.data.StorageHelper
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Privacy-preserving AccessibilityService:
 * - canRetrieveWindowContent="false" (never reads screen content)
 * - Performs GLOBAL_ACTION_LOCK_SCREEN on double/triple tap
 * - Renders styled overlay & floating swipeable shortcut buttons on the cover display
 * - Listens to ACTION_BATTERY_CHANGED only while overlay is visible (no polling)
 */
class CoverAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mainHandler = Handler(Looper.getMainLooper())

    private var currentConfig = WidgetConfig()
    private var batteryState = BatteryState()
    private var batteryReceiver: BroadcastReceiver? = null

    private var displayManager: DisplayManager? = null
    private var overlayWindowManager: WindowManager? = null
    private var overlayRoot: View? = null
    private var activeCoverDisplayId: Int? = null
    private var batteryTextView: TextView? = null

    private var tapCount = 0
    private var lastTapMs = 0L
    private val tapRunnable = Runnable {
        if (tapCount == 2) {
            triggerGesture(currentConfig.doubleTapAction, currentConfig.doubleTapAppPackage)
        }
        tapCount = 0
    }

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = refreshCoverOverlay()
        override fun onDisplayRemoved(displayId: Int) {
            if (displayId == activeCoverDisplayId) removeOverlay()
        }
        override fun onDisplayChanged(displayId: Int) = refreshCoverOverlay()
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        displayManager = getSystemService(DisplayManager::class.java)
        displayManager?.registerDisplayListener(displayListener, mainHandler)

        val app = application as ZFlipCoverApp
        serviceScope.launch {
            app.settingsRepository.configFlow.collectLatest { config ->
                currentConfig = config
                refreshCoverOverlay()
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally minimal: we do not read window content.
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            refreshCoverOverlay()
        }
    }

    override fun onInterrupt() {
        removeOverlay()
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        mainHandler.removeCallbacks(tapRunnable)
        displayManager?.unregisterDisplayListener(displayListener)
        removeOverlay()
        serviceScope.cancel()
    }

    fun lockScreen(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
    }

    private fun findActiveCoverDisplay(): Display? {
        val dm = displayManager ?: return null
        return dm.displays.firstOrNull { d ->
            d.displayId != Display.DEFAULT_DISPLAY &&
                d.state == Display.STATE_ON &&
                (d.flags and Display.FLAG_PRIVATE) == 0
        }
    }

    private fun refreshCoverOverlay() {
        val coverDisplay = findActiveCoverDisplay()
        if (!currentConfig.overlayEnabled || coverDisplay == null) {
            removeOverlay()
            return
        }
        if (overlayRoot != null && activeCoverDisplayId == coverDisplay.displayId) {
            removeOverlay()
        }
        showOverlayOnDisplay(coverDisplay)
    }

    private fun showOverlayOnDisplay(display: Display) {
        if (!Settings.canDrawOverlays(this)) {
            // Accessibility overlay type doesn't require SYSTEM_ALERT_WINDOW on API 22+,
            // but we gracefully proceed using TYPE_ACCESSIBILITY_OVERLAY.
        }
        runCatching {
            val displayContext = createDisplayContext(display)
            val wm = displayContext.getSystemService(WindowManager::class.java) ?: return
            overlayWindowManager = wm
            activeCoverDisplayId = display.displayId

            batteryState = BatteryMonitor.readCurrent(this)
            registerBatteryReceiver()

            val root = buildOverlayView(displayContext, currentConfig, display.displayId)
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
            )
            wm.addView(root, params)
            overlayRoot = root
            applyOpeningAnimation(root, currentConfig)
        }.onFailure {
            removeOverlay()
        }
    }

    private fun removeOverlay() {
        unregisterBatteryReceiver()
        val view = overlayRoot
        val wm = overlayWindowManager
        if (view != null && wm != null) {
            runCatching { wm.removeViewImmediate(view) }
        }
        overlayRoot = null
        overlayWindowManager = null
        batteryTextView = null
        activeCoverDisplayId = null
    }

    private fun registerBatteryReceiver() {
        if (batteryReceiver != null) return
        val receiver = BatteryMonitor.createReceiver { state ->
            batteryState = state
            batteryTextView?.text = formatBatteryText(state)
        }
        registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        batteryReceiver = receiver
    }

    private fun unregisterBatteryReceiver() {
        batteryReceiver?.let {
            runCatching { unregisterReceiver(it) }
        }
        batteryReceiver = null
    }

    private fun formatBatteryText(state: BatteryState): String {
        return if (state.isCharging) "⚡ ${state.level}%" else "${state.level}%"
    }

    private fun buildOverlayView(
        ctx: Context,
        config: WidgetConfig,
        displayId: Int
    ): View {
        val root = FrameLayout(ctx).apply {
            setBackgroundColor(Color.parseColor("#FF0D0F18"))
            isClickable = true
            setOnClickListener {
                handleBackgroundTap()
            }
        }

        // Background image
        val bgView = ImageView(ctx).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        if (config.hasCustomBackground) {
            StorageHelper.loadFlattenedBackground(ctx, 800)?.let { bgView.setImageBitmap(it) }
        }
        root.addView(bgView)

        fun resolveTf(option: ClockFontOption): Typeface =
            com.jsuyog.zflipcoverwidget.ui.components.resolveTypefaceNative(option, config.customFontPath)

        val dm = ctx.resources.displayMetrics
        val halfW = dm.widthPixels * 0.45f
        val halfH = dm.heightPixels * 0.45f

        if (config.showTime) {
            val clock = TextClock(ctx).apply {
                format12Hour = "HH:mm"
                format24Hour = "HH:mm"
                setTextColor(config.timeColor.toInt())
                alpha = config.timeOpacity
                setTextSize(TypedValue.COMPLEX_UNIT_SP, config.timeSizeSp)
                letterSpacing = config.timeLetterSpacing
                typeface = resolveTf(config.timeFont)
                translationX = config.timeOffsetX * halfW
                translationY = config.timeOffsetY * halfH
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
                )
                setOnClickListener {
                    triggerGesture(config.singleTapAction, config.singleTapAppPackage)
                }
            }
            root.addView(clock)
        }

        if (config.showDate) {
            val date = TextClock(ctx).apply {
                format12Hour = "EEEE, MMMM d"
                format24Hour = "EEEE, MMMM d"
                setTextColor(config.dateColor.toInt())
                alpha = config.dateOpacity
                setTextSize(TypedValue.COMPLEX_UNIT_SP, config.dateSizeSp)
                letterSpacing = config.dateLetterSpacing
                typeface = resolveTf(config.dateFont)
                translationX = config.dateOffsetX * halfW
                translationY = config.dateOffsetY * halfH
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
                )
                setOnClickListener {
                    triggerGesture(config.singleTapAction, config.singleTapAppPackage)
                }
            }
            root.addView(date)
        }

        if (config.showBattery) {
            val batt = TextView(ctx).apply {
                text = formatBatteryText(batteryState)
                setTextColor(config.batteryColor.toInt())
                alpha = config.batteryOpacity
                setTextSize(TypedValue.COMPLEX_UNIT_SP, config.batterySizeSp)
                typeface = resolveTf(config.batteryFont)
                translationX = config.batteryOffsetX * halfW
                translationY = config.batteryOffsetY * halfH
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
                )
            }
            batteryTextView = batt
            root.addView(batt)
        }

        // Floating draggable shortcut buttons
        if (config.button1Enabled) {
            root.addView(
                createFloatingButton(
                    ctx = ctx,
                    corner = config.button1Corner,
                    sizeDp = config.button1SizeDp,
                    opacity = config.button1Opacity,
                    iconType = config.button1Icon,
                    packageName = config.button1Package,
                    thresholdDp = config.dragThresholdDp,
                    displayId = displayId
                )
            )
        }
        if (config.button2Enabled) {
            root.addView(
                createFloatingButton(
                    ctx = ctx,
                    corner = config.button2Corner,
                    sizeDp = config.button2SizeDp,
                    opacity = config.button2Opacity,
                    iconType = config.button2Icon,
                    packageName = config.button2Package,
                    thresholdDp = config.dragThresholdDp,
                    displayId = displayId
                )
            )
        }

        return root
    }

    private fun createFloatingButton(
        ctx: Context,
        corner: ButtonCorner,
        sizeDp: Float,
        opacity: Float,
        iconType: ShortcutIconType,
        packageName: String,
        thresholdDp: Float,
        displayId: Int
    ): View {
        val sizePx = dp(ctx, sizeDp.toInt())
        val marginPx = dp(ctx, currentConfig.contentMarginDp.toInt())
        val thresholdPx = dp(ctx, thresholdDp.toInt()).toFloat()

        val resId = when (iconType) {
            ShortcutIconType.CAMERA -> com.jsuyog.zflipcoverwidget.R.drawable.ic_sc_camera
            ShortcutIconType.MUSIC -> com.jsuyog.zflipcoverwidget.R.drawable.ic_sc_music
            ShortcutIconType.FLASHLIGHT -> com.jsuyog.zflipcoverwidget.R.drawable.ic_sc_flashlight
            ShortcutIconType.PHONE -> com.jsuyog.zflipcoverwidget.R.drawable.ic_sc_phone
            ShortcutIconType.MESSAGES -> com.jsuyog.zflipcoverwidget.R.drawable.ic_sc_messages
            ShortcutIconType.MAPS -> com.jsuyog.zflipcoverwidget.R.drawable.ic_sc_maps
            ShortcutIconType.CALENDAR -> com.jsuyog.zflipcoverwidget.R.drawable.ic_sc_calendar
            else -> com.jsuyog.zflipcoverwidget.R.drawable.ic_sc_star
        }
        val iconPad = dp(ctx, (sizeDp * 0.24f).toInt())
        val button = ImageView(ctx).apply {
            setImageResource(resId)
            setColorFilter(Color.WHITE)
            setPadding(iconPad, iconPad, iconPad, iconPad)
            scaleType = ImageView.ScaleType.FIT_CENTER
            alpha = opacity
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#881E293B"))
                setStroke(dp(ctx, 1), Color.parseColor("#AAFFFFFF"))
            }
            layoutParams = FrameLayout.LayoutParams(
                sizePx,
                sizePx,
                if (corner == ButtonCorner.BOTTOM_LEFT) Gravity.BOTTOM or Gravity.START
                else Gravity.BOTTOM or Gravity.END
            ).apply {
                setMargins(marginPx, marginPx, marginPx, marginPx)
            }
        }

        var downX = 0f
        var downY = 0f
        var triggeredHaptic = false
        var launchedByHold = false
        var scTapCount = 0
        var scLastTapMs = 0L
        val holdRunnable = Runnable {
            if (!launchedByHold) {
                launchedByHold = true
                val vib = ctx.getSystemService(Vibrator::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vib?.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
                }
                if (packageName.isNotBlank()) {
                    CoverActionExecutor.launchApp(ctx, packageName, displayId)
                } else if (iconType == ShortcutIconType.FLASHLIGHT) {
                    CoverActionExecutor.toggleFlashlight(ctx)
                } else {
                    CoverActionExecutor.openCamera(ctx, displayId)
                }
            }
        }

        button.setOnTouchListener { v, event ->
            val mode = currentConfig.shortcutTriggerMode
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    triggeredHaptic = false
                    launchedByHold = false
                    if (mode == com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode.HOLD_TO_OPEN) {
                        val holdMs = (currentConfig.shortcutHoldSeconds.coerceIn(1f, 10f) * 1000f).toLong()
                        mainHandler.postDelayed(holdRunnable, holdMs)
                    }
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - downX
                    val dy = event.rawY - downY
                    val dist = hypot(dx, dy)
                    if (dist > dp(ctx, 12)) {
                        mainHandler.removeCallbacks(holdRunnable)
                    }
                    if (mode == com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode.DRAG_INWARD) {
                        v.translationX = dx
                        v.translationY = dy
                        val reached = dist >= thresholdPx
                        if (reached && !triggeredHaptic) {
                            triggeredHaptic = true
                            v.animate().scaleX(1.25f).scaleY(1.25f).setDuration(90).start()
                            val vib = ctx.getSystemService(Vibrator::class.java)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                vib?.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE))
                            }
                        } else if (!reached && triggeredHaptic) {
                            triggeredHaptic = false
                            v.animate().scaleX(1f).scaleY(1f).setDuration(90).start()
                        }
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    mainHandler.removeCallbacks(holdRunnable)
                    if (!launchedByHold) {
                        val dx = event.rawX - downX
                        val dy = event.rawY - downY
                        val dist = hypot(dx, dy)
                        if (dist < dp(ctx, 10)) {
                            val now = System.currentTimeMillis()
                            scTapCount = if (now - scLastTapMs <= 460L) scTapCount + 1 else 1
                            scLastTapMs = now
                            val needed = when (mode) {
                                com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode.DOUBLE_TAP -> 2
                                com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode.TRIPLE_TAP -> 3
                                else -> 0
                            }
                            if (needed > 0 && scTapCount >= needed) {
                                scTapCount = 0
                                if (packageName.isNotBlank()) CoverActionExecutor.launchApp(ctx, packageName, displayId)
                                else if (iconType == ShortcutIconType.FLASHLIGHT) CoverActionExecutor.toggleFlashlight(ctx)
                                else CoverActionExecutor.openCamera(ctx, displayId)
                            } else {
                                v.animate().scaleX(1.15f).scaleY(1.15f).setDuration(80).withEndAction {
                                    v.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                                }.start()
                            }
                        } else if (mode == com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode.DRAG_INWARD && dist >= thresholdPx) {
                            if (packageName.isNotBlank()) CoverActionExecutor.launchApp(ctx, packageName, displayId)
                            else if (iconType == ShortcutIconType.CAMERA) CoverActionExecutor.openCamera(ctx, displayId)
                            else if (iconType == ShortcutIconType.FLASHLIGHT) CoverActionExecutor.toggleFlashlight(ctx)
                        }
                    }
                    v.animate().translationX(0f).translationY(0f).scaleX(1f).scaleY(1f).setDuration(180).start()
                    true
                }
                else -> false
            }
        }
        return button
    }

    private fun handleBackgroundTap() {
        val now = System.currentTimeMillis()
        if (now - lastTapMs > 420L) {
            tapCount = 1
        } else {
            tapCount += 1
        }
        lastTapMs = now
        mainHandler.removeCallbacks(tapRunnable)

        if (tapCount == 2) {
            if (currentConfig.tripleTapAction == GestureAction.NONE) {
                tapCount = 0
                triggerGesture(currentConfig.doubleTapAction, currentConfig.doubleTapAppPackage)
            } else {
                mainHandler.postDelayed(tapRunnable, 340L)
            }
        } else if (tapCount >= 3) {
            tapCount = 0
            triggerGesture(currentConfig.tripleTapAction, currentConfig.tripleTapAppPackage)
        }
    }

    private fun triggerGesture(action: GestureAction, pkg: String) {
        CoverActionExecutor.executeAction(
            context = this,
            action = action,
            targetPackage = pkg,
            displayId = activeCoverDisplayId,
            onLockScreen = { lockScreen() }
        )
    }

    private fun applyOpeningAnimation(view: View, config: WidgetConfig) {
        val duration = (550L / config.animationSpeed.coerceIn(0.4f, 2.5f)).toLong()
        when (config.openingAnimation) {
            OpeningAnimation.NONE -> Unit
            OpeningAnimation.FADE, OpeningAnimation.TYPEWRITER -> {
                view.alpha = 0f
                view.animate().alpha(1f).setDuration(duration).start()
            }
            OpeningAnimation.SLIDE -> {
                view.translationY = 48f
                view.alpha = 0f
                view.animate().translationY(0f).alpha(1f).setDuration(duration).start()
            }
            OpeningAnimation.ZOOM -> {
                view.scaleX = 0.88f
                view.scaleY = 0.88f
                view.alpha = 0f
                view.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(duration).start()
            }
        }
    }

    private fun dp(ctx: Context, value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            ctx.resources.displayMetrics
        ).toInt()
    }

    companion object {
        @Volatile
        private var instance: CoverAccessibilityService? = null

        fun isServiceRunning(): Boolean = instance != null

        fun requestLockScreen(): Boolean = instance?.lockScreen() ?: false

        fun isAccessibilityEnabledInSettings(context: Context): Boolean {
            if (isServiceRunning()) return true
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            return enabled.contains(context.packageName, ignoreCase = true)
        }
    }
}
