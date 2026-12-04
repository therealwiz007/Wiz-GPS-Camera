package com.wizlabs.gpscamera

import com.wizlabs.gpscamera.ui.Icons
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.TextButton
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.wizlabs.gpscamera.ui.motion.WizSettings
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DATE_FORMATS = listOf("dd MMM yyyy", "dd/MM/yyyy", "MM/dd/yyyy", "yyyy-MM-dd")

private val TIME_ZONES = listOf(
    "Device" to "",
    "UTC" to "UTC",
    "India" to "Asia/Kolkata",
    "Pakistan" to "Asia/Karachi",
    "Bangladesh" to "Asia/Dhaka",
    "Nepal" to "Asia/Kathmandu",
    "Dubai" to "Asia/Dubai",
    "Riyadh" to "Asia/Riyadh",
    "Singapore" to "Asia/Singapore",
    "Hong Kong" to "Asia/Hong_Kong",
    "Tokyo" to "Asia/Tokyo",
    "Sydney" to "Australia/Sydney",
    "London" to "Europe/London",
    "Paris / Berlin" to "Europe/Berlin",
    "Johannesburg" to "Africa/Johannesburg",
    "Lagos" to "Africa/Lagos",
    "New York" to "America/New_York",
    "Chicago" to "America/Chicago",
    "Denver" to "America/Denver",
    "Los Angeles" to "America/Los_Angeles",
    "São Paulo" to "America/Sao_Paulo"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    repo: SettingsRepo,
    projects: ProjectStore,
    location: LocationEngine,
    sensors: SensorHub,
    onBack: () -> Unit
) {
    val s = repo.settings
    val context = LocalContext.current
    var logoPresent by remember(s.logoVersion) { mutableStateOf(LogoStore.exists(context)) }
    var newTag by remember { mutableStateOf("") }
    var renaming by remember { mutableStateOf<Project?>(null) }
    var deleting by remember { mutableStateOf<Project?>(null) }

    WizBackHandler("SETTINGS", onBack = onBack)

    val pickLogo = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            if (LogoStore.save(context, uri)) {
                repo.update { it.copy(logoVersion = it.logoVersion + 1, showLogo = true) }
            } else {
                Toast.makeText(context, "Could not use that image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = GpsTeal,
        unfocusedBorderColor = GpsLine,
        cursorColor = GpsTeal,
        focusedLabelColor = GpsTeal
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(GpsBg)
            .statusBarsPadding()
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = GpsSilver)
            }
            Text("Settings", color = GpsSilver, style = MaterialTheme.typography.titleLarge)
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            // ---- Live preview of the stamp --------------------------------------------------
            StampPreview(s, location, sensors, projects.byId(s.projectId)?.name ?: "")
            Text(
                "Live preview — every change below shows here instantly.",
                color = GpsMuted,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp, start = 4.dp)
            )

            GroupTitle(stringResource(R.string.settings_group_capture))
            // ---- Camera ---------------------------------------------------------------------
            SectionTitle("Camera", Icons.Filled.CameraAlt)
            SettingsCard {
                OptionGroup("Aspect ratio", AspectChoice.values().map { it.label to it }, s.aspect, Icons.Filled.AspectRatio) { v ->
                    repo.update { it.copy(aspect = v) }
                }
                CardDivider()
                OptionGroup(
                    "Photo size",
                    listOf("5 MP" to 5, "8 MP" to 8, "12 MP" to 12, "16 MP" to 16),
                    s.megapixels,
                    Icons.Filled.HighQuality
                ) { v -> repo.update { it.copy(megapixels = v) } }
                CardDivider()
                OptionGroup("Self-timer", listOf("Off" to 0, "3 s" to 3, "10 s" to 10), s.timerSeconds, Icons.Filled.Timer) { v ->
                    repo.update { it.copy(timerSeconds = v) }
                }
                CardDivider()
                OptionGroup("Burst", listOf("Single" to 1, "3 photos" to 3, "5 photos" to 5), s.burstCount, Icons.Filled.BurstMode) { v ->
                    repo.update { it.copy(burstCount = v) }
                }
                CardDivider()
                SwitchRow(
                    "Volume keys take a photo", s.volumeShutter, { v -> repo.update { it.copy(volumeShutter = v) } },
                    icon = Icons.Filled.CameraAlt
                )
                SwitchRow(
                    "Mirror front-camera photos", s.mirrorFront, { v -> repo.update { it.copy(mirrorFront = v) } },
                    "Off saves selfies the way others see you", Icons.Filled.Flip
                )
                SwitchRow("Compass on the camera", s.showCompass, { v -> repo.update { it.copy(showCompass = v) } }, icon = Icons.Filled.Navigation)
                SwitchRow("Grid lines", s.gridOn, { v -> repo.update { it.copy(gridOn = v) } }, icon = Icons.Filled.Grid3x3)
                SwitchRow("Level indicator", s.levelOn, { v -> repo.update { it.copy(levelOn = v) } }, icon = Icons.Filled.Straighten)
            }

            // ---- Trust ----------------------------------------------------------------------
            SectionTitle("Trust and proof", Icons.Filled.Shield)
            SettingsCard {
                OptionGroup(
                    "If a fake (mock) location is detected",
                    MockPolicy.values().map { it.label to it },
                    s.mockPolicy,
                    Icons.Filled.Warning
                ) { v -> repo.update { it.copy(mockPolicy = v) } }
                Text(
                    "Photos are stamped with network-verified time when the phone has been online, and a " +
                        "warning is printed if the phone’s clock is wrong. Each saved photo gets an integrity " +
                        "record on this device; the gallery marks edited files. This can only be checked " +
                        "inside this app, on this phone.",
                    color = GpsMuted,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }

            GroupTitle(stringResource(R.string.settings_group_stamp))
            // ---- Stamp ----------------------------------------------------------------------
            SectionTitle("Stamp", Icons.Filled.Layers)
            SettingsCard {
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(Icons.Filled.Layers)
                        Spacer(Modifier.width(14.dp))
                        Text(stringResource(R.string.layout_label), color = GpsSilver, style = MaterialTheme.typography.bodyLarge)
                    }
                    Spacer(Modifier.height(10.dp))
                    StampLayoutPicker(
                        options = listOf(
                            StampTemplate.NONE to stringResource(R.string.stamp_none_chip),
                            StampTemplate.FULL to StampTemplate.FULL.label,
                            StampTemplate.COMPACT to StampTemplate.COMPACT.label,
                            StampTemplate.TEXT_ONLY to StampTemplate.TEXT_ONLY.label
                        ),
                        settings = s,
                        noneBadge = stringResource(R.string.gps_in_file)
                    ) { v -> repo.update { it.copy(template = v) } }
                }
                CardDivider()
                OptionGroup("Position", StampPosition.values().map { it.label to it }, s.position, Icons.Filled.VerticalAlignBottom) { v ->
                    repo.update { it.copy(position = v) }
                }
                CardDivider()
                OptionGroup("Style", StampStyle.values().map { it.label to it }, s.style, Icons.Filled.Style) { v ->
                    repo.update { it.copy(style = v) }
                }
                CardDivider()
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(Icons.Filled.Palette)
                        Spacer(Modifier.width(14.dp))
                        Text("Accent colour", color = GpsSilver, style = MaterialTheme.typography.bodyLarge)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        STAMP_ACCENTS.forEach { (name, argb) ->
                            val picked = s.accent == argb
                            Box(
                                Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(argb))
                                    .border(if (picked) 3.dp else 1.dp, if (picked) Color.White else GpsLine, CircleShape)
                                    .clickable(onClickLabel = name) { repo.update { it.copy(accent = argb) } }
                                    .semantics { contentDescription = name; selected = picked },
                                contentAlignment = Alignment.Center
                            ) {
                                if (picked) Icon(Icons.Filled.Check, contentDescription = null, tint = GpsBg, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                CardDivider()
                LabeledSlider("Card opacity", Icons.Filled.Opacity, s.opacity, 30, 100) { v -> repo.update { it.copy(opacity = v) } }
                LabeledSlider("Text size", Icons.Filled.FormatSize, s.textScale, 80, 140) { v -> repo.update { it.copy(textScale = v) } }
            }

            SectionTitle("What the stamp shows", Icons.Filled.Place)
            SettingsCard {
                SwitchRow("Map", s.showMap, { v -> repo.update { it.copy(showMap = v) } }, "Only in the “Full with map” layout", Icons.Filled.Map)
                SwitchRow("Address", s.showAddress, { v -> repo.update { it.copy(showAddress = v) } }, icon = Icons.Filled.Place)
                SwitchRow("Coordinates", s.showCoords, { v -> repo.update { it.copy(showCoords = v) } }, "Always shown if the address can’t be found", Icons.Filled.MyLocation)
                SwitchRow("Date and time", s.showDateTime, { v -> repo.update { it.copy(showDateTime = v) } }, icon = Icons.Filled.Schedule)
                SwitchRow("GPS accuracy", s.showAccuracy, { v -> repo.update { it.copy(showAccuracy = v) } }, icon = Icons.Filled.GpsFixed)
                SwitchRow("Altitude", s.showAltitude, { v -> repo.update { it.copy(showAltitude = v) } }, icon = Icons.Filled.Terrain)
                SwitchRow("Compass heading", s.showHeading, { v -> repo.update { it.copy(showHeading = v) } }, icon = Icons.Filled.Explore)
                SwitchRow("Speed", s.showSpeed, { v -> repo.update { it.copy(showSpeed = v) } }, icon = Icons.Filled.Speed)
                SwitchRow("Plus code", s.showPlusCode, { v -> repo.update { it.copy(showPlusCode = v) } }, icon = Icons.Filled.Tag)
                SwitchRow(
                    "Weather", s.showWeather, { v -> repo.update { it.copy(showWeather = v) } },
                    "Temperature from Open-Meteo for your approximate location", Icons.Filled.Cloud
                )
                SwitchRow("Note", s.showNote, { v -> repo.update { it.copy(showNote = v) } }, icon = Icons.Filled.Edit)
                SwitchRow("Photo ID and time check", s.showVerification, { v -> repo.update { it.copy(showVerification = v) } }, icon = Icons.Filled.Fingerprint)
                SwitchRow("Logo", s.showLogo, { v -> repo.update { it.copy(showLogo = v) } }, icon = Icons.Filled.Image)
            }

            SectionTitle("Note", Icons.Filled.Edit)
            SettingsCard {
                OutlinedTextField(
                    value = s.note,
                    onValueChange = { v -> repo.update { it.copy(note = v) } },
                    label = { Text("Site name, job number, “Inspection – Pump 2”…") },
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                )
            }

            SectionTitle("Quick tags", Icons.Filled.Label)
            SettingsCard {
                Text(
                    "Tap a tag in the note dialog on the camera to add it to the note. Tap a tag here to remove it.",
                    color = GpsMuted,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 10.dp)
                ) {
                    s.tags.forEach { tag ->
                        PillChip("$tag  ✕", false) { repo.update { it.copy(tags = it.tags - tag) } }
                    }
                }
                Row(Modifier.padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newTag,
                        onValueChange = { newTag = it.take(30) },
                        singleLine = true,
                        label = { Text("New tag") },
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(10.dp))
                    Button(
                        enabled = newTag.isNotBlank() && newTag.trim() !in s.tags,
                        shape = RoundedCornerShape(12.dp),
                        onClick = {
                            repo.update { it.copy(tags = it.tags + newTag.trim()) }
                            newTag = ""
                        }
                    ) { Text("Add") }
                }
            }

            // ---- Branding -------------------------------------------------------------------
            SectionTitle("Your brand", Icons.Filled.Palette)
            SettingsCard {
                Row(
                    Modifier.padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { pickLogo.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(if (logoPresent) "Change logo" else "Choose logo") }
                    if (logoPresent) {
                        OutlinedButton(
                            onClick = {
                                LogoStore.remove(context)
                                logoPresent = false
                                repo.update { it.copy(logoVersion = it.logoVersion + 1) }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GpsLine)
                        ) { Text("Remove", color = GpsSilver) }
                    }
                }
                OutlinedTextField(
                    value = s.watermark,
                    onValueChange = { v -> repo.update { it.copy(watermark = v) } },
                    label = { Text("Watermark text (e.g. © Your name)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                )
            }

            GroupTitle(stringResource(R.string.settings_group_location))
            SectionTitle("Units and coordinates", Icons.Filled.SquareFoot)
            SettingsCard {
                OptionGroup("Coordinate format", CoordFormat.values().map { it.label to it }, s.coordFormat, Icons.Filled.GridOn) { v ->
                    repo.update { it.copy(coordFormat = v) }
                }
                Text(
                    "Example: " + Geo.format(28.6129, 77.2295, s.coordFormat),
                    color = GpsMuted,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 48.dp, bottom = 6.dp)
                )
                CardDivider()
                OptionGroup("Units", Units.values().map { it.label to it }, s.units, Icons.Filled.Straighten) { v ->
                    repo.update { it.copy(units = v) }
                }
            }

            // ---- Date & time ----------------------------------------------------------------
            SectionTitle("Date and time", Icons.Filled.Schedule)
            SettingsCard {
                val now = Date()
                OptionGroup(
                    "Date format",
                    DATE_FORMATS.map { fmt -> SimpleDateFormat(fmt, Locale.getDefault()).format(now) to fmt },
                    s.dateFormat,
                    Icons.Filled.CalendarToday
                ) { v -> repo.update { it.copy(dateFormat = v) } }
                CardDivider()
                OptionGroup("Clock", ClockFormat.values().map { it.label to it }, s.clockFormat, Icons.Filled.Schedule) { v ->
                    repo.update { it.copy(clockFormat = v) }
                }
                CardDivider()
                OptionGroup("Time zone", TIME_ZONES, s.timeZoneId, Icons.Filled.Public) { v ->
                    repo.update { it.copy(timeZoneId = v) }
                }
                CardDivider()
                SwitchRow("Show seconds", s.showSeconds, { v -> repo.update { it.copy(showSeconds = v) } })
                SwitchRow("Show time zone (GMT offset)", s.showTimeZone, { v -> repo.update { it.copy(showTimeZone = v) } })
            }

            GroupTitle(stringResource(R.string.settings_group_projects))
            SectionTitle("Projects", Icons.Filled.Folder)
            SettingsCard {
                if (projects.projects.isEmpty()) {
                    Text(
                        "No projects yet. Create one from the Project pill on the camera screen.",
                        color = GpsMuted,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
                projects.projects.sortedByDescending { it.createdMs }.forEachIndexed { i, p ->
                    if (i > 0) CardDivider()
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconTile(Icons.Filled.Folder, if (p.id == s.projectId) GpsTeal else GpsMuted)
                        Spacer(Modifier.width(14.dp))
                        Text(
                            p.name,
                            color = GpsSilver,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (p.id == s.projectId) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { renaming = p }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Rename ${p.name}", tint = GpsMuted)
                        }
                        IconButton(onClick = { deleting = p }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete ${p.name}", tint = GpsBad)
                        }
                    }
                }
            }

            // ---- Feel: Sounds (OFF by default), Vibration (ON), Shutter sound, Show Iris ----------------
            GroupTitle(stringResource(R.string.settings_group_feel))
            SettingsCard {
                val feelCtx = LocalContext.current
                SwitchRow(
                    stringResource(R.string.sounds), WizSettings.sounds, { v -> WizSettings.setSounds(feelCtx, v) },
                    stringResource(R.string.sounds_hint), Icons.Filled.VolumeUp
                )
                SwitchRow(
                    stringResource(R.string.vibration), WizSettings.vibration,
                    { v -> WizSettings.setVibration(feelCtx, v); repo.update { it.copy(vibrate = v) } },
                    stringResource(R.string.vibration_hint), Icons.Filled.Vibration
                )
                SwitchRow(
                    "Shutter sound", s.shutterSound, { v -> repo.update { it.copy(shutterSound = v) } },
                    stringResource(R.string.shutter_sound_hint), Icons.Filled.CameraAlt
                )
                SwitchRow(
                    stringResource(R.string.show_iris), WizSettings.showMascot, { v -> WizSettings.setShowMascot(feelCtx, v) },
                    stringResource(R.string.show_iris_hint), Icons.Filled.Face
                )
            }

            GroupTitle(stringResource(R.string.settings_group_about))
            Spacer(Modifier.height(20.dp))
            OutlinedButton(
                onClick = { repo.update { it.copy(onboardingDone = false) } },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GpsLine),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Icon(Icons.Filled.School, contentDescription = null, tint = GpsTeal, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Show the intro again", color = GpsSilver)
            }
            Spacer(Modifier.height(20.dp))
            val version = remember {
                runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: ""
            }
            AdSlot("adfree")
            AdSlot("settings")
            SettingsCard {
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        // Wordmark: "Wiz" 700 + product word 500, GPS in teal (handoff family layer).
                        Text(
                            androidx.compose.ui.text.buildAnnotatedString {
                                withStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold)) { append("Wiz ") }
                                withStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Medium, color = GpsTeal)) { append("GPS") }
                                withStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Medium)) { append(" Camera") }
                            },
                            color = GpsSilver,
                            fontFamily = SoraFamily,
                            fontSize = 22.sp
                        )
                        Text("Version $version · Made by Wiz Labs", color = GpsMuted, style = MonoSmall)
                    }
                }
                CardDivider()
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable {
                            runCatching {
                                context.startActivity(
                                    android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse("https://therealwiz007.github.io/Wiz-GPS-Camera/privacy-policy.html")
                                    )
                                )
                            }
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconTile(Icons.Filled.Shield)
                    Spacer(Modifier.width(14.dp))
                    Text("Privacy policy", color = GpsSilver, style = MaterialTheme.typography.bodyLarge)
                }
                CardDivider()
                Row(
                    Modifier.fillMaxWidth().clickable { rateApp(context) }.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconTile(Icons.Filled.Star)
                    Spacer(Modifier.width(14.dp))
                    Text(stringResource(R.string.rate_app, stringResource(R.string.app_full_name)), color = GpsSilver, style = MaterialTheme.typography.bodyLarge)
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }

    renaming?.let { p ->
        var name by remember(p.id) { mutableStateOf(p.name) }
        AlertDialog(
            onDismissRequest = { renaming = null },
            containerColor = GpsSurface,
            title = { Text("Rename project") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors
                )
            },
            confirmButton = {
                Button(enabled = name.isNotBlank(), shape = RoundedCornerShape(12.dp), onClick = {
                    projects.rename(p.id, name)
                    renaming = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { renaming = null }) { Text("Cancel", color = GpsMuted) } }
        )
    }

    deleting?.let { p ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            containerColor = GpsSurface,
            title = { Text("Delete “${p.name}”?") },
            text = { Text("The project is removed from the list. Its photos stay in your gallery.") },
            confirmButton = {
                TextButton(onClick = {
                    projects.delete(p.id)
                    if (repo.settings.projectId == p.id) repo.update { it.copy(projectId = "") }
                    deleting = null
                }) { Text("Delete", color = GpsBad) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel", color = GpsMuted) } }
        )
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: Int,
    min: Int,
    max: Int,
    onChange: (Int) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(icon)
            Spacer(Modifier.width(14.dp))
            Text(label, color = GpsSilver, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Text("$value%", color = GpsMuted, style = MaterialTheme.typography.labelLarge)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.roundToInt()) },
            valueRange = min.toFloat()..max.toFloat(),
            steps = (max - min) / 5 - 1,
            colors = SliderDefaults.colors(thumbColor = GpsTeal, activeTrackColor = GpsTeal, inactiveTrackColor = GpsSurfaceHi)
        )
    }
}

/** A sample "photo" with the real stamp drawn on it, refreshed every second. */
@Composable
private fun StampPreview(s: AppSettings, location: LocationEngine, sensors: SensorHub, projectName: String) {
    val context = LocalContext.current
    val logo = remember(s.logoVersion) { LogoStore.load(context) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(s, logo, projectName) {
        val buffers = arrayOf(
            Bitmap.createBitmap(900, 600, Bitmap.Config.ARGB_8888),
            Bitmap.createBitmap(900, 600, Bitmap.Config.ARGB_8888)
        )
        var index = 0
        while (true) {
            val data = buildStampData(
                s, location.fix, location.address, location.addressCached,
                location.weather, sensors.headingDeg, location.declination, "WGC-PREVIEW",
                projectName
            )
            val target = buffers[index]
            index = 1 - index
            withContext(Dispatchers.Default) {
                target.eraseColor(0)
                StampRenderer.draw(android.graphics.Canvas(target), target.width, target.height, data, s, null, logo)
            }
            bitmap = target
            delay(1000)
        }
    }

    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(3f / 2f)
            .clip(RoundedCornerShape(22.dp))
    ) {
        SampleScene()
        bitmap?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = "Stamp preview",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
        }
    }
}
