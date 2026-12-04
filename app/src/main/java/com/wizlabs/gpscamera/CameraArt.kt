package com.wizlabs.gpscamera

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// All art here is drawn in code. Paths/brushes are cached in drawWithCache; per-frame work is a
// handful of primitive draws reading a throttled clock in the draw phase.

/**
 * GPS status glyph: sonar rings ripple out of the dot while searching; once locked it settles
 * into a steady reticle with a one-shot "lock" pulse.
 */
@Composable
fun GpsLockGlyph(color: Color, locked: Boolean, clock: State<Float>, modifier: Modifier = Modifier) {
    val system = rememberSystemMotion()
    val lockPop = remember { Animatable(1f) }
    LaunchedEffect(locked) {
        if (locked && system) {
            lockPop.snapTo(0f)
            lockPop.animateTo(1f, tween(700, easing = LinearOutSlowInEasing))
        }
    }
    Spacer(
        modifier
            .size(20.dp)
            .drawBehind {
                val c = center
                val d = density
                val core = 3.2f * d
                if (!locked) {
                    val t = clock.value
                    for (k in 0..1) {
                        val p = (t * 0.8f + k * 0.5f) % 1f
                        drawCircle(
                            color.copy(alpha = (1f - p) * 0.85f),
                            radius = core + p * 6.5f * d,
                            center = c,
                            style = Stroke(1.3f * d)
                        )
                    }
                } else {
                    val r = 6.2f * d
                    val g = 2.2f * d
                    val w = 1.4f * d
                    drawCircle(color.copy(alpha = .55f), r, c, style = Stroke(1.2f * d))
                    drawLine(color, Offset(c.x, c.y - r - g), Offset(c.x, c.y - r + g), w)
                    drawLine(color, Offset(c.x, c.y + r - g), Offset(c.x, c.y + r + g), w)
                    drawLine(color, Offset(c.x - r - g, c.y), Offset(c.x - r + g, c.y), w)
                    drawLine(color, Offset(c.x + r - g, c.y), Offset(c.x + r + g, c.y), w)
                    val p = lockPop.value
                    if (p < 1f) {
                        drawCircle(color.copy(alpha = (1f - p) * .9f), r + p * 6f * d, c, style = Stroke(1.6f * d))
                    }
                }
                drawCircle(color, core, c)
            }
    )
}

/** Small compass rose whose needle points to true north; turns along the shortest way. */
@Composable
fun CompassRose(heading: Float, modifier: Modifier = Modifier) {
    val hubColor = GpsBg
    val northColor = GpsTeal
    val angle = remember { Animatable(-heading) }
    LaunchedEffect(heading) {
        var delta = (-heading - angle.value) % 360f
        if (delta > 180f) delta -= 360f
        if (delta < -180f) delta += 360f
        angle.animateTo(angle.value + delta, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessLow))
    }
    Spacer(
        modifier
            .size(24.dp)
            .drawWithCache {
                val r = size.minDimension / 2f
                val cx = size.width / 2f
                val cy = size.height / 2f
                val north = Path().apply {
                    moveTo(cx, cy - r * 0.80f); lineTo(cx + r * 0.24f, cy); lineTo(cx - r * 0.24f, cy); close()
                }
                val south = Path().apply {
                    moveTo(cx, cy + r * 0.80f); lineTo(cx + r * 0.24f, cy); lineTo(cx - r * 0.24f, cy); close()
                }
                val ring = Stroke(1.dp.toPx())
                val tickW = 1.dp.toPx()
                val tickIn = 1.6.dp.toPx()
                val tickLong = 4.dp.toPx()
                val tickShort = 2.6.dp.toPx()
                val hub = 1.6.dp.toPx()
                onDrawBehind {
                    drawCircle(Color.White.copy(alpha = .08f), r)
                    drawCircle(Color.White.copy(alpha = .28f), r - tickW / 2f, style = ring)
                    rotate(angle.value) {
                        for (i in 0 until 8) {
                            val major = i % 2 == 0
                            rotate(i * 45f) {
                                drawLine(
                                    Color.White.copy(alpha = if (major) .7f else .3f),
                                    Offset(cx, cy - r + tickIn),
                                    Offset(cx, cy - r + if (major) tickLong else tickShort),
                                    tickW
                                )
                            }
                        }
                        drawPath(south, Color.White.copy(alpha = .7f))
                        drawPath(north, northColor)
                    }
                    drawCircle(hubColor, hub)
                }
            }
    )
}

/**
 * Viewfinder corner brackets. They glide in from outside and settle to a quiet alpha whenever
 * [appearKey] changes (camera start, lens flip, aspect change). No continuous motion.
 */
@Composable
fun ViewfinderCorners(appearKey: Any, modifier: Modifier = Modifier) {
    val system = rememberSystemMotion()
    val p = remember { Animatable(1f) }
    LaunchedEffect(appearKey) {
        if (system) {
            p.snapTo(0f)
            p.animateTo(1f, tween(620, easing = WizMotion.Emphasized))
        }
    }
    Spacer(
        modifier
            .fillMaxSize()
            .drawBehind {
                val v = p.value
                val inset = 14.dp.toPx() - (1f - v) * 10.dp.toPx()
                val len = 22.dp.toPx() + (1f - v) * 14.dp.toPx()
                val sw = 1.dp.toPx()
                val glow = sin(v * PI).toFloat()
                // 1 dp white 40 % brackets (quiet); they brighten for a moment when the view settles.
                val c = Color.White.copy(alpha = .40f + .35f * glow)
                val w = size.width
                val h = size.height
                fun corner(x: Float, y: Float, dx: Float, dy: Float) {
                    drawLine(c, Offset(x, y), Offset(x + dx * len, y), sw, StrokeCap.Round)
                    drawLine(c, Offset(x, y), Offset(x, y + dy * len), sw, StrokeCap.Round)
                }
                corner(inset, inset, 1f, 1f)
                corner(w - inset, inset, -1f, 1f)
                corner(inset, h - inset, 1f, -1f)
                corner(w - inset, h - inset, -1f, -1f)
            }
    )
}
/**
 * Shutter: inner disc presses in with a springy release; each capture fires a teal ring burst;
 * while saving a short arc orbits the rim (that's progress, not decoration).
 */
