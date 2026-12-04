package com.wizlabs.gpscamera.engine

/** Face shown by the Iris mascot: 10 emotions, each changes eyes, eyebrows, mouth and an extra (PLAN §7). */
enum class Expression { NEUTRAL, SEARCHING, HAPPY, PROUD, WORRIED, SLEEPY, CURIOUS, THINKING, SURPRISED, EXCITED }

/** Motion the mascot plays for that face. STILL is always allowed; the others need system motion. WOBBLE/DIZZY appended in 4.0.0. */
enum class Action { STILL, SCAN, BOUNCE, SPARKLE, WOBBLE, DIZZY }

/** What the app tells Iris about. Pure data: no Android types, so it is unit-testable. */
sealed interface IrisEvent {
    data object WaitingPermission : IrisEvent
    data object PermissionDenied : IrisEvent
    data class SearchingGps(val accuracyM: Int?, val elapsedSec: Int = 0) : IrisEvent
    data class FixLocked(val accuracyM: Int) : IrisEvent
    data object GpsOff : IrisEvent
    data class GalleryEmpty(val idleSec: Int = 0) : IrisEvent
    data object ExportDone : IrisEvent
    data object ZipDone : IrisEvent
    data object FirstPhoto : IrisEvent
    data class PhotoMilestone(val count: Int) : IrisEvent
    data object MockLocation : IrisEvent
    data class Onboarding(val page: Int, val idleSec: Int = 0) : IrisEvent
}

/** Which short line Iris says. The UI maps each to a localised string (`iris_line_*`); [arg] is the number in it. */
enum class IrisLine { NEED_LOCATION, DENIED, SEARCHING, SEARCHING_ACC, LOCKED, GPS_OFF, NO_PHOTOS, REPORT_SAVED, ZIP_DONE, FIRST_PHOTO, MILESTONE, MOCK_ON, ONBOARD_1, ONBOARD_2, ONBOARD_3 }

/** The brain's answer: face, motion and an optional short line (English text <= 50 characters; see IrisLinesTest). */
data class IrisState(val expression: Expression, val action: Action, val line: IrisLine?, val arg: Int? = null)

object IrisBrain {
    const val MAX_LINE = 50
    /** The searching animation stops after this many seconds and settles to a still frame. */
    const val SEARCH_ANIMATION_SEC = 20
    /** Accuracy at or below this (metres) while still searching is the "locking" step of the hero pill. */
    const val LOCKING_M = 30
    /** Idle seconds on onboarding / empty gallery before Iris gets curious, then sleepy. */
    const val CURIOUS_AFTER_SEC = 20
    const val SLEEPY_AFTER_SEC = 40
    const val MILESTONE_EVERY = 10

    fun isMilestone(count: Int) = count > 0 && count % MILESTONE_EVERY == 0

    private fun idle(base: Expression, sec: Int): Expression = when {
        sec >= SLEEPY_AFTER_SEC -> Expression.SLEEPY
        sec >= CURIOUS_AFTER_SEC -> Expression.CURIOUS
        else -> base
    }

