@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.nganyaexpress.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nganyaexpress.data.model.*
import com.example.nganyaexpress.data.repository.MatatuRepository
import kotlinx.coroutines.flow.collect
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverProfileScreen(
    modifier: Modifier = Modifier,
    driverId: String = "",
    onNavigateToRating: (String) -> Unit = {},
    onNavigateToSafetyReport: (String) -> Unit = {}
) {
    val repository = remember { MatatuRepository() }
    var driver by remember { mutableStateOf<Driver?>(null) }
    var ratings by remember { mutableStateOf<List<Rating>>(emptyList()) }
    var feedback by remember { mutableStateOf<List<Feedback>>(emptyList()) }
    var safetyReports by remember { mutableStateOf<List<SafetyReport>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(driverId) {
        if (driverId.isNotEmpty()) {
            repository.getDriverById(driverId).collect { driverData ->
                driver = driverData
            }
            repository.getRatingsByDriver(driverId).collect { driverRatings ->
                ratings = driverRatings
            }
            repository.getFeedbackByDriver(driverId).collect { driverFeedback ->
                feedback = driverFeedback
            }
            repository.getSafetyReportsByDriver(driverId).collect { reports ->
                safetyReports = reports
            }
            isLoading = false
        }
    }

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (driver == null) {
        EmptyState(
            title = "Driver Not Found",
            description = "The requested driver profile could not be found.",
            icon = Icons.Default.Person
        )
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Driver Header
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Profile Picture Placeholder
                        Surface(
                            modifier = Modifier.size(80.dp),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Box(
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = "Driver Photo",
                                    modifier = Modifier.size(40.dp),
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = driver!!.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        
                        Text(
                            text = "License: ${driver!!.licenseNumber}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Rating Display
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = "Rating",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = String.format("%.1f", driver!!.rating),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = " (${driver!!.totalRides} rides)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            // Driver Stats
            item {
                Text(
                    text = "Driver Statistics",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatItem(
                            icon = Icons.Default.Person,
                            label = "Experience",
                            value = "${driver!!.experience} years"
                        )
                        
                        StatItem(
                            icon = Icons.Default.Info,
                            label = "Safety Score",
                            value = String.format("%.1f", driver!!.safetyScore)
                        )
                        
                        StatItem(
                            icon = Icons.Default.Info,
                            label = "Total Rides",
                            value = "${driver!!.totalRides}"
                        )
                    }
                }
            }

            // Contact Information
            item {
                Text(
                    text = "Contact Information",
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
                        ContactInfoRow(
                            icon = Icons.Default.Phone,
                            label = "Phone",
                            value = driver!!.phoneNumber
                        )
                        
                        ContactInfoRow(
                            icon = Icons.Default.Info,
                            label = "License Number",
                            value = driver!!.licenseNumber
                        )
                        
                        val joinDate = SimpleDateFormat("MMM yyyy", Locale.getDefault())
                            .format(Date(driver!!.joinedDate))
                        ContactInfoRow(
                            icon = Icons.Default.Info,
                            label = "Joined",
                            value = joinDate
                        )
                    }
                }
            }

            // Recent Ratings
            if (ratings.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Ratings",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { /* Show all ratings */ }) {
                            Text("View All")
                        }
                    }
                }

                items(ratings.take(3)) { rating ->
                    RatingCard(
                        rating = rating,
                        onClick = { /* Show rating details */ }
                    )
                }
            }

            // Recent Feedback
            if (feedback.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Feedback",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { /* Show all feedback */ }) {
                            Text("View All")
                        }
                    }
                }

                items(feedback.take(3)) { feedbackItem ->
                    FeedbackCard(
                        feedback = feedbackItem,
                        onClick = { /* Show feedback details */ }
                    )
                }
            }

            // Safety Reports
            if (safetyReports.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Safety Reports",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { /* Show all reports */ }) {
                            Text("View All")
                        }
                    }
                }

                items(safetyReports.take(3)) { report ->
                    SafetyReportCard(
                        report = report,
                        onClick = { /* Show report details */ }
                    )
                }
            }

            // Action Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { onNavigateToRating(driverId) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Rate",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Rate Driver")
                    }
                    
                    OutlinedButton(
                        onClick = { onNavigateToSafetyReport(driverId) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = "Report",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Report Issue")
                    }
                }
            }
        }
    }
}

@Composable
fun StatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun ContactInfoRow(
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
            modifier = Modifier.width(100.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )
    }
}

@Composable
fun RatingCard(
    rating: Rating,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Driver Rating",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(5) { index ->
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Star ${index + 1}",
                            tint = if (index < rating.driverRating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            
            if (rating.comment != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = rating.comment!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                    .format(Date(rating.timestamp)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun FeedbackCard(
    feedback: Feedback,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = getFeedbackTypeDisplayName(feedback.feedbackType),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = when (feedback.feedbackType) {
                        FeedbackType.COMPLIMENT -> MaterialTheme.colorScheme.primaryContainer
                        FeedbackType.COMPLAINT -> MaterialTheme.colorScheme.errorContainer
                        FeedbackType.SUGGESTION -> MaterialTheme.colorScheme.secondaryContainer
                        FeedbackType.GENERAL -> MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Text(
                        text = feedback.feedbackType.name,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = feedback.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                    .format(Date(feedback.timestamp)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun SafetyReportCard(
    report: SafetyReport,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = when (report.severity) {
                SafetySeverity.CRITICAL -> MaterialTheme.colorScheme.errorContainer
                SafetySeverity.HIGH -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                SafetySeverity.MEDIUM -> MaterialTheme.colorScheme.tertiaryContainer
                SafetySeverity.LOW -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = getReportTypeDisplayName(report.reportType),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = when (report.severity) {
                        SafetySeverity.CRITICAL -> MaterialTheme.colorScheme.error
                        SafetySeverity.HIGH -> MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                        SafetySeverity.MEDIUM -> MaterialTheme.colorScheme.tertiary
                        SafetySeverity.LOW -> MaterialTheme.colorScheme.outline
                    }
                ) {
                    Text(
                        text = report.severity.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = report.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
                    .format(Date(report.timestamp)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

private fun getFeedbackTypeDisplayName(type: FeedbackType): String {
    return when (type) {
        FeedbackType.COMPLIMENT -> "Compliment"
        FeedbackType.COMPLAINT -> "Complaint"
        FeedbackType.SUGGESTION -> "Suggestion"
        FeedbackType.GENERAL -> "General Feedback"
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
