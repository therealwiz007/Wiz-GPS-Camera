package com.wizlabs.gpscamera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedbackTest {
    @Test fun addressIsTheContactEmail() = assertEquals("valvetecho77@gmail.com", Feedback.ADDRESS)

    @Test fun subjectNamesAppAndVersion() = assertEquals("Wiz GPS Camera 5.2.0 feedback", Feedback.subject("Wiz GPS Camera", "5.2.0"))

    @Test fun bodyHasOnlyVersionAndroidAndDevice() {
        val b = Feedback.body("5.2.0", 14, "15", 35, "Google sdk_gphone64_x86_64")
        assertTrue(b.contains("App: 5.2.0 (14)"))
        assertTrue(b.contains("Android: 15 (API 35)"))
        assertTrue(b.contains("Device: Google sdk_gphone64_x86_64"))
        assertEquals(3, b.lines().count { it.contains(": ") })
    }

    @Test fun mailtoEncodesSpacesAndNewlines() {
        val m = Feedback.mailto("Wiz GPS Camera 5.2.0 feedback", "a b\nc")
        assertTrue(m.startsWith("mailto:valvetecho77@gmail.com?subject=Wiz%20GPS%20Camera%205.2.0%20feedback&body="))
        assertTrue(m.endsWith("a%20b%0Ac"))
        assertFalse(m.contains(" "))
    }
}