    fun react(event: IrisEvent): IrisState = when (event) {
        IrisEvent.WaitingPermission -> IrisState(Expression.NEUTRAL, Action.STILL, IrisLine.NEED_LOCATION)
        IrisEvent.PermissionDenied -> IrisState(Expression.WORRIED, Action.STILL, IrisLine.DENIED)
        is IrisEvent.SearchingGps -> {
            val m = event.accuracyM
            val action = if (event.elapsedSec < SEARCH_ANIMATION_SEC) Action.SCAN else Action.STILL
            // Gate searching = THINKING; once the fix is close (<= 30 m) it is the LOCKING step = SEARCHING face.
            val face = if (m != null && m <= LOCKING_M) Expression.SEARCHING else Expression.THINKING
            IrisState(face, action, if (m != null) IrisLine.SEARCHING_ACC else IrisLine.SEARCHING, m)
        }
        is IrisEvent.FixLocked -> IrisState(Expression.HAPPY, Action.BOUNCE, IrisLine.LOCKED, event.accuracyM)
        IrisEvent.GpsOff -> IrisState(Expression.WORRIED, Action.STILL, IrisLine.GPS_OFF)
        is IrisEvent.GalleryEmpty -> IrisState(idle(Expression.NEUTRAL, event.idleSec), Action.STILL, IrisLine.NO_PHOTOS)
        IrisEvent.ExportDone -> IrisState(Expression.PROUD, Action.SPARKLE, IrisLine.REPORT_SAVED)
        IrisEvent.ZipDone -> IrisState(Expression.PROUD, Action.SPARKLE, IrisLine.ZIP_DONE)
        IrisEvent.FirstPhoto -> IrisState(Expression.PROUD, Action.SPARKLE, IrisLine.FIRST_PHOTO)
        is IrisEvent.PhotoMilestone ->
            if (isMilestone(event.count)) IrisState(Expression.EXCITED, Action.SPARKLE, IrisLine.MILESTONE, event.count)
            else IrisState(Expression.NEUTRAL, Action.STILL, null)
        IrisEvent.MockLocation -> IrisState(Expression.SURPRISED, Action.WOBBLE, IrisLine.MOCK_ON)
        is IrisEvent.Onboarding -> {
            val p = event.page.coerceIn(0, 2)
            val face = when (p) { 0 -> Expression.NEUTRAL; 1 -> Expression.HAPPY; else -> Expression.PROUD }
            val line = when (p) { 0 -> IrisLine.ONBOARD_1; 1 -> IrisLine.ONBOARD_2; else -> IrisLine.ONBOARD_3 }
            IrisState(idle(face, event.idleSec), Action.STILL, line)
        }
    }

    /** Tap reactions (>= 4): happy bounce, surprised bounce, excited sparkle, curious wobble; the 5th tap in 2 s is dizzy. */
    val tapPool = listOf(
        IrisState(Expression.HAPPY, Action.BOUNCE, null),
        IrisState(Expression.SURPRISED, Action.BOUNCE, null),
        IrisState(Expression.EXCITED, Action.SPARKLE, null),
        IrisState(Expression.CURIOUS, Action.WOBBLE, null)
    )
    val dizzy = IrisState(Expression.SURPRISED, Action.DIZZY, null)

    /** [tapNo] counts taps since the screen appeared (0-based); [tapsIn2s] the taps in the last 2 seconds. */
    fun tapReaction(tapNo: Int, tapsIn2s: Int): IrisState =
        if (tapsIn2s >= FeelPolicy.DIZZY_TAPS) dizzy else tapPool[Math.floorMod(tapNo, tapPool.size)]
}

/**
 * Alive loop, deterministic in time so it is testable: a blink every 3-5 s, a signature move (the aperture
 * "click") every 8-15 s, a glance at the main control every 5-8 s, breathing +-1.5 %.
 */
object IrisLife {
    private val blinkGaps = floatArrayOf(3.4f, 4.6f, 3.9f, 4.2f, 3.1f, 4.8f)
    private val signatureGaps = floatArrayOf(9.5f, 13f, 11f, 8.5f, 14f, 10.5f)
    private val glanceGaps = floatArrayOf(6f, 7.5f, 5.2f, 6.8f, 5.6f, 7.9f)
    const val BLINK_LEN = 0.16f
    const val SIGNATURE_LEN = 0.6f
    const val GLANCE_LEN = 0.9f

    val minBlinkGap get() = blinkGaps.min()
    val maxBlinkGap get() = blinkGaps.max()
    val minSignatureGap get() = signatureGaps.min()
    val maxSignatureGap get() = signatureGaps.max()
    val minGlanceGap get() = glanceGaps.min()
    val maxGlanceGap get() = glanceGaps.max()

    /** Progress 0..1 of the current event of a repeating schedule, or -1 when none is running at [t]. */
    private fun phase(t: Float, gaps: FloatArray, len: Float): Float {
        if (t < 0f) return -1f
        val cycle = gaps.sum()
        var local = t % cycle
        var i = 0
        while (local >= gaps[i]) { local -= gaps[i]; i++ }
        return if (local < len) local / len else -1f
    }

    fun blink(t: Float) = phase(t, blinkGaps, BLINK_LEN)
    fun signature(t: Float) = phase(t + 4f, signatureGaps, SIGNATURE_LEN)
    fun glance(t: Float) = phase(t + 2f, glanceGaps, GLANCE_LEN)
    /** Breathing scale offset in -0.015..0.015 (about 4 s per breath). */
    fun breath(t: Float): Float = 0.015f * kotlin.math.sin(t * 1.55f)
}
