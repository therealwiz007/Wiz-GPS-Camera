package com.wizlabs.gpscamera.ui.mascot

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import com.wizlabs.gpscamera.engine.Action
import com.wizlabs.gpscamera.engine.Expression
import com.wizlabs.gpscamera.engine.IrisBrain
import com.wizlabs.gpscamera.engine.IrisState
import com.wizlabs.gpscamera.rememberMotionAllowed
import com.wizlabs.gpscamera.rememberSystemMotion
import com.wizlabs.gpscamera.rememberThrottledClock
import com.wizlabs.gpscamera.ui.motion.LocalWizFeel
import com.wizlabs.gpscamera.ui.motion.WizSettings
import kotlinx.coroutines.delay

/**
 * Iris, the Wiz GPS Camera mascot. Decorative: it never carries information that is not also text.
 * Code-drawn (no Lottie/Rive, no bitmaps). The shared clock is read only in the draw phase.
 *
 * Alive while visible: blink every 3-5 s, breathing, a glance at the main control ([lookX]/[lookY]), the aperture-click
 * signature every 8-15 s (12 fps; 24 fps while scanning). Still when hidden, unfocused, Battery Saver or reduce motion.
 * Tap = one of 4 reactions (5 taps in 2 s = dizzy) with its sound + haptic. Face changes morph in 220 ms (surprised 120 ms).
 * "Show Iris" OFF removes it (nothing is composed), or draws a still pin when [staticFallback] is set (empty states).
 * Never place it on the camera preview, viewer, stamp sheet, widget, share sheet or map canvas.
 */
@Composable
fun Iris(
    expression: Expression,
    action: Action,
    size: Dp,
    modifier: Modifier = Modifier,
    lookX: Float = 0f,
    lookY: Float = 0f,
    staticFallback: Boolean = false,
    onTap: (() -> Unit)? = null
) {
    val show = WizSettings.showMascot
    if (!show && !staticFallback) return

    val dark = com.wizlabs.gpscamera.LocalGpsColors.current.dark
    val art = remember(dark) { IrisArt(dark) }
    val target = remember { IrisPose() }
    val prev = remember { IrisPose() }
    val shown = remember { IrisPose() }
    val allowed = rememberMotionAllowed() && show
    val feel = LocalWizFeel.current
    feel?.reduceMotion = !rememberSystemMotion()

    // A tap reaction overrides the face for a moment, then the app's expression returns.
    var reaction by remember { mutableStateOf<IrisState?>(null) }
    val taps = remember { ArrayDeque<Long>() }
    var tapNo by remember { mutableStateOf(0) }
    LaunchedEffect(reaction) { if (reaction != null) { delay(1100); reaction = null } }
    val face = reaction?.expression ?: expression
    val act = reaction?.action ?: action

    // Emotion sound + haptic when the app's face changes (not on the first frame, not for tap reactions).
    var firstFace by remember { mutableStateOf(true) }
    LaunchedEffect(expression) { if (firstFace) firstFace = false else if (show) feel?.emotion(expression) }

    // Looping scan: capped at 20 s, then a still frame (the alive loop keeps going).
    var searchLive by remember(face, act) { mutableStateOf(true) }
    LaunchedEffect(face, act) { if (act == Action.SCAN) { delay(IrisBrain.SEARCH_ANIMATION_SEC * 1000L); searchLive = false } }
    val scanning = act == Action.SCAN && searchLive
    val clock = rememberThrottledClock(running = allowed, fps = if (scanning) 24 else 12, settle = false)

    // One-shot bursts (bounce 280 ms, sparkle 420 ms, wobble 500 ms, dizzy loops). Without motion the final pose is shown at once.
    val shot = remember(face, act) { Animatable(if (allowed) 0f else 1f) }
    LaunchedEffect(face, act, allowed) {
        val ms = when (act) { Action.BOUNCE -> 280; Action.SPARKLE -> 420; Action.WOBBLE -> 500; else -> 0 }
        if (allowed && ms > 0) { shot.snapTo(0f); shot.animateTo(1f, tween(ms, easing = LinearEasing)) } else shot.snapTo(1f)
    }

    // Morph between faces: 220 ms (surprised 120 ms). The previous drawn pose is the start.
    val morph = remember { Animatable(1f) }
    var lastFace by remember { mutableStateOf(face) }
    if (lastFace != face) {
        prev.copyFrom(shown); lastFace = face
    }
    LaunchedEffect(face, allowed) {
        if (allowed) { morph.snapTo(0f); morph.animateTo(1f, tween(if (face == Expression.SURPRISED) 120 else 220)) } else morph.snapTo(1f)
    }

    var m = modifier.size(size).clearAndSetSemantics { }
    if (onTap != null || show) m = m.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, enabled = show) {
        val now = System.currentTimeMillis()
        taps.addLast(now); while (taps.isNotEmpty() && now - taps.first() > 2000L) taps.removeFirst()
        reaction = IrisBrain.tapReaction(tapNo++, taps.size)
        feel?.mascotTap()
        onTap?.invoke()
    }
    Canvas(m) {
        val t = if (allowed) clock.value else 0f
        val p = shot.value
        val f = if (!show) Expression.NEUTRAL else face
        val a = if (!show) Action.STILL else act
        target.update(f, a, t, if (p >= 1f && a != Action.DIZZY) 1f else p, lookX, lookY)
        // A finished one-shot rests: sparkle gone, bounce settled.
        if (p >= 1f) { target.sparkle = 0f; target.bounceY = 0f; target.squash = 1f; if (a == Action.WOBBLE) target.wobbleDeg = 0f }
        val k = morph.value
        if (k < 1f) shown.lerp(prev, target, k) else shown.copyFrom(target)
        with(art) { draw(shown) }
    }
}
