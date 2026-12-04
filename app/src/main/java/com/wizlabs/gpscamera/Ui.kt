@file:OptIn(ExperimentalLayoutApi::class)

package com.wizlabs.gpscamera

import com.wizlabs.gpscamera.ui.Icons
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.wizlabs.gpscamera.ui.motion.rememberWizFeel
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---- Theme (tokens live in GpsTokens.kt, type in GpsType.kt) ----------------------------------

private fun schemeOf(p: GpsPalette): androidx.compose.material3.ColorScheme {
    val base = if (p.dark) darkColorScheme() else androidx.compose.material3.lightColorScheme()
    return base.copy(
        primary = p.accent,
        onPrimary = p.onAccent,
        primaryContainer = p.accentDeep,
        onPrimaryContainer = p.onAccent,
        secondary = p.accent,
        background = p.bg,
        onBackground = p.text,
        surface = p.surface,
        onSurface = p.text,
        surfaceVariant = p.surfaceHi,
        onSurfaceVariant = p.textSecondary,
        surfaceContainer = p.surface,
        surfaceContainerHigh = p.surfaceHi,
        surfaceContainerLow = p.bg,
        outline = p.line,
        outlineVariant = p.line,
        error = p.error
    )
}

private val GpsShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/** Applies [palette] to Material and [LocalGpsColors], and tells the system bars which icon colour to use. */
@Composable
private fun GpsThemeHost(palette: GpsPalette, restoreOuter: Boolean = false, content: @Composable () -> Unit) {
    val view = androidx.compose.ui.platform.LocalView.current
    val outerDark = LocalGpsColors.current.dark
    if (restoreOuter && !view.isInEditMode) {
        // leaving a forced-dark scope (camera, viewer, map): hand the bar icon colour back to the outer theme
        androidx.compose.runtime.DisposableEffect(Unit) {
            onDispose {
                val window = (view.context as? android.app.Activity)?.window
                if (window != null) {
                    val c = androidx.core.view.WindowCompat.getInsetsController(window, view)
                    c.isAppearanceLightStatusBars = !outerDark
                    c.isAppearanceLightNavigationBars = !outerDark
                }
            }
        }
    }
    if (!view.isInEditMode) {
        androidx.compose.runtime.SideEffect {
            val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
            val c = androidx.core.view.WindowCompat.getInsetsController(window, view)
            c.isAppearanceLightStatusBars = !palette.dark
            c.isAppearanceLightNavigationBars = !palette.dark
        }
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalGpsColors provides palette) {
        MaterialTheme(colorScheme = schemeOf(palette), typography = GpsTypography, shapes = GpsShapes, content = content)
    }
}

/** Follows the user's Theme setting (System / Light / Dark). */
@Composable
fun GpsTheme(mode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    GpsThemeHost(if (dark) GpsDarkPalette else GpsLightPalette, false, content)
}

/** Camera, viewer and map are photo work: always the dark palette, whatever the theme setting is. */
@Composable
fun GpsDarkScope(content: @Composable () -> Unit) = GpsThemeHost(GpsDarkPalette, true, content)
/** Light "tick" haptic (WizFeel; follows the Vibration switch and the system touch-feedback setting). No sound. */
@Composable
fun rememberTick(): () -> Unit {
    val feel = rememberWizFeel()
    return { feel.tick() }
}

// ---- Camera chrome --------------------------------------------------------------------------

/** Round translucent icon button that sits over the camera preview. */
@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    enabled: Boolean = true,
    size: Dp = 42.dp,
    iconSize: Dp = 22.dp,
    badge: String? = null
) {
    val tick = rememberTick()
    // Glass control: dark translucent disc + 1 dp white edge; only the icon turns accent when active (state, not decoration).
    val accent = GpsTeal
    val fg by animateColorAsState(
        when {
            !enabled -> Color.White.copy(alpha = .35f)
            active -> accent
            else -> Color.White
        },
        tween(180), label = "glassFg"
    )
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = { tick(); onClick() },
        enabled = enabled,
        shape = CircleShape,
        color = GpsGlass,
        contentColor = fg,
        border = BorderStroke(1.dp, Color.White.copy(alpha = .10f)),
        interactionSource = interaction,
        modifier = modifier.pressScale(interaction).size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(iconSize))
            if (badge != null) {
                Text(
                    badge,
                    color = accent,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 5.dp, bottom = 4.dp)
                )
            }
        }
    }
}

/** Translucent pill with optional icon, e.g. "4:3" or "✎ Add note". */
@Composable
fun GlassPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    active: Boolean = false,
    dotColor: Color? = null
) {
    val tick = rememberTick()
    val interaction = remember { MutableInteractionSource() }
    val accent = GpsTeal
    val fg by animateColorAsState(if (active) accent else Color.White, tween(180), label = "pillFg")
    Surface(
        onClick = { tick(); onClick() },
        shape = RoundedCornerShape(50),
        color = GpsGlass,
        contentColor = fg,
        border = BorderStroke(1.dp, if (active) accent.copy(alpha = .45f) else Color.White.copy(alpha = .10f)),
        interactionSource = interaction,
        modifier = modifier.pressScale(interaction, 0.94f)
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (dotColor != null) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(dotColor))
                Spacer(Modifier.width(7.dp))
            }
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(text, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}

// ---- Settings building blocks ---------------------------------------------------------------

