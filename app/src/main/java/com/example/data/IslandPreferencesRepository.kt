package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AnimationPhysicsPreset
import com.example.model.EdgeLightingStyle
import com.example.model.IslandConfig
import com.example.model.MultitaskingLaunchMode
import com.example.model.OneUiThemePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.islandDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ultraisland_prefs"
)

class IslandPreferencesRepository(private val context: Context) {

    private object Keys {
        val IS_ENABLED = booleanPreferencesKey("is_enabled")
        val HIDE_WHEN_IDLE = booleanPreferencesKey("hide_when_idle")
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val CUSTOM_BG_ARGB = longPreferencesKey("custom_bg_argb")
        val CUSTOM_ACCENT_ARGB = longPreferencesKey("custom_accent_argb")
        val EDGE_LIGHTING = stringPreferencesKey("edge_lighting")
        val CORNER_RADIUS_DP = floatPreferencesKey("corner_radius_dp")
        val PILL_WIDTH_OFFSET_DP = floatPreferencesKey("pill_width_offset_dp")
        val PILL_HEIGHT_DP = floatPreferencesKey("pill_height_dp")
        val OFFSET_X_DP = floatPreferencesKey("offset_x_dp")
        val OFFSET_Y_DP = floatPreferencesKey("offset_y_dp")
        val PHYSICS_PRESET = stringPreferencesKey("physics_preset")
        val MULTITASKING_MODE = stringPreferencesKey("multitasking_mode")
        val EXPAND_TO_CLICK = booleanPreferencesKey("expand_to_click")
        val AUTO_COLLAPSE_SEC = intPreferencesKey("auto_collapse_sec")
        val AMOLED_SAVER = booleanPreferencesKey("amoled_saver")
        val PAUSE_SCREEN_OFF = booleanPreferencesKey("pause_screen_off")
        val SHOW_MEDIA = booleanPreferencesKey("show_media")
        val SHOW_NOTIFICATIONS = booleanPreferencesKey("show_notifications")
        val SHOW_CHARGING = booleanPreferencesKey("show_charging")
        val SHOW_BLUETOOTH = booleanPreferencesKey("show_bluetooth")
    }

    val configFlow: Flow<IslandConfig> = context.islandDataStore.data.map { prefs ->
        IslandConfig(
            isEnabled = prefs[Keys.IS_ENABLED] ?: true,
            hideWhenIdle = prefs[Keys.HIDE_WHEN_IDLE] ?: false,
            themePreset = prefs[Keys.THEME_PRESET].toEnum(OneUiThemePreset.OLED_OBSIDIAN),
            customBackgroundArgb = prefs[Keys.CUSTOM_BG_ARGB] ?: 0xFF000000L,
            customAccentArgb = prefs[Keys.CUSTOM_ACCENT_ARGB] ?: 0xFF3E8BFFL,
            edgeLightingStyle = prefs[Keys.EDGE_LIGHTING].toEnum(EdgeLightingStyle.ONE_UI_SUBTLE),
            cornerRadiusDp = prefs[Keys.CORNER_RADIUS_DP] ?: 26f,
            pillWidthOffsetDp = prefs[Keys.PILL_WIDTH_OFFSET_DP] ?: 0f,
            pillHeightDp = prefs[Keys.PILL_HEIGHT_DP] ?: 34f,
            offsetXdp = prefs[Keys.OFFSET_X_DP] ?: 0f,
            offsetYdp = prefs[Keys.OFFSET_Y_DP] ?: 8f,
            physicsPreset = prefs[Keys.PHYSICS_PRESET].toEnum(AnimationPhysicsPreset.IOS_SILK_120HZ),
            multitaskingLaunchMode = prefs[Keys.MULTITASKING_MODE].toEnum(MultitaskingLaunchMode.POPUP_VIEW),
            expandToClickEnabled = prefs[Keys.EXPAND_TO_CLICK] ?: true,
            autoCollapseSeconds = prefs[Keys.AUTO_COLLAPSE_SEC] ?: 5,
            amoledBatterySaver = prefs[Keys.AMOLED_SAVER] ?: true,
            pauseAnimationsWhenScreenOff = prefs[Keys.PAUSE_SCREEN_OFF] ?: true,
            showMediaIsland = prefs[Keys.SHOW_MEDIA] ?: true,
            showNotificationsIsland = prefs[Keys.SHOW_NOTIFICATIONS] ?: true,
            showChargingIsland = prefs[Keys.SHOW_CHARGING] ?: true,
            showBluetoothIsland = prefs[Keys.SHOW_BLUETOOTH] ?: true
        )
    }

