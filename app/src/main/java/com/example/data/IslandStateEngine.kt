package com.example.data

import android.app.ActivityOptions
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Build
import com.example.model.IslandActivity
import com.example.model.IslandPresentation
import com.example.model.MultitaskingLaunchMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Event-driven singleton state coordinator shared between:
 * - MainActivity / IslandViewModel (in-app live preview & controls)
 * - DynamicNotificationListener (real-time notifications & MediaSession callbacks)
 * - DynamicIslandAccessibilityService (hardware-accelerated Compose overlay)
 *
 * Zero polling loops: state updates only when OS callbacks or user gestures fire.
 */
object IslandStateEngine {

    interface MediaTransportDelegate {
        fun onPlayPause()
        fun onNext()
        fun onPrevious()
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var autoCollapseJob: Job? = null
    private var demoTimerJob: Job? = null
    private var mediaDelegate: MediaTransportDelegate? = null

    private val _activity = MutableStateFlow<IslandActivity>(IslandActivity.Idle)
    val activity: StateFlow<IslandActivity> = _activity.asStateFlow()

    private val _presentation = MutableStateFlow(IslandPresentation.MINIMAL_PILL)
    val presentation: StateFlow<IslandPresentation> = _presentation.asStateFlow()

    private val _isScreenInteractive = MutableStateFlow(true)
    val isScreenInteractive: StateFlow<Boolean> = _isScreenInteractive.asStateFlow()

    private val _isOverlayServiceRunning = MutableStateFlow(false)
    val isOverlayServiceRunning: StateFlow<Boolean> = _isOverlayServiceRunning.asStateFlow()

    private val _isNotificationServiceRunning = MutableStateFlow(false)
    val isNotificationServiceRunning: StateFlow<Boolean> = _isNotificationServiceRunning.asStateFlow()

    private val _detectedEventCount = MutableStateFlow(0)
    val detectedEventCount: StateFlow<Int> = _detectedEventCount.asStateFlow()

    private val _lastDetectedSource = MutableStateFlow("Menunggu event real-time")
    val lastDetectedSource: StateFlow<String> = _lastDetectedSource.asStateFlow()

    private val _multitaskingFeedback = MutableStateFlow<String?>(null)
    val multitaskingFeedback: StateFlow<String?> = _multitaskingFeedback.asStateFlow()

    private var cachedAutoCollapseSeconds: Int = 5

    fun updateAutoCollapseSeconds(seconds: Int) {
        cachedAutoCollapseSeconds = seconds
    }

    fun registerMediaDelegate(delegate: MediaTransportDelegate?) {
        mediaDelegate = delegate
    }

    fun setOverlayServiceRunning(running: Boolean) {
        _isOverlayServiceRunning.value = running
    }

    fun setNotificationServiceRunning(running: Boolean) {
        _isNotificationServiceRunning.value = running
    }

    fun setScreenInteractive(interactive: Boolean) {
        _isScreenInteractive.value = interactive
        if (!interactive && _presentation.value == IslandPresentation.EXPANDED_CARD) {
            _presentation.value = IslandPresentation.COMPACT_SPLIT
        }
    }

    fun postRealTimeActivity(
        newActivity: IslandActivity,
        autoExpand: Boolean = false,
        sourceLabel: String? = null
    ) {
        demoTimerJob?.cancel()
        _activity.value = newActivity
        if (newActivity !is IslandActivity.Idle) {
            _detectedEventCount.value = _detectedEventCount.value + 1
            sourceLabel?.let { _lastDetectedSource.value = it }
            _presentation.value = if (autoExpand) {
                IslandPresentation.EXPANDED_CARD
            } else {
                IslandPresentation.COMPACT_SPLIT
            }
            scheduleAutoCollapseIfNeeded()
        } else {
            _presentation.value = IslandPresentation.MINIMAL_PILL
        }
    }

    fun clearActivityIfMatches(id: String) {
        if (_activity.value.id == id) {
            _activity.value = IslandActivity.Idle
            _presentation.value = IslandPresentation.MINIMAL_PILL
            autoCollapseJob?.cancel()
        }
    }

    fun toggleExpandOrCollapse() {
        when (_presentation.value) {
            IslandPresentation.EXPANDED_CARD -> {
                _presentation.value = if (_activity.value is IslandActivity.Idle) {
                    IslandPresentation.MINIMAL_PILL
                } else {
                    IslandPresentation.COMPACT_SPLIT
                }
                autoCollapseJob?.cancel()
            }
            IslandPresentation.COMPACT_SPLIT,
            IslandPresentation.MINIMAL_PILL -> {
                if (_activity.value !is IslandActivity.Idle) {
                    _presentation.value = IslandPresentation.EXPANDED_CARD
                    scheduleAutoCollapseIfNeeded()
                }
            }
            IslandPresentation.HIDDEN -> Unit
        }
    }

    fun collapseToCompact() {
        autoCollapseJob?.cancel()
        _presentation.value = if (_activity.value is IslandActivity.Idle) {
            IslandPresentation.MINIMAL_PILL
        } else {
            IslandPresentation.COMPACT_SPLIT
        }
    }

