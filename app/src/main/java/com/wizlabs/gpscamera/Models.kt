package com.wizlabs.gpscamera

import android.content.Context
import androidx.annotation.StringRes
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale
import java.util.UUID

enum class StampTemplate(@StringRes val labelRes: Int) {
    FULL(R.string.tpl_full),
    COMPACT(R.string.tpl_compact),
    TEXT_ONLY(R.string.tpl_text_only),
    /** 4.0.0 (appended last, enum persistence): no stamp pixels; GPS, time and the integrity record still go in the file. */
    NONE(R.string.tpl_none)
}

enum class StampPosition(@StringRes val labelRes: Int) {
    BOTTOM(R.string.pos_bottom),
    TOP(R.string.pos_top),
    LEFT(R.string.pos_left)
}

enum class ClockFormat(@StringRes val labelRes: Int) {
    H12(R.string.clock_12),
    H24(R.string.clock_24)
}

/** Visual style of the stamp card. */
enum class StampStyle(@StringRes val labelRes: Int) {
    GLASS(R.string.style_glass),
    CLASSIC(R.string.style_classic),
    LIGHT(R.string.style_light),
    BOLD(R.string.style_bold),
    MINIMAL(R.string.style_minimal)
}

enum class CoordFormat(@StringRes val labelRes: Int) {
    DECIMAL(R.string.coord_decimal),
    DMS(R.string.coord_dms),
    UTM(R.string.coord_utm),
    MGRS(R.string.coord_mgrs)
}

enum class Units(@StringRes val labelRes: Int) {
    METRIC(R.string.units_metric),
    IMPERIAL(R.string.units_imperial)
}

enum class FlashChoice(@StringRes val labelRes: Int) {
    OFF(R.string.off),
    AUTO(R.string.auto),
    ON(R.string.on),
    TORCH(R.string.torch);

    fun next(): FlashChoice {
        val all = values()
        return all[(ordinal + 1) % all.size]
    }
}

/** The pre-3.0 default accent (old Wiz yellow) as a signed ARGB int. Only used for the one-time migration. */
const val LEGACY_YELLOW_ARGB = -15360

/** Accent colours offered for the stamp (ARGB). */
val STAMP_ACCENTS = listOf(
    // Stamp palette entry (user-chosen evidence colour stored as ARGB; value unchanged since 3.0.0).
    R.string.accent_teal to 0xFF_00_E5_C7.toInt(),
    R.string.accent_aqua to 0xFF70DCE8.toInt(),
    R.string.accent_amber to 0xFFFFC107.toInt(),
    R.string.accent_lime to 0xFF9CCC65.toInt(),
    R.string.accent_coral to 0xFFFF7043.toInt(),
    R.string.accent_sky to 0xFF64B5F6.toInt(),
    R.string.accent_gold to 0xFFFFD166.toInt(),
    R.string.accent_white to 0xFFFFFFFF.toInt()
)

val DEFAULT_TAGS = listOf("Before", "After", "Damage", "Inspection", "Delivery", "Site visit")

/** App theme. SYSTEM follows the phone; camera, viewer and map stay dark in every mode. */
enum class ThemeMode(@StringRes val labelRes: Int) {
    SYSTEM(R.string.theme_system),
    LIGHT(R.string.theme_light),
    DARK(R.string.theme_dark)
}

enum class MockPolicy(@StringRes val labelRes: Int) {
    FLAG(R.string.mock_flag),
    BLOCK(R.string.mock_block)
}

/** Photo shape. [ratio] is long side / short side. 1:1 is cropped from a 4:3 capture. */
enum class AspectChoice(val label: String, val ratio: Float) {
    R4_3("4:3", 4f / 3f),
    R16_9("16:9", 16f / 9f),
    R1_1("1:1", 1f);

    fun next(): AspectChoice {
        val all = values()
        return all[(ordinal + 1) % all.size]
    }
}

