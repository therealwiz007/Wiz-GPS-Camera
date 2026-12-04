package com.wizlabs.gpscamera

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** A landscape "photo" drawn in code (no bitmap asset), used behind sample stamps. */
@Composable
fun SampleScene(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFF7C46C), Color(0xFFD9774A), Color(0xFF4A2632))))) {
        drawCircle(Color(0x55FFF4C2), radius = size.minDimension * .10f, center = Offset(size.width * .78f, size.height * .22f))
        val far = Path().apply {
            moveTo(0f, size.height * .62f); lineTo(size.width * .22f, size.height * .42f); lineTo(size.width * .40f, size.height * .58f)
            lineTo(size.width * .62f, size.height * .36f); lineTo(size.width, size.height * .60f)
            lineTo(size.width, size.height); lineTo(0f, size.height); close()
        }
        drawPath(far, Color(0xFF8A4448))
        val near = Path().apply {
            moveTo(0f, size.height * .78f); lineTo(size.width * .35f, size.height * .64f); lineTo(size.width * .70f, size.height * .76f)
            lineTo(size.width, size.height * .68f); lineTo(size.width, size.height); lineTo(0f, size.height); close()
        }
        drawPath(near, Color(0xFF3A2029))
    }
}

/** Demo data for onboarding and store art. A made-up public place, not the user's. */
fun demoStampData(): StampData = StampData(
    lat = 12.97565, lon = 77.60712, accuracyM = 4f, fixAgeS = 2, altitudeM = 913.0, speedKmh = 0f,
    headingDeg = 42f, headingTrue = true,
    address = "MG Road, Bengaluru, Karnataka 560001, India", addressCached = false, weather = null,
    plusCode = PlusCode.encode(12.97565, 77.60712),
    timeMs = 1_764_146_400_000L, timeStatus = TimeSync.Status.NETWORK, clockDeviationMs = 0L,
    mock = false, note = "", photoId = "WGC-7K2Q9D", projectName = "Site visit"
)

/** The sample scene with the real [StampRenderer] stamp on it (rendered once, off the main thread). */
@Composable
fun SampleStampPhoto(
    modifier: Modifier = Modifier,
    corner: Dp = 22.dp,
    settings: AppSettings = AppSettings(),
    ratio: Float = 3f / 2f,
    description: String? = null
) {
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(settings.template, settings.style, settings.accent, settings.opacity, settings.position, settings.textScale) {
        bitmap = withContext(Dispatchers.Default) {
            val h = 600
            val b = Bitmap.createBitmap((h * ratio).toInt(), h, Bitmap.Config.ARGB_8888)
            StampRenderer.draw(android.graphics.Canvas(b), b.width, b.height, demoStampData(), settings, null, null)
            b
        }
    }
    Box(modifier.fillMaxWidth().aspectRatio(ratio).clip(RoundedCornerShape(corner))) {
        SampleScene()
        bitmap?.let {
            Image(it.asImageBitmap(), contentDescription = description, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
        }
    }
}

/**
 * Layout picker with a live mini preview per choice: the real [StampRenderer] on the sample scene, using the user's current
 * style, accent and opacity, so what they pick is what they get. "No stamp" shows the bare scene with a "GPS in file" badge.
 */
@Composable
fun StampLayoutPicker(
    options: List<Pair<StampTemplate, String>>,
    settings: AppSettings,
    noneBadge: String,
    onSelect: (StampTemplate) -> Unit
) {
    androidx.compose.foundation.layout.Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (template, label) ->
            val picked = settings.template == template
            val tick = rememberTick()
            androidx.compose.foundation.layout.Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .border(if (picked) 2.dp else 1.dp, if (picked) GpsTeal else GpsLine, RoundedCornerShape(14.dp))
                    .background(if (picked) GpsTeal.copy(alpha = .08f) else GpsSurface)
                    .selectable(selected = picked, role = androidx.compose.ui.semantics.Role.RadioButton) { tick(); onSelect(template) }
                    .padding(6.dp),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                Box {
                    SampleStampPhoto(corner = 8.dp, settings = settings.copy(template = template), ratio = 4f / 5f)
                    if (template == StampTemplate.NONE) {
                        androidx.compose.material3.Text(
                            noneBadge, color = GpsOnTeal, fontSize = 9.sp,
                            modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter).padding(bottom = 6.dp)
                                .clip(RoundedCornerShape(50)).background(GpsTeal).padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                androidx.compose.foundation.layout.Spacer(Modifier.height(6.dp))
                androidx.compose.material3.Text(
                    label, color = if (picked) GpsTeal else GpsSilver, fontSize = 11.sp, lineHeight = 13.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 3
                )
            }
        }
    }
}