    fun dismissCurrentActivity() {
        autoCollapseJob?.cancel()
        demoTimerJob?.cancel()
        _activity.value = IslandActivity.Idle
        _presentation.value = IslandPresentation.MINIMAL_PILL
    }

    fun toggleMediaPlayPause() {
        val current = _activity.value
        if (current is IslandActivity.MediaPlayback) {
            if (current.isDemo) {
                _activity.value = current.copy(isPlaying = !current.isPlaying)
            } else {
                mediaDelegate?.onPlayPause()
                _activity.value = current.copy(isPlaying = !current.isPlaying)
            }
            scheduleAutoCollapseIfNeeded()
        }
    }

    fun skipNextMedia() {
        val current = _activity.value
        if (current is IslandActivity.MediaPlayback) {
            if (current.isDemo) {
                _activity.value = current.copy(
                    title = if (current.title.contains("Starboy")) "Midnight City" else "Starboy (S23 Spatial)",
                    artist = if (current.artist.contains("Weeknd")) "M83 • Hi-Res Audio" else "The Weeknd • Dolby Atmos",
                    progress = 0.14f,
                    isPlaying = true
                )
            } else {
                mediaDelegate?.onNext()
            }
            scheduleAutoCollapseIfNeeded()
        }
    }

    fun skipPreviousMedia() {
        val current = _activity.value
        if (current is IslandActivity.MediaPlayback) {
            if (current.isDemo) {
                _activity.value = current.copy(progress = 0.05f, isPlaying = true)
            } else {
                mediaDelegate?.onPrevious()
            }
            scheduleAutoCollapseIfNeeded()
        }
    }

    fun triggerDemoScenario(scenario: DemoScenario) {
        demoTimerJob?.cancel()
        when (scenario) {
            DemoScenario.MEDIA -> {
                postRealTimeActivity(
                    newActivity = IslandActivity.MediaPlayback(
                        appName = "Spotify",
                        packageName = "com.spotify.music",
                        title = "Starboy (S23 Spatial)",
                        artist = "The Weeknd • Dolby Atmos",
                        isPlaying = true,
                        progress = 0.42f,
                        accentArgb = 0xFF1DB954L,
                        isDemo = true
                    ),
                    autoExpand = false,
                    sourceLabel = "Simulasi Media • Spotify"
                )
            }
            DemoScenario.WHATSAPP -> {
                postRealTimeActivity(
                    newActivity = IslandActivity.NotificationAlert(
                        id = "demo_wa_${System.currentTimeMillis()}",
                        appName = "WhatsApp",
                        packageName = "com.whatsapp",
                        title = "Raka Pratama",
                        message = "Bro, udah coba Dynamic Island di S23 Ultra? Smooth banget 120Hz!",
                        timestampLabel = "Baru saja",
                        accentArgb = 0xFF25D366L,
                        primaryActionLabel = "Balas Cepat",
                        secondaryActionLabel = "Tandai Dibaca",
                        isDemo = true
                    ),
                    autoExpand = true,
                    sourceLabel = "Simulasi Notifikasi • WhatsApp"
                )
            }
            DemoScenario.SUPER_FAST_CHARGING -> {
                postRealTimeActivity(
                    newActivity = IslandActivity.ChargingStatus(
                        batteryPercent = 84,
                        wattageLabel = "45W Super Fast 2.0",
                        isSuperFast = true,
                        isWireless = false,
                        accentArgb = 0xFF2CE5A7L
                    ),
                    autoExpand = true,
                    sourceLabel = "Simulasi Daya • Super Fast 2.0"
                )
            }
            DemoScenario.GALAXY_BUDS -> {
                postRealTimeActivity(
                    newActivity = IslandActivity.DeviceConnected(
                        deviceName = "Galaxy Buds2 Pro",
                        batteryPercent = 92,
                        subLabel = "ANC Aktif • SSC 24-bit Hi-Fi",
                        accentArgb = 0xFFA78BFAL
                    ),
                    autoExpand = true,
                    sourceLabel = "Simulasi Bluetooth • Galaxy Buds2 Pro"
                )
            }
            DemoScenario.TIMER -> {
                val total = 15 * 60
                var remaining = 4 * 60 + 38
                postRealTimeActivity(
                    newActivity = IslandActivity.TimerLive(
                        id = "demo_timer",
                        label = "Fokus Kerja",
                        remainingSeconds = remaining,
                        totalSeconds = total,
                        isRunning = true,
                        accentArgb = 0xFFFF9F0AL
                    ),
                    autoExpand = false,
                    sourceLabel = "Simulasi Timer • Samsung Clock"
                )
                demoTimerJob = scope.launch {
                    while (remaining > 0 && _activity.value is IslandActivity.TimerLive) {
                        delay(1000L)
                        remaining -= 1
                        val current = _activity.value
                        if (current is IslandActivity.TimerLive) {
                            _activity.value = current.copy(remainingSeconds = remaining)
                        }
                    }
                }
            }
            DemoScenario.INCOMING_CALL -> {
                postRealTimeActivity(
                    newActivity = IslandActivity.IncomingCall(
                        id = "demo_call",
                        callerName = "Dinda Kusuma",
                        subtitle = "Panggilan HD • Galaxy S23 Ultra",
                        packageName = "com.samsung.android.dialer",
                        accentArgb = 0xFF2CE5A7L
                    ),
                    autoExpand = true,
                    sourceLabel = "Simulasi Panggilan Masuk"
                )
            }
        }
    }

