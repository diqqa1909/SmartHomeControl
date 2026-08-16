package com.example.smarthomecontrol.ui.device

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smarthomecontrol.data.model.SmartDevice
import com.example.smarthomecontrol.ui.common.DeviceSymbolBadge
import com.example.smarthomecontrol.ui.common.SectionEyebrow
import com.example.smarthomecontrol.ui.common.StatusPill
import com.example.smarthomecontrol.ui.common.deviceSymbol
import com.example.smarthomecontrol.ui.theme.AccentCyan
import com.example.smarthomecontrol.ui.theme.BackgroundDeep
import com.example.smarthomecontrol.ui.theme.StatusErrorColor
import com.example.smarthomecontrol.ui.theme.SurfaceElevated
import com.example.smarthomecontrol.ui.theme.SurfaceHighlight
import com.example.smarthomecontrol.ui.theme.TextPrimary
import com.example.smarthomecontrol.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DeviceDetailScreen(
    device: SmartDevice,
    infoMessage: String,
    onBack: () -> Unit,
    onDeviceToggle: (SmartDevice) -> Unit,
    onSwitchToggle: (device: SmartDevice, switchId: String) -> Unit,
    onSaveLightSchedule: (
        device: SmartDevice,
        enabled: Boolean,
        onHour: Int,
        onMinute: Int,
        offHour: Int,
        offMinute: Int
    ) -> Unit
) {
    var snapshotTime by remember(device.id) { mutableStateOf(System.currentTimeMillis()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDeep)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, SurfaceHighlight),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
            ) {
                Text(text = "← BACK TO DASHBOARD", style = MaterialTheme.typography.labelLarge)
            }
        }

        item {
            CommonDeviceInformation(device = device, infoMessage = infoMessage)
        }

        item {
            when (device.type) {
                "LIGHT" -> LightControlInterface(
                    device = device,
                    onToggle = { onDeviceToggle(device) },
                    onSaveSchedule = { enabled, onHour, onMinute, offHour, offMinute ->
                        onSaveLightSchedule(device, enabled, onHour, onMinute, offHour, offMinute)
                    }
                )
                "OUTLET" -> OutletControlInterface(device = device, onToggle = { onDeviceToggle(device) })
                "IRON" -> IronControlInterface(device = device, onToggle = { onDeviceToggle(device) })
                "CAMERA" -> CameraControlInterface(
                    device = device,
                    snapshotTime = snapshotTime,
                    onRefreshSnapshot = { snapshotTime = System.currentTimeMillis() },
                    onToggle = { onDeviceToggle(device) }
                )
                "MULTI_SWITCH" -> MultiSwitchControlInterface(
                    device = device,
                    onSwitchToggle = { switchId -> onSwitchToggle(device, switchId) }
                )
                else -> UnknownDeviceInterface(device = device)
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/*
 ================================================================
 COMMON INFORMATION
 ================================================================
*/

@Composable
private fun CommonDeviceInformation(device: SmartDevice, infoMessage: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceElevated)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                DeviceSymbolBadge(symbol = deviceSymbol(device.type), status = device.status, size = 52.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = device.name, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                    Text(
                        text = "${device.type.replace('_', ' ')} • ${device.room}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                StatusPill(status = device.status)
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = SurfaceHighlight)
            Spacer(modifier = Modifier.height(16.dp))

            InfoRow(label = "Device ID", value = device.id)
            InfoRow(label = "Floor", value = device.floorId)
            InfoRow(label = "Grid Position", value = "Row ${device.row}, Column ${device.column}")

            if (infoMessage.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(text = infoMessage, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }

            DeviceStatusMessage(status = device.status)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
    }
}

/*
 ================================================================
 LIGHT + SCHEDULING
 ================================================================
*/

@Composable
private fun LightControlInterface(
    device: SmartDevice,
    onToggle: () -> Unit,
    onSaveSchedule: (enabled: Boolean, onHour: Int, onMinute: Int, offHour: Int, offMinute: Int) -> Unit
) {
    var scheduleEnabled by remember(device.id, device.scheduleEnabled) { mutableStateOf(device.scheduleEnabled) }
    var onHourText by remember(device.id, device.scheduleOnHour) { mutableStateOf(device.scheduleOnHour.toString()) }
    var onMinuteText by remember(device.id, device.scheduleOnMinute) {
        mutableStateOf(device.scheduleOnMinute.toString())
    }
    var offHourText by remember(device.id, device.scheduleOffHour) {
        mutableStateOf(device.scheduleOffHour.toString())
    }
    var offMinuteText by remember(device.id, device.scheduleOffMinute) {
        mutableStateOf(device.scheduleOffMinute.toString())
    }

    val onHour = onHourText.toIntOrNull()
    val onMinute = onMinuteText.toIntOrNull()
    val offHour = offHourText.toIntOrNull()
    val offMinute = offMinuteText.toIntOrNull()

    val validSchedule = onHour != null && onHour in 0..23 &&
            onMinute != null && onMinute in 0..59 &&
            offHour != null && offHour in 0..23 &&
            offMinute != null && offMinute in 0..59

    DetailSectionCard(title = "Lighting Control") {
        Text(
            text = if (device.status == "ON") "The light is currently ON." else "The light is currently OFF.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(16.dp))
        PowerControlButton(status = device.status, onToggle = onToggle)

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(color = SurfaceHighlight)
        Spacer(modifier = Modifier.height(20.dp))

        SectionEyebrow(text = "Automatic Schedule")
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (device.scheduleEnabled) "Saved schedule: enabled" else "Saved schedule: disabled",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = scheduleEnabled,
                onCheckedChange = { scheduleEnabled = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = BackgroundDeep,
                    checkedTrackColor = AccentCyan,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = SurfaceHighlight
                )
            )
        }

        if (device.scheduleEnabled) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "ON ${formatTime(device.scheduleOnHour, device.scheduleOnMinute)}  →  " +
                        "OFF ${formatTime(device.scheduleOffHour, device.scheduleOffMinute)}",
                style = MaterialTheme.typography.labelLarge,
                color = AccentCyan
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(text = "Automatic ON Time", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Spacer(modifier = Modifier.height(8.dp))
        ScheduleField(value = onHourText, onValueChange = { onHourText = it }, label = "ON Hour (0-23)")
        Spacer(modifier = Modifier.height(8.dp))
        ScheduleField(value = onMinuteText, onValueChange = { onMinuteText = it }, label = "ON Minute (0-59)")

        Spacer(modifier = Modifier.height(18.dp))
        Text(text = "Automatic OFF Time", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Spacer(modifier = Modifier.height(8.dp))
        ScheduleField(value = offHourText, onValueChange = { offHourText = it }, label = "OFF Hour (0-23)")
        Spacer(modifier = Modifier.height(8.dp))
        ScheduleField(value = offMinuteText, onValueChange = { offMinuteText = it }, label = "OFF Minute (0-59)")

        if (!validSchedule) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Enter a valid 24-hour time. Hours must be 0-23 and minutes 0-59.",
                style = MaterialTheme.typography.bodySmall,
                color = StatusErrorColor
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = {
                if (validSchedule) {
                    onSaveSchedule(scheduleEnabled, onHour!!, onMinute!!, offHour!!, offMinute!!)
                }
            },
            enabled = validSchedule,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentCyan,
                contentColor = BackgroundDeep,
                disabledContainerColor = SurfaceHighlight,
                disabledContentColor = TextSecondary
            )
        ) {
            Text(text = "SAVE LIGHT SCHEDULE", style = MaterialTheme.typography.labelLarge)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Times use the Android device's local clock. Schedules that cross midnight are supported.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun ScheduleField(value: String, onValueChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AccentCyan,
            unfocusedBorderColor = SurfaceHighlight,
            focusedLabelColor = AccentCyan,
            unfocusedLabelColor = TextSecondary,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
        )
    )
}

/*
 ================================================================
 OUTLET
 ================================================================
*/

@Composable
private fun OutletControlInterface(device: SmartDevice, onToggle: () -> Unit) {
    DetailSectionCard(title = "Electrical Outlet") {
        Text(text = "Continuous power supply", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (device.status == "ON") "Power is currently being supplied." else "Power supply is currently OFF.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(20.dp))
        PowerControlButton(status = device.status, onToggle = onToggle)
    }
}

/*
 ================================================================
 IRON
 ================================================================
*/

@Composable
private fun IronControlInterface(device: SmartDevice, onToggle: () -> Unit) {
    val durationMinutes = device.maxOnDurationSeconds / 60

    DetailSectionCard(title = "Safety-Critical Appliance") {
        Text(text = "Appliance: Clothing Iron", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Maximum ON duration: $durationMinutes minutes",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))

        val timerActive = device.status == "ON" && device.turnedOnAt > 0L
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (timerActive) SurfaceHighlight else SurfaceElevated,
            border = BorderStroke(1.dp, if (timerActive) AccentCyan.copy(alpha = 0.4f) else SurfaceHighlight)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = if (timerActive) "SAFETY TIMER: ACTIVE" else "SAFETY TIMER: NOT ACTIVE",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (timerActive) AccentCyan else TextSecondary
                )
                if (timerActive) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Turned ON at ${formatTimestamp(device.turnedOnAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        PowerControlButton(status = device.status, onToggle = onToggle)
    }
}

/*
 ================================================================
 CAMERA
 ================================================================
*/

@Composable
private fun CameraControlInterface(
    device: SmartDevice,
    snapshotTime: Long,
    onRefreshSnapshot: () -> Unit,
    onToggle: () -> Unit
) {
    DetailSectionCard(title = "Security Camera") {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
            shape = RoundedCornerShape(12.dp),
            color = SurfaceHighlight,
            border = BorderStroke(1.dp, SurfaceHighlight)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "MOCK SNAPSHOT", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (device.status == "ON") "Camera Online" else "Camera Not Streaming",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (device.status == "ON") AccentCyan else TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        InfoRow(
            label = "Mock URI",
            value = device.mockImageUrl.ifBlank { "Not configured" }
        )
        InfoRow(label = "Last snapshot", value = formatTimestamp(snapshotTime))

        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = onRefreshSnapshot,
            enabled = device.status == "ON",
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.5f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentCyan)
        ) {
            Text(text = "REFRESH MOCK SNAPSHOT", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(12.dp))
        PowerControlButton(status = device.status, onToggle = onToggle)
    }
}

/*
 ================================================================
 MULTI-SWITCH
 ================================================================
*/

@Composable
private fun MultiSwitchControlInterface(device: SmartDevice, onSwitchToggle: (String) -> Unit) {
    DetailSectionCard(title = "Multi-Switch Unit") {
        Text(
            text = "${device.switches.size} individually addressable switches",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(16.dp))

        val switches = device.switches.toSortedMap()
        switches.forEach { (switchId, switchChannel) ->
            MultiSwitchChannelCard(
                name = switchChannel.name,
                status = switchChannel.status,
                enabled = device.status != "ERROR" && device.status != "DISCONNECTED",
                onToggle = { onSwitchToggle(switchId) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MultiSwitchChannelCard(name: String, status: String, enabled: Boolean, onToggle: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = SurfaceHighlight
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                StatusPill(status = status)
            }
            Spacer(modifier = Modifier.height(10.dp))
            PowerControlButton(status = status, onToggle = onToggle, enabledOverride = enabled)
        }
    }
}

/*
 ================================================================
 SHARED CONTROLS
 ================================================================
*/

@Composable
private fun DetailSectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceElevated)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun PowerControlButton(status: String, onToggle: () -> Unit, enabledOverride: Boolean? = null) {
    val statusEnabled = status == "ON" || status == "OFF"
    val enabled = enabledOverride ?: statusEnabled

    val buttonText = when (status) {
        "ON" -> "TURN OFF"
        "OFF" -> "TURN ON"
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
            Text(text = buttonText, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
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
            Text(text = buttonText, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun DeviceStatusMessage(status: String) {
    val message = when (status) {
        "ERROR" -> "Device is in ERROR state. Controls are disabled."
        "DISCONNECTED" -> "Device is DISCONNECTED. Controls are disabled."
        else -> null
    }
    if (message != null) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = message, style = MaterialTheme.typography.bodySmall, color = StatusErrorColor)
    }
}

/*
 ================================================================
 UNKNOWN DEVICE
 ================================================================
*/

@Composable
private fun UnknownDeviceInterface(device: SmartDevice) {
    DetailSectionCard(title = "Unsupported Device Type") {
        Text(text = "Type: ${device.type}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
}

/*
 ================================================================
 FORMATTING HELPERS
 ================================================================
*/

private fun formatTime(hour: Int, minute: Int): String =
    String.format(Locale.getDefault(), "%02d:%02d", hour, minute)

private fun formatTimestamp(timestamp: Long): String {
    if (timestamp <= 0L) return "-"
    val formatter = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
    return formatter.format(Date(timestamp))
}