/** Everything the user can configure. Persisted by [SettingsRepo]. */
data class AppSettings(
    val note: String = "",
    val template: StampTemplate = StampTemplate.FULL,
    val position: StampPosition = StampPosition.BOTTOM,
    val showMap: Boolean = true,
    val showAddress: Boolean = true,
    val showCoords: Boolean = true,
    val showDateTime: Boolean = true,
    val showAccuracy: Boolean = false,
    val showAltitude: Boolean = false,
    val showHeading: Boolean = false,
    val showSpeed: Boolean = false,
    val showPlusCode: Boolean = false,
    val showWeather: Boolean = false,
    val showNote: Boolean = true,
    val showVerification: Boolean = false,
    val showLogo: Boolean = true,
    val dateFormat: String = "dd MMM yyyy",
    val clockFormat: ClockFormat = ClockFormat.H12,
    /** Empty string means "use the device time zone". */
    val timeZoneId: String = "",
    val showTimeZone: Boolean = false,
    val showSeconds: Boolean = false,
    val watermark: String = "",
    /** Bumped whenever the logo file changes so the UI reloads it. */
    val logoVersion: Int = 0,
    val gridOn: Boolean = false,
    val levelOn: Boolean = false,
    val timerSeconds: Int = 0,
    val burstCount: Int = 1,
    val megapixels: Int = 12,
    val aspect: AspectChoice = AspectChoice.R4_3,
    val vibrate: Boolean = true,
    val mockPolicy: MockPolicy = MockPolicy.FLAG,
    val style: StampStyle = StampStyle.GLASS,
    val accent: Int = STAMP_ACCENTS[0].second,
    /** Card opacity in percent (30–100). */
    val opacity: Int = 70,
    /** Text size in percent of the default (80–140). */
    val textScale: Int = 100,
    val coordFormat: CoordFormat = CoordFormat.DECIMAL,
    val units: Units = Units.METRIC,
    val flash: FlashChoice = FlashChoice.OFF,
    val volumeShutter: Boolean = true,
    val mirrorFront: Boolean = true,
    val showCompass: Boolean = true,
    val shutterSound: Boolean = false,
    val tags: List<String> = DEFAULT_TAGS,
    /** Empty string means "no project". */
    val projectId: String = "",
    val onboardingDone: Boolean = false,
    /** 5.0.0: appended key. */
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /** 5.2.0: site report "Prepared by" line and photos per page (1 or 2). */
    val preparedBy: String = "",
    val reportPerPage: Int = 1,
    /** 5.2.0: add "Taken with Wiz GPS Camera" + the Play link to shared captions (text only, ON by default). */
    val sharePromo: Boolean = true
)

