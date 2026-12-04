package com.birthdayreminder.ui.card

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.birthdayreminder.R
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

/**
 * Produces the PNG that is sent to a recipient.
 *
 * Native Canvas, not a screenshot: a fixed 1080 × 1350 image, no navigation
 * chrome, and the same bundled families and layout order as the on-screen
 * artifact.
 */
object CardImageRenderer {
    private const val TAG = "CardImageRenderer"

    /** Portrait 4:5. */
    const val WIDTH_PX = 1080
    const val HEIGHT_PX = 1350

    private const val CORNER_RADIUS = 72f
    private const val MARGIN = 96f
    private const val SHARE_DIR = "shared_cards"

    private const val GROUND = 0xFF0E1216.toInt()
    private const val CARD_INK = 0xFFEAF2F3.toInt()
    private const val CARD_MUTED = 0xFF9FADB2.toInt()
    private const val CHIP_INK = 0xFF1A1A17.toInt()
    private var fontCache: Typeface? = null

    /** The card's fixed ink, exposed for the contrast invariant test. */
    fun cardInkColor(): Color = Color(0xFFEAF2F3)

    /**
     * Renders the card and writes it to the shared cache.
     */
    fun renderAndWrite(
        context: Context,
        name: String,
        ageTurning: Int,
        birthDate: LocalDate,
        occasionDate: LocalDate,
        senderName: String,
        message: CardMessage,
        createdAtYear: Int?,
        fileName: String,
    ): Uri? {
        val bitmap =
            runCatching {
                render(
                    context = context,
                    name = name,
                    ageTurning = ageTurning,
                    birthDate = birthDate,
                    occasionDate = occasionDate,
                    senderName = senderName,
                    message = message,
                    createdAtYear = createdAtYear,
                )
            }.getOrNull()
                ?: return null

        return try {
            val dir = File(context.cacheDir, SHARE_DIR).apply { mkdirs() }
            val file = File(dir, "$fileName.png")
            FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
            bitmap.recycle()
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to write card image", e)
            null
        }
    }

    /**
     * Writes the card into the device's Pictures collection.
     */
    fun saveToGallery(
        context: Context,
        name: String,
        ageTurning: Int,
        birthDate: LocalDate,
        occasionDate: LocalDate,
        senderName: String,
        message: CardMessage,
        createdAtYear: Int?,
    ): Uri? =
        runCatching {
            val bitmap =
                render(
                    context = context,
                    name = name,
                    ageTurning = ageTurning,
                    birthDate = birthDate,
                    occasionDate = occasionDate,
                    senderName = senderName,
                    message = message,
                    createdAtYear = createdAtYear,
                ) ?: return null

            val values =
                ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, "birf-dae-$name.png")
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Birf Dae")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }

            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            if (uri == null) return null

