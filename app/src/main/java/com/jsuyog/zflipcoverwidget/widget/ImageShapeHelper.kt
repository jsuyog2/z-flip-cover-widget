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
     * smooth blurred edge around its ENTIRE perimeter (like the example screenshot).
     * Because the shape is inset by ~blurPx, the fade reaches 0 alpha cleanly inside
     * the canvas — never producing a hard cut or black box!
     */
    fun createFeatheredMaskBitmap(
        width: Int,
        height: Int,
        shape: ImageCropShape,
        rect: RectF,
        cornerRadiusPx: Float,
        blurPx: Float
    ): Bitmap {
        val mask = Bitmap.createBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        val c = Canvas(mask)
        val safeBlur = blurPx.coerceIn(0f, min(rect.width(), rect.height()) * 0.22f)
        val insetRect = if (safeBlur > 1f) {
            RectF(
                rect.left + safeBlur * 0.95f,
                rect.top + safeBlur * 0.95f,
                rect.right - safeBlur * 0.95f,
                rect.bottom - safeBlur * 0.95f
            )
        } else {
            rect
        }
        val path = buildShapePath(shape, insetRect, cornerRadiusPx)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
            if (safeBlur > 0.5f) {
                maskFilter = BlurMaskFilter(safeBlur, BlurMaskFilter.Blur.NORMAL)
            }
        }
        c.drawPath(path, paint)
        return mask
    }
}
