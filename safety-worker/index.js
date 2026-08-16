/*
 ================================================================
 SMART HOME BACKEND SAFETY WORKER
 ================================================================

 Responsibilities:

 1. Connect securely to Firebase using Firebase Admin SDK.
 2. Monitor safety-critical IRON devices.
 3. Automatically switch an iron OFF when its maximum
    allowed ON duration is exceeded.
 4. Create a Firebase safety alert.
 5. Enforce automatic LIGHT schedules.
 6. Never override ERROR or DISCONNECTED device states.

 ================================================================
*/


const {
    initializeApp,
    applicationDefault
} = require("firebase-admin/app");


const {
    getDatabase
} = require("firebase-admin/database");


/*
 ================================================================
 CONFIGURATION
 ================================================================

 Replace DATABASE_URL with the SAME Realtime Database URL
 used by your Android application and hardware simulator.
*/

const DATABASE_URL =
    "https://smarthomecontroller-8f61c-default-rtdb.asia-southeast1.firebasedatabase.app/";


/*
 Home timezone used for automatic light schedules.

 If your demonstration home uses another timezone,
 change this value.
*/

const HOME_TIME_ZONE =
    "Asia/Colombo";


/*
 Worker check frequency.

 5000 milliseconds = 5 seconds
*/

const CHECK_INTERVAL_MS =
    5000;


/*
 ================================================================
 FIREBASE INITIALIZATION
 ================================================================

 applicationDefault() reads the credentials from:

 GOOGLE_APPLICATION_CREDENTIALS

 We will set that environment variable in PowerShell.
*/

initializeApp({

    credential:
        applicationDefault(),

    databaseURL:
        DATABASE_URL
});


const database =
    getDatabase();


/*
 Main Firebase references.
*/

const devicesRef =
    database.ref(
        "devices"
    );


const alertsRef =
    database.ref(
        "alerts"
    );


/*
 Prevent two worker cycles from running
 at exactly the same time.
*/

let workerRunning =
    false;


/*
 ================================================================
 START MESSAGE
 ================================================================
*/

console.log(
    ""
);


console.log(
    "============================================================"
);


console.log(
    " SMART HOME BACKEND SAFETY WORKER"
);


console.log(
    "============================================================"
);


console.log(
    `Database: ${DATABASE_URL}`
);


console.log(
    `Timezone: ${HOME_TIME_ZONE}`
);


console.log(
    `Check interval: ${CHECK_INTERVAL_MS / 1000} seconds`
);


console.log(
    ""
);


console.log(
    "Waiting for Firebase..."
);


/*
 ================================================================
 MAIN WORKER CYCLE
 ================================================================
*/

async function runWorkerCycle() {

    /*
     Avoid overlapping worker cycles.
    */

    if (
        workerRunning
    ) {

        return;
    }


    workerRunning =
        true;


    try {

        /*
         Read all devices.
        */

        const snapshot =
            await devicesRef.once(
                "value"
            );


        const devices =
            snapshot.val() || {};


        const deviceEntries =
            Object.entries(
                devices
            );


        /*
         Show successful connection once
         data can be read.
        */

        console.log(
            `[${getLogTime()}] Checking ${deviceEntries.length} device(s)...`
        );


        /*
         Check every device.
        */

        for (
            const [
                deviceId,
                device
            ] of deviceEntries
        ) {

            /*
             ----------------------------------------------------
             IRON SAFETY CHECK
             ----------------------------------------------------
            */

            if (
                device.type ===
                "IRON"
            ) {

                await checkIronSafety(

                    deviceId,
                    device
                );
            }


            /*
             ----------------------------------------------------
             LIGHT SCHEDULE CHECK
             ----------------------------------------------------
            */

            if (
                device.type ===
                "LIGHT"
            ) {

                await checkLightSchedule(

                    deviceId,
                    device
                );
            }
        }

    } catch (
        error
    ) {

        console.error(
            `[${getLogTime()}] Worker error:`,
            error.message
        );

    } finally {

        workerRunning =
            false;
    }
}


/*
 ================================================================
 IRON SAFETY SYSTEM
 ================================================================
*/

