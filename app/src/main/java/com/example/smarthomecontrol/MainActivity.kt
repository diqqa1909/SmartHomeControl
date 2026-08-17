package com.example.smarthomecontrol

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smarthomecontrol.data.model.HomeFloor
import com.example.smarthomecontrol.data.model.SafetyAlert
import com.example.smarthomecontrol.data.model.SmartDevice
import com.example.smarthomecontrol.data.model.SwitchChannel
import com.example.smarthomecontrol.data.model.UsageRecord
import com.example.smarthomecontrol.ui.alerts.AlertsScreen
import com.example.smarthomecontrol.ui.dashboard.DashboardScreen
import com.example.smarthomecontrol.ui.device.DeviceDetailScreen
import com.example.smarthomecontrol.ui.reports.ReportsScreen
import com.example.smarthomecontrol.ui.theme.SmartHomeControlTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import java.util.Calendar


class MainActivity : ComponentActivity() {

    /*
     ==========================================================
     FIREBASE DATABASE URL

     PUT YOUR SAME WORKING FIREBASE URL HERE.
     ==========================================================
    */

    private val databaseUrl =
        "https://smarthomecontroller-8f61c-default-rtdb.asia-southeast1.firebasedatabase.app/"


    /*
     ==========================================================
     FIREBASE AUTHENTICATION
     ==========================================================
    */

    private lateinit var auth: FirebaseAuth


    /*
     ==========================================================
     DATABASE REFERENCES
     ==========================================================
    */

    private lateinit var devicesRef: DatabaseReference

    private lateinit var floorsRef: DatabaseReference

    private lateinit var alertsRef: DatabaseReference

    private lateinit var usageRef: DatabaseReference


    /*
     ==========================================================
     DATABASE LISTENERS
     ==========================================================
    */

    private lateinit var devicesListener: ValueEventListener

    private lateinit var floorsListener: ValueEventListener

    private lateinit var alertsListener: ValueEventListener

    private lateinit var usageListener: ValueEventListener


    /*
     ==========================================================
     STARTUP FLAGS
     ==========================================================
    */

    private var firebaseListenersStarted =
        false

    private var scheduleStarted =
        false


    /*
     ==========================================================
     APPLICATION STATE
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


    private var alerts by
    mutableStateOf(
        emptyList<SafetyAlert>()
    )


    private var usageRecords by
    mutableStateOf(
        emptyList<UsageRecord>()
    )


    private var selectedFloorId by
    mutableStateOf(
        "all"
    )


    private var selectedDeviceId by
    mutableStateOf<String?>(
        null
    )


    /*
     Possible screens:

     dashboard
     device
     reports
     alerts
    */

    private var currentScreen by
    mutableStateOf(
        "dashboard"
    )


    private var infoMessage by
    mutableStateOf(
        "Starting secure Firebase connection..."
    )


    /*
     ==========================================================
     USAGE TRACKING
     ==========================================================
    */

    private var trackingInitialized =
        false


    private val previousDeviceStatuses =
        mutableMapOf<String, String>()


    private val previousSwitchStatuses =
        mutableMapOf<String, String>()


    /*
     ==========================================================
     LOCAL LIGHT SCHEDULE CHECKER
     ==========================================================
    */

    private val scheduleHandler =
        Handler(
            Looper.getMainLooper()
        )


    private val scheduleRunnable =
        object : Runnable {

            override fun run() {

                enforceLightSchedules()

                scheduleHandler.postDelayed(
                    this,
                    10_000L
                )
            }
        }


    /*
     ==========================================================
     ON CREATE
     ==========================================================
    */

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(
            savedInstanceState
        )


        /*
         ======================================================
         DATABASE
         ======================================================
        */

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


        alertsRef =
            database.getReference(
                "alerts"
            )


        usageRef =
            database.getReference(
                "usage"
            )


        /*
         ======================================================
         FIREBASE AUTH

         IMPORTANT FIX:

         We use FirebaseAuth.getInstance()
         instead of Firebase.auth.

         Therefore we do NOT need:
         import com.google.firebase.auth.auth
         ======================================================
        */

        auth =
            FirebaseAuth.getInstance()


        /*
         ======================================================
         USER INTERFACE
         ======================================================
        */

