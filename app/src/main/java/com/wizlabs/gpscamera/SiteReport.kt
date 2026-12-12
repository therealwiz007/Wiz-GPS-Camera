package com.wizlabs.gpscamera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import org.osmdroid.tileprovider.modules.SqlTileWriter
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.MapTileIndex
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * "Export site report (PDF)": a cover page, then one or two photos per page, each with its stamp text block and, when the
 * map tiles are already cached on the phone, a small static map. Pages are drawn one at a time and streamed out
 * ([MiniPdf]), so 200 photos cost the same memory as 2. Nothing is fetched from the network.
 */
object SiteReport {
    private const val PAGE_W = 595 // A4 at 72 dpi
    private const val PAGE_H = 842
    private const val SCALE = 1.75f // ~126 dpi
    private const val M = 36f
    private const val JPEG_Q = 85

    private val NAVY = 0xFF0B0F12.toInt()
    private val ACCENT = 0xFF0E7F6B.toInt()
    private val GREY = 0xFF5F6B73.toInt()
    private val BODY = 0xFF222A30.toInt()
    private val LINE = 0xFFD5DBE0.toInt()

    fun labels(context: Context) = ReportLabels(
        siteReport = context.getString(R.string.report_title),
        dateTime = context.getString(R.string.report_date_time),
        address = context.getString(R.string.report_address),
        coordinates = context.getString(R.string.report_coordinates),
        gps = context.getString(R.string.report_gps),
        weather = context.getString(R.string.report_weather),
        photoId = context.getString(R.string.report_photo_id),
        warning = context.getString(R.string.report_warning),
        integrity = context.getString(R.string.report_integrity),
        mockDetected = context.getString(R.string.report_mock),
        verified = context.getString(R.string.report_verified),
        modified = context.getString(R.string.report_modified),
        ledgerFailed = context.getString(R.string.report_ledger_failed),
        preparedBy = context.getString(R.string.report_prepared_by),
        photosOf = { context.resources.getQuantityString(R.plurals.photos_count, it, it) },
        verifiedCount = { context.resources.getQuantityString(R.plurals.report_verified_count, it, it) },
        generated = context.getString(R.string.report_generated),
        pageOf = { p, n -> context.getString(R.string.report_page_of, p, n) },
        mapCaption = context.getString(R.string.report_map_caption)
    )

