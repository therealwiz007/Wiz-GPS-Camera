package com.wizlabs.gpscamera

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Survey Graphite guard rails: the old neon is gone and the palettes carry the handoff hex values. */
class ThemeTokensTest {
    private fun srcFiles(): List<File> {
        var dir: File? = File("").absoluteFile
        while (dir != null && !File(dir, "src/main/java").exists() && !File(dir, "app/src/main/java").exists()) dir = dir.parentFile
        val root = if (dir != null && File(dir, "src/main/java").exists()) File(dir, "src") else File(dir, "app/src")
        return root.walkTopDown().filter { it.isFile && it.extension in setOf("kt", "xml") && it.path.contains("main") }.toList()
    }

    @Test fun oldNeonTealIsGone() {
        val hits = srcFiles().filter { it.readText().contains("00E5C7", ignoreCase = true) }.map { it.name }
        assertTrue("old neon teal still in: $hits", hits.isEmpty())
    }

    @Test fun soraAndSolidChipsAreGone() {
        val text = srcFiles().filter { it.extension == "kt" }.joinToString("\n") { it.readText() }
        assertFalse(text.contains("gps_sora"))
        assertFalse(text.contains("SoraFamily"))
        assertFalse(text.contains("containerColor = GpsTeal, contentColor = GpsBg"))
    }

    @Test fun paletteValues() {
        assertEquals(0xFF0B0F12.toInt(), GpsDarkPalette.bg.value.shr(32).toInt())
        assertEquals(0xFF3CC8B0.toInt(), GpsDarkPalette.accent.value.shr(32).toInt())
        assertEquals(0xFF0B7A69.toInt(), GpsLightPalette.accent.value.shr(32).toInt())
        assertEquals(0xFFF4F6F7.toInt(), GpsLightPalette.bg.value.shr(32).toInt())
        assertTrue(GpsDarkPalette.dark)
        assertFalse(GpsLightPalette.dark)
    }

    @Test fun sixDataColoursInOrder() {
        assertEquals(listOf(0x3CC8B0, 0x6AA8E8, 0xE0A23B, 0xB48CE0, 0xEF6670, 0x8FBF5A), GpsDataHex)
    }

    @Test fun themeModeDefaultIsSystem() {
        assertEquals(ThemeMode.SYSTEM, AppSettings().themeMode)
        assertEquals(listOf("SYSTEM", "LIGHT", "DARK"), ThemeMode.values().map { it.name })
    }
}
