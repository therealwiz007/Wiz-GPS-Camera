package com.wizlabs.gpscamera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable

/**
 * The code-drawn matte map pin used on the gallery map: a flat drop in a data colour with a graphite lens head.
 * The colour is one of [GpsDataHex], picked per project (ordered, same meaning everywhere).
 */
object MapPin {
    private val cache = HashMap<Long, Bitmap>()

    fun drawable(context: Context, colorHex: Int = GpsDataHex[0]): Drawable {
        val density = context.resources.displayMetrics.density
        val w = (30 * density).toInt().coerceAtLeast(30)
        val h = (40 * density).toInt().coerceAtLeast(40)
        val key = (colorHex.toLong() shl 32) or (w.toLong() shl 16) or h.toLong()
        val bmp = cache.getOrPut(key) { render(w, h, colorHex) }
        return BitmapDrawable(context.resources, bmp)
    }

    private fun render(w: Int, h: Int, colorHex: Int): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val s = w / 30f
        c.scale(s, s)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = 0x40000000; c.drawOval(9f, 36.5f, 21f, 39f, p)
        val path = Path().apply {
            moveTo(15f, 37f)
            cubicTo(15f, 37f, 1.5f, 24f, 1.5f, 14.5f)
            arcTo(1.5f, 0f, 28.5f, 27f, 180f, 180f, false)
            cubicTo(28.5f, 24f, 15f, 37f, 15f, 37f)
            close()
        }
        p.color = 0xFF000000.toInt() or colorHex
        c.drawPath(path, p)
        p.color = 0xFF0B0F12.toInt(); c.drawCircle(15f, 14.5f, 7f, p)
        p.color = 0xFFE9EEF1.toInt(); c.drawCircle(15f, 14.5f, 2.6f, p)
        return bmp
    }
}