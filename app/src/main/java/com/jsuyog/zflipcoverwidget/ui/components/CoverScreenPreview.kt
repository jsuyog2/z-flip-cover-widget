package com.jsuyog.zflipcoverwidget.ui.components

import android.graphics.Bitmap
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jsuyog.zflipcoverwidget.data.BatteryState
import com.jsuyog.zflipcoverwidget.data.BatteryStyle
import com.jsuyog.zflipcoverwidget.data.BgFitMode
import com.jsuyog.zflipcoverwidget.data.ButtonCorner
import com.jsuyog.zflipcoverwidget.data.CoverTheme
import com.jsuyog.zflipcoverwidget.data.FrameEffect
import com.jsuyog.zflipcoverwidget.data.GestureAction
import com.jsuyog.zflipcoverwidget.data.OpeningAnimation
import com.jsuyog.zflipcoverwidget.data.ShortcutIconType
import com.jsuyog.zflipcoverwidget.data.StorageHelper
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CoverScreenPreview(
    config: WidgetConfig,
    battery: BatteryState = BatteryState(84, false),
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
    showDeviceFrame: Boolean = true,
    allowElementDrag: Boolean = false,
    allowShortcutDrag: Boolean = false,
    liveBackgroundEdit: Boolean = true,
    aspectRatio: Float = 1.0f,
    animationTrigger: Int = 0,
    onElementDrag: ((target: String, offsetX: Float, offsetY: Float) -> Unit)? = null,
    onTimeDateTap: (() -> Unit)? = null,
    onDoubleTap: (() -> Unit)? = null,
    onTripleTap: (() -> Unit)? = null,
    onShortcutLaunch: ((slot: Int) -> Unit)? = null,
    onShortcutHint: ((slot: Int) -> Unit)? = null
) {
    val context = LocalContext.current

    // Load RAW image when live editing so zoom/rotate/pan/dim/border/frame update INSTANTLY!
    val bgBitmap: Bitmap? = remember(config.hasCustomBackground, config.bgVersion, liveBackgroundEdit) {
        if (!config.hasCustomBackground) null
        else if (liveBackgroundEdit) {
            StorageHelper.loadRawBackground(context) ?: StorageHelper.loadFlattenedBackground(context, 760)
        } else {
            StorageHelper.loadFlattenedBackground(context, 760) ?: StorageHelper.loadRawBackground(context)
        }
    }

    val now = remember { Date() }
    val hourStr = remember(config.use24HourFormat) {
        val pattern = if (config.use24HourFormat) "HH" else "hh"
        SimpleDateFormat(pattern, Locale.getDefault()).format(now)
    }
    val minStr = remember { SimpleDateFormat("mm", Locale.getDefault()).format(now) }
    val amPmSuffix = remember(config.use24HourFormat, config.showAmPm) {
        if (!config.use24HourFormat && config.showAmPm) {
            " " + SimpleDateFormat("a", Locale.getDefault()).format(now)
        } else ""
    }
    val timeText = "$hourStr:$minStr$amPmSuffix"
    val dateText = remember { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now) }

    // Keep latest offsets & callback inside pointerInput(Unit) so dragging NEVER cancels mid-gesture!
    val latestConfig by rememberUpdatedState(config)
    val latestOnDrag by rememberUpdatedState(onElementDrag)

    var activeDragTarget by remember { mutableStateOf<String?>(null) }

    // Text & widget animations completely disabled
    val animAlpha = 1f
    val animScale = 1f
    val animOffsetYDp = 0f
    val displayedTime = timeText

    // Multi-tap detector state
    var tapCount by remember { mutableStateOf(0) }
    var lastTapTime by remember { mutableLongStateOf(0L) }
    LaunchedEffect(tapCount, lastTapTime) {
        if (tapCount == 2) {
            if (config.tripleTapAction == GestureAction.NONE) {
                onDoubleTap?.invoke()
                tapCount = 0
            } else {
                delay(320L)
                if (tapCount == 2) {
                    onDoubleTap?.invoke()
                    tapCount = 0
                }
            }
        } else if (tapCount >= 3) {
            onTripleTap?.invoke()
            tapCount = 0
        } else if (tapCount == 1) {
            delay(400L)
            if (tapCount == 1) tapCount = 0
        }
    }

    val outerShape = RoundedCornerShape(if (showDeviceFrame) 24.dp else 14.dp)

    Box(
        modifier = modifier
            .aspectRatio(aspectRatio)
            .clip(outerShape)
            .background(if (showDeviceFrame) Color(0xFF0A0C12) else Color.Transparent)
            .then(
                if (showDeviceFrame) {
                    Modifier.border(2.dp, Color(0xFF2D3348), outerShape)
                } else Modifier
            )
            .padding(if (showDeviceFrame) 6.dp else 0.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(if (showDeviceFrame) 18.dp else 12.dp))
                .pointerInput(interactive, config.tripleTapAction) {
                    if (!interactive) return@pointerInput
                    detectTapGestures {
                        val t = System.currentTimeMillis()
                        if (t - lastTapTime > 420L) tapCount = 1 else tapCount += 1
                        lastTapTime = t
                    }
                }
        ) {
            val boxW = constraints.maxWidth.toFloat()
            val boxH = constraints.maxHeight.toFloat()
            val isWide = boxW > boxH * 1.4f
            val scaleFactor = (minOf(boxW, boxH) / 748f).coerceIn(0.08f, 1.8f)

            // 0. Optional solid/tinted Widget Background (Samsung-style, behind image & clock)
            if (config.widgetBgEnabled && config.widgetBgOpacity > 0.01f) {
                val bgCornerDp = with(LocalDensity.current) {
                    (config.widgetBgCornerRadiusDp * scaleFactor * 1.8f).toDp()
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(bgCornerDp))
                        .background(
                            Color(config.widgetBgColor).copy(alpha = config.widgetBgOpacity.coerceIn(0f, 1f))
                        )
                )
            }

            // 1. Live Background Photo Layer (supports instant edits!)
            if (bgBitmap != null) {
                LiveStyledBackgroundImage(
                    bitmap = bgBitmap,
                    config = config,
                    scaleFactor = scaleFactor,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (!config.widgetBgEnabled) {
                DefaultMountainDuskWallpaper(
                    dimming = config.bgDimming,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Frosted Card panel theme backdrop
            if (config.theme == CoverTheme.FROSTED_CARD && (config.showTime || config.showDate || config.showBattery)) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (boxH * -0.02f).roundToInt().dp / LocalDensity.current.density)
                        .fillMaxWidth(0.76f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0x521E293B))
                        .border(1.dp, Color(0x45FFFFFF), RoundedCornerShape(18.dp))
                        .padding(vertical = 20.dp, horizontal = 14.dp)
                ) {
                    Spacer(Modifier.height(54.dp))
                }
            }

            // 2. Center snap crosshair while actively dragging
            if (allowElementDrag && activeDragTarget != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLine(
                        color = Color(0x99A78BFA),
                        start = Offset(size.width / 2f, 0f),
                        end = Offset(size.width / 2f, size.height),
                        strokeWidth = 2f
                    )
                    drawLine(
                        color = Color(0x66A78BFA),
                        start = Offset(0f, size.height / 2f),
                        end = Offset(size.width, size.height / 2f),
                        strokeWidth = 1.5f
                    )
                }
            }

            // Helper modifier for drag outline cue
            fun dragCueModifier(isActive: Boolean): Modifier = if (allowElementDrag) {
                Modifier
                    .border(
                        width = if (isActive) 1.5.dp else 0.8.dp,
                        color = if (isActive) Color(0xFFA78BFA) else Color(0x55FFFFFF),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            } else Modifier

            // 3. Time Element (Analog dial or Digital)
            if (config.theme == CoverTheme.ANALOG && config.showTime) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset {
                            IntOffset(
                                (config.timeOffsetX * boxW * 0.45f).roundToInt(),
                                (config.timeOffsetY * boxH * 0.45f + animOffsetYDp * scaleFactor).roundToInt()
                            )
                        }
                        .alpha(config.timeOpacity * animAlpha)
                        .scale(animScale)
                        .then(dragCueModifier(activeDragTarget == "time"))
                        .then(
                            if (allowElementDrag) {
                                Modifier.pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { activeDragTarget = "time" },
                                        onDragEnd = { activeDragTarget = null },
                                        onDragCancel = { activeDragTarget = null }
                                    ) { change, drag ->
                                        change.consume()
                                        val c = latestConfig
                                        var nx = (c.timeOffsetX + drag.x / (boxW * 0.45f)).coerceIn(-0.85f, 0.85f)
                                        val ny = (c.timeOffsetY + drag.y / (boxH * 0.45f)).coerceIn(-0.85f, 0.85f)
                                        if (abs(nx) < 0.03f) nx = 0f
                                        latestOnDrag?.invoke("time", nx, ny)
                                    }
                                }
                            } else if (interactive) {
                                Modifier.pointerInput(Unit) { detectTapGestures { onTimeDateTap?.invoke() } }
                            } else Modifier
                        )
                ) {
                    AnalogClockDial(
                        batteryLevel = if (config.showBattery) battery.level else null,
                        dialColor = Color(config.timeColor),
                        ringColor = Color(config.batteryColor),
                        sizeDp = (config.timeSizeSp * 2.2f * scaleFactor).coerceIn(54f, 155f)
                    )
                }
            } else if (config.showTime) {
                val timeFontFamily = resolveFontFamily(config.timeFont, config.customFontPath)
                val timeFontWeight = resolveFontWeight(config.timeFont)
                val neonGlow = config.theme == CoverTheme.NEON
                val density = LocalDensity.current
                val timePx = (config.timeSizeSp * scaleFactor * 2.65f)
                    .coerceIn((if (isWide) 16f else 20f) * scaleFactor, boxH * (if (isWide) 0.36f else 0.34f))
                val timeSp = with(density) { (timePx / fontScale).toSp() }
                val shadowBlur = config.textShadowRadiusDp * scaleFactor * 1.4f
                val shadowCol = Color(config.textShadowColor).copy(alpha = config.textShadowOpacity.coerceIn(0f, 1f))
                val timeStyle = TextStyle(
                    fontFamily = timeFontFamily,
                    fontWeight = timeFontWeight,
                    fontSize = timeSp,
                    color = Color(config.timeColor),
                    letterSpacing = timeSp * (if (config.theme == CoverTheme.NEON) 0.08f else config.timeLetterSpacing),
                    shadow = if (neonGlow) {
                        Shadow(color = Color(config.timeColor).copy(alpha = 0.85f), offset = Offset.Zero, blurRadius = 20f * scaleFactor)
                    } else if (shadowBlur > 0.2f && config.textShadowOpacity > 0.01f) {
                        Shadow(color = shadowCol, offset = Offset(0f, 3f * scaleFactor), blurRadius = shadowBlur)
                    } else Shadow()
                )

                val txPx = (config.timeOffsetX * boxW * 0.45f).roundToInt()
                val tyPx = (config.timeOffsetY * boxH * 0.45f).roundToInt()

                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset { IntOffset(txPx, tyPx) }
                        .alpha(config.timeOpacity)
                        .padding((config.elementPaddingDp * scaleFactor).dp)
                        .then(dragCueModifier(activeDragTarget == "time"))
                        .then(
                            if (allowElementDrag) {
                                Modifier.pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { activeDragTarget = "time" },
                                        onDragEnd = { activeDragTarget = null },
                                        onDragCancel = { activeDragTarget = null }
                                    ) { change, drag ->
                                        change.consume()
                                        val c = latestConfig
                                        var nx = (c.timeOffsetX + drag.x / (boxW * 0.45f)).coerceIn(-0.85f, 0.85f)
                                        val ny = (c.timeOffsetY + drag.y / (boxH * 0.45f)).coerceIn(-0.85f, 0.85f)
                                        if (abs(nx) < 0.03f) nx = 0f
                                        latestOnDrag?.invoke("time", nx, ny)
                                    }
                                }
                            } else if (interactive) {
                                Modifier.pointerInput(Unit) { detectTapGestures { onTimeDateTap?.invoke() } }
                            } else Modifier
                        )
                ) {
                    when (config.theme) {
                        CoverTheme.BOLD_STACK -> {
                            Text(
                                text = "$hourStr\n$minStr",
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                style = timeStyle.copy(
                                    fontSize = timeSp * 0.85f,
                                    lineHeight = timeSp * 0.85f * config.timeLineHeight,
                                    platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
                                )
                            )
                        }
                        CoverTheme.RETRO_FLIP -> {
                            Row(horizontalArrangement = Arrangement.spacedBy((6f * scaleFactor).dp)) {
                                FlipDigitCard(hourStr, Color(config.timeColor), scaleFactor)
                                FlipDigitCard(minStr, Color(config.timeColor), scaleFactor)
                            }
                        }
                        else -> Text(displayedTime, style = timeStyle, maxLines = 1, softWrap = false)
                    }
                }
            }

            // 4. Date Element (smooth drag using pointerInput(Unit)!)
            if (config.showDate) {
                val dateFontFamily = resolveFontFamily(config.dateFont, config.customFontPath)
                val dxPx = (config.dateOffsetX * boxW * 0.45f).roundToInt()
                val dyPx = (config.dateOffsetY * boxH * 0.45f).roundToInt()
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset { IntOffset(dxPx, dyPx) }
                        .alpha(config.dateOpacity)
                        .then(dragCueModifier(activeDragTarget == "date"))
                        .then(
                            if (allowElementDrag) {
                                Modifier.pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { activeDragTarget = "date" },
                                        onDragEnd = { activeDragTarget = null },
                                        onDragCancel = { activeDragTarget = null }
                                    ) { change, drag ->
                                        change.consume()
                                        val c = latestConfig
                                        var nx = (c.dateOffsetX + drag.x / (boxW * 0.45f)).coerceIn(-0.85f, 0.85f)
                                        val ny = (c.dateOffsetY + drag.y / (boxH * 0.45f)).coerceIn(-0.85f, 0.85f)
                                        if (abs(nx) < 0.03f) nx = 0f
                                        latestOnDrag?.invoke("date", nx, ny)
                                    }
                                }
                            } else if (interactive) {
                                Modifier.pointerInput(Unit) { detectTapGestures { onTimeDateTap?.invoke() } }
                            } else Modifier
                        )
                ) {
                    val density = LocalDensity.current
                    val datePx = (config.dateSizeSp * scaleFactor * 2.4f)
                        .coerceIn(7f * scaleFactor, 64f * scaleFactor / 1.203f)
                    val dateSp = with(density) { (datePx / fontScale).toSp() }
                    val shadowBlur = config.textShadowRadiusDp * scaleFactor * 1.1f
                    val shadowCol = Color(config.textShadowColor).copy(alpha = config.textShadowOpacity.coerceIn(0f, 1f))
                    Text(
                        text = dateText,
                        maxLines = 1,
                        softWrap = false,
                        style = TextStyle(
                            fontFamily = dateFontFamily,
                            fontSize = dateSp,
                            letterSpacing = dateSp * config.dateLetterSpacing,
                            fontWeight = FontWeight.Normal,
                            color = Color(config.dateColor),
                            shadow = if (shadowBlur > 0.2f && config.textShadowOpacity > 0.01f) {
                                Shadow(color = shadowCol, offset = Offset(0f, 2f * scaleFactor), blurRadius = shadowBlur)
                            } else Shadow()
                        )
                    )
                }
            }

            // 5. Battery Element (ALWAYS draggable when visible & not baked into Analog dial ring!)
            if (config.showBattery && !(config.theme == CoverTheme.ANALOG && config.batteryStyle == BatteryStyle.RING)) {
                val bxPx = (config.batteryOffsetX * boxW * 0.45f).roundToInt()
                val byPx = (config.batteryOffsetY * boxH * 0.45f).roundToInt()
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset { IntOffset(bxPx, byPx) }
                        .alpha(config.batteryOpacity)
                        .padding((config.elementPaddingDp * scaleFactor).dp)
                        .then(dragCueModifier(activeDragTarget == "battery"))
                        .then(
                            if (allowElementDrag) {
                                Modifier.pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { activeDragTarget = "battery" },
                                        onDragEnd = { activeDragTarget = null },
                                        onDragCancel = { activeDragTarget = null }
                                    ) { change, drag ->
                                        change.consume()
                                        val c = latestConfig
                                        var nx = (c.batteryOffsetX + drag.x / (boxW * 0.45f)).coerceIn(-0.85f, 0.85f)
                                        val ny = (c.batteryOffsetY + drag.y / (boxH * 0.45f)).coerceIn(-0.85f, 0.85f)
                                        if (abs(nx) < 0.03f) nx = 0f
                                        latestOnDrag?.invoke("battery", nx, ny)
                                    }
                                }
                            } else Modifier
                        )
                ) {
                    val battFontFamily = resolveFontFamily(config.batteryFont, config.customFontPath)
                    val density = LocalDensity.current
                    val battPx = (config.batterySizeSp * scaleFactor * 2.3f)
                        .coerceIn(16f * scaleFactor / 1.203f, 52f * scaleFactor / 1.203f)
                    val battSp = with(density) { (battPx / fontScale).toSp() }
                    val battGapDp = with(density) { (config.batteryGapDp * scaleFactor * 2.2f).toDp() }
                    BatteryIndicatorView(
                        battery = battery,
                        style = config.batteryStyle,
                        color = Color(config.batteryColor),
                        fontSize = battSp,
                        fontFamily = battFontFamily,
                        gapDp = battGapDp,
                        scaleFactor = scaleFactor
                    )
                }
            }

            // 6. Floating Shortcut Buttons (independently movable anywhere on widget!)
            if (config.button1Enabled) {
                DraggableFloatingShortcut(
                    icon = config.button1Icon,
                    offsetX = config.button1OffsetX,
                    offsetY = config.button1OffsetY,
                    boxW = boxW,
                    boxH = boxH,
                    sizeDp = (config.button1SizeDp * scaleFactor * 1.45f).coerceIn(24f, 52f),
                    opacity = config.button1Opacity,
                    dragThresholdPx = config.dragThresholdDp * LocalDensity.current.density * scaleFactor * 1.25f,
                    triggerMode = config.shortcutTriggerMode,
                    holdDurationMs = (config.shortcutHoldSeconds.coerceIn(1f, 10f) * 1000f).toLong(),
                    allowReposition = allowShortcutDrag,
                    interactive = interactive && !allowElementDrag && !allowShortcutDrag,
                    onReposition = { nx, ny -> latestOnDrag?.invoke("button1", nx, ny) },
                    onLaunch = { onShortcutLaunch?.invoke(1) },
                    onHint = { onShortcutHint?.invoke(1) }
                )
            }
            if (config.button2Enabled) {
                DraggableFloatingShortcut(
                    icon = config.button2Icon,
                    offsetX = config.button2OffsetX,
                    offsetY = config.button2OffsetY,
                    boxW = boxW,
                    boxH = boxH,
                    sizeDp = (config.button2SizeDp * scaleFactor * 1.45f).coerceIn(24f, 52f),
                    opacity = config.button2Opacity,
                    dragThresholdPx = config.dragThresholdDp * LocalDensity.current.density * scaleFactor * 1.25f,
                    triggerMode = config.shortcutTriggerMode,
                    holdDurationMs = (config.shortcutHoldSeconds.coerceIn(1f, 10f) * 1000f).toLong(),
                    allowReposition = allowShortcutDrag,
                    interactive = interactive && !allowElementDrag && !allowShortcutDrag,
                    onReposition = { nx, ny -> latestOnDrag?.invoke("button2", nx, ny) },
                    onLaunch = { onShortcutLaunch?.invoke(2) },
                    onHint = { onShortcutHint?.invoke(2) }
                )
            }

            // 7. Authentic Galaxy Z Flip dual camera cutout notch at top-left
            if (showDeviceFrame) {
                ZFlipCameraCutoutOverlay()
            }
        }
    }
}

