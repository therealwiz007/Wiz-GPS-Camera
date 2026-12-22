package com.wizlabs.gpscamera.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Wiz GPS Camera icon set: 24 dp grid, 1.75 dp rounded line style, one family for the whole app.
 * Replaces material-icons-extended (PLAN §4). `Icons.Filled` / `Outlined` / `AutoMirrored.Filled` keep the
 * old call sites readable; every name maps to one hand-drawn path.
 */
object Icons {
    object Filled {
        val AddPhoto by lazy { line("AddPhoto", "M4 8h11v12H4z M4 17l3.5-3.5 3 3 M18 3v6 M15 6h6") }
        val Add by lazy { line("Add", "M12 5v14 M5 12h14") }
        val ArrowBack by lazy { line("ArrowBack", "M19 12H5 M11 6l-6 6 6 6", true) }
        val AspectRatio by lazy { line("AspectRatio", "M3 6h18v12H3z M7 10v4h3 M17 14v-4h-3") }
        val BurstMode by lazy { line("BurstMode", "M8 6h12v11H8z M4 9v11h13 M11 14l2.5-3 2 2.5 1.5-1.5") }
        val CalendarToday by lazy { line("CalendarToday", "M4 6h16v14H4z M4 10h16 M8 3v4 M16 3v4") }
        val CameraAlt by lazy { line("CameraAlt", "M4 8h3l1.5-2h7L17 8h3v11H4z M12 10.5a3.25 3.25 0 1 0 0 6.5 3.25 3.25 0 0 0 0-6.5z") }
        val Cameraswitch by lazy { line("Cameraswitch", "M5 9a7 7 0 0 1 12-3 M17 3v3h-3 M19 15a7 7 0 0 1-12 3 M7 21v-3h3 M12 10.5a1.5 1.5 0 1 0 0 3 1.5 1.5 0 0 0 0-3z") }
        val Check by lazy { line("Check", "M5 12.5l4.5 4.5L19 7.5") }
        val Chat by lazy { line("Chat", "M4 5h16v11H10l-5 4v-4H4z") }
        val Close by lazy { line("Close", "M6 6l12 12 M18 6L6 18") }
        val Cloud by lazy { line("Cloud", "M7 18a4 4 0 0 1-.5-8 5.5 5.5 0 0 1 10.6 1.5A3.3 3.3 0 0 1 17 18z") }
        val Delete by lazy { line("Delete", "M5 7h14 M10 4h4 M7 7l1 13h8l1-13 M10 11v5 M14 11v5") }
        val Download by lazy { line("Download", "M12 4v11 M7 11l5 5 5-5 M5 20h14") }
        val Edit by lazy { line("Edit", "M4 20h4L19 9l-4-4L4 16z M13 7l4 4") }
        val Explore by lazy { line("Explore", "M12 4a8 8 0 1 0 0 16 8 8 0 0 0 0-16z M15.5 8.5l-2 5-5 2 2-5z") }
        val Exposure by lazy { line("Exposure", "M4 4h16v16H4z M8 8v6 M5 11h6 M13.5 16h5") }
        val Fingerprint by lazy { line("Fingerprint", "M12 4a8 8 0 0 0-8 8 M12 4a8 8 0 0 1 8 8v2 M12 8a4 4 0 0 0-4 4c0 3-1 5-2 6 M12 8a4 4 0 0 1 4 4c0 3 .5 5 1 7 M12 12c0 3-.5 5-2 7") }
        val FlashAuto by lazy { line("FlashAuto", "M11 3L5 13h5l-1 8 7-10h-5z M18 3l-1.5 4 M18 3l1.5 4 M17 5.5h2") }
        val FlashOff by lazy { line("FlashOff", "M13 3L6 13.5h5L10 21l8-11h-5z M4 4l16 16") }
        val FlashOn by lazy { line("FlashOn", "M13 3L6 13.5h5L10 21l8-11h-5z") }
        val FlashlightOn by lazy { line("FlashlightOn", "M8 3h8v4l-2 3v11h-4V10L8 7z") }
        val Flip by lazy { line("Flip", "M12 4v16 M8 7L3 17h5z M16 7l5 10h-5z") }
        val Folder by lazy { line("Folder", "M3 7a2 2 0 0 1 2-2h4l2 2h8a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z") }
        val FormatSize by lazy { line("FormatSize", "M4 18l5-12 5 12 M5.8 14h6.4 M16 18l2.5-6 2.5 6 M16.8 16.2h3.4") }
        val GpsFixed by lazy { line("GpsFixed", "M12 7a5 5 0 1 0 0 10 5 5 0 0 0 0-10z M12 11a1 1 0 1 0 0 2 1 1 0 0 0 0-2z M12 2v3 M12 19v3 M2 12h3 M19 12h3") }
        val Grid3x3 by lazy { line("Grid3x3", "M4 4h16v16H4z M9.3 4v16 M14.7 4v16 M4 9.3h16 M4 14.7h16") }
        val GridOff by lazy { line("GridOff", "M4 4h16v16H4z M9.3 4v16 M14.7 4v16 M4 9.3h16 M4 14.7h16 M3 3l18 18") }
        val GridOn by lazy { line("GridOn", "M4 4h16v16H4z M9.3 4v16 M14.7 4v16 M4 9.3h16 M4 14.7h16") }
        val GridView by lazy { line("GridView", "M4 4h6v6H4z M14 4h6v6h-6z M4 14h6v6H4z M14 14h6v6h-6z") }
        val HighQuality by lazy { line("HighQuality", "M4 6h16v12H4z M8 9v6 M12 9v6 M8 12h4 M16.5 9a2 2 0 1 0 0 6") }
        val Image by lazy { line("Image", "M4 5h16v14H4z M4 16l4.5-4.5 3.5 3.5 3-3 5 5 M15.5 9.5h.01") }
        val Info by lazy { line("Info", "M12 4a8 8 0 1 0 0 16 8 8 0 0 0 0-16z M12 11v5 M12 8h.01") }
        val Label by lazy { line("Label", "M4 6h12l5 6-5 6H4z") }
        val Layers by lazy { line("Layers", "M12 3l9 5-9 5-9-5z M3 13l9 5 9-5") }
        val Map by lazy { line("Map", "M3 6l6-2 6 2 6-2v14l-6 2-6-2-6 2z M9 4v14 M15 6v14") }
        val MyLocation by lazy { line("MyLocation", "M12 8a4 4 0 1 0 0 8 4 4 0 0 0 0-8z M12 3v3 M12 18v3 M3 12h3 M18 12h3") }
        val Navigation by lazy { line("Navigation", "M12 3l7 17-7-4-7 4z") }
        val Opacity by lazy { line("Opacity", "M12 4c3 4 6 7 6 10.5a6 6 0 0 1-12 0C6 11 9 8 12 4z") }
        val Palette by lazy { line("Palette", "M12 4a8 8 0 1 0 0 16c1.5 0 2-1 1.5-2s0-2 1.5-2h2a3 3 0 0 0 3-3 8 8 0 0 0-8-9z M8 11h.01 M12 8h.01 M16 11h.01") }
        val Place by lazy { line("Place", "M12 21s-6.5-6-6.5-11a6.5 6.5 0 0 1 13 0c0 5-6.5 11-6.5 11z M12 7.5a2.5 2.5 0 1 0 0 5 2.5 2.5 0 0 0 0-5z") }
        val Public by lazy { line("Public", "M12 4a8 8 0 1 0 0 16 8 8 0 0 0 0-16z M4 12h16 M12 4c3 3 3 13 0 16 M12 4c-3 3-3 13 0 16") }
        val Schedule by lazy { line("Schedule", "M12 4a8 8 0 1 0 0 16 8 8 0 0 0 0-16z M12 8v4.5l3 1.5") }
        val School by lazy { line("School", "M2 9l10-5 10 5-10 5z M6 11.5V16c0 1.5 3 3 6 3s6-1.5 6-3v-4.5") }
        val Search by lazy { line("Search", "M10.5 4a6.5 6.5 0 1 0 0 13 6.5 6.5 0 0 0 0-13z M15.5 15.5L20 20") }
        val SelectAll by lazy { line("SelectAll", "M4 4h16v16H4z M8.5 12l2.5 2.5 4.5-5") }
        val Settings by lazy { line("Settings", "M4 7h9 M17 7h3 M4 17h3 M11 17h9 M15 4.5v5 M9 14.5v5") }
        val Share by lazy { line("Share", "M18 8a2.5 2.5 0 1 0 0-5 2.5 2.5 0 0 0 0 5z M6 14.5a2.5 2.5 0 1 0 0-5 2.5 2.5 0 0 0 0 5z M18 21a2.5 2.5 0 1 0 0-5 2.5 2.5 0 0 0 0 5z M8.2 10.8l7.6-4.4 M8.2 13.2l7.6 4.4") }
        val Shield by lazy { line("Shield", "M12 3l7 3v5.5c0 4.2-2.9 7.7-7 9-4.1-1.3-7-4.8-7-9V6z M9 12l2.2 2.2L15.2 10") }
        val Speed by lazy { line("Speed", "M4 17a8 8 0 1 1 16 0 M12 17l4-5") }
        val SquareFoot by lazy { line("SquareFoot", "M4 4v16h16z M4 14h3 M4 10h2 M10 20v-3 M14 20v-2") }
        val Star by lazy { line("Star", "M12 4l2.4 5 5.4.7-4 3.7 1 5.4-4.8-2.6-4.8 2.6 1-5.4-4-3.7 5.4-.7z") }
        val Straighten by lazy { line("Straighten", "M3 8h18v8H3z M7 8v3 M11 8v4 M15 8v3") }
        val Style by lazy { line("Style", "M6 4h9l3 3v13H6z M9 11h6 M9 15h6") }
        val Tag by lazy { line("Tag", "M4 12V5h7l9 9-7 7z M8 8.5h.01") }
        val Terrain by lazy { line("Terrain", "M3 19l6-10 4 6 2-3 6 7z") }
        val Timer by lazy { line("Timer", "M12 7a7 7 0 1 0 0 14 7 7 0 0 0 0-14z M12 10v4l2.5 1.5 M9.5 3h5") }
        val Timer10 by lazy { Timer }
        val Timer3 by lazy { Timer }
        val Verified by lazy { line("Verified", "M12 4a8 8 0 1 0 0 16 8 8 0 0 0 0-16z M8.5 12l2.5 2.5 4.5-5") }
        val VerifiedUser by lazy { Shield }
        val VerticalAlignBottom by lazy { line("VerticalAlignBottom", "M12 4v11 M7 11l5 5 5-5 M5 20h14") }
        val Vibration by lazy { line("Vibration", "M9 4h6v16H9z M5 8v8 M19 8v8") }
        val VolumeUp by lazy { line("VolumeUp", "M4 10v4h4l5 4V6L8 10z M16 9a4 4 0 0 1 0 6") }
        val Warning by lazy { line("Warning", "M12 4L3 19h18z M12 10v4 M12 17h.01") }
        val Zip by lazy { line("Zip", "M5 4h14v16H5z M12 4v3 M12 9v2 M12 13v2 M10.5 15h3v3h-3z") }
        val Widget by lazy { line("Widget", "M4 4h7v7H4z M13 4h7v7h-7z M4 13h7v7H4z M16.5 13v7 M13 16.5h7") }
        val Sparkle by lazy { line("Sparkle", "M12 4v5 M12 15v5 M4 12h5 M15 12h5") }
        val Face by lazy { line("Face", "M12 4a8 8 0 1 0 0 16 8 8 0 0 0 0-16z M9 10h.01 M15 10h.01 M9 14c1 1.3 5 1.3 6 0") }
        val Language by lazy { Public }
        val Mail by lazy { line("Mail", "M4 6h16v12H4z M4 7.5l8 6 8-6") }
    }

    object Outlined {
        val PhotoLibrary by lazy { line("PhotoLibrary", "M7 4h13v13H7z M4 7v13h13 M9 14.5l3-3.5 2 2.5 1.5-2 2 3") }
    }

    object AutoMirrored {
        object Filled {
            val ArrowBack by lazy { line("ArrowBack", "M19 12H5 M11 6l-6 6 6 6", true) }
            val KeyboardArrowRight by lazy { line("KeyboardArrowRight", "M9 6l6 6-6 6", true) }
            val DriveFileMove by lazy { line("DriveFileMove", "M3 7a2 2 0 0 1 2-2h4l2 2h8a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z M11 12.5h5 M14 10.5l2 2-2 2", true) }
        }
    }
}

private fun line(name: String, d: String, mirror: Boolean = false): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f, autoMirror = mirror).apply {
        addPath(
            pathData = addPathNodes(d), fill = null,
            stroke = SolidColor(Color.Black), strokeLineWidth = 1.75f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
        )
    }.build()
