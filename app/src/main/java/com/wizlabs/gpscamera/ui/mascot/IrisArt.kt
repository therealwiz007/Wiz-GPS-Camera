package com.wizlabs.gpscamera.ui.mascot

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate

private val Teal = Color(0xFF3CC8B0)
private val TealDeep = Color(0xFF00B39C)
private val Silver = Color(0xFFE9EEF1)
private val Glass = Color(0xFF0B0F12)
private val Info = Color(0xFF6CB6FF)
private val Warm = Color(0xFFFFB547)

/**
 * Immutable Iris geometry in a 100x100 unit box, built once: a teal map pin 54 x 72 whose head is a camera lens
 * (silver ring, navy glass) holding two eyes, two eyebrows and a mouth. Same numbers as store-assets/mascot/iris.svg.
 * [draw] reads only the pose and allocates nothing (all paths and brushes are cached here).
 */
class IrisArt {
    private val cxL = 42.5f
    private val cxR = 57.5f
    private val cy = 34f

    private val pin = Path().apply {
        moveTo(50f, 78f)
        cubicTo(50f, 78f, 23f, 54f, 23f, 33f)
        arcTo(Rect(23f, 6f, 77f, 60f), 180f, 180f, false)
        cubicTo(77f, 54f, 50f, 78f, 50f, 78f)
        close()
    }
    private val pinBrush = Brush.linearGradient(listOf(Teal, TealDeep), Offset(50f, 6f), Offset(50f, 78f))
    private val glint = Path().apply { moveTo(35.5f, 32f); quadraticTo(37f, 26f, 43f, 24.5f) }
    private val happyL = arc(cxL, cy, 1f)
    private val happyR = arc(cxR, cy, 1f)
    private val winkR = arc(cxR, cy, -1f)
    private val brow = Path().apply { moveTo(-4.6f, 0.8f); quadraticTo(0f, -2.4f, 4.6f, 0.8f) }
    private val smile = Path().apply { moveTo(46.5f, 42.5f); quadraticTo(50f, 46.2f, 53.5f, 42.5f) }
    private val frown = Path().apply { moveTo(46.5f, 45.5f); quadraticTo(50f, 42f, 53.5f, 45.5f) }
    private val openSmile = Path().apply { moveTo(45.5f, 41.8f); quadraticTo(50f, 52f, 54.5f, 41.8f); close() }
    private val star = Path().apply {
        moveTo(0f, -5f); quadraticTo(0.8f, -0.8f, 5f, 0f); quadraticTo(0.8f, 0.8f, 0f, 5f); quadraticTo(-0.8f, 0.8f, -5f, 0f); quadraticTo(-0.8f, -0.8f, 0f, -5f)
        close()
    }
    private val drop = Path().apply { moveTo(0f, -3.4f); cubicTo(2.6f, 0f, 2.6f, 2.6f, 0f, 2.6f); cubicTo(-2.6f, 2.6f, -2.6f, 0f, 0f, -3.4f); close() }
    private val zed = Path().apply { moveTo(-2.4f, -2.4f); lineTo(2.4f, -2.4f); lineTo(-2.4f, 2.4f); lineTo(2.4f, 2.4f) }
    private val qMark = Path().apply { moveTo(-2.6f, -2.4f); quadraticTo(0f, -6.2f, 2.6f, -2.4f); quadraticTo(2.6f, 0.2f, 0f, 1.2f); lineTo(0f, 2.6f) }

    private fun arc(cx: Float, cy: Float, dir: Float) = Path().apply {
        moveTo(cx - 4f, cy + 2f * dir); quadraticTo(cx, cy - 5f * dir, cx + 4f, cy + 2f * dir)
    }

    /** Draws the mascot filling [size]. Reads only [pose]; allocates nothing. */
    fun DrawScope.draw(pose: IrisPose) {
        scale(size.minDimension / 100f, Offset.Zero) {
            drawOval(Teal.copy(alpha = .25f), Offset(28f, 80.5f), Size(44f, 9f))
            if (pose.ripple >= 0f) {
                val r = pose.ripple
                drawOval(Teal.copy(alpha = .3f * (1f - r)), Offset(28f - 12f * r, 80.5f - 2.5f * r), Size(44f + 24f * r, 9f + 5f * r), style = Stroke(1.2f))
            }
            translate(0f, pose.bounceY) {
                rotate(pose.wobbleDeg, Offset(50f, 78f)) {
                    scale(1f + (1f - pose.squash) * 0.6f + pose.breath, pose.squash * (1f + pose.breath), Offset(50f, 78f)) {
                        drawPath(pin, pinBrush)
                        drawCircle(Silver, 22f, Offset(50f, 33f))
                        drawCircle(Glass, 18f, Offset(50f, 33f))
                        drawPath(glint, Teal, style = Stroke(2.2f, cap = StrokeCap.Round))
                        if (pose.flash > 0f) drawCircle(Teal.copy(alpha = pose.flash), 19.5f + 2f * pose.flash, Offset(50f, 33f), style = Stroke(1.6f))
                        if (pose.blush > 0f) {
                            drawOval(Warm.copy(alpha = .30f * pose.blush), Offset(33.5f, 38.5f), Size(7f, 4f))
                            drawOval(Warm.copy(alpha = .30f * pose.blush), Offset(59.5f, 38.5f), Size(7f, 4f))
                        }
                        brow(cxL, 26.6f - pose.browLy, -pose.browLt)
                        brow(cxR, 26.6f - pose.browRy, pose.browRt)
                        eyes(pose)
                        mouth(pose)
                        extras(pose)
                    }
                }
                if (pose.sparkle > 0f) {
                    translate(72f, 12f) { scale(0.6f + 0.6f * pose.sparkle, Offset.Zero) { drawPath(star, Teal.copy(alpha = pose.sparkle)) } }
                    translate(26f, 8f) { scale(0.4f + 0.4f * pose.sparkle, Offset.Zero) { drawPath(star, Silver.copy(alpha = pose.sparkle * .85f)) } }
                }
            }
        }
    }

