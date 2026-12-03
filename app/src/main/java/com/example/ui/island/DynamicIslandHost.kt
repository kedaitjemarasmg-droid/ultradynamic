package com.example.ui.island

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AnimationPhysicsPreset
import com.example.model.EdgeLightingStyle
import com.example.model.IslandActivity
import com.example.model.IslandConfig
import com.example.model.IslandPresentation
import com.example.model.MultitaskingLaunchMode
import com.example.model.OneUiThemePreset
import com.example.ui.theme.AuraMint
import com.example.ui.theme.GalaxyBlue
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LavenderPrism

/**
 * Hardware-accelerated Dynamic Island capsule optimized for Galaxy S23 Ultra 120Hz LTPO AMOLED:
 * - Size & corner radius morph with spring physics tuned to AnimationPhysicsPreset.
 * - Background color adapts to One UI theme presets or Material You dynamic color.
 * - Edge lighting uses drawWithCache to avoid per-frame Brush allocations.
 * - Infinite equalizer / pulse animations unmount completely when idle or screen off.
 */
@Composable
fun DynamicIslandHost(
    config: IslandConfig,
    activity: IslandActivity,
    presentation: IslandPresentation,
    isScreenInteractive: Boolean,
    modifier: Modifier = Modifier,
    isPreviewStage: Boolean = false,
    onToggleExpand: () -> Unit,
    onCollapse: () -> Unit,
    onDismiss: () -> Unit,
    onExpandToClick: (IslandActivity) -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onTriggerAction: (isPrimary: Boolean, label: String) -> Unit
) {
    if (!config.isEnabled) return
    if (activity is IslandActivity.Idle && config.hideWhenIdle && !isPreviewStage) return

    val haptics = LocalHapticFeedback.current
    val effectivePresentation = if (activity is IslandActivity.Idle && presentation == IslandPresentation.EXPANDED_CARD) {
        IslandPresentation.MINIMAL_PILL
    } else {
        presentation
    }

    val targetWidth: Dp
    val targetHeight: Dp
    val targetCorner: Dp

    when (effectivePresentation) {
        IslandPresentation.HIDDEN -> {
            targetWidth = 38.dp
            targetHeight = 28.dp
            targetCorner = 20.dp
        }
        IslandPresentation.MINIMAL_PILL -> {
            targetWidth = (106f + config.pillWidthOffsetDp).coerceIn(76f, 160f).dp
            targetHeight = config.pillHeightDp.coerceIn(28f, 44f).dp
            targetCorner = config.cornerRadiusDp.dp
        }
        IslandPresentation.COMPACT_SPLIT -> {
            targetWidth = (224f + config.pillWidthOffsetDp).coerceIn(180f, 300f).dp
            targetHeight = (config.pillHeightDp + 4f).coerceIn(34f, 48f).dp
            targetCorner = config.cornerRadiusDp.dp
        }
        IslandPresentation.EXPANDED_CARD -> {
            targetWidth = 344.dp
            targetHeight = when (activity) {
                is IslandActivity.MediaPlayback -> 148.dp
                is IslandActivity.NotificationAlert -> 136.dp
                is IslandActivity.IncomingCall -> 132.dp
                is IslandActivity.ChargingStatus -> 108.dp
                is IslandActivity.DeviceConnected -> 114.dp
                is IslandActivity.TimerLive -> 114.dp
                IslandActivity.Idle -> config.pillHeightDp.dp
            }
            targetCorner = (config.cornerRadiusDp + 6f).coerceIn(24f, 36f).dp
        }
    }

    val dpAnimSpec = remember(config.physicsPreset) {
        when (config.physicsPreset) {
            AnimationPhysicsPreset.IOS_SILK_120HZ -> spring<Dp>(
                dampingRatio = 0.72f,
                stiffness = 380f
            )
            AnimationPhysicsPreset.ONE_UI_SNAPPY -> spring<Dp>(
                dampingRatio = 0.86f,
                stiffness = 580f
            )
            AnimationPhysicsPreset.ECO_LOW_POWER -> tween<Dp>(
                durationMillis = 170,
                easing = FastOutSlowInEasing
            )
        }
    }

    val animatedWidth by animateDpAsState(targetValue = targetWidth, animationSpec = dpAnimSpec, label = "islandWidth")
    val animatedHeight by animateDpAsState(targetValue = targetHeight, animationSpec = dpAnimSpec, label = "islandHeight")
    val animatedCorner by animateDpAsState(targetValue = targetCorner, animationSpec = dpAnimSpec, label = "islandCorner")

    // Resolve One UI / AMOLED background color
    val dynamicYouSurface = MaterialTheme.colorScheme.surfaceContainerHigh
    val dynamicYouAccent = MaterialTheme.colorScheme.primary
    val baseBgColor = remember(config.themePreset, config.customBackgroundArgb, dynamicYouSurface) {
        when (config.themePreset) {
            OneUiThemePreset.OLED_OBSIDIAN -> Color.Black
            OneUiThemePreset.ONE_UI_DYNAMIC_YOU -> lerp(Color.Black, dynamicYouSurface, 0.78f)
            OneUiThemePreset.CUSTOM_PALETTE -> Color(config.customBackgroundArgb)
            else -> Color(config.themePreset.backgroundArgb)
        }
    }
    val finalBgColor = if (config.amoledBatterySaver && effectivePresentation == IslandPresentation.MINIMAL_PILL) {
        Color.Black
    } else {
        baseBgColor
    }

    val accentColor = remember(config.themePreset, config.customAccentArgb, activity.accentArgb, dynamicYouAccent) {
        when (config.edgeLightingStyle) {
            EdgeLightingStyle.APP_ADAPTIVE -> Color(activity.accentArgb)
            else -> when (config.themePreset) {
                OneUiThemePreset.ONE_UI_DYNAMIC_YOU -> dynamicYouAccent
                OneUiThemePreset.CUSTOM_PALETTE -> Color(config.customAccentArgb)
                else -> Color(config.themePreset.accentArgb)
            }
        }
    }

    val shouldAnimateContinuous = isScreenInteractive &&
        effectivePresentation != IslandPresentation.HIDDEN &&
        !(config.amoledBatterySaver && effectivePresentation == IslandPresentation.MINIMAL_PILL)

    val auroraAlpha = if (
        config.edgeLightingStyle == EdgeLightingStyle.AURORA_PULSE &&
        shouldAnimateContinuous &&
        activity !is IslandActivity.Idle
    ) {
        val pulseTransition = rememberInfiniteTransition(label = "auroraPulse")
        val pulse by pulseTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(
                animation = tween(1300, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "auroraAlpha"
        )
        pulse
    } else {
        when (config.edgeLightingStyle) {
            EdgeLightingStyle.NONE -> 0f
            EdgeLightingStyle.ONE_UI_SUBTLE -> if (effectivePresentation == IslandPresentation.MINIMAL_PILL && config.amoledBatterySaver) 0.16f else 0.38f
            EdgeLightingStyle.AURORA_PULSE,
            EdgeLightingStyle.APP_ADAPTIVE -> if (activity is IslandActivity.Idle) 0.2f else 0.72f
        }
    }

    Box(
        modifier = modifier
            .offset(x = config.offsetXdp.dp, y = config.offsetYdp.dp)
            .size(width = animatedWidth, height = animatedHeight)
            .graphicsLayer {
                clip = true
                shape = RoundedCornerShape(animatedCorner)
            }
            .background(finalBgColor)
            .drawWithCache {
                val strokeWidthPx = 1.35.dp.toPx()
                val cornerPx = animatedCorner.toPx()
                val brush = Brush.linearGradient(
                    colors = listOf(
                        accentColor.copy(alpha = auroraAlpha),
                        Color.White.copy(alpha = (auroraAlpha * 0.45f).coerceIn(0f, 1f)),
                        accentColor.copy(alpha = auroraAlpha * 0.7f)
                    )
                )
                onDrawWithContent {
                    drawContent()
                    if (auroraAlpha > 0.01f) {
                        drawRoundRect(
                            brush = brush,
                            cornerRadius = CornerRadius(cornerPx, cornerPx),
                            style = Stroke(width = strokeWidthPx)
                        )
                    }
                }
            }
            .pointerInput(effectivePresentation) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -18f && effectivePresentation == IslandPresentation.EXPANDED_CARD) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onCollapse()
                    }
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                if (effectivePresentation == IslandPresentation.EXPANDED_CARD && config.expandToClickEnabled) {
                    onExpandToClick(activity)
                } else {
                    onToggleExpand()
                }
            }
            .testTag("dynamic_island_pill"),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = Pair(effectivePresentation, activity),
            transitionSpec = {
                (fadeIn(tween(180)) + scaleIn(initialScale = 0.92f, animationSpec = tween(220)))
                    .togetherWith(fadeOut(tween(140)) + scaleOut(targetScale = 0.94f, animationSpec = tween(160)))
            },
            label = "islandContentMorph"
        ) { (pres, act) ->
            when (pres) {
                IslandPresentation.HIDDEN -> Spacer(modifier = Modifier.fillMaxSize())
                IslandPresentation.MINIMAL_PILL -> MinimalIdleContent(accentColor = accentColor)
                IslandPresentation.COMPACT_SPLIT -> CompactSplitContent(
                    activity = act,
                    accentColor = accentColor,
                    allowLiveAnimations = shouldAnimateContinuous && !config.pauseAnimationsWhenScreenOff || isPreviewStage
                )
                IslandPresentation.EXPANDED_CARD -> ExpandedCardContent(
                    activity = act,
                    accentColor = accentColor,
                    multitaskingMode = config.multitaskingLaunchMode,
                    expandToClickEnabled = config.expandToClickEnabled,
                    allowLiveAnimations = shouldAnimateContinuous,
                    onCollapse = onCollapse,
                    onDismiss = onDismiss,
                    onExpandToClick = { onExpandToClick(act) },
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    onPrevious = onPrevious,
                    onTriggerAction = onTriggerAction
                )
            }
        }
    }
}

