package com.example.smarthomecontrol.ui.schedule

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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smarthomecontrol.data.model.HomeFloor
import com.example.smarthomecontrol.data.model.Schedule
import com.example.smarthomecontrol.data.model.SmartDevice


@Composable
fun ScheduleScreen(

    devices: List<SmartDevice>,

    floors: List<HomeFloor>,

    schedules: List<Schedule>,

    onSaveSchedule: (
        floor: HomeFloor,
        device: SmartDevice,
        onHour: Int,
        onMinute: Int,
        offHour: Int,
        offMinute: Int,
        enabled: Boolean
    ) -> Unit,

    onDeleteSchedule: (
        Schedule
    ) -> Unit,

    onToggleSchedule: (
        Schedule
    ) -> Unit,

    onBack: () -> Unit
) {

    var selectedFloor by remember {
        mutableStateOf(
            floors.firstOrNull()
        )
    }

    var selectedDevice by remember {
        mutableStateOf<SmartDevice?>(
            null
        )
    }

    var onHour by remember {
        mutableIntStateOf(18)
    }

    var onMinute by remember {
        mutableIntStateOf(0)
    }

    var offHour by remember {
        mutableIntStateOf(23)
    }

    var offMinute by remember {
        mutableIntStateOf(0)
    }

    var enabled by remember {
        mutableStateOf(true)
    }


    /*
     ==========================================================
     DEVICES FOR SELECTED FLOOR
     ==========================================================
     */

    val floorDevices =
        devices.filter {

            selectedFloor != null &&
                    it.floorId ==
                    selectedFloor!!.id
        }


    /*
     If the selected device does not
     belong to the selected floor,
     automatically select the first
     available device.
     */

    if (
        selectedDevice == null ||
        selectedDevice !in floorDevices
    ) {

        selectedDevice =
            floorDevices.firstOrNull()
    }


    LazyColumn(

        modifier =
            Modifier
                .fillMaxSize()
                .padding(
                    top = 32.dp,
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

                text =
                    "Daily Schedules",

                style =
                    MaterialTheme
                        .typography
                        .headlineMedium
            )

            Spacer(
                modifier =
                    Modifier.height(4.dp)
            )

            Text(
                text =
                    "Create actions that repeat every day."
            )

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            OutlinedButton(

                onClick =
                    onBack,

                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Text(
                    text =
                        "← Back to Dashboard"
                )
            }
        }


        /*
         ======================================================
         CREATE SCHEDULE
         ======================================================
         */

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
                            "Create Daily Schedule",

                        style =
                            MaterialTheme
                                .typography
                                .titleLarge
                    )


                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )


                    /*
                     FLOOR
                     */

                    Text(
                        text =
                            "Floor"
                    )

                    Spacer(
                        modifier =
                            Modifier.height(4.dp)
                    )

                    FloorSelector(

                        floors =
                            floors,

                        selectedFloor =
                            selectedFloor,

                        onFloorSelected = {

                            selectedFloor =
                                it

                            selectedDevice =
                                null
                        }
                    )


                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )


                    /*
                     DEVICE
                     */

                    Text(
                        text =
                            "Device"
                    )

                    Spacer(
                        modifier =
                            Modifier.height(4.dp)
                    )

                    DeviceSelector(

                        devices =
                            floorDevices,

                        selectedDevice =
                            selectedDevice,

                        onDeviceSelected = {

                            selectedDevice =
                                it
                        }
                    )


                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )


                    /*
                     ON TIME
                     */

                    Text(
                        text =
                            "ON Time",

                        style =
                            MaterialTheme
                                .typography
                                .titleMedium
                    )

                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )

                    Row(
                        modifier =
                            Modifier.fillMaxWidth()
                    ) {

                        NumberSelector(

                            label =
                                "Hour",

                            value =
                                onHour,

                            range =
                                0..23,

                            onValueChanged = {

                                onHour =
                                    it
                            },

                            modifier =
                                Modifier.weight(1f)
                        )


                        Spacer(
                            modifier =
                                Modifier.width(12.dp)
                        )


                        NumberSelector(

                            label =
                                "Minute",

                            value =
                                onMinute,

                            range =
                                0..59,

                            onValueChanged = {

                                onMinute =
                                    it
                            },

                            modifier =
                                Modifier.weight(1f)
                        )
                    }


                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )


                    /*
                     OFF TIME
                     */

                    Text(
                        text =
                            "OFF Time",

                        style =
                            MaterialTheme
                                .typography
                                .titleMedium
                    )

                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )

                    Row(
                        modifier =
                            Modifier.fillMaxWidth()
                    ) {

                        NumberSelector(

                            label =
                                "Hour",

                            value =
                                offHour,

                            range =
                                0..23,

                            onValueChanged = {

                                offHour =
                                    it
                            },

                            modifier =
                                Modifier.weight(1f)
                        )


                        Spacer(
                            modifier =
                                Modifier.width(12.dp)
                        )


                        NumberSelector(

                            label =
                                "Minute",

                            value =
                                offMinute,

                            range =
                                0..59,

                            onValueChanged = {

                                offMinute =
                                    it
                            },

                            modifier =
                                Modifier.weight(1f)
                        )
                    }


                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )


                    /*
                     REPEAT
                     */

                    Text(
                        text =
                            "Repeat: Every day"
                    )


                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )


                    /*
                     ENABLED
                     */

                    Row {

                        Checkbox(

                            checked =
                                enabled,

                            onCheckedChange = {

                                enabled =
                                    it
                            }
                        )

                        Text(

                            text =
                                "Schedule enabled",

                            modifier =
                                Modifier.padding(
                                    top = 12.dp
                                )
                        )
                    }


                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )


                    /*
                     SAVE
                     */

                    Button(

                        onClick = {

                            val floor =
                                selectedFloor

                            val device =
                                selectedDevice

                            if (
                                floor != null &&
                                device != null
                            ) {

                                onSaveSchedule(

                                    floor,

                                    device,

                                    onHour,

                                    onMinute,

                                    offHour,

                                    offMinute,

                                    enabled
                                )
                            }
                        },

                        enabled =
                            selectedFloor != null &&
                                    selectedDevice != null,

                        modifier =
                            Modifier.fillMaxWidth()
                    ) {

                        Text(
                            text =
                                "SAVE DAILY SCHEDULE"
                        )
                    }
                }
            }
        }


        /*
         ======================================================
         SAVED SCHEDULES
         ======================================================
         */

        item {

            Text(

                text =
                    "Saved Schedules",

                style =
                    MaterialTheme
                        .typography
                        .headlineSmall
            )

            Text(

                text =
                    "${schedules.size} schedule(s)"
            )
        }


        if (
            schedules.isEmpty()
        ) {

            item {

                Card(
                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Text(

                        text =
                            "No daily schedules have been created yet.",

                        modifier =
                            Modifier.padding(20.dp)
                    )
                }
            }
        }


        items(

            items =
                schedules,

            key = {
                it.id
            }

        ) { schedule ->

            ScheduleCard(

                schedule =
                    schedule,

                onDelete = {

                    onDeleteSchedule(
                        schedule
                    )
                },

                onToggle = {

                    onToggleSchedule(
                        schedule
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
 FLOOR SELECTOR
 ================================================================
 */

@Composable
private fun FloorSelector(

    floors: List<HomeFloor>,

    selectedFloor: HomeFloor?,

    onFloorSelected: (
        HomeFloor
    ) -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }


    Column {

        OutlinedButton(

            onClick = {

                expanded =
                    true
            },

            modifier =
                Modifier.fillMaxWidth()
        ) {

            Text(
                text =
                    selectedFloor?.name
                        ?: "Select floor"
            )
        }


        DropdownMenu(

            expanded =
                expanded,

            onDismissRequest = {

                expanded =
                    false
            }
        ) {

            floors.forEach { floor ->

                DropdownMenuItem(

                    text = {

                        Text(
                            text =
                                floor.name
                        )
                    },

                    onClick = {

                        onFloorSelected(
                            floor
                        )

                        expanded =
                            false
                    }
                )
            }
        }
    }
}


/*
 ================================================================
 DEVICE SELECTOR
 ================================================================
 */

@Composable
private fun DeviceSelector(

    devices: List<SmartDevice>,

    selectedDevice: SmartDevice?,

    onDeviceSelected: (
        SmartDevice
    ) -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }


    Column {

        OutlinedButton(

            onClick = {

                expanded =
                    true
            },

            enabled =
                devices.isNotEmpty(),

            modifier =
                Modifier.fillMaxWidth()
        ) {

            Text(

                text =
                    selectedDevice?.name
                        ?: if (
                            devices.isEmpty()
                        ) {

                            "No devices on this floor"

                        } else {

                            "Select device"
                        }
            )
        }


        DropdownMenu(

            expanded =
                expanded,

            onDismissRequest = {

                expanded =
                    false
            }
        ) {

            devices.forEach { device ->

                DropdownMenuItem(

                    text = {

                        Text(
                            text =
                                device.name
                        )
                    },

                    onClick = {

                        onDeviceSelected(
                            device
                        )

                        expanded =
                            false
                    }
                )
            }
        }
    }
}


/*
 ================================================================
 NUMBER SELECTOR
 ================================================================
 */

@Composable
private fun NumberSelector(

    label: String,

    value: Int,

    range: IntRange,

    onValueChanged: (
        Int
    ) -> Unit,

    modifier: Modifier
) {

    var expanded by remember {
        mutableStateOf(false)
    }


    Column(
        modifier =
            modifier
    ) {

        Text(
            text =
                label
        )

        Spacer(
            modifier =
                Modifier.height(4.dp)
        )

        OutlinedButton(

            onClick = {

                expanded =
                    true
            },

            modifier =
                Modifier.fillMaxWidth()
        ) {

            Text(

                text =
                    value
                        .toString()
                        .padStart(
                            2,
                            '0'
                        )
            )
        }


        DropdownMenu(

            expanded =
                expanded,

            onDismissRequest = {

                expanded =
                    false
            }
        ) {

            range.forEach { number ->

                DropdownMenuItem(

                    text = {

                        Text(

                            text =
                                number
                                    .toString()
                                    .padStart(
                                        2,
                                        '0'
                                    )
                        )
                    },

                    onClick = {

                        onValueChanged(
                            number
                        )

                        expanded =
                            false
                    }
                )
            }
        }
    }
}


/*
 ================================================================
 SCHEDULE CARD
 ================================================================
 */

@Composable
private fun ScheduleCard(

    schedule: Schedule,

    onDelete: () -> Unit,

    onToggle: () -> Unit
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
                    schedule.deviceName,

                style =
                    MaterialTheme
                        .typography
                        .titleLarge
            )


            Text(
                text =
                    schedule.floorName
            )


            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )


            Text(

                text =
                    "ON: " +
                            formatTime(
                                schedule.onHour,
                                schedule.onMinute
                            )
            )


            Text(

                text =
                    "OFF: " +
                            formatTime(
                                schedule.offHour,
                                schedule.offMinute
                            )
            )


            Text(
                text =
                    "Repeat: Every day"
            )


            Text(

                text =
                    if (
                        schedule.enabled
                    ) {

                        "Status: ENABLED"

                    } else {

                        "Status: DISABLED"
                    }
            )


            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )


            HorizontalDivider()


            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )


            Row {

                Button(
                    onClick =
                        onToggle
                ) {

                    Text(

                        text =
                            if (
                                schedule.enabled
                            ) {

                                "DISABLE"

                            } else {

                                "ENABLE"
                            }
                    )
                }


                Spacer(
                    modifier =
                        Modifier.width(8.dp)
                )


                OutlinedButton(
                    onClick =
                        onDelete
                ) {

                    Text(
                        text =
                            "DELETE"
                    )
                }
            }
        }
    }
}


/*
 ================================================================
 TIME FORMAT
 ================================================================
 */

private fun formatTime(

    hour: Int,

    minute: Int
): String {

    return hour
        .toString()
        .padStart(
            2,
            '0'
        ) +
            ":" +
            minute
                .toString()
                .padStart(
                    2,
                    '0'
                )
}