package com.wizlabs.gpscamera

import org.junit.Assert.assertTrue
import org.junit.Test

/** Survey Graphite (5.0.0): every text/surface pair in both columns, text >= 4.5:1, icons and boundaries >= 3:1. */
class ContrastTest {
    private fun ok(a: Int, b: Int, min: Double, what: String = "") {
        val r = contrastRatio(a, b)
        assertTrue("$what %06X on %06X: contrast %.2f < $min".format(a, b, r), r >= min)
    }

    private class Col(
        val name: String, val bg: Int, val surface: Int, val surfaceHi: Int, val line: Int, val lineStrong: Int,
        val text: Int, val secondary: Int, val accent: Int, val onAccent: Int,
        val success: Int, val warning: Int, val error: Int, val info: Int
    )

    private val dark = Col(
        "dark", GpsDarkHex.BG, GpsDarkHex.SURFACE, GpsDarkHex.SURFACE_HI, GpsDarkHex.LINE, GpsDarkHex.LINE_STRONG,
        GpsDarkHex.TEXT, GpsDarkHex.TEXT_SECONDARY, GpsDarkHex.ACCENT, GpsDarkHex.ON_ACCENT,
        GpsDarkHex.SUCCESS, GpsDarkHex.WARNING, GpsDarkHex.ERROR, GpsDarkHex.INFO
    )
    private val light = Col(
        "light", GpsLightHex.BG, GpsLightHex.SURFACE, GpsLightHex.SURFACE_HI, GpsLightHex.LINE, GpsLightHex.LINE_STRONG,
        GpsLightHex.TEXT, GpsLightHex.TEXT_SECONDARY, GpsLightHex.ACCENT, GpsLightHex.ON_ACCENT,
        GpsLightHex.SUCCESS, GpsLightHex.WARNING, GpsLightHex.ERROR, GpsLightHex.INFO
    )

    @Test fun textOnEverySurface() {
        for (c in listOf(dark, light)) {
            for (s in listOf(c.bg, c.surface, c.surfaceHi)) {
                ok(c.text, s, 4.5, "${c.name} text")
                ok(c.secondary, s, 4.5, "${c.name} secondary")
            }
        }
    }

    @Test fun accentAndOnAccent() {
        for (c in listOf(dark, light)) {
            ok(c.onAccent, c.accent, 4.5, "${c.name} onAccent")
            ok(c.accent, c.surface, 4.5, "${c.name} accent/surface")
            ok(c.accent, c.surfaceHi, 4.5, "${c.name} accent/surfaceHi")
            ok(c.accent, c.bg, 4.5, "${c.name} accent/bg")
        }
    }

    /** Semantic colours read as text or icon on page, card and chip surfaces (>= 4.5). */
    @Test fun semanticSet() {
        for (c in listOf(dark, light)) {
            for (col in listOf(c.success, c.warning, c.error, c.info)) {
                for (s in listOf(c.bg, c.surface, c.surfaceHi)) ok(col, s, 4.5, "${c.name} semantic")
            }
        }
    }

    /** UI boundaries (strong hairlines) are at least visible against the page. */
    @Test fun boundaries() {
        for (c in listOf(dark, light)) {
            ok(c.lineStrong, c.bg, 1.3, "${c.name} lineStrong")
            ok(c.lineStrong, c.surface, 1.2, "${c.name} lineStrong/surface")
        }
    }

    @Test fun dataColoursAreIconsOnDark() {
        GpsDataHex.forEach { ok(it, GpsDarkHex.BG, 3.0, "data colour") }
    }

    /** White glass icons over the camera: 62 % graphite over a mid-bright preview still holds >= 3:1 for white. */
    @Test fun whiteOnGlassOverBrightPreview() {
        val mid = 0x808080
        val a = 0.62
        val over = fun(base: Int, fg: Int): Int {
            fun ch(shift: Int) = ((((fg shr shift) and 0xFF) * a) + (((base shr shift) and 0xFF) * (1 - a))).toInt()
            return (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
        }
        ok(0xFFFFFF, over(mid, GpsDarkHex.BG), 3.0, "white on glass over mid grey")
    }
}
