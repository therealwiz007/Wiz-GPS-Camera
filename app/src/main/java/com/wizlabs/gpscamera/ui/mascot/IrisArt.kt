package com.wizlabs.gpscamera.ui.mascot

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Iris 5.0.0: a minimal instrument character. A flat graphite lens disc with a 1.5 dp accent ring and a six-blade
 * aperture "eye"; emotions come from the aperture opening, two thin eyebrow strokes and a small mouth line. No blush,
 * no sparkles, no pin body, no drop shadow. Two colours + accent, dark and light variants.
 * Geometry lives in a 100 x 100 box and is built once; [draw] reads only the pose and allocates nothing.
 */
class IrisArt(dark: Boolean = true) {
    private val body = if (dark) Color(0xFF1A2026) else Color(0xFFE4E9EC)
    private val ring = if (dark) Color(0xFF3CC8B0) else Color(0xFF0B7A69)
    private val blade = if (dark) Color(0xFFC3CDD3) else Color(0xFF55616B)
    private val hole = if (dark) Color(0xFF0B0F12) else Color(0xFF0E1418)
    private val ink = if (dark) Color(0xFFE9EEF1) else Color(0xFF0E1418)
    private val info = if (dark) Color(0xFF6AA8E8) else Color(0xFF2864AE)

    private val cx = 50f
    private val cy = 47f
    private val outerR = 17f

    private val brow = Path().apply { moveTo(-5f, 0.8f); quadraticTo(0f, -1.6f, 5f, 0.8f) }
    private val smile = Path().apply { moveTo(44f, 70f); quadraticTo(50f, 74.5f, 56f, 70f) }
    private val frown = Path().apply { moveTo(44f, 73f); quadraticTo(50f, 68.5f, 56f, 73f) }
    private val openSmile = Path().apply { moveTo(43.5f, 69.5f); quadraticTo(50f, 78f, 56.5f, 69.5f); close() }
    private val drop = Path().apply { moveTo(0f, -3.4f); cubicTo(2.6f, 0f, 2.6f, 2.6f, 0f, 2.6f); cubicTo(-2.6f, 2.6f, -2.6f, 0f, 0f, -3.4f); close() }
    private val zed = Path().apply { moveTo(-2.4f, -2.4f); lineTo(2.4f, -2.4f); lineTo(-2.4f, 2.4f); lineTo(2.4f, 2.4f) }
    private val qMark = Path().apply { moveTo(-2.6f, -2.4f); quadraticTo(0f, -6.2f, 2.6f, -2.4f); quadraticTo(2.6f, 0.2f, 0f, 1.2f); lineTo(0f, 2.6f) }
    private val hex = Path()
    private val cos6 = FloatArray(6) { cos(it * PI.toFloat() / 3f) }
    private val sin6 = FloatArray(6) { sin(it * PI.toFloat() / 3f) }

    /** Draws the mascot filling [size]. Reads only [pose]; allocates nothing per frame (the hexagon path is reused). */
    fun DrawScope.draw(pose: IrisPose) {
        scale(size.minDimension / 100f, Offset.Zero) {
            if (pose.ripple >= 0f) {
                val r = pose.ripple
                drawCircle(ring.copy(alpha = .35f * (1f - r)), 38f + 8f * r, Offset(50f, 50f), style = Stroke(1f))
            }
            translate(0f, pose.bounceY) {
                rotate(pose.wobbleDeg, Offset(50f, 50f)) {
                    scale(1f + (1f - pose.squash) * 0.6f + pose.breath, pose.squash * (1f + pose.breath), Offset(50f, 50f)) {
                        drawCircle(body, 38f, Offset(50f, 50f))
                        drawCircle(ring, 37.2f, Offset(50f, 50f), style = Stroke(1.5f))
                        if (pose.flash > 0f) drawCircle(ring.copy(alpha = pose.flash * .8f), 40f + 2f * pose.flash, Offset(50f, 50f), style = Stroke(1f))
                        aperture(pose)
                        brow(38f, 27.5f - pose.browLy, -pose.browLt)
                        brow(62f, 27.5f - pose.browRy, pose.browRt)
                        mouth(pose)
                        extras(pose)
                    }
                }
                if (pose.sparkle > 0f) {
                    // a quiet confirmation: the accent ring swells once (no stars)
                    drawCircle(ring.copy(alpha = pose.sparkle * .7f), 38f + 6f * pose.sparkle, Offset(50f, 50f), style = Stroke(1f))
                }
            }
        }
    }

