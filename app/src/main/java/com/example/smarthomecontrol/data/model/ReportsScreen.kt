package com.example.smarthomecontrol.ui.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smarthomecontrol.data.model.SafetyAlert
import com.example.smarthomecontrol.data.model.SmartDevice
import com.example.smarthomecontrol.data.model.UsageRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun ReportsScreen(
    usageRecords: List<UsageRecord>,
    devices: List<SmartDevice>,
    alerts: List<SafetyAlert>,
    onBack: () -> Unit
) {

    val onEvents =
        usageRecords.count {
            it.action == "ON" ||
                    it.action == "SWITCH_ON"
        }

    val offEvents =
        usageRecords.count {
            it.action == "OFF" ||
                    it.action == "SWITCH_OFF"
        }

    val errorEvents =
        usageRecords.count {
            it.action == "ERROR"
        }

    val disconnectEvents =
        usageRecords.count {
            it.action == "DISCONNECTED"
        }

    val usageByDevice =
        usageRecords
            .groupBy { it.deviceName }
            .mapValues { it.value.size }
            .toList()
            .sortedByDescending { it.second }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        item {

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("← BACK TO DASHBOARD")
            }
        }


        item {

            Text(
                text = "Usage Reports",
                style =
                    MaterialTheme.typography.headlineMedium
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text =
                    "Realtime smart-home activity summary"
            )
        }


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
                        text = "System Summary",
                        style =
                            MaterialTheme.typography.titleLarge
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        "Registered Devices: ${devices.size}"
                    )

                    Text(
                        "Usage Events: ${usageRecords.size}"
                    )

                    Text(
                        "ON Events: $onEvents"
                    )

                    Text(
                        "OFF Events: $offEvents"
                    )

                    Text(
                        "Error Events: $errorEvents"
                    )

                    Text(
                        "Disconnected Events: $disconnectEvents"
                    )

                    Text(
                        "Safety Alerts: ${alerts.size}"
                    )
                }
            }
        }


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
                        text = "Usage by Device",
                        style =
                            MaterialTheme.typography.titleLarge
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    if (
                        usageByDevice.isEmpty()
                    ) {

                        Text(
                            "No usage activity recorded yet."
                        )

                    } else {

                        usageByDevice.forEach {
                                (deviceName, count) ->

                            Text(
                                text =
                                    "$deviceName — $count event(s)"
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(6.dp)
                            )
                        }
                    }
                }
            }
        }


        item {

            Text(
                text = "Recent Activity",
                style =
                    MaterialTheme.typography.headlineSmall
            )
        }


        if (
            usageRecords.isEmpty()
        ) {

            item {

                Card(
                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Text(
                        text =
                            "Use some devices to generate usage records.",
                        modifier =
                            Modifier.padding(20.dp)
                    )
                }
            }

        } else {

            items(
                items =
                    usageRecords.take(25),

                key = {
                    it.id
                }
            ) { record ->

                UsageRecordCard(
                    record =
                        record
                )
            }
        }


        item {

            Spacer(
                modifier =
                    Modifier.height(40.dp)
            )
        }
    }
}


@Composable
private fun UsageRecordCard(
    record: UsageRecord
) {

    Card(
        modifier =
            Modifier.fillMaxWidth()
    ) {

        Column(
            modifier =
                Modifier.padding(16.dp)
        ) {

            Text(
                text =
                    record.deviceName,
                style =
                    MaterialTheme.typography.titleMedium
            )

            Spacer(
                modifier =
                    Modifier.height(6.dp)
            )

            Text(
                text =
                    "Type: ${record.deviceType}"
            )

            Text(
                text =
                    "Action: ${record.action}"
            )

            if (
                record.details.isNotBlank()
            ) {

                Text(
                    text =
                        record.details
                )
            }

            Text(
                text =
                    "Source: ${record.source}"
            )

            Spacer(
                modifier =
                    Modifier.height(6.dp)
            )

            Text(
                text =
                    formatDateTime(
                        record.timestamp
                    ),

                style =
                    MaterialTheme.typography.bodySmall
            )
        }
    }
}


private fun formatDateTime(
    timestamp: Long
): String {

    if (
        timestamp <= 0L
    ) {

        return "-"
    }

    val formatter =
        SimpleDateFormat(
            "dd MMM yyyy  hh:mm:ss a",
            Locale.getDefault()
        )

    return formatter.format(
        Date(timestamp)
    )
}