    /**
     * Expand-to-Click multitasking integration for Galaxy S23 Ultra:
     * Launches notification PendingIntent or app package in Pop-Up View (Freeform bounds),
     * Split-Screen (FLAG_ACTIVITY_LAUNCH_ADJACENT), or Fullscreen.
     */
    fun executeExpandToClick(
        context: Context,
        activity: IslandActivity,
        mode: MultitaskingLaunchMode
    ) {
        val pendingIntent: PendingIntent?
        val packageName: String?
        val appLabel: String

        when (activity) {
            is IslandActivity.NotificationAlert -> {
                pendingIntent = activity.contentIntent
                packageName = activity.packageName
                appLabel = activity.appName
            }
            is IslandActivity.MediaPlayback -> {
                pendingIntent = activity.contentIntent
                packageName = activity.packageName
                appLabel = activity.appName
            }
            is IslandActivity.IncomingCall -> {
                pendingIntent = activity.contentIntent
                packageName = activity.packageName
                appLabel = "Telepon"
            }
            else -> {
                collapseToCompact()
                return
            }
        }

        val options = buildMultitaskingOptions(context, mode)
        var launched = false

        if (pendingIntent != null) {
            try {
                val fillInIntent = if (mode == MultitaskingLaunchMode.SPLIT_SCREEN) {
                    Intent().addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or Intent.FLAG_ACTIVITY_NEW_TASK)
                } else {
                    null
                }
                pendingIntent.send(
                    context,
                    0,
                    fillInIntent,
                    null,
                    null,
                    null,
                    options.toBundle()
                )
                launched = true
            } catch (_: Exception) {
                try {
                    pendingIntent.send()
                    launched = true
                } catch (_: Exception) {
                    launched = false
                }
            }
        }

        if (!launched && !packageName.isNullOrBlank()) {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (mode == MultitaskingLaunchMode.SPLIT_SCREEN) {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT)
                }
                try {
                    context.startActivity(launchIntent, options.toBundle())
                    launched = true
                } catch (_: Exception) {
                    try {
                        context.startActivity(launchIntent)
                        launched = true
                    } catch (_: Exception) {
                        launched = false
                    }
                }
            }
        }

        _multitaskingFeedback.value = if (launched) {
            "Membuka $appLabel dalam mode ${mode.displayName}"
        } else {
            "Pratinjau Expand-to-Click ($appLabel) -> ${mode.displayName}"
        }
        collapseToCompact()
    }

    fun consumeMultitaskingFeedback() {
        _multitaskingFeedback.value = null
    }

    fun triggerActionIntent(context: Context, intent: PendingIntent?, fallbackLabel: String) {
        if (intent != null) {
            try {
                val opts = ActivityOptions.makeBasic()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    opts.setPendingIntentBackgroundActivityStartMode(
                        ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                    )
                }
                intent.send(context, 0, null, null, null, null, opts.toBundle())
            } catch (_: Exception) {
                try {
                    intent.send()
                } catch (_: Exception) {
                }
            }
        } else {
            _multitaskingFeedback.value = "Aksi cepat \"$fallbackLabel\" dijalankan"
        }
        dismissCurrentActivity()
    }

    private fun buildMultitaskingOptions(
        context: Context,
        mode: MultitaskingLaunchMode
    ): ActivityOptions {
        val options = ActivityOptions.makeBasic()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            options.setPendingIntentBackgroundActivityStartMode(
                ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
            )
        }
        if (mode == MultitaskingLaunchMode.POPUP_VIEW) {
            val metrics = context.resources.displayMetrics
            val width = metrics.widthPixels
            val height = metrics.heightPixels
            val left = (width * 0.08f).toInt()
            val right = (width * 0.92f).toInt()
            val top = (height * 0.16f).toInt()
            val bottom = (height * 0.72f).toInt()
            options.setLaunchBounds(Rect(left, top, right, bottom))
        }
        return options
    }

    private fun scheduleAutoCollapseIfNeeded() {
        autoCollapseJob?.cancel()
        val seconds = cachedAutoCollapseSeconds
        if (seconds <= 0) return
        autoCollapseJob = scope.launch {
            delay(seconds * 1000L)
            if (_presentation.value == IslandPresentation.EXPANDED_CARD) {
                _presentation.value = if (_activity.value is IslandActivity.Idle) {
                    IslandPresentation.MINIMAL_PILL
                } else {
                    IslandPresentation.COMPACT_SPLIT
                }
            }
        }
    }
}

enum class DemoScenario(val label: String) {
    MEDIA("Musik"),
    WHATSAPP("Pesan"),
    SUPER_FAST_CHARGING("45W Charge"),
    GALAXY_BUDS("Buds2 Pro"),
    TIMER("Timer"),
    INCOMING_CALL("Panggilan")
}
