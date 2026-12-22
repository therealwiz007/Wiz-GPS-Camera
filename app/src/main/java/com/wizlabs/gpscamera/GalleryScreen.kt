@file:OptIn(ExperimentalFoundationApi::class)

package com.wizlabs.gpscamera

import com.wizlabs.gpscamera.ui.Icons
import com.wizlabs.gpscamera.engine.Action
import com.wizlabs.gpscamera.engine.Expression
import com.wizlabs.gpscamera.ui.mascot.Iris
import com.wizlabs.gpscamera.ui.mascot.irisText
import com.wizlabs.gpscamera.engine.IrisBrain
import com.wizlabs.gpscamera.engine.IrisEvent
import com.wizlabs.gpscamera.engine.IrisState
import com.wizlabs.gpscamera.engine.Slot
import com.wizlabs.gpscamera.ui.motion.rememberWizFeel
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import kotlinx.coroutines.delay

import android.app.RecoverableSecurityException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.text.format.Formatter
import android.util.Size
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.launch
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date

data class PhotoItem(
    val id: Long,
    val uri: Uri,
    val name: String,
    val dateMs: Long,
    val sizeBytes: Long,
    val width: Int,
    val height: Int
)

private object VerifyCache {
    val map = HashMap<String, Integrity.Result>()
}

fun loadPhotos(context: Context): List<PhotoItem> {
    val out = ArrayList<PhotoItem>()
    val projection = arrayOf(
        MediaStore.Images.Media._ID,
        MediaStore.Images.Media.DISPLAY_NAME,
        MediaStore.Images.Media.DATE_TAKEN,
        MediaStore.Images.Media.DATE_ADDED,
        MediaStore.Images.Media.SIZE,
        MediaStore.Images.Media.WIDTH,
        MediaStore.Images.Media.HEIGHT
    )
    context.contentResolver.query(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        projection,
        "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ?",
        arrayOf("Pictures/Wiz GPS Camera%"),
        "${MediaStore.Images.Media.DATE_ADDED} DESC"
    )?.use { c ->
        val iId = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
        val iName = c.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
        val iTaken = c.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)
        val iAdded = c.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
        val iSize = c.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
        val iW = c.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
        val iH = c.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
        while (c.moveToNext()) {
            val id = c.getLong(iId)
            val taken = c.getLong(iTaken)
            out.add(
                PhotoItem(
                    id = id,
                    uri = android.content.ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id),
                    name = c.getString(iName) ?: "photo.jpg",
                    dateMs = if (taken > 0) taken else c.getLong(iAdded) * 1000L,
                    sizeBytes = c.getLong(iSize),
                    width = c.getInt(iW),
                    height = c.getInt(iH)
                )
            )
        }
    }
    return out
}

/** Gallery filter: all photos, photos in no project (""), or one project's id. */
private const val FILTER_ALL = "*"

