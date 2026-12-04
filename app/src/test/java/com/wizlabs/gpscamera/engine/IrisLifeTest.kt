package com.wizlabs.gpscamera.engine

import org.junit.Assert.*
import org.junit.Test

class IrisLifeTest {
    @Test fun gapsInSpec() {
        assertTrue(IrisLife.minBlinkGap >= 3f && IrisLife.maxBlinkGap <= 5f)
        assertTrue(IrisLife.minSignatureGap >= 8f && IrisLife.maxSignatureGap <= 15f)
        assertTrue(IrisLife.minGlanceGap >= 5f && IrisLife.maxGlanceGap <= 8f)
    }
    @Test fun blinksHappenAndRest() {
        var on = 0; var off = 0
        var t = 0f
        while (t < 60f) { if (IrisLife.blink(t) >= 0f) on++ else off++; t += 0.05f }
        assertTrue(on > 0); assertTrue(off > on * 10)
    }
    @Test fun deterministic() { assertEquals(IrisLife.blink(12.34f), IrisLife.blink(12.34f), 0f) }
    @Test fun breathSmall() {
        var t = 0f
        while (t < 20f) { assertTrue(kotlin.math.abs(IrisLife.breath(t)) <= 0.015f + 1e-6f); t += 0.1f }
    }
}
