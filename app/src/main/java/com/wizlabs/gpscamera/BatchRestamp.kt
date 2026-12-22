package com.wizlabs.gpscamera

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.net.Uri
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Batch re-stamp (5.3.0): pick photos from the phone, draw the Wiz stamp on COPIES, never touch the originals.
 * The pure parts (field resolution, naming, limits) are unit tested; [run] does the pixel work off the main thread.
 */
object BatchRestamp {
    /** One run handles at most this many photos (the system picker is capped to the same number). */
    const val MAX_PHOTOS = 100
    /** Longest custom place text. */
    const val MAX_PLACE_CHARS = 80
    /** Planning figure for free-space checks: a stamped 12 MP JPEG is ~3-6 MB. */
    const val BYTES_PER_PHOTO = 8L * 1024 * 1024
    const val FOLDER = "Re-stamped"

    enum class TimeSource { PHOTO, NOW }
    enum class PlaceSource { PHOTO, CURRENT, NONE }

    data class Options(
        val template: StampTemplate,
        val time: TimeSource,
        val place: PlaceSource,
        /** Optional text that replaces the address line on every copy. */
        val placeText: String
    )

    /** Where the stamp's place and time come from for one photo. */
    data class Resolved(val lat: Double?, val lon: Double?, val timeMs: Long, val usedPhotoGps: Boolean, val usedPhotoTime: Boolean)

    fun resolve(
        photoLat: Double?, photoLon: Double?, photoTimeMs: Long?,
        curLat: Double?, curLon: Double?, nowMs: Long, o: Options
    ): Resolved {
        val photoGps = photoLat != null && photoLon != null && photoLat in -90.0..90.0 && photoLon in -180.0..180.0
        // "From each photo" never borrows the phone's current location for a photo that has none (that would be a false place).
        val useCurrentPlace = o.place == PlaceSource.CURRENT
        val noPlace = o.place == PlaceSource.NONE
        val lat = if (noPlace) null else if (useCurrentPlace) curLat else if (photoGps) photoLat else null
        val lon = if (noPlace) null else if (useCurrentPlace) curLon else if (photoGps) photoLon else null
        val photoTimeOk = photoTimeMs != null && photoTimeMs > 0L
        val usePhotoTime = o.time == TimeSource.PHOTO && photoTimeOk
        return Resolved(
            lat = if (lat != null && lon != null) lat else null,
            lon = if (lat != null && lon != null) lon else null,
            timeMs = if (usePhotoTime) photoTimeMs!! else nowMs,
            usedPhotoGps = !noPlace && !useCurrentPlace && photoGps,
            usedPhotoTime = usePhotoTime
        )
    }

