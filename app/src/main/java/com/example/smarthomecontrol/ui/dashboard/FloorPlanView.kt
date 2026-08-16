package com.example.smarthomecontrol.ui.dashboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smarthomecontrol.data.model.HomeFloor
import com.example.smarthomecontrol.data.model.SmartDevice


@Composable
fun FloorPlanView(
    floor: HomeFloor,
    devices: List<SmartDevice>
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            /*
             =====================================================
             FLOOR PLAN TITLE
             =====================================================
            */

            Text(
                text = "${floor.name} Plan",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text =
                    "${floor.rows} × ${floor.columns} device grid",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text =
                    "Devices are positioned using their Firebase row and column values.",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )


            /*
             =====================================================
             ACTUAL FLOOR GRID
             =====================================================
            */

            FloorGrid(
                floor = floor,
                devices = devices
            )


            Spacer(
                modifier = Modifier.height(16.dp)
            )

            HorizontalDivider()

            Spacer(
                modifier = Modifier.height(12.dp)
            )


            /*
             =====================================================
             SYMBOL LEGEND
             =====================================================
            */

            Text(
                text = "Map Symbols",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "L = Light"
            )

            Text(
                text = "O = Electrical Outlet"
            )

            Text(
                text = "I = Safety-Critical Iron"
            )

            Text(
                text = "C = Security Camera"
            )

            Text(
                text = "M = Multi-Switch Unit"
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )


            /*
             =====================================================
             DEVICE LOCATIONS
             =====================================================
            */

            Text(
                text = "Devices on this floor",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )


            if (devices.isEmpty()) {

                Text(
                    text = "No devices assigned to this floor."
                )

            } else {

                devices.forEach { device ->

                    Text(
                        text =
                            "${deviceSymbol(device)}  " +
                                    "${device.name} — " +
                                    "Row ${device.row}, " +
                                    "Column ${device.column} — " +
                                    "${device.status}"
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )
                }
            }
        }
    }
}


/*
 ================================================================
 FLOOR GRID
 ================================================================
*/

