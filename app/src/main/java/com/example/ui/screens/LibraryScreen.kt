package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CloudGame
import com.example.data.model.GamePlatform
import com.example.ui.components.LiquidGlassContainer
import com.example.ui.components.PlatformPillBadge
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.PlayStationBlue
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.SolidBorderSubtle
import com.example.ui.theme.SteamIce
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.CloudPlayUiState

@Composable
fun LibraryScreen(
    uiState: CloudPlayUiState,
    onSearchChange: (String) -> Unit,
    onSelectPlatform: (GamePlatform) -> Unit,
    onOpenGame: (CloudGame) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenAccounts: () -> Unit,
    contentPadding: PaddingValues,
) {
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    var mySteamAccountOnly by rememberSaveable { mutableStateOf(false) }

    val displayedGames = when {
        mySteamAccountOnly -> {
            val base = uiState.mySteamGames.map {
                it.copy(isFavorite = uiState.favoriteIds.contains(it.id))
            }
            if (uiState.searchQuery.isNotBlank()) {
                base.filter { it.title.contains(uiState.searchQuery, ignoreCase = true) }
            } else {
                base
            }
        }
        favoritesOnly -> uiState.filteredGames.filter { it.isFavorite }
        else -> uiState.filteredGames
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = contentPadding.calculateTopPadding() + 12.dp,
            )
            .testTag("library_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = if (mySteamAccountOnly) "MY STEAM ACCOUNT" else "PS & STEAM LIBRARY",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = if (mySteamAccountOnly) {
                            "${displayedGames.size} games from ${uiState.settings.steamDisplayName.ifBlank { uiState.settings.steamAccountHandle.ifBlank { "Steam" } }}"
                        } else {
                            "${displayedGames.size} cloud-ready titles"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                if (uiState.isSearchingSteam || uiState.isSyncingSteamAccount) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = ElectricCyan,
                    )
                }
            }

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("library_search_input"),
                placeholder = {
                    Text(
                        text = "Search live Steam Store or PS5 Cloud...",
                        color = TextMuted,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search games",
                        tint = ElectricCyan,
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = "Clear search",
                                tint = TextSecondary,
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SlateSurface,
                    unfocusedContainerColor = SlateSurface,
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = SolidBorderSubtle,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(GamePlatform.entries) { platform ->
                val selected = !favoritesOnly && !mySteamAccountOnly && uiState.selectedPlatform == platform
                FilterPill(
                    label = platform.label,
                    selected = selected,
                    accent = when (platform) {
                        GamePlatform.ALL -> ElectricCyan
                        GamePlatform.PLAYSTATION -> PlayStationBlue
                        GamePlatform.STEAM -> SteamIce
                    },
                    onClick = {
                        favoritesOnly = false
                        mySteamAccountOnly = false
                        onSelectPlatform(platform)
                    },
                )
            }
            item {
                FilterPill(
                    label = if (uiState.mySteamGames.isNotEmpty()) {
                        "My Steam (${uiState.mySteamGames.size})"
                    } else {
                        "My Steam"
                    },
                    selected = mySteamAccountOnly,
                    accent = SteamIce,
                    onClick = {
                        favoritesOnly = false
                        mySteamAccountOnly = !mySteamAccountOnly
                    },
                )
            }
            item {
                FilterPill(
                    label = "Favorites",
                    selected = favoritesOnly,
                    accent = ElectricCyan,
                    onClick = {
                        mySteamAccountOnly = false
                        favoritesOnly = !favoritesOnly
                    },
                )
            }
        }

        if (displayedGames.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp, vertical = 40.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(48.dp),
                    )
                    Text(
                        text = if (mySteamAccountOnly) {
                            if (uiState.settings.steamAccountHandle.isBlank()) {
                                "Link your Steam account"
                            } else {
                                "No public Steam games found"
                            }
                        } else {
                            "No matching cloud games"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    Text(
                        text = if (mySteamAccountOnly) {
                            "Connect your Steam ID or Vanity Name with public Game Details to load your Steam library here."
                        } else {
                            "Try searching another Steam title or switch off Favorites."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    if (mySteamAccountOnly) {
                        androidx.compose.material3.Button(
                            onClick = onOpenAccounts,
                            shape = RoundedCornerShape(14.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = SteamIce,
                                contentColor = com.example.ui.theme.VoidBlack,
                            ),
                            modifier = Modifier.testTag("library_link_steam_button"),
                        ) {
                            Text(
                                text = "Link Steam Account",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 166.dp),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    bottom = contentPadding.calculateBottomPadding() + 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(displayedGames, key = { it.id }) { game ->
                    LibraryGridGameCard(
                        game = game,
                        onClick = { onOpenGame(game) },
                        onFavoriteClick = { onToggleFavorite(game.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) accent.copy(alpha = 0.22f) else SlateSurfaceElevated,
        border = BorderStroke(1.dp, if (selected) accent else SolidBorderSubtle),
        modifier = Modifier.minimumInteractiveComponentSize(),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) TextPrimary else TextSecondary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
        )
    }
}

@Composable
private fun LibraryGridGameCard(
    game: CloudGame,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
) {
    val accent = if (game.platform == GamePlatform.PLAYSTATION) PlayStationBlue else SteamIce

    LiquidGlassContainer(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("library_card_${game.id}"),
        shape = RoundedCornerShape(18.dp),
        accentColor = accent,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
            ) {
                GameArtworkImage(
                    imageUrl = game.imageUrl,
                    localDrawableRes = game.localDrawableRes,
                    contentDescription = game.title,
                    modifier = Modifier.fillMaxSize(),
                )
                PlatformPillBadge(
                    label = if (game.platform == GamePlatform.PLAYSTATION) "PS5" else "STEAM",
                    accentColor = accent,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                )
                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier.align(Alignment.TopEnd),
                ) {
                    Icon(
                        imageVector = if (game.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorite ${game.title}",
                        tint = if (game.isFavorite) ElectricCyan else Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = game.priceLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    maxLines = 1,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${game.maxFps} FPS",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "Launch",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
                        )
                    }
                }
            }
        }
    }
}
