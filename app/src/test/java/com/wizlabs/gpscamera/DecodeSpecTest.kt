package com.wizlabs.gpscamera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DecodeSpecTest {
    @Test fun smallImageIsNotSampled() = assertEquals(1, DecodeSpec.sampleSize(200, 150, 256))

    @Test fun exactlyAtTheLimitIsNotSampled() = assertEquals(1, DecodeSpec.sampleSize(256, 256, 256))

    @Test fun largeImageUsesPowerOfTwoSample() {
        assertEquals(2, DecodeSpec.sampleSize(4000, 3000, 2048))
        assertEquals(4, DecodeSpec.sampleSize(8000, 6000, 2048))
        assertEquals(16, DecodeSpec.sampleSize(9000, 12000, 1400))
    }

    @Test fun sampledSideNeverExceedsTheLimit() {
        for (w in listOf(1000, 3000, 4032, 8160)) for (h in listOf(750, 3024, 6120)) {
            val s = DecodeSpec.sampleSize(w, h, 1400)
            assertTrue(w / s <= 1400 && h / s <= 1400)
            assertTrue(s == 1 || (w / (s / 2) > 1400 || h / (s / 2) > 1400))
        }
    }

    @Test fun unknownBoundsFallBackToOne() {
        assertEquals(1, DecodeSpec.sampleSize(0, 0, 256))
        assertEquals(1, DecodeSpec.sampleSize(4000, 3000, 0))
    }

    @Test fun captureDecodeStaysFullResolutionWhenItFits() {
        // 12 MP and 50 MP captures on a 512 MB heap: saved photo must stay full resolution.
        assertEquals(1, DecodeSpec.captureSample(4000, 3000, 512L shl 20))
        assertEquals(1, DecodeSpec.captureSample(8160, 6120, 512L shl 20))
    }

    @Test fun captureDecodeOnlyReducesWhenItCannotFit() {
        assertEquals(2, DecodeSpec.captureSample(8160, 6120, 256L shl 20))
        assertEquals(1, DecodeSpec.captureSample(4000, 3000, 0L))
    }
}
