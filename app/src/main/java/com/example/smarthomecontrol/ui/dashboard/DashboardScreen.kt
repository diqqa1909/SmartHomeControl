package com.example.smarthomecontrol.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smarthomecontrol.data.model.HomeFloor
import com.example.smarthomecontrol.data.model.SmartDevice


@Composable
fun DashboardScreen(
    devices: List<SmartDevice>,
    floors: List<HomeFloor>,
    selectedFloorId: String,
    infoMessage: String,
    onFloorSelected: (String) -> Unit,
    onDeviceToggle: (SmartDevice) -> Unit,
    onSwitchToggle: (
        device: SmartDevice,
        switchId: String
    ) -> Unit
) {

    /*
     ==========================================================
     FILTER DEVICES BY FLOOR
     ==========================================================
     */

    val filteredDevices =

        if (selectedFloorId == "all") {

            devices

        } else {

            devices.filter { device ->

                device.floorId == selectedFloorId
            }
        }


    /*
     Find selected floor.
     */

    val selectedFloor =

        floors.find { floor ->

            floor.id == selectedFloorId
        }


    /*
     ==========================================================
     MAIN DASHBOARD
     ==========================================================
     */

    LazyColumn(

        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = 54.dp,
                start = 16.dp,
                end = 16.dp,
                bottom = 16.dp
            ),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        /*
         ======================================================
         HEADER
         ======================================================
         */

        item {

            Text(
                text = "Smart Home Dashboard",
                style =
                    MaterialTheme
                        .typography
                        .headlineMedium
            )

            Spacer(
                modifier =
                    Modifier.height(6.dp)
            )

            Text(
                text = infoMessage,
                style =
                    MaterialTheme
                        .typography
                        .bodyMedium
            )
        }


        /*
         ======================================================
         HOME SUMMARY
         ======================================================
         */

        item {

            DashboardSummaryCard(
                devices = devices,
                floors = floors
            )
        }


        /*
         ======================================================
         FLOOR SELECTION
         ======================================================
         */

        item {

            FloorSelectionSection(

                floors = floors,

                devices = devices,

                selectedFloorId =
                    selectedFloorId,

                onFloorSelected =
                    onFloorSelected
            )
        }


        /*
         ======================================================
         FLOOR PLAN
         ======================================================
         */

        if (selectedFloor != null) {

            item {

                FloorPlanView(

                    floor = selectedFloor,

                    devices =
                        filteredDevices
                )
            }
        }


        /*
         ======================================================
         DEVICE SECTION TITLE
         ======================================================
         */

        item {

            Text(

                text =

                    if (
                        selectedFloorId == "all"
                    ) {

                        "All Devices"

                    } else {

                        selectedFloor?.name
                            ?: "Selected Floor"
                    },

                style =
                    MaterialTheme
                        .typography
                        .headlineSmall
            )

            Text(

                text =
                    "${filteredDevices.size} device(s)",

                style =
                    MaterialTheme
                        .typography
                        .bodyMedium
            )
        }


        /*
         ======================================================
         EMPTY STATE
         ======================================================
         */

        if (filteredDevices.isEmpty()) {

            item {

                Card(
                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Text(

                        text =
                            "No devices are assigned to this floor.",

                        modifier =
                            Modifier.padding(20.dp)
                    )
                }
            }
        }


        /*
         ======================================================
         DEVICE CARDS
         ======================================================
         */

        items(

            items = filteredDevices,

            key = { device ->

                device.id
            }

        ) { device ->

            DeviceCard(

                device = device,

                onDeviceToggle = {

                    onDeviceToggle(
                        device
                    )
                },

                onSwitchToggle = {

                        switchId ->

                    onSwitchToggle(
                        device,
                        switchId
                    )
                }
            )
        }


        item {

            Spacer(
                modifier =
                    Modifier.height(40.dp)
            )
        }
    }
}


/*
 ================================================================
 SUMMARY CARD
 ================================================================
 */

@Composable
private fun DashboardSummaryCard(

    devices: List<SmartDevice>,

    floors: List<HomeFloor>
) {

    val errorCount =

        devices.count { device ->

            device.status == "ERROR"
        }


    val disconnectedCount =

        devices.count { device ->

            device.status ==
                    "DISCONNECTED"
        }


    val availableCount =

        devices.size -
                errorCount -
                disconnectedCount


    Card(
        modifier =
            Modifier.fillMaxWidth()
    ) {

        Column(
            modifier =
                Modifier.padding(20.dp)
        ) {

            Text(

                text =
                    "Home Overview",

                style =
                    MaterialTheme
                        .typography
                        .titleLarge
            )

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )

            Text(
                text =
                    "Floors: ${floors.size}"
            )

            Text(
                text =
                    "Total Devices: ${devices.size}"
            )

            Text(
                text =
                    "Available Devices: $availableCount"
            )

            Text(
                text =
                    "Errors: $errorCount"
            )

            Text(
                text =
                    "Disconnected: $disconnectedCount"
            )
        }
    }
}


