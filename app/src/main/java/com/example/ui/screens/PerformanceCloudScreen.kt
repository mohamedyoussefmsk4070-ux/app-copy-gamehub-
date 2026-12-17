package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.PerformanceProfile
import com.example.data.model.PsCloudTier
import com.example.data.model.SteamCloudTier
import com.example.data.model.VideoCodec
import com.example.ui.components.LiquidGlassContainer
import com.example.ui.components.PlatformPillBadge
import com.example.ui.theme.AmberPerf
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PerformanceCloudScreen(
    uiState: CloudPlayUiState,
    onToggleLiquidGlass: () -> Unit,
    onSetShowFpsOverlay: (Boolean) -> Unit,
    onApplyProfile: (PerformanceProfile) -> Unit,
    onSetTargetFps: (Int) -> Unit,
    onSetResolution: (String) -> Unit,
    onSetBitrate: (Int) -> Unit,
    onSetCodec: (VideoCodec) -> Unit,
    onSetLowLatencyBoost: (Boolean) -> Unit,
    onSetHardwareDecoder: (Boolean) -> Unit,
    onSetPsCloudTier: (PsCloudTier) -> Unit,
    onSetSteamCloudTier: (SteamCloudTier) -> Unit,
    onRunLatencyProbe: () -> Unit,
    onSaveAccountLinks: (String, String, String) -> Unit,
    onOpenAccounts: () -> Unit,
    contentPadding: PaddingValues,
) {
    val context = LocalContext.current
    val settings = uiState.settings
    val telemetry = uiState.telemetry

    var psnId by rememberSaveable(settings.psnHandle) { mutableStateOf(settings.psnHandle) }
    var steamId by rememberSaveable(settings.steamAccountHandle) {
        mutableStateOf(settings.steamAccountHandle)
    }
    var hostIp by rememberSaveable(settings.remoteHostIp) { mutableStateOf(settings.remoteHostIp) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("performance_cloud_screen"),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
            start = 20.dp,
            end = 20.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "PERFORMANCE, FPS & PASSES",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                )
                Text(
                    text = "Liquid Glass UI, live FPS overlay, game performance tuning & PS/Steam Cloud subscriptions",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }

        // 1. Visual & FPS Overlay Parameters
        item {
            LiquidGlassContainer(
                shape = RoundedCornerShape(22.dp),
                elevated = true,
                accentColor = ElectricCyan,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Visual & FPS Display",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                    }

                    SettingToggleRow(
                        title = "Liquid Glass UI",
                        subtitle = if (settings.liquidGlassEnabled) {
                            "Frosted translucent refraction & glowing glass borders ON"
                        } else {
                            "Solid matte GameHub obsidian surfaces OFF"
                        },
                        checked = settings.liquidGlassEnabled,
                        onCheckedChange = { onToggleLiquidGlass() },
                        testTag = "settings_liquid_glass_switch",
                    )

                    SettingToggleRow(
                        title = "Show FPS Overlay",
                        subtitle = "Live Choreographer FPS (${telemetry.liveFps} FPS • ${"%.1f".format(telemetry.frameTimeMs)} ms) HUD pill",
                        checked = settings.showFpsOverlay,
                        onCheckedChange = onSetShowFpsOverlay,
                        testTag = "settings_show_fps_switch",
                    )
                }
            }
        }

        // 2. Game Performance Profiles & Stream Parameters
        item {
            LiquidGlassContainer(
                shape = RoundedCornerShape(22.dp),
                accentColor = EmeraldFps,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            tint = EmeraldFps,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Game Performance Engine",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PerformanceProfile.entries.forEach { profile ->
                            val selected = settings.performanceProfile == profile
                            Surface(
                                onClick = { onApplyProfile(profile) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) EmeraldFps.copy(alpha = 0.2f) else SlateSurfaceElevated,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) EmeraldFps else SolidBorderSubtle,
                                ),
                                modifier = Modifier
                                    .width(148.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("perf_profile_${profile.name.lowercase()}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        text = profile.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) EmeraldFps else TextPrimary,
                                    )
                                    Text(
                                        text = "${profile.recommendedResolution} • ${profile.recommendedFps} FPS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan,
                                    )
                                    Text(
                                        text = profile.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Target FPS Cap",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30, 60, 90, 120).forEach { fps ->
                            val selected = settings.targetFps == fps
                            SelectableChip(
                                label = "$fps FPS",
                                selected = selected,
                                accent = EmeraldFps,
                                onClick = { onSetTargetFps(fps) },
                                testTag = "fps_chip_$fps",
                            )
                        }
                    }

                    Text(
                        text = "Stream Resolution",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf("720p", "1080p", "1440p", "4K UHD").forEach { res ->
                            SelectableChip(
                                label = res,
                                selected = settings.resolutionLabel == res,
                                accent = ElectricCyan,
                                onClick = { onSetResolution(res) },
                                testTag = "res_chip_$res",
                            )
                        }
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Stream Bitrate",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                            )
                            Text(
                                text = "${settings.bitrateMbps} Mbps",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan,
                            )
                        }
                        Slider(
                            value = settings.bitrateMbps.toFloat(),
                            onValueChange = { onSetBitrate(it.toInt()) },
                            valueRange = 10f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = ElectricCyan,
                                activeTrackColor = ElectricCyan,
                                inactiveTrackColor = SolidBorderSubtle,
                            ),
                            modifier = Modifier.testTag("bitrate_slider"),
                        )
                    }

                    Text(
                        text = "Video Decoder Codec",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        VideoCodec.entries.forEach { codec ->
                            SelectableChip(
                                label = codec.label,
                                selected = settings.videoCodec == codec,
                                accent = PlayStationBlue,
                                onClick = { onSetCodec(codec) },
                                testTag = "codec_${codec.name.lowercase()}",
                            )
                        }
                    }

                    SettingToggleRow(
                        title = "Low-Latency Frame Pacing",
                        subtitle = "Minimizes decode queue & network jitter for shooters/racing",
                        checked = settings.lowLatencyBoost,
                        onCheckedChange = onSetLowLatencyBoost,
                        testTag = "low_latency_switch",
                    )

                    SettingToggleRow(
                        title = "Hardware MediaCodec Decode",
                        subtitle = "Offloads HEVC/AV1 decoding to mobile GPU DSP",
                        checked = settings.hardwareDecoder,
                        onCheckedChange = onSetHardwareDecoder,
                        testTag = "hw_decoder_switch",
                    )
                }
            }
        }

        // 3. Abonnement PS Cloud & Steam Cloud Passes
        item {
            LiquidGlassContainer(
                shape = RoundedCornerShape(22.dp),
                accentColor = PlayStationBlue,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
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
                            text = "PS Cloud & Steam Subscriptions",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                    }

                    Text(
                        text = "PlayStation Plus & Remote Play Tier",
                        style = MaterialTheme.typography.titleSmall,
                        color = PlayStationBlue,
                    )

                    PsCloudTier.entries.forEach { tier ->
                        val selected = settings.psCloudTier == tier
                        SubscriptionTierCard(
                            title = tier.title,
                            badge = tier.badge,
                            spec = tier.maxStreamSpec,
                            summary = tier.summary,
                            selected = selected,
                            accent = PlayStationBlue,
                            onSelect = { onSetPsCloudTier(tier) },
                            onOpenPortal = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(tier.officialUrl))
                                context.startActivity(intent)
                            },
                            testTag = "ps_tier_${tier.name.lowercase()}",
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Steam Link & GeForce NOW Cloud Tier",
                        style = MaterialTheme.typography.titleSmall,
                        color = SteamIce,
                    )

                    SteamCloudTier.entries.forEach { tier ->
                        val selected = settings.steamCloudTier == tier
                        SubscriptionTierCard(
                            title = tier.title,
                            badge = tier.badge,
                            spec = tier.maxStreamSpec,
                            summary = tier.summary,
                            selected = selected,
                            accent = SteamIce,
                            onSelect = { onSetSteamCloudTier(tier) },
                            onOpenPortal = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(tier.officialUrl))
                                context.startActivity(intent)
                            },
                            testTag = "steam_tier_${tier.name.lowercase()}",
                        )
                    }
                }
            }
        }

        // 4. Real Device & Cloud Latency Telemetry
        item {
            LiquidGlassContainer(
                shape = RoundedCornerShape(22.dp),
                accentColor = ElectricCyan,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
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
                                imageVector = Icons.Rounded.NetworkCheck,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Live Network & Device Telemetry",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                            )
                        }
                        OutlinedButton(
                            onClick = onRunLatencyProbe,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("run_ping_test_button"),
                        ) {
                            if (telemetry.isProbingLatency) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = ElectricCyan,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Measure Ping",
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ping", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TelemetryStatTile(
                            label = "PlayStation",
                            value = telemetry.psnPingMs?.let { "${it} ms" } ?: "-- ms",
                            accent = PlayStationBlue,
                            modifier = Modifier.weight(1f),
                        )
                        TelemetryStatTile(
                            label = "Steam CDN",
                            value = telemetry.steamPingMs?.let { "${it} ms" } ?: "-- ms",
                            accent = SteamIce,
                            modifier = Modifier.weight(1f),
                        )
                        TelemetryStatTile(
                            label = "GeForce NOW",
                            value = telemetry.geforcePingMs?.let { "${it} ms" } ?: "-- ms",
                            accent = EmeraldFps,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TelemetryStatTile(
                            label = "Link (${telemetry.networkType})",
                            value = if (telemetry.linkSpeedMbps > 0) "${telemetry.linkSpeedMbps} Mbps" else "Active",
                            accent = ElectricCyan,
                            modifier = Modifier.weight(1f),
                        )
                        TelemetryStatTile(
                            label = "Battery / Thermal",
                            value = "${telemetry.batteryPercent}% • ${"%.1f".format(telemetry.batteryTempC)}°C",
                            accent = if (telemetry.batteryTempC > 41f) CrimsonAlert else AmberPerf,
                            icon = Icons.Rounded.BatteryChargingFull,
                            modifier = Modifier.weight(1f),
                        )
                        TelemetryStatTile(
                            label = "Free RAM",
                            value = if (telemetry.totalRamMb > 0) "${telemetry.freeRamMb} MB" else "--",
                            accent = SteamIce,
                            icon = Icons.Rounded.Memory,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // 5. Linked Accounts & Local PS5 / PC Host IP
        item {
            LiquidGlassContainer(
                shape = RoundedCornerShape(22.dp),
                accentColor = SteamIce,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = SteamIce,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Linked Console & Steam Rig",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                    }

                    OutlinedTextField(
                        value = psnId,
                        onValueChange = { psnId = it },
                        label = { Text("PlayStation Online ID (PSN)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = darkFieldColors(),
                    )
                    OutlinedTextField(
                        value = steamId,
                        onValueChange = { steamId = it },
                        label = { Text("Steam ID / Account Handle") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = darkFieldColors(),
                    )
                    OutlinedTextField(
                        value = hostIp,
                        onValueChange = { hostIp = it },
                        label = { Text("Local PS5 / Moonlight PC IP (optional)") },
                        placeholder = { Text("e.g. 192.168.1.45") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = darkFieldColors(),
                    )

                    telemetry.customHostPingMs?.let { ping ->
                        Text(
                            text = "Local Host Reachable: ${ping} ms RTT",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldFps,
                        )
                    }

                    Button(
                        onClick = { onSaveAccountLinks(steamId, psnId, hostIp) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = VoidBlack,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_rig_links_button"),
                    ) {
                        Text(
                            text = "Save Rig & Sync Steam Library",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenAccounts,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SteamIce.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_accounts_manager_button"),
                    ) {
                        Text(
                            text = "Open Full Steam & PSN Accounts Manager",
                            style = MaterialTheme.typography.labelMedium,
                            color = SteamIce,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = VoidBlack,
                checkedTrackColor = ElectricCyan,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = SlateSurfaceElevated,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun SelectableChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else SlateSurfaceElevated,
        border = BorderStroke(1.dp, if (selected) accent else SolidBorderSubtle),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (selected) TextPrimary else TextSecondary,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
        )
    }
}

@Composable
private fun SubscriptionTierCard(
    title: String,
    badge: String,
    spec: String,
    summary: String,
    selected: Boolean,
    accent: Color,
    onSelect: () -> Unit,
    onOpenPortal: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.16f) else SlateSurfaceElevated,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accent else SolidBorderSubtle,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (selected) accent else TextMuted),
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                }
                PlatformPillBadge(label = badge, accentColor = accent)
            }
            Text(
                text = spec,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
            )
            Text(
                text = summary,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onOpenPortal)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Manage Official Pass",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Open official subscription page",
                        tint = ElectricCyan,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SlateSurfaceElevated)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(13.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = accent,
            maxLines = 1,
        )
    }
}

@Composable
private fun darkFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = SlateSurface,
    unfocusedContainerColor = SlateSurface,
    focusedBorderColor = ElectricCyan,
    unfocusedBorderColor = SolidBorderSubtle,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = ElectricCyan,
    unfocusedLabelColor = TextSecondary,
)