    private fun tp(size: Float, color: Int, bold: Boolean = false) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size
        this.color = color
        typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
    }

    private fun text(c: Canvas, s: String, paint: TextPaint, x: Float, y: Float, width: Float, maxLines: Int): Float {
        if (s.isEmpty()) return 0f
        val l = StaticLayout.Builder.obtain(s, 0, s.length, paint, width.toInt().coerceAtLeast(1))
            .setMaxLines(maxLines).setEllipsize(TextUtils.TruncateAt.END).setIncludePad(false).build()
        c.save(); c.translate(x, y); l.draw(c); c.restore()
        return l.height.toFloat()
    }

    private class Ink(val title: TextPaint = tp(22f, NAVY, true), val sub: TextPaint = tp(10.5f, GREY),
                      val head: TextPaint = tp(11f, NAVY, true), val body: TextPaint = tp(9f, BODY),
                      val label: TextPaint = tp(7.5f, GREY, true), val ok: TextPaint = tp(9f, 0xFF2E7D32.toInt(), true),
                      val warn: TextPaint = tp(9f, 0xFFD84315.toInt(), true), val foot: TextPaint = tp(8f, GREY))

    fun toPhoto(e: Export.Entry): ReportPhoto {
        val m = e.meta
        return ReportPhoto(
            name = e.item.name, timeMs = m?.timeMs ?: e.item.dateMs, lat = m?.lat, lon = m?.lon, accuracyM = m?.accuracyM,
            altitudeM = m?.altitudeM, headingDeg = m?.headingDeg, address = m?.address, note = m?.note.orEmpty(),
            weather = m?.weather, id = m?.id.orEmpty(), mock = m?.mock == true, integrity = e.verified
        )
    }

    /** Streams the report to [out]. Runs on a background thread; throws CancellationException when [cancelled] turns true. */
    fun write(
        context: Context, out: OutputStream, title: String, entries: List<Export.Entry>, s: AppSettings, opts: ReportOptions,
        onProgress: (done: Int, total: Int) -> Unit, cancelled: () -> Boolean
    ) {
        val list = entries.take(ReportLayout.MAX_PHOTOS)
        val photos = list.map(::toPhoto)
        val plan = ReportLayout.plan(photos.size, opts.photosPerPage)
        val labels = labels(context)
        val ink = Ink()
        val dateFmt = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).apply { timeZone = StampFormat.zone(s) }
        val pdf = MiniPdf(java.io.BufferedOutputStream(out, 64 * 1024), title, "Wiz GPS Camera")
        val bmp = Bitmap.createBitmap((PAGE_W * SCALE).toInt(), (PAGE_H * SCALE).toInt(), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val jpeg = ByteArrayOutputStream(512 * 1024)
        plan.forEachIndexed { index, page ->
            if (cancelled()) throw kotlinx.coroutines.CancellationException("Report cancelled")
            canvas.setMatrix(null)
            canvas.drawColor(Color.WHITE)
            canvas.scale(SCALE, SCALE)
            val pageNo = index + 1
            when (page) {
                is ReportLayout.Page.Cover -> drawCover(canvas, title, photos, opts, labels, ink, dateFmt)
                is ReportLayout.Page.Photos -> {
                    val perPage = opts.photosPerPage
                    val top = M
                    val slotH = (PAGE_H - top - 44f) / perPage
                    page.indices.forEachIndexed { slot, i ->
                        val r = RectF(M, top + slot * slotH, PAGE_W - M, top + (slot + 1) * slotH - 12f)
                        drawEntry(context, canvas, list[i], photos[i], r, s, labels, ink, dateFmt, perPage == 1)
                    }
                }
            }
            footer(canvas, labels, ink, dateFmt, pageNo, plan.size)
            jpeg.reset()
            bmp.compress(Bitmap.CompressFormat.JPEG, JPEG_Q, jpeg)
            pdf.addJpegPage(PAGE_W, PAGE_H, jpeg.toByteArray(), bmp.width, bmp.height)
            onProgress(pageNo, plan.size)
        }
        bmp.recycle()
        pdf.finish()
    }

    private fun footer(c: Canvas, l: ReportLabels, ink: Ink, dateFmt: SimpleDateFormat, pageNo: Int, pages: Int) {
        c.drawText("Wiz GPS Camera · ${l.generated} ${dateFmt.format(Date())}", M, PAGE_H - 20f, ink.foot)
        val right = tp(8f, GREY).apply { textAlign = Paint.Align.RIGHT }
        c.drawText(l.pageOf(pageNo, pages), PAGE_W - M, PAGE_H - 20f, right)
    }

    private fun drawCover(c: Canvas, title: String, photos: List<ReportPhoto>, opts: ReportOptions, l: ReportLabels, ink: Ink, dateFmt: SimpleDateFormat) {
        c.drawRect(0f, 0f, PAGE_W.toFloat(), 10f, Paint().apply { color = ACCENT })
        var y = 150f
        y += text(c, l.siteReport.uppercase(Locale.getDefault()), tp(11f, ACCENT, true), M, y, PAGE_W - 2 * M, 1) + 10f
        y += text(c, title, tp(30f, NAVY, true), M, y, PAGE_W - 2 * M, 3) + 18f
        val range = ReportLayout.dateRange(photos)
        if (range != null) {
            val a = dateFmt.format(Date(range.first)); val b = dateFmt.format(Date(range.second))
            y += text(c, if (a == b) a else "$a – $b", ink.sub.apply { textSize = 12f }, M, y, PAGE_W - 2 * M, 2) + 6f
        }
        y += text(c, l.photosOf(photos.size), ink.sub, M, y, PAGE_W - 2 * M, 1) + 6f
        val verified = photos.count { it.integrity == Integrity.Result.VERIFIED }
        if (verified > 0) y += text(c, l.verifiedCount(verified), ink.sub, M, y, PAGE_W - 2 * M, 1) + 6f
        if (opts.preparedBy.isNotBlank()) {
            y += 10f
            y += text(c, l.preparedBy.uppercase(Locale.getDefault()), ink.label, M, y, PAGE_W - 2 * M, 1) + 2f
            y += text(c, opts.preparedBy, tp(14f, NAVY, true), M, y, PAGE_W - 2 * M, 2)
        }
    }

    private fun drawEntry(
        context: Context, c: Canvas, item: Export.Entry, p: ReportPhoto, r: RectF, s: AppSettings, l: ReportLabels,
        ink: Ink, dateFmt: SimpleDateFormat, tall: Boolean
    ) {
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 0.8f; color = LINE }
        c.drawRoundRect(r, 8f, 8f, border)
        val pad = 10f
        // Sampled to roughly what the page can show (about 126 dpi), never the full-resolution file.
        val bmp = ImageUtil.decodeSampled(context, item.item.uri, if (tall) 1300 else 900)
        val fields = ReportLayout.fields(p, l, dateFmt.format(Date(p.timeMs)), s.coordFormat, s.units)
        val mapBmp = p.lat?.let { la -> p.lon?.let { lo -> ReportMap.thumb(la, lo, 360, 270) } }
        val tx: Float; val tw: Float; var ty: Float
        if (tall) {
            val maxW = r.width() - 2 * pad
            val maxH = r.height() * 0.56f
            var dw = maxW
            var dh = if (bmp != null) dw * bmp.height / bmp.width else maxH
            if (dh > maxH) { dh = maxH; dw = if (bmp != null) dh * bmp.width / bmp.height else maxW }
            if (bmp != null) {
                val left = r.left + pad + (maxW - dw) / 2f
                c.drawBitmap(bmp, null, RectF(left, r.top + pad, left + dw, r.top + pad + dh), Paint(Paint.FILTER_BITMAP_FLAG))
            }
            ty = r.top + pad + dh + 12f
            tx = r.left + pad
            val mapW = if (mapBmp != null) 150f else 0f
            tw = r.width() - 2 * pad - (if (mapBmp != null) mapW + 12f else 0f)
            if (mapBmp != null) drawMap(c, mapBmp, l, ink, r.right - pad - mapW, ty, mapW)
        } else {
            val imgMaxW = r.width() * 0.56f
            val imgMaxH = r.height() - 2 * pad
            var imgW = imgMaxW
            if (bmp != null) {
                var dw = imgMaxW
                var dh = dw * bmp.height / bmp.width
                if (dh > imgMaxH) { dh = imgMaxH; dw = dh * bmp.width / bmp.height }
                imgW = dw
                val top = r.top + pad + (imgMaxH - dh) / 2f
                c.drawBitmap(bmp, null, RectF(r.left + pad, top, r.left + pad + dw, top + dh), Paint(Paint.FILTER_BITMAP_FLAG))
            }
            tx = r.left + pad + imgW + 14f
            tw = r.right - pad - tx
            ty = r.top + pad
        }
        bmp?.recycle()
        val startX = if (tall) r.left + pad else tx
        ty += text(c, ReportLayout.title(p), ink.head, startX, ty, tw, 2) + 6f
        for (f in fields) {
            if (ty > r.bottom - 14f) break
            ty += text(c, f.label.uppercase(Locale.getDefault()), ink.label, startX, ty, tw, 1) + 1f
            val paint = when (f.tone) { ReportField.Tone.OK -> ink.ok; ReportField.Tone.WARN -> ink.warn; else -> ink.body }
            ty += text(c, f.value, paint, startX, ty, tw, 3) + 5f
        }
        if (!tall && mapBmp != null && r.bottom - ty > 80f) {
            val w = minOf(tw, 150f)
            drawMap(c, mapBmp, l, ink, startX, r.bottom - pad - w * 0.75f - 10f, w)
        }
        mapBmp?.recycle()
    }

    private fun drawMap(c: Canvas, map: Bitmap, l: ReportLabels, ink: Ink, x: Float, y: Float, w: Float) {
        val h = w * map.height / map.width
        c.drawBitmap(map, null, RectF(x, y, x + w, y + h), Paint(Paint.FILTER_BITMAP_FLAG))
        c.drawRect(x, y, x + w, y + h, Paint().apply { style = Paint.Style.STROKE; strokeWidth = 0.6f; color = LINE })
        c.drawText(l.mapCaption, x, y + h + 8f, tp(6.5f, GREY))
    }
}