@Composable
fun SectionTitle(text: String, icon: ImageVector? = null) {
    Row(
        Modifier.padding(start = 4.dp, top = 24.dp, bottom = 8.dp).semantics { heading() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = GpsMuted, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = GpsMuted, style = MaterialTheme.typography.labelMedium)
    }
}

/** Group title of the 6-group Settings (Capture, Stamp, Location & time, Projects & export, Feel, About). */
@Composable
fun GroupTitle(text: String) {
    Column(Modifier.padding(top = 28.dp, bottom = 8.dp, start = 4.dp).semantics { heading() }) {
        Text(text, color = GpsSilver, style = MaterialTheme.typography.titleLarge)
    }
}

/** Solid surface + 1 dp hairline, radius 16. */
@Composable
fun SettingsCard(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .enterRise(0)
            .clip(RoundedCornerShape(16.dp))
            .background(GpsSurface)
            .border(1.dp, GpsLine, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) { content() }
}

@Composable
fun CardDivider() {
    HorizontalDivider(color = GpsLine, thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))
}

/** Neutral rounded tile holding an icon, used at the start of settings rows. Accent only for an active state. */
@Composable
fun IconTile(icon: ImageVector, tint: Color = GpsMuted, active: Boolean = false) {
    val fg = if (active) GpsTeal else tint
    Box(
        Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(GpsSurfaceHi),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(19.dp))
    }
}

/** The one main action of a screen: solid accent pill, 48 dp minimum height. */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null, enabled: Boolean = true) {
    val tick = rememberTick()
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = { tick(); onClick() },
        enabled = enabled,
        shape = RoundedCornerShape(50),
        color = if (enabled) GpsTeal else GpsSurfaceHi,
        contentColor = if (enabled) GpsOnTeal else GpsMuted,
        interactionSource = interaction,
        modifier = modifier.pressScale(interaction, 0.97f).defaultMinSize(minHeight = 48.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

/** Neutral outline button for the second action. */
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val tick = rememberTick()
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = { tick(); onClick() },
        shape = RoundedCornerShape(50),
        color = androidx.compose.ui.graphics.Color.Transparent,
        contentColor = GpsSilver,
        border = BorderStroke(1.dp, GpsLineStrong),
        interactionSource = interaction,
        modifier = modifier.pressScale(interaction, 0.97f).defaultMinSize(minHeight = 48.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

/** Uppercase letter-spaced status pill: semantic colour at 14 % fill, semantic text, dot (PLAN 9). */
@Composable
fun StatusPill(text: String, color: Color, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = .14f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(text.uppercase(), color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp, maxLines = 1)
    }
}
@Composable
fun SwitchRow(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    hint: String? = null,
    icon: ImageVector? = null
) {
    val feel = rememberWizFeel()
    // The whole row toggles, not just the switch. Toggles are one of the few moments with a sound (when Sounds is on).
    val tick = rememberTick()
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = { onChange(it); feel.toggle(it) })
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            IconTile(icon)
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(label, color = GpsSilver, style = MaterialTheme.typography.bodyLarge)
            if (hint != null) {
                Text(hint, color = GpsMuted, style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = GpsOnTeal,
                checkedTrackColor = GpsTeal,
                checkedBorderColor = GpsTeal,
                uncheckedThumbColor = GpsMuted,
                uncheckedTrackColor = GpsSurfaceHi,
                uncheckedBorderColor = GpsLineStrong
            )
        )
    }
}

/** A labelled group of options: label (with optional icon) above a wrap of pill chips. */
@Composable
fun <T> OptionGroup(
    label: String,
    options: List<Pair<String, T>>,
    selected: T,
    icon: ImageVector? = null,
    onSelect: (T) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                IconTile(icon)
                Spacer(Modifier.width(14.dp))
            }
            Text(label, color = GpsSilver, style = MaterialTheme.typography.bodyLarge)
        }
        Spacer(Modifier.size(10.dp))
        ChipRow(options, selected, onSelect)
    }
}

@Composable
fun <T> ChipRow(options: List<Pair<String, T>>, selected: T, onSelect: (T) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (label, value) ->
            PillChip(label, value == selected) { onSelect(value) }
        }
    }
}

/** Selected = accent 12 % fill + 1 dp accent 45 % border + accent text + check. Unselected = surfaceHi + hairline. Never solid. */
@Composable
fun PillChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val tick = rememberTick()
    val accent = GpsTeal
    val bg by animateColorAsState(if (selected) accent.copy(alpha = .12f) else GpsSurfaceHi, tween(160), label = "chipBg")
    val fg by animateColorAsState(if (selected) accent else GpsMuted, tween(160), label = "chipFg")
    val edge by animateColorAsState(if (selected) accent.copy(alpha = .45f) else GpsLine, tween(160), label = "chipEdge")
    val interaction = remember { MutableInteractionSource() }
    val check by animateFloatAsState(
        if (selected) 1f else 0f,
        spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
        label = "chipCheck"
    )
    Surface(
        onClick = { tick(); onClick() },
        shape = RoundedCornerShape(50),
        color = bg,
        contentColor = fg,
        border = BorderStroke(1.dp, edge),
        interactionSource = interaction,
        modifier = Modifier.pressScale(interaction, 0.95f).defaultMinSize(minHeight = 40.dp)
    ) {
        Row(
            Modifier.padding(start = if (selected) 10.dp else 14.dp, end = 14.dp, top = 9.dp, bottom = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer {
                            scaleX = check
                            scaleY = check
                            alpha = check.coerceIn(0f, 1f)
                        }
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}