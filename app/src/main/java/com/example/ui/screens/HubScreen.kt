package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CloudGame
import com.example.data.model.GamePlatform
import com.example.ui.components.LiquidGlassContainer
import com.example.ui.components.LiquidGlassToggleChip
import com.example.ui.components.PlatformPillBadge
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldFps
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlayStationBlue
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.SolidBorderSubtle
import com.example.ui.theme.SteamIce
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.ui.viewmodel.CloudPlayUiState

@Composable
fun HubScreen(
    uiState: CloudPlayUiState,
    onSelectPlatform: (GamePlatform) -> Unit,
    onToggleLiquidGlass: () -> Unit,
    onOpenGame: (CloudGame) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onRefreshSteam: () -> Unit,
    onOpenSubscriptionsAndPerf: () -> Unit,
    onOpenAccounts: () -> Unit,
    contentPadding: PaddingValues,
) {
    val heroGames = uiState.featuredHeroGames
    val pagerState = rememberPagerState(pageCount = { heroGames.size.coerceAtLeast(1) })

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("hub_screen_list"),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            GameHubTopConsoleHeader(
                uiState = uiState,
                onToggleLiquidGlass = onToggleLiquidGlass,
                onOpenAccounts = onOpenAccounts,
            )
        }

        item {
            PlatformFilterBar(
                selectedPlatform = uiState.selectedPlatform,
                onSelectPlatform = onSelectPlatform,
            )
        }

        if (heroGames.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "FEATURED CLOUD STREAM",
                            style = MaterialTheme.typography.labelLarge,
                            color = ElectricCyan,
                        )
                        Text(
                            text = "${uiState.settings.resolutionLabel} • ${uiState.settings.targetFps} FPS",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                        )
                    }

                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        pageSpacing = 14.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hero_game_pager"),
                    ) { page ->
                        val game = heroGames[page]
                        HeroCloudGameCard(
                            game = game,
                            isFocused = page == pagerState.currentPage,
                            onPlayClick = { onOpenGame(game) },
                            onFavoriteClick = { onToggleFavorite(game.id) },
                        )
                    }
                }
            }
        }

        item {
            PsAndSteamSubscriptionSummaryCard(
                uiState = uiState,
                onClick = onOpenSubscriptionsAndPerf,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            ConnectedAccountsHubCard(
                uiState = uiState,
                onClick = onOpenAccounts,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        if (uiState.mySteamGames.isNotEmpty() && uiState.selectedPlatform != GamePlatform.PLAYSTATION) {
            item {
                CloudRailSection(
                    title = "My Steam Account Games",
                    badgeText = "${uiState.settings.steamDisplayName.ifBlank { uiState.settings.steamAccountHandle }} • ${uiState.mySteamGames.size} games",
                    accentColor = ElectricCyan,
                    games = uiState.mySteamGames.map {
                        it.copy(isFavorite = uiState.favoriteIds.contains(it.id))
                    },
                    isLoading = uiState.isSyncingSteamAccount,
                    onRefresh = null,
                    onGameClick = onOpenGame,
                    onFavoriteClick = onToggleFavorite,
                )
            }
        }

        if (uiState.selectedPlatform != GamePlatform.STEAM) {
            item {
                CloudRailSection(
                    title = "PlayStation Cloud & Remote Play",
                    badgeText = uiState.settings.psCloudTier.badge,
                    accentColor = PlayStationBlue,
                    games = uiState.playStationGames.map {
                        it.copy(isFavorite = uiState.favoriteIds.contains(it.id))
                    },
                    isLoading = false,
                    onRefresh = null,
                    onGameClick = onOpenGame,
                    onFavoriteClick = onToggleFavorite,
                )
            }
        }

        if (uiState.selectedPlatform != GamePlatform.PLAYSTATION) {
            item {
                CloudRailSection(
                    title = "Steam Cloud & GeForce NOW",
                    badgeText = uiState.steamCatalogSourceLabel,
                    accentColor = SteamIce,
                    games = uiState.steamGames.map {
                        it.copy(isFavorite = uiState.favoriteIds.contains(it.id))
                    },
                    isLoading = uiState.isLoadingCatalog,
                    onRefresh = onRefreshSteam,
                    onGameClick = onOpenGame,
                    onFavoriteClick = onToggleFavorite,
                )
            }
        }
    }
}

@Composable
private fun ConnectedAccountsHubCard(
    uiState: CloudPlayUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val steamName = uiState.settings.steamDisplayName.ifBlank { uiState.settings.steamAccountHandle }
    val psnName = uiState.settings.psnHandle

    LiquidGlassContainer(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("hub_accounts_card"),
        shape = RoundedCornerShape(20.dp),
        accentColor = SteamIce,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "ACCOUNTS • STEAM & PLAYSTATION",
                    style = MaterialTheme.typography.labelSmall,
                    color = SteamIce,
                )
                Text(
                    text = buildString {
                        append("PSN: ")
                        append(psnName.ifBlank { "Not linked" })
                        append("  •  Steam: ")
                        append(steamName.ifBlank { "Not linked" })
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (uiState.mySteamGames.isNotEmpty()) {
                        "${uiState.mySteamGames.size} Steam account games synced to your library"
                    } else {
                        "Tap to link your Steam ID & PlayStation Online ID"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(SteamIce.copy(alpha = 0.22f))
                    .border(1.dp, SteamIce.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = if (steamName.isBlank() && psnName.isBlank()) "LINK" else "ACCOUNTS",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun GameHubTopConsoleHeader(
    uiState: CloudPlayUiState,
    onToggleLiquidGlass: () -> Unit,
    onOpenAccounts: () -> Unit,
) {
    val gamepadCount = uiState.telemetry.connectedGamepads.size
    val activePing = uiState.telemetry.steamPingMs ?: uiState.telemetry.psnPingMs

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenAccounts)
                .padding(vertical = 2.dp)
                .testTag("header_accounts_trigger"),
        ) {
            if (uiState.settings.steamAvatarUrl.isNotBlank()) {
                AsyncImage(
                    model = uiState.settings.steamAvatarUrl,
                    contentDescription = "Steam & PSN Account Avatar",
                    placeholder = painterResource(id = R.drawable.img_avatar_gamer_1797495031364),
                    error = painterResource(id = R.drawable.img_avatar_gamer_1797495031364),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, ElectricCyan.copy(alpha = 0.7f), CircleShape),
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_avatar_gamer_1797495031364),
                    contentDescription = "Player profile avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, ElectricCyan.copy(alpha = 0.7f), CircleShape),
                )
            }
            Column {
                Text(
                    text = "CLOUDPLAY HUB",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Gamepad,
                        contentDescription = "Controller status",
                        tint = if (gamepadCount > 0) EmeraldFps else TextSecondary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = if (gamepadCount > 0) {
                            "${uiState.telemetry.connectedGamepads.first().name.take(14)}"
                        } else {
                            "Virtual Pad Ready"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (gamepadCount > 0) EmeraldFps else TextSecondary,
                        maxLines = 1,
                    )
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = "Network status",
                        tint = ElectricCyan,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = activePing?.let { "${it}ms" } ?: uiState.telemetry.networkType,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                    )
                }
            }
        }

        LiquidGlassToggleChip(
            enabled = uiState.settings.liquidGlassEnabled,
            onToggle = onToggleLiquidGlass,
        )
    }
}