@Composable
private fun LiveStyledBackgroundImage(
    bitmap: Bitmap,
    config: WidgetConfig,
    scaleFactor: Float,
    modifier: Modifier = Modifier
) {
    val cornerDp = if (config.bgFrameEffect == FrameEffect.SHAPED_CUTOUT) {
        (56f * scaleFactor).dp
    } else {
        (config.bgCornerRadiusDp * scaleFactor).dp
    }

    val outerBg = when (config.bgFrameEffect) {
        FrameEffect.POLAROID -> Color(0xFFF5F5F4)
        FrameEffect.FILM_STRIP -> Color(0xFF111318)
        else -> Color.Transparent
    }

    val padStart = when (config.bgFrameEffect) {
        FrameEffect.POLAROID -> (18f * scaleFactor).dp
        FrameEffect.FILM_STRIP -> (30f * scaleFactor).dp
        FrameEffect.SOFT_GLOW, FrameEffect.SHAPED_CUTOUT -> (12f * scaleFactor).dp
        FrameEffect.LAYERED_PHOTO -> (20f * scaleFactor).dp
        FrameEffect.NONE -> 0.dp
    }
    val padBottom = if (config.bgFrameEffect == FrameEffect.POLAROID) (56f * scaleFactor).dp else padStart
    val padTop = if (config.bgFrameEffect == FrameEffect.POLAROID) (18f * scaleFactor).dp else padStart

    Box(
        modifier = modifier
            .background(outerBg)
    ) {
        // Film strip sprocket holes
        if (config.bgFrameEffect == FrameEffect.FILM_STRIP) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val holeW = size.width * 0.04f
                val holeH = size.height * 0.055f
                var y = size.height * 0.05f
                while (y < size.height * 0.92f) {
                    drawRoundRect(
                        color = Color(0xFFE5E7EB),
                        topLeft = Offset(size.width * 0.02f, y),
                        size = Size(holeW, holeH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
                    )
                    drawRoundRect(
                        color = Color(0xFFE5E7EB),
                        topLeft = Offset(size.width * 0.94f, y),
                        size = Size(holeW, holeH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
                    )
                    y += size.height * 0.11f
                }
            }
        }

        // Layered photo stacked accent cards
        if (config.bgFrameEffect == FrameEffect.LAYERED_PHOTO) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padStart)
                    .graphicsLayer { rotationZ = -5f }
                    .clip(RoundedCornerShape(cornerDp))
                    .background(Color(0x558B5CF6))
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padStart)
                    .graphicsLayer { rotationZ = 4f }
                    .clip(RoundedCornerShape(cornerDp))
                    .background(Color(0x4538BDF8))
            )
        }

        val borderAlpha = config.bgBorderOpacity.coerceIn(0f, 1f)
        val borderColor = Color(config.bgBorderColor).copy(alpha = borderAlpha)
        val borderWidthDp = (config.bgBorderWidthDp * scaleFactor).dp

        // Actual photo with instant zoom / rotate / pan / opacity / dimming / grayscale / vignette / edge fade!
        val fade = config.bgEdgeFadeStrength.coerceIn(0f, 1f)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = padStart, end = padStart, top = padTop, bottom = padBottom)
                .clip(RoundedCornerShape(cornerDp))
        ) {
            val w = constraints.maxWidth.toFloat()
            val h = constraints.maxHeight.toFloat()

            val srcW = bitmap.width.toFloat().coerceAtLeast(1f)
            val srcH = bitmap.height.toFloat().coerceAtLeast(1f)
            val baseScale = if (config.bgFitMode == BgFitMode.FILL) {
                maxOf(w / srcW, h / srcH)
            } else {
                minOf(w / srcW, h / srcH)
            }
            val finalScale = baseScale * config.bgZoom
            val drawCx = w / 2f + config.bgPanX * w * 0.45f
            val drawCy = h / 2f + config.bgPanY * h * 0.45f
            val drawnW = srcW * finalScale
            val drawnH = srcH * finalScale
            val drawnRect = android.graphics.RectF(
                (drawCx - drawnW / 2f).coerceAtLeast(0f),
                (drawCy - drawnH / 2f).coerceAtLeast(0f),
                (drawCx + drawnW / 2f).coerceAtMost(w),
                (drawCy + drawnH / 2f).coerceAtMost(h)
            )
            val effW = drawnRect.width().coerceAtLeast(1f)
            val effH = drawnRect.height().coerceAtLeast(1f)

            val grayFilter = remember(config.bgGrayscale) {
                if (config.bgGrayscale) {
                    androidx.compose.ui.graphics.ColorFilter.colorMatrix(
                        androidx.compose.ui.graphics.ColorMatrix().apply { setToSaturation(0f) }
                    )
                } else null
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen)
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Cover background",
                    contentScale = if (config.bgFitMode == BgFitMode.FILL) ContentScale.Crop else ContentScale.Fit,
                    colorFilter = grayFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = config.bgZoom
                            scaleY = config.bgZoom
                            rotationZ = config.bgRotation
                            translationX = config.bgPanX * w * 0.45f
                            translationY = config.bgPanY * h * 0.45f
                            alpha = config.bgOpacity.coerceIn(0f, 1f)
                        }
                )

                // Live dimming scrim confined to actual photo bounds
                if (config.bgDimming > 0f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            color = Color.Black.copy(alpha = config.bgDimming.coerceIn(0f, 0.85f)),
                            topLeft = Offset(drawnRect.left, drawnRect.top),
                            size = Size(effW, effH)
                        )
                    }
                }

                // Live radial vignette centered on actual photo bounds
                if (config.bgVignetteStrength > 0.01f) {
                    val vigAlpha = config.bgVignetteStrength.coerceIn(0f, 0.85f)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.radialGradient(
                                0.42f to Color.Transparent,
                                1f to Color.Black.copy(alpha = vigAlpha),
                                center = Offset(drawnRect.centerX(), drawnRect.centerY()),
                                radius = maxOf(effW, effH) * 0.62f
                            ),
                            topLeft = Offset(drawnRect.left, drawnRect.top),
                            size = Size(effW, effH)
                        )
                    }
                }

                // Real-time Edge Feather / Merge applied directly to the ACTUAL photo borders (drawnRect)
                if (fade > 0.01f) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val bm = androidx.compose.ui.graphics.BlendMode.DstIn
                        val softIn = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.14f),
                            Color.Black.copy(alpha = 0.56f),
                            Color.Black
                        )
                        val softOut = listOf(
                            Color.Black,
                            Color.Black.copy(alpha = 0.56f),
                            Color.Black.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                        if (config.bgFadeLeft) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    0f to softIn[0],
                                    0.25f to softIn[1],
                                    0.62f to softIn[2],
                                    1f to softIn[3],
                                    startX = drawnRect.left,
                                    endX = drawnRect.left + effW * fade
                                ),
                                blendMode = bm
                            )
                        }
                        if (config.bgFadeRight) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    0f to softOut[0],
                                    0.38f to softOut[1],
                                    0.75f to softOut[2],
                                    1f to softOut[3],
                                    startX = drawnRect.right - effW * fade,
                                    endX = drawnRect.right
                                ),
                                blendMode = bm
                            )
                        }
                        if (config.bgFadeTop) {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    0f to softIn[0],
                                    0.25f to softIn[1],
                                    0.62f to softIn[2],
                                    1f to softIn[3],
                                    startY = drawnRect.top,
                                    endY = drawnRect.top + effH * fade
                                ),
                                blendMode = bm
                            )
                        }
                        if (config.bgFadeBottom) {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    0f to softOut[0],
                                    0.38f to softOut[1],
                                    0.75f to softOut[2],
                                    1f to softOut[3],
                                    startY = drawnRect.bottom - effH * fade,
                                    endY = drawnRect.bottom
                                ),
                                blendMode = bm
                            )
                        }
                    }
                }

                // Crop Shape + Directional Soft Edge Blur Mask on ACTUAL photo bounds (matches WidgetRenderer.kt!)
                val needsShapeMask = config.bgCropShape != com.jsuyog.zflipcoverwidget.data.ImageCropShape.SQUARE ||
                    config.bgShapeBlurDp > 0.5f
                if (needsShapeMask) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val crPx = cornerDp.toPx()
                        val blurPx = config.bgShapeBlurDp * scaleFactor * 2.4f
                        val maskBitmap = com.jsuyog.zflipcoverwidget.widget.ImageShapeHelper.createFeatheredMaskBitmap(
                            width = size.width.toInt().coerceAtLeast(1),
                            height = size.height.toInt().coerceAtLeast(1),
                            shape = config.bgCropShape,
                            rect = drawnRect,
                            cornerRadiusPx = crPx,
                            blurPx = blurPx,
                            blurLeft = config.bgBlurLeft,
                            blurRight = config.bgBlurRight,
                            blurTop = config.bgBlurTop,
                            blurBottom = config.bgBlurBottom
                        )
                        val maskPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                            xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN)
                        }
                        drawContext.canvas.nativeCanvas.drawBitmap(maskBitmap, 0f, 0f, maskPaint)
                        maskBitmap.recycle()
                    }
                }
            }
        }

        // Soft Glow frame ring
        if (config.bgFrameEffect == FrameEffect.SOFT_GLOW) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = padStart, end = padStart, top = padTop, bottom = padBottom)
                    .border((4f * scaleFactor).dp, Color(0xAA8B5CF6), RoundedCornerShape(cornerDp))
            )
        }

        // Border belongs to Widget BG card when enabled; otherwise only show on image when NOT blurred/feathered
        val isImageBlurredOrFeathered = (config.bgShapeBlurDp > 0.5f && (config.bgBlurLeft || config.bgBlurRight || config.bgBlurTop || config.bgBlurBottom)) ||
            (fade > 0.01f && (config.bgFadeLeft || config.bgFadeRight || config.bgFadeTop || config.bgFadeBottom))
        val shouldDrawBorder = config.bgBorderWidthDp > 0.5f && (config.widgetBgEnabled || !isImageBlurredOrFeathered)
        if (shouldDrawBorder) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = padStart, end = padStart, top = padTop, bottom = padBottom)
            ) {
                val strokePx = config.bgBorderWidthDp * scaleFactor * 1.8f
                val inset = strokePx / 2f
                val crPx = cornerDp.toPx()
                val argb = android.graphics.Color.argb(
                    (borderAlpha * 255).toInt(),
                    android.graphics.Color.red(config.bgBorderColor.toInt()),
                    android.graphics.Color.green(config.bgBorderColor.toInt()),
                    android.graphics.Color.blue(config.bgBorderColor.toInt())
                )
                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    style = android.graphics.Paint.Style.STROKE
                    strokeWidth = strokePx
                    color = argb
                    if (config.bgBorderBlur > 0.5f) {
                        val blurPx = (config.bgBorderBlur * scaleFactor * 2.2f).coerceIn(1f, 48f)
                        maskFilter = android.graphics.BlurMaskFilter(blurPx, android.graphics.BlurMaskFilter.Blur.OUTER)
                    }
                }
                val rect = android.graphics.RectF(inset, inset, size.width - inset, size.height - inset)
                if (config.widgetBgEnabled) {
                    val bgRadiusPx = config.widgetBgCornerRadiusDp * scaleFactor * 1.8f
                    drawContext.canvas.nativeCanvas.drawRoundRect(rect, bgRadiusPx, bgRadiusPx, paint)
                } else {
                    val shapePath = com.jsuyog.zflipcoverwidget.widget.ImageShapeHelper.buildShapePath(
                        config.bgCropShape,
                        rect,
                        crPx
                    )
                    drawContext.canvas.nativeCanvas.drawPath(shapePath, paint)
                }
            }
        }
    }
}

