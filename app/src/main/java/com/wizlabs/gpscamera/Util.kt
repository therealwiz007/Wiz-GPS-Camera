package com.wizlabs.gpscamera

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.ContextCompat
import java.io.File
import java.io.FileOutputStream

fun isGranted(context: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

/** Pure sizing maths for bitmap decodes, so it can be unit tested. */
object DecodeSpec {
    /** Smallest power-of-two sample size that brings both sides to at most [maxDim]. 1 when nothing is known. */
    fun sampleSize(width: Int, height: Int, maxDim: Int): Int {
        if (width <= 0 || height <= 0 || maxDim <= 0) return 1
        var sample = 1
        while (width / sample > maxDim || height / sample > maxDim) sample *= 2
        return sample
    }

    /** Peak bytes of the capture pipeline: the decoded ARGB_8888 bitmap plus the rotated copy. */
    fun captureBytes(width: Int, height: Int): Long = width.toLong() * height.toLong() * 4L * 2L

    /**
     * Sample size for the full-resolution capture decode. Always 1 (saved photo stays full resolution) unless the
     * decode would not fit in [heapBytes], in which case the least reduction that fits is used instead of crashing.
     */
    fun captureSample(width: Int, height: Int, heapBytes: Long): Int {
        if (width <= 0 || height <= 0 || heapBytes <= 0) return 1
        var sample = 1
        while (captureBytes(width / sample, height / sample) > heapBytes * 4 / 5) sample *= 2
        return sample
    }
}

/** Custom watermark text: capped and single-line while typing; trimmed when drawn. */
object Watermark {
    const val MAX_CHARS = 40
    fun limit(raw: String): String = raw.replace('\n', ' ').replace('\r', ' ').take(MAX_CHARS)
    fun shown(raw: String): String = limit(raw).trim()
}

object ImageUtil {
    /** Decoder options with an explicit config and sample size (every decode in the app goes through one of these). */
    fun options(sample: Int = 1, bounds: Boolean = false) = BitmapFactory.Options().apply {
        inJustDecodeBounds = bounds
        inSampleSize = sample
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }

    /** Decode an image no larger than [maxDim] on its longest side. */
    fun decodeSampled(context: Context, uri: Uri, maxDim: Int): Bitmap? = try {
        val cr = context.contentResolver
        val bounds = options(bounds = true)
        cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val opts = options(DecodeSpec.sampleSize(bounds.outWidth, bounds.outHeight, maxDim))
        cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    } catch (e: Exception) {
        null
    }

    /** Same for a file: a bounds pass first, then a sampled decode. */
    fun decodeFileSampled(file: File, maxDim: Int): Bitmap? = try {
        val bounds = options(bounds = true)
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        BitmapFactory.decodeFile(file.absolutePath, options(DecodeSpec.sampleSize(bounds.outWidth, bounds.outHeight, maxDim)))
    } catch (e: Exception) {
        null
    }
}

/** The optional user-supplied logo that is printed on the stamp. Stored privately as a small PNG. */
object LogoStore {
    /** The saved logo is at most this many pixels on its longest side (see [save]). */
    const val MAX_DIM = 256

    private fun file(context: Context) = File(context.applicationContext.filesDir, "wiz_logo.png")

    private class Cached(val stamp: Long, val bitmap: Bitmap?)
    @Volatile private var cache: Cached? = null

    fun exists(context: Context): Boolean = file(context).exists()

    private fun stamp(f: File) = f.lastModified() xor (f.length() shl 20)

    /** The logo if it is already decoded in memory; never touches the disk. */
    fun peek(): Bitmap? = cache?.bitmap

    /** Decodes (sampled to [MAX_DIM]) and caches. Call off the main thread. */
    fun load(context: Context): Bitmap? {
        val f = file(context)
        if (!f.exists()) { cache = Cached(0L, null); return null }
        val st = stamp(f)
        cache?.let { if (it.stamp == st) return it.bitmap }
        val bmp = ImageUtil.decodeFileSampled(f, MAX_DIM)
        cache = Cached(st, bmp)
        return bmp
    }

    fun save(context: Context, uri: Uri): Boolean {
        val bmp = ImageUtil.decodeSampled(context, uri, MAX_DIM) ?: return false
        return try {
            FileOutputStream(file(context)).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }.also { cache = null }
        } catch (e: Exception) {
            false
        }
    }

    fun remove(context: Context) {
        file(context).delete()
        cache = null
    }
}

/** The stamp logo, decoded once on a background thread and then cached; null until ready (or when none is set). */
@androidx.compose.runtime.Composable
fun rememberLogo(version: Any): Bitmap? {
    val context = androidx.compose.ui.platform.LocalContext.current.applicationContext
    return androidx.compose.runtime.produceState(LogoStore.peek(), version) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { LogoStore.load(context) }
    }.value
}

/** Walks the ContextWrapper chain to the hosting Activity (null in previews). */
fun Context.findActivity(): android.app.Activity? {
    var c: Context? = this
    while (c is android.content.ContextWrapper) { if (c is android.app.Activity) return c; c = c.baseContext }
    return null
}

/**
 * Counts of real success moments, kept in SharedPreferences "wiz_stats". Drives Iris's first-photo / 10th-photo
 * moments (shown once, in the gallery) and nothing else; nothing here leaves the phone.
 */
object Stats {
    private fun p(c: Context) = c.applicationContext.getSharedPreferences("wiz_stats", Context.MODE_PRIVATE)
    fun photos(c: Context) = p(c).getInt("photos", 0)
    fun addPhotos(c: Context, n: Int): Int { val v = photos(c) + n; p(c).edit().putInt("photos", v).apply(); return v }
    /** The moment Iris should celebrate next in the gallery, or null. Marks it as shown. */
    fun takeMoment(c: Context): com.wizlabs.gpscamera.engine.IrisEvent? {
        val sp = p(c); val n = photos(c)
        if (n >= 1 && !sp.getBoolean("first_shown", false)) {
            sp.edit().putBoolean("first_shown", true).apply()
            return com.wizlabs.gpscamera.engine.IrisEvent.FirstPhoto
        }
        val tier = n / com.wizlabs.gpscamera.engine.IrisBrain.MILESTONE_EVERY
        if (tier >= 1 && tier > sp.getInt("milestone_tier", 0)) {
            sp.edit().putInt("milestone_tier", tier).apply()
            return com.wizlabs.gpscamera.engine.IrisEvent.PhotoMilestone(tier * com.wizlabs.gpscamera.engine.IrisBrain.MILESTONE_EVERY)
        }
        return null
    }
}

/** Success moment for the Play review prompt (PLAN §10): counts a use event, waits ~600 ms, lets Play decide. */
suspend fun askForReview(context: Context, key: String) {
    val activity = context.findActivity() ?: return
    com.wizlabs.update.WizReview.event(activity, key)
    kotlinx.coroutines.delay(600)
    com.wizlabs.update.WizReview.maybeAsk(activity, 5, 3, com.wizlabs.update.WizUpdate.wasShownThisProcess() || RatePrompt.shownThisOpen, BuildConfig.DEBUG)
}

/** "Rate <app>" row: Play Store app first, web page as the fallback. */
fun rateApp(context: Context) {
    RatePrompt.markRated(context)
    val pkg = context.packageName
    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg"))
        .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
    try { context.startActivity(intent) } catch (e: Exception) {
        runCatching {
            context.startActivity(
                android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg"))
                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