    suspend fun updateConfig(transform: (IslandConfig) -> IslandConfig) {
        context.islandDataStore.edit { prefs ->
            val current = IslandConfig(
                isEnabled = prefs[Keys.IS_ENABLED] ?: true,
                hideWhenIdle = prefs[Keys.HIDE_WHEN_IDLE] ?: false,
                themePreset = prefs[Keys.THEME_PRESET].toEnum(OneUiThemePreset.OLED_OBSIDIAN),
                customBackgroundArgb = prefs[Keys.CUSTOM_BG_ARGB] ?: 0xFF000000L,
                customAccentArgb = prefs[Keys.CUSTOM_ACCENT_ARGB] ?: 0xFF3E8BFFL,
                edgeLightingStyle = prefs[Keys.EDGE_LIGHTING].toEnum(EdgeLightingStyle.ONE_UI_SUBTLE),
                cornerRadiusDp = prefs[Keys.CORNER_RADIUS_DP] ?: 26f,
                pillWidthOffsetDp = prefs[Keys.PILL_WIDTH_OFFSET_DP] ?: 0f,
                pillHeightDp = prefs[Keys.PILL_HEIGHT_DP] ?: 34f,
                offsetXdp = prefs[Keys.OFFSET_X_DP] ?: 0f,
                offsetYdp = prefs[Keys.OFFSET_Y_DP] ?: 8f,
                physicsPreset = prefs[Keys.PHYSICS_PRESET].toEnum(AnimationPhysicsPreset.IOS_SILK_120HZ),
                multitaskingLaunchMode = prefs[Keys.MULTITASKING_MODE].toEnum(MultitaskingLaunchMode.POPUP_VIEW),
                expandToClickEnabled = prefs[Keys.EXPAND_TO_CLICK] ?: true,
                autoCollapseSeconds = prefs[Keys.AUTO_COLLAPSE_SEC] ?: 5,
                amoledBatterySaver = prefs[Keys.AMOLED_SAVER] ?: true,
                pauseAnimationsWhenScreenOff = prefs[Keys.PAUSE_SCREEN_OFF] ?: true,
                showMediaIsland = prefs[Keys.SHOW_MEDIA] ?: true,
                showNotificationsIsland = prefs[Keys.SHOW_NOTIFICATIONS] ?: true,
                showChargingIsland = prefs[Keys.SHOW_CHARGING] ?: true,
                showBluetoothIsland = prefs[Keys.SHOW_BLUETOOTH] ?: true
            )
            val updated = transform(current)
            prefs[Keys.IS_ENABLED] = updated.isEnabled
            prefs[Keys.HIDE_WHEN_IDLE] = updated.hideWhenIdle
            prefs[Keys.THEME_PRESET] = updated.themePreset.name
            prefs[Keys.CUSTOM_BG_ARGB] = updated.customBackgroundArgb
            prefs[Keys.CUSTOM_ACCENT_ARGB] = updated.customAccentArgb
            prefs[Keys.EDGE_LIGHTING] = updated.edgeLightingStyle.name
            prefs[Keys.CORNER_RADIUS_DP] = updated.cornerRadiusDp
            prefs[Keys.PILL_WIDTH_OFFSET_DP] = updated.pillWidthOffsetDp
            prefs[Keys.PILL_HEIGHT_DP] = updated.pillHeightDp
            prefs[Keys.OFFSET_X_DP] = updated.offsetXdp
            prefs[Keys.OFFSET_Y_DP] = updated.offsetYdp
            prefs[Keys.PHYSICS_PRESET] = updated.physicsPreset.name
            prefs[Keys.MULTITASKING_MODE] = updated.multitaskingLaunchMode.name
            prefs[Keys.EXPAND_TO_CLICK] = updated.expandToClickEnabled
            prefs[Keys.AUTO_COLLAPSE_SEC] = updated.autoCollapseSeconds
            prefs[Keys.AMOLED_SAVER] = updated.amoledBatterySaver
            prefs[Keys.PAUSE_SCREEN_OFF] = updated.pauseAnimationsWhenScreenOff
            prefs[Keys.SHOW_MEDIA] = updated.showMediaIsland
            prefs[Keys.SHOW_NOTIFICATIONS] = updated.showNotificationsIsland
            prefs[Keys.SHOW_CHARGING] = updated.showChargingIsland
            prefs[Keys.SHOW_BLUETOOTH] = updated.showBluetoothIsland
        }
    }

    suspend fun applyOneUiPreset(preset: OneUiThemePreset) {
        updateConfig {
            it.copy(
                themePreset = preset,
                customBackgroundArgb = if (preset == OneUiThemePreset.CUSTOM_PALETTE) {
                    it.customBackgroundArgb
                } else {
                    preset.backgroundArgb
                },
                customAccentArgb = if (preset == OneUiThemePreset.CUSTOM_PALETTE) {
                    it.customAccentArgb
                } else {
                    preset.accentArgb
                }
            )
        }
    }

    suspend fun resetS23UltraCalibration() {
        updateConfig {
            it.copy(
                offsetXdp = 0f,
                offsetYdp = 8f,
                pillWidthOffsetDp = 0f,
                pillHeightDp = 34f,
                cornerRadiusDp = 26f
            )
        }
    }

    private inline fun <reified T : Enum<T>> String?.toEnum(default: T): T {
        if (this == null) return default
        return enumValues<T>().firstOrNull { it.name == this } ?: default
    }
}
