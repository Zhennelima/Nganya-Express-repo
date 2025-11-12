@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.nganyaexpress.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
fun RatingFeedbackScreen(
    modifier: Modifier = Modifier,
    rideId: String = "",
    matatuId: String = "",
    driverId: String = "",
    routeId: String = "",
    onRatingSubmitted: () -> Unit = {}
) {
    val repository = remember { MatatuRepository() }
    
    var driverRating by remember { mutableStateOf(0) }
    var matatuRating by remember { mutableStateOf(0) }
    var cleanlinessRating by remember { mutableStateOf(0) }
    var punctualityRating by remember { mutableStateOf(0) }
    var safetyRating by remember { mutableStateOf(0) }
    var comment by remember { mutableStateOf("") }
    var feedbackType by remember { mutableStateOf<FeedbackType?>(null) }
    var feedbackMessage by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    
    var driver by remember { mutableStateOf<Driver?>(null) }
    var matatu by remember { mutableStateOf<Matatu?>(null) }
    var route by remember { mutableStateOf<Route?>(null) }

    // Load data
    LaunchedEffect(driverId, matatuId, routeId) {
        if (driverId.isNotEmpty()) {
            repository.getDriverById(driverId).collect { driverData ->
                driver = driverData
            }
        }
        if (matatuId.isNotEmpty()) {
            repository.getMatatusForRoute("").collect { matatus ->
                matatu = matatus.find { it.id == matatuId }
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
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Rate & Feedback",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Rate Your Ride",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Help us improve by rating your experience and providing feedback.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Trip Information
        if (driver != null || matatu != null || route != null) {
            item {
                Text(
                    text = "Trip Details",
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
                                icon = Icons.Default.Info,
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
                                icon = Icons.Default.Info,
                                label = "Vehicle",
                                value = matatu!!.licensePlate ?: "Unknown"
                            )
                        }
                    }
                }
            }
        }

        // Driver Rating
        item {
            Text(
                text = "Rate the Driver",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            RatingSection(
                rating = driverRating,
                onRatingChanged = { driverRating = it },
                label = "How was the driver?"
            )
        }

        // Matatu Rating
        item {
            Text(
                text = "Rate the Vehicle",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            RatingSection(
                rating = matatuRating,
                onRatingChanged = { matatuRating = it },
                label = "How was the matatu?"
            )
        }

        // Detailed Ratings
        item {
            Text(
                text = "Detailed Ratings",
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
                    DetailedRatingRow(
                        label = "Cleanliness",
                        rating = cleanlinessRating,
                        onRatingChanged = { cleanlinessRating = it },
                        icon = Icons.Default.Info
                    )
                    
                    DetailedRatingRow(
                        label = "Punctuality",
                        rating = punctualityRating,
                        onRatingChanged = { punctualityRating = it },
                        icon = Icons.Default.Info
                    )
                    
                    DetailedRatingRow(
                        label = "Safety",
                        rating = safetyRating,
                        onRatingChanged = { safetyRating = it },
                        icon = Icons.Default.Info
                    )
                }
            }
        }

        // Comment
        item {
            Text(
                text = "Additional Comments",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Share your experience") },
                placeholder = { Text("Tell us about your ride...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
            )
        }

        // Feedback Type
        item {
            Text(
                text = "Feedback Type",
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
                    FeedbackType.values().forEach { type ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = feedbackType == type,
                                    onClick = { feedbackType = type }
                                )
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = feedbackType == type,
                                onClick = { feedbackType = type }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = getFeedbackTypeDisplayName(type),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Feedback Message
        if (feedbackType != null) {
            item {
                Text(
                    text = "Feedback Message",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                OutlinedTextField(
                    value = feedbackMessage,
                    onValueChange = { feedbackMessage = it },
                    label = { Text("Your feedback") },
                    placeholder = { Text("Share your thoughts...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )
            }
        }

        // Submit Button
        item {
            Button(
                onClick = {
                    if (driverRating > 0 && matatuRating > 0) {
                        isSubmitting = true
                        
                        // Create rating
                        val rating = Rating(
                            userId = "user123", // Mock user ID
                            matatuId = matatuId,
                            driverId = driverId,
                            routeId = routeId,
                            driverRating = driverRating,
                            matatuRating = matatuRating,
                            cleanlinessRating = cleanlinessRating,
                            punctualityRating = punctualityRating,
                            safetyRating = safetyRating,
                            comment = comment.ifEmpty { null },
                            rideId = rideId
                        )
                        
                        // Create feedback if provided
                        if (feedbackType != null && feedbackMessage.isNotEmpty()) {
                            val feedback = Feedback(
                                userId = "user123",
                                matatuId = matatuId,
                                driverId = driverId,
                                routeId = routeId,
                                feedbackType = feedbackType!!,
                                message = feedbackMessage,
                                isAnonymous = false
                            )
                        }
                        
                        showSuccessDialog = true
                        isSubmitting = false
                    }
                },
                enabled = driverRating > 0 && matatuRating > 0 && !isSubmitting,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Submit Rating & Feedback")
            }
        }
    }

    // Success Dialog
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = {
                Text("Thank You!")
            },
            text = {
                Text("Your rating and feedback have been submitted. We appreciate your input!")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSuccessDialog = false
                        onRatingSubmitted()
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun RatingSection(
    rating: Int,
    onRatingChanged: (Int) -> Unit,
    label: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(5) { index ->
                    IconButton(
                        onClick = { onRatingChanged(index + 1) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Star ${index + 1}",
                            tint = if (index < rating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
            if (rating > 0) {
                Text(
                    text = when (rating) {
                        1 -> "Poor"
                        2 -> "Fair"
                        3 -> "Good"
                        4 -> "Very Good"
                        5 -> "Excellent"
                        else -> ""
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun DetailedRatingRow(
    label: String,
    rating: Int,
    onRatingChanged: (Int) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            repeat(5) { index ->
                IconButton(
                    onClick = { onRatingChanged(index + 1) },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Star ${index + 1}",
                        tint = if (index < rating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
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
