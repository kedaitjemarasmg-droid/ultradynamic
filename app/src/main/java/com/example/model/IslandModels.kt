package com.example.model

import android.app.PendingIntent
import androidx.compose.runtime.Immutable

enum class OneUiThemePreset(
    val displayName: String,
    val subtitle: String,
    val backgroundArgb: Long,
    val accentArgb: Long
) {
    OLED_OBSIDIAN(
        displayName = "AMOLED Murni",
        subtitle = "Hitam 0-nit menyatu dengan punch-hole",
        backgroundArgb = 0xFF000000L,
        accentArgb = 0xFF3E8BFFL
    ),
    ONE_UI_DYNAMIC_YOU(
        displayName = "One UI Dinamis",
        subtitle = "Mengikuti palet tema Material You",
        backgroundArgb = 0xFF101522L,
        accentArgb = 0xFF60A5FAL
    ),
    PHANTOM_GRAPHITE(
        displayName = "Phantom Graphite",
        subtitle = "Abu metalik khas S23 Ultra",
        backgroundArgb = 0xFF141821L,
        accentArgb = 0xFF94A3B8L
    ),
    MYSTIC_SAPPHIRE(
        displayName = "Mystic Sapphire",
        subtitle = "Biru malam kaca matte Samsung",
        backgroundArgb = 0xFF0A1426L,
        accentArgb = 0xFF3B82F6L
    ),
    AURA_LAVENDER(
        displayName = "Aura Lavender",
        subtitle = "Ungu prismatik One UI 7",
        backgroundArgb = 0xFF191129L,
        accentArgb = 0xFFA78BFAL
    ),
    BOTANIC_EMERALD(
        displayName = "Botanic Green",
        subtitle = "Hijau ikonik Galaxy S23 Ultra",
        backgroundArgb = 0xFF091A15L,
        accentArgb = 0xFF2CE5A7L
    ),
    CUSTOM_PALETTE(
        displayName = "Kustom Sendiri",
        subtitle = "Warna latar & aksen pilihan Anda",
        backgroundArgb = 0xFF0D111CL,
        accentArgb = 0xFFFF7A59L
    )
}

enum class EdgeLightingStyle(val displayName: String, val description: String) {
    NONE("Tanpa Garis", "Kapsul bersih ala iOS tanpa tepi"),
    ONE_UI_SUBTLE("Hairline One UI", "Garis tepi tipis elegan khas Samsung"),
    AURORA_PULSE("Aurora Edge", "Pendar cahaya lembut saat notifikasi masuk"),
    APP_ADAPTIVE("Adaptif Warna App", "Garis tepi mengikuti warna aplikasi aktif")
}

enum class AnimationPhysicsPreset(val displayName: String, val description: String) {
    IOS_SILK_120HZ("iOS Silk 120Hz", "Pegas kenyal halus mirip iOS terbaru"),
    ONE_UI_SNAPPY("One UI Snappy", "Cepat & responsif ala gestur Samsung"),
    ECO_LOW_POWER("Eco Hemat Daya", "Durasi singkat untuk efisiensi LTPO")
}

enum class MultitaskingLaunchMode(val displayName: String, val description: String) {
    POPUP_VIEW("Pop-Up View S23", "Buka aplikasi sebagai jendela mengambang"),
    SPLIT_SCREEN("Split-Screen", "Buka bersebelahan di layar S23 Ultra"),
    FULLSCREEN("Layar Penuh", "Buka aplikasi secara normal penuh")
}

enum class IslandPresentation {
    HIDDEN,
    MINIMAL_PILL,
    COMPACT_SPLIT,
    EXPANDED_CARD
}

@Immutable
data class IslandConfig(
    val isEnabled: Boolean = true,
    val hideWhenIdle: Boolean = false,
    val themePreset: OneUiThemePreset = OneUiThemePreset.OLED_OBSIDIAN,
    val customBackgroundArgb: Long = 0xFF000000L,
    val customAccentArgb: Long = 0xFF3E8BFFL,
    val edgeLightingStyle: EdgeLightingStyle = EdgeLightingStyle.ONE_UI_SUBTLE,
    val cornerRadiusDp: Float = 26f,
    val pillWidthOffsetDp: Float = 0f,
    val pillHeightDp: Float = 34f,
    val offsetXdp: Float = 0f,
    val offsetYdp: Float = 8f,
    val physicsPreset: AnimationPhysicsPreset = AnimationPhysicsPreset.IOS_SILK_120HZ,
    val multitaskingLaunchMode: MultitaskingLaunchMode = MultitaskingLaunchMode.POPUP_VIEW,
    val expandToClickEnabled: Boolean = true,
    val autoCollapseSeconds: Int = 5,
    val amoledBatterySaver: Boolean = true,
    val pauseAnimationsWhenScreenOff: Boolean = true,
    val showMediaIsland: Boolean = true,
    val showNotificationsIsland: Boolean = true,
    val showChargingIsland: Boolean = true,
    val showBluetoothIsland: Boolean = true
)

@Immutable
sealed interface IslandActivity {
    val id: String
    val accentArgb: Long

    @Immutable
    data object Idle : IslandActivity {
        override val id: String = "idle"
        override val accentArgb: Long = 0xFF3E8BFFL
    }

    @Immutable
    data class MediaPlayback(
        override val id: String = "media",
        val appName: String,
        val packageName: String,
        val title: String,
        val artist: String,
        val isPlaying: Boolean,
        val progress: Float,
        override val accentArgb: Long = 0xFF1DB954L,
        val contentIntent: PendingIntent? = null,
        val isDemo: Boolean = false
    ) : IslandActivity

    @Immutable
    data class NotificationAlert(
        override val id: String,
        val appName: String,
        val packageName: String,
        val title: String,
        val message: String,
        val timestampLabel: String,
        override val accentArgb: Long = 0xFF25D366L,
        val contentIntent: PendingIntent? = null,
        val primaryActionLabel: String? = null,
        val primaryActionIntent: PendingIntent? = null,
        val secondaryActionLabel: String? = null,
        val secondaryActionIntent: PendingIntent? = null,
        val isDemo: Boolean = false
    ) : IslandActivity

    @Immutable
    data class ChargingStatus(
        override val id: String = "charging",
        val batteryPercent: Int,
        val wattageLabel: String,
        val isSuperFast: Boolean,
        val isWireless: Boolean,
        override val accentArgb: Long = 0xFF2CE5A7L
    ) : IslandActivity

    @Immutable
    data class TimerLive(
        override val id: String = "timer",
        val label: String,
        val remainingSeconds: Int,
        val totalSeconds: Int,
        val isRunning: Boolean,
        override val accentArgb: Long = 0xFFFF9F0AL
    ) : IslandActivity

    @Immutable
    data class DeviceConnected(
        override val id: String = "bluetooth",
        val deviceName: String,
        val batteryPercent: Int,
        val subLabel: String,
        override val accentArgb: Long = 0xFFA78BFAL
    ) : IslandActivity

    @Immutable
    data class IncomingCall(
        override val id: String = "call",
        val callerName: String,
        val subtitle: String,
        val packageName: String,
        override val accentArgb: Long = 0xFF2CE5A7L,
        val contentIntent: PendingIntent? = null
    ) : IslandActivity
}