/*
 ================================================================
 FLOOR SELECTION
 ================================================================
 */

@Composable
private fun FloorSelectionSection(

    floors: List<HomeFloor>,

    devices: List<SmartDevice>,

    selectedFloorId: String,

    onFloorSelected: (String) -> Unit
) {

    Card(
        modifier =
            Modifier.fillMaxWidth()
    ) {

        Column(
            modifier =
                Modifier.padding(20.dp)
        ) {

            Text(

                text =
                    "Floors",

                style =
                    MaterialTheme
                        .typography
                        .titleLarge
            )

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )


            /*
             ALL DEVICES
             */

            if (
                selectedFloorId == "all"
            ) {

                Button(

                    onClick = {

                        onFloorSelected(
                            "all"
                        )
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Text(
                        text =
                            "All Devices (${devices.size})"
                    )
                }

            } else {

                OutlinedButton(

                    onClick = {

                        onFloorSelected(
                            "all"
                        )
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Text(
                        text =
                            "All Devices (${devices.size})"
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )


            /*
             INDIVIDUAL FLOORS
             */

            floors.forEach { floor ->

                val deviceCount =

                    devices.count { device ->

                        device.floorId ==
                                floor.id
                    }


                if (
                    selectedFloorId ==
                    floor.id
                ) {

                    Button(

                        onClick = {

                            onFloorSelected(
                                floor.id
                            )
                        },

                        modifier =
                            Modifier.fillMaxWidth()
                    ) {

                        Text(

                            text =
                                "${floor.name} ($deviceCount)"
                        )
                    }

                } else {

                    OutlinedButton(

                        onClick = {

                            onFloorSelected(
                                floor.id
                            )
                        },

                        modifier =
                            Modifier.fillMaxWidth()
                    ) {

                        Text(

                            text =
                                "${floor.name} ($deviceCount)"
                        )
                    }
                }


                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )

                Text(

                    text =
                        "Level ${floor.level} • " +
                                "${floor.rows} × " +
                                "${floor.columns} grid",

                    style =
                        MaterialTheme
                            .typography
                            .bodySmall
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )
            }
        }
    }
}


/*
 ================================================================
 DEVICE CARD
 ================================================================
 */

@Composable
private fun DeviceCard(

    device: SmartDevice,

    onDeviceToggle: () -> Unit,

    onSwitchToggle: (String) -> Unit
) {

    Card(
        modifier =
            Modifier.fillMaxWidth()
    ) {

        Column(
            modifier =
                Modifier.padding(20.dp)
        ) {


            /*
             ====================================================
             DEVICE HEADER
             ====================================================
             */

            Text(

                text =
                    deviceIcon(device) +
                            "  " +
                            device.name,

                style =
                    MaterialTheme
                        .typography
                        .titleLarge
            )


            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )


            Text(

                text =
                    "Device type: ${device.type}"
            )


            Text(

                text =
                    "Room: ${device.room}"
            )


            Text(

                text =
                    "Floor: ${device.floorId}"
            )


            Text(

                text =
                    "Position: Row ${device.row}, " +
                            "Column ${device.column}"
            )


            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )


            /*
             ====================================================
             STATUS DISPLAY
             ====================================================
             */

            StatusBadge(
                status =
                    device.status
            )


            /*
             ====================================================
             DEVICE-SPECIFIC INTERFACE
             ====================================================
             */

            Spacer(
                modifier =
                    Modifier.height(16.dp)
            )


            when (
                device.type.uppercase()
            ) {

                "LIGHT" -> {

                    LightInterface(

                        device =
                            device,

                        onToggle =
                            onDeviceToggle
                    )
                }


                "OUTLET" -> {

                    OutletInterface(

                        device =
                            device,

                        onToggle =
                            onDeviceToggle
                    )
                }


                "IRON" -> {

                    IronInterface(

                        device =
                            device,

                        onToggle =
                            onDeviceToggle
                    )
                }


                "CAMERA" -> {

                    CameraInterface(

                        device =
                            device
                    )
                }


                "MULTI_SWITCH" -> {

                    MultiSwitchInterface(

                        device =
                            device,

                        onSwitchToggle =
                            onSwitchToggle
                    )
                }


                else -> {

                    GenericDeviceInterface(

                        device =
                            device,

                        onToggle =
                            onDeviceToggle
                    )
                }
            }
        }
    }
}