@Composable
private fun FlipDigitCard(text: String, textColor: Color, scaleFactor: Float) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape((8f * scaleFactor).dp))
            .background(Color(0xDD111827))
            .border(1.dp, Color(0x40FFFFFF), RoundedCornerShape((8f * scaleFactor).dp))
            .padding(horizontal = (12f * scaleFactor).dp, vertical = (6f * scaleFactor).dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = (46f * scaleFactor).coerceIn(16f, 58f).sp,
            fontWeight = FontWeight.Bold
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0x88000000))
        )
    }
}

@Composable
private fun AnalogClockDial(
    batteryLevel: Int?,
    dialColor: Color,
    ringColor: Color,
    sizeDp: Float
) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val r = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        drawCircle(color = Color(0x440D0F18), radius = r)
        drawCircle(color = dialColor.copy(alpha = 0.35f), radius = r, style = Stroke(width = 2.5f))

        if (batteryLevel != null) {
            val sweep = 360f * (batteryLevel.coerceIn(0, 100) / 100f)
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(width = 5f, cap = StrokeCap.Round)
            )
        }

        for (i in 0 until 12) {
            val angle = (i * 30 - 90) * PI / 180.0
            val startR = r * 0.80f
            val endR = r * 0.90f
            drawLine(
                color = dialColor.copy(alpha = if (i % 3 == 0) 0.9f else 0.45f),
                start = Offset(center.x + (cos(angle) * startR).toFloat(), center.y + (sin(angle) * startR).toFloat()),
                end = Offset(center.x + (cos(angle) * endR).toFloat(), center.y + (sin(angle) * endR).toFloat()),
                strokeWidth = if (i % 3 == 0) 3.5f else 1.8f,
                cap = StrokeCap.Round
            )
        }

        val cal = java.util.Calendar.getInstance()
        val hour = cal.get(java.util.Calendar.HOUR)
        val minute = cal.get(java.util.Calendar.MINUTE)
        val hourAngle = ((hour + minute / 60f) * 30f - 90f) * PI / 180.0
        val minAngle = (minute * 6f - 90f) * PI / 180.0

        drawLine(
            color = dialColor,
            start = center,
            end = Offset(center.x + (cos(hourAngle) * r * 0.48f).toFloat(), center.y + (sin(hourAngle) * r * 0.48f).toFloat()),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = dialColor.copy(alpha = 0.88f),
            start = center,
            end = Offset(center.x + (cos(minAngle) * r * 0.68f).toFloat(), center.y + (sin(minAngle) * r * 0.68f).toFloat()),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        drawCircle(color = ringColor, radius = 4.5f, center = center)
    }
}

