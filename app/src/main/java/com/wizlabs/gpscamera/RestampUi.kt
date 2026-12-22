@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.wizlabs.gpscamera

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wizlabs.gpscamera.engine.Slot
import com.wizlabs.gpscamera.ui.motion.rememberWizFeel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

/**
 * Batch re-stamp flow, shown over the gallery after the system photo picker returns:
 * options -> progress (cancel) -> result. Originals are never changed; copies go to Pictures/Wiz GPS Camera/Re-stamped.
 */
@Composable
fun RestampFlow(
    uris: List<Uri>,
    repo: SettingsRepo,
    projects: ProjectStore,
    location: LocationEngine?,
    onFinished: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val feel = rememberWizFeel()
    val s = repo.settings
    var template by remember { mutableStateOf(if (s.template == StampTemplate.NONE) StampTemplate.FULL else s.template) }
    var time by remember { mutableStateOf(BatchRestamp.TimeSource.PHOTO) }
    var place by remember { mutableStateOf(BatchRestamp.PlaceSource.CURRENT) }
    var placeText by remember { mutableStateOf("") }
    var progress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var summary by remember { mutableStateOf<BatchRestamp.Summary?>(null) }
    var lowSpace by remember { mutableStateOf(false) }
    val cancel = remember { AtomicBoolean(false) }
    val count = uris.size.coerceAtMost(BatchRestamp.MAX_PHOTOS)

    fun start() {
        if (!BatchRestamp.enoughSpace(count, BatchRestamp.freeBytes(context))) { lowSpace = true; return }
        cancel.set(false)
        progress = 0 to count
        scope.launch {
            val opts = BatchRestamp.Options(template, time, place, BatchRestamp.cleanPlace(placeText))
            val project = projects.byId(s.projectId)
            val fix = location?.fix
            val curAddress = location?.address
            val resolver = AddressResolver(context)
            var misses = 0
            val result = withContext(Dispatchers.IO) {
                val logo = LogoStore.load(context)
                BatchRestamp.run(
                    context, uris, opts, s, fix?.lat, fix?.lon, curAddress, logo, project,
                    addressFor = { lat, lon ->
                        // Offline or slow geocoder: after 3 misses stop asking, the rest get coordinates only.
                        if (misses >= 3) null else {
                            val text = kotlinx.coroutines.runBlocking {
                                withTimeoutOrNull(3500) {
                                    suspendCancellableCoroutine<String?> { c -> resolver.lookup(lat, lon) { t, _ -> if (c.isActive) c.resume(t) } }
                                }
                            }
                            if (text == null) misses++
                            text
                        }
                    },
                    cancelled = { cancel.get() },
                    onProgress = { d, t -> progress = d to t }
                )
            }
            progress = null
            summary = result
            if (result.saved > 0) { feel.play(Slot.EXPORT_DONE); onFinished() }
        }
    }

    val sum = summary
    when {
        sum != null -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = GpsSurface,
            title = { Text(stringResource(if (sum.cancelled) R.string.restamp_stopped else R.string.restamp_done_title)) },
            text = {
                Column {
                    Text(pluralStringResource(R.plurals.restamp_saved, sum.saved, sum.saved), color = GpsSilver)
                    if (sum.failed > 0) {
                        Spacer(Modifier.height(6.dp))
                        Text(pluralStringResource(R.plurals.restamp_failed, sum.failed, sum.failed), color = GpsWarning, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.restamp_where, sum.folder), color = GpsMuted, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.done), color = GpsTeal) } }
        )
        progress != null -> {
            val p = progress!!
            AlertDialog(
                onDismissRequest = {},
                containerColor = GpsSurface,
                confirmButton = {},
                dismissButton = { TextButton(onClick = { cancel.set(true) }) { Text(stringResource(R.string.zip_cancel), color = GpsMuted) } },
                text = {
                    Column {
                        Text(stringResource(R.string.restamp_progress, (p.first + 1).coerceAtMost(p.second), p.second), color = GpsSilver, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(progress = { BatchRestamp.fraction(p.first, p.second) }, color = GpsTeal, trackColor = GpsSurfaceHi, modifier = Modifier.fillMaxWidth())
                    }
                }
            )
        }
        lowSpace -> AlertDialog(
            onDismissRequest = { lowSpace = false },
            containerColor = GpsSurface,
            title = { Text(stringResource(R.string.restamp_low_space_title)) },
            text = { Text(stringResource(R.string.restamp_low_space_body, (BatchRestamp.neededBytes(count) / (1024 * 1024)).toInt()), color = GpsMuted) },
            confirmButton = { TextButton(onClick = { lowSpace = false }) { Text(stringResource(R.string.done), color = GpsTeal) } }
        )
        else -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = GpsSurface,
            title = { Text(stringResource(R.string.restamp_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        pluralStringResource(R.plurals.photos_count, count, count) + " · " + stringResource(R.string.restamp_copies_note),
                        color = GpsMuted, style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.restamp_template), color = GpsSilver, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(StampTemplate.FULL, StampTemplate.COMPACT, StampTemplate.TEXT_ONLY).forEach {
                            PillChip(stringResource(it.labelRes), template == it) { template = it }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.restamp_time), color = GpsSilver, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillChip(stringResource(R.string.restamp_time_photo), time == BatchRestamp.TimeSource.PHOTO) { time = BatchRestamp.TimeSource.PHOTO }
                        PillChip(stringResource(R.string.restamp_time_now), time == BatchRestamp.TimeSource.NOW) { time = BatchRestamp.TimeSource.NOW }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.restamp_place), color = GpsSilver, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillChip(stringResource(R.string.restamp_place_photo), place == BatchRestamp.PlaceSource.PHOTO) { place = BatchRestamp.PlaceSource.PHOTO }
                        PillChip(stringResource(R.string.restamp_place_current), place == BatchRestamp.PlaceSource.CURRENT) { place = BatchRestamp.PlaceSource.CURRENT }
                        PillChip(stringResource(R.string.restamp_place_none), place == BatchRestamp.PlaceSource.NONE) { place = BatchRestamp.PlaceSource.NONE }
                    }
                    if (place == BatchRestamp.PlaceSource.PHOTO) {
                        Spacer(Modifier.height(6.dp))
                        Text(stringResource(R.string.restamp_place_hint), color = GpsMuted, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = placeText,
                        onValueChange = { placeText = it.take(BatchRestamp.MAX_PLACE_CHARS) },
                        singleLine = true,
                        label = { Text(stringResource(R.string.restamp_place_text)) },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GpsTeal, unfocusedBorderColor = GpsLine, cursorColor = GpsTeal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.restamp_not_verified), color = GpsMuted, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { start() }) { Text(stringResource(R.string.restamp_start), color = GpsTeal) } },
            dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.zip_cancel), color = GpsMuted) } }
        )
    }
}
