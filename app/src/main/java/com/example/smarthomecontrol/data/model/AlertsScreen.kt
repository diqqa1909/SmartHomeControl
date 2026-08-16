package com.example.smarthomecontrol.ui.alerts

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smarthomecontrol.data.model.SafetyAlert
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun AlertsScreen(
    alerts: List<SafetyAlert>,
    onBack: () -> Unit,
    onMarkAsRead: (SafetyAlert) -> Unit
) {

    val unreadCount =
        alerts.count {
            !it.read
        }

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
                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Text(
                    "← BACK TO DASHBOARD"
                )
            }
        }


        item {

            Text(
                text = "Safety Alerts",
                style =
                    MaterialTheme.typography.headlineMedium
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text =
                    "${alerts.size} alert(s) • $unreadCount unread"
            )
        }


        if (
            alerts.isEmpty()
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
                                "No safety alerts have been generated."
                        )

                        Spacer(
                            modifier =
                                Modifier.height(6.dp)
                        )

                        Text(
                            text =
                                "A safety alert will appear here when the backend performs an automatic safety cutoff."
                        )
                    }
                }
            }

        } else {

            items(
                items = alerts,
                key = {
                    it.id
                }
            ) { alert ->

                AlertCard(
                    alert = alert,
                    onMarkAsRead = {
                        onMarkAsRead(
                            alert
                        )
                    }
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
private fun AlertCard(
    alert: SafetyAlert,
    onMarkAsRead: () -> Unit
) {

    Card(
        modifier =
            Modifier.fillMaxWidth()
    ) {

        Column(
            modifier =
                Modifier.padding(18.dp)
        ) {

            Text(
                text =
                    if (
                        alert.read
                    ) {
                        "READ"
                    } else {
                        "NEW ALERT"
                    },

                style =
                    MaterialTheme.typography.labelLarge
            )


            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )


            Text(
                text =
                    alert.title,
                style =
                    MaterialTheme.typography.titleLarge
            )


            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )


            Text(
                text =
                    "Severity: ${alert.severity}"
            )

            Text(
                text =
                    "Device: ${alert.deviceName}"
            )

            Text(
                text =
                    "Type: ${alert.type}"
            )


            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )


            Text(
                text =
                    alert.message
            )


            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )


            Text(
                text =
                    formatDateTime(
                        alert.timestamp
                    ),

                style =
                    MaterialTheme.typography.bodySmall
            )


            if (
                !alert.read
            ) {

                Spacer(
                    modifier =
                        Modifier.height(14.dp)
                )

                Button(
                    onClick =
                        onMarkAsRead,

                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Text(
                        "MARK AS READ"
                    )
                }
            }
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

    return SimpleDateFormat(
        "dd MMM yyyy  hh:mm:ss a",
        Locale.getDefault()
    ).format(
        Date(timestamp)
    )
}