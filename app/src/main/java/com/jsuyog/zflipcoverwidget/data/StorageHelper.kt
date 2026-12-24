package com.jsuyog.zflipcoverwidget.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

object StorageHelper {
    private const val RAW_BG_FILE = "cover_bg_raw.jpg"
    private const val FLATTENED_BG_FILE = "cover_bg_flat.jpg"
    private const val CUSTOM_FONT_FILE = "custom_font.ttf"

    fun rawBgFile(context: Context): File = File(context.filesDir, RAW_BG_FILE)
    fun flattenedBgFile(context: Context): File = File(context.filesDir, FLATTENED_BG_FILE)
    fun customFontFile(context: Context): File = File(context.filesDir, CUSTOM_FONT_FILE)

    fun saveRawBackgroundFromUri(context: Context, uri: Uri): Boolean {
        return runCatching {
            val raw = decodeSampledBitmap(context, uri, 1200, 1200) ?: return false
            FileOutputStream(rawBgFile(context)).use { out ->
                raw.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            raw.recycle()
            true
        }.getOrDefault(false)
    }

    fun loadRawBackground(context: Context): Bitmap? {
        val file = rawBgFile(context)
        if (!file.exists()) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }

    fun loadFlattenedBackground(context: Context, maxDim: Int = 960): Bitmap? {
        val file = flattenedBgFile(context)
        if (!file.exists()) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            var sample = 1
            while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
                sample *= 2
            }
            BitmapFactory.decodeFile(
                file.absolutePath,
                BitmapFactory.Options().apply { inSampleSize = sample }
            )
        }.getOrNull()
    }

    /**
     * Loads a compact RGB_565 bitmap guaranteed well below Android's 1MB Binder IPC limit
     * so Samsung One UI launchers (e.g., S23 FE home screen) never drop or fail widget updates.
     */
    fun loadWidgetSafeBackground(context: Context, maxDim: Int = 420): Bitmap? {
        val file = flattenedBgFile(context).takeIf { it.exists() }
            ?: rawBgFile(context).takeIf { it.exists() }
            ?: return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            var sample = 1
            while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
                sample *= 2
            }
            BitmapFactory.decodeFile(
                file.absolutePath,
                BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
            )
        }.getOrNull()
    }

    fun clearCustomBackground(context: Context) {
        rawBgFile(context).delete()
        flattenedBgFile(context).delete()
    }

    /**
     * Renders the edited photo + borders + frame effects into a single cached JPEG
     * for fast cover-screen widget & overlay rendering.
     */
    fun flattenBackground(context: Context, config: WidgetConfig): Boolean {
        val source = loadRawBackground(context) ?: return false
        val outW = 748
        val outH = 720
        val outBitmap = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(outBitmap)

        // Base dark backdrop
        canvas.drawColor(Color.parseColor("#0D0F18"))

        val contentRect = RectF(0f, 0f, outW.toFloat(), outH.toFloat())
        val cornerPx = config.bgCornerRadiusDp * 2.2f

        // Frame geometry adjustments (original artwork presets)
        val photoRect = when (config.bgFrameEffect) {
            FrameEffect.POLAROID -> RectF(48f, 44f, outW - 48f, outH - 128f)
            FrameEffect.FILM_STRIP -> RectF(66f, 24f, outW - 66f, outH - 24f)
            FrameEffect.SOFT_GLOW -> RectF(34f, 34f, outW - 34f, outH - 34f)
            FrameEffect.SHAPED_CUTOUT -> RectF(28f, 28f, outW - 28f, outH - 28f)
            FrameEffect.LAYERED_PHOTO -> RectF(46f, 46f, outW - 46f, outH - 46f)
            FrameEffect.NONE -> contentRect
        }

        // Draw frame backdrops
        when (config.bgFrameEffect) {
            FrameEffect.POLAROID -> {
                val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F5F5F4") }
                canvas.drawRoundRect(RectF(28f, 24f, outW - 28f, outH - 24f), 26f, 26f, framePaint)
            }
            FrameEffect.FILM_STRIP -> {
                val stripPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#111318") }
                canvas.drawRect(contentRect, stripPaint)
                val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E5E7EB") }
                var y = 36f
                while (y < outH - 40f) {
                    canvas.drawRoundRect(RectF(16f, y, 48f, y + 34f), 6f, 6f, holePaint)
                    canvas.drawRoundRect(RectF(outW - 48f, y, outW - 16f, y + 34f), 6f, 6f, holePaint)
                    y += 72f
                }
            }
            FrameEffect.SOFT_GLOW -> {
                val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(180, 124, 58, 237)
                    maskFilter = BlurMaskFilter(36f, BlurMaskFilter.Blur.OUTER)
                }
                canvas.drawRoundRect(photoRect, cornerPx, cornerPx, glowPaint)
            }
            FrameEffect.LAYERED_PHOTO -> {
                val backPaint1 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(95, 139, 92, 246) }
                canvas.save()
                canvas.rotate(-5f, outW / 2f, outH / 2f)
                canvas.drawRoundRect(photoRect, cornerPx, cornerPx, backPaint1)
                canvas.restore()
                val backPaint2 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(80, 56, 189, 248) }
                canvas.save()
                canvas.rotate(4f, outW / 2f, outH / 2f)
                canvas.drawRoundRect(photoRect, cornerPx, cornerPx, backPaint2)
                canvas.restore()
            }
            else -> Unit
        }

        // Clip path for photo
        val clipPath = Path().apply {
            if (config.bgFrameEffect == FrameEffect.SHAPED_CUTOUT) {
                // Soft rounded squircle frame cutout
                addRoundRect(photoRect, 140f, 140f, Path.Direction.CW)
            } else {
                addRoundRect(photoRect, cornerPx, cornerPx, Path.Direction.CW)
            }
        }

        canvas.save()
        canvas.clipPath(clipPath)

        // Compute Fit/Fill + zoom + rotate + pan transform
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
        val matrix = Matrix().apply {
            postTranslate(-srcW / 2f, -srcH / 2f)
            postScale(finalScale, finalScale)
            postRotate(config.bgRotation)
            postTranslate(
                photoRect.centerX() + config.bgPanX * dstW * 0.45f,
                photoRect.centerY() + config.bgPanY * dstH * 0.45f
            )
        }

        val imgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            alpha = (config.bgOpacity.coerceIn(0.1f, 1f) * 255).toInt()
        }
        canvas.drawBitmap(source, matrix, imgPaint)

        // Dimming scrim
        if (config.bgDimming > 0f) {
            val dimPaint = Paint().apply {
                color = Color.argb((config.bgDimming.coerceIn(0f, 0.85f) * 255).toInt(), 0, 0, 0)
            }
            canvas.drawRect(photoRect, dimPaint)
        }

        canvas.restore()

        // Optional border
        if (config.bgBorderWidthDp > 0.5f) {
            val strokePx = config.bgBorderWidthDp * 2.5f
            val baseColor = config.bgBorderColor.toInt()
            val borderAlpha = (config.bgBorderOpacity.coerceIn(0f, 1f) * 255).toInt()
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = strokePx
                color = Color.argb(
                    borderAlpha,
                    Color.red(baseColor),
                    Color.green(baseColor),
                    Color.blue(baseColor)
                )
                if (config.bgBorderBlur > 0.5f) {
                    maskFilter = BlurMaskFilter(config.bgBorderBlur * 2f, BlurMaskFilter.Blur.NORMAL)
                }
            }
            val inset = strokePx / 2f
            val borderRect = RectF(
                photoRect.left + inset,
                photoRect.top + inset,
                photoRect.right - inset,
                photoRect.bottom - inset
            )
            if (config.bgFrameEffect == FrameEffect.SHAPED_CUTOUT) {
                canvas.drawRoundRect(borderRect, 140f, 140f, borderPaint)
            } else {
                canvas.drawRoundRect(borderRect, cornerPx, cornerPx, borderPaint)
            }
        }

        // Subtle vignette for text legibility if no heavy frame
        if (config.bgFrameEffect == FrameEffect.NONE) {
            val vignette = Paint().apply {
                shader = LinearGradient(
                    0f, 0f, 0f, outH.toFloat(),
                    intArrayOf(
                        Color.argb(70, 0, 0, 0),
                        Color.argb(15, 0, 0, 0),
                        Color.argb(120, 0, 0, 0)
                    ),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(contentRect, vignette)
        }

        val ok = runCatching {
            FileOutputStream(flattenedBgFile(context)).use { out ->
                outBitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            true
        }.getOrDefault(false)

        outBitmap.recycle()
        source.recycle()
        return ok
    }

    fun importCustomFont(context: Context, uri: Uri): Pair<String, String>? {
        return runCatching {
            val displayName = queryDisplayName(context, uri) ?: "CustomFont.ttf"
            val dest = customFontFile(context)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            // Verify the file is a valid font
            android.graphics.Typeface.createFromFile(dest)
            dest.absolutePath to displayName
        }.getOrNull()
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        }
    }

    private fun decodeSampledBitmap(context: Context, uri: Uri, reqW: Int, reqH: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var inSampleSize = 1
        while (bounds.outWidth / inSampleSize > reqW * 2 || bounds.outHeight / inSampleSize > reqH * 2) {
            inSampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
        return context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        }
    }
}