async function checkIronSafety(
    deviceId,
    device
) {

    /*
     Only check an iron when it is ON.
    */

    if (
        device.status !==
        "ON"
    ) {

        return;
    }


    /*
     turnedOnAt must exist.
    */

    const turnedOnAt =
        Number(
            device.turnedOnAt || 0
        );


    if (
        turnedOnAt <=
        0
    ) {

        console.log(
            `[${getLogTime()}] WARNING: ${device.name || deviceId} is ON but turnedOnAt is missing.`
        );


        return;
    }


    /*
     Maximum duration in seconds.
    */

    const maximumSeconds =
        Number(
            device.maxOnDurationSeconds || 0
        );


    if (
        maximumSeconds <=
        0
    ) {

        console.log(
            `[${getLogTime()}] WARNING: ${device.name || deviceId} has no valid maximum duration.`
        );


        return;
    }


    /*
     Calculate elapsed time.
    */

    const currentTime =
        Date.now();


    const elapsedMilliseconds =
        currentTime -
        turnedOnAt;


    const maximumMilliseconds =
        maximumSeconds *
        1000;


    const elapsedSeconds =
        Math.floor(
            elapsedMilliseconds /
            1000
        );


    /*
     Show timer status in terminal.
    */

    console.log(
        `[${getLogTime()}] ${device.name || deviceId}: ` +
        `${elapsedSeconds}s / ${maximumSeconds}s`
    );


    /*
     Still inside safe operating time.
    */

    if (
        elapsedMilliseconds <
        maximumMilliseconds
    ) {

        return;
    }


    /*
     ============================================================
     SAFETY LIMIT EXCEEDED
     ============================================================
    */

    console.log(
        ""
    );


    console.log(
        "!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!"
    );


    console.log(
        `SAFETY CUTOFF: ${device.name || deviceId}`
    );


    console.log(
        `Maximum duration of ${maximumSeconds} seconds exceeded.`
    );


    console.log(
        "Automatically switching device OFF."
    );


    console.log(
        "!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!"
    );


    console.log(
        ""
    );


    /*
     Store when automatic cutoff occurred.
    */

    const cutoffTime =
        Date.now();


    /*
     Update iron state.
    */

    await database
        .ref(
            `devices/${deviceId}`
        )
        .update({

            status:
                "OFF",

            turnedOnAt:
                0,

            lastAutoOffAt:
                cutoffTime,

            lastAutoOffReason:
                "MAX_ON_DURATION_EXCEEDED"
        });


    /*
     Create a Firebase alert.
    */

    await createSafetyAlert({

        deviceId:
            deviceId,

        deviceName:
            device.name ||
            deviceId,

        maximumSeconds:
            maximumSeconds,

        timestamp:
            cutoffTime
    });


    console.log(
        `[${getLogTime()}] ${device.name || deviceId} automatically switched OFF.`
    );


    console.log(
        `[${getLogTime()}] Safety alert created in Firebase.`
    );
}


/*
 ================================================================
 CREATE SAFETY ALERT
 ================================================================
*/

async function createSafetyAlert({

    deviceId,
    deviceName,
    maximumSeconds,
    timestamp
}) {

    /*
     Firebase generates a unique ID.
    */

    const newAlertRef =
        alertsRef.push();


    const alertId =
        newAlertRef.key;


    await newAlertRef.set({

        id:
            alertId,

        type:
            "SAFETY_CUTOFF",

        severity:
            "HIGH",

        deviceId:
            deviceId,

        deviceName:
            deviceName,

        title:
            "Safety Cutoff Activated",

        message:
            `${deviceName} exceeded its maximum ON duration of ` +
            `${maximumSeconds} seconds and was automatically switched OFF.`,

        timestamp:
            timestamp,

        read:
            false
    });
}


/*
 ================================================================
 BACKEND LIGHT SCHEDULING
 ================================================================
*/

