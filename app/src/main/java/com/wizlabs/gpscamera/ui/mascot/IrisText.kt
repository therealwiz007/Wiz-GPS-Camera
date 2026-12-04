package com.wizlabs.gpscamera.ui.mascot

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.wizlabs.gpscamera.R
import com.wizlabs.gpscamera.engine.IrisLine
import com.wizlabs.gpscamera.engine.IrisState

/** The localised short line for what Iris says (real `Text`, the mascot itself is decorative). */
@Composable
fun irisText(s: IrisState): String? = when (s.line) {
    null -> null
    IrisLine.NEED_LOCATION -> stringResource(R.string.iris_need_location)
    IrisLine.DENIED -> stringResource(R.string.iris_denied)
    IrisLine.SEARCHING -> stringResource(R.string.iris_searching)
    IrisLine.SEARCHING_ACC -> stringResource(R.string.iris_searching_acc, s.arg ?: 0)
    IrisLine.LOCKED -> stringResource(R.string.iris_locked, s.arg ?: 0)
    IrisLine.GPS_OFF -> stringResource(R.string.iris_gps_off)
    IrisLine.NO_PHOTOS -> stringResource(R.string.iris_no_photos)
    IrisLine.REPORT_SAVED -> stringResource(R.string.iris_report_saved)
    IrisLine.ZIP_DONE -> stringResource(R.string.iris_zip_done)
    IrisLine.FIRST_PHOTO -> stringResource(R.string.iris_first_photo)
    IrisLine.MILESTONE -> stringResource(R.string.iris_milestone, s.arg ?: 0)
    IrisLine.MOCK_ON -> stringResource(R.string.iris_mock_on)
    IrisLine.ONBOARD_1 -> stringResource(R.string.iris_onboard_1)
    IrisLine.ONBOARD_2 -> stringResource(R.string.iris_onboard_2)
    IrisLine.ONBOARD_3 -> stringResource(R.string.iris_onboard_3)
}