/*
 ================================================================
 STATUS BADGE
 ================================================================
 */

@Composable
private fun StatusBadge(

    status: String
) {

    val text =

        when (
            status.uppercase()
        ) {

            "ON" ->
                "● ON"

            "OFF" ->
                "● OFF"

            "ERROR" ->
                "⚠ ERROR"

            "DISCONNECTED" ->
                "○ DISCONNECTED"

            else ->
                "● $status"
        }


    Surface(

        modifier =
            Modifier.fillMaxWidth(),

        tonalElevation =
            2.dp
    ) {

        Text(

            text =
                text,

            modifier =
                Modifier.padding(12.dp),

            style =
                MaterialTheme
                    .typography
                    .titleMedium
        )
    }
}


/*
 ================================================================
 LIGHT INTERFACE
 ================================================================
 */

@Composable
private fun LightInterface(

    device: SmartDevice,

    onToggle: () -> Unit
) {

    Column {

        Text(

            text =
                "Lighting Control",

            style =
                MaterialTheme
                    .typography
                    .titleMedium
        )

        Spacer(
            modifier =
                Modifier.height(6.dp)
        )

        Text(

            text =
                "Control the room light remotely."
        )

        Spacer(
            modifier =
                Modifier.height(12.dp)
        )

        PowerButton(

            status =
                device.status,

            onToggle =
                onToggle
        )
    }
}


/*
 ================================================================
 OUTLET INTERFACE
 ================================================================
 */

@Composable
private fun OutletInterface(

    device: SmartDevice,

    onToggle: () -> Unit
) {

    Column {

        Text(

            text =
                "Electrical Outlet Control",

            style =
                MaterialTheme
                    .typography
                    .titleMedium
        )

        Spacer(
            modifier =
                Modifier.height(6.dp)
        )

        Text(

            text =
                "Switch the connected outlet remotely."
        )

        Spacer(
            modifier =
                Modifier.height(12.dp)
        )

        PowerButton(

            status =
                device.status,

            onToggle =
                onToggle
        )
    }
}


/*
 ================================================================
 IRON INTERFACE
 ================================================================
 */

@Composable
private fun IronInterface(

    device: SmartDevice,

    onToggle: () -> Unit
) {

    Column {

        Text(

            text =
                "Safety-Critical Iron",

            style =
                MaterialTheme
                    .typography
                    .titleMedium
        )

        Spacer(
            modifier =
                Modifier.height(8.dp)
        )


        /*
         Safety information
         */

        val durationMinutes =

            device.maxOnDurationSeconds / 60L


        Text(

            text =
                "Maximum continuous ON duration: " +
                        "$durationMinutes minute(s)"
        )


        Spacer(
            modifier =
                Modifier.height(4.dp)
        )


        if (
            device.turnedOnAt > 0L
        ) {

            Text(

                text =
                    "A safety timer timestamp is currently recorded."
            )

        } else {

            Text(

                text =
                    "No active safety timer."
            )
        }


        Spacer(
            modifier =
                Modifier.height(12.dp)
        )


        PowerButton(

            status =
                device.status,

            onToggle =
                onToggle
        )


        Spacer(
            modifier =
                Modifier.height(8.dp)
        )


        Text(

            text =
                "Safety shutdown should be enforced by the backend."
        )
    }
}


/*
 ================================================================
 CAMERA INTERFACE
 ================================================================
 */

@Composable
private fun CameraInterface(

    device: SmartDevice
) {

    Column {

        Text(

            text =
                "Security Camera",

            style =
                MaterialTheme
                    .typography
                    .titleMedium
        )

        Spacer(
            modifier =
                Modifier.height(8.dp)
        )


        Text(

            text =
                "Camera status: ${device.status}"
        )


        Spacer(
            modifier =
                Modifier.height(8.dp)
        )


        Text(

            text =
                "Mock camera source:"
        )


        Spacer(
            modifier =
                Modifier.height(4.dp)
        )


        if (
            device.mockImageUrl.isBlank()
        ) {

            Text(

                text =
                    "No mock image source configured."
            )

        } else {

            Card(
                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Text(

                    text =
                        device.mockImageUrl,

                    modifier =
                        Modifier.padding(16.dp)
                )
            }
        }


        Spacer(
            modifier =
                Modifier.height(8.dp)
        )


        Text(

            text =
                "Camera display is simulated for this project."
        )
    }
}


/*
 ================================================================
 MULTI-SWITCH INTERFACE
 ================================================================
 */