@Composable
private fun MinimalIdleContent(accentColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left subtle Samsung sensor dot
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.65f))
        )
        // Center space reserved for S23 Ultra physical camera cutout
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(Color(0xFF07080B))
        )
        Spacer(modifier = Modifier.width(6.dp))
    }
}

@Composable
private fun CompactSplitContent(
    activity: IslandActivity,
    accentColor: Color,
    allowLiveAnimations: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left wing (before S23 Ultra camera punch-hole)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            when (activity) {
                is IslandActivity.MediaPlayback -> {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(activity.accentArgb).copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = "Musik aktif",
                            tint = Color(activity.accentArgb),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = activity.title,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                is IslandActivity.NotificationAlert -> {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(activity.accentArgb).copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = "Notifikasi baru",
                            tint = Color(activity.accentArgb),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = activity.title,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                is IslandActivity.ChargingStatus -> {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = "Mengisi daya",
                        tint = AuraMint,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (activity.isSuperFast) "Super Fast" else "Mengisi",
                        color = AuraMint,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
                is IslandActivity.TimerLive -> {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = "Timer",
                        tint = Color(activity.accentArgb),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = activity.label,
                        color = Color.White,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                is IslandActivity.DeviceConnected -> {
                    Icon(
                        imageVector = Icons.Rounded.Headphones,
                        contentDescription = "Perangkat terhubung",
                        tint = LavenderPrism,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = activity.deviceName,
                        color = Color.White,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                is IslandActivity.IncomingCall -> {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Panggilan masuk",
                        tint = AuraMint,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = activity.callerName,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IslandActivity.Idle -> Unit
            }
        }

        // Camera punch-hole gap
        Spacer(modifier = Modifier.width(24.dp))

        // Right wing
        Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = Modifier.width(56.dp)
        ) {
            when (activity) {
                is IslandActivity.MediaPlayback -> {
                    AudioWaveformBars(
                        color = Color(activity.accentArgb),
                        isPlaying = activity.isPlaying && allowLiveAnimations
                    )
                }
                is IslandActivity.NotificationAlert -> {
                    Text(
                        text = activity.appName,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                is IslandActivity.ChargingStatus -> {
                    Text(
                        text = "${activity.batteryPercent}%",
                        color = AuraMint,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                is IslandActivity.TimerLive -> {
                    Text(
                        text = formatDuration(activity.remainingSeconds),
                        color = Color(activity.accentArgb),
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                is IslandActivity.DeviceConnected -> {
                    Text(
                        text = "${activity.batteryPercent}%",
                        color = LavenderPrism,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                is IslandActivity.IncomingCall -> {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(AuraMint.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(AuraMint)
                        )
                    }
                }
                IslandActivity.Idle -> Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }
        }
    }
}

@Composable
private fun ExpandedCardContent(
    activity: IslandActivity,
    accentColor: Color,
    multitaskingMode: MultitaskingLaunchMode,
    expandToClickEnabled: Boolean,
    allowLiveAnimations: Boolean,
    onCollapse: () -> Unit,
    onDismiss: () -> Unit,
    onExpandToClick: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onTriggerAction: (isPrimary: Boolean, label: String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        when (activity) {
            is IslandActivity.MediaPlayback -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(activity.accentArgb).copy(alpha = 0.22f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = "Cover musik",
                                tint = Color(activity.accentArgb),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activity.title,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activity.artist,
                            color = Color.White.copy(alpha = 0.68f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    AudioWaveformBars(
                        color = Color(activity.accentArgb),
                        isPlaying = activity.isPlaying && allowLiveAnimations
                    )
                }

                LinearProgressIndicator(
                    progress = { activity.progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = Color(activity.accentArgb),
                    trackColor = Color.White.copy(alpha = 0.14f),
                    strokeCap = StrokeCap.Round
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onPrevious, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Rounded.SkipPrevious, "Sebelumnya", tint = Color.White)
                        }
                        IconButton(
                            onClick = onPlayPause,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                        ) {
                            Icon(
                                imageVector = if (activity.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (activity.isPlaying) "Jeda" else "Putar",
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = onNext, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Rounded.SkipNext, "Berikutnya", tint = Color.White)
                        }
                    }

                    if (expandToClickEnabled) {
                        MultitaskingChipButton(
                            mode = multitaskingMode,
                            accentColor = accentColor,
                            onClick = onExpandToClick
                        )
                    }
                }
            }

            is IslandActivity.NotificationAlert -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(activity.accentArgb).copy(alpha = 0.22f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = activity.appName,
                                tint = Color(activity.accentArgb),
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = activity.title,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Text(
                                text = "• ${activity.appName}",
                                color = Color.White.copy(alpha = 0.55f),
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = activity.message,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup notifikasi",
                            tint = Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (activity.primaryActionLabel != null) {
                        IslandActionPill(
                            label = activity.primaryActionLabel,
                            containerColor = Color(activity.accentArgb).copy(alpha = 0.22f),
                            contentColor = Color(activity.accentArgb),
                            onClick = { onTriggerAction(true, activity.primaryActionLabel) }
                        )
                    }
                    if (activity.secondaryActionLabel != null) {
                        IslandActionPill(
                            label = activity.secondaryActionLabel,
                            containerColor = Color.White.copy(alpha = 0.10f),
                            contentColor = Color.White,
                            onClick = { onTriggerAction(false, activity.secondaryActionLabel) }
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    if (expandToClickEnabled) {
                        MultitaskingChipButton(
                            mode = multitaskingMode,
                            accentColor = accentColor,
                            onClick = onExpandToClick
                        )
                    }
                }
            }

            is IslandActivity.ChargingStatus -> {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(46.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = AuraMint.copy(alpha = 0.18f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.BatteryChargingFull,
                                    contentDescription = "Status pengisian daya",
                                    tint = AuraMint,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = activity.wattageLabel,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (activity.isWireless) "Fast Wireless Charging" else "Galaxy S23 Ultra Battery Care",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 12.sp
                            )
                        }
                    }
                    Text(
                        text = "${activity.batteryPercent}%",
                        color = AuraMint,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            is IslandActivity.DeviceConnected -> {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            modifier = Modifier.size(46.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = LavenderPrism.copy(alpha = 0.2f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Headphones,
                                    contentDescription = activity.deviceName,
                                    tint = LavenderPrism,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = activity.deviceName,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activity.subLabel,
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${activity.batteryPercent}%",
                            color = LavenderPrism,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Terhubung",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 10.sp
                        )
                    }
                }
            }

            is IslandActivity.TimerLive -> {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = CircleShape,
                            color = Color(activity.accentArgb).copy(alpha = 0.2f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = "Timer aktif",
                                    tint = Color(activity.accentArgb),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = activity.label,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Samsung Clock Live",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 11.sp
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = formatDuration(activity.remainingSeconds),
                            color = Color(activity.accentArgb),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                        ) {
                            Icon(Icons.Rounded.Close, "Hentikan timer", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            is IslandActivity.IncomingCall -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = AuraMint.copy(alpha = 0.22f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Call, "Panggilan", tint = AuraMint, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activity.callerName,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = activity.subtitle,
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 11.sp
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IslandActionPill(
                            label = "Tolak",
                            containerColor = Color(0xFFFF453A).copy(alpha = 0.24f),
                            contentColor = Color(0xFFFF6961),
                            icon = Icons.Rounded.CallEnd,
                            modifier = Modifier.weight(1f),
                            onClick = onDismiss
                        )
                        IslandActionPill(
                            label = if (expandToClickEnabled) "Buka (${multitaskingMode.displayName})" else "Jawab",
                            containerColor = AuraMint.copy(alpha = 0.24f),
                            contentColor = AuraMint,
                            icon = Icons.Rounded.Call,
                            modifier = Modifier.weight(1.4f),
                            onClick = onExpandToClick
                        )
                    }
                }
            }

            IslandActivity.Idle -> {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "UltraIsland Siap",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun MultitaskingChipButton(
    mode: MultitaskingLaunchMode,
    accentColor: Color,
    onClick: () -> Unit
) {
    val icon = when (mode) {
        MultitaskingLaunchMode.POPUP_VIEW -> Icons.Rounded.PictureInPictureAlt
        MultitaskingLaunchMode.SPLIT_SCREEN -> Icons.AutoMirrored.Rounded.OpenInNew
        MultitaskingLaunchMode.FULLSCREEN -> Icons.AutoMirrored.Rounded.OpenInNew
    }
    val label = when (mode) {
        MultitaskingLaunchMode.POPUP_VIEW -> "Pop-Up"
        MultitaskingLaunchMode.SPLIT_SCREEN -> "Split"
        MultitaskingLaunchMode.FULLSCREEN -> "Buka"
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(accentColor.copy(alpha = 0.22f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = "Buka dengan $label", tint = accentColor, modifier = Modifier.size(14.dp))
        Text(
            text = label,
            color = accentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun IslandActionPill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(5.dp))
        }
        Text(
            text = label,
            color = contentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

/**
 * Render-thread optimized audio visualizer: uses graphicsLayer scaleY so no layout pass occurs.
 * Only animates when isPlaying == true.
 */
@Composable
private fun AudioWaveformBars(
    color: Color,
    isPlaying: Boolean
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(16.dp)
    ) {
        if (isPlaying) {
            val transition = rememberInfiniteTransition(label = "wave")
            val phases = listOf(0, 120, 240, 80)
            phases.forEachIndexed { idx, delayMs ->
                val scale by transition.animateFloat(
                    initialValue = 0.3f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(
                            durationMillis = 420 + idx * 70,
                            delayMillis = delayMs,
                            easing = FastOutSlowInEasing
                        ),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "bar_$idx"
                )
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(14.dp)
                        .graphicsLayer {
                            scaleY = scale
                            transformOrigin = TransformOrigin(0.5f, 1f)
                        }
                        .clip(CircleShape)
                        .background(color)
                )
            }
        } else {
            repeat(4) { idx ->
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height((6 + (idx % 2) * 4).dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.55f))
                )
            }
        }
    }
}

private fun formatDuration(totalSeconds: Int): String {
    val mins = (totalSeconds / 60).coerceAtLeast(0)
    val secs = (totalSeconds % 60).coerceAtLeast(0)
    return "%02d:%02d".format(mins, secs)
}
