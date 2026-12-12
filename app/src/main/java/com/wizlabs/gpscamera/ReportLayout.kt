package com.wizlabs.gpscamera

import java.util.Locale
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.tan

/** What the site report needs to know about one photo (no Android types, so the layout can be unit tested). */
data class ReportPhoto(
    val name: String,
    val timeMs: Long,
    val lat: Double?,
    val lon: Double?,
    val accuracyM: Float? = null,
    val altitudeM: Double? = null,
    val headingDeg: Float? = null,
    val address: String? = null,
    val note: String = "",
    val weather: String? = null,
    val id: String = "",
    val mock: Boolean = false,
    val integrity: Integrity.Result? = null
)

/** User choices for one report. */
data class ReportOptions(val perPage: Int = 1, val preparedBy: String = "") {
    val photosPerPage: Int get() = perPage.coerceIn(1, 2)
}

/** Localised words the report prints (the engine itself never touches resources). */
data class ReportLabels(
    val siteReport: String, val dateTime: String, val address: String, val coordinates: String, val gps: String,
    val weather: String, val photoId: String, val warning: String, val integrity: String, val mockDetected: String,
    val verified: String, val modified: String, val ledgerFailed: String, val preparedBy: String,
    val photosOf: (Int) -> String, val verifiedCount: (Int) -> String, val generated: String,
    val pageOf: (Int, Int) -> String, val mapCaption: String
)

/** One printed field. [tone] colours it (normal / ok / warning). */
data class ReportField(val label: String, val value: String, val tone: Tone = Tone.NORMAL) {
    enum class Tone { NORMAL, OK, WARN }
}

/** Pure layout engine for the site report PDF: which page holds which photos, which fields print, map tile maths. */
object ReportLayout {
    /** Longest report: more photos than this are not added (the progress bar and page cache keep it bounded). */
    const val MAX_PHOTOS = 200

    sealed interface Page {
        data object Cover : Page
        data class Photos(val indices: List<Int>) : Page
    }

    fun photoCount(requested: Int) = requested.coerceIn(0, MAX_PHOTOS)

    /** The cover, then the photos in order, [perPage] (1 or 2) per page. Empty input gives the cover alone. */
    fun plan(photos: Int, perPage: Int): List<Page> {
        val n = photoCount(photos)
        val per = perPage.coerceIn(1, 2)
        val pages = ArrayList<Page>()
        pages += Page.Cover
        var i = 0
        while (i < n) {
            pages += Page.Photos((i until minOf(i + per, n)).toList())
            i += per
        }
        return pages
    }

    fun pageCount(photos: Int, perPage: Int): Int = plan(photos, perPage).size

    /** The printed fields for a photo, in order; anything missing or blank is left out. */
    fun fields(p: ReportPhoto, l: ReportLabels, dateText: String, coordFormat: CoordFormat, units: Units): List<ReportField> {
        val out = ArrayList<ReportField>()
        out += ReportField(l.dateTime, dateText)
        p.address?.replace("\n", ", ")?.takeIf { it.isNotBlank() }?.let { out += ReportField(l.address, it) }
        if (p.lat != null && p.lon != null) {
            val shown = Geo.format(p.lat, p.lon, coordFormat)
            out += ReportField(
                l.coordinates,
                if (coordFormat != CoordFormat.DECIMAL) shown + "\n" + String.format(Locale.US, "%.6f, %.6f", p.lat, p.lon) else shown
            )
        }
        val gps = listOfNotNull(
            p.accuracyM?.let { "±${Geo.distance(it.toDouble(), units)}" },
            p.altitudeM?.let { "Alt ${Geo.distance(it, units)}" },
            p.headingDeg?.let { "Hdg ${StampFormat.heading(it)}" }
        ).joinToString(" · ")
        if (gps.isNotBlank()) out += ReportField(l.gps, gps)
        p.weather?.takeIf { it.isNotBlank() }?.let { out += ReportField(l.weather, it) }
        p.id.takeIf { it.isNotBlank() }?.let { out += ReportField(l.photoId, it) }
        if (p.mock) out += ReportField(l.warning, l.mockDetected, ReportField.Tone.WARN)
        when (p.integrity) {
            Integrity.Result.VERIFIED -> out += ReportField(l.integrity, l.verified, ReportField.Tone.OK)
            Integrity.Result.MODIFIED -> out += ReportField(l.integrity, l.modified, ReportField.Tone.WARN)
            Integrity.Result.LEDGER_TAMPERED -> out += ReportField(l.integrity, l.ledgerFailed, ReportField.Tone.WARN)
            else -> {}
        }
        return out
    }

    /** The photo's heading line: its note, else its file name. */
    fun title(p: ReportPhoto): String = p.note.takeIf { it.isNotBlank() } ?: p.name

    /** The first and last photo time, or null when there are no photos. */
    fun dateRange(photos: List<ReportPhoto>): Pair<Long, Long>? =
        if (photos.isEmpty()) null else photos.minOf { it.timeMs } to photos.maxOf { it.timeMs }

    // ---- map tile maths (OSM "slippy map", 256 px tiles) -------------------------------------------

    /** Tile column/row and the pixel inside that tile for a point at [zoom]. */
    data class TilePos(val x: Int, val y: Int, val px: Int, val py: Int)

    fun tilePos(lat: Double, lon: Double, zoom: Int): TilePos {
        val n = 1 shl zoom
        val latR = lat.coerceIn(-85.0511, 85.0511) * PI / 180.0
        val fx = (lon + 180.0) / 360.0 * n
        val fy = (1.0 - ln(tan(latR) + 1.0 / kotlin.math.cos(latR)) / PI) / 2.0 * n
        val x = floor(fx).toInt().coerceIn(0, n - 1)
        val y = floor(fy).toInt().coerceIn(0, n - 1)
        return TilePos(x, y, ((fx - x) * 256).toInt().coerceIn(0, 255), ((fy - y) * 256).toInt().coerceIn(0, 255))
    }
}