@Composable
fun GalleryScreen(repo: SettingsRepo, projects: ProjectStore, onBack: () -> Unit, openExport: Int = 0, location: LocationEngine? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var allItems by remember { mutableStateOf<List<PhotoItem>>(emptyList()) }
    var filter by remember { mutableStateOf(FILTER_ALL) }
    var query by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    var mapMode by remember { mutableStateOf(false) }
    var exportMenu by remember { mutableStateOf(false) }
    var exporting by remember { mutableStateOf<String?>(null) }
    var zipProgress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var reportRunning by remember { mutableStateOf(false) }
    var reportFor by remember { mutableStateOf<List<PhotoItem>?>(null) }
    val zipCancel = remember { java.util.concurrent.atomic.AtomicBoolean(false) }
    var storageError by remember { mutableStateOf<Export.LowStorageException?>(null) }
    var zipInfoShown by remember { mutableStateOf<Export.ZipInfo?>(null) }
    var shareFor by remember { mutableStateOf<ShareRequest?>(null) }
    val feel = rememberWizFeel()
    val moment = remember { Stats.takeMoment(context) }
    var moveFor by remember { mutableStateOf<List<PhotoItem>?>(null) }
    var metaVersion by remember { mutableIntStateOf(0) }
    var loaded by remember { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var viewer by remember { mutableStateOf<Int?>(null) }
    var infoFor by remember { mutableStateOf<PhotoItem?>(null) }
    var confirmDelete by remember { mutableStateOf<List<PhotoItem>?>(null) }
    var restampUris by remember { mutableStateOf<List<Uri>?>(null) }
    val restampPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(BatchRestamp.MAX_PHOTOS)) { picked ->
        if (picked.isNotEmpty()) restampUris = picked
    }

    LaunchedEffect(refresh) {
        val loadedItems = withContext(Dispatchers.IO) { loadPhotos(context) }
        allItems = loadedItems
        loaded = true
        selected = selected.intersect(loadedItems.map { it.id }.toSet())
        val v = viewer
        if (v != null && v >= loadedItems.size) viewer = if (loadedItems.isEmpty()) null else loadedItems.size - 1
    }

    // Project filter and search text (matches file name, note, address and photo ID).
    val metas = remember(allItems, metaVersion) { allItems.associate { it.id to Export.metaFor(context, it) } }
    val items = remember(allItems, metas, filter, query) {
        val q = query.trim().lowercase()
        allItems.filter { item ->
            val m = metas[item.id]
            val inFilter = when (filter) {
                FILTER_ALL -> true
                "" -> m?.projectId.isNullOrEmpty()
                else -> m?.projectId == filter
            }
            inFilter && (q.isEmpty() || listOfNotNull(item.name, m?.note, m?.address, m?.id).any { it.lowercase().contains(q) })
        }
    }

    var exportDone by remember { mutableStateOf<Triple<android.net.Uri, Export.Kind, String>?>(null) }

    // Shortcut "Export project": open this screen on the current project with the export menu showing.
    LaunchedEffect(openExport) {
        if (openExport > 0) {
            filter = repo.settings.projectId.ifEmpty { FILTER_ALL }
            exportMenu = true
        }
    }

    fun runExport(kind: Export.Kind, list: List<PhotoItem>) {
        if (list.isEmpty()) {
            Toast.makeText(context, context.getString(R.string.no_photos_to_export), Toast.LENGTH_SHORT).show()
            return
        }
        val title = when (filter) {
            FILTER_ALL -> context.getString(R.string.all_photos_title)
            "" -> context.getString(R.string.photos_without_project)
            else -> projects.byId(filter)?.name ?: context.getString(R.string.project)
        }
        exporting = context.getString(R.string.creating_export, context.getString(kind.labelRes))
        reportRunning = kind == Export.Kind.REPORT
        if (reportRunning && list.size > ReportLayout.MAX_PHOTOS) {
            Toast.makeText(context, context.getString(R.string.report_too_many, ReportLayout.MAX_PHOTOS), Toast.LENGTH_LONG).show()
        }
        zipProgress = null
        zipCancel.set(false)
        scope.launch {
            var zipInfo: Export.ZipInfo? = null
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val entries = list.map { Export.Entry(it, metas[it.id], Integrity.verify(context, it.uri, it.name)) }
                    Export.write(
                        context, kind, title, entries, repo.settings,
                        onProgress = { d, total -> if (kind == Export.Kind.ZIP || kind == Export.Kind.REPORT) zipProgress = d to total },
                        cancelled = { zipCancel.get() },
                        info = { zipInfo = it }
                    )
                }
            }
            exporting = null
            zipProgress = null
            result.onSuccess {
                zipInfoShown = zipInfo
                exportDone = Triple(it.first, kind, it.second)
                feel.play(Slot.EXPORT_DONE)
                launch { askForReview(context, "export_done") }
            }.onFailure {
                when {
                    zipCancel.get() -> Toast.makeText(context, context.getString(R.string.zip_cancelled), Toast.LENGTH_SHORT).show()
                    it is Export.LowStorageException -> storageError = it
                    else -> Toast.makeText(context, context.getString(R.string.export_failed, it.localizedMessage ?: ""), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val deleteLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        selected = emptySet()
        refresh++
    }

    fun deleteNow(list: List<PhotoItem>) {
        val uris = list.map { it.uri }
        try {
            uris.forEach { context.contentResolver.delete(it, null, null) }
            selected = emptySet()
            refresh++
        } catch (e: SecurityException) {
            // Files created by an earlier install are not ours any more: ask the user to approve.
            val sender = if (Build.VERSION.SDK_INT >= 30) {
                MediaStore.createDeleteRequest(context.contentResolver, uris).intentSender
            } else {
                (e as? RecoverableSecurityException)?.userAction?.actionIntent?.intentSender
            }
            if (sender != null) {
                deleteLauncher.launch(IntentSenderRequest.Builder(sender).build())
            } else {
                Toast.makeText(context, context.getString(R.string.delete_failed, e.localizedMessage ?: ""), Toast.LENGTH_LONG).show()
            }
        }
    }

    // The saved file itself is shared, byte for byte (nothing is re-encoded), with a place-and-time caption.
    fun share(list: List<PhotoItem>) {
        if (list.isEmpty()) return
        val countLine = context.resources.getQuantityString(R.plurals.photos_count, list.size, list.size)
        shareFor = ShareRequest(
            list.map { it.uri }, "image/jpeg",
            ShareCaption.withPromo(
                ShareCaption.forPhotos(context, list, repo.settings, countLine),
                context.getString(R.string.share_promo_line), repo.settings.sharePromo
            )
        )
    }

    BackHandler {
        when {
            viewer != null -> viewer = null
            selected.isNotEmpty() -> selected = emptySet()
            searching -> {
                searching = false
                query = ""
            }
            else -> onBack()
        }
    }

    Box(Modifier.fillMaxSize().background(GpsBg)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            // Top bar
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selected.isEmpty()) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = GpsSilver)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.gallery), color = GpsSilver, style = MaterialTheme.typography.titleLarge)
                        if (items.isNotEmpty()) {
                            Text(
                                pluralStringResource(R.plurals.photos_count, items.size, items.size),
                                color = GpsMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    IconButton(onClick = { searching = !searching; if (!searching) query = "" }) {
                        Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.search), tint = if (searching) GpsTeal else GpsSilver)
                    }
                    IconButton(onClick = { mapMode = !mapMode }) {
                        Icon(
                            if (mapMode) Icons.Filled.GridView else Icons.Filled.Map,
                            contentDescription = if (mapMode) stringResource(R.string.grid_view) else stringResource(R.string.map_view),
                            tint = GpsSilver
                        )
                    }
                    IconButton(onClick = {
                        restampPicker.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) {
                        Icon(Icons.Filled.AddPhoto, contentDescription = stringResource(R.string.restamp_action), tint = GpsSilver)
                    }
                    Box {
                        IconButton(onClick = { exportMenu = true }) {
                            Icon(Icons.Filled.Download, contentDescription = stringResource(R.string.export), tint = GpsSilver)
                        }
                        ExportMenu(exportMenu, { exportMenu = false }) { kind -> runExport(kind, items) }
                    }
                } else {
                    IconButton(onClick = { selected = emptySet() }) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.clear_selection), tint = GpsSilver)
                    }
                    Text(
                        stringResource(R.string.n_selected, selected.size),
                        color = GpsSilver,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { selected = items.map { it.id }.toSet() }) {
                        Icon(Icons.Filled.SelectAll, contentDescription = stringResource(R.string.select_all), tint = GpsSilver)
                    }
                    IconButton(onClick = { moveFor = items.filter { it.id in selected } }) {
                        Icon(Icons.AutoMirrored.Filled.DriveFileMove, contentDescription = stringResource(R.string.move_to_project), tint = GpsSilver)
                    }
                    Box {
                        IconButton(onClick = { exportMenu = true }) {
                            Icon(Icons.Filled.Download, contentDescription = stringResource(R.string.export), tint = GpsSilver)
                        }
                        ExportMenu(exportMenu, { exportMenu = false }) { kind ->
                            val list = items.filter { it.id in selected }
                            if (kind == Export.Kind.REPORT) reportFor = list else runExport(kind, list)
                        }
                    }
                    IconButton(onClick = { share(items.filter { it.id in selected }) }) {
                        Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.share_title), tint = GpsTeal)
                    }
                    IconButton(onClick = { confirmDelete = items.filter { it.id in selected } }) {
                        Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete), tint = GpsError)
                    }
                }
            }

            if (searching) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = GpsMuted) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GpsTeal,
                        unfocusedBorderColor = GpsLine,
                        cursorColor = GpsTeal
                    ),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)
                )
            }
            if (projects.projects.isNotEmpty()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val chips = listOf(FILTER_ALL to stringResource(R.string.all), "" to stringResource(R.string.no_project)) +
                        projects.projects.sortedByDescending { it.createdMs }.map { it.id to it.name }
                    chips.forEach { (id, label) -> PillChip(label, filter == id) { filter = id } }
                    if (filter != FILTER_ALL && filter != "" && items.isNotEmpty()) {
                        PillChip(stringResource(R.string.export_zip_project), false) { runExport(Export.Kind.ZIP, items) }
                        PillChip(stringResource(R.string.kind_report), false) { reportFor = items }
                    }
                }
            }

            if (loaded && items.isNotEmpty() && mapMode) {
                GpsDarkScope { PhotoMap(items, metas, projects) { item -> viewer = items.indexOf(item) } }
            } else if (loaded && allItems.isNotEmpty() && items.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.no_photos_match), color = GpsMuted, style = MaterialTheme.typography.bodyLarge)
                }
            } else if (loaded && items.isEmpty()) {
                Column(
                    Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    var idleSec by remember { mutableIntStateOf(0) }
                    LaunchedEffect(Unit) { while (true) { delay(1000); idleSec++ } }
                    val emptyIris = IrisBrain.react(IrisEvent.GalleryEmpty(idleSec))
                    Box(Modifier.enterRise(0)) { Iris(emptyIris.expression, emptyIris.action, 48.dp, staticFallback = true) }
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.no_photos_yet), color = GpsSilver, style = MaterialTheme.typography.titleLarge, modifier = Modifier.enterRise(1))
                    Spacer(Modifier.height(6.dp))
                    Text(
                        stringResource(R.string.no_photos_body),
                        color = GpsMuted,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(22.dp))
                    PrimaryButton(stringResource(R.string.take_photo), onBack, icon = Icons.Filled.CameraAlt)
                }
            } else {
                val groups = remember(items) { groupByDay(items, context) }
                if (moment != null) MomentBanner(IrisBrain.react(moment))
                if (selected.isEmpty() && items.isNotEmpty()) {
                    Text(
                        stringResource(R.string.gallery_tip),
                        color = GpsMuted,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 18.dp, bottom = 4.dp)
                    )
                }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 108.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    groups.forEachIndexed { groupIndex, (label, dayItems) ->
                        // Native ad slot after the 1st and 5th day group. Not composed at all while ads are off.
                        if (AdsSetup.ENABLED && items.size >= 6 && selected.isEmpty() && (groupIndex == 1 || groupIndex == 5)) {
                            item(key = "ad_$groupIndex", span = { GridItemSpan(maxLineSpan) }) { AdSlot("gallery") }
                        }
                        item(key = "h_$label", span = { GridItemSpan(maxLineSpan) }) {
                            Text(
                                label,
                                color = GpsSilver,
                                style = MonoBody,
                                modifier = Modifier.padding(start = 4.dp, top = 14.dp, bottom = 4.dp)
                            )
                        }
                        items(dayItems, key = { it.id }) { item ->
                            PhotoCell(
                                item = item,
                                isSelected = item.id in selected,
                                onClick = {
                                    if (selected.isNotEmpty()) {
                                        selected = if (item.id in selected) selected - item.id else selected + item.id
                                    } else {
                                        viewer = items.indexOf(item)
                                    }
                                },
                                onLongClick = {
                                    selected = if (item.id in selected) selected - item.id else selected + item.id
                                }
                            )
                        }
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Spacer(Modifier.navigationBarsPadding())
                    }
                }
            }
        }

        val start = viewer
        if (start != null && items.isNotEmpty()) {
            GpsDarkScope { Viewer(
                items = items,
                startIndex = start.coerceIn(0, items.size - 1),
                onClose = { viewer = null },
                onShare = { share(listOf(it)) },
                onDelete = { confirmDelete = listOf(it) },
                onInfo = { infoFor = it }
            ) }
        }
    }

    confirmDelete?.let { list ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text(pluralStringResource(R.plurals.delete_photos_title, list.size, list.size)) },
            text = { Text(stringResource(R.string.delete_photo_body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = null
                    deleteNow(list)
                }) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text(stringResource(R.string.cancel)) } }
        )
    }

    infoFor?.let { item -> InfoDialog(item, repo.settings, projects) { infoFor = null } }

    moveFor?.let { list ->
        ProjectPickerDialog(
            projects = projects,
            selectedId = "\u0000",
            title = pluralStringResource(R.plurals.move_photos_title, list.size, list.size),
            onSelect = { id ->
                moveFor = null
                scope.launch {
                    withContext(Dispatchers.IO) { movePhotos(context, list, projects.byId(id)) }
                    selected = emptySet()
                    metaVersion++
                    refresh++
                }
            },
            onDismiss = { moveFor = null }
        )
    }

    exportDone?.let { (uri, kind, name) ->
        AlertDialog(
            onDismissRequest = { exportDone = null },
            containerColor = GpsSurface,
            confirmButton = {
                TextButton(onClick = {
                    exportDone = null
                    shareFor = ShareRequest(
                        listOf(uri), kind.mime, ShareCaption.build(null, null, null, ShareCaption.timeText(System.currentTimeMillis(), repo.settings), name),
                        fileName = name
                    )
                }) { Text(stringResource(R.string.share_generic), color = GpsTeal) }
            },
            dismissButton = { TextButton(onClick = { exportDone = null }) { Text(stringResource(R.string.done), color = GpsMuted) } },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val doneIris = IrisBrain.react(if (kind == Export.Kind.ZIP) IrisEvent.ZipDone else IrisEvent.ExportDone)
                    Iris(doneIris.expression, doneIris.action, 40.dp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(irisText(doneIris) ?: "", color = GpsSilver, style = MaterialTheme.typography.titleSmall)
                        Text(name, color = GpsMuted, style = MonoSmall, maxLines = 2)
                        zipInfoShown?.takeIf { kind == Export.Kind.ZIP }?.let { z ->
                            Text(
                                pluralStringResource(R.plurals.photos_count, z.photos, z.photos) + " · " + Formatter.formatShortFileSize(context, z.bytes),
                                color = GpsMuted, style = MonoSmall
                            )
                            if (!z.pdfIncluded && z.photos > Export.ZIP_PDF_MAX) Text(stringResource(R.string.zip_pdf_skipped), color = GpsWarning, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        )
    }

    exporting?.let { msg ->
        AlertDialog(
            onDismissRequest = {},
            containerColor = GpsSurface,
            confirmButton = {},
            dismissButton = if (zipProgress != null) ({
                TextButton(onClick = { zipCancel.set(true) }) { Text(stringResource(R.string.zip_cancel), color = GpsMuted) }
            }) else null,
            text = {
                val zp = zipProgress
                if (zp != null) {
                    Column {
                        Text(stringResource(if (reportRunning) R.string.report_progress else R.string.zip_packing, zp.first, zp.second), color = GpsSilver, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { if (zp.second == 0) 0f else zp.first.toFloat() / zp.second },
                            color = GpsTeal, trackColor = GpsSurfaceHi, modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = GpsTeal, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(16.dp))
                    Text(msg)
                }
            }
        )
    }

    restampUris?.let { picked ->
        RestampFlow(picked, repo, projects, location, onFinished = { refresh++ }, onDismiss = { restampUris = null })
    }

    reportFor?.let { list ->
        ReportOptionsDialog(
            count = list.size,
            initial = ReportOptions(repo.settings.reportPerPage, repo.settings.preparedBy),
            onDismiss = { reportFor = null },
            onCreate = { o ->
                reportFor = null
                repo.update { it.copy(reportPerPage = o.photosPerPage, preparedBy = o.preparedBy.trim()) }
                runExport(Export.Kind.REPORT, list)
            }
        )
    }

    storageError?.let { err ->
        AlertDialog(
            onDismissRequest = { storageError = null },
            containerColor = GpsSurface,
            title = { Text(stringResource(R.string.zip_error_storage_title)) },
            text = { Text(stringResource(R.string.zip_error_storage_body, Formatter.formatShortFileSize(context, err.neededBytes))) },
            confirmButton = {
                TextButton(onClick = {
                    storageError = null
                    runCatching { context.startActivity(Intent(android.provider.Settings.ACTION_INTERNAL_STORAGE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }) { Text(stringResource(R.string.free_up_space), color = GpsTeal) }
            },
            dismissButton = { TextButton(onClick = { storageError = null }) { Text(stringResource(R.string.close), color = GpsMuted) } }
        )
    }

    shareFor?.let { req -> ShareDialog(req) { shareFor = null } }
}

/** What to hand to the share dialog: files, their type and the caption text. */
data class ShareRequest(val uris: List<Uri>, val mime: String, val caption: String, val fileName: String? = null)

/** "Share with location": WhatsApp first when installed (the caption rides along), else the system chooser. */
@Composable
private fun ShareDialog(req: ShareRequest, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val whatsapp = remember { QuickShare.whatsappPackage(context) }
    val chooserTitle = stringResource(R.string.share_title)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GpsSurface,
        title = { Text(stringResource(R.string.share_title)) },
        text = {
            Column {
                if (req.caption.isNotBlank()) Text(req.caption, color = GpsMuted, style = MonoSmall, maxLines = 14)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.share_note), color = GpsMuted, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(shape = RoundedCornerShape(12.dp), onClick = {
                onDismiss()
                if (whatsapp == null || !QuickShare.sendWhatsApp(context, req.uris, req.mime, req.caption)) {
                    QuickShare.chooser(context, req.uris, req.mime, req.caption, chooserTitle)
                }
            }) { Text(if (whatsapp != null) stringResource(R.string.share_whatsapp) else stringResource(R.string.share_generic)) }
        },
        dismissButton = {
            if (whatsapp != null) TextButton(onClick = {
                onDismiss()
                QuickShare.chooser(context, req.uris, req.mime, req.caption, chooserTitle)
            }) { Text(stringResource(R.string.share_more), color = GpsMuted) }
        }
    )
}

/** One-time moment in the gallery: first photo, then every 10th (Iris never sits on the camera screen). */
@Composable
private fun MomentBanner(state: IrisState) {
    var visible by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(7000); visible = false }
    if (!visible) return
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(GpsSurface)
            .clickable { visible = false }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 5.0.0: a neutral check, not the mascot (no face on the work path).
        Icon(Icons.Filled.Check, contentDescription = null, tint = GpsSuccess, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        Text(irisText(state) ?: "", color = GpsSilver, style = MaterialTheme.typography.titleSmall)
    }
}

/** Re-files photos and, where Android allows it, moves the files into the project's folder. */
private fun movePhotos(context: Context, list: List<PhotoItem>, project: Project?) {
    PhotoMetaStore.move(context, list.map { it.name }, project?.id ?: "")
    val path = "Pictures/Wiz GPS Camera" + (project?.let { "/" + ProjectStore.folderName(it.name) } ?: "")
    list.forEach { item ->
        // Only works for files this install created; others simply stay where they are.
        runCatching {
            val v = android.content.ContentValues().apply { put(MediaStore.Images.Media.RELATIVE_PATH, path) }
            context.contentResolver.update(item.uri, v, null, null)
        }
    }
}

@Composable
private fun ExportMenu(expanded: Boolean, onDismiss: () -> Unit, onPick: (Export.Kind) -> Unit) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss, containerColor = GpsSurfaceHi) {
        Export.Kind.values().forEach { kind ->
            DropdownMenuItem(text = { Text(stringResource(kind.labelRes)) }, onClick = {
                onDismiss()
                onPick(kind)
            })
        }
    }
}

/** All photos with a location as pins on a map; tapping a pin opens that photo. */
@Composable
private fun PhotoMap(items: List<PhotoItem>, metas: Map<Long, PhotoMeta?>, projects: ProjectStore, onOpen: (PhotoItem) -> Unit) {
    val located = items.mapNotNull { item ->
        val m = metas[item.id]
        if (m?.lat != null && m.lon != null) Triple(item, m, GeoPoint(m.lat, m.lon)) else null
    }
    if (located.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.map_none), color = GpsMuted, style = MaterialTheme.typography.bodyLarge)
        }
        return
    }
    val openRef = rememberUpdatedState(onOpen)
    AndroidView(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 12.dp, end = 12.dp, top = 6.dp)
            .navigationBarsPadding()
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(20.dp)),
        factory = { ctx ->
            Startup.awaitMap(ctx)
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            }
        },
        update = { map ->
            map.overlays.clear()
            located.forEach { (item, m, point) ->
                map.overlays.add(Marker(map).apply {
                    position = point
                    title = m.note.ifBlank { item.name }
                    snippet = m.address?.replace("\n", " ")
                    icon = MapPin.drawable(map.context, GpsDataHex[(projects.projects.indexOfFirst { it.id == m.projectId }.coerceAtLeast(0)) % GpsDataHex.size])
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    setOnMarkerClickListener { _, _ ->
                        openRef.value(item)
                        true
                    }
                })
            }
            map.post {
                val box = BoundingBox.fromGeoPointsSafe(located.map { it.third })
                // One photo, or several taken at the same spot: a zero-size box would zoom out to the whole world.
                if (located.size == 1 || (box.latitudeSpan < 0.0005 && box.longitudeSpan < 0.0005)) {
                    map.controller.setZoom(17.0)
                    map.controller.setCenter(box.centerWithDateLine)
                } else {
                    map.zoomToBoundingBox(box.increaseByScale(1.3f), false, 64)
                    if (map.zoomLevelDouble > 18.0) map.controller.setZoom(18.0)
                }
            }
            map.invalidate()
        },
        onRelease = { it.onDetach() }
    )
}

