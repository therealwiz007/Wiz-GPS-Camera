package com.wizlabs.gpscamera

import org.junit.Assert.*
import org.junit.Test

class WatermarkTest {
    @Test fun limitCapsLengthAndFlattensLines() {
        assertEquals(Watermark.MAX_CHARS, Watermark.limit("a".repeat(100)).length)
        assertEquals("one two", Watermark.limit("one\ntwo"))
    }
    @Test fun typingKeepsInnerAndTrailingSpaces() = assertEquals("Acme ", Watermark.limit("Acme "))
    @Test fun drawnTextIsTrimmed() { assertEquals("Acme", Watermark.shown("  Acme  ")); assertEquals("", Watermark.shown("   ")) }
}
