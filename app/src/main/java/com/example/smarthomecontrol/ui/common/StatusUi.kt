package com.example.smarthomecontrol.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smarthomecontrol.ui.theme.StatusDisconnectedColor
import com.example.smarthomecontrol.ui.theme.StatusDisconnectedContainer
import com.example.smarthomecontrol.ui.theme.StatusErrorColor
import com.example.smarthomecontrol.ui.theme.StatusErrorContainer
import com.example.smarthomecontrol.ui.theme.StatusOffColor
import com.example.smarthomecontrol.ui.theme.StatusOffContainer
import com.example.smarthomecontrol.ui.theme.StatusOnColor
import com.example.smarthomecontrol.ui.theme.StatusOnContainer

/**
 * One place that decides what ON / OFF / ERROR / DISCONNECTED mean visually.
 * The dashboard, floor plan, and device detail screens all pull from here so
 * a device's status color never contradicts itself between screens.
 */
fun statusAccentColor(status: String): Color = when (status) {
    "ON" -> StatusOnColor
    "OFF" -> StatusOffColor
    "ERROR" -> StatusErrorColor
    "DISCONNECTED" -> StatusDisconnectedColor
    else -> StatusOffColor
}

fun statusContainerColor(status: String): Color = when (status) {
    "ON" -> StatusOnContainer
    "OFF" -> StatusOffContainer
    "ERROR" -> StatusErrorContainer
    "DISCONNECTED" -> StatusDisconnectedContainer
    else -> StatusOffContainer
}

/** Single-letter map symbol per device type, reused by the floor plan, the
 *  dashboard device list, and the device detail header. */
fun deviceSymbol(type: String): String = when (type) {
    "LIGHT" -> "L"
    "OUTLET" -> "O"
    "IRON" -> "I"
    "CAMERA" -> "C"
    "MULTI_SWITCH" -> "M"
    else -> "D"
}

@Composable
fun StatusPill(
    status: String,
    modifier: Modifier = Modifier,
    label: String = status.replace('_', ' ')
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = statusContainerColor(status),
        contentColor = statusAccentColor(status)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun StatusDot(
    status: String,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .background(color = statusAccentColor(status), shape = CircleShape)
    )
}

@Composable
fun DeviceSymbolBadge(
    symbol: String,
    status: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    val accent = statusAccentColor(status)
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = statusContainerColor(status),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = symbol,
                color = accent,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

/** Small uppercase, letter-spaced caption used above section headings —
 *  gives the "control panel" screens a consistent rhythm. */
@Composable
fun SectionEyebrow(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 1.5.sp,
        modifier = modifier
    )
}