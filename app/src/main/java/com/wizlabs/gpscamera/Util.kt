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

object ImageUtil {
    /** Decode an image no larger than [maxDim] on its longest side. */
    fun decodeSampled(context: Context, uri: Uri, maxDim: Int): Bitmap? = try {
        val cr = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    } catch (e: Exception) {
        null
    }
}

/** The optional user-supplied logo that is printed on the stamp. Stored privately as a small PNG. */
object LogoStore {
    private fun file(context: Context) = File(context.applicationContext.filesDir, "wiz_logo.png")

    fun exists(context: Context): Boolean = file(context).exists()

    fun load(context: Context): Bitmap? =
        file(context).takeIf { it.exists() }?.let { BitmapFactory.decodeFile(it.absolutePath) }

    fun save(context: Context, uri: Uri): Boolean {
        val bmp = ImageUtil.decodeSampled(context, uri, 256) ?: return false
        return try {
            FileOutputStream(file(context)).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        } catch (e: Exception) {
            false
        }
    }

    fun remove(context: Context) {
        file(context).delete()
    }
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
    com.wizlabs.update.WizReview.maybeAsk(activity, 5, 3, com.wizlabs.update.WizUpdate.wasShownThisProcess(), BuildConfig.DEBUG)
}

/** "Rate <app>" row: Play Store app first, web page as the fallback. */
fun rateApp(context: Context) {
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