@Composable
private fun MultiSwitchInterface(

    device: SmartDevice,

    onSwitchToggle: (String) -> Unit
) {

    Column {

        Text(

            text =
                "Multi-Switch Control",

            style =
                MaterialTheme
                    .typography
                    .titleMedium
        )

        Spacer(
            modifier =
                Modifier.height(8.dp)
        )


        Text(

            text =
                "Control each switch channel independently."
        )

        Spacer(
            modifier =
                Modifier.height(12.dp)
        )


        if (
            device.switches.isEmpty()
        ) {

            Text(

                text =
                    "No switch channels configured."
            )

        } else {

            device.switches
                .toSortedMap()
                .forEach { (switchId, channel) ->

                    SwitchChannelControl(

                        switchId =
                            switchId,

                        name =
                            channel.name,

                        status =
                            channel.status,

                        enabled =
                            device.status !=
                                    "ERROR" &&

                                    device.status !=
                                    "DISCONNECTED",

                        onToggle = {

                            onSwitchToggle(
                                switchId
                            )
                        }
                    )


                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )
                }
        }
    }
}


/*
 ================================================================
 INDIVIDUAL SWITCH CHANNEL
 ================================================================
 */

@Composable
private fun SwitchChannelControl(

    switchId: String,

    name: String,

    status: String,

    enabled: Boolean,

    onToggle: () -> Unit
) {

    Card(
        modifier =
            Modifier.fillMaxWidth()
    ) {

        Column(

            modifier =
                Modifier.padding(12.dp)
        ) {

            Row {

                Column(
                    modifier =
                        Modifier.weight(1f)
                ) {

                    Text(

                        text =
                            name,

                        style =
                            MaterialTheme
                                .typography
                                .bodyLarge
                    )

                    Text(

                        text =
                            "ID: $switchId",

                        style =
                            MaterialTheme
                                .typography
                                .bodySmall
                    )

                    Text(

                        text =
                            "Status: $status"
                    )
                }


                Spacer(
                    modifier =
                        Modifier.width(8.dp)
                )


                Button(

                    onClick =
                        onToggle,

                    enabled =
                        enabled
                ) {

                    Text(

                        text =

                            if (
                                status ==
                                "ON"
                            ) {

                                "OFF"

                            } else {

                                "ON"
                            }
                    )
                }
            }
        }
    }
}


/*
 ================================================================
 GENERIC DEVICE INTERFACE
 ================================================================
 */

@Composable
private fun GenericDeviceInterface(

    device: SmartDevice,

    onToggle: () -> Unit
) {

    Text(

        text =
            "Device Control",

        style =
            MaterialTheme
                .typography
                .titleMedium
    )

    Spacer(
        modifier =
            Modifier.height(8.dp)
    )

    PowerButton(

        status =
            device.status,

        onToggle =
            onToggle
    )
}


/*
 ================================================================
 COMMON POWER BUTTON
 ================================================================
 */

@Composable
private fun PowerButton(

    status: String,

    onToggle: () -> Unit
) {

    val normalizedStatus =
        status.uppercase()


    val canControl =

        normalizedStatus == "ON" ||
                normalizedStatus == "OFF"


    val buttonText =

        when (
            normalizedStatus
        ) {

            "ON" ->
                "TURN OFF"

            "OFF" ->
                "TURN ON"

            "ERROR" ->
                "CONTROL DISABLED"

            "DISCONNECTED" ->
                "DISCONNECTED"

            else ->
                "CONTROL UNAVAILABLE"
        }


    Button(

        onClick =
            onToggle,

        enabled =
            canControl,

        modifier =
            Modifier.fillMaxWidth()
    ) {

        Text(
            text =
                buttonText
        )
    }


    if (
        normalizedStatus ==
        "ERROR"
    ) {

        Spacer(
            modifier =
                Modifier.height(6.dp)
        )

        Text(

            text =
                "Control is disabled because the device is in ERROR state."
        )
    }


    if (
        normalizedStatus ==
        "DISCONNECTED"
    ) {

        Spacer(
            modifier =
                Modifier.height(6.dp)
        )

        Text(

            text =
                "Control is disabled because the device is disconnected."
        )
    }
}


/*
 ================================================================
 DEVICE ICON
 ================================================================
 */

private fun deviceIcon(
    device: SmartDevice
): String {

    return when (
        device.type.uppercase()
    ) {

        "LIGHT" ->
            "💡"

        "OUTLET" ->
            "🔌"

        "IRON" ->
            "⚠"

        "CAMERA" ->
            "📷"

        "MULTI_SWITCH" ->
            "🎛"

        else ->
            "●"
    }
}