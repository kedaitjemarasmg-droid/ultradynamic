package com.example.service

import android.Manifest
import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.PixelFormat
import android.os.BatteryManager
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.content.ContextCompat
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.data.IslandPreferencesRepository
import com.example.data.IslandStateEngine
import com.example.model.IslandActivity
import com.example.model.IslandConfig
import com.example.model.OneUiThemePreset
import com.example.ui.island.DynamicIslandHost
import com.example.ui.theme.UltraIslandTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Draws the Dynamic Island directly over the Samsung Galaxy S23 Ultra camera punch-hole
 * using TYPE_ACCESSIBILITY_OVERLAY + LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES.
 *
 * Uses WRAP_CONTENT window bounds so touches outside the pill pass seamlessly to underlying apps.
 * Completely event-driven with zero idle polling for maximum AMOLED battery efficiency.
 */
class DynamicIslandAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var windowManager: WindowManager? = null
    private var overlayView: ComposeView? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null
    private var latestConfig: IslandConfig = IslandConfig()

    private val systemEventReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    IslandStateEngine.setScreenInteractive(false)
                }
                Intent.ACTION_SCREEN_ON -> {
                    IslandStateEngine.setScreenInteractive(true)
                }
                Intent.ACTION_POWER_CONNECTED -> {
                    if (!latestConfig.showChargingIsland || !latestConfig.isEnabled) return
                    val batteryIntent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                    val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                    val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
                    val percent = if (level >= 0 && scale > 0) (level * 100) / scale else 50
                    val plugged = batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
                    val isWireless = plugged == BatteryManager.BATTERY_PLUGGED_WIRELESS
                    val isFast = plugged == BatteryManager.BATTERY_PLUGGED_AC

                    IslandStateEngine.postRealTimeActivity(
                        newActivity = IslandActivity.ChargingStatus(
                            batteryPercent = percent,
                            wattageLabel = when {
                                isWireless -> "Fast Wireless Charging"
                                isFast -> "Super Fast Charging"
                                else -> "USB Mengisi Daya"
                            },
                            isSuperFast = isFast,
                            isWireless = isWireless
                        ),
                        autoExpand = true,
                        sourceLabel = "Sistem Daya • Pengisian Terhubung"
                    )
                }
                Intent.ACTION_POWER_DISCONNECTED -> {
                    IslandStateEngine.clearActivityIfMatches("charging")
                }
                BluetoothDevice.ACTION_ACL_CONNECTED -> {
                    if (!latestConfig.showBluetoothIsland || !latestConfig.isEnabled) return
                    val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    }
                    val deviceName = readBluetoothNameSafely(device) ?: "Perangkat Bluetooth"
                    IslandStateEngine.postRealTimeActivity(
                        newActivity = IslandActivity.DeviceConnected(
                            deviceName = deviceName,
                            batteryPercent = 100,
                            subLabel = "Audio Bluetooth Terhubung"
                        ),
                        autoExpand = true,
                        sourceLabel = "Bluetooth • $deviceName"
                    )
                }
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        IslandStateEngine.setOverlayServiceRunning(true)
        attachOverlayWindow()
        registerSystemReceivers()

        val prefsRepo = IslandPreferencesRepository(applicationContext)
        serviceScope.launch {
            prefsRepo.configFlow.collect { config ->
                latestConfig = config
                IslandStateEngine.updateAutoCollapseSeconds(config.autoCollapseSeconds)
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally lightweight: we do not scrape window content to save battery and protect privacy.
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        super.onDestroy()
        IslandStateEngine.setOverlayServiceRunning(false)
        try {
            unregisterReceiver(systemEventReceiver)
        } catch (_: IllegalArgumentException) {
        }
        detachOverlayWindow()
        serviceScope.cancel()
    }

    private fun attachOverlayWindow() {
        if (overlayView != null) return
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        windowManager = wm

        val owner = OverlayLifecycleOwner().also {
            it.onCreate()
            it.onResume()
        }
        lifecycleOwner = owner

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        val prefsRepo = IslandPreferencesRepository(applicationContext)

        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setContent {
                val config by prefsRepo.configFlow.collectAsState(initial = IslandConfig())
                val activity by IslandStateEngine.activity.collectAsState()
                val presentation by IslandStateEngine.presentation.collectAsState()
                val isScreenInteractive by IslandStateEngine.isScreenInteractive.collectAsState()

                UltraIslandTheme(
                    useDynamicColor = config.themePreset == OneUiThemePreset.ONE_UI_DYNAMIC_YOU
                ) {
                    Box(
                        modifier = Modifier.wrapContentSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        DynamicIslandHost(
                            config = config,
                            activity = activity,
                            presentation = presentation,
                            isScreenInteractive = isScreenInteractive,
                            isPreviewStage = false,
                            onToggleExpand = { IslandStateEngine.toggleExpandOrCollapse() },
                            onCollapse = { IslandStateEngine.collapseToCompact() },
                            onDismiss = { IslandStateEngine.dismissCurrentActivity() },
                            onExpandToClick = { act ->
                                IslandStateEngine.executeExpandToClick(
                                    context = this@DynamicIslandAccessibilityService,
                                    activity = act,
                                    mode = config.multitaskingLaunchMode
                                )
                            },
                            onPlayPause = { IslandStateEngine.toggleMediaPlayPause() },
                            onNext = { IslandStateEngine.skipNextMedia() },
                            onPrevious = { IslandStateEngine.skipPreviousMedia() },
                            onTriggerAction = { isPrimary, label ->
                                val notif = activity as? IslandActivity.NotificationAlert
                                val intent = if (isPrimary) notif?.primaryActionIntent else notif?.secondaryActionIntent
                                IslandStateEngine.triggerActionIntent(
                                    context = this@DynamicIslandAccessibilityService,
                                    intent = intent,
                                    fallbackLabel = label
                                )
                            }
                        )
                    }
                }
            }
        }

        overlayView = composeView
        try {
            wm.addView(composeView, params)
        } catch (_: Exception) {
            overlayView = null
        }
    }

    private fun detachOverlayWindow() {
        overlayView?.let { view ->
            try {
                windowManager?.removeView(view)
            } catch (_: Exception) {
            }
        }
        overlayView = null
        lifecycleOwner?.onDestroy()
        lifecycleOwner = null
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private fun registerSystemReceivers() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(systemEventReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(systemEventReceiver, filter)
        }
    }

    private fun readBluetoothNameSafely(device: BluetoothDevice?): String? {
        if (device == null) return null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return null
        }
        return try {
            device.name
        } catch (_: SecurityException) {
            null
        }
    }
}
