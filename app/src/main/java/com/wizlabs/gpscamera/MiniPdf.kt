package com.wizlabs.gpscamera

import java.io.OutputStream

/**
 * A tiny streaming PDF writer: every page is one full-page JPEG, written the moment it is added, so memory use is
 * one page whatever the report length (android.graphics.pdf.PdfDocument keeps every page in memory until the end).
 * Layout: 1 catalog, 2 page tree, then image / content / page for each page, then the info dictionary.
 */
class MiniPdf(out: OutputStream, private val title: String, private val producer: String) {
    private val o = Counting(out)
    private val offsets = HashMap<Int, Long>()
    private var pages = 0
    private var closed = false

    private class Counting(val out: OutputStream) {
        var count = 0L
        fun write(b: ByteArray) { out.write(b); count += b.size }
        fun write(s: String) = write(s.toByteArray(Charsets.ISO_8859_1))
    }

    init {
        o.write("%PDF-1.4\n")
        o.write(byteArrayOf('%'.code.toByte(), 0xE2.toByte(), 0xE3.toByte(), 0xCF.toByte(), 0xD3.toByte(), '\n'.code.toByte()))
    }

    private fun begin(n: Int) { offsets[n] = o.count; o.write("$n 0 obj\n") }

    /** Adds one page of [widthPt] x [heightPt] points holding [jpeg] (pixels [pxW] x [pxH]). */
    fun addJpegPage(widthPt: Int, heightPt: Int, jpeg: ByteArray, pxW: Int, pxH: Int) {
        check(!closed)
        val base = 3 + 3 * pages
        begin(base)
        o.write("<< /Type /XObject /Subtype /Image /Width $pxW /Height $pxH /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length ${jpeg.size} >>\nstream\n")
        o.write(jpeg)
        o.write("\nendstream\nendobj\n")
        val content = "q $widthPt 0 0 $heightPt 0 0 cm /Im0 Do Q"
        begin(base + 1)
        o.write("<< /Length ${content.length} >>\nstream\n$content\nendstream\nendobj\n")
        begin(base + 2)
        o.write("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 $widthPt $heightPt] /Resources << /XObject << /Im0 $base 0 R >> >> /Contents ${base + 1} 0 R >>\nendobj\n")
        pages++
    }

    private fun hex(s: String): String =
        "<FEFF" + s.toByteArray(Charsets.UTF_16BE).joinToString("") { "%02X".format(it) } + ">"

    /** Writes the page tree, catalog, info and cross-reference table. Does not close the stream. */
    fun finish() {
        check(!closed)
        closed = true
        val kids = (0 until pages).joinToString(" ") { "${5 + 3 * it} 0 R" }
        begin(2)
        o.write("<< /Type /Pages /Count $pages /Kids [$kids] >>\nendobj\n")
        begin(1)
        o.write("<< /Type /Catalog /Pages 2 0 R >>\nendobj\n")
        val info = 3 + 3 * pages
        begin(info)
        o.write("<< /Title ${hex(title)} /Producer ${hex(producer)} >>\nendobj\n")
        val xref = o.count
        val total = info + 1
        o.write("xref\n0 $total\n")
        o.write("0000000000 65535 f \n")
        for (n in 1 until total) o.write(String.format(java.util.Locale.US, "%010d 00000 n \n", offsets.getValue(n)))
        o.write("trailer\n<< /Size $total /Root 1 0 R /Info $info 0 R >>\nstartxref\n$xref\n%%EOF\n")
        o.out.flush()
    }
}
