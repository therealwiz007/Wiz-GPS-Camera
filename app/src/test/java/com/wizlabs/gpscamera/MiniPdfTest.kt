package com.wizlabs.gpscamera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream

class MiniPdfTest {
    private fun build(pages: Int): String {
        val out = ByteArrayOutputStream()
        val pdf = MiniPdf(out, "Site ünï", "Wiz GPS Camera")
        repeat(pages) { pdf.addJpegPage(595, 842, ByteArray(100 + it) { 7 }, 10, 14) }
        pdf.finish()
        return out.toString(Charsets.ISO_8859_1)
    }

    @Test fun startsAndEndsLikeAPdf() {
        val s = build(2)
        assertTrue(s.startsWith("%PDF-1.4"))
        assertTrue(s.trimEnd().endsWith("%%EOF"))
    }

    @Test fun pageTreeCountsEveryPage() {
        val s = build(3)
        assertTrue(s.contains("/Count 3"))
        assertEquals(3, Regex("/Type /Page /Parent").findAll(s).count())
        assertTrue(s.contains("/Kids [5 0 R 8 0 R 11 0 R]"))
    }

    @Test fun crossReferenceOffsetsPointAtTheirObjects() {
        val s = build(4)
        val xrefAt = s.substringAfterLast("startxref\n").substringBefore("\n").trim().toInt()
        assertTrue(s.substring(xrefAt).startsWith("xref\n"))
        val rows = s.substring(xrefAt).lines().drop(2).takeWhile { it.endsWith(" n ") || it.endsWith(" f ") }
        assertEquals(1 + 2 + 3 * 4 + 1, rows.size)
        rows.drop(1).forEachIndexed { i, row ->
            val off = row.substring(0, 10).toInt()
            assertTrue("object ${i + 1} at $off", s.substring(off).startsWith("${i + 1} 0 obj"))
        }
    }

    @Test fun emptyReportIsStillAValidFile() {
        val s = build(0)
        assertTrue(s.contains("/Count 0"))
        assertTrue(s.contains("trailer"))
    }
}
