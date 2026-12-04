package com.wizlabs.gpscamera

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * IBM Plex Sans (titles + wordmark, OFL, static SemiBold and Bold, Latin + Latin-ext subset) and Roboto Mono
 * (coordinates, time, accuracy). Body copy uses the system sans (Roboto).
 */
val PlexFamily = FontFamily(
    Font(R.font.gps_plex_semibold, FontWeight.Medium),
    Font(R.font.gps_plex_semibold, FontWeight.SemiBold),
    Font(R.font.gps_plex_bold, FontWeight.Bold)
)

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val MonoFamily = FontFamily(
    Font(R.font.gps_mono, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.gps_mono, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500)))
)

/** Scale (PLAN 5.3): titles 20-21 sp, body 14-16, captions 11-12; max weight SemiBold (Bold only for the "Wiz" wordmark). */
val GpsTypography = Typography(
    displaySmall = TextStyle(fontFamily = PlexFamily, fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold),
    headlineSmall = TextStyle(fontFamily = PlexFamily, fontSize = 21.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontFamily = PlexFamily, fontSize = 21.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontFamily = PlexFamily, fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontFamily = PlexFamily, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.2.sp),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
)

val MonoBody = TextStyle(fontFamily = MonoFamily, fontSize = 14.sp, lineHeight = 18.sp)
val MonoSmall = TextStyle(fontFamily = MonoFamily, fontSize = 12.sp, lineHeight = 16.sp)