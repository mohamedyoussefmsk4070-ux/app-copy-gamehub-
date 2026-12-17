package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.PsConsoleType
import com.example.data.model.PsnRegion
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldFps
import com.example.ui.theme.PlayStationBlue
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.SolidBorderSubtle
import com.example.ui.theme.SteamIce
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.ui.viewmodel.CloudPlayUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AccountsManagementSheet(
    uiState: CloudPlayUiState,
    onDismiss: () -> Unit,
    onConnectSteam: (String) -> Unit,
    onDisconnectSteam: () -> Unit,
    onConnectPsn: (String, PsnRegion, PsConsoleType, String) -> Unit,
    onDisconnectPsn: () -> Unit,
) {
    val context = LocalContext.current
    val settings = uiState.settings
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var steamInput by rememberSaveable(settings.steamAccountHandle) {
        mutableStateOf(settings.steamAccountHandle)
    }
    var psnInput by rememberSaveable(settings.psnHandle) {
        mutableStateOf(settings.psnHandle)
    }
    var psnRegion by rememberSaveable(settings.psnRegion) {
        mutableStateOf(settings.psnRegion)
    }
    var psConsole by rememberSaveable(settings.psConsoleType) {
        mutableStateOf(settings.psConsoleType)
    }
    var remoteHostInput by rememberSaveable(settings.remoteHostIp) {
        mutableStateOf(settings.remoteHostIp)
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
                .padding(bottom = 32.dp)
                .testTag("accounts_management_sheet"),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountCircle,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(26.dp),
                )
                Column {
                    Text(
                        text = "Steam & PlayStation Accounts",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Sync your Steam game library & link your PlayStation Network ID",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            // 1. STEAM ACCOUNT CARD
            LiquidGlassContainer(
                shape = RoundedCornerShape(22.dp),
                elevated = true,
                accentColor = SteamIce,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = SteamIce,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Steam Account",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                            )
                        }
                        PlatformPillBadge(
                            label = if (settings.steamAccountHandle.isNotBlank()) "LINKED" else "NOT LINKED",
                            accentColor = if (settings.steamAccountHandle.isNotBlank()) EmeraldFps else TextMuted,
                        )
                    }

                    if (settings.steamAccountHandle.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(SlateSurfaceElevated)
                                .padding(12.dp),
                        ) {
                            if (settings.steamAvatarUrl.isNotBlank()) {
                                AsyncImage(
                                    model = settings.steamAvatarUrl,
                                    contentDescription = "Steam Avatar",
                                    placeholder = painterResource(R.drawable.img_avatar_gamer_1797495031364),
                                    error = painterResource(R.drawable.img_avatar_gamer_1797495031364),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, SteamIce, CircleShape),
                                )
                            } else {
                                Image(
                                    painter = painterResource(R.drawable.img_avatar_gamer_1797495031364),
                                    contentDescription = "Steam Avatar",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, SteamIce, CircleShape),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = settings.steamDisplayName.ifBlank { settings.steamAccountHandle },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = buildString {
                                        if (settings.steamId64.isNotBlank()) append("ID ${settings.steamId64} • ")
                                        append("${uiState.mySteamGames.size} library games")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SteamIce,
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = steamInput,
                        onValueChange = { steamInput = it },
                        label = { Text("Steam ID, Vanity Name, or Profile URL") },
                        placeholder = { Text("e.g. gaben or 76561197960287930") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("steam_account_input"),
                        colors = accountFieldColors(SteamIce),
                    )

                    uiState.steamAccountError?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonAlert,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { onConnectSteam(steamInput) },
                            enabled = !uiState.isSyncingSteamAccount,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SteamIce,
                                contentColor = VoidBlack,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("connect_steam_button"),
                        ) {
                            if (uiState.isSyncingSteamAccount) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = VoidBlack,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (settings.steamAccountHandle.isNotBlank()) "Sync Steam" else "Connect & Sync",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }

                        if (settings.steamAccountHandle.isNotBlank()) {
                            OutlinedButton(
                                onClick = onDisconnectSteam,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f)),
                                modifier = Modifier.testTag("disconnect_steam_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LinkOff,
                                    contentDescription = "Disconnect Steam",
                                    tint = CrimsonAlert,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://store.steampowered.com/login/"),
                            )
                            context.startActivity(intent)
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SteamIce.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = SteamIce,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Sign in on Steam Web Portal",
                            style = MaterialTheme.typography.labelMedium,
                            color = SteamIce,
                        )
                    }
                }
            }

            // 2. PLAYSTATION NETWORK ACCOUNT CARD
            LiquidGlassContainer(
                shape = RoundedCornerShape(22.dp),
                elevated = true,
                accentColor = PlayStationBlue,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SportsEsports,
                                contentDescription = null,
                                tint = PlayStationBlue,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "PlayStation Network",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                            )
                        }
                        PlatformPillBadge(
                            label = if (settings.psnHandle.isNotBlank()) "LINKED" else "NOT LINKED",
                            accentColor = if (settings.psnHandle.isNotBlank()) EmeraldFps else TextMuted,
                        )
                    }

                    if (settings.psnHandle.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(SlateSurfaceElevated)
                                .padding(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = PlayStationBlue,
                                modifier = Modifier.size(24.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = settings.psnHandle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = "${settings.psConsoleType.label} • ${settings.psnRegion.label} • ${settings.psCloudTier.title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PlayStationBlue,
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = psnInput,
                        onValueChange = { psnInput = it },
                        label = { Text("PlayStation Online ID (PSN)") },
                        placeholder = { Text("e.g. Kratos_PS5") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("psn_account_input"),
                        colors = accountFieldColors(PlayStationBlue),
                    )

                    Text(
                        text = "PSN Region",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PsnRegion.entries.forEach { region ->
                            val selected = psnRegion == region
                            Surface(
                                onClick = { psnRegion = region },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) PlayStationBlue.copy(alpha = 0.24f) else SlateSurfaceElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) PlayStationBlue else SolidBorderSubtle,
                                ),
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Text(
                                    text = region.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }

                    Text(
                        text = "Console Hardware",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PsConsoleType.entries.forEach { console ->
                            val selected = psConsole == console
                            Surface(
                                onClick = { psConsole = console },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) PlayStationBlue.copy(alpha = 0.24f) else SlateSurfaceElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) PlayStationBlue else SolidBorderSubtle,
                                ),
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Text(
                                    text = console.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = remoteHostInput,
                        onValueChange = { remoteHostInput = it },
                        label = { Text("PS5 Remote Play / PC Host IP (optional)") },
                        placeholder = { Text("192.168.1.45") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = accountFieldColors(PlayStationBlue),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = {
                                onConnectPsn(psnInput, psnRegion, psConsole, remoteHostInput)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PlayStationBlue,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("connect_psn_button"),
                        ) {
                            Text(
                                text = if (settings.psnHandle.isNotBlank()) "Update PSN Account" else "Link PlayStation",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }

                        if (settings.psnHandle.isNotBlank()) {
                            OutlinedButton(
                                onClick = onDisconnectPsn,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f)),
                                modifier = Modifier.testTag("disconnect_psn_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LinkOff,
                                    contentDescription = "Disconnect PlayStation",
                                    tint = CrimsonAlert,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://my.account.sony.com/"),
                            )
                            context.startActivity(intent)
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PlayStationBlue.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = PlayStationBlue,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Sign in on PlayStation Account Portal",
                            style = MaterialTheme.typography.labelMedium,
                            color = PlayStationBlue,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun accountFieldColors(accent: Color) = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = SlateSurfaceElevated,
    unfocusedContainerColor = SlateSurfaceElevated,
    focusedBorderColor = accent,
    unfocusedBorderColor = SolidBorderSubtle,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = accent,
    unfocusedLabelColor = TextSecondary,
)
