package com.example.ui.components

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CloudGame
import com.example.data.model.CloudProvider
import com.example.data.model.GamePlatform
import com.example.data.model.PerformanceProfile
import com.example.data.telemetry.CloudLauncherHelper
import com.example.ui.screens.GameArtworkImage
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldFps
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlayStationBlue
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.SolidBorderSubtle
import com.example.ui.theme.SteamIce
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.ui.viewmodel.CloudPlayUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailLaunchSheet(
    game: CloudGame,
    uiState: CloudPlayUiState,
    onDismiss: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onLaunchExternal: (CloudGame, CloudProvider) -> Unit,
    onStartInAppDeck: (CloudGame, CloudProvider) -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = if (game.platform == GamePlatform.PLAYSTATION) PlayStationBlue else SteamIce
    val providerStatuses = remember(game.id) {
        CloudLauncherHelper.getProviderAvailability(context, game.cloudProviders)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateSurface,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(20.dp)),
            ) {
                GameArtworkImage(
                    imageUrl = game.imageUrl,
                    localDrawableRes = game.localDrawableRes,
                    contentDescription = game.title,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.9f)),
                            ),
                        ),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    PlatformPillBadge(
                        label = if (game.platform == GamePlatform.PLAYSTATION) "PLAYSTATION CLOUD" else "STEAM CLOUD",
                        accentColor = accent,
                    )
                    IconButton(onClick = { onToggleFavorite(game.id) }) {
                        Icon(
                            imageVector = if (game.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (game.isFavorite) ElectricCyan else Color.White,
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                ) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                    )
                    Text(
                        text = game.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            // Stream Specs Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SpecChip("Max ${game.maxFps} FPS", EmeraldFps, Modifier.weight(1f))
                SpecChip(uiState.settings.resolutionLabel, ElectricCyan, Modifier.weight(1f))
                SpecChip(
                    if (game.platform == GamePlatform.PLAYSTATION) {
                        uiState.settings.psCloudTier.badge
                    } else {
                        uiState.settings.steamCloudTier.badge
                    },
                    accent,
                    Modifier.weight(1f),
                )
            }

            Text(
                text = "Controller: ${game.controllerSupport}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )

            // Primary In-App GameHub Stream HUD Launch
            val primaryProvider = game.cloudProviders.firstOrNull() ?: CloudProvider.STEAM_LINK
            Button(
                onClick = { onStartInAppDeck(game, primaryProvider) },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("launch_in_app_deck_button"),
            ) {
                Icon(Icons.Rounded.Gamepad, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Open GameHub Stream HUD (${uiState.settings.targetFps} FPS)",
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Text(
                text = "Direct Cloud Providers",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
            )

            providerStatuses.forEach { status ->
                Surface(
                    onClick = { onLaunchExternal(game, status.provider) },
                    shape = RoundedCornerShape(14.dp),
                    color = SlateSurfaceElevated,
                    border = BorderStroke(1.dp, SolidBorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("provider_launch_${status.provider.name.lowercase()}"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = status.provider.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                            Text(
                                text = if (status.isAppInstalled) {
                                    "Native app installed on device • Ready to launch"
                                } else {
                                    "Opens official cloud portal / store page"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (status.isAppInstalled) EmeraldFps else TextSecondary,
                            )
                        }
                        Icon(
                            imageVector = if (status.isAppInstalled) {
                                Icons.Rounded.PlayArrow
                            } else {
                                Icons.AutoMirrored.Rounded.OpenInNew
                            },
                            contentDescription = "Launch ${status.provider.displayName}",
                            tint = ElectricCyan,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecChip(label: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1,
        )
    }
}

@Composable
fun InAppCloudStreamDeck(
    game: CloudGame,
    provider: CloudProvider,
    uiState: CloudPlayUiState,
    onToggleLiquidGlass: () -> Unit,
    onToggleFpsOverlay: () -> Unit,
    onApplyProfile: (PerformanceProfile) -> Unit,
    onLaunchExternal: (CloudGame, CloudProvider) -> Unit,
    onExit: () -> Unit,
) {
    BackHandler(onBack = onExit)

    val context = LocalContext.current
    val settings = uiState.settings
    val telemetry = uiState.telemetry
    val accent = if (game.platform == GamePlatform.PLAYSTATION) PlayStationBlue else SteamIce
    var lastAction by remember { mutableStateOf("Stream HUD Ready • ${provider.displayName}") }

    fun pressControl(name: String, strong: Boolean = false) {
        lastAction = "Sent $name to ${provider.displayName}"
        if (settings.vibrationHaptics) {
            CloudLauncherHelper.triggerHapticPulse(context, strong = strong)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .testTag("in_app_stream_deck"),
    ) {
        GameArtworkImage(
            imageUrl = game.imageUrl,
            localDrawableRes = game.localDrawableRes,
            contentDescription = game.title,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xD8060911),
                            Color(0x55060911),
                            Color(0xE8060911),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top HUD Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LiquidGlassContainer(
                    shape = RoundedCornerShape(16.dp),
                    elevated = true,
                    accentColor = accent,
                    modifier = Modifier.weight(1f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = game.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                            )
                            Text(
                                text = "${settings.resolutionLabel} • ${settings.bitrateMbps} Mbps • ${settings.videoCodec.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                            )
                        }
                        if (settings.showFpsOverlay) {
                            Text(
                                text = "${telemetry.liveFps} FPS",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldFps,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                IconButton(
                    onClick = onExit,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SlateSurfaceElevated),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Exit Stream Deck",
                        tint = Color.White,
                    )
                }
            }

            // Center Quick Controls & Performance Profile Bar
            LiquidGlassContainer(
                shape = RoundedCornerShape(20.dp),
                elevated = true,
                accentColor = ElectricCyan,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = lastAction,
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LiquidGlassToggleChip(
                            enabled = settings.liquidGlassEnabled,
                            onToggle = onToggleLiquidGlass,
                        )
                        Surface(
                            onClick = onToggleFpsOverlay,
                            shape = CircleShape,
                            color = if (settings.showFpsOverlay) EmeraldFps.copy(alpha = 0.2f) else SlateSurfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                if (settings.showFpsOverlay) EmeraldFps else SolidBorderSubtle,
                            ),
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.Speed,
                                    contentDescription = null,
                                    tint = if (settings.showFpsOverlay) EmeraldFps else TextSecondary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = if (settings.showFpsOverlay) "FPS ON" else "FPS OFF",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PerformanceProfile.entries.forEach { profile ->
                            val selected = settings.performanceProfile == profile
                            Surface(
                                onClick = { onApplyProfile(profile) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) accent.copy(alpha = 0.26f) else SlateSurfaceElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) accent else SolidBorderSubtle,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize(),
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = profile.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { onLaunchExternal(game, provider) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Hand Off Video Stream to ${provider.displayName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan,
                        )
                    }
                }
            }

            // Bottom Virtual Overlay Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                LiquidGlassContainer(
                    shape = RoundedCornerShape(22.dp),
                    accentColor = ElectricCyan,
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        DeckPadButton("▲") { pressControl("D-Pad Up") }
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            DeckPadButton("◀") { pressControl("D-Pad Left") }
                            DeckPadButton("▶") { pressControl("D-Pad Right") }
                        }
                        DeckPadButton("▼") { pressControl("D-Pad Down") }
                    }
                }

                LiquidGlassContainer(
                    shape = RoundedCornerShape(22.dp),
                    accentColor = PlayStationBlue,
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        DeckPadButton("△") { pressControl("Triangle △") }
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            DeckPadButton("□") { pressControl("Square □") }
                            DeckPadButton("○") { pressControl("Circle ○") }
                        }
                        DeckPadButton("✕") { pressControl("Cross ✕", strong = true) }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeckPadButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clip(CircleShape)
            .background(SlateSurfaceElevated.copy(alpha = 0.78f))
            .border(1.dp, ElectricCyan.copy(alpha = 0.5f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
        )
    }
}
