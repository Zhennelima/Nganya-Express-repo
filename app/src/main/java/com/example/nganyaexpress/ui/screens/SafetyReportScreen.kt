@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.nganyaexpress.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.nganyaexpress.data.model.*
import com.example.nganyaexpress.data.repository.MatatuRepository
import kotlinx.coroutines.flow.collect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafetyReportScreen(
    modifier: Modifier = Modifier,
    matatuId: String = "",
    driverId: String = "",
    routeId: String = "",
    onReportSubmitted: () -> Unit = {}
) {
    val repository = remember { MatatuRepository() }
    var selectedReportType by remember { mutableStateOf<SafetyReportType?>(null) }
    var selectedSeverity by remember { mutableStateOf<SafetySeverity?>(null) }
    var description by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    
    var matatu by remember { mutableStateOf<Matatu?>(null) }
    var driver by remember { mutableStateOf<Driver?>(null) }
    var route by remember { mutableStateOf<Route?>(null) }

    // Load matatu, driver, and route data
    LaunchedEffect(matatuId, driverId, routeId) {
        if (matatuId.isNotEmpty()) {
            repository.getMatatusForRoute("").collect { matatus ->
                matatu = matatus.find { it.id == matatuId }
            }
        }
        if (driverId.isNotEmpty()) {
            repository.getDriverById(driverId).collect { driverData ->
                driver = driverData
            }
        }
        if (routeId.isNotEmpty()) {
            repository.getRouteById(routeId).collect { routeData ->
                route = routeData
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = "Safety Report",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Safety Report",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Report any safety concerns or incidents during your ride. Your report helps improve safety for all passengers.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Trip Information
        if (matatu != null || driver != null || route != null) {
            item {
                Text(
                    text = "Trip Information",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        if (route != null) {
                            TripInfoRow(
                                icon = Icons.Default.Route,
                                label = "Route",
                                value = "Route ${route!!.number}: ${route!!.name}"
                            )
                        }
                        if (driver != null) {
                            TripInfoRow(
                                icon = Icons.Default.Person,
                                label = "Driver",
                                value = driver!!.name
                            )
                        }
                        if (matatu != null) {
                            TripInfoRow(
                                icon = Icons.Default.DirectionsBus,
                                label = "Vehicle",
                                value = matatu!!.licensePlate ?: "Unknown"
                            )
                        }
                    }
                }
            }
        }

        // Report Type Selection
        item {
            Text(
                text = "What happened?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    SafetyReportType.values().forEach { reportType ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = selectedReportType == reportType,
                                    onClick = { selectedReportType = reportType }
                                )
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedReportType == reportType,
                                onClick = { selectedReportType = reportType }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = getReportTypeDisplayName(reportType),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = getReportTypeDescription(reportType),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Severity Selection
        item {
            Text(
                text = "Severity Level",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    SafetySeverity.values().forEach { severity ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = selectedSeverity == severity,
                                    onClick = { selectedSeverity = severity }
                                )
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedSeverity == severity,
                                onClick = { selectedSeverity = severity }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = getSeverityDisplayName(severity),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = getSeverityDescription(severity),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Description
        item {
            Text(
                text = "Additional Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Describe what happened") },
                placeholder = { Text("Provide more details about the incident...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
            )
        }

        // Submit Button
        item {
            Button(
                onClick = {
                    if (selectedReportType != null && selectedSeverity != null) {
                        isSubmitting = true
                        // Create mock location for the report
                        val mockLocation = MatatuLocation(
                            matatuId = matatuId,
                            latitude = -1.2921, // Nairobi coordinates
                            longitude = 36.8219,
                            speed = 0.0,
                            direction = 0.0
                        )
                        
                        val report = SafetyReport(
                            reporterId = "user123", // Mock user ID
                            matatuId = matatuId,
                            driverId = driverId,
                            routeId = routeId,
                            reportType = selectedReportType!!,
                            description = description,
                            severity = selectedSeverity!!,
                            location = mockLocation
                        )
                        
                        // Submit report
                        // In a real app, this would be handled with proper coroutines
                        showSuccessDialog = true
                        isSubmitting = false
                    }
                },
                enabled = selectedReportType != null && selectedSeverity != null && !isSubmitting,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Submit Safety Report")
            }
        }
    }

    // Success Dialog
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = {
                Text("Report Submitted")
            },
            text = {
                Text("Thank you for your report. We take safety seriously and will investigate this matter promptly.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSuccessDialog = false
                        onReportSubmitted()
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun TripInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(80.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )
    }
}

private fun getReportTypeDisplayName(type: SafetyReportType): String {
    return when (type) {
        SafetyReportType.SPEEDING -> "Speeding"
        SafetyReportType.RECKLESS_DRIVING -> "Reckless Driving"
        SafetyReportType.OVERLOADING -> "Overloading"
        SafetyReportType.HARASSMENT -> "Harassment"
        SafetyReportType.THEFT -> "Theft"
        SafetyReportType.ACCIDENT -> "Accident"
        SafetyReportType.BREAKDOWN -> "Vehicle Breakdown"
        SafetyReportType.OTHER -> "Other"
    }
}

private fun getReportTypeDescription(type: SafetyReportType): String {
    return when (type) {
        SafetyReportType.SPEEDING -> "Driver was driving above speed limit"
        SafetyReportType.RECKLESS_DRIVING -> "Dangerous driving behavior"
        SafetyReportType.OVERLOADING -> "Vehicle carrying more passengers than capacity"
        SafetyReportType.HARASSMENT -> "Inappropriate behavior towards passengers"
        SafetyReportType.THEFT -> "Theft or attempted theft"
        SafetyReportType.ACCIDENT -> "Vehicle accident or collision"
        SafetyReportType.BREAKDOWN -> "Vehicle mechanical failure"
        SafetyReportType.OTHER -> "Other safety concern"
    }
}

private fun getSeverityDisplayName(severity: SafetySeverity): String {
    return when (severity) {
        SafetySeverity.LOW -> "Low"
        SafetySeverity.MEDIUM -> "Medium"
        SafetySeverity.HIGH -> "High"
        SafetySeverity.CRITICAL -> "Critical"
    }
}

private fun getSeverityDescription(severity: SafetySeverity): String {
    return when (severity) {
        SafetySeverity.LOW -> "Minor issue, no immediate danger"
        SafetySeverity.MEDIUM -> "Concerning but manageable"
        SafetySeverity.HIGH -> "Serious safety concern"
        SafetySeverity.CRITICAL -> "Immediate danger or emergency"
    }
}
