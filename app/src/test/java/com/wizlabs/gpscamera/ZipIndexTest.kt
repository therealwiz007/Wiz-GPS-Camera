package com.wizlabs.gpscamera

import org.junit.Assert.*
import org.junit.Test

class ZipIndexTest {
    private val row = CsvRow("a.jpg", "id1", "2026-01-02T03:04:05", 12.3456789, -45.5, 5, 100, 90, 0, "Main St, Town", "he said \"hi\"", false, "verified")
    @Test fun escapesCommasAndQuotes() {
        val l = CsvIndex.line(row)
        assertTrue(l.contains("\"Main St, Town\""))
        assertTrue(l.contains("\"he said \"\"hi\"\"\""))
    }
    @Test fun coordsSevenDecimalsDotSeparator() {
        assertTrue(CsvIndex.line(row).contains("12.3456789,-45.5000000"))
    }
    @Test fun zipHasHashColumn() {
        val t = CsvIndex.text(listOf(row.copy(sha256 = "abc")))
        assertTrue(t.startsWith(CsvIndex.ZIP_HEADER)); assertTrue(t.contains(",abc"))
        assertTrue(CsvIndex.text(listOf(row)).startsWith(CsvIndex.HEADER + "\n"))
    }
    @Test fun missingFixLeavesBlankNotZero() {
        val l = CsvIndex.line(row.copy(lat = null, lon = null, accuracyM = null))
        assertTrue(l.contains("2026-01-02T03:04:05,,,"))
    }
}