class SettingsRepo(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("wiz_settings", Context.MODE_PRIVATE)

    var settings by mutableStateOf(load())
        private set

    fun update(change: (AppSettings) -> AppSettings) {
        val next = change(settings)
        settings = next
        save(next)
    }

    private inline fun <reified E : Enum<E>> enumOf(name: String?, default: E): E =
        enumValues<E>().firstOrNull { it.name == name } ?: default

    private fun load(): AppSettings {
        val d = AppSettings()
        fun b(key: String, def: Boolean) = prefs.getBoolean(key, def)
        fun i(key: String, def: Int) = prefs.getInt(key, def)
        fun s(key: String, def: String) = prefs.getString(key, def) ?: def
        // 3.0.0: the old default accent (yellow) moves to the new Electric Teal once. Later choices are kept.
        if (!prefs.getBoolean("accentMigrated3", false)) {
            val e = prefs.edit().putBoolean("accentMigrated3", true)
            if (prefs.getInt("accent", d.accent) == LEGACY_YELLOW_ARGB) e.putInt("accent", d.accent)
            e.apply()
        }
        return AppSettings(
            note = s("note", d.note),
            template = enumOf(prefs.getString("template", null), d.template),
            position = enumOf(prefs.getString("position", null), d.position),
            showMap = b("showMap", d.showMap),
            showAddress = b("showAddress", d.showAddress),
            showCoords = b("showCoords", d.showCoords),
            showDateTime = b("showDateTime", d.showDateTime),
            showAccuracy = b("showAccuracy", d.showAccuracy),
            showAltitude = b("showAltitude", d.showAltitude),
            showHeading = b("showHeading", d.showHeading),
            showSpeed = b("showSpeed", d.showSpeed),
            showPlusCode = b("showPlusCode", d.showPlusCode),
            showWeather = b("showWeather", d.showWeather),
            showNote = b("showNote", d.showNote),
            showVerification = b("showVerification", d.showVerification),
            showLogo = b("showLogo", d.showLogo),
            dateFormat = s("dateFormat", d.dateFormat),
            clockFormat = enumOf(prefs.getString("clockFormat", null), d.clockFormat),
            timeZoneId = s("timeZoneId", d.timeZoneId),
            showTimeZone = b("showTimeZone", d.showTimeZone),
            showSeconds = b("showSeconds", d.showSeconds),
            watermark = s("watermark", d.watermark),
            logoVersion = i("logoVersion", d.logoVersion),
            gridOn = b("gridOn", d.gridOn),
            levelOn = b("levelOn", d.levelOn),
            timerSeconds = i("timerSeconds", d.timerSeconds),
            burstCount = i("burstCount", d.burstCount),
            megapixels = i("megapixels", d.megapixels),
            aspect = enumOf(prefs.getString("aspect", null), d.aspect),
            vibrate = b("vibrate", d.vibrate),
            mockPolicy = enumOf(prefs.getString("mockPolicy", null), d.mockPolicy),
            style = enumOf(prefs.getString("style", null), d.style),
            accent = i("accent", d.accent),
            opacity = i("opacity", d.opacity).coerceIn(30, 100),
            textScale = i("textScale", d.textScale).coerceIn(80, 140),
            coordFormat = enumOf(prefs.getString("coordFormat", null), d.coordFormat),
            units = enumOf(prefs.getString("units", null), d.units),
            flash = enumOf(prefs.getString("flash", null), d.flash),
            volumeShutter = b("volumeShutter", d.volumeShutter),
            mirrorFront = b("mirrorFront", d.mirrorFront),
            showCompass = b("showCompass", d.showCompass),
            shutterSound = b("shutterSound", d.shutterSound),
            tags = prefs.getString("tags", null)?.split('\n')?.filter { it.isNotBlank() } ?: d.tags,
            projectId = s("projectId", d.projectId),
            onboardingDone = b("onboardingDone", d.onboardingDone),
            themeMode = enumOf(prefs.getString("themeMode", null), d.themeMode),
            preparedBy = s("preparedBy", d.preparedBy),
            reportPerPage = i("reportPerPage", d.reportPerPage).coerceIn(1, 2),
            sharePromo = b("sharePromo", d.sharePromo)
        )
    }

    private fun save(n: AppSettings) {
        prefs.edit()
            .putString("note", n.note)
            .putString("template", n.template.name)
            .putString("position", n.position.name)
            .putBoolean("showMap", n.showMap)
            .putBoolean("showAddress", n.showAddress)
            .putBoolean("showCoords", n.showCoords)
            .putBoolean("showDateTime", n.showDateTime)
            .putBoolean("showAccuracy", n.showAccuracy)
            .putBoolean("showAltitude", n.showAltitude)
            .putBoolean("showHeading", n.showHeading)
            .putBoolean("showSpeed", n.showSpeed)
            .putBoolean("showPlusCode", n.showPlusCode)
            .putBoolean("showWeather", n.showWeather)
            .putBoolean("showNote", n.showNote)
            .putBoolean("showVerification", n.showVerification)
            .putBoolean("showLogo", n.showLogo)
            .putString("dateFormat", n.dateFormat)
            .putString("clockFormat", n.clockFormat.name)
            .putString("timeZoneId", n.timeZoneId)
            .putBoolean("showTimeZone", n.showTimeZone)
            .putBoolean("showSeconds", n.showSeconds)
            .putString("watermark", n.watermark)
            .putInt("logoVersion", n.logoVersion)
            .putBoolean("gridOn", n.gridOn)
            .putBoolean("levelOn", n.levelOn)
            .putInt("timerSeconds", n.timerSeconds)
            .putInt("burstCount", n.burstCount)
            .putInt("megapixels", n.megapixels)
            .putString("aspect", n.aspect.name)
            .putBoolean("vibrate", n.vibrate)
            .putString("mockPolicy", n.mockPolicy.name)
            .putString("style", n.style.name)
            .putInt("accent", n.accent)
            .putInt("opacity", n.opacity)
            .putInt("textScale", n.textScale)
            .putString("coordFormat", n.coordFormat.name)
            .putString("units", n.units.name)
            .putString("flash", n.flash.name)
            .putBoolean("volumeShutter", n.volumeShutter)
            .putBoolean("mirrorFront", n.mirrorFront)
            .putBoolean("showCompass", n.showCompass)
            .putBoolean("shutterSound", n.shutterSound)
            .putString("tags", n.tags.joinToString("\n"))
            .putString("projectId", n.projectId)
            .putBoolean("onboardingDone", n.onboardingDone)
            .putString("themeMode", n.themeMode.name)
            .putString("preparedBy", n.preparedBy)
            .putInt("reportPerPage", n.reportPerPage)
            .putBoolean("sharePromo", n.sharePromo)
            .apply()
    }
}

