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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.jsuyog.zflipcoverwidget.data.ButtonCorner
import com.jsuyog.zflipcoverwidget.data.CoverTheme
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
    animationTrigger: Int = 0,
    onElementDrag: ((target: String, offsetX: Float, offsetY: Float) -> Unit)? = null,
    onTimeDateTap: (() -> Unit)? = null,
    onDoubleTap: (() -> Unit)? = null,
    onTripleTap: (() -> Unit)? = null,
    onShortcutLaunch: ((slot: Int) -> Unit)? = null,
    onShortcutHint: ((slot: Int) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val bgBitmap: Bitmap? = remember(config.hasCustomBackground, config.bgVersion) {
        if (config.hasCustomBackground) StorageHelper.loadFlattenedBackground(context, 760) else null
    }

    val now = remember { Date() }
    val hourStr = remember { SimpleDateFormat("HH", Locale.getDefault()).format(now) }
    val minStr = remember { SimpleDateFormat("mm", Locale.getDefault()).format(now) }
    val timeText = "$hourStr:$minStr"
    val dateText = remember { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now) }

    // Opening animation state
    val animProgress = remember { Animatable(1f) }
    LaunchedEffect(config.openingAnimation, config.animationSpeed, animationTrigger) {
        if (config.openingAnimation == OpeningAnimation.NONE) {
            animProgress.snapTo(1f)
        } else {
            animProgress.snapTo(0f)
            val duration = (650f / config.animationSpeed.coerceIn(0.4f, 2.5f)).roundToInt()
            animProgress.animateTo(1f, tween(duration, easing = FastOutSlowInEasing))
        }
    }

    val animAlpha = when (config.openingAnimation) {
        OpeningAnimation.FADE, OpeningAnimation.SLIDE, OpeningAnimation.ZOOM -> animProgress.value
        else -> 1f
    }
    val animScale = if (config.openingAnimation == OpeningAnimation.ZOOM) {
        0.78f + 0.22f * animProgress.value
    } else 1f
    val animOffsetYDp = if (config.openingAnimation == OpeningAnimation.SLIDE) {
        (1f - animProgress.value) * 26f
    } else 0f

    val displayedTime = if (config.openingAnimation == OpeningAnimation.TYPEWRITER) {
        val count = (timeText.length * animProgress.value).roundToInt().coerceIn(0, timeText.length)
        timeText.substring(0, count)
    } else timeText

    // Multi-tap detector state
    var tapCount by remember { mutableStateOf(0) }
    var lastTapTime by remember { mutableLongStateOf(0L) }
    LaunchedEffect(tapCount, lastTapTime) {
        if (tapCount == 2) {
            if (config.tripleTapAction == com.jsuyog.zflipcoverwidget.data.GestureAction.NONE) {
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

    val outerShape = RoundedCornerShape(if (showDeviceFrame) 28.dp else 20.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.04f)
            .clip(outerShape)
            .background(if (showDeviceFrame) Color(0xFF0A0C12) else Color.Transparent)
            .then(
                if (showDeviceFrame) {
                    Modifier.border(2.5.dp, Color(0xFF2D3348), outerShape)
                } else Modifier
            )
            .padding(if (showDeviceFrame) 8.dp else 0.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(22.dp))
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
            val scaleFactor = (boxW / 748f).coerceIn(0.28f, 1.15f)

            // 1. Background image or procedural dusk mountain wallpaper
            if (bgBitmap != null) {
                Image(
                    bitmap = bgBitmap.asImageBitmap(),
                    contentDescription = "Cover background",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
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
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0x521E293B))
                        .border(1.dp, Color(0x45FFFFFF), RoundedCornerShape(20.dp))
                        .padding(vertical = 22.dp, horizontal = 14.dp)
                ) {
                    Spacer(Modifier.height(60.dp))
                }
            }

            // 2. Center snap crosshair when dragging
            var showSnapGuide by remember { mutableStateOf(false) }
            if (allowElementDrag && showSnapGuide) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLine(
                        color = Color(0x99A78BFA),
                        start = Offset(size.width / 2f, 0f),
                        end = Offset(size.width / 2f, size.height),
                        strokeWidth = 2f
                    )
                }
            }

            // 3. Analog Clock Dial if theme == ANALOG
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
                        .then(
                            if (interactive && (config.showTime || config.showDate)) {
                                Modifier.pointerInput(Unit) {
                                    detectTapGestures { onTimeDateTap?.invoke() }
                                }
                            } else Modifier
                        )
                ) {
                    AnalogClockDial(
                        batteryLevel = if (config.showBattery) battery.level else null,
                        dialColor = Color(config.timeColor),
                        ringColor = Color(config.batteryColor),
                        sizeDp = (config.timeSizeSp * 2.2f * scaleFactor).coerceIn(58f, 165f)
                    )
                }
            } else if (config.showTime) {
                // Digital Time Element
                val timeFontFamily = resolveFontFamily(config.timeFont, config.customFontPath)
                val timeFontWeight = resolveFontWeight(config.timeFont)
                val neonGlow = config.theme == CoverTheme.NEON
                val timeStyle = TextStyle(
                    fontFamily = timeFontFamily,
                    fontWeight = timeFontWeight,
                    fontSize = (config.timeSizeSp * scaleFactor * 1.15f).coerceIn(18f, 82f).sp,
                    color = Color(config.timeColor),
                    letterSpacing = if (config.theme == CoverTheme.NEON) 2.sp else (-1).sp,
                    shadow = Shadow(
                        color = if (neonGlow) Color(config.timeColor).copy(alpha = 0.85f) else Color(0x88000000),
                        offset = if (neonGlow) Offset.Zero else Offset(0f, 3f),
                        blurRadius = if (neonGlow) 24f else 10f
                    )
                )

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
                        .then(
                            if (allowElementDrag && onElementDrag != null) {
                                Modifier.pointerInput(config.timeOffsetX, config.timeOffsetY) {
                                    var curX = config.timeOffsetX
                                    var curY = config.timeOffsetY
                                    detectDragGestures(
                                        onDragStart = { showSnapGuide = true },
                                        onDragEnd = { showSnapGuide = false },
                                        onDragCancel = { showSnapGuide = false }
                                    ) { change, drag ->
                                        change.consume()
                                        curX = (curX + drag.x / (boxW * 0.45f)).coerceIn(-0.85f, 0.85f)
                                        curY = (curY + drag.y / (boxH * 0.45f)).coerceIn(-0.85f, 0.85f)
                                        if (abs(curX) < 0.04f) curX = 0f
                                        onElementDrag("time", curX, curY)
                                    }
                                }
                            } else if (interactive) {
                                Modifier.pointerInput(Unit) {
                                    detectTapGestures { onTimeDateTap?.invoke() }
                                }
                            } else Modifier
                        )
                ) {
                    when (config.theme) {
                        CoverTheme.BOLD_STACK -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(hourStr, style = timeStyle.copy(lineHeight = timeStyle.fontSize * 0.88f))
                                Text(minStr, style = timeStyle.copy(lineHeight = timeStyle.fontSize * 0.88f))
                            }
                        }
                        CoverTheme.RETRO_FLIP -> {
                            Row(horizontalArrangement = Arrangement.spacedBy((6f * scaleFactor).dp)) {
                                FlipDigitCard(hourStr, Color(config.timeColor), scaleFactor)
                                FlipDigitCard(minStr, Color(config.timeColor), scaleFactor)
                            }
                        }
                        else -> {
                            Text(displayedTime, style = timeStyle)
                        }
                    }
                }
            }

            // 4. Date Element
            if (config.showDate) {
                val dateFontFamily = resolveFontFamily(config.dateFont, config.customFontPath)
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset {
                            IntOffset(
                                (config.dateOffsetX * boxW * 0.45f).roundToInt(),
                                (config.dateOffsetY * boxH * 0.45f + animOffsetYDp * scaleFactor).roundToInt()
                            )
                        }
                        .alpha(config.dateOpacity * animAlpha)
                        .then(
                            if (allowElementDrag && onElementDrag != null) {
                                Modifier.pointerInput(config.dateOffsetX, config.dateOffsetY) {
                                    var curX = config.dateOffsetX
                                    var curY = config.dateOffsetY
                                    detectDragGestures(
                                        onDragStart = { showSnapGuide = true },
                                        onDragEnd = { showSnapGuide = false },
                                        onDragCancel = { showSnapGuide = false }
                                    ) { change, drag ->
                                        change.consume()
                                        curX = (curX + drag.x / (boxW * 0.45f)).coerceIn(-0.85f, 0.85f)
                                        curY = (curY + drag.y / (boxH * 0.45f)).coerceIn(-0.85f, 0.85f)
                                        if (abs(curX) < 0.04f) curX = 0f
                                        onElementDrag("date", curX, curY)
                                    }
                                }
                            } else if (interactive) {
                                Modifier.pointerInput(Unit) {
                                    detectTapGestures { onTimeDateTap?.invoke() }
                                }
                            } else Modifier
                        )
                ) {
                    Text(
                        text = dateText,
                        style = TextStyle(
                            fontFamily = dateFontFamily,
                            fontSize = (config.dateSizeSp * scaleFactor * 1.15f).coerceIn(8f, 26f).sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(config.dateColor),
                            shadow = Shadow(color = Color(0x88000000), offset = Offset(0f, 1f), blurRadius = 6f)
                        )
                    )
                }
            }

            // 5. Battery Element (skip separate badge if Analog already drew ring around dial and style is RING)
            if (config.showBattery && !(config.theme == CoverTheme.ANALOG && config.batteryStyle == BatteryStyle.RING)) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset {
                            IntOffset(
                                (config.batteryOffsetX * boxW * 0.45f).roundToInt(),
                                (config.batteryOffsetY * boxH * 0.45f + animOffsetYDp * scaleFactor).roundToInt()
                            )
                        }
                        .alpha(config.batteryOpacity * animAlpha)
                        .then(
                            if (allowElementDrag && onElementDrag != null) {
                                Modifier.pointerInput(config.batteryOffsetX, config.batteryOffsetY) {
                                    var curX = config.batteryOffsetX
                                    var curY = config.batteryOffsetY
                                    detectDragGestures(
                                        onDragStart = { showSnapGuide = true },
                                        onDragEnd = { showSnapGuide = false },
                                        onDragCancel = { showSnapGuide = false }
                                    ) { change, drag ->
                                        change.consume()
                                        curX = (curX + drag.x / (boxW * 0.45f)).coerceIn(-0.85f, 0.85f)
                                        curY = (curY + drag.y / (boxH * 0.45f)).coerceIn(-0.85f, 0.85f)
                                        if (abs(curX) < 0.04f) curX = 0f
                                        onElementDrag("battery", curX, curY)
                                    }
                                }
                            } else Modifier
                        )
                ) {
                    BatteryIndicatorView(
                        battery = battery,
                        style = config.batteryStyle,
                        color = Color(config.batteryColor),
                        fontSizeSp = (config.batterySizeSp * scaleFactor * 1.1f).coerceIn(8f, 20f),
                        scaleFactor = scaleFactor
                    )
                }
            }

            // 6. Floating Draggable Shortcut Buttons
            if (config.button1Enabled) {
                DraggableFloatingShortcut(
                    icon = config.button1Icon,
                    corner = config.button1Corner,
                    sizeDp = (config.button1SizeDp * scaleFactor * 1.45f).coerceIn(26f, 54f),
                    opacity = config.button1Opacity,
                    dragThresholdPx = config.dragThresholdDp * LocalDensity.current.density * scaleFactor * 1.25f,
                    interactive = interactive && !allowElementDrag,
                    onLaunch = { onShortcutLaunch?.invoke(1) },
                    onHint = { onShortcutHint?.invoke(1) }
                )
            }
            if (config.button2Enabled) {
                DraggableFloatingShortcut(
                    icon = config.button2Icon,
                    corner = config.button2Corner,
                    sizeDp = (config.button2SizeDp * scaleFactor * 1.45f).coerceIn(26f, 54f),
                    opacity = config.button2Opacity,
                    dragThresholdPx = config.dragThresholdDp * LocalDensity.current.density * scaleFactor * 1.25f,
                    interactive = interactive && !allowElementDrag,
                    onLaunch = { onShortcutLaunch?.invoke(2) },
                    onHint = { onShortcutHint?.invoke(2) }
                )
            }

            // 7. Authentic Galaxy Z Flip dual camera cutout notch at top-left
            if (showDeviceFrame) {
                ZFlipCameraCutoutOverlay(scaleFactor = scaleFactor)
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

        // Outer subtle dial circle
        drawCircle(color = Color(0x440D0F18), radius = r)
        drawCircle(
            color = dialColor.copy(alpha = 0.35f),
            radius = r,
            style = Stroke(width = 2.5f)
        )

        // Battery progress ring around dial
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

        // Hour ticks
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

        // Hands (static 09:41 look matching design reference or current time)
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
    fontSizeSp: Float,
    scaleFactor: Float
) {
    val label = if (battery.isCharging) "${battery.level}% ⚡" else "${battery.level}%"
    when (style) {
        BatteryStyle.ICON_PERCENT -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size((15f * scaleFactor * 1.3f).coerceIn(10f, 18f).dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(label, color = color, fontSize = fontSizeSp.sp, fontWeight = FontWeight.Medium)
            }
        }
        BatteryStyle.HORIZONTAL_BAR -> {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .width((66f * scaleFactor * 1.3f).coerceIn(36f, 80f).dp)
                        .height((8f * scaleFactor * 1.3f).coerceIn(5f, 10f).dp)
                        .clip(CircleShape)
                        .background(Color(0x55FFFFFF))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(battery.level.coerceIn(0, 100) / 100f)
                            .fillMaxSize()
                            .background(color)
                    )
                }
                Text(label, color = color, fontSize = fontSizeSp.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        BatteryStyle.CAPSULE -> {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.16f))
                    .border(1.dp, color.copy(alpha = 0.7f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(label, color = color, fontSize = fontSizeSp.sp, fontWeight = FontWeight.Bold)
            }
        }
        BatteryStyle.SEGMENTED -> {
            val activeCells = (battery.level / 20).coerceIn(1, 5)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (i in 1..5) {
                    Box(
                        modifier = Modifier
                            .size(width = (8f * scaleFactor * 1.3f).coerceIn(5f, 10f).dp, height = (10f * scaleFactor * 1.3f).coerceIn(6f, 12f).dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (i <= activeCells) color else Color(0x40FFFFFF))
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(label, color = color, fontSize = fontSizeSp.sp, fontWeight = FontWeight.Bold)
            }
        }
        BatteryStyle.CHIP, BatteryStyle.RING -> {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x550F172A))
                    .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(label, color = color, fontSize = fontSizeSp.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.DraggableFloatingShortcut(
    icon: ShortcutIconType,
    corner: ButtonCorner,
    sizeDp: Float,
    opacity: Float,
    dragThresholdPx: Float,
    interactive: Boolean,
    onLaunch: () -> Unit,
    onHint: () -> Unit
) {
    val view = LocalView.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var reachedThreshold by remember { mutableStateOf(false) }

    val nudgeScale = remember { Animatable(1f) }
    val scale by animateFloatAsState(
        targetValue = if (reachedThreshold) 1.28f else nudgeScale.value,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "shortcutScale"
    )

    val alignment = when (corner) {
        ButtonCorner.BOTTOM_LEFT -> Alignment.BottomStart
        ButtonCorner.BOTTOM_RIGHT -> Alignment.BottomEnd
    }

    Box(
        modifier = Modifier
            .align(alignment)
            .padding(14.dp)
            .offset { IntOffset(dragX.roundToInt(), dragY.roundToInt()) }
            .scale(scale)
            .size(sizeDp.dp)
            .alpha(opacity)
            .clip(CircleShape)
            .background(if (reachedThreshold) Color(0xCC7C3AED) else Color(0x661E293B))
            .border(
                width = if (reachedThreshold) 2.dp else 1.2.dp,
                color = if (reachedThreshold) Color.White else Color(0x80FFFFFF),
                shape = CircleShape
            )
            .then(
                if (interactive) {
                    Modifier
                        .pointerInput(dragThresholdPx) {
                            detectTapGestures {
                                onHint()
                                scope.launch {
                                    nudgeScale.animateTo(1.18f, tween(90))
                                    nudgeScale.animateTo(1f, spring(dampingRatio = 0.45f))
                                }
                            }
                        }
                        .pointerInput(dragThresholdPx) {
                            detectDragGestures(
                                onDragEnd = {
                                    if (reachedThreshold) {
                                        onLaunch()
                                    }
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

@Composable
private fun ZFlipCameraCutoutOverlay(scaleFactor: Float) {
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

        val r = (barHeight * 0.28f)
        val cy = barHeight * 0.48f
        val cx1 = barWidth * 0.24f
        val cx2 = barWidth * 0.56f

        // Lens 1
        drawCircle(color = Color(0xFF1F2937), radius = r * 1.18f, center = Offset(cx1, cy))
        drawCircle(color = Color(0xFF090D16), radius = r * 0.9f, center = Offset(cx1, cy))
        drawCircle(color = Color(0xFF334155), radius = r * 0.28f, center = Offset(cx1 - r * 0.2f, cy - r * 0.2f))

        // Lens 2
        drawCircle(color = Color(0xFF1F2937), radius = r * 1.18f, center = Offset(cx2, cy))
        drawCircle(color = Color(0xFF090D16), radius = r * 0.9f, center = Offset(cx2, cy))
        drawCircle(color = Color(0xFF334155), radius = r * 0.28f, center = Offset(cx2 - r * 0.2f, cy - r * 0.2f))

        // LED flash dot
        drawCircle(color = Color(0xFFE2E8F0), radius = r * 0.30f, center = Offset(barWidth * 0.80f, cy))
    }
}

@Composable
private fun DefaultMountainDuskWallpaper(dimming: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Twilight sky gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF1B2444),
                    Color(0xFF3A3C6E),
                    Color(0xFF6B4C7A),
                    Color(0xFF1E293B)
                )
            )
        )

        // Soft glowing horizon
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x55F9A8D4), Color.Transparent),
                center = Offset(w * 0.55f, h * 0.58f),
                radius = w * 0.55f
            ),
            topLeft = Offset(0f, h * 0.25f),
            size = Size(w, h * 0.65f)
        )

        // Far mountain ridge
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

        // Highlight snow facet
        val snowFacet = Path().apply {
            moveTo(w * 0.56f, h * 0.49f)
            lineTo(w * 0.64f, h * 0.59f)
            lineTo(w * 0.54f, h * 0.60f)
            lineTo(w * 0.48f, h * 0.56f)
            close()
        }
        drawPath(snowFacet, color = Color(0x55E2E8F0))

        // Foreground ridge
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

        // Dimming scrim
        if (dimming > 0f) {
            drawRect(color = Color.Black.copy(alpha = dimming.coerceIn(0f, 0.8f)))
        }
    }
}
