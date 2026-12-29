package com.jsuyog.zflipcoverwidget.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "zflip_cover_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        val OVERLAY_ENABLED = booleanPreferencesKey("overlay_enabled")
        val THEME = stringPreferencesKey("theme")
        val APP_THEME_MODE = stringPreferencesKey("app_theme_mode")

        val SHOW_TIME = booleanPreferencesKey("show_time")
        val SHOW_DATE = booleanPreferencesKey("show_date")
        val SHOW_BATTERY = booleanPreferencesKey("show_battery")

        val TIME_FONT = stringPreferencesKey("time_font")
        val TIME_SIZE = floatPreferencesKey("time_size")
        val TIME_OPACITY = floatPreferencesKey("time_opacity")
        val TIME_COLOR = longPreferencesKey("time_color")
        val TIME_X = floatPreferencesKey("time_x")
        val TIME_Y = floatPreferencesKey("time_y")

        val DATE_FONT = stringPreferencesKey("date_font")
        val DATE_SIZE = floatPreferencesKey("date_size")
        val DATE_OPACITY = floatPreferencesKey("date_opacity")
        val DATE_COLOR = longPreferencesKey("date_color")
        val DATE_X = floatPreferencesKey("date_x")
        val DATE_Y = floatPreferencesKey("date_y")

        val BATTERY_STYLE = stringPreferencesKey("battery_style")
        val BATTERY_FONT = stringPreferencesKey("battery_font")
        val BATTERY_SIZE = floatPreferencesKey("battery_size")
        val BATTERY_OPACITY = floatPreferencesKey("battery_opacity")
        val BATTERY_COLOR = longPreferencesKey("battery_color")
        val BATTERY_X = floatPreferencesKey("battery_x")
        val BATTERY_Y = floatPreferencesKey("battery_y")

        val OPENING_ANIM = stringPreferencesKey("opening_anim")
        val ANIM_SPEED = floatPreferencesKey("anim_speed")
        val CUSTOM_FONT_PATH = stringPreferencesKey("custom_font_path")
        val CUSTOM_FONT_NAME = stringPreferencesKey("custom_font_name")

        val TIME_LINE_HEIGHT = floatPreferencesKey("time_line_height")
        val TIME_LETTER_SPACING = floatPreferencesKey("time_letter_spacing")
        val USE_24H_FORMAT = booleanPreferencesKey("use_24h_format")
        val SHOW_AM_PM = booleanPreferencesKey("show_am_pm")
        val DATE_LETTER_SPACING = floatPreferencesKey("date_letter_spacing")
        val BATTERY_GAP_DP = floatPreferencesKey("battery_gap_dp")
        val ELEMENT_PADDING_DP = floatPreferencesKey("element_padding_dp")
        val CONTENT_MARGIN_DP = floatPreferencesKey("content_margin_dp")

        val HAS_CUSTOM_BG = booleanPreferencesKey("has_custom_bg")
        val BG_FIT_MODE = stringPreferencesKey("bg_fit_mode")
        val BG_ZOOM = floatPreferencesKey("bg_zoom")
        val BG_ROTATION = floatPreferencesKey("bg_rotation")
        val BG_PAN_X = floatPreferencesKey("bg_pan_x")
        val BG_PAN_Y = floatPreferencesKey("bg_pan_y")
        val BG_OPACITY = floatPreferencesKey("bg_opacity")
        val BG_DIMMING = floatPreferencesKey("bg_dimming")
        val BG_BORDER_WIDTH = floatPreferencesKey("bg_border_width")
        val BG_BORDER_COLOR = longPreferencesKey("bg_border_color")
        val BG_BORDER_OPACITY = floatPreferencesKey("bg_border_opacity")
        val BG_BORDER_BLUR = floatPreferencesKey("bg_border_blur")
        val BG_CORNER_RADIUS = floatPreferencesKey("bg_corner_radius")
        val BG_FRAME_EFFECT = stringPreferencesKey("bg_frame_effect")
        val BG_EDGE_FADE = floatPreferencesKey("bg_edge_fade")
        val BG_FADE_LEFT = booleanPreferencesKey("bg_fade_left")
        val BG_FADE_RIGHT = booleanPreferencesKey("bg_fade_right")
        val BG_FADE_TOP = booleanPreferencesKey("bg_fade_top")
        val BG_FADE_BOTTOM = booleanPreferencesKey("bg_fade_bottom")
        val BG_VIGNETTE = floatPreferencesKey("bg_vignette")
        val BG_GRAYSCALE = booleanPreferencesKey("bg_grayscale")
        val BG_CROP_SHAPE = stringPreferencesKey("bg_crop_shape")
        val BG_SHAPE_BLUR = floatPreferencesKey("bg_shape_blur")
        val BG_BLUR_LEFT = booleanPreferencesKey("bg_blur_left")
        val BG_BLUR_RIGHT = booleanPreferencesKey("bg_blur_right")
        val BG_BLUR_TOP = booleanPreferencesKey("bg_blur_top")
        val BG_BLUR_BOTTOM = booleanPreferencesKey("bg_blur_bottom")
        val WIDGET_BG_ENABLED = booleanPreferencesKey("widget_bg_enabled")
        val WIDGET_BG_COLOR = longPreferencesKey("widget_bg_color")
        val WIDGET_BG_OPACITY = floatPreferencesKey("widget_bg_opacity")
        val WIDGET_BG_CORNER = floatPreferencesKey("widget_bg_corner")
        val TEXT_SHADOW_RADIUS = floatPreferencesKey("text_shadow_radius")
        val TEXT_SHADOW_COLOR = longPreferencesKey("text_shadow_color")
        val TEXT_SHADOW_OPACITY = floatPreferencesKey("text_shadow_opacity")
        val BG_VERSION = longPreferencesKey("bg_version")

        val BTN1_ENABLED = booleanPreferencesKey("btn1_enabled")
        val BTN1_ACTION = stringPreferencesKey("btn1_action")
        val BTN1_PKG = stringPreferencesKey("btn1_pkg")
        val BTN1_LABEL = stringPreferencesKey("btn1_label")
        val BTN1_ICON = stringPreferencesKey("btn1_icon")
        val BTN1_CORNER = stringPreferencesKey("btn1_corner")
        val BTN1_SIZE = floatPreferencesKey("btn1_size")
        val BTN1_OPACITY = floatPreferencesKey("btn1_opacity")
        val BTN1_X = floatPreferencesKey("btn1_x")
        val BTN1_Y = floatPreferencesKey("btn1_y")

        val BTN2_ENABLED = booleanPreferencesKey("btn2_enabled")
        val BTN2_ACTION = stringPreferencesKey("btn2_action")
        val BTN2_PKG = stringPreferencesKey("btn2_pkg")
        val BTN2_LABEL = stringPreferencesKey("btn2_label")
        val BTN2_ICON = stringPreferencesKey("btn2_icon")
        val BTN2_CORNER = stringPreferencesKey("btn2_corner")
        val BTN2_SIZE = floatPreferencesKey("btn2_size")
        val BTN2_OPACITY = floatPreferencesKey("btn2_opacity")
        val BTN2_X = floatPreferencesKey("btn2_x")
        val BTN2_Y = floatPreferencesKey("btn2_y")

        val DRAG_THRESHOLD = floatPreferencesKey("drag_threshold")
        val SHORTCUT_TRIGGER_MODE = stringPreferencesKey("shortcut_trigger_mode")
        val SHORTCUT_HOLD_TO_OPEN = booleanPreferencesKey("shortcut_hold_to_open")
        val SHORTCUT_HOLD_SECONDS = floatPreferencesKey("shortcut_hold_seconds")

        val SINGLE_TAP = stringPreferencesKey("single_tap")
        val SINGLE_TAP_PKG = stringPreferencesKey("single_tap_pkg")
        val DOUBLE_TAP = stringPreferencesKey("double_tap")
        val DOUBLE_TAP_PKG = stringPreferencesKey("double_tap_pkg")
        val TRIPLE_TAP = stringPreferencesKey("triple_tap")
        val TRIPLE_TAP_PKG = stringPreferencesKey("triple_tap_pkg")
    }

    val configFlow: Flow<WidgetConfig> = context.dataStore.data.map { p ->
        WidgetConfig(
            onboardingComplete = p[Keys.ONBOARDING_COMPLETE] ?: false,
            overlayEnabled = p[Keys.OVERLAY_ENABLED] ?: true,
            theme = enumOrDefault(p[Keys.THEME], CoverTheme.MINIMAL),
            appThemeMode = enumOrDefault(p[Keys.APP_THEME_MODE], AppThemeMode.LIGHT),

            showTime = p[Keys.SHOW_TIME] ?: true,
            showDate = p[Keys.SHOW_DATE] ?: true,
            showBattery = p[Keys.SHOW_BATTERY] ?: true,

            timeFont = enumOrDefault(p[Keys.TIME_FONT], ClockFontOption.SYSTEM),
            timeSizeSp = p[Keys.TIME_SIZE] ?: 62f,
            timeOpacity = p[Keys.TIME_OPACITY] ?: 1f,
            timeColor = p[Keys.TIME_COLOR] ?: 0xFFFFFFFFL,
            timeOffsetX = p[Keys.TIME_X] ?: 0f,
            timeOffsetY = p[Keys.TIME_Y] ?: -0.10f,

            dateFont = enumOrDefault(p[Keys.DATE_FONT], ClockFontOption.SYSTEM),
            dateSizeSp = p[Keys.DATE_SIZE] ?: 15f,
            dateOpacity = p[Keys.DATE_OPACITY] ?: 0.92f,
            dateColor = p[Keys.DATE_COLOR] ?: 0xFFE5E7EBL,
            dateOffsetX = p[Keys.DATE_X] ?: 0f,
            dateOffsetY = p[Keys.DATE_Y] ?: 0.04f,

            batteryStyle = enumOrDefault(p[Keys.BATTERY_STYLE], BatteryStyle.ICON_PERCENT),
            batteryFont = enumOrDefault(p[Keys.BATTERY_FONT], ClockFontOption.SYSTEM),
            batterySizeSp = p[Keys.BATTERY_SIZE] ?: 13f,
            batteryOpacity = p[Keys.BATTERY_OPACITY] ?: 0.90f,
            batteryColor = p[Keys.BATTERY_COLOR] ?: 0xFFD1D5DBL,
            batteryOffsetX = p[Keys.BATTERY_X] ?: 0f,
            batteryOffsetY = p[Keys.BATTERY_Y] ?: 0.14f,

            openingAnimation = enumOrDefault(p[Keys.OPENING_ANIM], OpeningAnimation.FADE),
            animationSpeed = p[Keys.ANIM_SPEED] ?: 1.0f,
            customFontPath = p[Keys.CUSTOM_FONT_PATH],
            customFontName = p[Keys.CUSTOM_FONT_NAME],

            timeLineHeight = p[Keys.TIME_LINE_HEIGHT] ?: 0.88f,
            timeLetterSpacing = p[Keys.TIME_LETTER_SPACING] ?: -0.02f,
            use24HourFormat = p[Keys.USE_24H_FORMAT] ?: true,
            showAmPm = p[Keys.SHOW_AM_PM] ?: false,
            dateLetterSpacing = p[Keys.DATE_LETTER_SPACING] ?: 0f,
            batteryGapDp = p[Keys.BATTERY_GAP_DP] ?: 4f,
            elementPaddingDp = p[Keys.ELEMENT_PADDING_DP] ?: 0f,
            contentMarginDp = p[Keys.CONTENT_MARGIN_DP] ?: 12f,

            hasCustomBackground = p[Keys.HAS_CUSTOM_BG] ?: false,
            bgFitMode = enumOrDefault(p[Keys.BG_FIT_MODE], BgFitMode.FILL),
            bgZoom = p[Keys.BG_ZOOM] ?: 1.0f,
            bgRotation = p[Keys.BG_ROTATION] ?: 0f,
            bgPanX = p[Keys.BG_PAN_X] ?: 0f,
            bgPanY = p[Keys.BG_PAN_Y] ?: 0f,
            bgOpacity = p[Keys.BG_OPACITY] ?: 1.0f,
            bgDimming = p[Keys.BG_DIMMING] ?: 0.22f,
            bgBorderWidthDp = p[Keys.BG_BORDER_WIDTH] ?: 0f,
            bgBorderColor = p[Keys.BG_BORDER_COLOR] ?: 0xFF8B5CF6L,
            bgBorderOpacity = p[Keys.BG_BORDER_OPACITY] ?: 1.0f,
            bgBorderBlur = p[Keys.BG_BORDER_BLUR] ?: 0f,
            bgCornerRadiusDp = p[Keys.BG_CORNER_RADIUS] ?: 24f,
            bgFrameEffect = enumOrDefault(p[Keys.BG_FRAME_EFFECT], FrameEffect.NONE),
            bgEdgeFadeStrength = p[Keys.BG_EDGE_FADE] ?: 0f,
            bgFadeLeft = p[Keys.BG_FADE_LEFT] ?: true,
            bgFadeRight = p[Keys.BG_FADE_RIGHT] ?: true,
            bgFadeTop = p[Keys.BG_FADE_TOP] ?: true,
            bgFadeBottom = p[Keys.BG_FADE_BOTTOM] ?: true,
            bgVignetteStrength = p[Keys.BG_VIGNETTE] ?: 0f,
            bgGrayscale = p[Keys.BG_GRAYSCALE] ?: false,
            bgCropShape = enumOrDefault(p[Keys.BG_CROP_SHAPE], ImageCropShape.SQUARE),
            bgShapeBlurDp = p[Keys.BG_SHAPE_BLUR] ?: 0f,
            bgBlurLeft = p[Keys.BG_BLUR_LEFT] ?: true,
            bgBlurRight = p[Keys.BG_BLUR_RIGHT] ?: true,
            bgBlurTop = p[Keys.BG_BLUR_TOP] ?: true,
            bgBlurBottom = p[Keys.BG_BLUR_BOTTOM] ?: true,
            widgetBgEnabled = p[Keys.WIDGET_BG_ENABLED] ?: false,
            widgetBgColor = p[Keys.WIDGET_BG_COLOR] ?: 0xFF0E1014L,
            widgetBgOpacity = p[Keys.WIDGET_BG_OPACITY] ?: 0.72f,
            widgetBgCornerRadiusDp = p[Keys.WIDGET_BG_CORNER] ?: 28f,
            textShadowRadiusDp = p[Keys.TEXT_SHADOW_RADIUS] ?: 8f,
            textShadowColor = p[Keys.TEXT_SHADOW_COLOR] ?: 0xFF000000L,
            textShadowOpacity = p[Keys.TEXT_SHADOW_OPACITY] ?: 0.58f,
            bgVersion = p[Keys.BG_VERSION] ?: 0L,

            button1Enabled = p[Keys.BTN1_ENABLED] ?: true,
            button1Action = enumOrDefault(p[Keys.BTN1_ACTION], GestureAction.OPEN_APP),
            button1Package = p[Keys.BTN1_PKG] ?: "",
            button1Label = p[Keys.BTN1_LABEL] ?: "Camera",
            button1Icon = enumOrDefault(p[Keys.BTN1_ICON], ShortcutIconType.CAMERA),
            button1Corner = enumOrDefault(p[Keys.BTN1_CORNER], ButtonCorner.BOTTOM_LEFT),
            button1SizeDp = p[Keys.BTN1_SIZE] ?: 46f,
            button1Opacity = p[Keys.BTN1_OPACITY] ?: 0.92f,
            button1OffsetX = p[Keys.BTN1_X] ?: -0.72f,
            button1OffsetY = p[Keys.BTN1_Y] ?: 0.72f,

            button2Enabled = p[Keys.BTN2_ENABLED] ?: true,
            button2Action = enumOrDefault(p[Keys.BTN2_ACTION], GestureAction.OPEN_APP),
            button2Package = p[Keys.BTN2_PKG] ?: "",
            button2Label = p[Keys.BTN2_LABEL] ?: "Music",
            button2Icon = enumOrDefault(p[Keys.BTN2_ICON], ShortcutIconType.MUSIC),
            button2Corner = enumOrDefault(p[Keys.BTN2_CORNER], ButtonCorner.BOTTOM_RIGHT),
            button2SizeDp = p[Keys.BTN2_SIZE] ?: 46f,
            button2Opacity = p[Keys.BTN2_OPACITY] ?: 0.92f,
            button2OffsetX = p[Keys.BTN2_X] ?: 0.72f,
            button2OffsetY = p[Keys.BTN2_Y] ?: 0.72f,

            dragThresholdDp = p[Keys.DRAG_THRESHOLD] ?: 52f,
            shortcutTriggerMode = enumOrDefault(p[Keys.SHORTCUT_TRIGGER_MODE], ShortcutTriggerMode.DRAG_INWARD),
            shortcutHoldToOpen = p[Keys.SHORTCUT_HOLD_TO_OPEN] ?: false,
            shortcutHoldSeconds = p[Keys.SHORTCUT_HOLD_SECONDS] ?: 3f,

            singleTapAction = enumOrDefault(p[Keys.SINGLE_TAP], GestureAction.ALARM),
            singleTapAppPackage = p[Keys.SINGLE_TAP_PKG] ?: "",
            doubleTapAction = enumOrDefault(p[Keys.DOUBLE_TAP], GestureAction.LOCK_SCREEN),
            doubleTapAppPackage = p[Keys.DOUBLE_TAP_PKG] ?: "",
            tripleTapAction = enumOrDefault(p[Keys.TRIPLE_TAP], GestureAction.NONE),
            tripleTapAppPackage = p[Keys.TRIPLE_TAP_PKG] ?: ""
        )
    }

    suspend fun saveConfig(c: WidgetConfig) {
        context.dataStore.edit { p ->
            p[Keys.ONBOARDING_COMPLETE] = c.onboardingComplete
            p[Keys.OVERLAY_ENABLED] = c.overlayEnabled
            p[Keys.THEME] = c.theme.name
            p[Keys.APP_THEME_MODE] = c.appThemeMode.name

            p[Keys.SHOW_TIME] = c.showTime
            p[Keys.SHOW_DATE] = c.showDate
            p[Keys.SHOW_BATTERY] = c.showBattery

            p[Keys.TIME_FONT] = c.timeFont.name
            p[Keys.TIME_SIZE] = c.timeSizeSp
            p[Keys.TIME_OPACITY] = c.timeOpacity
            p[Keys.TIME_COLOR] = c.timeColor
            p[Keys.TIME_X] = c.timeOffsetX
            p[Keys.TIME_Y] = c.timeOffsetY

            p[Keys.DATE_FONT] = c.dateFont.name
            p[Keys.DATE_SIZE] = c.dateSizeSp
            p[Keys.DATE_OPACITY] = c.dateOpacity
            p[Keys.DATE_COLOR] = c.dateColor
            p[Keys.DATE_X] = c.dateOffsetX
            p[Keys.DATE_Y] = c.dateOffsetY

            p[Keys.BATTERY_STYLE] = c.batteryStyle.name
            p[Keys.BATTERY_FONT] = c.batteryFont.name
            p[Keys.BATTERY_SIZE] = c.batterySizeSp
            p[Keys.BATTERY_OPACITY] = c.batteryOpacity
            p[Keys.BATTERY_COLOR] = c.batteryColor
            p[Keys.BATTERY_X] = c.batteryOffsetX
            p[Keys.BATTERY_Y] = c.batteryOffsetY

            p[Keys.OPENING_ANIM] = c.openingAnimation.name
            p[Keys.ANIM_SPEED] = c.animationSpeed
            if (c.customFontPath != null) p[Keys.CUSTOM_FONT_PATH] = c.customFontPath
            if (c.customFontName != null) p[Keys.CUSTOM_FONT_NAME] = c.customFontName

            p[Keys.TIME_LINE_HEIGHT] = c.timeLineHeight
            p[Keys.TIME_LETTER_SPACING] = c.timeLetterSpacing
            p[Keys.USE_24H_FORMAT] = c.use24HourFormat
            p[Keys.SHOW_AM_PM] = c.showAmPm
            p[Keys.DATE_LETTER_SPACING] = c.dateLetterSpacing
            p[Keys.BATTERY_GAP_DP] = c.batteryGapDp
            p[Keys.ELEMENT_PADDING_DP] = c.elementPaddingDp
            p[Keys.CONTENT_MARGIN_DP] = c.contentMarginDp

            p[Keys.HAS_CUSTOM_BG] = c.hasCustomBackground
            p[Keys.BG_FIT_MODE] = c.bgFitMode.name
            p[Keys.BG_ZOOM] = c.bgZoom
            p[Keys.BG_ROTATION] = c.bgRotation
            p[Keys.BG_PAN_X] = c.bgPanX
            p[Keys.BG_PAN_Y] = c.bgPanY
            p[Keys.BG_OPACITY] = c.bgOpacity
            p[Keys.BG_DIMMING] = c.bgDimming
            p[Keys.BG_BORDER_WIDTH] = c.bgBorderWidthDp
            p[Keys.BG_BORDER_COLOR] = c.bgBorderColor
            p[Keys.BG_BORDER_OPACITY] = c.bgBorderOpacity
            p[Keys.BG_BORDER_BLUR] = c.bgBorderBlur
            p[Keys.BG_CORNER_RADIUS] = c.bgCornerRadiusDp
            p[Keys.BG_FRAME_EFFECT] = c.bgFrameEffect.name
            p[Keys.BG_EDGE_FADE] = c.bgEdgeFadeStrength
            p[Keys.BG_FADE_LEFT] = c.bgFadeLeft
            p[Keys.BG_FADE_RIGHT] = c.bgFadeRight
            p[Keys.BG_FADE_TOP] = c.bgFadeTop
            p[Keys.BG_FADE_BOTTOM] = c.bgFadeBottom
            p[Keys.BG_VIGNETTE] = c.bgVignetteStrength
            p[Keys.BG_GRAYSCALE] = c.bgGrayscale
            p[Keys.BG_CROP_SHAPE] = c.bgCropShape.name
            p[Keys.BG_SHAPE_BLUR] = c.bgShapeBlurDp
            p[Keys.BG_BLUR_LEFT] = c.bgBlurLeft
            p[Keys.BG_BLUR_RIGHT] = c.bgBlurRight
            p[Keys.BG_BLUR_TOP] = c.bgBlurTop
            p[Keys.BG_BLUR_BOTTOM] = c.bgBlurBottom
            p[Keys.WIDGET_BG_ENABLED] = c.widgetBgEnabled
            p[Keys.WIDGET_BG_COLOR] = c.widgetBgColor
            p[Keys.WIDGET_BG_OPACITY] = c.widgetBgOpacity
            p[Keys.WIDGET_BG_CORNER] = c.widgetBgCornerRadiusDp
            p[Keys.TEXT_SHADOW_RADIUS] = c.textShadowRadiusDp
            p[Keys.TEXT_SHADOW_COLOR] = c.textShadowColor
            p[Keys.TEXT_SHADOW_OPACITY] = c.textShadowOpacity
            p[Keys.BG_VERSION] = c.bgVersion

            p[Keys.BTN1_ENABLED] = c.button1Enabled
            p[Keys.BTN1_ACTION] = c.button1Action.name
            p[Keys.BTN1_PKG] = c.button1Package
            p[Keys.BTN1_LABEL] = c.button1Label
            p[Keys.BTN1_ICON] = c.button1Icon.name
            p[Keys.BTN1_CORNER] = c.button1Corner.name
            p[Keys.BTN1_SIZE] = c.button1SizeDp
            p[Keys.BTN1_OPACITY] = c.button1Opacity
            p[Keys.BTN1_X] = c.button1OffsetX
            p[Keys.BTN1_Y] = c.button1OffsetY

            p[Keys.BTN2_ENABLED] = c.button2Enabled
            p[Keys.BTN2_ACTION] = c.button2Action.name
            p[Keys.BTN2_PKG] = c.button2Package
            p[Keys.BTN2_LABEL] = c.button2Label
            p[Keys.BTN2_ICON] = c.button2Icon.name
            p[Keys.BTN2_CORNER] = c.button2Corner.name
            p[Keys.BTN2_SIZE] = c.button2SizeDp
            p[Keys.BTN2_OPACITY] = c.button2Opacity
            p[Keys.BTN2_X] = c.button2OffsetX
            p[Keys.BTN2_Y] = c.button2OffsetY

            p[Keys.DRAG_THRESHOLD] = c.dragThresholdDp
            p[Keys.SHORTCUT_TRIGGER_MODE] = c.shortcutTriggerMode.name
            p[Keys.SHORTCUT_HOLD_TO_OPEN] = c.shortcutHoldToOpen
            p[Keys.SHORTCUT_HOLD_SECONDS] = c.shortcutHoldSeconds

            p[Keys.SINGLE_TAP] = c.singleTapAction.name
            p[Keys.SINGLE_TAP_PKG] = c.singleTapAppPackage
            p[Keys.DOUBLE_TAP] = c.doubleTapAction.name
            p[Keys.DOUBLE_TAP_PKG] = c.doubleTapAppPackage
            p[Keys.TRIPLE_TAP] = c.tripleTapAction.name
            p[Keys.TRIPLE_TAP_PKG] = c.tripleTapAppPackage
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T {
        if (name == null) return default
        return runCatching { enumValueOf<T>(name) }.getOrDefault(default)
    }
}
