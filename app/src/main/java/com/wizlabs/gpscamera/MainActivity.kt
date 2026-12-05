package com.wizlabs.gpscamera

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.LaunchedEffect
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.wizlabs.gpscamera.ui.motion.LocalWizFeel
import com.wizlabs.gpscamera.ui.motion.WizFeel
import com.wizlabs.gpscamera.ui.motion.WizSettings
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.osmdroid.config.Configuration

private enum class Screen { CAMERA, GALLERY, SETTINGS }

/** Launch intents from the home-screen widget and the app shortcuts. Counters (not flags) so a repeat tap re-triggers. */
object LaunchIntents {
    const val EXTRA_OPEN_CAMERA = "open_camera"
    const val ACTION_NEW_PHOTO = "com.wizlabs.gpscamera.action.NEW_PHOTO"
    const val ACTION_EXPORT_PROJECT = "com.wizlabs.gpscamera.action.EXPORT_PROJECT"
    var openCamera by androidx.compose.runtime.mutableIntStateOf(0)
        private set
    var openExport by androidx.compose.runtime.mutableIntStateOf(0)
        private set

    /** Reads the intent. The GPS gate still decides whether the camera may open: nothing here skips it. */
    fun handle(intent: android.content.Intent?) {
        intent ?: return
        when {
            intent.action == ACTION_EXPORT_PROJECT -> openExport++
            intent.action == ACTION_NEW_PHOTO || intent.getBooleanExtra(EXTRA_OPEN_CAMERA, false) -> openCamera++
        }
    }
}

class MainActivity : ComponentActivity() {
    private var update: com.wizlabs.update.WizUpdate? = null
    private var feel: WizFeel? = null

    override fun dispatchTouchEvent(ev: android.view.MotionEvent): Boolean {
        if (ev.actionMasked == android.view.MotionEvent.ACTION_DOWN) MotionIdle.onTouch()
        return super.dispatchTouchEvent(ev)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        // load() resets the user agent from prefs, so set ours AFTER it (OSM blocks the default agent).
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        Configuration.getInstance().apply {
            userAgentValue = "WizGPSCamera/${BuildConfig.VERSION_NAME} ($packageName)"
            osmdroidBasePath = java.io.File(cacheDir, "osmdroid")
            osmdroidTileCache = java.io.File(cacheDir, "osmdroid/tiles")
        }
        TimeSync.init(applicationContext)
        WizSettings.load(this)
        val f = WizFeel(this) { window.decorView }
        feel = f
        setContent { CompositionLocalProvider(LocalWizFeel provides f) { ProvideWizMotion { WizApp() } } }
        LaunchIntents.handle(intent)
        AdsSetup.install(applicationContext)
        update = createWizUpdate(this)
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        LaunchIntents.handle(intent)
    }

    override fun onStop() { feel?.release(); QuickCaptureWidget.refresh(this); super.onStop() }


    override fun onResume() { super.onResume(); update?.onResume() }
    override fun onPause() { update?.onPause(); super.onPause() }
    override fun onDestroy() { update?.onDestroy(); update = null; super.onDestroy() }

    // Volume up/down act as a shutter button while the camera screen is showing.
    private fun isVolume(keyCode: Int) =
        keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val handler = ShutterKeys.handler
        if (isVolume(keyCode) && handler != null) {
            if (event.repeatCount == 0) handler()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        if (isVolume(keyCode) && ShutterKeys.handler != null) return true
        return super.onKeyUp(keyCode, event)
    }
}

@Composable
private fun WizApp() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val repo = remember { SettingsRepo(context) }
    val projects = remember { ProjectStore(context) }
    val location = remember { LocationEngine(context) }
    val sensors = remember { SensorHub(context) }
    var screen by remember { mutableStateOf(Screen.CAMERA) }

    // GPS and sensors only run while the app is visible.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    sensors.start()
                    location.start()
                }
                Lifecycle.Event.ON_STOP -> {
                    sensors.stop()
                    location.stop()
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sensors.stop()
            location.stop()
        }
    }

    // The update card never appears during onboarding or the GPS gate (the camera reports its own busy state).
    androidx.compose.runtime.SideEffect {
        GpsUi.onCamera = screen == Screen.CAMERA
        GpsUi.onboarding = !repo.settings.onboardingDone
        if (screen != Screen.CAMERA) GpsUi.cameraBusy = false
    }
    BackHandler(enabled = screen != Screen.CAMERA) { screen = Screen.CAMERA }
    // Widget / shortcut launches. The gate above still decides whether the camera may open.
    LaunchedEffect(LaunchIntents.openCamera) { if (LaunchIntents.openCamera > 0) screen = Screen.CAMERA }
    LaunchedEffect(LaunchIntents.openExport) { if (LaunchIntents.openExport > 0) screen = Screen.GALLERY }
    val peek = LocalBackPeek.current
    // Once the back transition has played, drop the peek so the next visit starts full size.
    LaunchedEffect(screen) { kotlinx.coroutines.delay(650); if (peek != null && !peek.dragging) peek.reset() }

    GpsTheme(repo.settings.themeMode) {
        if (!repo.settings.onboardingDone) {
            Onboarding(repo = repo, onDone = { repo.update { it.copy(onboardingDone = true) } })
        } else {
            // The app stays closed until precise location is allowed, GPS is on and a fresh fix exists.
            GpsGate(location) {
                DisposableEffect(Unit) { GpsUi.gate = false; onDispose { GpsUi.gate = true } }
                // Camera is "home": other screens slide in from the right and back out to it.
                AnimatedContent(
                    targetState = screen,
                    transitionSpec = {
                        val forward = targetState != Screen.CAMERA
                        val dir = if (forward) 1 else -1
                        (slideInHorizontally(tween(320, easing = WizMotion.Emphasized)) { dir * it / 5 } + fadeIn(tween(240))) togetherWith
                            (slideOutHorizontally(tween(260)) { -dir * it / 8 } + fadeOut(tween(180)))
                    },
                    label = "screen"
                ) { current ->
                    when (current) {
                        Screen.CAMERA -> GpsDarkScope { CameraScreen(
                            repo = repo,
                            projects = projects,
                            location = location,
                            sensors = sensors,
                            onGallery = { screen = Screen.GALLERY },
                            onSettings = { screen = Screen.SETTINGS }
                        ) }
                        Screen.GALLERY -> GalleryScreen(repo = repo, projects = projects, onBack = { screen = Screen.CAMERA }, openExport = LaunchIntents.openExport)
                        Screen.SETTINGS -> Box(Modifier.fillMaxSize().backPeek("SETTINGS")) {
                            SettingsScreen(
                                repo = repo,
                                projects = projects,
                                location = location,
                                sensors = sensors,
                                onBack = { screen = Screen.CAMERA }
                            )
                        }
                    }
                }
            }
        }
    }
}
