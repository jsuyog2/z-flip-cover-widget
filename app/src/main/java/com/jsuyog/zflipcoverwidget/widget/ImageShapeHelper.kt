package com.jsuyog.zflipcoverwidget.widget

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.jsuyog.zflipcoverwidget.data.ImageCropShape
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Shared vector shape path & feathered blur mask builder used by BOTH
 * WidgetRenderer.kt and CoverScreenPreview.kt so the preview and actual
 * home/cover screen widget match pixel-for-pixel.
 */
object ImageShapeHelper {

    fun buildShapePath(
        shape: ImageCropShape,
        rect: RectF,
        cornerRadiusPx: Float
    ): Path {
        val path = Path()
        val w = rect.width()
        val h = rect.height()
        val cx = rect.centerX()
        val cy = rect.centerY()
        val side = min(w, h)
        val half = side / 2f

        when (shape) {
            ImageCropShape.SQUARE -> {
                path.addRoundRect(rect, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW)
            }
            ImageCropShape.CIRCLE -> {
                path.addCircle(cx, cy, half, Path.Direction.CW)
            }
            ImageCropShape.OVAL -> {
                path.addOval(rect, Path.Direction.CW)
            }
            ImageCropShape.HEART -> {
                // Smooth symmetric cubic-bezier heart centered inside rect
                val hw = side * 0.48f
                val hh = side * 0.46f
                val topY = cy - hh * 0.42f
                val bottomY = cy + hh * 0.92f
                path.moveTo(cx, bottomY)
                path.cubicTo(
                    cx - hw * 1.15f, cy + hh * 0.25f,
                    cx - hw * 1.10f, cy - hh * 0.98f,
                    cx, topY
                )
                path.cubicTo(
                    cx + hw * 1.10f, cy - hh * 0.98f,
                    cx + hw * 1.15f, cy + hh * 0.25f,
                    cx, bottomY
                )
                path.close()
            }
            ImageCropShape.DIAMOND -> {
                path.moveTo(cx, rect.top)
                path.lineTo(rect.right, cy)
                path.lineTo(cx, rect.bottom)
                path.lineTo(rect.left, cy)
                path.close()
            }
            ImageCropShape.HEXAGON -> {
                val r = half * 0.98f
                for (i in 0 until 6) {
                    val angle = (i * 60.0 - 90.0) * PI / 180.0
                    val x = cx + (r * cos(angle)).toFloat()
                    val y = cy + (r * sin(angle)).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
            }
            ImageCropShape.STAR -> {
                val outerR = half * 0.98f
                val innerR = half * 0.45f
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) outerR else innerR
                    val angle = (i * 36.0 - 90.0) * PI / 180.0
                    val x = cx + (r * cos(angle)).toFloat()
                    val y = cy + (r * sin(angle)).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
            }
        }
        return path
    }

    /**
     * Generates a transparent ARGB_8888 alpha mask Bitmap of the shape with a
     * smooth blurred edge around its selected sides (Left / Right / Top / Bottom).
     * Selected sides are inset by ~blurPx so the fade reaches 0 alpha cleanly inside
     * the photo bounds without hard cuts or black boxes; unselected sides stay crisp.
     */
    fun createFeatheredMaskBitmap(
        width: Int,
        height: Int,
        shape: ImageCropShape,
        rect: RectF,
        cornerRadiusPx: Float,
        blurPx: Float,
        blurLeft: Boolean = true,
        blurRight: Boolean = true,
        blurTop: Boolean = true,
        blurBottom: Boolean = true
    ): Bitmap {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        val mask = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(mask)
        val anyBlurSide = blurLeft || blurRight || blurTop || blurBottom
        val allBlurSides = blurLeft && blurRight && blurTop && blurBottom
        val safeBlur = if (anyBlurSide) {
            blurPx.coerceIn(0f, min(rect.width(), rect.height()) * 0.30f)
        } else 0f

        if (safeBlur <= 0.5f) {
            // Crisp shape only (no blur requested or no sides enabled)
            val path = buildShapePath(shape, rect, cornerRadiusPx)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                style = Paint.Style.FILL
            }
            c.drawPath(path, paint)
            return mask
        }

        if (allBlurSides) {
            val insetRect = RectF(
                rect.left + safeBlur * 0.95f,
                rect.top + safeBlur * 0.95f,
                rect.right - safeBlur * 0.95f,
                rect.bottom - safeBlur * 0.95f
            )
            val path = buildShapePath(shape, insetRect, cornerRadiusPx)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                style = Paint.Style.FILL
                maskFilter = BlurMaskFilter(safeBlur, BlurMaskFilter.Blur.NORMAL)
            }
            c.drawPath(path, paint)
            return mask
        }

        // Directional soft edge blur:
        // 1. Draw the crisp shape mask first.
        val basePath = buildShapePath(shape, rect, cornerRadiusPx)
        val solidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        c.drawPath(basePath, solidPaint)

        // 2. Apply silky-smooth 4-stop DST_IN linear alpha falloffs ONLY on selected sides.
        val dstInPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN)
        }
        val blurDepth = (safeBlur * 2.1f).coerceIn(1f, min(rect.width(), rect.height()) * 0.65f)
        val softInColors = intArrayOf(
            Color.TRANSPARENT,
            Color.argb(38, 0, 0, 0),
            Color.argb(148, 0, 0, 0),
            Color.BLACK
        )
        val softInPos = floatArrayOf(0f, 0.25f, 0.62f, 1f)
        val softOutColors = intArrayOf(
            Color.BLACK,
            Color.argb(148, 0, 0, 0),
            Color.argb(38, 0, 0, 0),
            Color.TRANSPARENT
        )
        val softOutPos = floatArrayOf(0f, 0.38f, 0.75f, 1f)

        if (blurLeft) {
            dstInPaint.shader = android.graphics.LinearGradient(
                rect.left, 0f, rect.left + blurDepth, 0f,
                softInColors, softInPos, android.graphics.Shader.TileMode.CLAMP
            )
            c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), dstInPaint)
        }
        if (blurRight) {
            dstInPaint.shader = android.graphics.LinearGradient(
                rect.right - blurDepth, 0f, rect.right, 0f,
                softOutColors, softOutPos, android.graphics.Shader.TileMode.CLAMP
            )
            c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), dstInPaint)
        }
        if (blurTop) {
            dstInPaint.shader = android.graphics.LinearGradient(
                0f, rect.top, 0f, rect.top + blurDepth,
                softInColors, softInPos, android.graphics.Shader.TileMode.CLAMP
            )
            c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), dstInPaint)
        }
        if (blurBottom) {
            dstInPaint.shader = android.graphics.LinearGradient(
                0f, rect.bottom - blurDepth, 0f, rect.bottom,
                softOutColors, softOutPos, android.graphics.Shader.TileMode.CLAMP
            )
            c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), dstInPaint)
        }
        return mask
    }
}