    /** Six blades around a hexagonal opening. Opening size carries the emotion. */
    private fun DrawScope.aperture(pose: IrisPose) {
        val open = when {
            pose.sleepy > 0f -> 0.8f
            pose.happy > 0f -> 9.5f
            pose.winkR > 0f -> 4.5f
            else -> (6.5f * pose.eyeH * (0.5f + 0.5f * pose.eyeW)).coerceIn(0.8f, 11f)
        }
        val twist = if (pose.winkR > 0f) 14f else 0f
        val ox = pose.pupilX * 0.9f
        val oy = pose.pupilY * 0.9f
        val c = Offset(cx + ox * 0.35f, cy + oy * 0.35f)
        drawCircle(hole, outerR, Offset(cx, cy))
        drawCircle(blade, outerR, Offset(cx, cy), style = Stroke(1.6f))
        rotate(twist, Offset(cx, cy)) {
            hex.reset()
            for (k in 0 until 6) {
                val x = c.x + open * cos6[k]
                val y = c.y + open * sin6[k]
                if (k == 0) hex.moveTo(x, y) else hex.lineTo(x, y)
            }
            hex.close()
            // blades: from each opening vertex out to the rim, 60 degrees on
            for (k in 0 until 6) {
                val k2 = (k + 1) % 6
                val ex = cx + outerR * cos6[k2]
                val ey = cy + outerR * sin6[k2]
                drawLine(blade, Offset(c.x + open * cos6[k], c.y + open * sin6[k]), Offset(ex, ey), 1.1f, StrokeCap.Round)
            }
            drawPath(hex, ring.copy(alpha = if (pose.sleepy > 0f) .2f else .9f))
        }
        if (pose.happy > 0f) drawCircle(ring.copy(alpha = .25f), outerR + 2.2f, Offset(cx, cy), style = Stroke(1f))
    }

    private fun DrawScope.brow(x: Float, y: Float, tilt: Float) {
        translate(x, y) { rotate(tilt, Offset.Zero) { drawPath(brow, ink, style = Stroke(1.4f, cap = StrokeCap.Round)) } }
    }

    private fun DrawScope.mouth(pose: IrisPose) {
        val m = Stroke(1.5f, cap = StrokeCap.Round)
        translate(pose.mouthX, 0f) {
            when (pose.mouth) {
                Mouth.SMILE -> drawPath(smile, ink, style = m)
                Mouth.FLAT -> drawLine(ink, Offset(46f, 71f), Offset(54f, 71f), 1.5f, StrokeCap.Round)
                Mouth.O -> drawOval(ink, Offset(47.8f, 68.5f), Size(4.4f, 5.4f), style = Stroke(1.3f))
                Mouth.FROWN -> drawPath(frown, ink, style = m)
                Mouth.OPEN -> drawPath(openSmile, ink)
                else -> Unit
            }
        }
    }

    private fun DrawScope.extras(pose: IrisPose) {
        if (pose.sweat > 0.01f) translate(75f, 30f) { drawPath(drop, info.copy(alpha = pose.sweat)) }
        if (pose.zzz > 0.01f) {
            translate(75f, 24f) { scale(1.1f, Offset.Zero) { drawPath(zed, ink.copy(alpha = pose.zzz), style = Stroke(1.2f, cap = StrokeCap.Round)) } }
            translate(82f, 15f) { drawPath(zed, ink.copy(alpha = pose.zzz * .7f), style = Stroke(1f, cap = StrokeCap.Round)) }
        }
        if (pose.question > 0.01f) translate(80f, 22f) { scale(1.2f, Offset.Zero) {
            drawPath(qMark, ring.copy(alpha = pose.question), style = Stroke(1.2f, cap = StrokeCap.Round))
            drawCircle(ring.copy(alpha = pose.question), 0.6f, Offset(0f, 5f))
        } }
        if (pose.bang > 0.01f) translate(80f, 20f) {
            drawLine(ring.copy(alpha = pose.bang), Offset(0f, -5f), Offset(0f, 2f), 2f, StrokeCap.Round)
            drawCircle(ring.copy(alpha = pose.bang), 1.1f, Offset(0f, 5.5f))
        }
        if (pose.dots > 0.01f) {
            drawCircle(ink.copy(alpha = pose.dots * .9f), 1.3f, Offset(76f, 24f))
            drawCircle(ink.copy(alpha = pose.dots * .9f), 1.8f, Offset(81f, 18.5f))
            drawCircle(ink.copy(alpha = pose.dots * .9f), 2.5f, Offset(87f, 13f))
        }
    }
}