@Composable
private fun FloorGrid(
    floor: HomeFloor,
    devices: List<SmartDevice>
) {

    /*
     Avoid division by zero if bad data
     somehow reaches Firebase.
    */

    val rowCount =
        if (floor.rows > 0) {
            floor.rows
        } else {
            8
        }


    val columnCount =
        if (floor.columns > 0) {
            floor.columns
        } else {
            8
        }


    /*
     Colors come from the currently
     selected Material theme.
    */

    val backgroundColor =
        MaterialTheme.colorScheme.surface


    val gridColor =
        MaterialTheme.colorScheme.outlineVariant


    val wallColor =
        MaterialTheme.colorScheme.outline


    BoxWithConstraints(

        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .drawBehind {

                /*
                 ----------------------------------------------
                 FLOOR BACKGROUND
                 ----------------------------------------------
                */

                drawRect(
                    color = backgroundColor
                )


                /*
                 ----------------------------------------------
                 GRID CELL SIZE IN PIXELS
                 ----------------------------------------------
                */

                val cellWidth =
                    size.width /
                            columnCount.toFloat()


                val cellHeight =
                    size.height /
                            rowCount.toFloat()


                /*
                 ----------------------------------------------
                 VERTICAL GRID LINES
                 ----------------------------------------------
                */

                for (
                column in 0..columnCount
                ) {

                    val x =
                        column *
                                cellWidth


                    drawLine(
                        color = gridColor,

                        start = Offset(
                            x = x,
                            y = 0f
                        ),

                        end = Offset(
                            x = x,
                            y = size.height
                        ),

                        strokeWidth = 1.5f
                    )
                }


                /*
                 ----------------------------------------------
                 HORIZONTAL GRID LINES
                 ----------------------------------------------
                */

                for (
                row in 0..rowCount
                ) {

                    val y =
                        row *
                                cellHeight


                    drawLine(
                        color = gridColor,

                        start = Offset(
                            x = 0f,
                            y = y
                        ),

                        end = Offset(
                            x = size.width,
                            y = y
                        ),

                        strokeWidth = 1.5f
                    )
                }


                /*
                 ----------------------------------------------
                 SIMPLE FLOOR-PLAN WALLS

                 These thicker lines make the grid look
                 more like an abstract house layout.
                 ----------------------------------------------
                */

                if (
                    floor.id == "ground"
                ) {

                    /*
                     Ground Floor vertical wall
                    */

                    drawLine(
                        color = wallColor,

                        start = Offset(
                            x = size.width * 0.55f,
                            y = 0f
                        ),

                        end = Offset(
                            x = size.width * 0.55f,
                            y = size.height
                        ),

                        strokeWidth = 5f
                    )


                    /*
                     Ground Floor horizontal wall
                    */

                    drawLine(
                        color = wallColor,

                        start = Offset(
                            x = 0f,
                            y = size.height * 0.55f
                        ),

                        end = Offset(
                            x = size.width,
                            y = size.height * 0.55f
                        ),

                        strokeWidth = 5f
                    )

                } else {

                    /*
                     First Floor vertical wall
                    */

                    drawLine(
                        color = wallColor,

                        start = Offset(
                            x = size.width * 0.62f,
                            y = 0f
                        ),

                        end = Offset(
                            x = size.width * 0.62f,
                            y = size.height
                        ),

                        strokeWidth = 5f
                    )


                    /*
                     First Floor horizontal wall
                    */

                    drawLine(
                        color = wallColor,

                        start = Offset(
                            x = 0f,
                            y = size.height * 0.48f
                        ),

                        end = Offset(
                            x = size.width,
                            y = size.height * 0.48f
                        ),

                        strokeWidth = 5f
                    )
                }


                /*
                 ----------------------------------------------
                 OUTER HOUSE BORDER
                 ----------------------------------------------
                */

                drawLine(
                    color = wallColor,

                    start = Offset(
                        0f,
                        0f
                    ),

                    end = Offset(
                        size.width,
                        0f
                    ),

                    strokeWidth = 6f
                )


                drawLine(
                    color = wallColor,

                    start = Offset(
                        0f,
                        size.height
                    ),

                    end = Offset(
                        size.width,
                        size.height
                    ),

                    strokeWidth = 6f
                )


                drawLine(
                    color = wallColor,

                    start = Offset(
                        0f,
                        0f
                    ),

                    end = Offset(
                        0f,
                        size.height
                    ),

                    strokeWidth = 6f
                )


                drawLine(
                    color = wallColor,

                    start = Offset(
                        size.width,
                        0f
                    ),

                    end = Offset(
                        size.width,
                        size.height
                    ),

                    strokeWidth = 6f
                )
            }
    ) {


        /*
         =========================================================
         AVAILABLE CELL SIZE IN DP
         =========================================================
        */

        val cellWidth =
            maxWidth /
                    columnCount.toFloat()


        val cellHeight =
            maxHeight /
                    rowCount.toFloat()


        /*
         Device marker size.
        */

        val markerSize =
            34.dp


        /*
         =========================================================
         ROOM LABELS
         =========================================================
        */

        if (
            floor.id == "ground"
        ) {

            Text(
                text = "Living",
                fontSize = 9.sp,
                modifier = Modifier.offset(
                    x = 8.dp,
                    y = 6.dp
                )
            )


            Text(
                text = "Kitchen",
                fontSize = 9.sp,
                modifier = Modifier.offset(
                    x = maxWidth * 0.60f,
                    y = 6.dp
                )
            )


            Text(
                text = "Dining",
                fontSize = 9.sp,
                modifier = Modifier.offset(
                    x = 8.dp,
                    y = maxHeight * 0.60f
                )
            )


            Text(
                text = "Entrance",
                fontSize = 9.sp,
                modifier = Modifier.offset(
                    x = maxWidth * 0.60f,
                    y = maxHeight * 0.60f
                )
            )

        } else {

            Text(
                text = "Master Bedroom",
                fontSize = 9.sp,
                modifier = Modifier.offset(
                    x = 8.dp,
                    y = 6.dp
                )
            )


            Text(
                text = "Bathroom",
                fontSize = 9.sp,
                modifier = Modifier.offset(
                    x = maxWidth * 0.66f,
                    y = 6.dp
                )
            )


            Text(
                text = "Bedroom 2",
                fontSize = 9.sp,
                modifier = Modifier.offset(
                    x = 8.dp,
                    y = maxHeight * 0.54f
                )
            )


            Text(
                text = "Balcony",
                fontSize = 9.sp,
                modifier = Modifier.offset(
                    x = maxWidth * 0.66f,
                    y = maxHeight * 0.54f
                )
            )
        }


        /*
         =========================================================
         DEVICE MARKERS
         =========================================================
        */

        devices.forEach { device ->


            /*
             Protect the UI from invalid Firebase
             coordinates such as row 20 in an 8-row grid.
            */

            val safeRow =
                device.row.coerceIn(
                    minimumValue = 1,
                    maximumValue = rowCount
                )


            val safeColumn =
                device.column.coerceIn(
                    minimumValue = 1,
                    maximumValue = columnCount
                )


            /*
             Convert grid row/column into
             actual screen X/Y coordinates.
            */

            val xPosition =

                (
                        cellWidth *
                                (safeColumn - 1).toFloat()
                        ) +

                        (
                                cellWidth -
                                        markerSize
                                ) / 2f


            val yPosition =

                (
                        cellHeight *
                                (safeRow - 1).toFloat()
                        ) +

                        (
                                cellHeight -
                                        markerSize
                                ) / 2f


            /*
             Choose marker appearance according
             to the device's current status.
            */

            val markerColor =

                when (
                    device.status
                ) {

                    "ON" ->
                        MaterialTheme
                            .colorScheme
                            .primaryContainer


                    "ERROR" ->
                        MaterialTheme
                            .colorScheme
                            .errorContainer


                    "DISCONNECTED" ->
                        MaterialTheme
                            .colorScheme
                            .inverseSurface


                    else ->
                        MaterialTheme
                            .colorScheme
                            .surfaceVariant
                }


            val markerTextColor =

                when (
                    device.status
                ) {

                    "DISCONNECTED" ->
                        MaterialTheme
                            .colorScheme
                            .inverseOnSurface


                    "ERROR" ->
                        MaterialTheme
                            .colorScheme
                            .onErrorContainer


                    "ON" ->
                        MaterialTheme
                            .colorScheme
                            .onPrimaryContainer


                    else ->
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                }


            /*
             Draw the device marker.
            */

            Surface(

                modifier = Modifier
                    .offset(
                        x = xPosition,
                        y = yPosition
                    )
                    .size(
                        markerSize
                    ),

                shape =
                    CircleShape,

                color =
                    markerColor,

                shadowElevation =
                    3.dp
            ) {

                Box(

                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(

                        text =
                            deviceSymbol(
                                device
                            ),

                        color =
                            markerTextColor,

                        style =
                            MaterialTheme
                                .typography
                                .labelMedium
                    )
                }
            }
        }
    }
}


/*
 ================================================================
 DEVICE TYPE → MAP SYMBOL
 ================================================================
*/

private fun deviceSymbol(
    device: SmartDevice
): String {

    return when (
        device.type
    ) {

        "LIGHT" ->
            "L"

        "OUTLET" ->
            "O"

        "IRON" ->
            "I"

        "CAMERA" ->
            "C"

        "MULTI_SWITCH" ->
            "M"

        else ->
            "D"
    }
}