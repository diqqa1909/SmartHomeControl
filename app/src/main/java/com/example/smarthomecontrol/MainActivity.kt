package com.example.smarthomecontrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smarthomecontrol.data.model.HomeFloor
import com.example.smarthomecontrol.data.model.Schedule
import com.example.smarthomecontrol.data.model.SmartDevice
import com.example.smarthomecontrol.data.model.SwitchChannel
import com.example.smarthomecontrol.ui.dashboard.DashboardScreen
import com.example.smarthomecontrol.ui.schedule.ScheduleScreen
import com.example.smarthomecontrol.ui.theme.SmartHomeControlTheme
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database


class MainActivity : ComponentActivity() {

    private val databaseUrl =
        "https://smarthomecontroller-8f61c-default-rtdb.asia-southeast1.firebasedatabase.app/"

    private lateinit var devicesRef: DatabaseReference

    private lateinit var floorsRef: DatabaseReference

    private lateinit var schedulesRef: DatabaseReference

    private lateinit var devicesListener: ValueEventListener

    private lateinit var floorsListener: ValueEventListener

    private lateinit var schedulesListener: ValueEventListener

    private var devices by mutableStateOf(
        emptyList<SmartDevice>()
    )

    private var floors by mutableStateOf(
        emptyList<HomeFloor>()
    )

    private var schedules by mutableStateOf(
        emptyList<Schedule>()
    )

    private var selectedFloorId by mutableStateOf(
        "all"
    )

    private var infoMessage by mutableStateOf(
        "Connecting to Firebase..."
    )

