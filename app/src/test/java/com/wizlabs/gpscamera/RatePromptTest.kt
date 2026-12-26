package com.wizlabs.gpscamera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RatePromptTest {
    @Test fun notBeforeTheFirstPhoto() = assertFalse(RatePrompt.shouldShow(photos = 0, rated = false, shown = false))
    @Test fun beforeTheSecondPhoto() = assertTrue(RatePrompt.shouldShow(photos = 1, rated = false, shown = false))
    @Test fun onlyOncePerOpen() = assertFalse(RatePrompt.shouldShow(photos = 2, rated = false, shown = true))
    @Test fun neverAfterRating() = assertFalse(RatePrompt.shouldShow(photos = 1, rated = true, shown = false))
    @Test fun aNewOpenStartsAgain() {
        RatePrompt.photoSaved(); RatePrompt.shown()
        RatePrompt.newOpen()
        assertEquals(0, RatePrompt.photosThisOpen)
        assertFalse(RatePrompt.shownThisOpen)
    }
}
