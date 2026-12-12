package com.wizlabs.gpscamera

import android.app.Activity
import android.os.Process
import android.os.SystemClock
import android.util.Log
import androidx.camera.view.PreviewView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer

/**
 * Startup timing, logged once per process under the tag "WizPerf" (no data leaves the phone):
 * - camera_open: from the start of the CameraX bind to the first preview frame;
 * - cold_to_preview: from process start to the first preview frame.
 * The first preview frame is also the moment the app is "fully drawn" for Play's startup vitals.
 */
object Perf {
    private var bindAt = 0L
    private var done = false

    fun bindStarted() { if (!done) bindAt = SystemClock.elapsedRealtime() }

    fun watchFirstFrame(pv: PreviewView, owner: LifecycleOwner, activity: Activity?) {
        if (done) return
        pv.previewStreamState.observe(owner, object : Observer<PreviewView.StreamState> {
            override fun onChanged(value: PreviewView.StreamState) {
                if (value != PreviewView.StreamState.STREAMING || done) return
                done = true
                pv.previewStreamState.removeObserver(this)
                val now = SystemClock.elapsedRealtime()
                Log.i("WizPerf", "camera_open=${now - bindAt}ms cold_to_preview=${now - Process.getStartElapsedRealtime()}ms")
                activity?.reportFullyDrawn()
            }
        })
    }
}
