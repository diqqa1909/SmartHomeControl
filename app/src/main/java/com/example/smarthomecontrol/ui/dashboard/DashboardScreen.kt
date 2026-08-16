package com.example.smarthomecontrol.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
     FILTER DEVICES ACCORDING TO FLOOR
     ==========================================================
    */

    val filteredDevices =

        if (
            selectedFloorId == "all"
        ) {

            devices

        } else {

            devices.filter {
                    device ->

                device.floorId ==
                        selectedFloorId
            }
        }


    /*
     Find the complete HomeFloor object
     currently selected.
    */

    val selectedFloor =

        floors.find {
                floor ->

            floor.id ==
                    selectedFloorId
        }


    /*
     ==========================================================
     MAIN SCROLLING DASHBOARD
     ==========================================================
    */

    LazyColumn(

        modifier =
            Modifier
                .fillMaxSize()
                .padding(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {


        /*
         ======================================================
         TITLE
         ======================================================
        */

        item {

            Text(

                text =
                    "Smart Home Dashboard",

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

                text =
                    infoMessage,

                style =
                    MaterialTheme
                        .typography
                        .bodyMedium
            )


            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )
        }


        /*
         ======================================================
         HOME OVERVIEW
         ======================================================
        */

        item {

            DashboardSummaryCard(

                devices =
                    devices,

                floors =
                    floors
            )
        }


        /*
         ======================================================
         FLOOR SELECTOR
         ======================================================
        */

        item {

            FloorSelectionSection(

                floors =
                    floors,

                devices =
                    devices,

                selectedFloorId =
                    selectedFloorId,

                onFloorSelected =
                    onFloorSelected
            )
        }


        /*
         ======================================================
         FLOOR PLAN

         Show floor plan only when a specific
         floor is selected.

         "All Devices" does not have one combined
         floor map.
         ======================================================
        */

        if (
            selectedFloor != null
        ) {

            item {

                FloorPlanView(

                    floor =
                        selectedFloor,

                    devices =
                        filteredDevices
                )
            }
        }


        /*
         ======================================================
         SELECTED SECTION TITLE
         ======================================================
        */

        item {


            val sectionTitle =

                if (
                    selectedFloorId ==
                    "all"
                ) {

                    "All Devices"

                } else {

                    selectedFloor
                        ?.name
                        ?: "Selected Floor"
                }


            Text(

                text =
                    sectionTitle,

                style =
                    MaterialTheme
                        .typography
                        .headlineSmall
            )


            Spacer(
                modifier =
                    Modifier.height(2.dp)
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
         EMPTY FLOOR
         ======================================================
        */

        if (
            filteredDevices.isEmpty()
        ) {

            item {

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
                                "No devices are assigned to this floor."
                        )
                    }
                }
            }
        }


        /*
         ======================================================
         DEVICE CARDS
         ======================================================
        */

        items(

            items =
                filteredDevices,

            key = {
                    device ->

                device.id
            }

        ) { device ->


            DeviceCard(

                device =
                    device,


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


        /*
         Bottom spacing.
        */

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
 HOME OVERVIEW
 ================================================================
*/

@Composable
private fun DashboardSummaryCard(

    devices: List<SmartDevice>,

    floors: List<HomeFloor>
) {


    val errorCount =

        devices.count {
                device ->

            device.status ==
                    "ERROR"
        }


    val disconnectedCount =

        devices.count {
                device ->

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
 FLOOR SELECTOR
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
             =====================================================
             ALL DEVICES
             =====================================================
            */

            if (
                selectedFloorId ==
                "all"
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
             =====================================================
             INDIVIDUAL FLOORS
             =====================================================
            */

            floors.forEach {
                    floor ->


                val deviceCount =

                    devices.count {
                            device ->

                        device.floorId ==
                                floor.id
                    }


                /*
                 Selected floor uses filled Button.
                 Other floors use OutlinedButton.
                */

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
             DEVICE NAME
            */

            Text(

                text =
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


            /*
             DEVICE INFORMATION
            */

            Text(
                text =
                    "Type: ${device.type}"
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
                    "Grid Position: Row ${device.row}, " +
                            "Column ${device.column}"
            )


            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )


            /*
             STATUS
            */

            Text(

                text =
                    "Status: ${device.status}",

                style =
                    MaterialTheme
                        .typography
                        .titleMedium
            )


            /*
             =====================================================
             MULTI-SWITCH
             =====================================================
            */

            if (
                device.type ==
                "MULTI_SWITCH"
            ) {


                Spacer(
                    modifier =
                        Modifier.height(16.dp)
                )


                HorizontalDivider()


                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )


                Text(

                    text =
                        "Individual Switches",

                    style =
                        MaterialTheme
                            .typography
                            .titleMedium
                )


                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )


                val switches =

                    device
                        .switches
                        .toSortedMap()


                switches.forEach {
                        (
                            switchId,
                            switchChannel
                        ) ->


                    SwitchControlSection(

                        name =
                            switchChannel.name,

                        status =
                            switchChannel.status,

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
                            Modifier.height(12.dp)
                    )
                }


            } else {


                /*
                 =================================================
                 IRON
                 =================================================
                */

                if (
                    device.type ==
                    "IRON"
                ) {


                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )


                    val minutes =

                        device
                            .maxOnDurationSeconds /
                                60


                    Text(

                        text =
                            "Maximum ON Duration: " +
                                    "$minutes minutes"
                    )


                    if (
                        device.status ==
                        "ON" &&

                        device.turnedOnAt >
                        0
                    ) {

                        Spacer(
                            modifier =
                                Modifier.height(4.dp)
                        )


                        Text(
                            text =
                                "Safety timer is active."
                        )
                    }
                }


                /*
                 =================================================
                 CAMERA
                 =================================================
                */

                if (
                    device.type ==
                    "CAMERA"
                ) {


                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )


                    Text(
                        text =
                            "Mock Camera Source:"
                    )


                    Text(

                        text =

                            if (
                                device
                                    .mockImageUrl
                                    .isBlank()
                            ) {

                                "No mock source"

                            } else {

                                device.mockImageUrl
                            },

                        style =
                            MaterialTheme
                                .typography
                                .bodySmall
                    )
                }


                Spacer(
                    modifier =
                        Modifier.height(16.dp)
                )


                /*
                 DEVICE CONTROL
                */

                DevicePowerButton(

                    status =
                        device.status,

                    onToggle =
                        onDeviceToggle
                )
            }
        }
    }
}


