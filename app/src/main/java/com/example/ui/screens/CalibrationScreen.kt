package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.IslandConfig
import com.example.ui.theme.AuraMint
import com.example.ui.theme.GalaxyBlue
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LavenderPrism

@Composable
fun CalibrationScreen(
    config: IslandConfig,
    viewModel: IslandViewModel,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Kalibrasi S23 Ultra & Baterai",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Presisi posisi kamera punch-hole dan penghematan daya AMOLED LTPO",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 1. Cutout Alignment Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.CenterFocusStrong, null, tint = GalaxyBlue, modifier = Modifier.size(20.dp))
                                Text("Kalibrasi Kamera Punch-Hole", style = MaterialTheme.typography.titleMedium)
                            }
                            OutlinedButton(
                                onClick = { viewModel.resetS23UltraCalibration() },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("reset_s23_calibration_button")
                            ) {
                                Icon(Icons.Rounded.RestartAlt, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Default S23", fontSize = 12.sp)
                            }
                        }

                        CalibrationSliderRow(
                            label = "Posisi Horizontal (X)",
                            valueText = "${"%.1f".format(config.offsetXdp)} dp",
                            value = config.offsetXdp,
                            valueRange = -24f..24f,
                            onValueChange = { viewModel.updateCalibration(offsetXdp = it) }
                        )
                        CalibrationSliderRow(
                            label = "Jarak dari Atas (Y)",
                            valueText = "${"%.1f".format(config.offsetYdp)} dp",
                            value = config.offsetYdp,
                            valueRange = 0f..28f,
                            onValueChange = { viewModel.updateCalibration(offsetYdp = it) }
                        )
                        CalibrationSliderRow(
                            label = "Penyesuaian Lebar",
                            valueText = "${"%+.0f".format(config.pillWidthOffsetDp)} dp",
                            value = config.pillWidthOffsetDp,
                            valueRange = -24f..32f,
                            onValueChange = { viewModel.updateCalibration(widthOffsetDp = it) }
                        )
                        CalibrationSliderRow(
                            label = "Tinggi Kapsul",
                            valueText = "${"%.0f".format(config.pillHeightDp)} dp",
                            value = config.pillHeightDp,
                            valueRange = 28f..44f,
                            onValueChange = { viewModel.updateCalibration(heightDp = it) }
                        )
                        CalibrationSliderRow(
                            label = "Kelengkungan Sudut",
                            valueText = "${"%.0f".format(config.cornerRadiusDp)} dp",
                            value = config.cornerRadiusDp,
                            valueRange = 16f..32f,
                            onValueChange = { viewModel.updateCalibration(cornerRadiusDp = it) }
                        )
                    }
                }
            }

            // 2. AMOLED Battery Saver Module
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.BatterySaver, null, tint = AuraMint, modifier = Modifier.size(20.dp))
                            Text("Optimasi Hemat Baterai S23 Ultra", style = MaterialTheme.typography.titleMedium)
                        }

                        ToggleSettingRow(
                            title = "Mode Hemat Daya AMOLED",
                            subtitle = "Gunakan hitam murni #000000 (pixel mati) saat kapsul ringkas",
                            checked = config.amoledBatterySaver,
                            onCheckedChange = { viewModel.updateBatteryOptions(amoledSaver = it) }
                        )
                        ToggleSettingRow(
                            title = "Sembunyikan Kapsul Saat Idle",
                            subtitle = "Overlay hanya muncul saat ada musik, pesan, atau charging",
                            checked = config.hideWhenIdle,
                            onCheckedChange = { viewModel.updateBatteryOptions(hideWhenIdle = it) }
                        )
                        ToggleSettingRow(
                            title = "Jeda Animasi Saat Layar Mati",
                            subtitle = "Matikan render equalizer & glow otomatis ketika layar terkunci",
                            checked = config.pauseAnimationsWhenScreenOff,
                            onCheckedChange = { viewModel.updateBatteryOptions(pauseScreenOff = it) }
                        )
                    }
                }
            }

            // 3. Real-Time Event Filters
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.FilterList, null, tint = LavenderPrism, modifier = Modifier.size(20.dp))
                            Text("Filter Deteksi Real-Time", style = MaterialTheme.typography.titleMedium)
                        }

                        ToggleSettingRow(
                            title = "Pemutar Musik & Media",
                            subtitle = "Spotify, YouTube Music, Samsung Music + equalizer",
                            checked = config.showMediaIsland,
                            onCheckedChange = { viewModel.updateCategoryFilters(media = it) }
                        )
                        ToggleSettingRow(
                            title = "Notifikasi Chat & Panggilan",
                            subtitle = "WhatsApp, Telegram, Telepon, dan notifikasi masuk",
                            checked = config.showNotificationsIsland,
                            onCheckedChange = { viewModel.updateCategoryFilters(notifications = it) }
                        )
                        ToggleSettingRow(
                            title = "Super Fast Charging & Daya",
                            subtitle = "Tampilkan cincin persentase & daya saat kabel terpasang",
                            checked = config.showChargingIsland,
                            onCheckedChange = { viewModel.updateCategoryFilters(charging = it) }
                        )
                        ToggleSettingRow(
                            title = "Bluetooth & Galaxy Buds",
                            subtitle = "Animasi koneksi perangkat audio nirkabel",
                            checked = config.showBluetoothIsland,
                            onCheckedChange = { viewModel.updateCategoryFilters(bluetooth = it) }
                        )
                    }
                }
            }

            // 4. Install Without PC Guide
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.InstallMobile, null, tint = GalaxyBlue, modifier = Modifier.size(20.dp))
                            Text("Cara Pasang Langsung di S23 Ultra", style = MaterialTheme.typography.titleMedium)
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = "1. Ekspor & unduh file APK langsung ke HP Anda.\n" +
                                    "2. Ketuk file APK di File Saya Samsung untuk memasang tanpa komputer.\n" +
                                    "3. Buka Beranda aplikasi lalu aktifkan Aksesibilitas & Akses Notifikasi.\n" +
                                    "4. Untuk hemat baterai maksimal, biarkan Mode Hemat Daya AMOLED tetap aktif.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalibrationSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge, fontSize = 14.sp)
            Text(
                text = valueText,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 12.sp,
                color = GalaxyBlue
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = GalaxyBlue,
                activeTrackColor = GalaxyBlue
            )
        )
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontSize = 14.sp)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = AuraMint
            )
        )
    }
}
