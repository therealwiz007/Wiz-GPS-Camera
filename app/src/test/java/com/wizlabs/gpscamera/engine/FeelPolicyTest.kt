package com.wizlabs.gpscamera.engine

import org.junit.Assert.*
import org.junit.Test

class FeelPolicyTest {
    private var now = 1_000_000L
    private val p = FeelPolicy { now }

    @Test fun sameSoundNotWithin120ms() {
        assertTrue(p.allow("pop", false)); now += 100
        assertFalse(p.allow("pop", false)); now += 30
        assertTrue(p.allow("pop", false))
    }
    @Test fun mascotNotWithin600ms() {
        assertTrue(p.allow("a", true)); now += 300
        assertFalse(p.allow("b", true)); now += 400
        assertTrue(p.allow("b", true))
    }
    @Test fun fiveTapsDizzy() {
        repeat(4) { assertNotEquals("mascot_dizzy", p.tapSlot()); now += 300 }
        assertEquals("mascot_dizzy", p.tapSlot())
    }
    @Test fun pitchRange() {
        assertEquals(0.94f, p.rate(0.0), 1e-4f); assertEquals(1.06f, p.rate(1.0), 1e-4f)
    }
}