    private var showingSchedules by mutableStateOf(
        false
    )


    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )


        val database =
            Firebase.database(
                databaseUrl
            )


        devicesRef =
            database.getReference(
                "devices"
            )


        floorsRef =
            database.getReference(
                "floors"
            )


        schedulesRef =
            database.getReference(
                "schedules"
            )


        devicesListener =
            object : ValueEventListener {

                override fun onDataChange(
                    snapshot: DataSnapshot
                ) {

                    addMissingDemoDevices(
                        snapshot
                    )


                    devices =
                        snapshot
                            .children
                            .mapNotNull {
                                    child ->

                                child.getValue(
                                    SmartDevice::class.java
                                )
                            }
                            .sortedWith(

                                compareBy<SmartDevice> {

                                    it.floorId

                                }.thenBy {

                                    it.name
                                }
                            )


                    updateInfoMessage()
                }


                override fun onCancelled(
                    error: DatabaseError
                ) {

                    infoMessage =
                        "Device database error: ${error.message}"
                }
            }


        floorsListener =
            object : ValueEventListener {

                override fun onDataChange(
                    snapshot: DataSnapshot
                ) {

                    addMissingDemoFloors(
                        snapshot
                    )


                    floors =
                        snapshot
                            .children
                            .mapNotNull {
                                    child ->

                                child.getValue(
                                    HomeFloor::class.java
                                )
                            }
                            .sortedBy {

                                it.level
                            }


                    updateInfoMessage()
                }


                override fun onCancelled(
                    error: DatabaseError
                ) {

                    infoMessage =
                        "Floor database error: ${error.message}"
                }
            }


        schedulesListener =
            object : ValueEventListener {

                override fun onDataChange(
                    snapshot: DataSnapshot
                ) {

                    schedules =
                        snapshot
                            .children
                            .mapNotNull {
                                    child ->

                                child.getValue(
                                    Schedule::class.java
                                )
                            }
                            .sortedWith(

                                compareBy<Schedule> {

                                    it.onHour

                                }.thenBy {

                                    it.onMinute
                                }
                            )
                }


                override fun onCancelled(
                    error: DatabaseError
                ) {

                    infoMessage =
                        "Schedule database error: ${error.message}"
                }
            }


        devicesRef.addValueEventListener(
            devicesListener
        )


        floorsRef.addValueEventListener(
            floorsListener
        )


        schedulesRef.addValueEventListener(
            schedulesListener
        )


        setContent {

            SmartHomeControlTheme {

                Surface(

                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(
                                top = 32.dp,
                            ),

                    color =
                        MaterialTheme
                            .colorScheme
                            .background
                ) {

                    if (
                        showingSchedules
                    ) {

                        ScheduleScreen(

                            devices =
                                devices,

                            floors =
                                floors,

                            schedules =
                                schedules,

                            onSaveSchedule = {
                                    floor,
                                    device,
                                    onHour,
                                    onMinute,
                                    offHour,
                                    offMinute,
                                    enabled ->

                                saveSchedule(

                                    floor =
                                        floor,

                                    device =
                                        device,

                                    onHour =
                                        onHour,

                                    onMinute =
                                        onMinute,

                                    offHour =
                                        offHour,

                                    offMinute =
                                        offMinute,

                                    enabled =
                                        enabled
                                )
                            },

                            onDeleteSchedule = {
                                    schedule ->

                                deleteSchedule(
                                    schedule
                                )
                            },

                            onToggleSchedule = {
                                    schedule ->

                                toggleSchedule(
                                    schedule
                                )
                            },

                            onBack = {

                                showingSchedules =
                                    false
                            }
                        )

                    } else {

                        Column(
                            modifier =
                                Modifier.fillMaxSize()
                        ) {

                            Button(

                                onClick = {

                                    showingSchedules =
                                        true
                                }
                            ) {

                                Text(
                                    text =
                                        "Daily Schedules"
                                )
                            }


                            DashboardScreen(

                                devices =
                                    devices,

                                floors =
                                    floors,

                                selectedFloorId =
                                    selectedFloorId,

                                infoMessage =
                                    infoMessage,

                                onFloorSelected = {
                                        floorId ->

                                    selectedFloorId =
                                        floorId
                                },

                                onDeviceToggle = {
                                        device ->

                                    toggleDevice(
                                        device
                                    )
                                },

                                onSwitchToggle = {
                                        device,
                                        switchId ->

                                    toggleMultiSwitchChannel(
                                        device,
                                        switchId
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }


    private fun saveSchedule(

        floor: HomeFloor,

        device: SmartDevice,

        onHour: Int,

        onMinute: Int,

        offHour: Int,

        offMinute: Int,

        enabled: Boolean
    ) {

        val scheduleId =
            schedulesRef
                .push()
                .key


        if (
            scheduleId == null
        ) {

            infoMessage =
                "Could not create schedule ID."

            return
        }


        val schedule =
            Schedule(

                id =
                    scheduleId,

                floorId =
                    floor.id,

                floorName =
                    floor.name,

                deviceId =
                    device.id,

                deviceName =
                    device.name,

                onHour =
                    onHour,

                onMinute =
                    onMinute,

                offHour =
                    offHour,

                offMinute =
                    offMinute,

                enabled =
                    enabled
            )


        schedulesRef
            .child(
                scheduleId
            )
            .setValue(
                schedule
            )
            .addOnSuccessListener {

                infoMessage =
                    "Daily schedule saved for ${device.name}"
            }
            .addOnFailureListener {
                    exception ->

                infoMessage =
                    "Schedule save failed: ${exception.message}"
            }
    }


    private fun deleteSchedule(
        schedule: Schedule
    ) {

        schedulesRef
            .child(
                schedule.id
            )
            .removeValue()
            .addOnSuccessListener {

                infoMessage =
                    "Schedule deleted."
            }
            .addOnFailureListener {
                    exception ->

                infoMessage =
                    "Delete failed: ${exception.message}"
            }
    }


    private fun toggleSchedule(
        schedule: Schedule
    ) {

        schedulesRef
            .child(
                schedule.id
            )
            .child(
                "enabled"
            )
            .setValue(
                !schedule.enabled
            )
            .addOnSuccessListener {

                infoMessage =
                    if (
                        !schedule.enabled
                    ) {

                        "Schedule enabled."

                    } else {

                        "Schedule disabled."
                    }
            }
            .addOnFailureListener {
                    exception ->

                infoMessage =
                    "Schedule update failed: ${exception.message}"
            }
    }


    private fun updateInfoMessage() {

        infoMessage =
            "${devices.size} devices synced • " +
                    "${floors.size} floors synced"
    }


    private fun addMissingDemoFloors(
        snapshot: DataSnapshot
    ) {

        createDefaultFloors()
            .forEach { floor ->

                if (
                    !snapshot
                        .child(floor.id)
                        .exists()
                ) {

                    floorsRef
                        .child(floor.id)
                        .setValue(floor)
                }
            }
    }


    private fun createDefaultFloors():
            List<HomeFloor> {

        return listOf(

            HomeFloor(

                id =
                    "ground",

                name =
                    "Ground Floor",

                level =
                    0,

                rows =
                    8,

                columns =
                    8
            ),

            HomeFloor(

                id =
                    "first",

                name =
                    "First Floor",

                level =
                    1,

                rows =
                    8,

                columns =
                    8
            )
        )
    }


    private fun addMissingDemoDevices(
        snapshot: DataSnapshot
    ) {

        createDefaultDevices()
            .forEach { device ->

                if (
                    !snapshot
                        .child(device.id)
                        .exists()
                ) {

                    devicesRef
                        .child(device.id)
                        .setValue(device)
                }
            }
    }


    private fun createDefaultDevices():
            List<SmartDevice> {

        return listOf(

            SmartDevice(

                id =
                    "light01",

                name =
                    "Living Room Light",

                type =
                    "LIGHT",

                status =
                    "OFF",

                floorId =
                    "ground",

                room =
                    "Living Room",

                row =
                    2,

                column =
                    3
            ),

            SmartDevice(

                id =
                    "outlet01",

                name =
                    "TV Outlet",

                type =
                    "OUTLET",

                status =
                    "OFF",

                floorId =
                    "ground",

                room =
                    "Living Room",

                row =
                    4,

                column =
                    5
            ),

            SmartDevice(

                id =
                    "iron01",

                name =
                    "Clothing Iron",

                type =
                    "IRON",

                status =
                    "OFF",

                floorId =
                    "first",

                room =
                    "Master Bedroom",

                row =
                    3,

                column =
                    6,

                maxOnDurationSeconds =
                    300L,

                turnedOnAt =
                    0L
            ),

            SmartDevice(

                id =
                    "camera01",

                name =
                    "Front Door Camera",

                type =
                    "CAMERA",

                status =
                    "ON",

                floorId =
                    "ground",

                room =
                    "Entrance",

                row =
                    1,

                column =
                    1,

                mockImageUrl =
                    "mock://front-door-camera"
            ),

            SmartDevice(

                id =
                    "multiSwitch01",

                name =
                    "Bedroom Switch Board",

                type =
                    "MULTI_SWITCH",

                status =
                    "OFF",

                floorId =
                    "first",

                room =
                    "Master Bedroom",

                row =
                    5,

                column =
                    4,

                switches =
                    linkedMapOf(

                        "switch1" to
                                SwitchChannel(

                                    id =
                                        "switch1",

                                    name =
                                        "Bedroom Light",

                                    status =
                                        "OFF"
                                ),

                        "switch2" to
                                SwitchChannel(

                                    id =
                                        "switch2",

                                    name =
                                        "Bedside Light",

                                    status =
                                        "OFF"
                                ),

                        "switch3" to
                                SwitchChannel(

                                    id =
                                        "switch3",

                                    name =
                                        "Fan",

                                    status =
                                        "OFF"
                                )
                    )
            )
        )
    }


    private fun toggleDevice(
        device: SmartDevice
    ) {

        if (
            device.status ==
            "ERROR"
        ) {

            infoMessage =
                "${device.name} is in ERROR state."

            return
        }


        if (
            device.status ==
            "DISCONNECTED"
        ) {

            infoMessage =
                "${device.name} is disconnected."

            return
        }


        val newStatus =

            if (
                device.status ==
                "ON"
            ) {

                "OFF"

            } else {

                "ON"
            }


        val updates =
            mutableMapOf<String, Any?>()


        updates["status"] =
            newStatus


        if (
            device.type ==
            "IRON"
        ) {

            updates["turnedOnAt"] =
                if (
                    newStatus ==
                    "ON"
                ) {

                    System.currentTimeMillis()

                } else {

                    0L
                }
        }


        devicesRef
            .child(device.id)
            .updateChildren(updates)
            .addOnSuccessListener {

                infoMessage =
                    "${device.name} changed to $newStatus"
            }
            .addOnFailureListener {
                    exception ->

                infoMessage =
                    "Update failed: ${exception.message}"
            }
    }


    private fun toggleMultiSwitchChannel(

        device: SmartDevice,

        switchId: String
    ) {

        if (
            device.status ==
            "ERROR"
        ) {

            infoMessage =
                "${device.name} is in ERROR state."

            return
        }


        if (
            device.status ==
            "DISCONNECTED"
        ) {

            infoMessage =
                "${device.name} is disconnected."

            return
        }


        val currentSwitch =
            device.switches[switchId]
                ?: return


        val newSwitchStatus =

            if (
                currentSwitch.status ==
                "ON"
            ) {

                "OFF"

            } else {

                "ON"
            }


        val anotherSwitchIsOn =
            device.switches.any {

                it.key !=
                        switchId &&

                        it.value.status ==
                        "ON"
            }


        val overallStatus =

            if (
                newSwitchStatus ==
                "ON" ||
                anotherSwitchIsOn
            ) {

                "ON"

            } else {

                "OFF"
            }


        val updates =
            mapOf<String, Any?>(

                "switches/$switchId/status"
                        to
                        newSwitchStatus,

                "status"
                        to
                        overallStatus
            )


        devicesRef
            .child(device.id)
            .updateChildren(updates)
            .addOnSuccessListener {

                infoMessage =
                    "${currentSwitch.name} changed to $newSwitchStatus"
            }
            .addOnFailureListener {
                    exception ->

                infoMessage =
                    "Switch update failed: ${exception.message}"
            }
    }


    override fun onDestroy() {

        super.onDestroy()


        if (
            ::devicesListener.isInitialized
        ) {

            devicesRef
                .removeEventListener(
                    devicesListener
                )
        }


        if (
            ::floorsListener.isInitialized
        ) {

            floorsRef
                .removeEventListener(
                    floorsListener
                )
        }


        if (
            ::schedulesListener.isInitialized
        ) {

            schedulesRef
                .removeEventListener(
                    schedulesListener
                )
        }
    }
}