@Composable
fun ShutterButton(ready: Boolean, busy: Boolean, burst: Int, captureKey: Int, onClick: () -> Unit) {
    val accent = GpsTeal
    val spinColor = GpsSilver
    val discOff = GpsMuted
    val burstText = GpsBg
    val tick = rememberTick()
    val system = rememberSystemMotion()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val inner by animateFloatAsState(
        if (pressed) 0.78f else 1f,
        if (pressed) tween(80) else spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium),
        label = "shutterInner"
    )
    val rimAlpha by animateFloatAsState(if (ready || busy) 1f else .45f, tween(200), label = "rim")
    val burstRing = remember { Animatable(1f) }
    LaunchedEffect(captureKey) {
        if (captureKey > 0 && system) {
            burstRing.snapTo(0f)
            burstRing.animateTo(1f, tween(560, easing = LinearOutSlowInEasing))
        }
    }
    val spin = rememberThrottledClock(running = busy && system, settle = false)
    Box(
        Modifier
            .size(84.dp)
            .drawBehind {
                val b = burstRing.value
                if (b < 1f) {
                    drawCircle(
                        accent.copy(alpha = (1f - b) * .9f),
                        radius = size.minDimension / 2f + b * 24.dp.toPx(),
                        style = Stroke((1f + 3f * (1f - b)) * density)
                    )
                }
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = ready,
                onClick = { tick(); onClick() }
            ),
        contentAlignment = Alignment.Center
    ) {
        Spacer(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    val sw = 2.dp.toPx()
                    val inset = 4.dp.toPx()
                    // 2 dp neutral ring; it turns accent only while the fix is fresh (ready = state, not decoration).
                    drawCircle((if (ready) accent else Color.White.copy(alpha = .55f)).copy(alpha = rimAlpha), size.minDimension / 2f - inset - sw / 2f, style = Stroke(sw))
                    if (busy) {
                        val start = if (system) (spin.value * 420f) % 360f else -90f
                        drawArc(
                            spinColor, start, 110f, false,
                            topLeft = Offset(inset + sw / 2f, inset + sw / 2f),
                            size = Size(size.width - 2 * inset - sw, size.height - 2 * inset - sw),
                            style = Stroke(sw, cap = StrokeCap.Round)
                        )
                    }
                }
        )
        Box(
            Modifier
                .size(62.dp)
                .graphicsLayer {
                    scaleX = inner
                    scaleY = inner
                }
                .clip(CircleShape)
                .background(if (ready || busy) Color.White else discOff)
        )
        if (burst > 1 && !busy) {
            Text("×$burst", color = burstText, style = MaterialTheme.typography.titleSmall)
        }
    }
}

/**
 * Hero for the GPS gate: a quiet instrument radar. Three hairline rings, one sweep arc (accent, 35 %, <= 15 fps),
 * satellites as small neutral dots on the rings. The centre slot holds the accuracy read-out. Still frame when
 * motion is off (reduce motion, Battery Saver, idle).
 */
@Composable
fun SatelliteLockHero(searching: Boolean, modifier: Modifier = Modifier, center: @Composable () -> Unit) {
    val motion = rememberMotionAllowed()
    val clock = rememberThrottledClock(running = motion, fps = 15, settle = !searching)
    val ringColor = GpsLineStrong
    val accent = GpsTeal
    val dotColor = GpsMuted
    val bg = GpsBg
    Box(modifier.size(230.dp), contentAlignment = Alignment.Center) {
        Spacer(
            Modifier
                .fillMaxSize()
                .drawWithCache {
                    val maxR = size.minDimension / 2f
                    val c0 = Offset(size.width / 2f, size.height / 2f)
                    val sweep = Brush.sweepGradient(
                        listOf(Color.Transparent, Color.Transparent, accent.copy(alpha = 0f), accent.copy(alpha = .35f)),
                        center = c0
                    )
                    val hair = Stroke(1.dp.toPx())
                    val orbits = floatArrayOf(.38f, .66f, .94f)
                    val speeds = floatArrayOf(.09f, -.06f, .04f)
                    val offsets = floatArrayOf(.10f, .55f, .82f)
                    onDrawBehind {
                        val t = clock.value
                        for (o in orbits) drawCircle(ringColor, maxR * o, style = hair)
                        for (k in 0 until 4) rotate(k * 90f, c0) {
                            drawLine(ringColor, Offset(c0.x, c0.y - maxR), Offset(c0.x, c0.y - maxR + 6.dp.toPx()), 1.dp.toPx())
                        }
                        if (searching) rotate((t * 60f) % 360f, c0) { drawCircle(sweep, maxR * .94f) }
                        for (i in orbits.indices) {
                            val a = 2f * PI.toFloat() * (offsets[i] + t * speeds[i])
                            val r = maxR * orbits[i]
                            val at = Offset(c0.x + r * cos(a), c0.y + r * sin(a))
                            drawCircle(bg, 4.2.dp.toPx(), at)
                            drawCircle(dotColor, 2.8.dp.toPx(), at)
                        }
                    }
                }
        )
        center()
    }
}