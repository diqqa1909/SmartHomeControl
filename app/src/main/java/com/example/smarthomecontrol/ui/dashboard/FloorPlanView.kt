package com.example.smarthomecontrol.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smarthomecontrol.data.model.HomeFloor
import com.example.smarthomecontrol.data.model.SmartDevice
import com.example.smarthomecontrol.ui.common.SectionEyebrow
import com.example.smarthomecontrol.ui.common.StatusDot
import com.example.smarthomecontrol.ui.common.deviceSymbol
import com.example.smarthomecontrol.ui.common.statusAccentColor
import com.example.smarthomecontrol.ui.common.statusContainerColor
import com.example.smarthomecontrol.ui.theme.AccentCyan
import com.example.smarthomecontrol.ui.theme.SurfaceElevated
import com.example.smarthomecontrol.ui.theme.SurfaceHighlight
import com.example.smarthomecontrol.ui.theme.TextPrimary
import com.example.smarthomecontrol.ui.theme.TextSecondary

@Composable
fun FloorPlanView(
    floor: HomeFloor,
    devices: List<SmartDevice>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceElevated)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {

            SectionEyebrow(text = "Floor Plan")
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${floor.name} Layout",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${floor.rows} × ${floor.columns} device grid, positioned by row and column",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))
            FloorGrid(floor = floor, devices = devices)
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = SurfaceHighlight)
            Spacer(modifier = Modifier.height(16.dp))

            SectionEyebrow(text = "Map Symbols")
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LegendChip(symbol = "L", label = "Light")
                LegendChip(symbol = "O", label = "Outlet")
                LegendChip(symbol = "C", label = "Camera")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LegendChip(symbol = "I", label = "Iron (safety-critical)")
                LegendChip(symbol = "M", label = "Multi-switch")
            }

            Spacer(modifier = Modifier.height(20.dp))
            SectionEyebrow(text = "Devices on This Floor")
            Spacer(modifier = Modifier.height(10.dp))

            if (devices.isEmpty()) {
                Text(
                    text = "No devices assigned to this floor.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            } else {
                devices.forEach { device ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusDot(status = device.status)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${deviceSymbol(device.type)}  ${device.name}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "R${device.row} C${device.column}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = device.status,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusAccentColor(device.status)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendChip(symbol: String, label: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = SurfaceHighlight
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.labelLarge,
                color = AccentCyan
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

/*
 ================================================================
 FLOOR GRID — geometry unchanged, colors now pulled from the
 shared status palette so a marker always matches the pills and
 badges used everywhere else in the app.
 ================================================================
*/

@Composable
private fun FloorGrid(
    floor: HomeFloor,
    devices: List<SmartDevice>
) {
    // Avoid division by zero if bad data somehow reaches Firebase.
    val rowCount = if (floor.rows > 0) floor.rows else 8
    val columnCount = if (floor.columns > 0) floor.columns else 8

    val backgroundColor = SurfaceElevated
    val gridColor = SurfaceHighlight
    val wallColor = TextSecondary

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .drawBehind {
                drawRect(color = backgroundColor)

                val cellWidth = size.width / columnCount.toFloat()
                val cellHeight = size.height / rowCount.toFloat()

                for (column in 0..columnCount) {
                    val x = column * cellWidth
                    drawLine(
                        color = gridColor,
                        start = Offset(x = x, y = 0f),
                        end = Offset(x = x, y = size.height),
                        strokeWidth = 1.5f
                    )
                }

                for (row in 0..rowCount) {
                    val y = row * cellHeight
                    drawLine(
                        color = gridColor,
                        start = Offset(x = 0f, y = y),
                        end = Offset(x = size.width, y = y),
                        strokeWidth = 1.5f
                    )
                }

                // Simple floor-plan walls — thicker lines that make the
                // grid read like an abstract house layout.
                if (floor.id == "ground") {
                    drawLine(
                        color = wallColor,
                        start = Offset(x = size.width * 0.55f, y = 0f),
                        end = Offset(x = size.width * 0.55f, y = size.height),
                        strokeWidth = 5f
                    )
                    drawLine(
                        color = wallColor,
                        start = Offset(x = 0f, y = size.height * 0.55f),
                        end = Offset(x = size.width, y = size.height * 0.55f),
                        strokeWidth = 5f
                    )
                } else {
                    drawLine(
                        color = wallColor,
                        start = Offset(x = size.width * 0.62f, y = 0f),
                        end = Offset(x = size.width * 0.62f, y = size.height),
                        strokeWidth = 5f
                    )
                    drawLine(
                        color = wallColor,
                        start = Offset(x = 0f, y = size.height * 0.48f),
                        end = Offset(x = size.width, y = size.height * 0.48f),
                        strokeWidth = 5f
                    )
                }

                // Outer house border
                drawLine(color = wallColor, start = Offset(0f, 0f), end = Offset(size.width, 0f), strokeWidth = 6f)
                drawLine(
                    color = wallColor,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 6f
                )
                drawLine(color = wallColor, start = Offset(0f, 0f), end = Offset(0f, size.height), strokeWidth = 6f)
                drawLine(
                    color = wallColor,
                    start = Offset(size.width, 0f),
                    end = Offset(size.width, size.height),
                    strokeWidth = 6f
                )
            }
    ) {
        val cellWidth = maxWidth / columnCount.toFloat()
        val cellHeight = maxHeight / rowCount.toFloat()
        val markerSize = 34.dp

        // Room labels
        if (floor.id == "ground") {
            RoomLabel(text = "Living", x = 8.dp, y = 6.dp)
            RoomLabel(text = "Kitchen", x = maxWidth * 0.60f, y = 6.dp)
            RoomLabel(text = "Dining", x = 8.dp, y = maxHeight * 0.60f)
            RoomLabel(text = "Entrance", x = maxWidth * 0.60f, y = maxHeight * 0.60f)
        } else {
            RoomLabel(text = "Master Bedroom", x = 8.dp, y = 6.dp)
            RoomLabel(text = "Bathroom", x = maxWidth * 0.66f, y = 6.dp)
            RoomLabel(text = "Bedroom 2", x = 8.dp, y = maxHeight * 0.54f)
            RoomLabel(text = "Balcony", x = maxWidth * 0.66f, y = maxHeight * 0.54f)
        }

        // Device markers
        devices.forEach { device ->
            // Protect the UI from invalid Firebase coordinates such as
            // row 20 in an 8-row grid.
            val safeRow = device.row.coerceIn(1, rowCount)
            val safeColumn = device.column.coerceIn(1, columnCount)

            val xPosition = (cellWidth * (safeColumn - 1).toFloat()) + (cellWidth - markerSize) / 2f
            val yPosition = (cellHeight * (safeRow - 1).toFloat()) + (cellHeight - markerSize) / 2f

            val markerColor = statusContainerColor(device.status)
            val markerAccent = statusAccentColor(device.status)

            Surface(
                modifier = Modifier
                    .offset(x = xPosition, y = yPosition)
                    .size(markerSize),
                shape = CircleShape,
                color = markerColor,
                border = BorderStroke(1.dp, markerAccent.copy(alpha = 0.6f)),
                shadowElevation = 3.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = deviceSymbol(device.type),
                        color = markerAccent,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun RoomLabel(text: String, x: androidx.compose.ui.unit.Dp, y: androidx.compose.ui.unit.Dp) {
    Text(
        text = text,
        fontSize = 9.sp,
        color = TextSecondary,
        modifier = Modifier.offset(x = x, y = y)
    )
}