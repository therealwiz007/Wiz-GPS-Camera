package com.wizlabs.gpscamera

import android.content.Context
import org.osmdroid.config.Configuration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

/**
 * Cold-start work that does not need the main thread. Started first thing in `MainActivity.onCreate`, it:
 * - forces the SharedPreferences files the first frame reads to load from disk (the main thread then finds them
 *   in memory instead of waiting on storage), and
 * - runs osmdroid's `Configuration.load` (a prefs read plus directory setup); MapViews call [awaitMap] first.
 */
object Startup {
    private val mapReady = CountDownLatch(1)
    @Volatile private var started = false

    private val PREFS = listOf("wiz_settings", "wiz_timesync", "wizfeel", "wiz_stats", "wiz_projects", "wiz_update", "wiz_review")

    fun begin(context: Context) {
        if (started) return
        started = true
        val app = context.applicationContext
        thread(name = "wiz-startup", isDaemon = true) {
            try {
                for (name in PREFS) runCatching { app.getSharedPreferences(name, Context.MODE_PRIVATE).all }
                configureMap(app)
            } finally {
                mapReady.countDown()
            }
        }
    }

    private fun configureMap(app: Context) {
        // load() resets the user agent from prefs, so set ours AFTER it (OSM blocks the default agent).
        Configuration.getInstance().load(app, app.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        Configuration.getInstance().apply {
            userAgentValue = "WizGPSCamera/${BuildConfig.VERSION_NAME} (${app.packageName})"
            osmdroidBasePath = java.io.File(app.cacheDir, "osmdroid")
            osmdroidTileCache = java.io.File(app.cacheDir, "osmdroid/tiles")
        }
    }

    /** Call before creating a MapView. Returns at once when [begin] never ran (widget, tests). */
    fun awaitMap(context: Context) {
        if (!started) { started = true; configureMap(context.applicationContext); mapReady.countDown(); return }
        mapReady.await(3, TimeUnit.SECONDS)
    }
}
