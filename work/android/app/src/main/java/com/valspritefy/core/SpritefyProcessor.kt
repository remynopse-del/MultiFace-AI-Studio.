package com.valspritefy.core

import android.graphics.Bitmap
import android.graphics.Color
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * Deterministic, offline sprite processing primitives.
 *
 * This module deliberately does not call a generative model, upload images, or alter
 * facial geometry. It is a first-pass pixel-art/export engine; segmentation, pose
 * estimation and identity-preserving redraw remain separate replaceable providers.
 */
object SpritefyProcessor {
    data class Options(
        val pixelSize: Int = 4,
        val paletteSize: Int = 16,
        val dither: Boolean = false,
        val transparentThreshold: Int = 8
    ) {
        init {
            require(pixelSize in 1..64) { "pixelSize must be between 1 and 64" }
            require(paletteSize in 2..256) { "paletteSize must be between 2 and 256" }
            require(transparentThreshold in 0..255) { "transparentThreshold must be between 0 and 255" }
        }
    }

    data class Sheet(
        val bitmap: Bitmap,
        val frameWidth: Int,
        val frameHeight: Int,
        val columns: Int,
        val rows: Int,
        val spacing: Int
    )

    /** Pixelates, quantises to an image-derived palette, and preserves source alpha. */
    fun process(source: Bitmap, options: Options = Options()): Bitmap {
        require(source.width > 0 && source.height > 0)
        val smallWidth = max(1, ceil(source.width.toDouble() / options.pixelSize).toInt())
        val smallHeight = max(1, ceil(source.height.toDouble() / options.pixelSize).toInt())
        val reduced = Bitmap.createScaledBitmap(source, smallWidth, smallHeight, true)
            .copy(Bitmap.Config.ARGB_8888, true)
        val pixels = IntArray(smallWidth * smallHeight)
        reduced.getPixels(pixels, 0, smallWidth, 0, 0, smallWidth, smallHeight)
        val palette = buildPalette(pixels, options.paletteSize, options.transparentThreshold)
        if (palette.isNotEmpty()) {
            if (options.dither) quantiseWithDither(pixels, smallWidth, smallHeight, palette, options.transparentThreshold)
            else quantise(pixels, palette, options.transparentThreshold)
        }
        reduced.setPixels(pixels, 0, smallWidth, 0, 0, smallWidth, smallHeight)
        val result = Bitmap.createScaledBitmap(reduced, source.width, source.height, false)
        if (result !== reduced) reduced.recycle()
        return result
    }