@Composable
private fun verifyState(item: PhotoItem): Integrity.Result? {
    val context = LocalContext.current
    val state by produceState<Integrity.Result?>(null, item.id, item.sizeBytes) {
        val key = "${item.id}:${item.sizeBytes}"
        val hit = VerifyCache.map[key]
        value = hit ?: withContext(Dispatchers.IO) {
            Integrity.verify(context, item.uri, item.name)
        }.also { VerifyCache.map[key] = it }
    }
    return state
}

@Composable
private fun PhotoCell(item: PhotoItem, isSelected: Boolean, onClick: () -> Unit, onLongClick: () -> Unit) {
    val context = LocalContext.current
    val thumb by produceState<Bitmap?>(null, item.id) {
        value = withContext(Dispatchers.IO) {
            runCatching { context.contentResolver.loadThumbnail(item.uri, Size(320, 320), null) }.getOrNull()
        }
    }
    val verify = verifyState(item)
    val inset by animateFloatAsState(if (isSelected) 0.88f else 1f, tween(160), label = "cellInset")
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(if (isSelected) GpsTeal.copy(alpha = .18f) else GpsSurface)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Box(Modifier.fillMaxSize().scale(inset).clip(shape)) {
            thumb?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = item.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
        VerifyBadge(verify, Modifier.align(Alignment.BottomEnd).padding(6.dp))
        if (isSelected) {
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(GpsTeal),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Check, contentDescription = stringResource(R.string.selected_cd), tint = GpsOnTeal, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun VerifyBadge(result: Integrity.Result?, modifier: Modifier = Modifier) {
    val (icon, tint, label) = when (result) {
        Integrity.Result.VERIFIED -> Triple(Icons.Filled.Verified, GpsSuccess, stringResource(R.string.verified_original))
        Integrity.Result.MODIFIED -> Triple(Icons.Filled.Warning, GpsWarning, stringResource(R.string.edited))
        Integrity.Result.LEDGER_TAMPERED -> Triple(Icons.Filled.Warning, GpsError, stringResource(R.string.modified))
        else -> return
    }
    Box(
        modifier.size(22.dp).clip(CircleShape).background(Color(0xB30B0F12)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(15.dp))
    }
}

/** Verification as a readable chip for the full-screen viewer. */
@Composable
private fun VerifyChip(result: Integrity.Result?, modifier: Modifier = Modifier) {
    val (icon, tint, label) = when (result) {
        Integrity.Result.VERIFIED -> Triple(Icons.Filled.Verified, GpsSuccess, stringResource(R.string.verified_original))
        Integrity.Result.MODIFIED -> Triple(Icons.Filled.Warning, GpsWarning, stringResource(R.string.edited_after_capture))
        Integrity.Result.LEDGER_TAMPERED -> Triple(Icons.Filled.Warning, GpsError, stringResource(R.string.record_tampered))
        else -> return
    }
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xB30B0F12))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = Color.White, style = MaterialTheme.typography.labelMedium)
    }
}