/** A small static map assembled from tiles already cached on the phone. Returns null (silently, instantly) when they are not. */
object ReportMap {
    private const val ZOOM = 17

    fun thumb(lat: Double, lon: Double, w: Int, h: Int): Bitmap? = try {
        val pos = ReportLayout.tilePos(lat, lon, ZOOM)
        val writer = SqlTileWriter()
        try {
            val src = TileSourceFactory.MAPNIK
            val sheet = Bitmap.createBitmap(768, 768, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(sheet)
            var centre = false
            for (dx in -1..1) for (dy in -1..1) {
                val x = pos.x + dx; val y = pos.y + dy
                if (x < 0 || y < 0 || x >= (1 shl ZOOM) || y >= (1 shl ZOOM)) continue
                val d = writer.loadTile(src, MapTileIndex.getTileIndex(ZOOM, x, y)) as? android.graphics.drawable.BitmapDrawable ?: continue
                val b = d.bitmap ?: continue
                canvas.drawBitmap(b, (dx + 1) * 256f, (dy + 1) * 256f, null)
                if (dx == 0 && dy == 0) centre = true
            }
            if (!centre) { sheet.recycle(); null } else {
                val cx = 256 + pos.px; val cy = 256 + pos.py
                val srcW = w.coerceAtMost(768); val srcH = h.coerceAtMost(768)
                val left = (cx - srcW / 2).coerceIn(0, 768 - srcW); val top = (cy - srcH / 2).coerceIn(0, 768 - srcH)
                val outBmp = Bitmap.createBitmap(srcW, srcH, Bitmap.Config.ARGB_8888)
                val oc = Canvas(outBmp)
                oc.drawBitmap(sheet, -left.toFloat(), -top.toFloat(), null)
                sheet.recycle()
                val px = (cx - left).toFloat(); val py = (cy - top).toFloat()
                val pin = Paint(Paint.ANTI_ALIAS_FLAG)
                pin.color = Color.WHITE; oc.drawCircle(px, py, 8f, pin)
                pin.color = 0xFFD32F2F.toInt(); oc.drawCircle(px, py, 5.5f, pin)
                outBmp
            }
        } finally {
            writer.onDetach()
        }
    } catch (e: Throwable) {
        null
    }
}
