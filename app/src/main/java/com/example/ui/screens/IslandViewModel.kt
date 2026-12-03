package com.example.ui.screens

import android.Manifest
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Immutable
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.MainActivity
import com.example.R
import com.example.data.DemoScenario
import com.example.data.IslandPreferencesRepository
import com.example.data.IslandStateEngine
import com.example.model.AnimationPhysicsPreset
import com.example.model.EdgeLightingStyle
import com.example.model.IslandActivity
import com.example.model.IslandConfig
import com.example.model.IslandPresentation
import com.example.model.MultitaskingLaunchMode
import com.example.model.OneUiThemePreset
import com.example.service.DynamicIslandAccessibilityService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class PermissionStatus(
    val isAccessibilityEnabled: Boolean = false,
    val isNotificationListenerEnabled: Boolean = false,
    val isPostNotificationsGranted: Boolean = true
) {
    val isFullyReady: Boolean
        get() = isAccessibilityEnabled && isNotificationListenerEnabled
}

class IslandViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = IslandPreferencesRepository(application.applicationContext)

    val config: StateFlow<IslandConfig> = prefsRepo.configFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = IslandConfig()
    )

    val activity: StateFlow<IslandActivity> = IslandStateEngine.activity
    val presentation: StateFlow<IslandPresentation> = IslandStateEngine.presentation
    val isScreenInteractive: StateFlow<Boolean> = IslandStateEngine.isScreenInteractive
    val detectedEventCount: StateFlow<Int> = IslandStateEngine.detectedEventCount
    val lastDetectedSource: StateFlow<String> = IslandStateEngine.lastDetectedSource
    val multitaskingFeedback: StateFlow<String?> = IslandStateEngine.multitaskingFeedback

    private val _permissionStatus = MutableStateFlow(PermissionStatus())
    val permissionStatus: StateFlow<PermissionStatus> = _permissionStatus.asStateFlow()

    init {
        refreshPermissions()
        viewModelScope.launch {
            prefsRepo.configFlow.collect { cfg ->
                IslandStateEngine.updateAutoCollapseSeconds(cfg.autoCollapseSeconds)
            }
        }
    }

    fun refreshPermissions() {
        val ctx = getApplication<Application>()
        val notifEnabled = NotificationManagerCompat.getEnabledListenerPackages(ctx)
            .contains(ctx.packageName)

        val enabledAccessibility = Settings.Secure.getString(
            ctx.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ).orEmpty()
        val expectedComponent = "${ctx.packageName}/${DynamicIslandAccessibilityService::class.java.name}"
        val accessibilityEnabled = IslandStateEngine.isOverlayServiceRunning.value ||
            enabledAccessibility.contains(expectedComponent, ignoreCase = true) ||
            enabledAccessibility.contains(DynamicIslandAccessibilityService::class.java.simpleName, ignoreCase = true)

        val postNotifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                ctx,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        _permissionStatus.value = PermissionStatus(
            isAccessibilityEnabled = accessibilityEnabled,
            isNotificationListenerEnabled = notifEnabled,
            isPostNotificationsGranted = postNotifGranted
        )
    }

    fun setIslandEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.updateConfig { it.copy(isEnabled = enabled) }
        }
    }

    fun applyThemePreset(preset: OneUiThemePreset) {
        viewModelScope.launch {
            prefsRepo.applyOneUiPreset(preset)
        }
    }

    fun setCustomBackgroundColor(argb: Long) {
        viewModelScope.launch {
            prefsRepo.updateConfig {
                it.copy(
                    themePreset = OneUiThemePreset.CUSTOM_PALETTE,
                    customBackgroundArgb = argb
                )
            }
        }
    }

    fun setCustomAccentColor(argb: Long) {
        viewModelScope.launch {
            prefsRepo.updateConfig {
                it.copy(
                    themePreset = if (it.themePreset == OneUiThemePreset.ONE_UI_DYNAMIC_YOU) {
                        OneUiThemePreset.CUSTOM_PALETTE
                    } else {
                        it.themePreset
                    },
                    customAccentArgb = argb
                )
            }
        }
    }

    fun setEdgeLightingStyle(style: EdgeLightingStyle) {
        viewModelScope.launch {
            prefsRepo.updateConfig { it.copy(edgeLightingStyle = style) }
        }
    }

    fun setPhysicsPreset(preset: AnimationPhysicsPreset) {
        viewModelScope.launch {
            prefsRepo.updateConfig { it.copy(physicsPreset = preset) }
        }
    }

    fun setMultitaskingMode(mode: MultitaskingLaunchMode) {
        viewModelScope.launch {
            prefsRepo.updateConfig { it.copy(multitaskingLaunchMode = mode) }
        }
    }

    fun setExpandToClickEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.updateConfig { it.copy(expandToClickEnabled = enabled) }
        }
    }

    fun setAutoCollapseSeconds(seconds: Int) {
        viewModelScope.launch {
            prefsRepo.updateConfig { it.copy(autoCollapseSeconds = seconds) }
        }
    }

    fun updateCalibration(
        offsetXdp: Float? = null,
        offsetYdp: Float? = null,
        widthOffsetDp: Float? = null,
        heightDp: Float? = null,
        cornerRadiusDp: Float? = null
    ) {
        viewModelScope.launch {
            prefsRepo.updateConfig { current ->
                current.copy(
                    offsetXdp = offsetXdp ?: current.offsetXdp,
                    offsetYdp = offsetYdp ?: current.offsetYdp,
                    pillWidthOffsetDp = widthOffsetDp ?: current.pillWidthOffsetDp,
                    pillHeightDp = heightDp ?: current.pillHeightDp,
                    cornerRadiusDp = cornerRadiusDp ?: current.cornerRadiusDp
                )
            }
        }
    }

    fun resetS23UltraCalibration() {
        viewModelScope.launch {
            prefsRepo.resetS23UltraCalibration()
        }
    }

    fun updateBatteryOptions(
        amoledSaver: Boolean? = null,
        hideWhenIdle: Boolean? = null,
        pauseScreenOff: Boolean? = null
    ) {
        viewModelScope.launch {
            prefsRepo.updateConfig { current ->
                current.copy(
                    amoledBatterySaver = amoledSaver ?: current.amoledBatterySaver,
                    hideWhenIdle = hideWhenIdle ?: current.hideWhenIdle,
                    pauseAnimationsWhenScreenOff = pauseScreenOff ?: current.pauseAnimationsWhenScreenOff
                )
            }
        }
    }

    fun updateCategoryFilters(
        media: Boolean? = null,
        notifications: Boolean? = null,
        charging: Boolean? = null,
        bluetooth: Boolean? = null
    ) {
        viewModelScope.launch {
            prefsRepo.updateConfig { current ->
                current.copy(
                    showMediaIsland = media ?: current.showMediaIsland,
                    showNotificationsIsland = notifications ?: current.showNotificationsIsland,
                    showChargingIsland = charging ?: current.showChargingIsland,
                    showBluetoothIsland = bluetooth ?: current.showBluetoothIsland
                )
            }
        }
    }

    fun triggerDemo(scenario: DemoScenario) {
        IslandStateEngine.triggerDemoScenario(scenario)
    }

    fun toggleIsland() = IslandStateEngine.toggleExpandOrCollapse()
    fun collapseIsland() = IslandStateEngine.collapseToCompact()
    fun dismissIsland() = IslandStateEngine.dismissCurrentActivity()
    fun toggleMediaPlayPause() = IslandStateEngine.toggleMediaPlayPause()
    fun nextMedia() = IslandStateEngine.skipNextMedia()
    fun previousMedia() = IslandStateEngine.skipPreviousMedia()

    fun executeExpandToClick(context: Context, activity: IslandActivity) {
        IslandStateEngine.executeExpandToClick(
            context = context,
            activity = activity,
            mode = config.value.multitaskingLaunchMode
        )
    }

    fun triggerNotificationAction(context: Context, isPrimary: Boolean, label: String) {
        val notif = activity.value as? IslandActivity.NotificationAlert
        val intent = if (isPrimary) notif?.primaryActionIntent else notif?.secondaryActionIntent
        IslandStateEngine.triggerActionIntent(context, intent, label)
    }

    fun clearFeedback() = IslandStateEngine.consumeMultitaskingFeedback()

    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openNotificationListenerSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openAppInfoSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun sendRealTestNotification() {
        val ctx = getApplication<Application>()
        val channelId = "ultraisland_realtime_test"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                channelId,
                "Uji Deteksi Real-Time",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Menguji deteksi notifikasi real-time pada UltraIsland"
            }
            manager.createNotificationChannel(channel)
        }

        val openIntent = Intent(ctx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            ctx,
            1001,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(ctx, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("UltraIsland Real-Time")
            .setContentText("Deteksi notifikasi S23 Ultra aktif • Ketuk Pop-Up untuk multitasking!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(ctx).notify(2026, notification)
        }
    }
}