/*
 ================================================================
 DEVICE ON/OFF BUTTON
 ================================================================
*/

@Composable
private fun DevicePowerButton(

    status: String,

    onToggle: () -> Unit
) {


    val enabled =

        status ==
                "ON" ||

                status ==
                "OFF"


    val buttonText =

        if (
            status ==
            "ON"
        ) {

            "TURN OFF"

        } else {

            "TURN ON"
        }


    Button(

        onClick =
            onToggle,

        enabled =
            enabled,

        modifier =
            Modifier.fillMaxWidth()
    ) {

        Text(
            text =
                buttonText
        )
    }


    /*
     ERROR
    */

    if (
        status ==
        "ERROR"
    ) {

        Spacer(
            modifier =
                Modifier.height(8.dp)
        )


        Text(

            text =
                "Controls disabled because this device is in ERROR state."
        )
    }


    /*
     DISCONNECTED
    */

    if (
        status ==
        "DISCONNECTED"
    ) {

        Spacer(
            modifier =
                Modifier.height(8.dp)
        )


        Text(

            text =
                "Controls disabled because this device is disconnected."
        )
    }
}


/*
 ================================================================
 MULTI-SWITCH CHANNEL
 ================================================================
*/

@Composable
private fun SwitchControlSection(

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
                Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
        ) {


            Text(

                text =
                    name,

                style =
                    MaterialTheme
                        .typography
                        .bodyLarge
            )


            Spacer(
                modifier =
                    Modifier.height(4.dp)
            )


            Text(

                text =
                    "Status: $status",

                style =
                    MaterialTheme
                        .typography
                        .bodySmall
            )


            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )


            Button(

                onClick =
                    onToggle,

                enabled =
                    enabled,

                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Text(

                    text =

                        if (
                            status ==
                            "ON"
                        ) {

                            "TURN OFF"

                        } else {

                            "TURN ON"
                        }
                )
            }
        }
    }
}