package com.wizlabs.gpscamera.ui.mascot

import com.wizlabs.gpscamera.engine.Action
import com.wizlabs.gpscamera.engine.Expression
import com.wizlabs.gpscamera.engine.IrisLife
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Mouth shapes. Discrete: they switch at the middle of a morph. */
object Mouth { const val NONE = 0; const val SMILE = 1; const val FLAT = 2; const val O = 3; const val FROWN = 4; const val OPEN = 5 }

/** Mutable bag of numbers the drawing code reads. Updated in place each frame: no allocation. */
class IrisPose {
    var pupilX = 0f      // eye offset in art units
    var pupilY = 0f
    var eyeH = 1f        // left eye height, 1 = fully open oval
    var eyeHR = 1f       // right eye height
    var eyeW = 1f
    var happy = 0f       // 1 = both eyes are ^ arcs
    var winkR = 0f       // 1 = right eye is a wink arc
    var sleepy = 0f      // 1 = both eyes are closed lines
    var browLy = 0f      // eyebrow lift, art units (up positive)
    var browRy = 0f
    var browLt = 0f      // eyebrow tilt, degrees (inner end up positive)
    var browRt = 0f
    var mouth = Mouth.NONE
    var mouthX = 0f
    var blush = 0f       // 0..1 alphas of the extras
    var sweat = 0f
    var zzz = 0f
    var question = 0f
    var bang = 0f
    var dots = 0f
    var sparkle = 0f
    var ripple = -1f     // <0 = no ripple ring, else 0..1 phase
    var bounceY = 0f
    var squash = 1f
    var breath = 0f
    var wobbleDeg = 0f
    var flash = 0f       // lens flash of the signature move

    fun copyFrom(o: IrisPose) {
        pupilX = o.pupilX; pupilY = o.pupilY; eyeH = o.eyeH; eyeHR = o.eyeHR; eyeW = o.eyeW
        happy = o.happy; winkR = o.winkR; sleepy = o.sleepy
        browLy = o.browLy; browRy = o.browRy; browLt = o.browLt; browRt = o.browRt
        mouth = o.mouth; mouthX = o.mouthX
        blush = o.blush; sweat = o.sweat; zzz = o.zzz; question = o.question; bang = o.bang; dots = o.dots; sparkle = o.sparkle
        ripple = o.ripple; bounceY = o.bounceY; squash = o.squash; breath = o.breath; wobbleDeg = o.wobbleDeg; flash = o.flash
    }

    /** Blend [a] to [b] by [k] (0..1). Numbers glide; the discrete face flags switch at the middle. */
    fun lerp(a: IrisPose, b: IrisPose, k: Float) {
        fun l(x: Float, y: Float) = x + (y - x) * k
        copyFrom(b)
        pupilX = l(a.pupilX, b.pupilX); pupilY = l(a.pupilY, b.pupilY)
        eyeH = l(a.eyeH, b.eyeH); eyeHR = l(a.eyeHR, b.eyeHR); eyeW = l(a.eyeW, b.eyeW)
        browLy = l(a.browLy, b.browLy); browRy = l(a.browRy, b.browRy); browLt = l(a.browLt, b.browLt); browRt = l(a.browRt, b.browRt)
        mouthX = l(a.mouthX, b.mouthX)
        blush = l(a.blush, b.blush); sweat = l(a.sweat, b.sweat); zzz = l(a.zzz, b.zzz)
        question = l(a.question, b.question); bang = l(a.bang, b.bang); dots = l(a.dots, b.dots)
        if (k < 0.5f) { happy = a.happy; winkR = a.winkR; sleepy = a.sleepy; mouth = a.mouth }
    }

