package com.wizlabs.gpscamera

import android.app.Activity
import androidx.compose.ui.graphics.toArgb
import com.wizlabs.update.UpdatePalette
import com.wizlabs.update.WizUpdate

/** UI state read outside Compose (set from the app composable). */
internal object GpsUi {
    /** True while onboarding or the GPS gate is showing, or a capture / timer / sheet / dialog is active: no update card then. */
    @Volatile var onboarding = true
    @Volatile var gate = true
    @Volatile var cameraBusy = false
    val busy: Boolean get() = onboarding || gate || cameraBusy
    /** True when the camera is the visible screen (the card then sits above the shutter bar). */
    @Volatile var onCamera = false
}

internal fun createWizUpdate(activity: Activity): WizUpdate = WizUpdate(activity, object : WizUpdate.Host {
    override fun palette() = UpdatePalette(
        // The card only shows on the camera (home), which is always dark.
        GpsDarkPalette.surface.toArgb(), GpsDarkPalette.line.toArgb(), GpsDarkPalette.text.toArgb(), GpsDarkPalette.textSecondary.toArgb(),
        GpsDarkPalette.accent.toArgb(), GpsDarkPalette.onAccent.toArgb(), 20
    )
    /** PLAN §10: never during onboarding, the gate, a capture/timer, an open sheet or dialog, or while the keyboard is up. */
    override fun mayPromptNow(): Boolean {
        if (GpsUi.busy) return false
        val i = activity.window.decorView.rootWindowInsets
        return !(i != null && android.os.Build.VERSION.SDK_INT >= 30 && i.isVisible(android.view.WindowInsets.Type.ime()))
    }
    /** On the camera the card sits above the shutter bar so it never covers the primary action. */
    override fun barBottomOffsetPx() = if (GpsUi.onCamera) (176 * activity.resources.displayMetrics.density).toInt() else 0
    override fun appName() = activity.getString(R.string.app_full_name)
    override fun restartNote(): String? = null
}, BuildConfig.DEBUG)