    private fun DrawScope.brow(cx: Float, y: Float, tilt: Float) {
        translate(cx, y) { rotate(tilt, Offset.Zero) { drawPath(brow, Silver, style = Stroke(1.6f, cap = StrokeCap.Round)) } }
    }

    private fun DrawScope.eyes(pose: IrisPose) {
        val s = Stroke(2.4f, cap = StrokeCap.Round)
        when {
            pose.sleepy > 0f -> {
                drawLine(Silver, Offset(cxL - 3.5f, cy + 1f), Offset(cxL + 3.5f, cy + 1f), 2.2f, StrokeCap.Round)
                drawLine(Silver, Offset(cxR - 3.5f, cy + 1f), Offset(cxR + 3.5f, cy + 1f), 2.2f, StrokeCap.Round)
            }
            pose.happy > 0f -> { drawPath(happyL, Silver, style = s); drawPath(happyR, Silver, style = s) }
            else -> {
                eye(cxL, pose.eyeH, pose)
                if (pose.winkR > 0f) drawPath(winkR, Silver, style = s) else eye(cxR, pose.eyeHR, pose)
            }
        }
    }

    private fun DrawScope.eye(cx: Float, h: Float, pose: IrisPose) {
        val x = cx + pose.pupilX
        val y = cy + pose.pupilY
        val w = 6f * pose.eyeW
        drawOval(Silver, Offset(x - w / 2f, y - 4.5f * h), Size(w, 9f * h))
        if (h > 0.5f) drawCircle(Teal.copy(alpha = .7f), 0.95f, Offset(x - w * 0.18f, y - 2.4f * h))
    }

    private fun DrawScope.mouth(pose: IrisPose) {
        val m = Stroke(1.8f, cap = StrokeCap.Round)
        translate(pose.mouthX, 0f) {
            when (pose.mouth) {
                Mouth.SMILE -> drawPath(smile, Silver, style = m)
                Mouth.FLAT -> drawLine(Silver, Offset(47.5f, 44f), Offset(52.5f, 44f), 1.8f, StrokeCap.Round)
                Mouth.O -> drawOval(Silver, Offset(48.3f, 41.6f), Size(3.6f, 4.6f), style = Stroke(1.5f))
                Mouth.FROWN -> drawPath(frown, Silver, style = m)
                Mouth.OPEN -> drawPath(openSmile, Silver)
                else -> Unit
            }
        }
    }

    private fun DrawScope.extras(pose: IrisPose) {
        if (pose.sweat > 0.01f) translate(76f, 24f) { drawPath(drop, Info.copy(alpha = pose.sweat)) }
        if (pose.zzz > 0.01f) {
            translate(75f, 19f) { scale(1.1f, Offset.Zero) { drawPath(zed, Silver.copy(alpha = pose.zzz), style = Stroke(1.2f, cap = StrokeCap.Round)) } }
            translate(82f, 10f) { drawPath(zed, Silver.copy(alpha = pose.zzz * .7f), style = Stroke(1f, cap = StrokeCap.Round)) }
        }
        if (pose.question > 0.01f) translate(80f, 17f) { scale(1.2f, Offset.Zero) {
            drawPath(qMark, Teal.copy(alpha = pose.question), style = Stroke(1.2f, cap = StrokeCap.Round))
            drawCircle(Teal.copy(alpha = pose.question), 0.6f, Offset(0f, 5f))
        } }
        if (pose.bang > 0.01f) translate(80f, 15f) {
            drawLine(Teal.copy(alpha = pose.bang), Offset(0f, -5f), Offset(0f, 2f), 2f, StrokeCap.Round)
            drawCircle(Teal.copy(alpha = pose.bang), 1.1f, Offset(0f, 5.5f))
        }
        if (pose.dots > 0.01f) {
            drawCircle(Silver.copy(alpha = pose.dots * .9f), 1.3f, Offset(73f, 19f))
            drawCircle(Silver.copy(alpha = pose.dots * .9f), 1.8f, Offset(78f, 13.5f))
            drawCircle(Silver.copy(alpha = pose.dots * .9f), 2.5f, Offset(84.5f, 8f))
        }
    }
}
