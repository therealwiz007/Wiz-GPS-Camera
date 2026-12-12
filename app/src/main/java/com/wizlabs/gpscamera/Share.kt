package com.wizlabs.gpscamera

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.text.DateFormat
import java.util.Date
import java.util.Locale

/**
 * The text that goes with a shared photo: address, coordinates, a Google Maps link and the time (PLAN item 8).
 * Pure Kotlin, so it is unit-testable. Digits are always Latin and the coordinate line is isolated as left-to-right,
 * so Arabic and Hebrew chat bubbles do not reorder the numbers.
 */
object ShareCaption {
    private const val LRI = "\u2066"
    private const val PDI = "\u2069"

    fun mapsUrl(lat: Double, lon: Double): String = String.format(Locale.US, "https://maps.google.com/?q=%.6f,%.6f", lat, lon)

    fun coords(lat: Double, lon: Double): String = LRI + String.format(Locale.US, "%.6f, %.6f", lat, lon) + PDI

    /** [header] is an optional first line (for example "3 photos"). Empty parts are left out. */
    fun build(address: String?, lat: Double?, lon: Double?, timeText: String?, note: String? = null, header: String? = null): String {
        val lines = ArrayList<String>()
        header?.takeIf { it.isNotBlank() }?.let { lines += it }
        note?.takeIf { it.isNotBlank() }?.let { lines += it }
        address?.replace("\n", ", ")?.takeIf { it.isNotBlank() }?.let { lines += it }
        if (lat != null && lon != null) { lines += coords(lat, lon); lines += mapsUrl(lat, lon) }
        timeText?.takeIf { it.isNotBlank() }?.let { lines += it }
        return lines.joinToString("\n")
    }

    /** Play page of this app with the install-referrer tag Play reads (no extra permission, nothing sent by the app). */
    const val PLAY_LINK = "https://play.google.com/store/apps/details?id=com.wizlabs.gpscamera&referrer=utm_source%3Dshare%26utm_medium%3Dgpscamera"

    /** Appends "[tagline]" and the Play link as the last lines of a caption. The photo pixels are never touched. */
    fun withPromo(caption: String, tagline: String, enabled: Boolean): String =
        if (!enabled) caption else listOf(caption, "$tagline\n$PLAY_LINK").filter { it.isNotBlank() }.joinToString("\n\n")

    fun timeText(ms: Long, s: AppSettings): String =
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault())
            .apply { timeZone = StampFormat.zone(s) }.format(Date(ms))

    /** Caption for one or more photos: the first photo's place and time, with a count line when there are several. */
    fun forPhotos(context: Context, items: List<PhotoItem>, s: AppSettings, countLine: String?): String {
        val first = items.firstOrNull() ?: return ""
        val m = Export.metaFor(context, first)
        return build(m?.address, m?.lat, m?.lon, timeText(m?.timeMs ?: first.dateMs, s), m?.note, if (items.size > 1) countLine else null)
    }
}

/** Quick share: WhatsApp first (consumer, then Business), else the system chooser. Never crashes when WhatsApp is absent. */
object QuickShare {
    val WHATSAPP_PACKAGES = listOf("com.whatsapp", "com.whatsapp.w4b")

    fun whatsappPackage(context: Context): String? = WHATSAPP_PACKAGES.firstOrNull { pkg ->
        runCatching { context.packageManager.getPackageInfo(pkg, 0); true }.getOrDefault(false)
    }

    fun intent(uris: List<Uri>, mime: String, caption: String): Intent {
        val i = if (uris.size == 1) Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, uris[0])
        else Intent(Intent.ACTION_SEND_MULTIPLE).putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
        i.type = mime
        if (caption.isNotBlank()) i.putExtra(Intent.EXTRA_TEXT, caption)
        i.clipData = ClipData.newUri(null, "photo", uris[0]).also { c -> uris.drop(1).forEach { c.addItem(ClipData.Item(it)) } }
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        return i
    }

    /** True when WhatsApp took it; false means nothing was started (caller falls back to [chooser]). */
    fun sendWhatsApp(context: Context, uris: List<Uri>, mime: String, caption: String): Boolean {
        val pkg = whatsappPackage(context) ?: return false
        return try {
            context.startActivity(intent(uris, mime, caption).setPackage(pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (e: Exception) { false }
    }

    fun chooser(context: Context, uris: List<Uri>, mime: String, caption: String, title: String) {
        runCatching { context.startActivity(Intent.createChooser(intent(uris, mime, caption), title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }
}