            val written =
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                } == true

            if (!written) {
                resolver.delete(uri, null, null)
                return null
            }

            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            uri
        }.getOrNull()

    /**
     * Draws the card onto a fresh bitmap.
     *
     * @param context used to load the bundled families; null falls back to the
     *   platform sans, which keeps the bitmap renderer unit-testable
     */
    fun render(
        name: String,
        ageTurning: Int,
        birthDate: LocalDate,
        occasionDate: LocalDate,
        senderName: String,
        message: CardMessage,
        createdAtYear: Int?,
        context: Context? = null,
    ): Bitmap? {
        val stops = CardGradient.forBirthDate(birthDate)
        if (stops.isEmpty()) return null
        val washA = stops.first().toArgb()
        val washB = stops.last().toArgb()
        val mute = CARD_MUTED

        val bitmap = Bitmap.createBitmap(WIDTH_PX, HEIGHT_PX, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val card = roundedRectPath(WIDTH_PX, HEIGHT_PX, CORNER_RADIUS)

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = GROUND }
        canvas.drawPath(card, cardPaint)

        // Two birth-date washes, clipped to the card.
        canvas.save()
        canvas.clipPath(card)
        val washPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader =
                    RadialGradient(
                        WIDTH_PX * 0.10f,
                        HEIGHT_PX * 0.04f,
                        WIDTH_PX * 0.80f,
                        blend(GROUND, washA, 0.40f),
                        0x00000000,
                        Shader.TileMode.CLAMP,
                    )
            }
        canvas.drawRect(0f, 0f, WIDTH_PX.toFloat(), HEIGHT_PX.toFloat(), washPaint)
        washPaint.shader =
            RadialGradient(
                WIDTH_PX * 0.94f,
                HEIGHT_PX * 0.92f,
                WIDTH_PX * 0.72f,
                blend(GROUND, washB, 0.24f),
                0x00000000,
                Shader.TileMode.CLAMP,
            )
        canvas.drawRect(0f, 0f, WIDTH_PX.toFloat(), HEIGHT_PX.toFloat(), washPaint)
        canvas.drawColor(0x990E1216.toInt())
        canvas.restore()

        // Rim, lip.
        val rim =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = 0x13FFFFFF
            }
        canvas.drawPath(insetPath(card, 1f), rim)
        val lip = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x66000000 }
        canvas.save()
        canvas.translate(0f, 4f)
        canvas.drawPath(card, lip)
        canvas.restore()

        val spaceMedium = font(context, R.font.space_grotesk_500, Typeface.NORMAL)
        val spaceBold = font(context, R.font.space_grotesk_600, Typeface.BOLD)
        val interBold = font(context, R.font.inter_tight_700, Typeface.BOLD)
        fontCache = spaceBold

        var y = MARGIN + 40f
        drawCentered(canvas, "HAPPY BIRTHDAY", 34f, y, mute, interBold, 0.20f)

        y += 64f
        drawChip(canvas, birthDate, stops.first().toArgb(), y)
        y += 250f

        y =
            drawWrappedCentered(
                canvas = canvas,
                text = name,
                paint = paint(132f, CARD_INK, spaceBold),
                maxWidth = WIDTH_PX - MARGIN * 2,
                maxLines = 2,
                startY = y + 120f,
                lineHeight = 148f,
            )
        y += 8f
        drawCentered(
            canvas = canvas,
            text = "turning $ageTurning",
            size = 52f,
            baseline = y + 44f,
            color = mute,
            typeface = spaceMedium,
            letterSpacing = 0f,
        )
        y += 84f
        drawCentered(
            canvas = canvas,
            text = occasionDate.format(CARD_DATE_FORMAT),
            size = 40f,
            baseline = y,
            color = mute,
            typeface = interBold,
            letterSpacing = 0f,
        )
        y += 100f
        drawPill(
            canvas,
            com.birthdayreminder.domain.util.ZodiacUtils.getZodiacSign(birthDate.month, birthDate.dayOfMonth),
            44f,
            y,
            CARD_INK,
        )

        val footer = HEIGHT_PX - MARGIN - 80f
        val messageTop = y + 100f
        val messageLines = ((footer - messageTop) / 64f).toInt().coerceIn(1, 4)
        drawWrappedCentered(
            canvas = canvas,
            text = "\u201C${message.text}\u201D",
            paint = paint(48f, CARD_INK, spaceMedium),
            maxWidth = WIDTH_PX - MARGIN * 2 - 40f,
            maxLines = messageLines,
            startY = messageTop,
            lineHeight = 64f,
        )

        if (createdAtYear != null) {
            drawCentered(canvas, "on your list since $createdAtYear", 36f, footer + 10f, mute, interBold, 0f)
        }
        drawCentered(canvas, attributionLine(senderName), 34f, footer + 80f, mute, interBold, 0f)

        return bitmap
    }

    private fun paint(
        size: Float,
        color: Int,
        typeface: Typeface?,
        letterSpacing: Float = 0f,
    ): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            this.typeface = typeface
            this.letterSpacing = letterSpacing
        }

    private fun font(
        context: Context?,
        id: Int,
        style: Int,
    ): Typeface? =
        context?.let { runCatching { ResourcesCompat.getFont(it, id) }.getOrNull() }
            ?: Typeface.create(Typeface.SANS_SERIF, style)

    private fun drawCentered(
        canvas: Canvas,
        text: String,
        size: Float,
        baseline: Float,
        color: Int,
        typeface: Typeface?,
        letterSpacing: Float,
    ) {
        val paint = paint(size, color, typeface, letterSpacing)
        val x = (WIDTH_PX - paint.measureText(text)) / 2f
        canvas.drawText(text, x, baseline, paint)
    }

    private fun drawWrappedCentered(
        canvas: Canvas,
        text: String,
        paint: Paint,
        maxWidth: Float,
        maxLines: Int,
        startY: Float,
        lineHeight: Float,
    ): Float {
        val words = text.split(' ')
        val lines = mutableListOf<String>()
        var current = ""
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth || current.isEmpty()) {
                current = candidate
            } else {
                lines += current
                current = word
                if (lines.size == maxLines) break
            }
        }
        if (lines.size < maxLines && current.isNotEmpty()) lines += current
        var y = startY
        lines.take(maxLines).forEachIndexed { index, line ->
            val shown =
                if (index == maxLines - 1 && paint.measureText(line) > maxWidth) {
                    ellipsize(line, paint, maxWidth)
                } else {
                    line
                }
            val x = (WIDTH_PX - paint.measureText(shown)) / 2f
            canvas.drawText(shown, x, y, paint)
            y += lineHeight
        }
        return y
    }

    private fun ellipsize(
        text: String,
        paint: Paint,
        maxWidth: Float,
    ): String {
        var value = text
        while (value.isNotEmpty() && paint.measureText("$value…") > maxWidth) {
            value = value.dropLast(1)
        }
        return "$value…"
    }

    private fun drawChip(
        canvas: Canvas,
        date: LocalDate,
        washi: Int,
        y: Float,
    ) {
        val size = 250f
        val left = (WIDTH_PX - size) / 2f
        val rect = RectF(left, y, left + size, y + size)
        val fill =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader =
                    android.graphics.LinearGradient(
                        left,
                        y,
                        left,
                        y + size,
                        blend(washi, 0xFFFFFFFF.toInt(), 0.10f),
                        washi,
                        Shader.TileMode.CLAMP,
                    )
            }
        canvas.drawRoundRect(rect, 56f, 56f, fill)
        val month = date.month.name.take(3)
        drawCentered(canvas, month, 34f, y + 94f, CHIP_INK, fontCache, 0.16f)
        drawCentered(canvas, date.dayOfMonth.toString(), 100f, y + 194f, CHIP_INK, fontCache, 0f)
    }

    private fun drawPill(
        canvas: Canvas,
        text: String,
        size: Float,
        baseline: Float,
        ink: Int,
    ) {
        val paint = paint(size, ink, fontCache, 0.02f)
        val width = paint.measureText(text) + size * 2.2f
        val height = size * 1.7f
        val left = (WIDTH_PX - width) / 2f
        val top = baseline - height * 0.72f
        val pill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blend(GROUND, 0xFFFFFFFF.toInt(), 0.10f) }
        canvas.drawRoundRect(
            RectF(left, top, left + width, top + height),
            height / 2f,
            height / 2f,
            pill,
        )
        canvas.drawText(
            text,
            (WIDTH_PX - paint.measureText(text)) / 2f,
            top + height * 0.68f,
            paint,
        )
    }

    private fun roundedRectPath(
        width: Int,
        height: Int,
        radius: Float,
    ): android.graphics.Path =
        android.graphics.Path().apply {
            addRoundRect(
                RectF(0f, 0f, width.toFloat(), height.toFloat()),
                radius,
                radius,
                android.graphics.Path.Direction.CW,
            )
        }

    private fun insetPath(
        path: android.graphics.Path,
        inset: Float,
    ): android.graphics.Path {
        val bounds = RectF()
        path.computeBounds(bounds, true)
        return android.graphics.Path().apply {
            addRoundRect(
                RectF(bounds.left + inset, bounds.top + inset, bounds.right - inset, bounds.bottom - inset),
                CORNER_RADIUS - inset,
                CORNER_RADIUS - inset,
                android.graphics.Path.Direction.CW,
            )
        }
    }

    private fun blend(
        from: Int,
        to: Int,
        amount: Float,
    ): Int {
        val t = amount.coerceIn(0f, 1f)

        fun channel(shift: Int): Int {
            val a = (from shr shift) and 0xFF
            val b = (to shr shift) and 0xFF
            return (a + (b - a) * t).toInt().coerceIn(0, 255)
        }
        return (0xFF shl 24) or (channel(16) shl 16) or (channel(8) shl 8) or channel(0)
    }
}
