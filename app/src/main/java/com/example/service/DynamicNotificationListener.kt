package com.example.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.data.IslandPreferencesRepository
import com.example.data.IslandStateEngine
import com.example.model.IslandActivity
import com.example.model.IslandConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Real-time, event-driven NotificationListenerService + MediaSession observer.
 * Zero polling: reacts immediately when notifications arrive/dismiss or media state changes.
 */
class DynamicNotificationListener : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var latestConfig = IslandConfig()
    private var activeMediaController: MediaController? = null
    private var mediaSessionManager: MediaSessionManager? = null

    private val mediaCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            pushMediaUpdate(activeMediaController)
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            pushMediaUpdate(activeMediaController)
        }
    }

    private val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        attachTopMediaController(controllers)
    }

    private val transportDelegate = object : IslandStateEngine.MediaTransportDelegate {
        override fun onPlayPause() {
            val ctrl = activeMediaController ?: return
            val state = ctrl.playbackState?.state
            if (state == PlaybackState.STATE_PLAYING) {
                ctrl.transportControls.pause()
            } else {
                ctrl.transportControls.play()
            }
        }

        override fun onNext() {
            activeMediaController?.transportControls?.skipToNext()
        }

        override fun onPrevious() {
            activeMediaController?.transportControls?.skipToPrevious()
        }
    }

    override fun onCreate() {
        super.onCreate()
        val prefsRepo = IslandPreferencesRepository(applicationContext)
        scope.launch {
            prefsRepo.configFlow.collect { config ->
                latestConfig = config
            }
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        IslandStateEngine.setNotificationServiceRunning(true)
        IslandStateEngine.registerMediaDelegate(transportDelegate)
        registerMediaSessionObserver()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        IslandStateEngine.setNotificationServiceRunning(false)
        IslandStateEngine.registerMediaDelegate(null)
        unregisterMediaSessionObserver()
    }

    override fun onDestroy() {
        super.onDestroy()
        IslandStateEngine.setNotificationServiceRunning(false)
        IslandStateEngine.registerMediaDelegate(null)
        unregisterMediaSessionObserver()
        scope.cancel()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null || !latestConfig.isEnabled || !latestConfig.showNotificationsIsland) return
        if (sbn.isOngoing && sbn.notification.category != Notification.CATEGORY_CALL) {
            // Skip ongoing background service notifications unless it is an active call
            return
        }

        val extras = sbn.notification.extras
        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        if (title.isBlank() && text.isBlank()) return

        val appLabel = resolveAppName(sbn.packageName)
        val accentArgb = resolveBrandAccent(sbn.packageName, sbn.notification.color)

        if (sbn.notification.category == Notification.CATEGORY_CALL) {
            IslandStateEngine.postRealTimeActivity(
                newActivity = IslandActivity.IncomingCall(
                    id = sbn.key,
                    callerName = title.ifBlank { appLabel },
                    subtitle = text.ifBlank { "Panggilan aktif" },
                    packageName = sbn.packageName,
                    accentArgb = 0xFF2CE5A7L,
                    contentIntent = sbn.notification.contentIntent
                ),
                autoExpand = true,
                sourceLabel = "Panggilan Real-Time • $appLabel"
            )
            return
        }

        val actions = sbn.notification.actions
        val primaryAction = actions?.getOrNull(0)
        val secondaryAction = actions?.getOrNull(1)

        IslandStateEngine.postRealTimeActivity(
            newActivity = IslandActivity.NotificationAlert(
                id = sbn.key,
                appName = appLabel,
                packageName = sbn.packageName,
                title = title.ifBlank { appLabel },
                message = text.ifBlank { "Notifikasi baru diterima" },
                timestampLabel = "Sekarang",
                accentArgb = accentArgb,
                contentIntent = sbn.notification.contentIntent,
                primaryActionLabel = primaryAction?.title?.toString(),
                primaryActionIntent = primaryAction?.actionIntent,
                secondaryActionLabel = secondaryAction?.title?.toString(),
                secondaryActionIntent = secondaryAction?.actionIntent,
                isDemo = false
            ),
            autoExpand = true,
            sourceLabel = "Real-Time • $appLabel"
        )
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn != null) {
            IslandStateEngine.clearActivityIfMatches(sbn.key)
        }
    }

    private fun registerMediaSessionObserver() {
        try {
            val manager = getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
            mediaSessionManager = manager
            val component = ComponentName(this, DynamicNotificationListener::class.java)
            manager.addOnActiveSessionsChangedListener(sessionsListener, component)
            attachTopMediaController(manager.getActiveSessions(component))
        } catch (_: SecurityException) {
            // Permission not granted yet
        }
    }

    private fun unregisterMediaSessionObserver() {
        try {
            activeMediaController?.unregisterCallback(mediaCallback)
        } catch (_: Exception) {
        }
        activeMediaController = null
        try {
            mediaSessionManager?.removeOnActiveSessionsChangedListener(sessionsListener)
        } catch (_: Exception) {
        }
    }

    private fun attachTopMediaController(controllers: List<MediaController>?) {
        activeMediaController?.unregisterCallback(mediaCallback)
        val top = controllers?.firstOrNull()
        activeMediaController = top
        if (top != null) {
            top.registerCallback(mediaCallback)
            pushMediaUpdate(top)
        }
    }

    private fun pushMediaUpdate(controller: MediaController?) {
        if (controller == null || !latestConfig.showMediaIsland || !latestConfig.isEnabled) return
        val metadata = controller.metadata ?: return
        val title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE) ?: return
        val artist = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: resolveAppName(controller.packageName)
        val duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION).coerceAtLeast(1L)
        val position = controller.playbackState?.position?.coerceAtLeast(0L) ?: 0L
        val isPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING

        IslandStateEngine.postRealTimeActivity(
            newActivity = IslandActivity.MediaPlayback(
                appName = resolveAppName(controller.packageName),
                packageName = controller.packageName,
                title = title,
                artist = artist,
                isPlaying = isPlaying,
                progress = (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f),
                accentArgb = resolveBrandAccent(controller.packageName, 0),
                contentIntent = controller.sessionActivity,
                isDemo = false
            ),
            autoExpand = false,
            sourceLabel = "Media Live • ${resolveAppName(controller.packageName)}"
        )
    }

    private fun resolveAppName(packageName: String): String {
        return try {
            val info = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(info).toString()
        } catch (_: Exception) {
            packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        }
    }

    private fun resolveBrandAccent(packageName: String, notifColor: Int): Long {
        return when {
            packageName.contains("whatsapp") -> 0xFF25D366L
            packageName.contains("spotify") -> 0xFF1DB954L
            packageName.contains("youtube") -> 0xFFFF3B30L
            packageName.contains("telegram") -> 0xFF29B6F6L
            packageName.contains("instagram") -> 0xFFE1306CL
            notifColor != 0 -> (notifColor.toLong() and 0x00FFFFFFL) or 0xFF000000L
            else -> 0xFF3E8BFFL
        }
    }
}
