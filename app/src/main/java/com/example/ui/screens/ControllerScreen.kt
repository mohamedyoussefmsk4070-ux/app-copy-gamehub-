package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.model.ControllerLayoutPreset
import com.example.data.telemetry.CloudLauncherHelper
import com.example.ui.components.LiquidGlassContainer
import com.example.ui.components.PlatformPillBadge
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldFps
import com.example.ui.theme.PlayStationBlue
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.SolidBorderSubtle
import com.example.ui.theme.SteamIce
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.ui.viewmodel.CloudPlayUiState
import kotlin.math.roundToInt

@Composable
fun ControllerScreen(
    uiState: CloudPlayUiState,
    onSetControllerLayout: (ControllerLayoutPreset) -> Unit,
    onSetVibrationHaptics: (Boolean) -> Unit,
    contentPadding: PaddingValues,
) {
    val context = LocalContext.current
    val settings = uiState.settings
    val pads = uiState.telemetry.connectedGamepads

    var lastInputEvent by remember { mutableStateOf("Tap any virtual control or connect DualSense / Xbox") }
    var leftStickOffset by remember { mutableStateOf(Offset.Zero) }
    var rightStickOffset by remember { mutableStateOf(Offset.Zero) }

    fun fireInput(label: String, strong: Boolean = false) {
        lastInputEvent = label
        if (settings.vibrationHaptics) {
            CloudLauncherHelper.triggerHapticPulse(context, strong = strong)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("controller_screen"),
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
                    text = "CONTROLLER & VIRTUAL HUD",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                )
                Text(
                    text = "Live hardware DualSense/Steam gamepad detection & interactive touch overlay",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }

        // Hardware Gamepad Detection Card
        item {
            LiquidGlassContainer(
                shape = RoundedCornerShape(22.dp),
                elevated = true,
                accentColor = if (pads.isNotEmpty()) EmeraldFps else PlayStationBlue,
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
                            imageVector = if (pads.isNotEmpty()) {
                                Icons.Rounded.BluetoothConnected
                            } else {
                                Icons.Rounded.Gamepad
                            },
                            contentDescription = null,
                            tint = if (pads.isNotEmpty()) EmeraldFps else ElectricCyan,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = if (pads.isNotEmpty()) {
                                "${pads.size} Physical Controller Connected"
                            } else {
                                "Hardware Gamepad Scanner"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                    }

                    if (pads.isEmpty()) {
                        Text(
                            text = "No Bluetooth or USB-C gamepad detected via Android InputManager. Connect a DualSense, DualShock 4, Xbox, or GameSir controller — or use the Virtual DualSense HUD below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    } else {
                        pads.forEach { pad ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SlateSurfaceElevated)
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pad.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                    )
                                    Text(
                                        text = if (pad.hasAnalogTriggers) {
                                            "Analog Triggers L2/R2 • Low-Latency HID"
                                        } else {
                                            "Digital HID Gamepad"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EmeraldFps,
                                    )
                                }
                                PlatformPillBadge(
                                    label = if (pad.isPlayStationStyle) "PS Style" else "XInput",
                                    accentColor = if (pad.isPlayStationStyle) PlayStationBlue else SteamIce,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Interactive Virtual DualSense & Steam HUD Tester
        item {
            LiquidGlassContainer(
                shape = RoundedCornerShape(24.dp),
                elevated = true,
                accentColor = ElectricCyan,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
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
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Virtual DualSense HUD",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                            )
                        }
                        PlatformPillBadge(
                            label = settings.controllerLayout.label,
                            accentColor = ElectricCyan,
                        )
                    }

                    // Live Input Readout Strip
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(VoidBlack.copy(alpha = 0.7f))
                            .border(1.dp, ElectricCyan.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = "INPUT TELEMETRY: $lastInputEvent",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan,
                            modifier = Modifier.testTag("controller_telemetry_readout"),
                        )
                    }

                    // Top Shoulder Triggers L2/L1 and R1/R2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TriggerButton("L2", PlayStationBlue) { fireInput("L2 Trigger (Analog 100%)", strong = true) }
                            TriggerButton("L1", SteamIce) { fireInput("L1 Bumper Pressed") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TriggerButton("R1", SteamIce) { fireInput("R1 Bumper Pressed") }
                            TriggerButton("R2", PlayStationBlue) { fireInput("R2 Adaptive Trigger", strong = true) }
                        }
                    }

                    // Main Pad Row: D-Pad + Analog Sticks + Face Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Left D-Pad Cluster
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            PadButton("▲", ElectricCyan) { fireInput("D-Pad UP") }
                            Row(horizontalArrangement = Arrangement.spacedBy(26.dp)) {
                                PadButton("◀", ElectricCyan) { fireInput("D-Pad LEFT") }
                                PadButton("▶", ElectricCyan) { fireInput("D-Pad RIGHT") }
                            }
                            PadButton("▼", ElectricCyan) { fireInput("D-Pad DOWN") }
                        }

                        // Right PlayStation Face Buttons
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            PadButton("△", EmeraldFps) { fireInput("Triangle △ Action") }
                            Row(horizontalArrangement = Arrangement.spacedBy(26.dp)) {
                                PadButton("□", Color(0xFFFF7AD9)) { fireInput("Square □ Action") }
                                PadButton("○", Color(0xFFFF5E7E)) { fireInput("Circle ○ Back") }
                            }
                            PadButton("✕", PlayStationBlue) { fireInput("Cross ✕ Confirm", strong = true) }
                        }
                    }

                    // Dual Analog Thumbsticks
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        VirtualThumbstick(
                            label = "L3 STICK",
                            offset = leftStickOffset,
                            onOffsetChange = { newOff ->
                                leftStickOffset = newOff
                                lastInputEvent = "Left Stick X:${"%.2f".format(newOff.x / 36f)} Y:${"%.2f".format(-newOff.y / 36f)}"
                            },
                            onRelease = { leftStickOffset = Offset.Zero },
                        )
                        VirtualThumbstick(
                            label = "R3 STICK",
                            offset = rightStickOffset,
                            onOffsetChange = { newOff ->
                                rightStickOffset = newOff
                                lastInputEvent = "Right Stick X:${"%.2f".format(newOff.x / 36f)} Y:${"%.2f".format(-newOff.y / 36f)}"
                            },
                            onRelease = { rightStickOffset = Offset.Zero },
                        )
                    }
                }
            }
        }

        // Haptics & Layout Presets
        item {
            LiquidGlassContainer(
                shape = RoundedCornerShape(22.dp),
                accentColor = PlayStationBlue,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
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
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Vibration,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(20.dp),
                            )
                            Column {
                                Text(
                                    text = "DualSense Touch Haptics",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = "Real vibration pulses on virtual buttons & triggers",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                        Switch(
                            checked = settings.vibrationHaptics,
                            onCheckedChange = onSetVibrationHaptics,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = VoidBlack,
                                checkedTrackColor = ElectricCyan,
                            ),
                            modifier = Modifier.testTag("haptics_switch"),
                        )
                    }

                    Text(
                        text = "Overlay Preset",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )

                    ControllerLayoutPreset.entries.forEach { preset ->
                        val selected = settings.controllerLayout == preset
                        Surface(
                            onClick = { onSetControllerLayout(preset) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) PlayStationBlue.copy(alpha = 0.22f) else SlateSurfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                if (selected) PlayStationBlue else SolidBorderSubtle,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("layout_preset_${preset.name.lowercase()}"),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) TextPrimary else TextSecondary,
                                )
                                Text(
                                    text = preset.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TriggerButton(
    label: String,
    accent: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .width(68.dp),
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun PadButton(
    symbol: String,
    accent: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .background(SlateSurfaceElevated)
            .border(1.2.dp, accent.copy(alpha = 0.7f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = accent,
        )
    }
}

@Composable
private fun VirtualThumbstick(
    label: String,
    offset: Offset,
    onOffsetChange: (Offset) -> Unit,
    onRelease: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(VoidBlack.copy(alpha = 0.65f))
                .border(1.5.dp, ElectricCyan.copy(alpha = 0.45f), CircleShape)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = onRelease,
                        onDragCancel = onRelease,
                    ) { change, dragAmount ->
                        change.consume()
                        val candidate = offset + dragAmount
                        val maxRadius = 36f
                        val dist = candidate.getDistance()
                        val clamped = if (dist > maxRadius) {
                            candidate * (maxRadius / dist)
                        } else {
                            candidate
                        }
                        onOffsetChange(clamped)
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(SlateSurfaceElevated)
                    .border(1.5.dp, ElectricCyan, CircleShape),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
        )
    }
}
