package com.wizlabs.gpscamera

import org.junit.Assert.*
import org.junit.Test

/** Enum order is persisted by ordinal, so new templates are only ever appended (4.0.0: NONE last). */
class StampTemplateTest {
    @Test fun ordinalsAreStable() {
        assertEquals(listOf("FULL", "COMPACT", "TEXT_ONLY", "NONE"), StampTemplate.values().map { it.name })
        assertEquals(3, StampTemplate.NONE.ordinal)
    }

    @Test fun everyEnumHasALabelResource() {
        assertTrue(StampTemplate.values().all { it.labelRes != 0 })
        assertTrue(StampPosition.values().all { it.labelRes != 0 })
        assertTrue(StampStyle.values().all { it.labelRes != 0 })
        assertTrue(CoordFormat.values().all { it.labelRes != 0 })
        assertTrue(Units.values().all { it.labelRes != 0 })
        assertTrue(FlashChoice.values().all { it.labelRes != 0 })
        assertTrue(MockPolicy.values().all { it.labelRes != 0 })
        assertTrue(STAMP_ACCENTS.all { it.first != 0 })
    }
}
