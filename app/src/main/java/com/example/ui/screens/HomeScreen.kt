package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DemoScenario
import com.example.model.IslandActivity
import com.example.model.IslandConfig
import com.example.model.IslandPresentation
import com.example.ui.island.DynamicIslandHost
import com.example.ui.theme.AuraMint
import com.example.ui.theme.GalaxyBlue
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LavenderPrism

@Composable
fun HomeScreen(
    config: IslandConfig,
    activity: IslandActivity,
    presentation: IslandPresentation,
    isScreenInteractive: Boolean,
    permissionStatus: PermissionStatus,
    detectedEventCount: Int,
    lastDetectedSource: String,
    viewModel: IslandViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            viewModel.refreshPermissions()
            if (granted) viewModel.sendRealTestNotification()
        }
    )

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
            // 1. Samsung One UI Header + Master Switch
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "UltraIsland",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Galaxy S23 Ultra • One UI Dynamic Capsule",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (config.isEnabled) "Aktif" else "Mati",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (config.isEnabled) AuraMint else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Switch(
                                checked = config.isEnabled,
                                onCheckedChange = { viewModel.setIslandEnabled(it) },
                                modifier = Modifier.testTag("master_island_switch"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.Black,
                                    checkedTrackColor = AuraMint
                                )
                            )
                        }
                    }
                }
            }

            // 2. S23 Ultra Interactive Preview Stage
            item {
                S23UltraLiveStage(
                    config = config,
                    activity = activity,
                    presentation = presentation,
                    isScreenInteractive = isScreenInteractive,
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
            }

            // 3. Real-Time Telemetry & Battery Efficiency Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TelemetryMiniCard(
                        icon = Icons.Rounded.Bolt,
                        iconTint = AuraMint,
                        title = "Baterai AMOLED",
                        value = if (config.amoledBatterySaver) "0% Idle CPU" else "Standar",
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryMiniCard(
                        icon = Icons.Rounded.Speed,
                        iconTint = GalaxyBlue,
                        title = "Deteksi Event",
                        value = "$detectedEventCount Real-Time",
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryMiniCard(
                        icon = Icons.Rounded.PictureInPictureAlt,
                        iconTint = LavenderPrism,
                        title = "Expand-to-Click",
                        value = config.multitaskingLaunchMode.displayName,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. Quick Interactive Simulator + Real OS Notification Test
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Simulasi & Uji Animasi 120Hz",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = lastDetectedSource,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (activity !is IslandActivity.Idle) {
                                OutlinedButton(
                                    onClick = { viewModel.dismissIsland() },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("reset_island_button")
                                ) {
                                    Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Reset", fontSize = 12.sp)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DemoPillChip(DemoScenario.MEDIA, Icons.Rounded.MusicNote, Color(0xFF1DB954)) {
                                viewModel.triggerDemo(DemoScenario.MEDIA)
                            }
                            DemoPillChip(DemoScenario.WHATSAPP, Icons.Rounded.NotificationsActive, Color(0xFF25D366)) {
                                viewModel.triggerDemo(DemoScenario.WHATSAPP)
                            }
                            DemoPillChip(DemoScenario.SUPER_FAST_CHARGING, Icons.Rounded.BatteryChargingFull, AuraMint) {
                                viewModel.triggerDemo(DemoScenario.SUPER_FAST_CHARGING)
                            }
                            DemoPillChip(DemoScenario.GALAXY_BUDS, Icons.Rounded.Headphones, LavenderPrism) {
                                viewModel.triggerDemo(DemoScenario.GALAXY_BUDS)
                            }
                            DemoPillChip(DemoScenario.TIMER, Icons.Rounded.Timer, Color(0xFFFF9F0A)) {
                                viewModel.triggerDemo(DemoScenario.TIMER)
                            }
                            DemoPillChip(DemoScenario.INCOMING_CALL, Icons.Rounded.Call, AuraMint) {
                                viewModel.triggerDemo(DemoScenario.INCOMING_CALL)
                            }
                        }

                        FilledTonalButton(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !permissionStatus.isPostNotificationsGranted
                                ) {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    viewModel.sendRealTestNotification()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("send_real_notif_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Kirim Notifikasi Asli (Uji Listener Real-Time)")
                        }
                    }
                }
            }

            // 5. No-PC Setup & Permissions Card (Samsung One UI Settings)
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
                        Text(
                            text = "Aktivasi di S23 Ultra (Tanpa Komputer)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Aktifkan 2 izin sistem ini agar Dynamic Island muncul di atas kamera punch-hole dan mendeteksi notifikasi secara real-time.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        PermissionActionRow(
                            icon = Icons.Rounded.AccessibilityNew,
                            title = "Overlay Kamera (Aksesibilitas)",
                            subtitle = "Menampilkan kapsul di atas semua aplikasi",
                            isGranted = permissionStatus.isAccessibilityEnabled,
                            testTag = "enable_accessibility_button",
                            onClick = { viewModel.openAccessibilitySettings(context) }
                        )

                        PermissionActionRow(
                            icon = Icons.Rounded.NotificationsActive,
                            title = "Akses Notifikasi Real-Time",
                            subtitle = "Mendeteksi pesan, musik, dan timer seketika",
                            isGranted = permissionStatus.isNotificationListenerEnabled,
                            testTag = "enable_notif_listener_button",
                            onClick = { viewModel.openNotificationListenerSettings(context) }
                        )

                        AnimatedVisibility(visible = !permissionStatus.isAccessibilityEnabled) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Jika tombol Aksesibilitas terkunci di One UI, ketuk Info Aplikasi -> Menu ⋮ -> Izinkan pengaturan terbatas.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = { viewModel.openAppInfoSettings(context) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Info App", fontSize = 12.sp)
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
fun S23UltraLiveStage(
    config: IslandConfig,
    activity: IslandActivity,
    presentation: IslandPresentation,
    isScreenInteractive: Boolean,
    onToggleExpand: () -> Unit,
    onCollapse: () -> Unit,
    onDismiss: () -> Unit,
    onExpandToClick: (IslandActivity) -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onTriggerAction: (Boolean, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = Color(0xFF040507),
        border = BorderStroke(1.5.dp, Color(0xFF2B3142))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(228.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_s23_wallpaper),
                contentDescription = "Pratinjau Layar Galaxy S23 Ultra",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle top OLED vignette so the island melts seamlessly into the top edge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.85f), Color.Transparent)
                        )
                    )
            )

            // Simulated S23 Ultra One UI Status Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "20:56",
                    color = Color.White,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "84%",
                        color = AuraMint,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Physical S23 Ultra camera punch-hole indicator behind the island
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = (config.offsetYdp + 7f).dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF030406))
            )

            // Actual DynamicIslandHost floating over the punch-hole!
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                DynamicIslandHost(
                    config = config,
                    activity = activity,
                    presentation = presentation,
                    isScreenInteractive = isScreenInteractive,
                    isPreviewStage = true,
                    onToggleExpand = onToggleExpand,
                    onCollapse = onCollapse,
                    onDismiss = onDismiss,
                    onExpandToClick = onExpandToClick,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    onPrevious = onPrevious,
                    onTriggerAction = onTriggerAction
                )
            }

            // Bottom subtle instruction bar
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp, start = 14.dp, end = 14.dp),
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.62f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
            ) {
                Text(
                    text = when (presentation) {
                        IslandPresentation.EXPANDED_CARD ->
                            "Ketuk kartu / tombol ${config.multitaskingLaunchMode.displayName} • Geser ke atas untuk tutup"
                        IslandPresentation.COMPACT_SPLIT ->
                            "Ketuk kapsul untuk melihat ekspansi & aksi cepat"
                        else ->
                            "Pilih simulasi di bawah untuk menguji animasi Dynamic Island"
                    },
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun TelemetryMiniCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DemoPillChip(
    scenario: DemoScenario,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("demo_${scenario.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(
                text = scenario.label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PermissionActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isGranted: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            width = 1.dp,
            color = if (isGranted) AuraMint.copy(alpha = 0.4f) else HairlineBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (isGranted) AuraMint.copy(alpha = 0.16f) else GalaxyBlue.copy(alpha = 0.16f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isGranted) Icons.Rounded.CheckCircle else icon,
                        contentDescription = null,
                        tint = if (isGranted) AuraMint else GalaxyBlue,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = onClick,
                modifier = Modifier.testTag(testTag),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isGranted) MaterialTheme.colorScheme.surfaceContainerHighest else GalaxyBlue,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (isGranted) "Aktif" else "Aktifkan",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
