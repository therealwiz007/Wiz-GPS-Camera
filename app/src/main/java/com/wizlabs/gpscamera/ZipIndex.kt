package com.wizlabs.gpscamera

import java.util.Locale

/** One row of the CSV table (also the index.csv inside a project ZIP). Plain data: no Android types, so it is unit-testable. */
data class CsvRow(
    val file: String,
    val id: String?,
    val dateIso: String,
    val lat: Double?,
    val lon: Double?,
    val accuracyM: Int?,
    val altitudeM: Int?,
    val headingDeg: Int?,
    val speedKmh: Int?,
    val address: String?,
    val note: String?,
    val mock: Boolean,
    val integrity: String,
    /** Only in the ZIP index; null for the plain CSV export. */
    val sha256: String? = null
)

/** CSV and ZIP-index text. Column keys stay English (they are file keys, not UI text). */
object CsvIndex {
    const val HEADER = "File,Photo ID,Date time,Latitude,Longitude,Accuracy m,Altitude m,Heading deg,Speed km/h,Address,Note,Mock location,Integrity"
    const val ZIP_HEADER = "$HEADER,SHA-256"

    fun cell(v: Any?): String {
        val t = v?.toString() ?: ""
        return if (t.any { it == ',' || it == '"' || it == '\n' }) "\"" + t.replace("\"", "\"\"") + "\"" else t
    }

    fun line(r: CsvRow): String {
        val cells = mutableListOf<Any?>(
            r.file, r.id, r.dateIso,
            r.lat?.let { String.format(Locale.US, "%.7f", it) },
            r.lon?.let { String.format(Locale.US, "%.7f", it) },
            r.accuracyM, r.altitudeM, r.headingDeg, r.speedKmh,
            r.address?.replace('\n', ' '), r.note, if (r.mock) "yes" else "no", r.integrity
        )
        if (r.sha256 != null) cells += r.sha256
        return cells.joinToString(",") { cell(it) }
    }

    /** Plain CSV (no hash column) when no row carries a hash; the ZIP index otherwise. */
    fun text(rows: List<CsvRow>): String {
        val zip = rows.any { it.sha256 != null }
        val sb = StringBuilder(if (zip) ZIP_HEADER else HEADER).append('\n')
        rows.forEach { sb.append(line(it)).append('\n') }
        return sb.toString()
    }
}