@Composable
private fun BatteryIndicatorView(
    battery: BatteryState,
    style: BatteryStyle,
    color: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    gapDp: androidx.compose.ui.unit.Dp,
    scaleFactor: Float
) {
    val density = LocalDensity.current
    fun px(v: Float) = with(density) { (v * scaleFactor).toDp() }
    val label = if (battery.isCharging) "${battery.level}% ⚡" else "${battery.level}%"
    when (style) {
        BatteryStyle.ICON_PERCENT -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(px(30f))
                )
                Spacer(Modifier.width(gapDp))
                Text(label, color = color, fontFamily = fontFamily, fontSize = fontSize, fontWeight = FontWeight.Normal)
            }
        }
        BatteryStyle.HORIZONTAL_BAR -> {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gapDp)) {
                Box(
                    modifier = Modifier
                        .width(px(90f))
                        .height(px(11f))
                        .clip(CircleShape)
                        .background(Color(0x5AFFFFFF))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(battery.level.coerceIn(0, 100) / 100f)
                            .fillMaxHeight()
                            .background(color)
                    )
                }
                Text(label, color = color, fontFamily = fontFamily, fontSize = fontSize, fontWeight = FontWeight.Normal)
            }
        }
        BatteryStyle.CAPSULE -> {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.22f))
                    .border(px(2f), color.copy(alpha = 0.8f), CircleShape)
                    .padding(horizontal = px(16f), vertical = px(8f))
            ) {
                Text(label, color = color, fontFamily = fontFamily, fontSize = fontSize, fontWeight = FontWeight.Normal)
            }
        }
        BatteryStyle.SEGMENTED -> {
            val activeCells = (battery.level / 20).coerceIn(1, 5)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(px(4f))) {
                for (i in 1..5) {
                    Box(
                        modifier = Modifier
                            .size(width = px(14f), height = px(18f))
                            .clip(RoundedCornerShape(px(3f)))
                            .background(if (i <= activeCells) color else Color(0x50FFFFFF))
                    )
                }
                Spacer(Modifier.width(gapDp))
                Text(label, color = color, fontFamily = fontFamily, fontSize = fontSize, fontWeight = FontWeight.Normal)
            }
        }
        BatteryStyle.CHIP, BatteryStyle.RING -> {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(px(12f)))
                    .background(Color(0x550F172A))
                    .border(px(1.5f), color.copy(alpha = 0.45f), RoundedCornerShape(px(12f)))
                    .padding(horizontal = px(14f), vertical = px(7f))
            ) {
                Text(label, color = color, fontFamily = fontFamily, fontSize = fontSize, fontWeight = FontWeight.Normal)
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.DraggableFloatingShortcut(
    icon: ShortcutIconType,
    offsetX: Float,
    offsetY: Float,
    boxW: Float,
    boxH: Float,
    sizeDp: Float,
    opacity: Float,
    dragThresholdPx: Float,
    triggerMode: com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode,
    holdDurationMs: Long,
    allowReposition: Boolean,
    interactive: Boolean,
    onReposition: (Float, Float) -> Unit,
    onLaunch: () -> Unit,
    onHint: () -> Unit
) {
    val view = LocalView.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val latestOffsetX by rememberUpdatedState(offsetX)
    val latestOffsetY by rememberUpdatedState(offsetY)
    val latestOnReposition by rememberUpdatedState(onReposition)

    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var reachedThreshold by remember { mutableStateOf(false) }
    var isRepositioning by remember { mutableStateOf(false) }
    var tapCount by remember { mutableStateOf(0) }
    var lastTapMs by remember { mutableLongStateOf(0L) }

    val nudgeScale = remember { Animatable(1f) }
    val holdProgress = remember { Animatable(0f) }
    val scale by animateFloatAsState(
        targetValue = if (reachedThreshold) 1.28f else if (isRepositioning) 1.12f else nudgeScale.value,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "shortcutScale"
    )

    val isHold = triggerMode == com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode.HOLD_TO_OPEN
    val isDrag = triggerMode == com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode.DRAG_INWARD

    val basePxX = offsetX * boxW * 0.43f
    val basePxY = offsetY * boxH * 0.43f

    Box(
        modifier = Modifier
            .align(Alignment.Center)
            .offset { IntOffset((basePxX + dragX).roundToInt(), (basePxY + dragY).roundToInt()) }
            .scale(scale)
            .size((sizeDp + 8f).dp),
        contentAlignment = Alignment.Center
    ) {
        if (holdProgress.value > 0.01f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(color = Color(0x44FFFFFF), style = Stroke(width = 6f))
                drawArc(
                    color = Color(0xFFA78BFA),
                    startAngle = -90f,
                    sweepAngle = 360f * holdProgress.value,
                    useCenter = false,
                    style = Stroke(width = 6f, cap = StrokeCap.Round)
                )
            }
        }

        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .alpha(opacity)
                .clip(CircleShape)
                .background(if (reachedThreshold) Color(0xCC7C3AED) else Color(0x661E293B))
                .border(
                    width = if (reachedThreshold || isRepositioning) 2.dp else if (allowReposition) 1.6.dp else 1.2.dp,
                    color = if (reachedThreshold || isRepositioning || allowReposition) Color(0xFFA78BFA) else Color(0x80FFFFFF),
                    shape = CircleShape
                )
                .then(
                    if (allowReposition) {
                        Modifier.pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { isRepositioning = true },
                                onDragEnd = { isRepositioning = false },
                                onDragCancel = { isRepositioning = false }
                            ) { change, amount ->
                                change.consume()
                                val nx = (latestOffsetX + amount.x / (boxW * 0.43f)).coerceIn(-0.88f, 0.88f)
                                val ny = (latestOffsetY + amount.y / (boxH * 0.43f)).coerceIn(-0.88f, 0.88f)
                                latestOnReposition(nx, ny)
                            }
                        }
                    } else if (interactive) {
                        Modifier
                            .pointerInput(dragThresholdPx, triggerMode, holdDurationMs) {
                                detectTapGestures(
                                    onPress = {
                                        if (isHold) {
                                            val job = scope.launch {
                                                holdProgress.snapTo(0f)
                                                holdProgress.animateTo(1f, tween(holdDurationMs.toInt()))
                                                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                                val vib = context.getSystemService(Vibrator::class.java)
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                                    vib?.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE))
                                                }
                                                onLaunch()
                                                holdProgress.snapTo(0f)
                                            }
                                            tryAwaitRelease()
                                            if (job.isActive) {
                                                job.cancel()
                                                scope.launch { holdProgress.snapTo(0f) }
                                            }
                                        } else {
                                            tryAwaitRelease()
                                        }
                                    },
                                    onTap = {
                                        val now = System.currentTimeMillis()
                                        val cnt = if (now - lastTapMs <= 460L) tapCount + 1 else 1
                                        tapCount = cnt
                                        lastTapMs = now

                                        val needed = when (triggerMode) {
                                            com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode.DOUBLE_TAP -> 2
                                            com.jsuyog.zflipcoverwidget.data.ShortcutTriggerMode.TRIPLE_TAP -> 3
                                            else -> 0
                                        }
                                        if (needed > 0 && cnt >= needed) {
                                            tapCount = 0
                                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                            onLaunch()
                                        } else {
                                            onHint()
                                            scope.launch {
                                                nudgeScale.animateTo(1.18f, tween(90))
                                                nudgeScale.animateTo(1f, spring(dampingRatio = 0.45f))
                                            }
                                        }
                                    }
                                )
                            }
                            .then(
                                if (isDrag) {
                                    Modifier.pointerInput(dragThresholdPx) {
                                        detectDragGestures(
                                            onDragStart = { scope.launch { holdProgress.snapTo(0f) } },
                                            onDragEnd = {
                                                if (reachedThreshold) onLaunch()
                                                reachedThreshold = false
                                                dragX = 0f
                                                dragY = 0f
                                            },
                                            onDragCancel = {
                                                reachedThreshold = false
                                                dragX = 0f
                                                dragY = 0f
                                            }
                                        ) { change, amount ->
                                            change.consume()
                                            dragX += amount.x
                                            dragY += amount.y
                                            val dist = hypot(dragX, dragY)
                                            val nowReached = dist >= dragThresholdPx
                                            if (nowReached && !reachedThreshold) {
                                                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                                val vib = context.getSystemService(Vibrator::class.java)
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                                    vib?.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
                                                }
                                            }
                                            reachedThreshold = nowReached
                                        }
                                    }
                                } else Modifier
                            )
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = shortcutIconVector(icon),
                contentDescription = icon.displayName,
                tint = Color.White,
                modifier = Modifier.size((sizeDp * 0.48f).dp)
            )
        }
    }
}

