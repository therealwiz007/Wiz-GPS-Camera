package com.wizlabs.gpscamera

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// "Survey Graphite" design tokens (5.0.0). Camera + field evidence -> desaturated survey teal on tinted graphite,
// used sparingly so the app reads as an instrument. ~70 % neutral / 20 % tinted / <= 10 % accent (PLAN 5.3a).
// Hex values live once in GpsDarkHex / GpsLightHex (also read by ContrastTest); the UI reads them through
// LocalGpsColors so Settings, Gallery, Onboarding and the GPS gate follow the system theme. Camera, viewer and
// map always provide the dark palette (photo work).

object GpsDarkHex {
    const val BG = 0x0B0F12
    const val SURFACE = 0x12171B
    const val SURFACE_HI = 0x1A2026
    const val LINE = 0x252D34
    const val LINE_STRONG = 0x36414B
    const val TEXT = 0xE9EEF1
    const val TEXT_SECONDARY = 0x9AA6AF
    const val ACCENT = 0x3CC8B0
    const val ACCENT_DEEP = 0x2A9C88
    const val ON_ACCENT = 0x04201B
    const val SUCCESS = 0x4CC38A
    const val WARNING = 0xE0A23B
    const val ERROR = 0xEF6670
    const val INFO = 0x6AA8E8
}

object GpsLightHex {
    const val BG = 0xF4F6F7
    const val SURFACE = 0xFFFFFF
    const val SURFACE_HI = 0xEDF1F3
    const val LINE = 0xDCE2E6
    const val LINE_STRONG = 0xC3CCD2
    const val TEXT = 0x0E1418
    const val TEXT_SECONDARY = 0x55616B
    const val ACCENT = 0x0B7A69
    const val ACCENT_DEEP = 0x095F52
    const val ON_ACCENT = 0xFFFFFF
    const val SUCCESS = 0x1B7647
    const val WARNING = 0x9A5B00
    const val ERROR = 0xC2333F
    const val INFO = 0x2864AE
}

/** Ordered data colours (projects, map pins). Same meaning everywhere, incl. store art. */
val GpsDataColors: List<Color> = listOf(0x3CC8B0, 0x6AA8E8, 0xE0A23B, 0xB48CE0, 0xEF6670, 0x8FBF5A).map { Color(0xFF000000 or it.toLong()) }
val GpsDataHex: List<Int> = listOf(0x3CC8B0, 0x6AA8E8, 0xE0A23B, 0xB48CE0, 0xEF6670, 0x8FBF5A)

private fun c(hex: Int) = Color(0xFF000000 or hex.toLong())

@Immutable
class GpsPalette(
    val dark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceHi: Color,
    val line: Color,
    val lineStrong: Color,
    val text: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentDeep: Color,
    val onAccent: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val info: Color,
    /** Control background over the camera preview: #0B0F12 at 62 %. */
    val glass: Color
)

val GpsDarkPalette = GpsPalette(
    dark = true,
    bg = c(GpsDarkHex.BG), surface = c(GpsDarkHex.SURFACE), surfaceHi = c(GpsDarkHex.SURFACE_HI),
    line = c(GpsDarkHex.LINE), lineStrong = c(GpsDarkHex.LINE_STRONG),
    text = c(GpsDarkHex.TEXT), textSecondary = c(GpsDarkHex.TEXT_SECONDARY),
    accent = c(GpsDarkHex.ACCENT), accentDeep = c(GpsDarkHex.ACCENT_DEEP), onAccent = c(GpsDarkHex.ON_ACCENT),
    success = c(GpsDarkHex.SUCCESS), warning = c(GpsDarkHex.WARNING), error = c(GpsDarkHex.ERROR), info = c(GpsDarkHex.INFO),
    glass = Color(0x9E0B0F12)
)

val GpsLightPalette = GpsPalette(
    dark = false,
    bg = c(GpsLightHex.BG), surface = c(GpsLightHex.SURFACE), surfaceHi = c(GpsLightHex.SURFACE_HI),
    line = c(GpsLightHex.LINE), lineStrong = c(GpsLightHex.LINE_STRONG),
    text = c(GpsLightHex.TEXT), textSecondary = c(GpsLightHex.TEXT_SECONDARY),
    accent = c(GpsLightHex.ACCENT), accentDeep = c(GpsLightHex.ACCENT_DEEP), onAccent = c(GpsLightHex.ON_ACCENT),
    success = c(GpsLightHex.SUCCESS), warning = c(GpsLightHex.WARNING), error = c(GpsLightHex.ERROR), info = c(GpsLightHex.INFO),
    glass = Color(0x9E0B0F12)
)

val LocalGpsColors = staticCompositionLocalOf { GpsDarkPalette }

// Legacy names kept as theme-aware aliases so every call site follows the active palette.
val GpsBg: Color @Composable @ReadOnlyComposable get() = LocalGpsColors.current.bg
val GpsSurface: Color @Composable @ReadOnlyComposable get() = LocalGpsColors.current.surface
val GpsSurfaceHi: Color @Composable @ReadOnlyComposable get() = LocalGpsColors.current.surfaceHi
val GpsLine: Color @Composable @ReadOnlyComposable get() = LocalGpsColors.current.line
val GpsLineStrong: Color @Composable @ReadOnlyComposable get() = LocalGpsColors.current.lineStrong
val GpsTeal: Color @Composable @ReadOnlyComposable get() = LocalGpsColors.current.accent
val GpsTealDeep: Color @Composable @ReadOnlyComposable get() = LocalGpsColors.current.accentDeep
val GpsOnTeal: Color @Composable @ReadOnlyComposable get() = LocalGpsColors.current.onAccent
val GpsSilver: Color @Composable @ReadOnlyComposable get() = LocalGpsColors.current.text
val GpsMuted: Color @Composable @ReadOnlyComposable get() = LocalGpsColors.current.textSecondary
val GpsSuccess: Color @Composable @ReadOnlyComposable get() = LocalGpsColors.current.success
val GpsWarning: Color @Composable @ReadOnlyComposable get() = LocalGpsColors.current.warning
val GpsError: Color @Composable @ReadOnlyComposable get() = LocalGpsColors.current.error
val GpsInfo: Color @Composable @ReadOnlyComposable get() = LocalGpsColors.current.info
val GpsGlass: Color @Composable @ReadOnlyComposable get() = LocalGpsColors.current.glass

/** WCAG contrast ratio between two 0xRRGGBB colours. */
fun contrastRatio(a: Int, b: Int): Double {
    fun lum(c: Int): Double {
        fun ch(v: Int): Double {
            val s = v / 255.0
            return if (s <= 0.03928) s / 12.92 else Math.pow((s + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * ch((c shr 16) and 0xFF) + 0.7152 * ch((c shr 8) and 0xFF) + 0.0722 * ch(c and 0xFF)
    }
    val l1 = lum(a)
    val l2 = lum(b)
    return (maxOf(l1, l2) + 0.05) / (minOf(l1, l2) + 0.05)
}
