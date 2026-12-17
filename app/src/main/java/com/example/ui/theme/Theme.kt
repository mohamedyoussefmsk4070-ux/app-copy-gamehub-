package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.dp

val LocalLiquidGlassEnabled = compositionLocalOf { true }

private val GameHubDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = VoidBlack,
    primaryContainer = PlayStationDeep,
    onPrimaryContainer = TextPrimary,
    secondary = PlayStationBlue,
    onSecondary = TextPrimary,
    secondaryContainer = SlateSurfaceHighlight,
    onSecondaryContainer = SteamIce,
    tertiary = EmeraldFps,
    onTertiary = VoidBlack,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = SolidBorderSubtle,
    outlineVariant = GlassBorderCyan,
    error = CrimsonAlert,
    onError = TextPrimary,
)

private val GameHubShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun CloudPlayTheme(
    liquidGlassEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLiquidGlassEnabled provides liquidGlassEnabled) {
        MaterialTheme(
            colorScheme = GameHubDarkColorScheme,
            typography = CloudPlayTypography,
            shapes = GameHubShapes,
            content = content,
        )
    }
}