@Composable
private fun ZFlipCameraCutoutOverlay() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val barWidth = size.width * 0.34f
        val barHeight = size.height * 0.16f
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(barWidth, 0f)
            cubicTo(barWidth, barHeight * 0.65f, barWidth * 0.85f, barHeight, barWidth * 0.72f, barHeight)
            lineTo(0f, barHeight)
            close()
        }
        drawPath(path = path, color = Color(0xFF0A0C12))

        val r = barHeight * 0.28f
        val cy = barHeight * 0.48f
        val cx1 = barWidth * 0.24f
        val cx2 = barWidth * 0.56f

        drawCircle(color = Color(0xFF1F2937), radius = r * 1.18f, center = Offset(cx1, cy))
        drawCircle(color = Color(0xFF090D16), radius = r * 0.9f, center = Offset(cx1, cy))
        drawCircle(color = Color(0xFF334155), radius = r * 0.28f, center = Offset(cx1 - r * 0.2f, cy - r * 0.2f))

        drawCircle(color = Color(0xFF1F2937), radius = r * 1.18f, center = Offset(cx2, cy))
        drawCircle(color = Color(0xFF090D16), radius = r * 0.9f, center = Offset(cx2, cy))
        drawCircle(color = Color(0xFF334155), radius = r * 0.28f, center = Offset(cx2 - r * 0.2f, cy - r * 0.2f))

        drawCircle(color = Color(0xFFE2E8F0), radius = r * 0.30f, center = Offset(barWidth * 0.80f, cy))
    }
}