        setContent {

            SmartHomeControlTheme {

                Surface(
                    modifier =
                        Modifier
                            .fillMaxSize(),

                    color =
                        MaterialTheme
                            .colorScheme
                            .background
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 32.dp)
                    ) {
                        val selectedDevice =
                            selectedDeviceId?.let {
                                    deviceId ->

                                devices.find {
                                        device ->

                                    device.id ==
                                            deviceId
                                }
                            }


                        when (
                            currentScreen
                        ) {


                            /*
                             =========================================
                             REPORTS
                             =========================================
                            */

                            "reports" -> {

                                ReportsScreen(
                                    usageRecords =
                                        usageRecords,

                                    devices =
                                        devices,

                                    alerts =
                                        alerts,

                                    onBack = {

                                        currentScreen =
                                            "dashboard"
                                    }
                                )
                            }


                            /*
                             =========================================
                             ALERTS
                             =========================================
                            */

                            "alerts" -> {

                                AlertsScreen(
                                    alerts =
                                        alerts,

                                    onBack = {

                                        currentScreen =
                                            "dashboard"
                                    },

                                    onMarkAsRead = {
                                            alert ->

                                        markAlertAsRead(
                                            alert
                                        )
                                    }
                                )
                            }


                            /*
                             =========================================
                             DEVICE DETAILS
                             =========================================
                            */

                            "device" -> {

                                if (
                                    selectedDevice !=
                                    null
                                ) {

                                    DeviceDetailScreen(
                                        device =
                                            selectedDevice,

                                        infoMessage =
                                            infoMessage,

                                        onBack = {

                                            selectedDeviceId =
                                                null

                                            currentScreen =
                                                "dashboard"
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
                                                device =
                                                    device,

                                                switchId =
                                                    switchId
                                            )
                                        },

                                        onSaveLightSchedule = {
                                                device,
                                                enabled,
                                                onHour,
                                                onMinute,
                                                offHour,
                                                offMinute ->

                                            saveLightSchedule(
                                                device =
                                                    device,

                                                enabled =
                                                    enabled,

                                                onHour =
                                                    onHour,

                                                onMinute =
                                                    onMinute,

                                                offHour =
                                                    offHour,

                                                offMinute =
                                                    offMinute
                                            )
                                        }
                                    )

                                } else {

                                    MainDashboard()
                                }
                            }


                            /*
                             =========================================
                             DASHBOARD
                             =========================================
                            */

                            else -> {

                                MainDashboard()
                            }
                        }
                    }
                }
            }
        }


        /*
         Authenticate before attaching
         protected database listeners.
        */

        authenticateAndStartFirebase()
    }


    /*
     ==========================================================
     DASHBOARD COMPOSABLE
     ==========================================================
    */

    @androidx.compose.runtime.Composable
    private fun MainDashboard() {

        DashboardScreen(
            devices =
                devices,

            floors =
                floors,

            selectedFloorId =
                selectedFloorId,

            infoMessage =
                infoMessage,

            unreadAlertCount =
                alerts.count {
                    !it.read
                },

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

            onOpenDevice = {
                    device ->

                selectedDeviceId =
                    device.id

                currentScreen =
                    "device"
            },

            onOpenReports = {

                currentScreen =
                    "reports"
            },

            onOpenAlerts = {

                currentScreen =
                    "alerts"
            }
        )
    }


    /*
     ==========================================================
     FIREBASE ANONYMOUS AUTHENTICATION
     ==========================================================
    */

    private fun authenticateAndStartFirebase() {

        /*
         Reuse existing authenticated session
         when Firebase already remembers one.
        */

        if (
            auth.currentUser !=
            null
        ) {

            infoMessage =
                "Authenticated securely. Connecting to Firebase..."


            startFirebaseServices()


            return
        }


        infoMessage =
            "Authenticating securely with Firebase..."


        auth
            .signInAnonymously()
            .addOnCompleteListener(
                this
            ) {
                    task ->


                if (
                    task.isSuccessful
                ) {

                    infoMessage =
                        "Authentication successful. Connecting to Firebase..."


                    startFirebaseServices()

                } else {

                    infoMessage =
                        "Firebase authentication failed: " +
                                (
                                        task.exception
                                            ?.message
                                            ?: "Unknown error"
                                        )
                }
            }
    }


    /*
     ==========================================================
     START DATABASE SERVICES AFTER AUTHENTICATION
     ==========================================================
    */

    private fun startFirebaseServices() {

        if (
            firebaseListenersStarted
        ) {

            return
        }


        if (
            auth.currentUser ==
            null
        ) {

            infoMessage =
                "Firebase access blocked: authentication required."

            return
        }


        /*
         ======================================================
         DEVICES LISTENER
         ======================================================
        */

        devicesListener =
            object :
                ValueEventListener {


                override fun onDataChange(
                    snapshot: DataSnapshot
                ) {

                    addMissingDemoDevices(
                        snapshot
                    )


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


                    captureUsageChanges(
                        loadedDevices
                    )


                    devices =
                        loadedDevices


                    updateInfoMessage()
                }


                override fun onCancelled(
                    error: DatabaseError
                ) {

                    infoMessage =
                        "Device access error: ${error.message}"
                }
            }


        /*
         ======================================================
         FLOORS LISTENER
         ======================================================
        */

        floorsListener =
            object :
                ValueEventListener {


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
                        "Floor access error: ${error.message}"
                }
            }


        /*
         ======================================================
         ALERTS LISTENER
         ======================================================
        */

        alertsListener =
            object :
                ValueEventListener {


                override fun onDataChange(
                    snapshot: DataSnapshot
                ) {

                    alerts =
                        snapshot
                            .children
                            .mapNotNull {
                                    child ->

                                child.getValue(
                                    SafetyAlert::class.java
                                )
                            }
                            .sortedByDescending {
                                it.timestamp
                            }


                    updateInfoMessage()
                }


                override fun onCancelled(
                    error: DatabaseError
                ) {

                    infoMessage =
                        "Alert access error: ${error.message}"
                }
            }


        /*
         ======================================================
         USAGE LISTENER
         ======================================================
        */

        usageListener =
            object :
                ValueEventListener {


                override fun onDataChange(
                    snapshot: DataSnapshot
                ) {

                    usageRecords =
                        snapshot
                            .children
                            .mapNotNull {
                                    child ->

                                child.getValue(
                                    UsageRecord::class.java
                                )
                            }
                            .sortedByDescending {
                                it.timestamp
                            }
                }


                override fun onCancelled(
                    error: DatabaseError
                ) {

                    infoMessage =
                        "Usage access error: ${error.message}"
                }
            }


        /*
         Attach listeners.
        */

        devicesRef.addValueEventListener(
            devicesListener
        )


        floorsRef.addValueEventListener(
            floorsListener
        )


        alertsRef.addValueEventListener(
            alertsListener
        )


        usageRef.addValueEventListener(
            usageListener
        )


        firebaseListenersStarted =
            true


        /*
         Start local schedule checker once.
        */

        if (
            !scheduleStarted
        ) {

            scheduleHandler.post(
                scheduleRunnable
            )


            scheduleStarted =
                true
        }


        updateInfoMessage()
    }


    /*
     ==========================================================
     USAGE TRACKING
     ==========================================================
    */

    private fun captureUsageChanges(
        latestDevices: List<SmartDevice>
    ) {

        /*
         Do not create fake usage records
         during the first Firebase load.
        */

        if (
            !trackingInitialized
        ) {

            rebuildPreviousStates(
                latestDevices
            )


            trackingInitialized =
                true


            return
        }


        latestDevices.forEach {
                device ->


            /*
             MULTI-SWITCH
            */

            if (
                device.type ==
                "MULTI_SWITCH"
            ) {

                device.switches.forEach {
                        (
                            switchId,
                            channel
                        ) ->


                    val key =
                        "${device.id}/$switchId"


                    val previousStatus =
                        previousSwitchStatuses[
                            key
                        ]


                    if (
                        previousStatus !=
                        null &&

                        previousStatus !=
                        channel.status
                    ) {

                        recordUsageEvent(
                            device =
                                device,

                            action =
                                if (
                                    channel.status ==
                                    "ON"
                                ) {

                                    "SWITCH_ON"

                                } else {

                                    "SWITCH_OFF"
                                },

                            details =
                                "${channel.name}: " +
                                        "$previousStatus → ${channel.status}"
                        )
                    }
                }

            } else {

                /*
                 NORMAL DEVICE
                */

                val previousStatus =
                    previousDeviceStatuses[
                        device.id
                    ]


                if (
                    previousStatus !=
                    null &&

                    previousStatus !=
                    device.status
                ) {

                    recordUsageEvent(
                        device =
                            device,

                        action =
                            device.status,

                        details =
                            "$previousStatus → ${device.status}"
                    )
                }
            }
        }


        rebuildPreviousStates(
            latestDevices
        )
    }


    /*
     ==========================================================
     STORE CURRENT STATE FOR NEXT COMPARISON
     ==========================================================
    */

    private fun rebuildPreviousStates(
        latestDevices: List<SmartDevice>
    ) {

        previousDeviceStatuses.clear()

        previousSwitchStatuses.clear()


        latestDevices.forEach {
                device ->


            previousDeviceStatuses[
                device.id
            ] =
                device.status


            device.switches.forEach {
                    (
                        switchId,
                        channel
                    ) ->


                previousSwitchStatuses[
                    "${device.id}/$switchId"
                ] =
                    channel.status
            }
        }
    }


    /*
     ==========================================================
     CREATE USAGE EVENT
     ==========================================================
    */

    private fun recordUsageEvent(
        device: SmartDevice,
        action: String,
        details: String
    ) {

        if (
            auth.currentUser ==
            null
        ) {

            return
        }


        val newReference =
            usageRef.push()


        val recordId =
            newReference.key
                ?: return


        val record =
            UsageRecord(
                id =
                    recordId,

                deviceId =
                    device.id,

                deviceName =
                    device.name,

                deviceType =
                    device.type,

                action =
                    action,

                details =
                    details,

                source =
                    "REALTIME_DATABASE",

                timestamp =
                    System.currentTimeMillis()
            )


        newReference
            .setValue(
                record
            )
            .addOnFailureListener {
                    exception ->

                infoMessage =
                    "Usage record failed: ${exception.message}"
            }
    }


    /*
     ==========================================================
     MARK ALERT AS READ
     ==========================================================
    */

    private fun markAlertAsRead(
        alert: SafetyAlert
    ) {

        if (
            auth.currentUser ==
            null ||

            alert.id.isBlank()
        ) {

            return
        }


        alertsRef
            .child(
                alert.id
            )
            .child(
                "read"
            )
            .setValue(
                true
            )
            .addOnSuccessListener {

                infoMessage =
                    "Safety alert marked as read."
            }
            .addOnFailureListener {
                    exception ->

                infoMessage =
                    "Alert update failed: ${exception.message}"
            }
    }


    /*
     ==========================================================
     SAVE LIGHT SCHEDULE
     ==========================================================
    */

    private fun saveLightSchedule(
        device: SmartDevice,
        enabled: Boolean,
        onHour: Int,
        onMinute: Int,
        offHour: Int,
        offMinute: Int
    ) {

        if (
            auth.currentUser ==
            null
        ) {

            infoMessage =
                "Authentication required."

            return
        }


        if (
            device.type !=
            "LIGHT"
        ) {

            return
        }


        if (
            onHour !in
            0..23 ||

            offHour !in
            0..23 ||

            onMinute !in
            0..59 ||

            offMinute !in
            0..59
        ) {

            infoMessage =
                "Invalid schedule time."

            return
        }


        val updates =
            mapOf<String, Any?>(

                "scheduleEnabled"
                        to enabled,

                "scheduleOnHour"
                        to onHour,

                "scheduleOnMinute"
                        to onMinute,

                "scheduleOffHour"
                        to offHour,

                "scheduleOffMinute"
                        to offMinute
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
                    if (
                        enabled
                    ) {

                        "Light schedule saved and enabled."

                    } else {

                        "Light schedule saved and disabled."
                    }


                enforceLightSchedules()
            }
            .addOnFailureListener {
                    exception ->

                infoMessage =
                    "Schedule save failed: ${exception.message}"
            }
    }


    /*
     ==========================================================
     LIGHT SCHEDULE ENGINE
     ==========================================================
    */

    private fun enforceLightSchedules() {

        if (
            auth.currentUser == null
        ) {
            return
        }

        val now = System.currentTimeMillis()

        /*
         ==========================================================
         IRON SAFETY AUTO-OFF

         If the iron has been ON longer than its maximum
         allowed duration, automatically turn it OFF.
         ==========================================================
        */

        devices
            .filter { device ->
                device.type == "IRON" &&
                        device.status == "ON" &&
                        device.turnedOnAt > 0L &&
                        device.maxOnDurationSeconds > 0L
            }
            .forEach { iron ->

                val elapsedTime =
                    now - iron.turnedOnAt

                val maxDurationMillis =
                    iron.maxOnDurationSeconds * 1000L

                if (
                    elapsedTime >= maxDurationMillis
                ) {

                    devicesRef
                        .child(iron.id)
                        .updateChildren(
                            mapOf(
                                "status" to "OFF",
                                "turnedOnAt" to 0L
                            )
                        )
                        .addOnSuccessListener {

                            infoMessage =
                                "${iron.name} automatically turned OFF for safety."
                        }
                        .addOnFailureListener { exception ->

                            infoMessage =
                                "Iron safety shutoff failed: " +
                                        "${exception.message}"
                        }
                }
            }


        /*
         ==========================================================
         LIGHT SCHEDULES
         ==========================================================
        */

        val calendar =
            Calendar.getInstance()

        val currentMinutes =
            (
                    calendar.get(
                        Calendar.HOUR_OF_DAY
                    ) * 60
                    ) +
                    calendar.get(
                        Calendar.MINUTE
                    )


        devices
            .filter { device ->

                device.type == "LIGHT" &&
                        device.scheduleEnabled
            }
            .forEach { light ->

                if (
                    light.status == "ERROR" ||
                    light.status == "DISCONNECTED"
                ) {
                    return@forEach
                }


                val onMinutes =
                    light.scheduleOnHour * 60 +
                            light.scheduleOnMinute


                val offMinutes =
                    light.scheduleOffHour * 60 +
                            light.scheduleOffMinute


                val shouldBeOn =
                    isInsideSchedule(
                        currentMinutes =
                            currentMinutes,

                        onMinutes =
                            onMinutes,

                        offMinutes =
                            offMinutes
                    )


                val requiredStatus =
                    if (shouldBeOn) {
                        "ON"
                    } else {
                        "OFF"
                    }


                if (
                    light.status !=
                    requiredStatus
                ) {

                    devicesRef
                        .child(light.id)
                        .child("status")
                        .setValue(
                            requiredStatus
                        )
                }
            }
    }


    /*
     ==========================================================
     CHECK SCHEDULE RANGE
     ==========================================================
    */

    private fun isInsideSchedule(
        currentMinutes: Int,
        onMinutes: Int,
        offMinutes: Int
    ): Boolean {

        if (
            onMinutes ==
            offMinutes
        ) {

            return false
        }


        /*
         Normal schedule.
        */

        if (
            onMinutes <
            offMinutes
        ) {

            return currentMinutes >=
                    onMinutes &&

                    currentMinutes <
                    offMinutes
        }


        /*
         Overnight schedule.
        */

        return currentMinutes >=
                onMinutes ||

                currentMinutes <
                offMinutes
    }


    /*
     ==========================================================
     NORMAL DEVICE TOGGLE
     ==========================================================
    */

    private fun toggleDevice(
        device: SmartDevice
    ) {

        if (
            auth.currentUser ==
            null
        ) {

            infoMessage =
                "Authentication required."

            return
        }


        /*
         Broken/offline device protection.
        */

        if (
            device.status ==
            "ERROR" ||

            device.status ==
            "DISCONNECTED"
        ) {

            infoMessage =
                "${device.name} cannot be controlled."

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
            mutableMapOf<String, Any?>(

                "status"
                        to newStatus
            )


        /*
         Iron safety timestamp.
        */

        if (
            device.type ==
            "IRON"
        ) {

            updates[
                "turnedOnAt"
            ] =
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
                    "Device update failed: ${exception.message}"
            }
    }


    /*
     ==========================================================
     MULTI-SWITCH TOGGLE
     ==========================================================
    */

    private fun toggleMultiSwitchChannel(
        device: SmartDevice,
        switchId: String
    ) {

        if (
            auth.currentUser ==
            null
        ) {

            infoMessage =
                "Authentication required."

            return
        }


        if (
            device.status ==
            "ERROR" ||

            device.status ==
            "DISCONNECTED"
        ) {

            infoMessage =
                "${device.name} cannot be controlled."

            return
        }


        val channel =
            device.switches[
                switchId
            ] ?: return


        val newStatus =
            if (
                channel.status ==
                "ON"
            ) {

                "OFF"

            } else {

                "ON"
            }


        val anotherChannelIsOn =
            device.switches.any {
                    entry ->

                entry.key !=
                        switchId &&

                        entry.value.status ==
                        "ON"
            }


        val overallStatus =
            if (
                newStatus ==
                "ON" ||

                anotherChannelIsOn
            ) {

                "ON"

            } else {

                "OFF"
            }


        devicesRef
            .child(
                device.id
            )
            .updateChildren(

                mapOf(

                    "switches/$switchId/status"
                            to newStatus,

                    "status"
                            to overallStatus
                )
            )
            .addOnSuccessListener {

                infoMessage =
                    "${channel.name} changed to $newStatus"
            }
            .addOnFailureListener {
                    exception ->

                infoMessage =
                    "Switch update failed: ${exception.message}"
            }
    }


    /*
     ==========================================================
     UPDATE DASHBOARD INFORMATION
     ==========================================================
    */

    private fun updateInfoMessage() {

        val unreadAlerts =
            alerts.count {
                !it.read
            }


        val authenticationStatus =
            if (
                ::auth.isInitialized &&
                auth.currentUser != null
            ) {

                "Secure Auth"

            } else {

                "Authentication Pending"
            }


        infoMessage =
            "${devices.size} devices • " +
                    "${floors.size} floors • " +
                    "$unreadAlerts unread alert(s) • " +
                    authenticationStatus
    }


    /*
     ==========================================================
     DEFAULT FLOORS
     ==========================================================
    */

    private fun addMissingDemoFloors(
        snapshot: DataSnapshot
    ) {

        createDefaultFloors()
            .forEach {
                    floor ->


                if (
                    !snapshot
                        .child(
                            floor.id
                        )
                        .exists()
                ) {

                    floorsRef
                        .child(
                            floor.id
                        )
                        .setValue(
                            floor
                        )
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


    /*
     ==========================================================
     DEFAULT DEVICES
     ==========================================================
    */

    private fun addMissingDemoDevices(
        snapshot: DataSnapshot
    ) {

        createDefaultDevices()
            .forEach {
                    device ->


                if (
                    !snapshot
                        .child(
                            device.id
                        )
                        .exists()
                ) {

                    devicesRef
                        .child(
                            device.id
                        )
                        .setValue(
                            device
                        )
                }
            }
    }


    private fun createDefaultDevices():
            List<SmartDevice> {

        return listOf(


            /*
             LIGHT
            */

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
                    3,

                scheduleEnabled =
                    false,

                scheduleOnHour =
                    18,

                scheduleOnMinute =
                    0,

                scheduleOffHour =
                    23,

                scheduleOffMinute =
                    0
            ),


            /*
             OUTLET
            */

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


            /*
             IRON
            */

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


            /*
             CAMERA
            */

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


            /*
             MULTI-SWITCH
            */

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


                        "switch1"
                                to
                                SwitchChannel(
                                    id =
                                        "switch1",

                                    name =
                                        "Bedroom Light",

                                    status =
                                        "OFF"
                                ),


                        "switch2"
                                to
                                SwitchChannel(
                                    id =
                                        "switch2",

                                    name =
                                        "Bedside Light",

                                    status =
                                        "OFF"
                                ),


                        "switch3"
                                to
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


    /*
     ==========================================================
     CLEAN UP
     ==========================================================
    */

    override fun onDestroy() {

        super.onDestroy()


        /*
         Stop local light scheduler.
        */

        if (
            scheduleStarted
        ) {

            scheduleHandler.removeCallbacks(
                scheduleRunnable
            )
        }


        /*
         Remove Firebase listeners.
        */

        if (
            firebaseListenersStarted
        ) {

            if (
                ::devicesListener.isInitialized
            ) {

                devicesRef.removeEventListener(
                    devicesListener
                )
            }


            if (
                ::floorsListener.isInitialized
            ) {

                floorsRef.removeEventListener(
                    floorsListener
                )
            }


            if (
                ::alertsListener.isInitialized
            ) {

                alertsRef.removeEventListener(
                    alertsListener
                )
            }


            if (
                ::usageListener.isInitialized
            ) {

                usageRef.removeEventListener(
                    usageListener
                )
            }
        }
    }
}