@Composable
private fun PlatformFilterBar(
    selectedPlatform: GamePlatform,
    onSelectPlatform: (GamePlatform) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        GamePlatform.entries.forEach { platform ->
            val selected = platform == selectedPlatform
            val accent = when (platform) {
                GamePlatform.ALL -> ElectricCyan
                GamePlatform.PLAYSTATION -> PlayStationBlue
                GamePlatform.STEAM -> SteamIce
            }

            Surface(
                onClick = { onSelectPlatform(platform) },
                shape = CircleShape,
                color = if (selected) accent.copy(alpha = 0.22f) else SlateSurfaceElevated,
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) accent else SolidBorderSubtle,
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("platform_filter_${platform.name.lowercase()}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = when (platform) {
                            GamePlatform.ALL -> Icons.Rounded.CloudQueue
                            GamePlatform.PLAYSTATION -> Icons.Rounded.SportsEsports
                            GamePlatform.STEAM -> Icons.Rounded.Bolt
                        },
                        contentDescription = null,
                        tint = if (selected) accent else TextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = platform.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) TextPrimary else TextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroCloudGameCard(
    game: CloudGame,
    isFocused: Boolean,
    onPlayClick: () -> Unit,
    onFavoriteClick: () -> Unit,
) {
    val accent = if (game.platform == GamePlatform.PLAYSTATION) PlayStationBlue else SteamIce

    LiquidGlassContainer(
        modifier = Modifier
            .fillMaxWidth()
            .height(236.dp)
            .clickable(onClick = onPlayClick)
            .testTag("hero_card_${game.id}"),
        shape = RoundedCornerShape(24.dp),
        elevated = isFocused,
        accentColor = accent,
        borderWidth = if (isFocused) 1.6.dp else 1.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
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
                                Color(0x22060911),
                                Color(0x88080D18),
                                Color(0xEE060911),
                            ),
                        ),
                    ),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlatformPillBadge(
                        label = if (game.platform == GamePlatform.PLAYSTATION) "PS CLOUD" else "STEAM CLOUD",
                        accentColor = accent,
                    )
                    PlatformPillBadge(
                        label = "${game.maxFps} FPS",
                        accentColor = EmeraldFps,
                    )
                }

                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier.testTag("hero_fav_${game.id}"),
                ) {
                    Icon(
                        imageVector = if (game.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (game.isFavorite) "Remove favorite" else "Add favorite",
                        tint = if (game.isFavorite) ElectricCyan else Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = game.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Button(
                    onClick = onPlayClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("hero_play_${game.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "PLAY",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun PsAndSteamSubscriptionSummaryCard(
    uiState: CloudPlayUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LiquidGlassContainer(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("subscription_summary_card"),
        shape = RoundedCornerShape(20.dp),
        accentColor = PlayStationBlue,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "CLOUD SUBSCRIPTIONS & PERF",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan,
                )
                Text(
                    text = "${uiState.settings.psCloudTier.title} • ${uiState.settings.steamCloudTier.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Profile: ${uiState.settings.performanceProfile.label} • FPS Overlay ${if (uiState.settings.showFpsOverlay) "ON" else "OFF"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(PlayStationBlue.copy(alpha = 0.25f))
                    .border(1.dp, PlayStationBlue.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "PASSES",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun CloudRailSection(
    title: String,
    badgeText: String,
    accentColor: Color,
    games: List<CloudGame>,
    isLoading: Boolean,
    onRefresh: (() -> Unit)?,
    onGameClick: (CloudGame) -> Unit,
    onFavoriteClick: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                )
            }
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = accentColor,
                )
            } else if (onRefresh != null) {
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("refresh_steam_catalog_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh Steam catalog",
                        tint = accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(games, key = { it.id }) { game ->
                CompactCloudGameCard(
                    game = game,
                    accentColor = accentColor,
                    onClick = { onGameClick(game) },
                    onFavoriteClick = { onFavoriteClick(game.id) },
                )
            }
        }
    }
}

@Composable
fun CompactCloudGameCard(
    game: CloudGame,
    accentColor: Color,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LiquidGlassContainer(
        modifier = modifier
            .width(216.dp)
            .clickable(onClick = onClick)
            .testTag("compact_card_${game.id}"),
        shape = RoundedCornerShape(18.dp),
        accentColor = accentColor,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp),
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
                                colors = listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.85f)),
                            ),
                        ),
                )
                PlatformPillBadge(
                    label = game.priceLabel,
                    accentColor = accentColor,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                )
                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier.align(Alignment.TopEnd),
                ) {
                    Icon(
                        imageVector = if (game.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Toggle favorite",
                        tint = if (game.isFavorite) ElectricCyan else Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${game.genre} • ${game.maxFps} FPS",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun GameArtworkImage(
    imageUrl: String?,
    localDrawableRes: Int?,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val fallbackRes = localDrawableRes ?: R.drawable.img_hero_cloud_hub_1797495029701
    if (imageUrl != null) {
        AsyncImage(
            model = imageUrl,
            contentDescription = contentDescription,
            placeholder = painterResource(id = fallbackRes),
            error = painterResource(id = fallbackRes),
            contentScale = ContentScale.Crop,
            modifier = modifier.background(VoidBlack),
        )
    } else {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.background(VoidBlack),
        )
    }
}
