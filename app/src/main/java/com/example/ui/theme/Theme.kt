package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val UltraObsidianColorScheme = darkColorScheme(
    primary = GalaxyBlue,
    onPrimary = OnGalaxyBlue,
    primaryContainer = GalaxyBlueContainer,
    onPrimaryContainer = Color(0xFFD5E6FF),
    secondary = AuraMint,
    onSecondary = Color(0xFF002419),
    secondaryContainer = AuraMintContainer,
    onSecondaryContainer = Color(0xFFB5FCE0),
    tertiary = LavenderPrism,
    onTertiary = Color(0xFF1F0C47),
    tertiaryContainer = LavenderContainer,
    onTertiaryContainer = Color(0xFFE9DDFF),
    error = AmberCoral,
    onError = Color.White,
    errorContainer = AmberCoralContainer,
    onErrorContainer = Color(0xFFFFDAD2),
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = OneUiSurface,
    onSurface = TextPrimary,
    surfaceVariant = OneUiSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = DeepSpace,
    surfaceContainer = OneUiSurface,
    surfaceContainerHigh = OneUiSurfaceElevated,
    surfaceContainerHighest = OneUiSurfaceBright,
    outline = HairlineBorder,
    outlineVariant = Color(0xFF1D2230)
)

// Samsung One UI squircle-inspired rounded shapes
val OneUiShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun UltraIslandTheme(
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val baseDynamic = dynamicDarkColorScheme(LocalContext.current)
        // Keep true AMOLED pitch-black background even when One UI Dynamic Color is active
        baseDynamic.copy(
            background = ObsidianBlack,
            surfaceContainerLowest = ObsidianBlack
        )
    } else {
        UltraObsidianColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = OneUiShapes,
        content = content
    )
}
