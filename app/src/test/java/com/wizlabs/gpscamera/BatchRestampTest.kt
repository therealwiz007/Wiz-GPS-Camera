package com.wizlabs.gpscamera

import org.junit.Assert.*
import org.junit.Test

class BatchRestampTest {
    private fun opts(time: BatchRestamp.TimeSource = BatchRestamp.TimeSource.PHOTO, place: BatchRestamp.PlaceSource = BatchRestamp.PlaceSource.PHOTO, text: String = "") =
        BatchRestamp.Options(StampTemplate.FULL, time, place, text)

    @Test fun photoGpsAndTimeWinWhenPresent() {
        val r = BatchRestamp.resolve(12.5, 77.1, 1_000L, 1.0, 2.0, 9_000L, opts())
        assertEquals(12.5, r.lat!!, 0.0); assertEquals(77.1, r.lon!!, 0.0); assertEquals(1_000L, r.timeMs)
        assertTrue(r.usedPhotoGps); assertTrue(r.usedPhotoTime)
    }

    @Test fun photoWithoutGpsFallsBackToCurrentLocation() {
        val r = BatchRestamp.resolve(null, null, 1_000L, 1.0, 2.0, 9_000L, opts())
        assertEquals(1.0, r.lat!!, 0.0); assertEquals(2.0, r.lon!!, 0.0); assertFalse(r.usedPhotoGps)
    }

    @Test fun currentLocationChoiceIgnoresPhotoGps() {
        val r = BatchRestamp.resolve(12.5, 77.1, 1_000L, 1.0, 2.0, 9_000L, opts(place = BatchRestamp.PlaceSource.CURRENT))
        assertEquals(1.0, r.lat!!, 0.0); assertFalse(r.usedPhotoGps)
    }

    @Test fun noGpsAnywhereMeansNoCoordinates() {
        val r = BatchRestamp.resolve(null, null, null, null, null, 9_000L, opts())
        assertNull(r.lat); assertNull(r.lon); assertEquals(9_000L, r.timeMs); assertFalse(r.usedPhotoTime)
    }

    @Test fun nowChoiceAndMissingPhotoTimeUseTheClock() {
        assertEquals(9_000L, BatchRestamp.resolve(1.0, 1.0, 1_000L, null, null, 9_000L, opts(time = BatchRestamp.TimeSource.NOW)).timeMs)
        assertEquals(9_000L, BatchRestamp.resolve(1.0, 1.0, null, null, null, 9_000L, opts()).timeMs)
        assertEquals(9_000L, BatchRestamp.resolve(1.0, 1.0, 0L, null, null, 9_000L, opts()).timeMs)
    }

    @Test fun outOfRangePhotoGpsIsIgnored() {
        val r = BatchRestamp.resolve(95.0, 10.0, 1L, 3.0, 4.0, 9L, opts())
        assertEquals(3.0, r.lat!!, 0.0); assertFalse(r.usedPhotoGps)
    }

    @Test fun placeTextWinsAndIsCleaned() {
        assertEquals("Site A", BatchRestamp.placeLine("  Site   A ", "Some street"))
        assertEquals("Some street", BatchRestamp.placeLine("   ", "Some street"))
        assertNull(BatchRestamp.placeLine("", null))
        assertEquals(BatchRestamp.MAX_PLACE_CHARS, BatchRestamp.cleanPlace("x".repeat(500)).length)
    }

    @Test fun outputNamesAreUniqueAndSortable() {
        val a = BatchRestamp.outputName(0L, 1, "AB1"); val b = BatchRestamp.outputName(0L, 2, "AB1")
        assertNotEquals(a, b); assertTrue(a.startsWith("WizGPS_RS_")); assertTrue(a.endsWith("_001.jpg")); assertTrue(a < b)
    }

    @Test fun spaceCheckAndProgress() {
        assertEquals(0L, BatchRestamp.neededBytes(-3))
        assertTrue(BatchRestamp.enoughSpace(10, BatchRestamp.neededBytes(10)))
        assertFalse(BatchRestamp.enoughSpace(10, BatchRestamp.neededBytes(10) - 1))
        assertEquals(0f, BatchRestamp.fraction(0, 0), 0f); assertEquals(0.5f, BatchRestamp.fraction(5, 10), 0f); assertEquals(1f, BatchRestamp.fraction(12, 10), 0f)
        assertEquals(100, BatchRestamp.MAX_PHOTOS)
    }
}
