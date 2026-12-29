package com.jsuyog.zflipcoverwidget.data

enum class CoverTheme(
    val displayName: String,
    val subtitle: String,
    val batteryDescription: String
) {
    MINIMAL("Minimal", "Thin white type", "Small icon & %"),
    BOLD_STACK("Bold Stack", "Hours over min", "Horizontal bar"),
    ANALOG("Analog", "Clock dial", "Ring around dial"),
    NEON("Neon", "Glowing digits", "Glowing capsule"),
    RETRO_FLIP("Retro Flip", "Flip-card digits", "Segmented cells"),
    FROSTED_CARD("Frosted Card", "Blurred panel", "Chip inside panel")
}

enum class ClockFontOption(val displayName: String) {
    SYSTEM("System Default"),
    SANS_LIGHT("Sans Light"),
    SANS_THIN("Sans Thin"),
    SANS_MEDIUM("Sans Medium"),
    SANS_CONDENSED("Condensed"),
    SANS_CONDENSED_BOLD("Condensed Bold"),
    SERIF("Serif Classic"),
    SERIF_LIGHT("Serif Light"),
    MONOSPACE("Monospace"),
    CASUAL("Casual"),
    CURSIVE("Script / Cursive"),
    ROUNDED_BOLD("Bold Display"),
    CUSTOM("Custom TTF / OTF")
}

enum class OpeningAnimation(val displayName: String) {
    NONE("None"),
    FADE("Fade"),
    SLIDE("Slide"),
    ZOOM("Zoom"),
    TYPEWRITER("Typewriter")
}

enum class BatteryStyle(val displayName: String) {
    ICON_PERCENT("Icon + %"),
    HORIZONTAL_BAR("Horizontal Bar"),
    RING("Dial Ring"),
    CAPSULE("Glowing Capsule"),
    SEGMENTED("Segmented Cells"),
    CHIP("Frosted Chip")
}

enum class BgFitMode(val displayName: String) {
    FILL("Fill"),
    FIT("Fit")
}

enum class FrameEffect(val displayName: String) {
    NONE("None"),
    POLAROID("Polaroid"),
    FILM_STRIP("Film Strip"),
    SOFT_GLOW("Soft Glow"),
    SHAPED_CUTOUT("Cutout"),
    LAYERED_PHOTO("Layered")
}

enum class ImageCropShape(val displayName: String) {
    SQUARE("Square"),
    CIRCLE("Circle"),
    HEART("Heart"),
    OVAL("Oval"),
    DIAMOND("Diamond"),
    HEXAGON("Hexagon"),
    STAR("Star")
}

enum class ButtonCorner(val displayName: String) {
    BOTTOM_LEFT("Bottom Left"),
    BOTTOM_RIGHT("Bottom Right")
}

enum class ShortcutIconType(val displayName: String) {
    CAMERA("Camera"),
    MUSIC("Music"),
    FLASHLIGHT("Flashlight"),
    PHONE("Phone"),
    MESSAGES("Messages"),
    MAPS("Maps"),
    CALENDAR("Calendar"),
    STAR("Star"),
    APP_ICON("App Icon"),
    CUSTOM_IMAGE("Custom")
}

enum class ShortcutTriggerMode(val displayName: String) {
    DRAG_INWARD("Drag Inward"),
    HOLD_TO_OPEN("Hold"),
    DOUBLE_TAP("Double Tap"),
    TRIPLE_TAP("Triple Tap")
}

enum class GestureAction(val displayName: String) {
    LOCK_SCREEN("Lock Screen"),
    OPEN_APP("Open App"),
    CAMERA("Camera"),
    ALARM("Alarm"),
    FLASHLIGHT("Flashlight"),
    NONE("None")
}

enum class AppThemeMode(val displayName: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System")
}

