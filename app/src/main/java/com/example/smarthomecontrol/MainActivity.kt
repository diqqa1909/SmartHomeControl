package com.example.smarthomecontrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.smarthomecontrol.data.model.HomeFloor
import com.example.smarthomecontrol.data.model.SmartDevice
import com.example.smarthomecontrol.data.model.SwitchChannel
import com.example.smarthomecontrol.ui.dashboard.DashboardScreen
import com.example.smarthomecontrol.ui.theme.SmartHomeControlTheme
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database


class MainActivity : ComponentActivity() {


    /*
     ==========================================================
     YOUR FIREBASE DATABASE URL
     ==========================================================

     Replace this with the SAME working URL
     you used in Checkpoint 5.
    */

    private val databaseUrl =
        "https://smarthomecontroller-8f61c-default-rtdb.asia-southeast1.firebasedatabase.app/"


    /*
     ==========================================================
     FIREBASE REFERENCES
     ==========================================================
    */

    private lateinit var devicesRef:
            DatabaseReference


    private lateinit var floorsRef:
            DatabaseReference


    /*
     ==========================================================
     FIREBASE LISTENERS
     ==========================================================
    */

    private lateinit var devicesListener:
            ValueEventListener


    private lateinit var floorsListener:
            ValueEventListener


    /*
     ==========================================================
     APP STATE
     ==========================================================
    */

    private var devices by
    mutableStateOf(
        emptyList<SmartDevice>()
    )


    private var floors by
    mutableStateOf(
        emptyList<HomeFloor>()
    )


    /*
     "all"
     "ground"
     "first"
    */

    private var selectedFloorId by
    mutableStateOf("all")


