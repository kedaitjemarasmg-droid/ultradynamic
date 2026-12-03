package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AnimationPhysicsPreset
import com.example.model.EdgeLightingStyle
import com.example.model.IslandActivity
import com.example.model.IslandConfig
import com.example.model.IslandPresentation
import com.example.model.MultitaskingLaunchMode
import com.example.model.OneUiThemePreset
import com.example.ui.island.DynamicIslandHost
import com.example.ui.theme.AuraMint
import com.example.ui.theme.GalaxyBlue
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LavenderPrism

private val CustomSurfaceSwatches = listOf(
    0xFF000000L,
    0xFF0B111EL,
    0xFF151824L,
    0xFF1A1228L,
    0xFF091D17L,
    0xFF231117L
)

private val CustomAccentSwatches = listOf(
    0xFF3E8BFFL,
    0xFF2CE5A7L,
    0xFFA78BFAL,
    0xFFFF7A59L,
    0xFFFFC857L,
    0xFFEC4899L
)

@Composable
fun ThemeCustomizationScreen(
    config: IslandConfig,
    activity: IslandActivity,
    presentation: IslandPresentation,
    isScreenInteractive: Boolean,
    viewModel: IslandViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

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
                        text = "Tema One UI & Multitasking",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Sesuaikan latar kapsul, Edge Lighting, & aksi Expand-to-Click S23 Ultra",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Live Compact Island Color Preview Box
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF06080E),
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp, horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DynamicIslandHost(
                            config = config.copy(offsetXdp = 0f, offsetYdp = 0f),
                            activity = if (activity is IslandActivity.Idle) {
                                IslandActivity.MediaPlayback(
                                    appName = "Spotify",
                                    packageName = "com.spotify.music",
                                    title = "Galaxy S23 Spatial",
                                    artist = "One UI Theme Preview",
                                    isPlaying = true,
                                    progress = 0.55f,
                                    accentArgb = config.customAccentArgb,
                                    isDemo = true
                                )
                            } else {
                                activity
                            },
                            presentation = if (presentation == IslandPresentation.EXPANDED_CARD) {
                                IslandPresentation.EXPANDED_CARD
                            } else {
                                IslandPresentation.COMPACT_SPLIT
                            },
                            isScreenInteractive = isScreenInteractive,
                            isPreviewStage = true,
                            onToggleExpand = { viewModel.toggleIsland() },
                            onCollapse = { viewModel.collapseIsland() },
                            onDismiss = { viewModel.dismissIsland() },
                            onExpandToClick = { act -> viewModel.executeExpandToClick(context, act) },
                            onPlayPause = { viewModel.toggleMediaPlayPause() },
                            onNext = { viewModel.nextMedia() },
                            onPrevious = { viewModel.previousMedia() },
                            onTriggerAction = { isPrimary, label ->
                                viewModel.triggerNotificationAction(context, isPrimary, label)
                            }
                        )
                        Text(
                            text = "Pratinjau langsung palet: ${config.themePreset.displayName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 1. One UI Theme Presets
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
                            Icon(Icons.Rounded.Palette, null, tint = GalaxyBlue, modifier = Modifier.size(20.dp))
                            Text("Palet Warna Tema One UI", style = MaterialTheme.typography.titleMedium)
                        }

                        OneUiThemePreset.entries.forEach { preset ->
                            val isSelected = config.themePreset == preset
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.surfaceContainerHighest
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) Color(preset.accentArgb) else HairlineBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { viewModel.applyThemePreset(preset) }
                                    .testTag("preset_${preset.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color(preset.backgroundArgb))
                                            .border(2.dp, Color(preset.accentArgb), CircleShape)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = preset.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = preset.subtitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 12.sp
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Terpilih",
                                            tint = Color(preset.accentArgb)
                                        )
                                    }
                                }
                            }
                        }

                        // Custom color swatches
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Kustomisasi Warna Latar Kapsul",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CustomSurfaceSwatches.forEach { argb ->
                                val selected = config.customBackgroundArgb == argb &&
                                    config.themePreset == OneUiThemePreset.CUSTOM_PALETTE
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(argb))
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) Color.White else HairlineBorder,
                                            shape = CircleShape
                                        )
                                        .clickable { viewModel.setCustomBackgroundColor(argb) }
                                )
                            }
                        }

                        Text(
                            text = "Warna Aksen & Glow One UI",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CustomAccentSwatches.forEach { argb ->
                                val selected = config.customAccentArgb == argb
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(argb))
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) Color.White else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { viewModel.setCustomAccentColor(argb) }
                                )
                            }
                        }
                    }
                }
            }

            // 2. Samsung Edge Lighting Module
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
                            Icon(Icons.Rounded.AutoAwesome, null, tint = LavenderPrism, modifier = Modifier.size(20.dp))
                            Text("Efek Edge Lighting Kapsul", style = MaterialTheme.typography.titleMedium)
                        }

                        EdgeLightingStyle.entries.forEach { style ->
                            SelectableOptionTile(
                                title = style.displayName,
                                subtitle = style.description,
                                isSelected = config.edgeLightingStyle == style,
                                accentColor = LavenderPrism,
                                onClick = { viewModel.setEdgeLightingStyle(style) }
                            )
                        }
                    }
                }
            }

            // 3. Expand-to-Click Multitasking S23 Ultra Module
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
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.PictureInPictureAlt, null, tint = AuraMint, modifier = Modifier.size(20.dp))
                                Column {
                                    Text("Expand-to-Click Multitasking", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Ketuk kartu terbentang untuk membuka aplikasi di S23 Ultra",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Switch(
                                checked = config.expandToClickEnabled,
                                onCheckedChange = { viewModel.setExpandToClickEnabled(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.Black,
                                    checkedTrackColor = AuraMint
                                )
                            )
                        }

                        MultitaskingLaunchMode.entries.forEach { mode ->
                            SelectableOptionTile(
                                title = mode.displayName,
                                subtitle = mode.description,
                                isSelected = config.multitaskingLaunchMode == mode,
                                accentColor = AuraMint,
                                onClick = { viewModel.setMultitaskingMode(mode) }
                            )
                        }
                    }
                }
            }

            // 4. 120Hz Physics & Auto-Collapse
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
                            Icon(Icons.Rounded.Speed, null, tint = GalaxyBlue, modifier = Modifier.size(20.dp))
                            Text("Fisika Animasi & Auto-Tutup", style = MaterialTheme.typography.titleMedium)
                        }

                        AnimationPhysicsPreset.entries.forEach { physics ->
                            SelectableOptionTile(
                                title = physics.displayName,
                                subtitle = physics.description,
                                isSelected = config.physicsPreset == physics,
                                accentColor = GalaxyBlue,
                                onClick = { viewModel.setPhysicsPreset(physics) }
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Durasi Auto-Ringkas Kartu", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(3 to "3 Detik", 5 to "5 Detik", 8 to "8 Detik", 0 to "Manual").forEach { (sec, label) ->
                                val selected = config.autoCollapseSeconds == sec
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { viewModel.setAutoCollapseSeconds(sec) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) GalaxyBlue.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(1.dp, if (selected) GalaxyBlue else HairlineBorder)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (selected) GalaxyBlue else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectableOptionTile(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) accentColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, if (isSelected) accentColor else HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, fontSize = 14.sp)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
            if (isSelected) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Rounded.Check, contentDescription = "Dipilih", tint = accentColor)
            }
        }
    }
}