@Composable
private fun DefaultMountainDuskWallpaper(dimming: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF1B2444), Color(0xFF3A3C6E), Color(0xFF6B4C7A), Color(0xFF1E293B))
            )
        )
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x55F9A8D4), Color.Transparent),
                center = Offset(w * 0.55f, h * 0.58f),
                radius = w * 0.55f
            ),
            topLeft = Offset(0f, h * 0.25f),
            size = Size(w, h * 0.65f)
        )
        val farMountain = Path().apply {
            moveTo(0f, h * 0.72f)
            lineTo(w * 0.18f, h * 0.57f)
            lineTo(w * 0.36f, h * 0.66f)
            lineTo(w * 0.56f, h * 0.49f)
            lineTo(w * 0.74f, h * 0.62f)
            lineTo(w * 0.90f, h * 0.54f)
            lineTo(w, h * 0.63f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(farMountain, color = Color(0xFF282D4F))

        val snowFacet = Path().apply {
            moveTo(w * 0.56f, h * 0.49f)
            lineTo(w * 0.64f, h * 0.59f)
            lineTo(w * 0.54f, h * 0.60f)
            lineTo(w * 0.48f, h * 0.56f)
            close()
        }
        drawPath(snowFacet, color = Color(0x55E2E8F0))

        val nearMountain = Path().apply {
            moveTo(0f, h * 0.80f)
            lineTo(w * 0.22f, h * 0.69f)
            lineTo(w * 0.48f, h * 0.78f)
            lineTo(w * 0.76f, h * 0.68f)
            lineTo(w, h * 0.76f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(nearMountain, color = Color(0xFF111625))

        if (dimming > 0f) {
            drawRect(color = Color.Black.copy(alpha = dimming.coerceIn(0f, 0.8f)))
        }
    }
}