    /**
     * EXIF date-times are wall-clock text ("yyyy:MM:dd HH:mm:ss") without a zone: read them in [offset] when the photo has
     * one ("+05:30"), else in [zone]. Null when missing or not a real date.
     */
    fun parseExifTime(dt: String?, offset: String?, zone: java.util.TimeZone): Long? {
        val text = dt?.trim().orEmpty()
        if (text.length < 19) return null
        val tz = offset?.trim()?.takeIf { Regex("[+-]\\d\\d:\\d\\d").matches(it) }?.let { java.util.TimeZone.getTimeZone("GMT$it") } ?: zone
        return try {
            val f = SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US).apply { timeZone = tz; isLenient = false }
            f.parse(text.take(19))?.time?.takeIf { it > 0L }
        } catch (e: Exception) {
            null
        }
    }

    /** Address line: custom text wins; otherwise the looked-up address (null = coordinates only). */
    fun placeLine(custom: String, looked: String?): String? = cleanPlace(custom).ifEmpty { looked ?: "" }.ifEmpty { null }

    fun cleanPlace(raw: String): String = raw.replace(Regex("\\s+"), " ").trim().take(MAX_PLACE_CHARS)

    /** Unique, sortable file name for a copy. [index] is 1-based. */
    fun outputName(timeMs: Long, index: Int, runId: String): String {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(timeMs))
        return "WizGPS_RS_${stamp}_${runId}_${String.format(Locale.US, "%03d", index)}.jpg"
    }

    fun neededBytes(count: Int): Long = count.coerceAtLeast(0).toLong() * BYTES_PER_PHOTO

    fun enoughSpace(count: Int, freeBytes: Long): Boolean = freeBytes >= neededBytes(count)

    /** Progress label numbers: "n of total", clamped. */
    fun fraction(done: Int, total: Int): Float = if (total <= 0) 0f else (done.toFloat() / total).coerceIn(0f, 1f)

    class Summary(val saved: Int, val failed: Int, val cancelled: Boolean, val folder: String)

    fun freeBytes(context: Context): Long =
        (context.getExternalFilesDir(null) ?: context.filesDir).usableSpace

    /**
     * Stamps [uris] one by one (blocking; call from a background thread). Originals are only read.
     * [addressFor] resolves coordinates to text (may return null when offline).
     */
    fun run(
        context: Context,
        uris: List<Uri>,
        o: Options,
        s: AppSettings,
        curLat: Double?, curLon: Double?, curAddress: String?,
        logo: Bitmap?,
        project: Project?,
        addressFor: (Double, Double) -> String?,
        cancelled: () -> Boolean,
        onProgress: (done: Int, total: Int) -> Unit
    ): Summary {
        val app = context.applicationContext
        val settings = s.copy(template = o.template)
        val runId = java.lang.Long.toString(System.currentTimeMillis() % 100000L, 36).uppercase(Locale.US)
        var saved = 0
        var failed = 0
        val list = uris.take(MAX_PHOTOS)
        onProgress(0, list.size)
        for ((i, uri) in list.withIndex()) {
            if (cancelled()) return Summary(saved, failed, true, FOLDER)
            val ok = runCatching { one(app, uri, i + 1, runId, o, settings, curLat, curLon, curAddress, logo, project, addressFor) }
                .getOrDefault(false)
            if (ok) saved++ else failed++
            onProgress(i + 1, list.size)
        }
        return Summary(saved, failed, false, FOLDER)
    }

    private fun one(
        app: Context, uri: Uri, index: Int, runId: String, o: Options, s: AppSettings,
        curLat: Double?, curLon: Double?, curAddress: String?, logo: Bitmap?, project: Project?,
        addressFor: (Double, Double) -> String?
    ): Boolean {
        val cr = app.contentResolver
        // Metadata first (cheap): orientation, GPS, time.
        var rotation = 0
        var flipped = false
        var pLat: Double? = null
        var pLon: Double? = null
        var pTime: Long? = null
        cr.openInputStream(uri)?.use { ins ->
            val ex = ExifInterface(ins)
            rotation = ex.rotationDegrees
            flipped = ex.isFlipped
            ex.latLong?.let { pLat = it[0]; pLon = it[1] }
            val raw = ex.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL) ?: ex.getAttribute(ExifInterface.TAG_DATETIME)
            val off = ex.getAttribute(ExifInterface.TAG_OFFSET_TIME_ORIGINAL) ?: ex.getAttribute(ExifInterface.TAG_OFFSET_TIME)
            pTime = parseExifTime(raw, off, StampFormat.zone(s))
        } ?: return false

        val now = TimeSync.now().millis
        val r = resolve(pLat, pLon, pTime, curLat, curLon, now, o)
        val looked = when {
            o.placeText.isNotBlank() -> null
            r.lat == null || r.lon == null -> null
            r.usedPhotoGps -> addressFor(r.lat, r.lon)
            else -> curAddress
        }
        val address = if (r.lat != null) placeLine(o.placeText, looked) else cleanPlace(o.placeText).ifEmpty { null }

        // Decode at full resolution (heap-guarded: only shrinks when the photo could not fit in memory at all).
        val bounds = ImageUtil.options(bounds = true)
        cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val opts = ImageUtil.options(DecodeSpec.captureSample(bounds.outWidth, bounds.outHeight, Runtime.getRuntime().maxMemory())).apply { inMutable = true }
        var bmp = cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return false
        if (rotation != 0 || flipped) {
            val m = Matrix()
            if (rotation != 0) m.postRotate(rotation.toFloat())
            if (flipped) m.postScale(-1f, 1f)
            val rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
            if (rotated !== bmp) bmp.recycle()
            bmp = rotated
        }
        if (!bmp.isMutable) { val m = bmp.copy(Bitmap.Config.ARGB_8888, true); bmp.recycle(); bmp = m }

        val data = StampData(
            lat = r.lat, lon = r.lon, accuracyM = null, fixAgeS = null, altitudeM = null, speedKmh = null,
            headingDeg = null, headingTrue = false, address = address, addressCached = false, weather = null,
            plusCode = if (r.lat != null && r.lon != null) PlusCode.encode(r.lat, r.lon) else null,
            timeMs = r.timeMs, timeStatus = TimeSync.Status.DEVICE, clockDeviationMs = 0L, mock = false,
            note = s.note.trim(), photoId = newPhotoId(), projectName = project?.name ?: ""
        )
        // Map: only a real one from tiles already cached on the phone; otherwise no map (never a placeholder pin).
        val mapBmp = if (r.lat != null && r.lon != null && s.template == StampTemplate.FULL && s.showMap) ReportMap.thumb(r.lat, r.lon, 400, 400) else null
        // No coordinates: no coordinate line (and the address line only when a place name was typed).
        var drawSettings = s.copy(showMap = s.showMap && mapBmp != null)
        if (r.lat == null) drawSettings = drawSettings.copy(showCoords = false, showAddress = address != null)
        StampRenderer.draw(Canvas(bmp), bmp.width, bmp.height, data, drawSettings, mapBmp, logo)
        mapBmp?.recycle()

        val tmp = File(app.cacheDir, "wiz_rs_${System.nanoTime()}.jpg")
        try {
            FileOutputStream(tmp).use { out ->
                if (!bmp.compress(Bitmap.CompressFormat.JPEG, 95, out)) return false
            }
            bmp.recycle()
            PhotoPipeline.writeExif(tmp, data, s, extra = "restamp=1")
            val name = outputName(r.timeMs, index, runId)
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "Pictures/Wiz GPS Camera/" + (project?.let { ProjectStore.folderName(it.name) + "/" } ?: "") + FOLDER
                )
                put(MediaStore.Images.Media.DATE_TAKEN, r.timeMs)
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val dest = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
            try {
                cr.openOutputStream(dest)?.use { out -> FileInputStream(tmp).use { it.copyTo(out) } } ?: throw IllegalStateException("write")
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                cr.update(dest, values, null, null)
            } catch (e: Exception) {
                cr.delete(dest, null, null)
                return false
            }
            // Not added to the tamper-evidence ledger: a re-stamp is a label on an existing photo, not a verified capture.
            PhotoMetaStore.put(app, PhotoMetaStore.fromStamp(name, data, project?.id ?: ""))
            return true
        } finally {
            if (!bmp.isRecycled) bmp.recycle()
            tmp.delete()
        }
    }
}
