package com.wizlabs.gpscamera

import org.junit.Assert.*
import org.junit.Test

class ShareCaptionTest {
    @Test fun mapsUrlUsesDotsAndSixDecimals() {
        assertEquals("https://maps.google.com/?q=12.345678,-45.500000", ShareCaption.mapsUrl(12.345678, -45.5))
    }
    @Test fun buildOrdersAndSkipsEmpty() {
        val c = ShareCaption.build("Main St\nTown", 1.0, 2.0, "now", note = "n", header = "3 photos")
        val lines = c.split("\n")
        assertEquals("3 photos", lines[0]); assertEquals("n", lines[1]); assertEquals("Main St, Town", lines[2])
        assertTrue(lines.last() == "now")
        assertEquals("", ShareCaption.build(null, null, null, null))
    }
    @Test fun coordsAreDirectionIsolated() {
        val c = ShareCaption.coords(1.0, 2.0)
        assertTrue(c.startsWith("\u2066") && c.endsWith("\u2069"))
    }
    @Test fun promoAppendsTaglineAndPlayLinkWithReferrer() {
        val c = ShareCaption.withPromo("Main St\n12:00", "Taken with Wiz GPS Camera", true)
        assertTrue(c.startsWith("Main St\n12:00\n\nTaken with Wiz GPS Camera\nhttps://play.google.com/store/apps/details?id=com.wizlabs.gpscamera"))
        assertTrue(c.endsWith("&referrer=utm_source%3Dshare%26utm_medium%3Dgpscamera"))
    }
    @Test fun promoOffLeavesCaptionUntouched() {
        assertEquals("abc", ShareCaption.withPromo("abc", "Taken with Wiz GPS Camera", false))
    }
    @Test fun promoWorksOnAnEmptyCaption() {
        assertEquals("Tag\n" + ShareCaption.PLAY_LINK, ShareCaption.withPromo("", "Tag", true))
    }
}