    /**
     * Sets the pose for [expression] + [action]. [t] is animation seconds (0 when motion is off), [oneShot] 0..1 progress of a
     * one-shot action. [lookX]/[lookY] are the direction of the main control (the alive loop glances there).
     * Pure function of its inputs: a still frame is t = 0 and oneShot = 1.
     */
    fun update(expression: Expression, action: Action, t: Float, oneShot: Float, lookX: Float = 0f, lookY: Float = 0f) {
        pupilX = 0f; pupilY = 0f; eyeH = 1f; eyeHR = 1f; eyeW = 1f; happy = 0f; winkR = 0f; sleepy = 0f
        browLy = 0f; browRy = 0f; browLt = 0f; browRt = 0f; mouth = Mouth.SMILE; mouthX = 0f
        blush = 0f; sweat = 0f; zzz = 0f; question = 0f; bang = 0f; dots = 0f
        sparkle = 0f; ripple = -1f; bounceY = 0f; squash = 1f; wobbleDeg = 0f; flash = 0f
        when (expression) {
            Expression.NEUTRAL -> Unit
            Expression.SEARCHING -> {
                if (action == Action.SCAN) { pupilX = sin(t * 2.4f) * 4f; pupilY = sin(t * 1.3f) * 1.5f; ripple = (t * 0.9f) % 1f } else pupilX = 2f
                browLy = 1.4f; browRy = 1.4f; mouth = Mouth.FLAT
            }
            Expression.HAPPY -> { happy = 1f; browLy = 1.2f; browRy = 1.2f; mouth = Mouth.OPEN; blush = 0.8f }
            Expression.PROUD -> { winkR = 1f; browLy = 1.6f; browRy = -0.4f; mouth = Mouth.SMILE; blush = 0.5f }
            Expression.WORRIED -> { browLt = 16f; browRt = 16f; browLy = 1.4f; browRy = 1.4f; pupilY = 1f; mouth = Mouth.FROWN; sweat = 1f }
            Expression.SLEEPY -> { sleepy = 1f; browLy = -1.6f; browRy = -1.6f; mouth = Mouth.O; zzz = 1f }
            Expression.CURIOUS -> {
                eyeH = 1.18f; eyeHR = 0.86f; pupilX = 2f; pupilY = -1.5f
                browLy = 3.4f; browRy = 0.4f; browLt = -6f; mouth = Mouth.O; mouthX = 2f; question = 1f
            }
            Expression.THINKING -> {
                pupilX = -3f; pupilY = -2.5f; eyeH = 0.9f; eyeHR = 0.9f
                browLy = 2.6f; browRy = -0.6f; browRt = -8f; mouth = Mouth.FLAT; mouthX = 3f; dots = 1f
                if (action == Action.SCAN) { pupilX = -3f + sin(t * 2.2f) * 2.5f; ripple = (t * 0.9f) % 1f }
            }
            Expression.SURPRISED -> { eyeH = 1.35f; eyeHR = 1.35f; eyeW = 1.2f; browLy = 3.8f; browRy = 3.8f; mouth = Mouth.O; bang = 1f }
            Expression.EXCITED -> { happy = 1f; browLy = 2.4f; browRy = 2.4f; mouth = Mouth.OPEN; blush = 1f }
        }
        val p = oneShot.coerceIn(0f, 1f)
        when (action) {
            Action.BOUNCE -> { bounceY = -7f * sin(PI.toFloat() * p); squash = 1f - 0.05f * sin(2f * PI.toFloat() * p) }
            Action.SPARKLE -> sparkle = sin(PI.toFloat() * p)
            Action.WOBBLE -> wobbleDeg = 5f * sin(3f * PI.toFloat() * p) * (1f - p)
            Action.DIZZY -> { pupilX = cos(t * 9f) * 3f; pupilY = sin(t * 9f) * 3f; wobbleDeg = 4f * sin(t * 7f); mouth = Mouth.O }
            else -> Unit
        }
        // Alive loop (only runs when t advances): breathing, blink, glance at the main control, signature aperture click.
        breath = IrisLife.breath(t)
        val glance = IrisLife.glance(t)
        if (glance >= 0f && action != Action.SCAN && action != Action.DIZZY) {
            val g = sin(PI.toFloat() * glance)
            pupilX += lookX * 3f * g; pupilY += lookY * 2f * g
        }
        val blink = IrisLife.blink(t)
        if (blink >= 0f && happy == 0f && sleepy == 0f) { val b = 1f - 0.9f * sin(PI.toFloat() * blink); eyeH *= b; eyeHR *= b }
        val sig = IrisLife.signature(t)
        if (sig >= 0f && action == Action.STILL && sleepy == 0f && happy == 0f) {
            val s = sin(PI.toFloat() * sig)
            eyeH *= 1f - 0.75f * s; eyeHR *= 1f - 0.75f * s; flash = s
        }
    }
}