/** "Today", "Yesterday" or a full date, newest first, keeping the input order inside each day. */
private fun groupByDay(items: List<PhotoItem>, context: Context): List<Pair<String, List<PhotoItem>>> {
    val cal = Calendar.getInstance()
    fun dayKey(ms: Long): Int {
        cal.timeInMillis = ms
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }
    val today = dayKey(System.currentTimeMillis())
    val yesterday = dayKey(System.currentTimeMillis() - 86_400_000L)
    val fmt = SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault())
    val out = LinkedHashMap<String, MutableList<PhotoItem>>()
    for (item in items) {
        val k = dayKey(item.dateMs)
        val label = when (k) {
            today -> context.getString(R.string.today)
            yesterday -> context.getString(R.string.yesterday)
            else -> fmt.format(Date(item.dateMs))
        }
        out.getOrPut(label) { ArrayList() }.add(item)
    }
    return out.map { it.key to it.value }
}

@Composable
private fun Viewer(
    items: List<PhotoItem>,
    startIndex: Int,
    onClose: () -> Unit,
    onShare: (PhotoItem) -> Unit,
    onDelete: (PhotoItem) -> Unit,
    onInfo: (PhotoItem) -> Unit
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(initialPage = startIndex, pageCount = { items.size })
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            val item = items[page]
            val bmp by produceState<Bitmap?>(null, item.id) {
                value = withContext(Dispatchers.IO) { ImageUtil.decodeSampled(context, item.uri, 2048) }
            }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                val b = bmp
                if (b == null) CircularProgressIndicator(color = GpsTeal)
                else Image(
                    bitmap = b.asImageBitmap(),
                    contentDescription = item.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
        }
        val current = items[pagerState.currentPage.coerceIn(0, items.size - 1)]
        val verify = verifyState(current)
        Row(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xCC000000), Color.Transparent)))
                .statusBarsPadding()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = Color.White)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(current.dateMs)),
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(current.dateMs)) +
                        "  ·  " + stringResource(R.string.viewer_pos, pagerState.currentPage + 1, items.size),
                    color = Color.White.copy(alpha = .7f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            VerifyChip(verify, Modifier.padding(end = 8.dp))
        }
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xE6000000))))
                .navigationBarsPadding()
                .padding(top = 24.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ViewerAction(Icons.Filled.Share, stringResource(R.string.share_generic)) { onShare(current) }
            ViewerAction(Icons.Filled.Info, stringResource(R.string.details)) { onInfo(current) }
            ViewerAction(Icons.Filled.Delete, stringResource(R.string.delete), tint = GpsError) { onDelete(current) }
        }
    }
}

