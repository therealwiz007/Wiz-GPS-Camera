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
                Toast.makeText(context, context.getString(R.string.logo_error), Toast.LENGTH_SHORT).show()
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
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = GpsSilver)
            }
            Text(stringResource(R.string.settings), color = GpsSilver, style = MaterialTheme.typography.titleLarge)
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
                stringResource(R.string.settings_live_preview),
                color = GpsMuted,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp, start = 4.dp)
            )

            GroupTitle(stringResource(R.string.settings_group_capture))
            // ---- Camera ---------------------------------------------------------------------
            SectionTitle(stringResource(R.string.camera), Icons.Filled.CameraAlt)
            SettingsCard {
                OptionGroup(stringResource(R.string.aspect_ratio), AspectChoice.values().map { it.label to it }, s.aspect, Icons.Filled.AspectRatio) { v ->
                    repo.update { it.copy(aspect = v) }
                }
                CardDivider()
                OptionGroup(
                    stringResource(R.string.photo_size),
                    listOf("5 MP" to 5, "8 MP" to 8, "12 MP" to 12, "16 MP" to 16),
                    s.megapixels,
                    Icons.Filled.HighQuality
                ) { v -> repo.update { it.copy(megapixels = v) } }
                CardDivider()
                OptionGroup(stringResource(R.string.self_timer), listOf(stringResource(R.string.off) to 0, "3 s" to 3, "10 s" to 10), s.timerSeconds, Icons.Filled.Timer) { v ->
                    repo.update { it.copy(timerSeconds = v) }
                }
                CardDivider()
                OptionGroup(stringResource(R.string.burst), listOf(stringResource(R.string.single) to 1, stringResource(R.string.photos_3) to 3, stringResource(R.string.photos_5) to 5), s.burstCount, Icons.Filled.BurstMode) { v ->
                    repo.update { it.copy(burstCount = v) }
                }
                CardDivider()
                SwitchRow(
                    stringResource(R.string.volume_shutter), s.volumeShutter, { v -> repo.update { it.copy(volumeShutter = v) } },
                    icon = Icons.Filled.CameraAlt
                )
                SwitchRow(
                    stringResource(R.string.mirror_front), s.mirrorFront, { v -> repo.update { it.copy(mirrorFront = v) } },
                    stringResource(R.string.mirror_front_hint), Icons.Filled.Flip
                )
                SwitchRow(stringResource(R.string.compass_on_camera), s.showCompass, { v -> repo.update { it.copy(showCompass = v) } }, icon = Icons.Filled.Navigation)
                SwitchRow(stringResource(R.string.grid_lines), s.gridOn, { v -> repo.update { it.copy(gridOn = v) } }, icon = Icons.Filled.Grid3x3)
                SwitchRow(stringResource(R.string.level_indicator), s.levelOn, { v -> repo.update { it.copy(levelOn = v) } }, icon = Icons.Filled.Straighten)
            }

            // ---- Trust ----------------------------------------------------------------------
            SectionTitle(stringResource(R.string.trust_proof), Icons.Filled.Shield)
            SettingsCard {
                OptionGroup(
                    stringResource(R.string.mock_policy_title),
                    MockPolicy.values().map { stringResource(it.labelRes) to it },
                    s.mockPolicy,
                    Icons.Filled.Warning
                ) { v -> repo.update { it.copy(mockPolicy = v) } }
                Text(
                    stringResource(R.string.trust_body),
                    color = GpsMuted,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }

            GroupTitle(stringResource(R.string.settings_group_stamp))
            // ---- Stamp ----------------------------------------------------------------------
            SectionTitle(stringResource(R.string.stamp), Icons.Filled.Layers)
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
                            StampTemplate.FULL to stringResource(StampTemplate.FULL.labelRes),
                            StampTemplate.COMPACT to stringResource(StampTemplate.COMPACT.labelRes),
                            StampTemplate.TEXT_ONLY to stringResource(StampTemplate.TEXT_ONLY.labelRes)
                        ),
                        settings = s,
                        noneBadge = stringResource(R.string.gps_in_file)
                    ) { v -> repo.update { it.copy(template = v) } }
                }
                CardDivider()
                OptionGroup(stringResource(R.string.position), StampPosition.values().map { stringResource(it.labelRes) to it }, s.position, Icons.Filled.VerticalAlignBottom) { v ->
                    repo.update { it.copy(position = v) }
                }
                CardDivider()
                OptionGroup(stringResource(R.string.style), StampStyle.values().map { stringResource(it.labelRes) to it }, s.style, Icons.Filled.Style) { v ->
                    repo.update { it.copy(style = v) }
                }
                CardDivider()
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(Icons.Filled.Palette)
                        Spacer(Modifier.width(14.dp))
                        Text(stringResource(R.string.accent_colour), color = GpsSilver, style = MaterialTheme.typography.bodyLarge)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        STAMP_ACCENTS.forEach { (nameRes, argb) ->
                            val name = stringResource(nameRes)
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
                LabeledSlider(stringResource(R.string.card_opacity), Icons.Filled.Opacity, s.opacity, 30, 100) { v -> repo.update { it.copy(opacity = v) } }
                LabeledSlider(stringResource(R.string.text_size), Icons.Filled.FormatSize, s.textScale, 80, 140) { v -> repo.update { it.copy(textScale = v) } }
            }

            SectionTitle(stringResource(R.string.stamp_shows), Icons.Filled.Place)
            SettingsCard {
                SwitchRow(stringResource(R.string.map), s.showMap, { v -> repo.update { it.copy(showMap = v) } }, stringResource(R.string.map_only_full), Icons.Filled.Map)
                SwitchRow(stringResource(R.string.address), s.showAddress, { v -> repo.update { it.copy(showAddress = v) } }, icon = Icons.Filled.Place)
                SwitchRow(stringResource(R.string.coordinates), s.showCoords, { v -> repo.update { it.copy(showCoords = v) } }, stringResource(R.string.coords_fallback_hint), Icons.Filled.MyLocation)
                SwitchRow(stringResource(R.string.date_time), s.showDateTime, { v -> repo.update { it.copy(showDateTime = v) } }, icon = Icons.Filled.Schedule)
                SwitchRow(stringResource(R.string.gps_accuracy), s.showAccuracy, { v -> repo.update { it.copy(showAccuracy = v) } }, icon = Icons.Filled.GpsFixed)
                SwitchRow(stringResource(R.string.altitude), s.showAltitude, { v -> repo.update { it.copy(showAltitude = v) } }, icon = Icons.Filled.Terrain)
                SwitchRow(stringResource(R.string.compass_heading), s.showHeading, { v -> repo.update { it.copy(showHeading = v) } }, icon = Icons.Filled.Explore)
                SwitchRow(stringResource(R.string.speed), s.showSpeed, { v -> repo.update { it.copy(showSpeed = v) } }, icon = Icons.Filled.Speed)
                SwitchRow(stringResource(R.string.plus_code), s.showPlusCode, { v -> repo.update { it.copy(showPlusCode = v) } }, icon = Icons.Filled.Tag)
                SwitchRow(
                    stringResource(R.string.weather), s.showWeather, { v -> repo.update { it.copy(showWeather = v) } },
                    stringResource(R.string.weather_hint), Icons.Filled.Cloud
                )
                SwitchRow(stringResource(R.string.note), s.showNote, { v -> repo.update { it.copy(showNote = v) } }, icon = Icons.Filled.Edit)
                SwitchRow(stringResource(R.string.photo_id_time), s.showVerification, { v -> repo.update { it.copy(showVerification = v) } }, icon = Icons.Filled.Fingerprint)
                SwitchRow(stringResource(R.string.logo), s.showLogo, { v -> repo.update { it.copy(showLogo = v) } }, icon = Icons.Filled.Image)
            }

            SectionTitle(stringResource(R.string.note), Icons.Filled.Edit)
            SettingsCard {
                OutlinedTextField(
                    value = s.note,
                    onValueChange = { v -> repo.update { it.copy(note = v) } },
                    label = { Text(stringResource(R.string.note_field_hint)) },
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                )
            }

            SectionTitle(stringResource(R.string.quick_tags), Icons.Filled.Label)
            SettingsCard {
                Text(
                    stringResource(R.string.tags_hint),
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
                        label = { Text(stringResource(R.string.new_tag)) },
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
                    ) { Text(stringResource(R.string.add)) }
                }
            }

            // ---- Branding -------------------------------------------------------------------
            SectionTitle(stringResource(R.string.your_brand), Icons.Filled.Palette)
            SettingsCard {
                Row(
                    Modifier.padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { pickLogo.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(if (logoPresent) stringResource(R.string.change_logo) else stringResource(R.string.choose_logo)) }
                    if (logoPresent) {
                        OutlinedButton(
                            onClick = {
                                LogoStore.remove(context)
                                logoPresent = false
                                repo.update { it.copy(logoVersion = it.logoVersion + 1) }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GpsLine)
                        ) { Text(stringResource(R.string.remove), color = GpsSilver) }
                    }
                }
                OutlinedTextField(
                    value = s.watermark,
                    onValueChange = { v -> repo.update { it.copy(watermark = Watermark.limit(v)) } },
                    supportingText = { Text("${s.watermark.length}/${Watermark.MAX_CHARS}") },
                    label = { Text(stringResource(R.string.watermark_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                )
            }

            GroupTitle(stringResource(R.string.settings_group_location))
            SectionTitle(stringResource(R.string.units_coords), Icons.Filled.SquareFoot)
            SettingsCard {
                OptionGroup(stringResource(R.string.coord_format), CoordFormat.values().map { stringResource(it.labelRes) to it }, s.coordFormat, Icons.Filled.GridOn) { v ->
                    repo.update { it.copy(coordFormat = v) }
                }
                Text(
                    stringResource(R.string.example_fmt, Geo.format(28.6129, 77.2295, s.coordFormat)),
                    color = GpsMuted,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 48.dp, bottom = 6.dp)
                )
                CardDivider()
                OptionGroup(stringResource(R.string.units), Units.values().map { stringResource(it.labelRes) to it }, s.units, Icons.Filled.Straighten) { v ->
                    repo.update { it.copy(units = v) }
                }
            }

            // ---- Date & time ----------------------------------------------------------------
            SectionTitle(stringResource(R.string.date_time), Icons.Filled.Schedule)
            SettingsCard {
                val now = Date()
                OptionGroup(
                    stringResource(R.string.date_format),
                    DATE_FORMATS.map { fmt -> SimpleDateFormat(fmt, Locale.getDefault()).format(now) to fmt },
                    s.dateFormat,
                    Icons.Filled.CalendarToday
                ) { v -> repo.update { it.copy(dateFormat = v) } }
                CardDivider()
                OptionGroup(stringResource(R.string.clock), ClockFormat.values().map { stringResource(it.labelRes) to it }, s.clockFormat, Icons.Filled.Schedule) { v ->
                    repo.update { it.copy(clockFormat = v) }
                }
                CardDivider()
                OptionGroup(stringResource(R.string.time_zone), listOf(stringResource(R.string.tz_device) to "") + TIME_ZONES, s.timeZoneId, Icons.Filled.Public) { v ->
                    repo.update { it.copy(timeZoneId = v) }
                }
                CardDivider()
                SwitchRow(stringResource(R.string.show_seconds), s.showSeconds, { v -> repo.update { it.copy(showSeconds = v) } })
                SwitchRow(stringResource(R.string.show_tz), s.showTimeZone, { v -> repo.update { it.copy(showTimeZone = v) } })
            }

            GroupTitle(stringResource(R.string.settings_group_projects))
            SectionTitle(stringResource(R.string.projects), Icons.Filled.Folder)
            SettingsCard {
                if (projects.projects.isEmpty()) {
                    Text(
                        stringResource(R.string.no_projects_yet),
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
                            Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.rename_cd, p.name), tint = GpsMuted)
                        }
                        IconButton(onClick = { deleting = p }) {
                            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete_cd, p.name), tint = GpsError)
                        }
                    }
                }
            }

            // ---- Feel: Sounds (OFF by default), Vibration (ON), Shutter sound, Show Iris ----------------
            GroupTitle(stringResource(R.string.settings_group_feel))
            SettingsCard {
                val feelCtx = LocalContext.current
                OptionGroup(stringResource(R.string.settings_theme), ThemeMode.values().map { stringResource(it.labelRes) to it }, s.themeMode, Icons.Filled.Style) { v ->
                    repo.update { it.copy(themeMode = v) }
                }
                CardDivider()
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
                    stringResource(R.string.shutter_sound), s.shutterSound, { v -> repo.update { it.copy(shutterSound = v) } },
                    stringResource(R.string.shutter_sound_hint), Icons.Filled.CameraAlt
                )
                SwitchRow(
                    stringResource(R.string.show_iris), WizSettings.showMascot, { v -> WizSettings.setShowMascot(feelCtx, v) },
                    stringResource(R.string.show_iris_hint), Icons.Filled.Face
                )
                SwitchRow(
                    stringResource(R.string.share_promo_title), s.sharePromo, { v -> repo.update { it.copy(sharePromo = v) } },
                    stringResource(R.string.share_promo_hint), Icons.Filled.Share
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
                Icon(Icons.Filled.School, contentDescription = null, tint = GpsMuted, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.show_intro_again), color = GpsSilver)
            }
            Spacer(Modifier.height(20.dp))
            val version = remember {
                runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: ""
            }
            AdSlot("adfree")
            AdSlot("settings")
            SettingsCard {
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Iris lives on About (48 dp), never on a work screen.
                    com.wizlabs.gpscamera.ui.mascot.Iris(com.wizlabs.gpscamera.engine.Expression.NEUTRAL, com.wizlabs.gpscamera.engine.Action.STILL, 48.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        // Wordmark (PLAN 6): "Wiz" bold + product word, white, no accent colour.
                        Text(
                            androidx.compose.ui.text.buildAnnotatedString {
                                withStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold)) { append("Wiz ") }
                                withStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.SemiBold)) { append("GPS Camera") }
                            },
                            color = GpsSilver,
                            fontFamily = PlexFamily,
                            fontSize = 21.sp
                        )
                        Text(stringResource(R.string.version_made_by, version), color = GpsMuted, style = MonoSmall)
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
                    Text(stringResource(R.string.privacy_policy), color = GpsSilver, style = MaterialTheme.typography.bodyLarge)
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
                CardDivider()
                Row(
                    Modifier.fillMaxWidth().clickable { Feedback.send(context) }.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconTile(Icons.Filled.Mail)
                    Spacer(Modifier.width(14.dp))
                    Text(stringResource(R.string.send_feedback), color = GpsSilver, style = MaterialTheme.typography.bodyLarge)
                }
                CardDivider()
                var moreApps by remember { mutableStateOf(false) }
                Row(
                    Modifier.fillMaxWidth().clickable { moreApps = !moreApps }.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconTile(Icons.Filled.Widget)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.more_wiz_apps), color = GpsSilver, style = MaterialTheme.typography.bodyLarge)
                        Text(stringResource(R.string.more_wiz_sub), color = GpsMuted, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (moreApps) { CardDivider(); MoreWizAppsList() }
            }
            Spacer(Modifier.height(28.dp))
        }
    }

    renaming?.let { p ->
        var name by remember(p.id) { mutableStateOf(p.name) }
        AlertDialog(
            onDismissRequest = { renaming = null },
            containerColor = GpsSurface,
            title = { Text(stringResource(R.string.rename_project)) },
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
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = { renaming = null }) { Text(stringResource(R.string.cancel), color = GpsMuted) } }
        )
    }

    deleting?.let { p ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            containerColor = GpsSurface,
            title = { Text(stringResource(R.string.delete_project_title, p.name)) },
            text = { Text(stringResource(R.string.delete_project_body)) },
            confirmButton = {
                TextButton(onClick = {
                    projects.delete(p.id)
                    if (repo.settings.projectId == p.id) repo.update { it.copy(projectId = "") }
                    deleting = null
                }) { Text(stringResource(R.string.delete), color = GpsError) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.cancel), color = GpsMuted) } }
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
    val logo = rememberLogo(s.logoVersion)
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
                contentDescription = stringResource(R.string.stamp_preview),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
        }
    }
}
