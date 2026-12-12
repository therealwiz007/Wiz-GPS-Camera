package com.wizlabs.gpscamera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportLayoutTest {
    private val labels = ReportLabels(
        siteReport = "Site report", dateTime = "Date and time", address = "Address", coordinates = "Coordinates", gps = "GPS",
        weather = "Weather", photoId = "Photo ID", warning = "Warning", integrity = "Integrity", mockDetected = "Mock location detected",
        verified = "Unmodified original", modified = "Changed", ledgerFailed = "Record failed", preparedBy = "Prepared by",
        photosOf = { "$it photos" }, verifiedCount = { "$it verified" }, generated = "Created",
        pageOf = { p, n -> "Page $p of $n" }, mapCaption = "Map"
    )

    private val bare = ReportPhoto(name = "a.jpg", timeMs = 1_000L, lat = null, lon = null)

    @Test fun coverIsAlwaysFirstAndAloneWhenThereAreNoPhotos() {
        val p = ReportLayout.plan(0, 1)
        assertEquals(listOf<ReportLayout.Page>(ReportLayout.Page.Cover), p)
    }

    @Test fun onePerPageGivesCoverPlusOnePagePerPhoto() {
        val p = ReportLayout.plan(5, 1)
        assertEquals(6, p.size)
        assertEquals(ReportLayout.Page.Photos(listOf(3)), p[4])
    }

    @Test fun twoPerPageGroupsPairsAndKeepsTheOddOne() {
        val p = ReportLayout.plan(5, 2)
        assertEquals(4, p.size)
        assertEquals(ReportLayout.Page.Photos(listOf(0, 1)), p[1])
        assertEquals(ReportLayout.Page.Photos(listOf(4)), p[3])
    }

    @Test fun everyPhotoAppearsExactlyOnceInOrder() {
        for (n in listOf(1, 2, 3, 40, 41, 200)) for (per in 1..2) {
            val idx = ReportLayout.plan(n, per).filterIsInstance<ReportLayout.Page.Photos>().flatMap { it.indices }
            assertEquals((0 until n).toList(), idx)
        }
    }

    @Test fun reportIsCappedAtTwoHundredPhotos() {
        assertEquals(1 + 200, ReportLayout.pageCount(500, 1))
        assertEquals(1 + 100, ReportLayout.pageCount(500, 2))
    }

    @Test fun perPageIsClampedToOneOrTwo() {
        assertEquals(ReportLayout.plan(4, 1), ReportLayout.plan(4, 0))
        assertEquals(ReportLayout.plan(4, 2), ReportLayout.plan(4, 9))
        assertEquals(2, ReportOptions(perPage = 7).photosPerPage)
    }

    @Test fun missingFieldsAreLeftOut() {
        val f = ReportLayout.fields(bare, labels, "01 Jan 2026", CoordFormat.DECIMAL, Units.METRIC)
        assertEquals(listOf("Date and time"), f.map { it.label })
    }

    @Test fun blankAddressAndNoteAreTreatedAsMissing() {
        val p = bare.copy(address = "  ", weather = "", id = "")
        assertEquals(1, ReportLayout.fields(p, labels, "x", CoordFormat.DECIMAL, Units.METRIC).size)
        assertEquals("a.jpg", ReportLayout.title(p))
        assertEquals("Boiler room", ReportLayout.title(p.copy(note = "Boiler room")))
    }

    @Test fun fullPhotoPrintsEveryFieldInOrder() {
        val p = ReportPhoto(
            name = "a.jpg", timeMs = 1L, lat = 28.6139, lon = 77.209, accuracyM = 5f, altitudeM = 210.0, headingDeg = 90f,
            address = "Karol Bagh\nNew Delhi", note = "n", weather = "31°C", id = "WGC-1", mock = true,
            integrity = Integrity.Result.VERIFIED
        )
        val f = ReportLayout.fields(p, labels, "d", CoordFormat.DECIMAL, Units.METRIC)
        assertEquals(
            listOf("Date and time", "Address", "Coordinates", "GPS", "Weather", "Photo ID", "Warning", "Integrity"),
            f.map { it.label }
        )
        assertEquals("Karol Bagh, New Delhi", f[1].value)
        assertEquals(ReportField.Tone.WARN, f[6].tone)
        assertEquals(ReportField.Tone.OK, f[7].tone)
    }

    @Test fun tamperedPhotoIsFlaggedAndUnknownIsNot() {
        val tampered = bare.copy(integrity = Integrity.Result.MODIFIED)
        assertTrue(ReportLayout.fields(tampered, labels, "x", CoordFormat.DECIMAL, Units.METRIC).any { it.tone == ReportField.Tone.WARN })
        val unknown = bare.copy(integrity = Integrity.Result.UNKNOWN)
        assertFalse(ReportLayout.fields(unknown, labels, "x", CoordFormat.DECIMAL, Units.METRIC).any { it.label == "Integrity" })
    }

    @Test fun nonDecimalCoordinatesAlsoPrintDecimalDegrees() {
        val p = bare.copy(lat = 28.6139, lon = 77.209)
        val v = ReportLayout.fields(p, labels, "x", CoordFormat.DMS, Units.METRIC).first { it.label == "Coordinates" }.value
        assertTrue(v.contains("\n28.613900, 77.209000"))
    }

    @Test fun dateRangeSpansEarliestToLatest() {
        assertEquals(null, ReportLayout.dateRange(emptyList()))
        assertEquals(5L to 90L, ReportLayout.dateRange(listOf(bare.copy(timeMs = 90), bare.copy(timeMs = 5), bare.copy(timeMs = 40))))
    }

    @Test fun tileMathMatchesKnownPoints() {
        // Null Island sits at the corner of the four middle tiles.
        val z = ReportLayout.tilePos(0.0, 0.0, 1)
        assertEquals(1, z.x); assertEquals(1, z.y)
        // Delhi at zoom 17 (checked against the OSM slippy-map formula).
        val d = ReportLayout.tilePos(28.6139, 77.209, 17)
        assertEquals(93646, d.x); assertEquals(54655, d.y)
        assertEquals(240, d.px); assertEquals(209, d.py)
    }
}
