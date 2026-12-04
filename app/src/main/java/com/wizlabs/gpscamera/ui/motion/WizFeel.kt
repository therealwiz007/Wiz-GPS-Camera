package com.wizlabs.gpscamera.ui.motion

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.wizlabs.gpscamera.engine.Expression
import com.wizlabs.gpscamera.engine.FeelPolicy
import com.wizlabs.gpscamera.engine.Hap
import com.wizlabs.gpscamera.engine.Slot
import kotlin.random.Random

/**
 * The three switches of "Feel": Sounds (OFF by default, pro app), Vibration (ON) and Show Iris (ON).
 * Plain SharedPreferences (no new dependency). Vibration starts from the 3.x "Vibrate on capture" choice.
 */
object WizSettings {
    private const val FILE = "wizfeel"
    var sounds by mutableStateOf(false); private set
    var vibration by mutableStateOf(true); private set
    var showMascot by mutableStateOf(true); private set

    fun load(context: Context) {
        val app = context.applicationContext
        val p = app.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        val legacyVibrate = app.getSharedPreferences("wiz_settings", Context.MODE_PRIVATE).getBoolean("vibrate", true)
        sounds = p.getBoolean("sounds_enabled", false)
        vibration = p.getBoolean("haptics_enabled", legacyVibrate)
        showMascot = p.getBoolean("show_mascot", true)
    }

    private fun put(context: Context, key: String, v: Boolean) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean(key, v).apply()

    fun setSounds(context: Context, v: Boolean) { sounds = v; put(context, "sounds_enabled", v) }
    fun setVibration(context: Context, v: Boolean) { vibration = v; put(context, "haptics_enabled", v) }
    fun setShowMascot(context: Context, v: Boolean) { showMascot = v; put(context, "show_mascot", v) }
}

/**
 * Sound and touch for the whole app (PLAN §8): `play(slot)`, `haptic(h)`, `emotion(e)`, `mascotTap()`, `release()`.
 * Sounds only mark moments (mascot reactions, success, error, toggles, delete, shutter, GPS lock, export done), never
 * ordinary taps, launch, scrolling or the camera preview. Silent and vibrate modes play nothing. The Sounds switch gates
 * audio, the Vibration switch (and the system touch-feedback setting) gates haptics, and each works without the other.
 * The SoundPool loads on the first sound and is released in `onStop`; the next sound loads it again.
 */
class WizFeel(context: Context, private val view: () -> View?) {
    private val app = context.applicationContext
    private val audio = app.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val policy = FeelPolicy()
    private var pool: SoundPool? = null
    private val ids = HashMap<Slot, Int>()
    private val ready = HashSet<Int>()
    /** Reduce-motion: only Iris's signature sound stops. */
    var reduceMotion = false

    private fun ensurePool(): SoundPool {
        pool?.let { return it }
        val sp = SoundPool.Builder().setMaxStreams(3)
            .setAudioAttributes(
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
            ).build()
        sp.setOnLoadCompleteListener { _, id, status -> if (status == 0) ready += id }
        pool = sp
        return sp
    }

    private fun idOf(slot: Slot): Int {
        ids[slot]?.let { return it }
        val res = app.resources.getIdentifier("sfx_${slot.file}", "raw", app.packageName)
        if (res == 0) return 0
        val id = ensurePool().load(app, res, 1)
        ids[slot] = id
        return id
    }

    private val ringerOn get() = audio.ringerMode == AudioManager.RINGER_MODE_NORMAL

    /**
     * Plays [slot]'s sound (if allowed) and its paired haptic on the same frame.
     * [force] bypasses the Sounds switch only (the explicit "Shutter sound" option); silent mode still wins.
     */
    fun play(slot: Slot, withHaptic: Boolean = true, force: Boolean = false) {
        if (withHaptic) haptic(slot.haptic)
        if (!(WizSettings.sounds || force) || !ringerOn) return
        if (reduceMotion && slot == Slot.MASCOT_SIGNATURE) return
        if (!policy.allow(slot.file, slot.mascot)) return
        val sp = ensurePool(); val id = idOf(slot)
        if (id == 0 || id !in ready) return // first play may still be loading: skipped, never queued
        sp.play(id, slot.volume, slot.volume, 1, 0, policy.rate(Random.nextDouble()))
    }

    @Suppress("DEPRECATION")
    private fun vibrator(): Vibrator? =
        if (Build.VERSION.SDK_INT >= 31) (app.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        else app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    fun haptic(h: Hap) {
        if (h == Hap.NONE || !WizSettings.vibration) return
        if (Settings.System.getInt(app.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) == 0) return
        if (h == Hap.SHUTTER) { shutterBuzz(); return }
        val v = view() ?: return
        val c = when (h) {
            Hap.CLICK -> HapticFeedbackConstants.VIRTUAL_KEY
            Hap.TICK -> HapticFeedbackConstants.CLOCK_TICK
            Hap.LOW_TICK -> if (Build.VERSION.SDK_INT >= 34) HapticFeedbackConstants.SEGMENT_FREQUENT_TICK else HapticFeedbackConstants.CLOCK_TICK
            Hap.SUCCESS -> if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS
            Hap.REJECT -> if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS
            Hap.NONE, Hap.SHUTTER -> return
        }
        v.performHapticFeedback(c)
    }

    /** The shutter impact: a crisp click + thud primitive pair (Android 11+), else one 40 ms pulse. Never longer than 80 ms. */
    private fun shutterBuzz() {
        try {
            val vib = vibrator() ?: return
            if (!vib.hasVibrator()) return
            val effect = if (Build.VERSION.SDK_INT >= 30 &&
                vib.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_CLICK, VibrationEffect.Composition.PRIMITIVE_THUD)
            ) {
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1f)
                    .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 0.6f, 25)
                    .compose()
            } else VibrationEffect.createOneShot(40L, VibrationEffect.DEFAULT_AMPLITUDE)
            vib.vibrate(effect)
        } catch (e: Exception) {
            // a nicety; never let it break capture
        }
    }

    /** Sound + haptic for a mascot emotion change. */
    fun emotion(e: Expression) { Slot.forEmotion(e)?.let { play(it) } }

    /** A tap on Iris: voice 1..3 in turn, dizzy on the 5th tap in 2 s, the aperture click when it has been played with. */
    fun mascotTap() { play(Slot.byFile(policy.tapSlot())) }

    /** The shutter moment: paired haptic always (Vibration switch), the sound only when the user turned "Shutter sound" on. */
    fun shutter(sound: Boolean) {
        haptic(Hap.SHUTTER)
        if (sound) play(Slot.SHUTTER, withHaptic = false, force = true)
    }

    fun tap() = haptic(Hap.CLICK)
    fun tick() = haptic(Hap.TICK)
    fun confirm() = play(Slot.SUCCESS)
    fun reject() = play(Slot.ERROR)
    fun toggle(on: Boolean) = play(if (on) Slot.TOGGLE_ON else Slot.TOGGLE_OFF)

    fun release() { pool?.release(); pool = null; ids.clear(); ready.clear() }
}

val LocalWizFeel = staticCompositionLocalOf<WizFeel?> { null }

/** The app's [WizFeel], tied to the activity's lifecycle (created in MainActivity, released in onStop). */
@Composable
fun rememberWizFeel(): WizFeel {
    val feel = LocalWizFeel.current
    if (feel != null) return feel
    val ctx = LocalContext.current; val v = LocalView.current
    return remember(ctx) { WizFeel(ctx) { v } } // previews / tests only
}