data class WidgetConfig(
    val onboardingComplete: Boolean = false,
    val overlayEnabled: Boolean = true,
    val theme: CoverTheme = CoverTheme.MINIMAL,
    val appThemeMode: AppThemeMode = AppThemeMode.LIGHT,

    // Independent visibility toggles
    val showTime: Boolean = true,
    val showDate: Boolean = true,
    val showBattery: Boolean = true,

    // Time typography & position
    val timeFont: ClockFontOption = ClockFontOption.SYSTEM,
    val timeSizeSp: Float = 62f,
    val timeOpacity: Float = 1f,
    val timeColor: Long = 0xFFFFFFFFL,
    val timeOffsetX: Float = 0f,
    val timeOffsetY: Float = -0.10f,
    val use24HourFormat: Boolean = true,
    val showAmPm: Boolean = false,

    // Date typography & position
    val dateFont: ClockFontOption = ClockFontOption.SYSTEM,
    val dateSizeSp: Float = 15f,
    val dateOpacity: Float = 0.92f,
    val dateColor: Long = 0xFFE5E7EBL,
    val dateOffsetX: Float = 0f,
    val dateOffsetY: Float = 0.04f,

    // Battery styling & position
    val batteryStyle: BatteryStyle = BatteryStyle.ICON_PERCENT,
    val batteryFont: ClockFontOption = ClockFontOption.SYSTEM,
    val batterySizeSp: Float = 13f,
    val batteryOpacity: Float = 0.90f,
    val batteryColor: Long = 0xFFD1D5DBL,
    val batteryOffsetX: Float = 0f,
    val batteryOffsetY: Float = 0.14f,

    // Opening animation
    val openingAnimation: OpeningAnimation = OpeningAnimation.FADE,
    val animationSpeed: Float = 1.0f,
    val customFontPath: String? = null,
    val customFontName: String? = null,

    // Typography spacing, padding & margin controls
    val timeLineHeight: Float = 0.88f,
    val timeLetterSpacing: Float = -0.02f,
    val dateLetterSpacing: Float = 0f,
    val batteryGapDp: Float = 4f,
    val elementPaddingDp: Float = 0f,
    val contentMarginDp: Float = 12f,

    // Background editor
    val hasCustomBackground: Boolean = false,
    val bgFitMode: BgFitMode = BgFitMode.FILL,
    val bgZoom: Float = 1.0f,
    val bgRotation: Float = 0f,
    val bgPanX: Float = 0f,
    val bgPanY: Float = 0f,
    val bgOpacity: Float = 1.0f,
    val bgDimming: Float = 0.22f,
    val bgBorderWidthDp: Float = 0f,
    val bgBorderColor: Long = 0xFF8B5CF6L,
    val bgBorderOpacity: Float = 1.0f,
    val bgBorderBlur: Float = 0f,
    val bgCornerRadiusDp: Float = 24f,
    val bgFrameEffect: FrameEffect = FrameEffect.NONE,
    val bgEdgeFadeStrength: Float = 0f,
    val bgFadeLeft: Boolean = true,
    val bgFadeRight: Boolean = true,
    val bgFadeTop: Boolean = true,
    val bgFadeBottom: Boolean = true,
    val bgVignetteStrength: Float = 0f,
    val bgGrayscale: Boolean = false,
    val bgCropShape: ImageCropShape = ImageCropShape.SQUARE,
    val bgShapeBlurDp: Float = 0f,
    val bgBlurLeft: Boolean = true,
    val bgBlurRight: Boolean = true,
    val bgBlurTop: Boolean = true,
    val bgBlurBottom: Boolean = true,

    // Solid/tinted Widget Background (Samsung-style behind the image/clock)
    val widgetBgEnabled: Boolean = false,
    val widgetBgColor: Long = 0xFF0E1014L,
    val widgetBgOpacity: Float = 0.72f,
    val widgetBgCornerRadiusDp: Float = 28f,

    // Text Shadow controls (blur radius, opacity, color)
    val textShadowRadiusDp: Float = 8f,
    val textShadowColor: Long = 0xFF000000L,
    val textShadowOpacity: Float = 0.58f,

    // Live preview aspect ratio toggle (4x4 vs 4x2)
    val previewMode4x2: Boolean = false,

    // Floating shortcuts (independently movable anywhere on widget!)
    val button1Enabled: Boolean = true,
    val button1Action: GestureAction = GestureAction.OPEN_APP,
    val button1Package: String = "",
    val button1Label: String = "Camera",
    val button1Icon: ShortcutIconType = ShortcutIconType.CAMERA,
    val button1Corner: ButtonCorner = ButtonCorner.BOTTOM_LEFT,
    val button1SizeDp: Float = 46f,
    val button1Opacity: Float = 0.92f,
    val button1OffsetX: Float = -0.72f,
    val button1OffsetY: Float = 0.72f,

    val button2Enabled: Boolean = true,
    val button2Action: GestureAction = GestureAction.OPEN_APP,
    val button2Package: String = "",
    val button2Label: String = "Music",
    val button2Icon: ShortcutIconType = ShortcutIconType.MUSIC,
    val button2Corner: ButtonCorner = ButtonCorner.BOTTOM_RIGHT,
    val button2SizeDp: Float = 46f,
    val button2Opacity: Float = 0.92f,
    val button2OffsetX: Float = 0.72f,
    val button2OffsetY: Float = 0.72f,

    val dragThresholdDp: Float = 52f,
    val shortcutTriggerMode: ShortcutTriggerMode = ShortcutTriggerMode.DRAG_INWARD,
    val shortcutHoldToOpen: Boolean = false,
    val shortcutHoldSeconds: Float = 3f,

    // Gestures
    val singleTapAction: GestureAction = GestureAction.ALARM,
    val singleTapAppPackage: String = "",
    val doubleTapAction: GestureAction = GestureAction.LOCK_SCREEN,
    val doubleTapAppPackage: String = "",
    val tripleTapAction: GestureAction = GestureAction.NONE,
    val tripleTapAppPackage: String = "",

    // Timestamp to trigger widget refresh when background image changes
    val bgVersion: Long = 0L
) {
    fun withThemePreset(newTheme: CoverTheme): WidgetConfig {
        return when (newTheme) {
            CoverTheme.MINIMAL -> copy(
                theme = newTheme,
                timeFont = ClockFontOption.SANS_LIGHT,
                timeSizeSp = 64f,
                timeColor = 0xFFFFFFFFL,
                dateColor = 0xFFE5E7EBL,
                batteryStyle = BatteryStyle.ICON_PERCENT,
                batteryColor = 0xFFD1D5DBL,
                timeOffsetX = 0f,
                timeOffsetY = -0.10f,
                dateOffsetX = 0f,
                dateOffsetY = 0.04f,
                batteryOffsetX = 0f,
                batteryOffsetY = 0.14f
            )
            CoverTheme.BOLD_STACK -> copy(
                theme = newTheme,
                timeFont = ClockFontOption.ROUNDED_BOLD,
                timeSizeSp = 74f,
                timeColor = 0xFFFFFFFFL,
                dateColor = 0xFFC4B5FDL,
                batteryStyle = BatteryStyle.HORIZONTAL_BAR,
                batteryColor = 0xFFA78BFAL,
                timeOffsetX = 0f,
                timeOffsetY = -0.12f,
                dateOffsetX = 0f,
                dateOffsetY = 0.16f,
                batteryOffsetX = 0f,
                batteryOffsetY = 0.25f
            )
            CoverTheme.ANALOG -> copy(
                theme = newTheme,
                timeFont = ClockFontOption.SYSTEM,
                timeSizeSp = 60f,
                timeColor = 0xFFF8FAFC,
                dateColor = 0xFFCBD5E1L,
                batteryStyle = BatteryStyle.RING,
                batteryColor = 0xFF38BDF8L,
                timeOffsetX = 0f,
                timeOffsetY = -0.05f,
                dateOffsetX = 0f,
                dateOffsetY = 0.18f,
                batteryOffsetX = 0f,
                batteryOffsetY = 0.25f
            )
            CoverTheme.NEON -> copy(
                theme = newTheme,
                timeFont = ClockFontOption.MONOSPACE,
                timeSizeSp = 56f,
                timeColor = 0xFF22D3EEL,
                dateColor = 0xFFE879F9L,
                batteryStyle = BatteryStyle.CAPSULE,
                batteryColor = 0xFF22D3EEL,
                timeOffsetX = 0f,
                timeOffsetY = -0.09f,
                dateOffsetX = 0f,
                dateOffsetY = 0.05f,
                batteryOffsetX = 0f,
                batteryOffsetY = 0.16f
            )
            CoverTheme.RETRO_FLIP -> copy(
                theme = newTheme,
                timeFont = ClockFontOption.ROUNDED_BOLD,
                timeSizeSp = 52f,
                timeColor = 0xFFFDE68AL,
                dateColor = 0xFFE5E7EBL,
                batteryStyle = BatteryStyle.SEGMENTED,
                batteryColor = 0xFFFBBF24L,
                timeOffsetX = 0f,
                timeOffsetY = -0.10f,
                dateOffsetX = 0f,
                dateOffsetY = 0.06f,
                batteryOffsetX = 0f,
                batteryOffsetY = 0.16f
            )
            CoverTheme.FROSTED_CARD -> copy(
                theme = newTheme,
                timeFont = ClockFontOption.SYSTEM,
                timeSizeSp = 54f,
                timeColor = 0xFFFFFFFFL,
                dateColor = 0xFFE2E8F0L,
                batteryStyle = BatteryStyle.CHIP,
                batteryColor = 0xFFDDD6FEL,
                timeOffsetX = 0f,
                timeOffsetY = -0.08f,
                dateOffsetX = 0f,
                dateOffsetY = 0.05f,
                batteryOffsetX = 0f,
                batteryOffsetY = 0.15f
            )
        }
    }
}

data class BatteryState(
    val level: Int = 84,
    val isCharging: Boolean = false
)
