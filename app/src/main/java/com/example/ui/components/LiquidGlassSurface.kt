package com.example.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOff
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.PerformanceProfile
import com.example.ui.theme.AmberPerf
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldFps
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassBorderCyan
import com.example.ui.theme.GlassFillBase
import com.example.ui.theme.GlassFillElevated
import com.example.ui.theme.LocalLiquidGlassEnabled
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlayStationBlue
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.SolidBorderSubtle
import com.example.ui.theme.SteamIce
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack

@Composable
fun GameHubAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val liquidGlass = LocalLiquidGlassEnabled.current
    val orbAlpha by animateFloatAsState(
        targetValue = if (liquidGlass) 0.48f else 0.18f,
        animationSpec = tween(420),
        label = "ambientOrbAlpha",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "ambientOrbs")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "orbDrift",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(VoidBlack, ObsidianBg, Color(0xFF070C17)),
                ),
            ),
    ) {
        val blurModifier = if (liquidGlass && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier.blur(54.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
        } else {
            Modifier
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier),
        ) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        PlayStationBlue.copy(alpha = orbAlpha * 0.72f),
                        Color.Transparent,
                    ),
                    center = Offset(w * (0.16f + 0.12f * drift), h * 0.14f),
                    radius = w * 0.65f,
                ),
                radius = w * 0.65f,
                center = Offset(w * (0.16f + 0.12f * drift), h * 0.14f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricCyan.copy(alpha = orbAlpha * 0.55f),
                        Color.Transparent,
                    ),
                    center = Offset(w * (0.88f - 0.14f * drift), h * 0.36f),
                    radius = w * 0.55f,
                ),
                radius = w * 0.55f,
                center = Offset(w * (0.88f - 0.14f * drift), h * 0.36f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SteamIce.copy(alpha = orbAlpha * 0.35f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.5f, h * 0.88f),
                    radius = w * 0.62f,
                ),
                radius = w * 0.62f,
                center = Offset(w * 0.5f, h * 0.88f),
            )
        }

        content()
    }
}

@Composable
fun LiquidGlassContainer(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    elevated: Boolean = false,
    accentColor: Color = ElectricCyan,
    borderWidth: Dp = 1.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val liquidGlass = LocalLiquidGlassEnabled.current

    val fillStart by animateColorAsState(
        targetValue = when {
            liquidGlass && elevated -> GlassFillElevated
            liquidGlass -> GlassFillBase
            elevated -> SlateSurfaceElevated
            else -> SlateSurface
        },
        animationSpec = spring(),
        label = "glassFillStart",
    )

    val fillEnd by animateColorAsState(
        targetValue = when {
            liquidGlass -> Color(0x400B1324)
            elevated -> SlateSurfaceElevated
            else -> SlateSurface
        },
        animationSpec = spring(),
        label = "glassFillEnd",
    )

    val borderBrush = if (liquidGlass) {
        Brush.linearGradient(
            colors = listOf(
                GlassBorderBright,
                accentColor.copy(alpha = 0.45f),
                GlassBorderCyan.copy(alpha = 0.2f),
            ),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                SolidBorderSubtle,
                SolidBorderSubtle,
            ),
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(fillStart, fillEnd),
                ),
            )
            .border(
                width = borderWidth,
                brush = borderBrush,
                shape = shape,
            ),
    ) {
        if (liquidGlass) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.10f),
                                Color.Transparent,
                                accentColor.copy(alpha = 0.05f),
                            ),
                        ),
                    ),
            )
        }
        content()
    }
}

@Composable
fun LiquidGlassToggleChip(
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (enabled) ElectricCyan.copy(alpha = 0.18f) else SlateSurfaceElevated,
        animationSpec = spring(),
        label = "glassToggleBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (enabled) ElectricCyan.copy(alpha = 0.72f) else SolidBorderSubtle,
        animationSpec = spring(),
        label = "glassToggleBorder",
    )

    Surface(
        onClick = onToggle,
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("liquid_glass_toggle_chip"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = if (enabled) Icons.Rounded.AutoAwesome else Icons.Rounded.BlurOff,
                contentDescription = if (enabled) "Liquid Glass On" else "Liquid Glass Off",
                tint = if (enabled) ElectricCyan else TextSecondary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = if (enabled) "Glass ON" else "Glass OFF",
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) TextPrimary else TextSecondary,
            )
        }
    }
}

@Composable
fun FloatingFpsOverlayPill(
    liveFps: Int,
    frameTimeMs: Float,
    pingMs: Int?,
    profile: PerformanceProfile,
    modifier: Modifier = Modifier,
) {
    val fpsColor = when {
        liveFps >= 55 -> EmeraldFps
        liveFps >= 35 -> AmberPerf
        else -> CrimsonAlert
    }

    LiquidGlassContainer(
        modifier = modifier.testTag("fps_overlay_pill"),
        shape = RoundedCornerShape(14.dp),
        elevated = true,
        accentColor = fpsColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(fpsColor),
            )
            Icon(
                imageVector = Icons.Rounded.Speed,
                contentDescription = "Live FPS",
                tint = fpsColor,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = "$liveFps FPS",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = fpsColor,
            )
            Text(
                text = "${"%.1f".format(frameTimeMs)}ms",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
            )
            pingMs?.let { ping ->
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "${ping}ms",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan,
                )
            }
            Text(
                text = profile.label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
            )
        }
    }
}

@Composable
fun PlatformPillBadge(
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(accentColor.copy(alpha = 0.22f))
            .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
        )
    }
}