/** One GPS fix, with enough detail to judge how fresh and trustworthy it is. */
data class GpsFix(
    val lat: Double,
    val lon: Double,
    val accuracyM: Float?,
    val altitudeM: Double?,
    val speedMps: Float?,
    val isMock: Boolean,
    val elapsedRealtimeNanos: Long
) {
    fun ageSeconds(): Int =
        ((SystemClock.elapsedRealtimeNanos() - elapsedRealtimeNanos) / 1_000_000_000L).toInt().coerceAtLeast(0)
}

/** A frozen snapshot of everything that gets printed on (and embedded in) one photo. */
data class StampData(
    val lat: Double?,
    val lon: Double?,
    val accuracyM: Float?,
    val fixAgeS: Int?,
    val altitudeM: Double?,
    val speedKmh: Float?,
    val headingDeg: Float?,
    val headingTrue: Boolean,
    val address: String?,
    val addressCached: Boolean,
    val weather: String?,
    val plusCode: String?,
    val timeMs: Long,
    val timeStatus: TimeSync.Status,
    val clockDeviationMs: Long,
    val mock: Boolean,
    val note: String,
    val photoId: String,
    val projectName: String = ""
)

fun newPhotoId(): String =
    "WGC-" + UUID.randomUUID().toString().replace("-", "").take(6).uppercase(Locale.US)

fun buildStampData(
    s: AppSettings,
    fix: GpsFix?,
    address: String?,
    addressCached: Boolean,
    weather: String?,
    magneticHeading: Float?,
    declination: Float?,
    photoId: String,
    projectName: String = ""
): StampData {
    val t = TimeSync.now()
    val heading = magneticHeading?.let { ((it + (declination ?: 0f)) % 360f + 360f) % 360f }
    return StampData(
        lat = fix?.lat,
        lon = fix?.lon,
        accuracyM = fix?.accuracyM,
        fixAgeS = fix?.ageSeconds(),
        altitudeM = fix?.altitudeM,
        speedKmh = fix?.speedMps?.let { it * 3.6f },
        headingDeg = heading,
        headingTrue = declination != null,
        address = if (fix != null) address else null,
        addressCached = addressCached,
        weather = if (fix != null) weather else null,
        plusCode = fix?.let { PlusCode.encode(it.lat, it.lon) },
        timeMs = t.millis,
        timeStatus = t.status,
        clockDeviationMs = t.deviationMs,
        mock = fix?.isMock == true,
        note = s.note.trim(),
        photoId = photoId,
        projectName = projectName
    )
}
