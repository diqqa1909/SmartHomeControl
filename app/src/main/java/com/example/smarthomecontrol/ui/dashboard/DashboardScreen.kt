package com.example.smarthomecontrol.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smarthomecontrol.data.model.HomeFloor
import com.example.smarthomecontrol.data.model.SmartDevice
import com.example.smarthomecontrol.ui.common.DeviceSymbolBadge
import com.example.smarthomecontrol.ui.common.SectionEyebrow
import com.example.smarthomecontrol.ui.common.StatusDot
import com.example.smarthomecontrol.ui.common.StatusPill
import com.example.smarthomecontrol.ui.common.deviceSymbol
import com.example.smarthomecontrol.ui.common.statusAccentColor
import com.example.smarthomecontrol.ui.theme.AccentCyan
import com.example.smarthomecontrol.ui.theme.AccentViolet
import com.example.smarthomecontrol.ui.theme.BackgroundDeep
import com.example.smarthomecontrol.ui.theme.StatusDisconnectedColor
import com.example.smarthomecontrol.ui.theme.StatusErrorColor
import com.example.smarthomecontrol.ui.theme.StatusOnColor
import com.example.smarthomecontrol.ui.theme.SurfaceElevated
import com.example.smarthomecontrol.ui.theme.SurfaceHighlight
import com.example.smarthomecontrol.ui.theme.TextPrimary
import com.example.smarthomecontrol.ui.theme.TextSecondary

@Composable
fun DashboardScreen(
    devices: List<SmartDevice>,
    floors: List<HomeFloor>,
    selectedFloorId: String,
    infoMessage: String,
    unreadAlertCount: Int,
    onFloorSelected: (String) -> Unit,
    onDeviceToggle: (SmartDevice) -> Unit,
    onOpenDevice: (SmartDevice) -> Unit,
    onOpenReports: () -> Unit,
    onOpenAlerts: () -> Unit
) {
    val filteredDevices = if (selectedFloorId == "all") {
        devices
    } else {
        devices.filter { it.floorId == selectedFloorId }
    }

    val selectedFloor = floors.find { it.id == selectedFloorId }

    val errorCount = devices.count { it.status == "ERROR" }
    val disconnectedCount = devices.count { it.status == "DISCONNECTED" }
    val availableCount = devices.size - errorCount - disconnectedCount

    val systemStatus = when {
        errorCount > 0 -> "ERROR"
        disconnectedCount > 0 -> "DISCONNECTED"
        else -> "ON"
    }
    val systemStatusLabel = when {
        errorCount > 0 -> "ATTENTION NEEDED"
        disconnectedCount > 0 -> "DEVICES OFFLINE"
        else -> "ALL SYSTEMS NOMINAL"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDeep),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        item {
            SectionEyebrow(text = "Control Center")
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Smart Home",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusDot(status = systemStatus, size = 7.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = systemStatusLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = statusAccentColor(systemStatus)
                )
            }
            if (infoMessage.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = infoMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    StatChip(label = "Floors", value = floors.size.toString(), accent = AccentCyan)
                }
                item {
                    StatChip(label = "Devices", value = devices.size.toString(), accent = TextPrimary)
                }
                item {
                    StatChip(label = "Online", value = availableCount.toString(), accent = StatusOnColor)
                }
                item {
                    StatChip(label = "Errors", value = errorCount.toString(), accent = StatusErrorColor)
                }
                item {
                    StatChip(
                        label = "Disconnected",
                        value = disconnectedCount.toString(),
                        accent = StatusDisconnectedColor
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceElevated)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    SectionEyebrow(text = "Monitoring")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Reports & Alerts",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onOpenReports,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentCyan,
                            contentColor = BackgroundDeep
                        )
                    ) {
                        Text(text = "USAGE REPORTS", style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Box {
                        OutlinedButton(
                            onClick = onOpenAlerts,
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentViolet)
                        ) {
                            Text(text = "SAFETY ALERTS", style = MaterialTheme.typography.labelLarge)
                        }
                        if (unreadAlertCount > 0) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 14.dp),
                                shape = RoundedCornerShape(50),
                                color = StatusErrorColor
                            ) {
                                Text(
                                    text = unreadAlertCount.toString(),
                                    color = BackgroundDeep,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionEyebrow(text = "Floors")
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FloorChip(
                        label = "All Devices (${devices.size})",
                        selected = selectedFloorId == "all",
                        onClick = { onFloorSelected("all") }
                    )
                }
                items(items = floors, key = { it.id }) { floor ->
                    val count = devices.count { it.floorId == floor.id }
                    FloorChip(
                        label = "${floor.name} ($count)",
                        selected = selectedFloorId == floor.id,
                        onClick = { onFloorSelected(floor.id) }
                    )
                }
            }
            if (selectedFloor != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Level ${selectedFloor.level} • ${selectedFloor.rows} × ${selectedFloor.columns} grid",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        if (selectedFloor != null) {
            item {
                FloorPlanView(floor = selectedFloor, devices = filteredDevices)
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = if (selectedFloorId == "all") "All Devices" else selectedFloor?.name ?: "Devices",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = "${filteredDevices.size} device(s)",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
            }
        }

        items(items = filteredDevices, key = { it.id }) { device ->
            DashboardDeviceCard(
                device = device,
                onQuickToggle = { onDeviceToggle(device) },
                onOpenDevice = { onOpenDevice(device) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, accent: Color) {
    Card(
        modifier = Modifier.width(96.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceElevated),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun FloorChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) AccentCyan else SurfaceHighlight,
        contentColor = if (selected) BackgroundDeep else TextSecondary,
        border = if (selected) null else BorderStroke(1.dp, SurfaceHighlight)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun DashboardDeviceCard(
    device: SmartDevice,
    onQuickToggle: () -> Unit,
    onOpenDevice: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceElevated)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DeviceSymbolBadge(symbol = deviceSymbol(device.type), status = device.status)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = device.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "${device.type.replace('_', ' ')} • ${device.room}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                StatusPill(status = device.status)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "ROW ${device.row} · COL ${device.column}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )

            if (device.type == "MULTI_SWITCH") {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "${device.switches.size} SWITCH CHANNELS",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                device.switches.toSortedMap().forEach { (_, channel) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatusDot(status = channel.status, size = 6.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = channel.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = channel.status,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusAccentColor(channel.status)
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(16.dp))
                QuickPowerButton(status = device.status, onToggle = onQuickToggle)
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onOpenDevice,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, SurfaceHighlight),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
            ) {
                Text(text = "OPEN DEVICE CONTROLS", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun QuickPowerButton(status: String, onToggle: () -> Unit) {
    val enabled = status == "ON" || status == "OFF"
    val text = when (status) {
        "ON" -> "QUICK TURN OFF"
        "OFF" -> "QUICK TURN ON"
        else -> "CONTROL UNAVAILABLE"
    }

    if (status == "ON") {
        OutlinedButton(
            onClick = onToggle,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, StatusErrorColor.copy(alpha = 0.6f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusErrorColor)
        ) {
            Text(text = text, style = MaterialTheme.typography.labelLarge)
        }
    } else {
        Button(
            onClick = onToggle,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentCyan,
                contentColor = BackgroundDeep,
                disabledContainerColor = SurfaceHighlight,
                disabledContentColor = TextSecondary
            )
        ) {
            Text(text = text, style = MaterialTheme.typography.labelLarge)
        }
    }
}