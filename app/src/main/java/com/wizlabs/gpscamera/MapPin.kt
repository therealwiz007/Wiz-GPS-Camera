package com.wizlabs.gpscamera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable

/** The code-drawn teal map pin used on the gallery map (replaces osmdroid's default marker): a teal drop with a lens-ring head. */
object MapPin {
    private var cached: Bitmap? = null

    fun drawable(context: Context): Drawable {
        val density = context.resources.displayMetrics.density
        val w = (30 * density).toInt().coerceAtLeast(30)
        val h = (40 * density).toInt().coerceAtLeast(40)
        val bmp = cached?.takeIf { it.width == w && it.height == h } ?: render(w, h).also { cached = it }
        return BitmapDrawable(context.resources, bmp)
    }

    private fun render(w: Int, h: Int): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val s = w / 30f
        c.scale(s, s)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        // soft ground shadow
        p.color = 0x55000000; c.drawOval(8f, 36.5f, 22f, 39.5f, p)
        // body: 30 x 38 drop, tip at (15, 37)
        val path = Path().apply {
            moveTo(15f, 37f)
            cubicTo(15f, 37f, 1.5f, 24f, 1.5f, 14.5f)
            arcTo(1.5f, 0f, 28.5f, 27f, 180f, 180f, false)
            cubicTo(28.5f, 24f, 15f, 37f, 15f, 37f)
            close()
        }
        p.shader = LinearGradient(0f, 0f, 0f, 37f, 0xFF5CFFE9.toInt(), 0xFF00A892.toInt(), Shader.TileMode.CLAMP)
        c.drawPath(path, p)
        p.shader = null
        p.color = 0xFFE9EEF1.toInt(); c.drawCircle(15f, 14.5f, 8.2f, p)
        p.color = 0xFF0B0F12.toInt(); c.drawCircle(15f, 14.5f, 6.2f, p)
        p.color = 0xFF3CC8B0.toInt(); c.drawCircle(15f, 14.5f, 2.4f, p)
        return bmp
    }
}