    /** Packs equal-sized frames in row-major order; frames are not resized or cropped. */
    fun packSpriteSheet(frames: List<Bitmap>, columns: Int = 4, spacing: Int = 0): Sheet {
        require(frames.isNotEmpty()) { "At least one frame is required" }
        require(columns > 0) { "columns must be positive" }
        require(spacing >= 0) { "spacing cannot be negative" }
        val w = frames.first().width
        val h = frames.first().height
        require(w > 0 && h > 0 && frames.all { it.width == w && it.height == h }) {
            "All frames must have identical dimensions"
        }
        val cols = min(columns, frames.size)
        val rows = ceil(frames.size.toDouble() / cols).toInt()
        val sheet = Bitmap.createBitmap(cols * w + (cols + 1) * spacing,
            rows * h + (rows + 1) * spacing, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(sheet)
        canvas.drawColor(Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR)
        frames.forEachIndexed { index, frame ->
            val x = spacing + (index % cols) * (w + spacing)
            val y = spacing + (index / cols) * (h + spacing)
            canvas.drawBitmap(frame, x.toFloat(), y.toFloat(), null)
        }
        return Sheet(sheet, w, h, cols, rows, spacing)
    }

    /**
     * Writes a portable ZIP: frame PNGs, sheet PNG, and a machine-readable manifest.
     * The supplied OutputStream is closed when this method returns.
     */
    fun exportZip(
        frames: List<Bitmap>,
        output: OutputStream,
        columns: Int = 4,
        spacing: Int = 0,
        options: Options = Options()
    ) {
        require(frames.isNotEmpty())
        val sheet = packSpriteSheet(frames, columns, spacing)
        ZipOutputStream(output).use { zip ->
            frames.forEachIndexed { index, frame ->
                zip.putNextEntry(ZipEntry("frames/frame_%04d.png".format(index)))
                frame.compress(Bitmap.CompressFormat.PNG, 100, zip)
                zip.closeEntry()
            }
            zip.putNextEntry(ZipEntry("sprite_sheet.png"))
            sheet.bitmap.compress(Bitmap.CompressFormat.PNG, 100, zip)
            zip.closeEntry()

            val manifest = JSONObject()
                .put("format", "val-spritefy-export")
                .put("version", 1)
                .put("frameCount", frames.size)
                .put("frameWidth", sheet.frameWidth)
                .put("frameHeight", sheet.frameHeight)
                .put("columns", sheet.columns)
                .put("rows", sheet.rows)
                .put("spacing", sheet.spacing)
                .put("pixelSize", options.pixelSize)
                .put("paletteSize", options.paletteSize)
                .put("dither", options.dither)
                .put("alpha", "preserved")
                .put("frameOrder", JSONArray().apply {
                    frames.indices.forEach { put("frames/frame_%04d.png".format(it)) }
                })
            zip.putNextEntry(ZipEntry("manifest.json"))
            zip.write(manifest.toString(2).toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
        sheet.bitmap.recycle()
    }

    private fun buildPalette(pixels: IntArray, limit: Int, alphaThreshold: Int): IntArray {
        val counts = HashMap<Int, Int>()
        pixels.forEach { color ->
            if (Color.alpha(color) > alphaThreshold) {
                val key = (Color.red(color) shr 3 shl 10) or
                    (Color.green(color) shr 3 shl 5) or (Color.blue(color) shr 3)
                counts[key] = (counts[key] ?: 0) + 1
            }
        }
        return counts.entries.sortedByDescending { it.value }.take(limit).map { entry ->
            val r = ((entry.key shr 10) and 31) * 255 / 31
            val g = ((entry.key shr 5) and 31) * 255 / 31
            val b = (entry.key and 31) * 255 / 31
            Color.rgb(r, g, b)
        }.toIntArray()
    }

    private fun quantise(pixels: IntArray, palette: IntArray, alphaThreshold: Int) {
        for (i in pixels.indices) {
            val c = pixels[i]
            val a = Color.alpha(c)
            if (a <= alphaThreshold) pixels[i] = Color.TRANSPARENT
            else {\n                val mapped = nearest(c, palette)\n                pixels[i] = Color.argb(a, Color.red(mapped), Color.green(mapped), Color.blue(mapped))\n            }
        }
    }

    private fun quantiseWithDither(p: IntArray, width: Int, height: Int, palette: IntArray, alphaThreshold: Int) {
        val r = DoubleArray(p.size) { Color.red(p[it]).toDouble() }
        val g = DoubleArray(p.size) { Color.green(p[it]).toDouble() }
        val b = DoubleArray(p.size) { Color.blue(p[it]).toDouble() }
        for (y in 0 until height) for (x in 0 until width) {
            val i = y * width + x
            val a = Color.alpha(p[i])
            if (a <= alphaThreshold) { p[i] = Color.TRANSPARENT; continue }
            val old = Color.rgb(r[i].toInt().coerceIn(0, 255), g[i].toInt().coerceIn(0, 255), b[i].toInt().coerceIn(0, 255))
            val new = nearest(old, palette)
            p[i] = Color.argb(a, Color.red(new), Color.green(new), Color.blue(new))
            val er = r[i] - Color.red(new)
            val eg = g[i] - Color.green(new)
            val eb = b[i] - Color.blue(new)
            diffuse(r, g, b, x + 1, y, width, height, er, eg, eb, 7.0 / 16.0)
            diffuse(r, g, b, x - 1, y + 1, width, height, er, eg, eb, 3.0 / 16.0)
            diffuse(r, g, b, x, y + 1, width, height, er, eg, eb, 5.0 / 16.0)
            diffuse(r, g, b, x + 1, y + 1, width, height, er, eg, eb, 1.0 / 16.0)
        }
    }

    private fun diffuse(
        r: DoubleArray, g: DoubleArray, b: DoubleArray,
        x: Int, y: Int, width: Int, height: Int,
        er: Double, eg: Double, eb: Double, factor: Double
    ) {
        if (x !in 0 until width || y !in 0 until height) return
        val i = y * width + x
        r[i] = (r[i] + er * factor).coerceIn(0.0, 255.0)
        g[i] = (g[i] + eg * factor).coerceIn(0.0, 255.0)
        b[i] = (b[i] + eb * factor).coerceIn(0.0, 255.0)
    }

    private fun nearest(color: Int, palette: IntArray): Int {
        var best = palette[0]
        var bestDistance = Long.MAX_VALUE
        for (candidate in palette) {
            val dr = Color.red(color) - Color.red(candidate)
            val dg = Color.green(color) - Color.green(candidate)
            val db = Color.blue(color) - Color.blue(candidate)
            val distance = 30L * dr * dr + 59L * dg * dg + 11L * db * db
            if (distance < bestDistance) { bestDistance = distance; best = candidate }
        }
        return best
    }
}
