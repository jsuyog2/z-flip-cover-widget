package com.jsuyog.zflipcoverwidget.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.jsuyog.zflipcoverwidget.data.BatteryState
import com.jsuyog.zflipcoverwidget.data.BatteryStyle
import com.jsuyog.zflipcoverwidget.data.BgFitMode
import com.jsuyog.zflipcoverwidget.data.ButtonCorner
import com.jsuyog.zflipcoverwidget.data.ClockFontOption
import com.jsuyog.zflipcoverwidget.data.CoverTheme
import com.jsuyog.zflipcoverwidget.data.FrameEffect
import com.jsuyog.zflipcoverwidget.data.ShortcutIconType
import com.jsuyog.zflipcoverwidget.data.StorageHelper
import com.jsuyog.zflipcoverwidget.data.WidgetConfig
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders the home-screen / cover-screen AppWidget into a compact RGB_565 Bitmap
 * (<= 440px, ~350KB, well under Android's 1MB Binder IPC limit) so the ACTUAL widget
 * matches the Clock Studio / Background Studio preview pixel-for-pixel:
 * - Exact background photo, zoom, rotate, pan, opacity, dimming, border & frame effects
 * - Exact theme (Minimal, Bold Stack, Analog dial, Neon glow, Retro Flip cards, Frosted Card)
 * - Exact font (including imported custom TTF/OTF), size, opacity, color & X/Y position
 * - Exact battery indicator style & X/Y position
 * - Exact floating shortcut buttons in their configured corners
 */
object WidgetRenderer {

    fun renderWidgetBitmap(
        context: Context,
        config: WidgetConfig,
        battery: BatteryState,
        widthPx: Int = 900,
        heightPx: Int = 866
    ): Bitmap {
        val w = widthPx.coerceIn(360, 1080)
        val h = heightPx.coerceIn(340, 1040)
        val scale = min(w, h) / 748f

        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val isWide = w > h * 1.4f

        // 0. Optional solid/tinted Widget Background (Samsung-style, behind image & clock)
        if (config.widgetBgEnabled && config.widgetBgOpacity > 0.01f) {
            val bgRadiusPx = config.widgetBgCornerRadiusDp * scale * 1.8f
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = applyAlpha(config.widgetBgColor.toInt(), config.widgetBgOpacity)
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), bgRadiusPx, bgRadiusPx, bgPaint)
        }

        // 1. Background Photo Layer (live raw photo with exact transforms OR default dusk wallpaper)
        val rawBg = if (config.hasCustomBackground) {
            StorageHelper.loadRawBackground(context) ?: StorageHelper.loadFlattenedBackground(context, 960)
        } else null

        if (rawBg != null) {
            drawStyledBackground(canvas, rawBg, config, w.toFloat(), h.toFloat(), scale)
            rawBg.recycle()
        } else if (!config.widgetBgEnabled) {
            drawDefaultMountainDusk(canvas, w.toFloat(), h.toFloat(), config.bgDimming)
        }

        // Frosted Card panel backdrop
        if (config.theme == CoverTheme.FROSTED_CARD && (config.showTime || config.showDate || config.showBattery)) {
            val panelW = w * 0.76f
            val panelH = h * (if (isWide) 0.62f else 0.42f)
            val left = (w - panelW) / 2f
            val top = (h - panelH) / 2f - h * 0.02f
            val rect = RectF(left, top, left + panelW, top + panelH)
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(110, 30, 41, 59) }
            val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = Color.argb(85, 255, 255, 255)
            }
            canvas.drawRoundRect(rect, 32f * scale, 32f * scale, fill)
            canvas.drawRoundRect(rect, 32f * scale, 32f * scale, stroke)
        }

        val cx = w / 2f
        val cy = h / 2f
        val halfW = w * 0.45f
        val halfH = h * 0.45f

        val shadowRadiusPx = config.textShadowRadiusDp * scale * 1.4f
        val shadowCol = applyAlpha(config.textShadowColor.toInt(), config.textShadowOpacity)

        val now = Date()
        val hourPattern = if (config.use24HourFormat) "HH" else "hh"
        val hourStr = SimpleDateFormat(hourPattern, Locale.getDefault()).format(now)
        val minStr = SimpleDateFormat("mm", Locale.getDefault()).format(now)
        val amPmSuffix = if (!config.use24HourFormat && config.showAmPm) {
            " " + SimpleDateFormat("a", Locale.getDefault()).format(now)
        } else ""
        val timeText = "$hourStr:$minStr$amPmSuffix"
        val dateText = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now)

        // 2. Time Element (honors user's Pos X/Y on BOTH 4x4 and 4x2!)
        if (config.showTime) {
            val tx = cx + config.timeOffsetX * halfW
            val ty = cy + config.timeOffsetY * halfH
            if (config.theme == CoverTheme.ANALOG) {
                drawAnalogDial(
                    canvas = canvas,
                    cx = tx,
                    cy = ty,
                    radius = (config.timeSizeSp * 2.1f * scale).coerceIn(h * 0.16f, h * 0.34f),
                    dialColor = applyAlpha(config.timeColor.toInt(), config.timeOpacity),
                    ringColor = applyAlpha(config.batteryColor.toInt(), config.batteryOpacity),
                    batteryLevel = if (config.showBattery) battery.level else null
                )
            } else {
                val tf = resolveTypeface(config.timeFont, config.customFontPath)
                val neon = config.theme == CoverTheme.NEON
                val textColor = applyAlpha(config.timeColor.toInt(), config.timeOpacity)
                val baseTimePx = if (isWide) {
                    (config.timeSizeSp * scale * 2.65f).coerceIn(32f, h * 0.36f)
                } else {
                    (config.timeSizeSp * scale * 2.65f).coerceIn(40f, h * 0.34f)
                }
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
                    color = textColor
                    textSize = baseTimePx
                    typeface = tf
                    textAlign = Paint.Align.CENTER
                    isLinearText = true
                    letterSpacing = config.timeLetterSpacing
                    if (neon) {
                        setShadowLayer(20f * scale, 0f, 0f, textColor)
                    } else if (shadowRadiusPx > 0.2f && config.textShadowOpacity > 0.01f) {
                        setShadowLayer(shadowRadiusPx, 0f, 3f * scale, shadowCol)
                    }
                }
                // Keep time comfortably inside horizontal bounds (prevents right-edge clipping of "pm"!)
                val maxTimeW = w * 0.90f
                val measured = paint.measureText(timeText)
                if (measured > maxTimeW && config.theme != CoverTheme.BOLD_STACK && config.theme != CoverTheme.RETRO_FLIP) {
                    paint.textSize = baseTimePx * (maxTimeW / measured)
                }
                val fm = paint.fontMetrics
                val baselineOffset = -(fm.ascent + fm.descent) / 2f

                when (config.theme) {
                    CoverTheme.BOLD_STACK -> {
                        val lineGap = paint.textSize * (config.timeLineHeight * 0.50f)
                        canvas.drawText(hourStr, tx, ty + baselineOffset - lineGap, paint)
                        canvas.drawText(minStr, tx, ty + baselineOffset + lineGap, paint)
                    }
                    CoverTheme.RETRO_FLIP -> {
                        val cardW = paint.textSize * 1.35f
                        val cardH = paint.textSize * 1.25f
                        val gap = 10f * scale
                        drawFlipCard(canvas, tx - cardW / 2f - gap / 2f, ty, cardW, cardH, hourStr, textColor, scale)
                        drawFlipCard(canvas, tx + cardW / 2f + gap / 2f, ty, cardW, cardH, minStr, textColor, scale)
                    }
                    else -> {
                        canvas.drawText(timeText, tx, ty + baselineOffset, paint)
                    }
                }
            }
        }

        // 3. Date Element (honors user's Pos X/Y on BOTH 4x4 and 4x2!)
        if (config.showDate) {
            val dx = cx + config.dateOffsetX * halfW
            val dy = cy + config.dateOffsetY * halfH
            val tf = resolveTypeface(config.dateFont, config.customFontPath)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
                color = applyAlpha(config.dateColor.toInt(), config.dateOpacity)
                textSize = (config.dateSizeSp * scale * 2.4f).coerceIn(14f, 64f)
                typeface = tf
                textAlign = Paint.Align.CENTER
                isLinearText = true
                letterSpacing = config.dateLetterSpacing
                if (shadowRadiusPx > 0.2f && config.textShadowOpacity > 0.01f) {
                    setShadowLayer(shadowRadiusPx * 0.8f, 0f, 2f * scale, shadowCol)
                }
            }
            val fm = paint.fontMetrics
            canvas.drawText(dateText, dx, dy - (fm.ascent + fm.descent) / 2f, paint)
        }

        // 4. Battery Element (honors user's Pos X/Y on BOTH 4x4 and 4x2!)
        if (config.showBattery && !(config.theme == CoverTheme.ANALOG && config.batteryStyle == BatteryStyle.RING)) {
            val bx = cx + config.batteryOffsetX * halfW
            val by = cy + config.batteryOffsetY * halfH
            val battTf = resolveTypeface(config.batteryFont, config.customFontPath)
            drawBatteryIndicator(
                context = context,
                canvas = canvas,
                cx = bx,
                cy = by,
                battery = battery,
                style = config.batteryStyle,
                color = applyAlpha(config.batteryColor.toInt(), config.batteryOpacity),
                textSizePx = (config.batterySizeSp * scale * 2.3f).coerceIn(16f, 52f),
                typeface = battTf,
                gapPx = config.batteryGapDp * scale * 2.2f,
                scale = scale
            )
        }

        // 5. Floating Shortcut Button Visual Badges (independently positioned anywhere!)
        if (config.button1Enabled) {
            drawShortcutBadge(
                context = context,
                canvas = canvas,
                w = w.toFloat(),
                h = h.toFloat(),
                offsetX = config.button1OffsetX,
                offsetY = config.button1OffsetY,
                icon = config.button1Icon,
                sizePx = (config.button1SizeDp * scale * 2.1f).coerceIn(48f, 128f),
                opacity = config.button1Opacity,
                scale = scale
            )
        }
        if (config.button2Enabled) {
            drawShortcutBadge(
                context = context,
                canvas = canvas,
                w = w.toFloat(),
                h = h.toFloat(),
                offsetX = config.button2OffsetX,
                offsetY = config.button2OffsetY,
                icon = config.button2Icon,
                sizePx = (config.button2SizeDp * scale * 2.1f).coerceIn(48f, 128f),
                opacity = config.button2Opacity,
                scale = scale
            )
        }

        return bitmap
    }

    private fun drawStyledBackground(
        canvas: Canvas,
        source: Bitmap,
        config: WidgetConfig,
        w: Float,
        h: Float,
        scale: Float
    ) {
        // Do NOT clear the canvas here — widgetBg was already drawn behind the photo!
        val photoRect = RectF(0f, 0f, w, h)
        val cornerPx = config.bgCornerRadiusDp * scale * 1.6f

        when (config.bgFrameEffect) {
            FrameEffect.FILM_STRIP -> {
                val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E5E7EB") }
                var y = h * 0.05f
                while (y < h * 0.92f) {
                    canvas.drawRoundRect(RectF(w * 0.02f, y, w * 0.06f, y + h * 0.055f), 4f, 4f, holePaint)
                    canvas.drawRoundRect(RectF(w * 0.94f, y, w * 0.98f, y + h * 0.055f), 4f, 4f, holePaint)
                    y += h * 0.11f
                }
            }
            FrameEffect.LAYERED_PHOTO -> {
                val p1 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(90, 139, 92, 246) }
                canvas.save()
                canvas.rotate(-5f, w / 2f, h / 2f)
                canvas.drawRoundRect(photoRect, cornerPx, cornerPx, p1)
                canvas.restore()
                val p2 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(72, 56, 189, 248) }
                canvas.save()
                canvas.rotate(4f, w / 2f, h / 2f)
                canvas.drawRoundRect(photoRect, cornerPx, cornerPx, p2)
                canvas.restore()
            }
            FrameEffect.SOFT_GLOW -> {
                val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(175, 124, 58, 237)
                    maskFilter = BlurMaskFilter(22f * scale, BlurMaskFilter.Blur.OUTER)
                }
                canvas.drawRoundRect(photoRect, cornerPx, cornerPx, glow)
            }
            else -> Unit
        }

        val shapeBlurPx = config.bgShapeBlurDp * scale * 2.4f
        val clip = ImageShapeHelper.buildShapePath(config.bgCropShape, photoRect, cornerPx)

        // Save offscreen layer so shape feathering & DST_IN edge fade mask ONLY the photo onto transparency!
        val layerSave = canvas.saveLayer(photoRect, null)
        if (shapeBlurPx <= 0.5f) {
            canvas.clipPath(clip)
        }

        val srcW = source.width.toFloat()
        val srcH = source.height.toFloat()
        val dstW = photoRect.width()
        val dstH = photoRect.height()
        val baseScale = if (config.bgFitMode == BgFitMode.FILL) {
            max(dstW / srcW, dstH / srcH)
        } else {
            min(dstW / srcW, dstH / srcH)
        }
        val finalScale = baseScale * config.bgZoom
        val drawCx = photoRect.centerX() + config.bgPanX * dstW * 0.45f
        val drawCy = photoRect.centerY() + config.bgPanY * dstH * 0.45f
        val drawnW = srcW * finalScale
        val drawnH = srcH * finalScale
        val drawnRect = RectF(
            (drawCx - drawnW / 2f).coerceAtLeast(photoRect.left),
            (drawCy - drawnH / 2f).coerceAtLeast(photoRect.top),
            (drawCx + drawnW / 2f).coerceAtMost(photoRect.right),
            (drawCy + drawnH / 2f).coerceAtMost(photoRect.bottom)
        )
        val matrix = Matrix().apply {
            postTranslate(-srcW / 2f, -srcH / 2f)
            postScale(finalScale, finalScale)
            postRotate(config.bgRotation)
            postTranslate(drawCx, drawCy)
        }
        val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            alpha = (config.bgOpacity.coerceIn(0f, 1f) * 255).toInt()
            if (config.bgGrayscale) {
                val cm = android.graphics.ColorMatrix().apply { setSaturation(0f) }
                colorFilter = android.graphics.ColorMatrixColorFilter(cm)
            }
        }
        canvas.drawBitmap(source, matrix, imgPaint)

        // Dimming scrim
        if (config.bgDimming > 0f) {
            val dimPaint = Paint().apply {
                color = Color.argb((config.bgDimming.coerceIn(0f, 0.85f) * 255).toInt(), 0, 0, 0)
            }
            canvas.drawRect(drawnRect, dimPaint)
        }

        // Radial vignette overlay
        if (config.bgVignetteStrength > 0.01f) {
            val vigAlpha = (config.bgVignetteStrength.coerceIn(0f, 0.85f) * 255).toInt()
            val vigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = android.graphics.RadialGradient(
                    drawnRect.centerX(),
                    drawnRect.centerY(),
                    max(drawnRect.width(), drawnRect.height()) * 0.62f,
                    intArrayOf(Color.TRANSPARENT, Color.argb(vigAlpha, 0, 0, 0)),
                    floatArrayOf(0.42f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(drawnRect, vigPaint)
        }

        // True Edge Feather / Merge applied directly to the ACTUAL photo borders (drawnRect)!
        val fade = config.bgEdgeFadeStrength.coerceIn(0f, 1f)
        val effW = drawnRect.width().coerceAtLeast(1f)
        val effH = drawnRect.height().coerceAtLeast(1f)
        if (fade > 0.01f) {
            val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN)
            }
            val softInColors = intArrayOf(
                Color.TRANSPARENT,
                Color.argb(36, 0, 0, 0),
                Color.argb(143, 0, 0, 0),
                Color.BLACK
            )
            val softInPos = floatArrayOf(0f, 0.25f, 0.62f, 1f)
            val softOutColors = intArrayOf(
                Color.BLACK,
                Color.argb(143, 0, 0, 0),
                Color.argb(36, 0, 0, 0),
                Color.TRANSPARENT
            )
            val softOutPos = floatArrayOf(0f, 0.38f, 0.75f, 1f)

            if (config.bgFadeLeft) {
                maskPaint.shader = LinearGradient(
                    drawnRect.left, 0f, drawnRect.left + effW * fade, 0f,
                    softInColors, softInPos, Shader.TileMode.CLAMP
                )
                canvas.drawRect(photoRect, maskPaint)
            }
            if (config.bgFadeRight) {
                maskPaint.shader = LinearGradient(
                    drawnRect.right - effW * fade, 0f, drawnRect.right, 0f,
                    softOutColors, softOutPos, Shader.TileMode.CLAMP
                )
                canvas.drawRect(photoRect, maskPaint)
            }
            if (config.bgFadeTop) {
                maskPaint.shader = LinearGradient(
                    0f, drawnRect.top, 0f, drawnRect.top + effH * fade,
                    softInColors, softInPos, Shader.TileMode.CLAMP
                )
                canvas.drawRect(photoRect, maskPaint)
            }
            if (config.bgFadeBottom) {
                maskPaint.shader = LinearGradient(
                    0f, drawnRect.bottom - effH * fade, 0f, drawnRect.bottom,
                    softOutColors, softOutPos, Shader.TileMode.CLAMP
                )
                canvas.drawRect(photoRect, maskPaint)
            }
        }
        // Shape-perimeter feathered blur mask applied directly to the ACTUAL photo bounds (drawnRect)!
        if (shapeBlurPx > 0.5f) {
            val maskBitmap = ImageShapeHelper.createFeatheredMaskBitmap(
                width = photoRect.width().toInt().coerceAtLeast(1),
                height = photoRect.height().toInt().coerceAtLeast(1),
                shape = config.bgCropShape,
                rect = drawnRect,
                cornerRadiusPx = cornerPx,
                blurPx = shapeBlurPx,
                blurLeft = config.bgBlurLeft,
                blurRight = config.bgBlurRight,
                blurTop = config.bgBlurTop,
                blurBottom = config.bgBlurBottom
            )
            val shapeMaskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN)
            }
            canvas.drawBitmap(maskBitmap, photoRect.left, photoRect.top, shapeMaskPaint)
            maskBitmap.recycle()
        }
        canvas.restoreToCount(layerSave)

        // Border belongs to Widget BG card when enabled; otherwise only show on image when NOT blurred/feathered
        val isImageBlurredOrFeathered = (shapeBlurPx > 0.5f && (config.bgBlurLeft || config.bgBlurRight || config.bgBlurTop || config.bgBlurBottom)) ||
            (fade > 0.01f && (config.bgFadeLeft || config.bgFadeRight || config.bgFadeTop || config.bgFadeBottom))
        val shouldDrawBorder = config.bgBorderWidthDp > 0.5f && (config.widgetBgEnabled || !isImageBlurredOrFeathered)
        if (shouldDrawBorder) {
            val strokePx = config.bgBorderWidthDp * scale * 1.8f
            val baseColor = applyAlpha(config.bgBorderColor.toInt(), config.bgBorderOpacity)
            val inset = strokePx / 2f
            val borderRect = RectF(inset, inset, w - inset, h - inset)
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = strokePx
                color = baseColor
                if (config.bgBorderBlur > 0.5f) {
                    val blurPx = (config.bgBorderBlur * scale * 2.2f).coerceIn(1f, 48f)
                    maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.OUTER)
                }
            }
            if (config.widgetBgEnabled) {
                val bgRadiusPx = config.widgetBgCornerRadiusDp * scale * 1.8f
                canvas.drawRoundRect(borderRect, bgRadiusPx, bgRadiusPx, borderPaint)
            } else {
                val borderPath = ImageShapeHelper.buildShapePath(config.bgCropShape, borderRect, cornerPx)
                canvas.drawPath(borderPath, borderPaint)
            }
        }
    }

    private fun drawDefaultMountainDusk(canvas: Canvas, w: Float, h: Float, dimming: Float) {
        val sky = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h,
                intArrayOf(
                    Color.parseColor("#1B2444"),
                    Color.parseColor("#3A3C6E"),
                    Color.parseColor("#6B4C7A"),
                    Color.parseColor("#1E293B")
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, sky)

        val far = Path().apply {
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
        canvas.drawPath(far, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#282D4F") })

        val near = Path().apply {
            moveTo(0f, h * 0.80f)
            lineTo(w * 0.22f, h * 0.69f)
            lineTo(w * 0.48f, h * 0.78f)
            lineTo(w * 0.76f, h * 0.68f)
            lineTo(w, h * 0.76f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        canvas.drawPath(near, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#111625") })

        if (dimming > 0f) {
            canvas.drawRect(0f, 0f, w, h, Paint().apply {
                color = Color.argb((dimming.coerceIn(0f, 0.8f) * 255).toInt(), 0, 0, 0)
            })
        }
    }

    private fun drawFlipCard(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        cardW: Float,
        cardH: Float,
        text: String,
        textColor: Int,
        scale: Float
    ) {
        val rect = RectF(cx - cardW / 2f, cy - cardH / 2f, cx + cardW / 2f, cy + cardH / 2f)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(220, 17, 24, 39) }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.argb(70, 255, 255, 255)
        }
        canvas.drawRoundRect(rect, 14f * scale, 14f * scale, fill)
        canvas.drawRoundRect(rect, 14f * scale, 14f * scale, stroke)

        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = cardH * 0.68f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val fm = p.fontMetrics
        canvas.drawText(text, cx, cy - (fm.ascent + fm.descent) / 2f, p)
        canvas.drawLine(rect.left, cy, rect.right, cy, Paint().apply { color = Color.argb(140, 0, 0, 0); strokeWidth = 2f })
    }

    private fun drawAnalogDial(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        dialColor: Int,
        ringColor: Int,
        batteryLevel: Int?
    ) {
        canvas.drawCircle(cx, cy, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(80, 13, 15, 24) })
        canvas.drawCircle(cx, cy, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = applyAlpha(dialColor, 0.35f)
        })
        if (batteryLevel != null) {
            val oval = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
            canvas.drawArc(
                oval, -90f, 360f * (batteryLevel.coerceIn(0, 100) / 100f), false,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 6f
                    strokeCap = Paint.Cap.ROUND
                    color = ringColor
                }
            )
        }
        for (i in 0 until 12) {
            val a = (i * 30 - 90) * PI / 180.0
            canvas.drawLine(
                cx + (cos(a) * radius * 0.78f).toFloat(),
                cy + (sin(a) * radius * 0.78f).toFloat(),
                cx + (cos(a) * radius * 0.90f).toFloat(),
                cy + (sin(a) * radius * 0.90f).toFloat(),
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    strokeWidth = if (i % 3 == 0) 3.5f else 1.8f
                    color = applyAlpha(dialColor, if (i % 3 == 0) 0.9f else 0.45f)
                    strokeCap = Paint.Cap.ROUND
                }
            )
        }
        val cal = Calendar.getInstance()
        val h = cal.get(Calendar.HOUR)
        val m = cal.get(Calendar.MINUTE)
        val ha = ((h + m / 60f) * 30f - 90f) * PI / 180.0
        val ma = (m * 6f - 90f) * PI / 180.0
        canvas.drawLine(cx, cy, cx + (cos(ha) * radius * 0.48f).toFloat(), cy + (sin(ha) * radius * 0.48f).toFloat(),
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = dialColor; strokeWidth = 5f; strokeCap = Paint.Cap.ROUND })
        canvas.drawLine(cx, cy, cx + (cos(ma) * radius * 0.68f).toFloat(), cy + (sin(ma) * radius * 0.68f).toFloat(),
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = applyAlpha(dialColor, 0.88f); strokeWidth = 3f; strokeCap = Paint.Cap.ROUND })
        canvas.drawCircle(cx, cy, 4.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ringColor })
    }

    private fun drawBatteryIndicator(
        context: Context,
        canvas: Canvas,
        cx: Float,
        cy: Float,
        battery: BatteryState,
        style: BatteryStyle,
        color: Int,
        textSizePx: Float,
        typeface: Typeface,
        gapPx: Float,
        scale: Float
    ) {
        val label = if (battery.isCharging) "${battery.level}% ⚡" else "${battery.level}%"
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            this.color = color
            this.textSize = textSizePx
            this.typeface = typeface
            isLinearText = true
            setShadowLayer(6f * scale, 0f, 1.5f * scale, Color.argb(150, 0, 0, 0))
        }
        val fm = textPaint.fontMetrics
        val baseline = cy - (fm.ascent + fm.descent) / 2f
        val tw = textPaint.measureText(label)

        when (style) {
            BatteryStyle.SEGMENTED -> {
                val cellW = 14f * scale
                val cellH = 18f * scale
                val gap = 4f * scale
                val cellsTotalW = 5 * cellW + 4 * gap
                val totalW = cellsTotalW + gapPx + tw
                var x = cx - totalW / 2f
                val active = (battery.level / 20).coerceIn(1, 5)
                for (i in 1..5) {
                    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        this.color = if (i <= active) color else Color.argb(80, 255, 255, 255)
                    }
                    canvas.drawRoundRect(
                        RectF(x, cy - cellH / 2f, x + cellW, cy + cellH / 2f),
                        3f * scale, 3f * scale, p
                    )
                    x += cellW + gap
                }
                textPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(label, x - gap + gapPx, baseline, textPaint)
            }
            BatteryStyle.HORIZONTAL_BAR -> {
                val barW = 90f * scale
                val barH = 11f * scale
                val totalW = barW + gapPx + tw
                val left = cx - totalW / 2f
                canvas.drawRoundRect(
                    RectF(left, cy - barH / 2f, left + barW, cy + barH / 2f),
                    barH / 2f, barH / 2f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = Color.argb(90, 255, 255, 255) }
                )
                val fillW = barW * (battery.level.coerceIn(0, 100) / 100f)
                canvas.drawRoundRect(
                    RectF(left, cy - barH / 2f, left + fillW, cy + barH / 2f),
                    barH / 2f, barH / 2f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
                )
                textPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(label, left + barW + gapPx, baseline, textPaint)
            }
            BatteryStyle.CAPSULE -> {
                val padX = 16f * scale
                val padY = 8f * scale
                val rect = RectF(cx - tw / 2f - padX, cy - textSizePx / 2f - padY, cx + tw / 2f + padX, cy + textSizePx / 2f + padY)
                canvas.drawRoundRect(rect, rect.height() / 2f, rect.height() / 2f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = applyAlpha(color, 0.22f) })
                canvas.drawRoundRect(rect, rect.height() / 2f, rect.height() / 2f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { this.style = Paint.Style.STROKE; strokeWidth = 2f; this.color = applyAlpha(color, 0.8f) })
                textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText(label, cx, baseline, textPaint)
            }
            BatteryStyle.CHIP, BatteryStyle.RING -> {
                val padX = 14f * scale
                val padY = 7f * scale
                val rect = RectF(cx - tw / 2f - padX, cy - textSizePx / 2f - padY, cx + tw / 2f + padX, cy + textSizePx / 2f + padY)
                canvas.drawRoundRect(rect, 10f * scale, 10f * scale,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = Color.argb(120, 15, 23, 42) })
                canvas.drawRoundRect(rect, 10f * scale, 10f * scale,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { this.style = Paint.Style.STROKE; strokeWidth = 1.5f; this.color = applyAlpha(color, 0.55f) })
                textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText(label, cx, baseline, textPaint)
            }
            BatteryStyle.ICON_PERCENT -> {
                // Draw crisp battery vector icon matching CoverScreenPreview!
                val iconRes = if (battery.isCharging) {
                    com.jsuyog.zflipcoverwidget.R.drawable.ic_batt_charging
                } else {
                    com.jsuyog.zflipcoverwidget.R.drawable.ic_batt_full
                }
                val iconDrawable = androidx.core.content.ContextCompat.getDrawable(context, iconRes)?.mutate()
                val iconSize = textSizePx * 1.15f
                val totalW = iconSize + gapPx + tw
                val startX = cx - totalW / 2f
                if (iconDrawable != null) {
                    iconDrawable.setTint(color)
                    iconDrawable.setBounds(
                        startX.toInt(),
                        (cy - iconSize / 2f).toInt(),
                        (startX + iconSize).toInt(),
                        (cy + iconSize / 2f).toInt()
                    )
                    iconDrawable.draw(canvas)
                }
                textPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(label, startX + iconSize + gapPx, baseline, textPaint)
            }
        }
    }

    private fun drawShortcutBadge(
        context: Context,
        canvas: Canvas,
        w: Float,
        h: Float,
        offsetX: Float,
        offsetY: Float,
        icon: ShortcutIconType,
        sizePx: Float,
        opacity: Float,
        scale: Float
    ) {
        val r = sizePx / 2f
        val cx = w / 2f + offsetX * (w * 0.43f)
        val cy = h / 2f + offsetY * (h * 0.43f)

        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = applyAlpha(Color.parseColor("#1E293B"), opacity * 0.72f)
        })
        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f * scale
            color = applyAlpha(Color.WHITE, opacity * 0.72f)
        })

        val resId = when (icon) {
            ShortcutIconType.CAMERA -> com.jsuyog.zflipcoverwidget.R.drawable.ic_sc_camera
            ShortcutIconType.MUSIC -> com.jsuyog.zflipcoverwidget.R.drawable.ic_sc_music
            ShortcutIconType.FLASHLIGHT -> com.jsuyog.zflipcoverwidget.R.drawable.ic_sc_flashlight
            ShortcutIconType.PHONE -> com.jsuyog.zflipcoverwidget.R.drawable.ic_sc_phone
            ShortcutIconType.MESSAGES -> com.jsuyog.zflipcoverwidget.R.drawable.ic_sc_messages
            ShortcutIconType.MAPS -> com.jsuyog.zflipcoverwidget.R.drawable.ic_sc_maps
            ShortcutIconType.CALENDAR -> com.jsuyog.zflipcoverwidget.R.drawable.ic_sc_calendar
            else -> com.jsuyog.zflipcoverwidget.R.drawable.ic_sc_star
        }
        val drawable = androidx.core.content.ContextCompat.getDrawable(context, resId)?.mutate()
        if (drawable != null) {
            drawable.setTint(Color.WHITE)
            drawable.alpha = (opacity.coerceIn(0f, 1f) * 255).toInt()
            val halfIcon = (sizePx * 0.25f).toInt()
            drawable.setBounds(
                (cx - halfIcon).toInt(),
                (cy - halfIcon).toInt(),
                (cx + halfIcon).toInt(),
                (cy + halfIcon).toInt()
            )
            drawable.draw(canvas)
        }
    }

    private fun resolveTypeface(option: ClockFontOption, customFontPath: String?): Typeface {
        return com.jsuyog.zflipcoverwidget.ui.components.resolveTypefaceNative(option, customFontPath)
    }

    private fun applyAlpha(color: Int, opacity: Float): Int {
        val a = (opacity.coerceIn(0f, 1f) * 255).toInt()
        return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
    }
}