@Composable
private fun ViewerAction(icon: ImageVector, label: String, tint: Color = Color.White, onClick: () -> Unit) {
    val tick = rememberTick()
    Column(
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { tick(); onClick() }
            .padding(horizontal = 18.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, color = Color.White, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun InfoDialog(item: PhotoItem, s: AppSettings, projects: ProjectStore, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val verify = verifyState(item)
    val record = remember(item.id) { Integrity.find(context, item.name) }
    val meta = remember(item.id) { Export.metaFor(context, item) }
    val verdict = when (verify) {
        null -> stringResource(R.string.checking)
        Integrity.Result.VERIFIED -> stringResource(R.string.integ_verified)
        Integrity.Result.MODIFIED -> stringResource(R.string.integ_modified)
        Integrity.Result.LEDGER_TAMPERED -> stringResource(R.string.integ_tampered)
        Integrity.Result.UNKNOWN -> stringResource(R.string.integ_unknown)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GpsSurface,
        title = { Text(stringResource(R.string.photo_details)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(item.name, fontWeight = FontWeight.SemiBold)
                Text("${item.width} × ${item.height} · ${Formatter.formatShortFileSize(context, item.sizeBytes)}")
                Text(DateFormat.getDateTimeInstance().format(Date(item.dateMs)))
                if (meta != null) {
                    if (meta.id.isNotBlank()) Text(stringResource(R.string.photo_id_fmt, meta.id))
                    projects.byId(meta.projectId)?.let { Text(stringResource(R.string.project_fmt, it.name)) }
                    meta.address?.let { Text(it.replace("\n", ", ")) }
                    if (meta.lat != null && meta.lon != null) {
                        Text(Geo.format(meta.lat, meta.lon, s.coordFormat))
                        meta.accuracyM?.let { Text(stringResource(R.string.accuracy_fmt, Geo.distance(it.toDouble(), s.units))) }
                    }
                    if (meta.mock) Text(stringResource(R.string.mock_detected), color = GpsWarning)
                    if (meta.note.isNotBlank()) Text(stringResource(R.string.note_fmt, meta.note))
                } else if (record != null) {
                    Text(stringResource(R.string.photo_id_fmt, record.id))
                }
                Spacer(Modifier.height(4.dp))
                Text(verdict)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
        dismissButton = {
            if (meta?.lat != null && meta.lon != null) {
                TextButton(onClick = {
                    val label = Uri.encode(meta.note.ifBlank { item.name })
                    val geo = Uri.parse("geo:${meta.lat},${meta.lon}?q=${meta.lat},${meta.lon}($label)")
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, geo)) }
                        .onFailure { Toast.makeText(context, context.getString(R.string.no_maps_app), Toast.LENGTH_SHORT).show() }
                }) { Text(stringResource(R.string.open_in_maps)) }
            }
        }
    )
}


/** Layout choice (1 or 2 photos per page) and the optional "Prepared by" line for the site report. */
@Composable
private fun ReportOptionsDialog(count: Int, initial: ReportOptions, onDismiss: () -> Unit, onCreate: (ReportOptions) -> Unit) {
    var perPage by remember { mutableIntStateOf(initial.photosPerPage) }
    var by by remember { mutableStateOf(initial.preparedBy) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GpsSurface,
        title = { Text(stringResource(R.string.report_options_title)) },
        text = {
            Column {
                Text(pluralStringResource(R.plurals.photos_count, count, count), color = GpsMuted, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.report_layout_label), color = GpsSilver, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillChip(stringResource(R.string.report_one_per_page), perPage == 1) { perPage = 1 }
                    PillChip(stringResource(R.string.report_two_per_page), perPage == 2) { perPage = 2 }
                }
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = by,
                    onValueChange = { by = it.take(60) },
                    singleLine = true,
                    label = { Text(stringResource(R.string.report_prepared_by_hint)) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GpsTeal, unfocusedBorderColor = GpsLine, cursorColor = GpsTeal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = { TextButton(onClick = { onCreate(ReportOptions(perPage, by)) }) { Text(stringResource(R.string.report_create), color = GpsTeal) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.zip_cancel), color = GpsMuted) } }
    )
}