    private var infoMessage by
    mutableStateOf(
        "Connecting to Firebase..."
    )


    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )


        /*
         ==========================================================
         FIREBASE REFERENCES
         ==========================================================
        */

        val database =
            Firebase.database(
                databaseUrl
            )


        devicesRef =
            database
                .getReference(
                    "devices"
                )


        floorsRef =
            database
                .getReference(
                    "floors"
                )


        /*
         ==========================================================
         DEVICE LISTENER
         ==========================================================
        */

        devicesListener =
            object :
                ValueEventListener {


                override fun onDataChange(
                    snapshot: DataSnapshot
                ) {

                    /*
                     Add any required demonstration
                     devices that do not yet exist.
                    */

                    addMissingDemoDevices(
                        snapshot
                    )


                    /*
                     Convert Firebase children
                     into SmartDevice objects.
                    */

                    val loadedDevices =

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


                    devices =
                        loadedDevices


                    updateInfoMessage()
                }


                override fun onCancelled(
                    error: DatabaseError
                ) {

                    infoMessage =
                        "Device database error: ${error.message}"
                }
            }


        /*
         ==========================================================
         FLOOR LISTENER
         ==========================================================
        */

        floorsListener =
            object :
                ValueEventListener {


                override fun onDataChange(
                    snapshot: DataSnapshot
                ) {

                    /*
                     Automatically create
                     Ground Floor and First Floor
                     if they do not already exist.
                    */

                    addMissingDemoFloors(
                        snapshot
                    )


                    /*
                     Read floor objects.
                    */

                    val loadedFloors =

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


                    floors =
                        loadedFloors


                    updateInfoMessage()
                }


                override fun onCancelled(
                    error: DatabaseError
                ) {

                    infoMessage =
                        "Floor database error: ${error.message}"
                }
            }


        /*
         ==========================================================
         START FIREBASE REALTIME LISTENERS
         ==========================================================
        */

        devicesRef
            .addValueEventListener(
                devicesListener
            )


        floorsRef
            .addValueEventListener(
                floorsListener
            )


        /*
         ==========================================================
         UI
         ==========================================================
        */

        setContent {

            SmartHomeControlTheme {

                Surface(

                    modifier =
                        Modifier.fillMaxSize(),

                    color =
                        MaterialTheme
                            .colorScheme
                            .background
                ) {

                    DashboardScreen(

                        devices =
                            devices,

                        floors =
                            floors,

                        selectedFloorId =
                            selectedFloorId,

                        infoMessage =
                            infoMessage,


                        /*
                         Floor selection
                        */

                        onFloorSelected = {
                                floorId ->

                            selectedFloorId =
                                floorId
                        },


                        /*
                         Normal device toggle
                        */

                        onDeviceToggle = {
                                device ->

                            toggleDevice(
                                device
                            )
                        },


                        /*
                         Multi-switch toggle
                        */

                        onSwitchToggle = {
                                device,
                                switchId ->

                            toggleMultiSwitchChannel(

                                device =
                                    device,

                                switchId =
                                    switchId
                            )
                        }
                    )
                }
            }
        }
    }


    /*
     ==========================================================
     INFO MESSAGE
     ==========================================================
    */

    private fun updateInfoMessage() {

        infoMessage =
            "${devices.size} devices synced • " +
                    "${floors.size} floors synced"
    }


    /*
     ==========================================================
     CREATE MISSING FLOORS
     ==========================================================
    */

    private fun addMissingDemoFloors(
        snapshot: DataSnapshot
    ) {

        val defaultFloors =
            createDefaultFloors()


        defaultFloors.forEach {
                floor ->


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


    /*
     ==========================================================
     DEFAULT FLOORS
     ==========================================================
    */

    private fun createDefaultFloors():
            List<HomeFloor> {


        /*
         GROUND FLOOR
        */

        val groundFloor =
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
            )


        /*
         FIRST FLOOR
        */

        val firstFloor =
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


        return listOf(

            groundFloor,

            firstFloor
        )
    }


    /*
     ==========================================================
     CREATE MISSING DEMO DEVICES
     ==========================================================
    */

    private fun addMissingDemoDevices(
        snapshot: DataSnapshot
    ) {

        val defaultDevices =
            createDefaultDevices()


        defaultDevices.forEach {
                device ->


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


    /*
     ==========================================================
     DEFAULT DEVICES
     ==========================================================
    */

    private fun createDefaultDevices():
            List<SmartDevice> {


        /*
         ----------------------------------------------------------
         GROUND FLOOR
         LIVING ROOM LIGHT
         ----------------------------------------------------------
        */

        val livingRoomLight =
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
            )


        /*
         ----------------------------------------------------------
         GROUND FLOOR
         TV OUTLET
         ----------------------------------------------------------
        */

        val tvOutlet =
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
            )


        /*
         ----------------------------------------------------------
         FIRST FLOOR
         CLOTHING IRON
         ----------------------------------------------------------
        */

        val iron =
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
            )


        /*
         ----------------------------------------------------------
         GROUND FLOOR
         CAMERA
         ----------------------------------------------------------
        */

        val camera =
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
            )


        /*
         ----------------------------------------------------------
         FIRST FLOOR
         MULTI-SWITCH
         ----------------------------------------------------------
        */

        val multiSwitch =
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


                        /*
                         SWITCH 1
                        */

                        "switch1" to

                                SwitchChannel(

                                    id =
                                        "switch1",

                                    name =
                                        "Bedroom Light",

                                    status =
                                        "OFF"
                                ),


                        /*
                         SWITCH 2
                        */

                        "switch2" to

                                SwitchChannel(

                                    id =
                                        "switch2",

                                    name =
                                        "Bedside Light",

                                    status =
                                        "OFF"
                                ),


                        /*
                         SWITCH 3
                        */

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


        return listOf(

            livingRoomLight,

            tvOutlet,

            iron,

            camera,

            multiSwitch
        )
    }


    /*
     ==========================================================
     NORMAL DEVICE ON/OFF
     ==========================================================
    */

    private fun toggleDevice(
        device: SmartDevice
    ) {


        /*
         ERROR devices cannot
         be controlled.
        */

        if (
            device.status ==
            "ERROR"
        ) {

            infoMessage =
                "${device.name} is in ERROR state."

            return
        }


        /*
         DISCONNECTED devices cannot
         be controlled.
        */

        if (
            device.status ==
            "DISCONNECTED"
        ) {

            infoMessage =
                "${device.name} is disconnected."

            return
        }


        /*
         Toggle ON/OFF.
        */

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
            mutableMapOf<
                    String,
                    Any?
                    >()


        updates["status"] =
            newStatus


        /*
         Iron safety timestamp.
        */

        if (
            device.type ==
            "IRON"
        ) {

            if (
                newStatus ==
                "ON"
            ) {

                updates[
                    "turnedOnAt"
                ] =
                    System.currentTimeMillis()

            } else {

                updates[
                    "turnedOnAt"
                ] =
                    0L
            }
        }


        devicesRef
            .child(
                device.id
            )
            .updateChildren(
                updates
            )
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


    /*
     ==========================================================
     MULTI-SWITCH CHANNEL
     ==========================================================
    */

    private fun toggleMultiSwitchChannel(

        device: SmartDevice,

        switchId: String
    ) {


        /*
         Block ERROR
        */

        if (
            device.status ==
            "ERROR"
        ) {

            infoMessage =
                "${device.name} is in ERROR state."

            return
        }


        /*
         Block DISCONNECTED
        */

        if (
            device.status ==
            "DISCONNECTED"
        ) {

            infoMessage =
                "${device.name} is disconnected."

            return
        }


        /*
         Get selected channel.
        */

        val currentSwitch =
            device
                .switches[
                switchId
            ]
                ?: return


        /*
         Toggle channel.
        */

        val newSwitchStatus =

            if (
                currentSwitch.status ==
                "ON"
            ) {

                "OFF"

            } else {

                "ON"
            }


        /*
         Check whether another channel
         is already ON.
        */

        val anotherSwitchIsOn =

            device
                .switches
                .any {
                        entry ->

                    entry.key !=
                            switchId &&

                            entry
                                .value
                                .status ==
                            "ON"
                }


        /*
         Overall gang-box status.
        */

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


        /*
         Firebase multi-path update.
        */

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
            .child(
                device.id
            )
            .updateChildren(
                updates
            )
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


    /*
     ==========================================================
     CLEAN UP LISTENERS
     ==========================================================
    */

    override fun onDestroy() {

        super.onDestroy()


        /*
         Device listener
        */

        if (
            ::devicesListener
                .isInitialized
        ) {

            devicesRef
                .removeEventListener(
                    devicesListener
                )
        }


        /*
         Floor listener
        */

        if (
            ::floorsListener
                .isInitialized
        ) {

            floorsRef
                .removeEventListener(
                    floorsListener
                )
        }
    }
}