package com.wizlabs.gpscamera

import com.wizlabs.gpscamera.ui.Icons
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.wizlabs.gpscamera.engine.IrisBrain
import com.wizlabs.gpscamera.engine.IrisEvent
import com.wizlabs.gpscamera.ui.mascot.Iris
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.launch

/**
 * First-run walkthrough, value first (3 pages, Skip on every page):
 * 1 proof of place and time (a real stamped sample), 2 choose your style (Full / Compact / Geotag only, sets the default),
 * 3 the permission rationale (PLAN §5.4), then the GPS gate. After the gate the camera is one tap from the first photo.
 */
@Composable
fun Onboarding(repo: SettingsRepo, onDone: () -> Unit) {
    val pages = 3
    val pager = rememberPagerState(pageCount = { pages })
    val scope = rememberCoroutineScope()
    val last = pager.currentPage == pages - 1
    val context = androidx.compose.ui.platform.LocalContext.current
    val permissions = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { onDone() }

    // Idle on a page: 20 s makes Iris curious, 40 s sleepy. Any touch or page change starts over.
    var idle by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    androidx.compose.runtime.LaunchedEffect(pager.currentPage, MotionIdle.touches) {
        idle = 0
        while (true) { kotlinx.coroutines.delay(1000); idle++ }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(GpsBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onDone) { Text(stringResource(R.string.ob_skip), color = GpsMuted) }
        }
        HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { index ->
            val iris = IrisBrain.react(IrisEvent.Onboarding(index, if (index == pager.currentPage) idle else 0))
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Iris(iris.expression, iris.action, 120.dp, lookY = 1f, staticFallback = false)
                Spacer(Modifier.height(16.dp))
                when (index) {
                    0 -> SampleStampPhoto(Modifier.padding(horizontal = 4.dp), description = stringResource(R.string.ob_sample_description))
                    1 -> StampLayoutPicker(
                        options = listOf(
                            StampTemplate.FULL to stringResource(StampTemplate.FULL.labelRes),
                            StampTemplate.COMPACT to stringResource(StampTemplate.COMPACT.labelRes),
                            StampTemplate.NONE to stringResource(R.string.stamp_none_chip)
                        ),
                        settings = repo.settings,
                        noneBadge = stringResource(R.string.gps_in_file)
                    ) { v -> repo.update { it.copy(template = v) } }
                    else -> OnboardPermissionDemo()
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    stringResource(when (index) { 0 -> R.string.ob1_title; 1 -> R.string.ob2_title; else -> R.string.ob3_title }),
                    color = GpsSilver,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() }
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    stringResource(when (index) { 0 -> R.string.ob1_body; 1 -> R.string.ob2_body; else -> R.string.ob3_body }),
                    color = GpsMuted,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(pages) { i ->
                Box(
                    Modifier
                        .padding(horizontal = 4.dp)
                        .size(width = if (i == pager.currentPage) 22.dp else 8.dp, height = 8.dp)
                        .clip(CircleShape)
                        .background(if (i == pager.currentPage) GpsTeal else GpsLine)
                )
            }
        }
        Button(
            onClick = {
                if (last) permissions.launch(
                    arrayOf(
                        android.Manifest.permission.ACCESS_FINE_LOCATION,
                        android.Manifest.permission.ACCESS_COARSE_LOCATION,
                        android.Manifest.permission.CAMERA
                    )
                ) else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GpsTeal, contentColor = GpsOnTeal),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(top = 8.dp).height(54.dp)
        ) {
            Text(
                if (last) stringResource(R.string.ob_allow) else stringResource(R.string.ob_next),
                style = MaterialTheme.typography.titleSmall, fontSize = 16.sp
            )
        }
        if (last) {
            TextButton(onClick = onDone, modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                Text(stringResource(R.string.ob_not_now), color = GpsMuted)
            }
        } else Spacer(Modifier.height(48.dp))
        Spacer(Modifier.height(8.dp))
    }
}

/** Permission rationale card (PLAN §5.4): what we ask for, why, and that photos stay on the phone. */
@Composable
private fun OnboardPermissionDemo() {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(GpsSurface).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Place, contentDescription = null, tint = GpsTeal, modifier = Modifier.size(22.dp))
            Spacer(Modifier.size(12.dp))
            Text(stringResource(R.string.ob_perm_location), color = GpsSilver, style = MaterialTheme.typography.bodyLarge)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = GpsTeal, modifier = Modifier.size(22.dp))
            Spacer(Modifier.size(12.dp))
            Text(stringResource(R.string.ob_perm_camera), color = GpsSilver, style = MaterialTheme.typography.bodyLarge)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Shield, contentDescription = null, tint = GpsTeal, modifier = Modifier.size(22.dp))
            Spacer(Modifier.size(12.dp))
            Text(stringResource(R.string.ob_perm_private), color = GpsMuted, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