async function checkLightSchedule(
    deviceId,
    device
) {

    /*
     Schedule must be enabled.
    */

    if (
        device.scheduleEnabled !==
        true
    ) {

        return;
    }


    /*
     Never override fault conditions.
    */

    if (
        device.status ===
        "ERROR" ||

        device.status ===
        "DISCONNECTED"
    ) {

        return;
    }


    /*
     Read configured times.
    */

    const onHour =
        Number(
            device.scheduleOnHour ?? 18
        );


    const onMinute =
        Number(
            device.scheduleOnMinute ?? 0
        );


    const offHour =
        Number(
            device.scheduleOffHour ?? 23
        );


    const offMinute =
        Number(
            device.scheduleOffMinute ?? 0
        );


    /*
     Validate schedule values.
    */

    if (
        onHour < 0 ||
        onHour > 23 ||

        offHour < 0 ||
        offHour > 23 ||

        onMinute < 0 ||
        onMinute > 59 ||

        offMinute < 0 ||
        offMinute > 59
    ) {

        console.log(
            `[${getLogTime()}] Invalid schedule for ${device.name || deviceId}.`
        );


        return;
    }


    /*
     Get current time for HOME_TIME_ZONE.
    */

    const {
        hour,
        minute
    } =
        getCurrentHomeTime();


    const currentMinutes =
        (
            hour *
            60
        ) +
        minute;


    const onMinutes =
        (
            onHour *
            60
        ) +
        onMinute;


    const offMinutes =
        (
            offHour *
            60
        ) +
        offMinute;


    /*
     Calculate whether light should be ON.
    */

    const shouldBeOn =
        isInsideSchedule({

            currentMinutes,
            onMinutes,
            offMinutes
        });


    const requiredStatus =
        shouldBeOn
            ? "ON"
            : "OFF";


    /*
     No database write is needed if
     the current state is already correct.
    */

    if (
        device.status ===
        requiredStatus
    ) {

        return;
    }


    /*
     Update Firebase.
    */

    await database
        .ref(
            `devices/${deviceId}/status`
        )
        .set(
            requiredStatus
        );


    console.log(
        `[${getLogTime()}] LIGHT SCHEDULE: ` +
        `${device.name || deviceId} → ${requiredStatus}`
    );
}


/*
 ================================================================
 DETERMINE WHETHER TIME IS INSIDE SCHEDULE
 ================================================================
*/

function isInsideSchedule({

    currentMinutes,
    onMinutes,
    offMinutes
}) {

    /*
     Same start and stop time:
     treat schedule as OFF.
    */

    if (
        onMinutes ===
        offMinutes
    ) {

        return false;
    }


    /*
     Normal schedule.

     Example:

     ON 18:00
     OFF 23:00
    */

    if (
        onMinutes <
        offMinutes
    ) {

        return (

            currentMinutes >=
            onMinutes &&

            currentMinutes <
            offMinutes
        );
    }


    /*
     Overnight schedule.

     Example:

     ON 18:00
     OFF 06:00
    */

    return (

        currentMinutes >=
        onMinutes ||

        currentMinutes <
        offMinutes
    );
}


/*
 ================================================================
 GET CURRENT TIME IN HOME TIMEZONE
 ================================================================
*/

function getCurrentHomeTime() {

    const formatter =
        new Intl.DateTimeFormat(

            "en-US",

            {
                timeZone:
                    HOME_TIME_ZONE,

                hour:
                    "2-digit",

                minute:
                    "2-digit",

                hourCycle:
                    "h23"
            }
        );


    const parts =
        formatter.formatToParts(
            new Date()
        );


    const hour =
        Number(

            parts.find(
                part =>
                    part.type ===
                    "hour"
            )?.value || 0
        );


    const minute =
        Number(

            parts.find(
                part =>
                    part.type ===
                    "minute"
            )?.value || 0
        );


    return {

        hour,
        minute
    };
}


/*
 ================================================================
 TERMINAL LOG TIME
 ================================================================
*/

function getLogTime() {

    return new Intl
        .DateTimeFormat(

            "en-US",

            {
                timeZone:
                    HOME_TIME_ZONE,

                hour:
                    "2-digit",

                minute:
                    "2-digit",

                second:
                    "2-digit"
            }
        )
        .format(
            new Date()
        );
}


/*
 ================================================================
 START WORKER
 ================================================================
*/


/*
 Run immediately.
*/

runWorkerCycle();


/*
 Then repeat every 5 seconds.
*/

const workerInterval =
    setInterval(

        runWorkerCycle,

        CHECK_INTERVAL_MS
    );


/*
 ================================================================
 CLEAN SHUTDOWN
 ================================================================
*/

process.on(
    "SIGINT",

    () => {

        console.log(
            ""
        );


        console.log(
            "Stopping Smart Home Backend Worker..."
        );


        clearInterval(
            workerInterval
        );


        process.exit(
            0
        );
    }
);