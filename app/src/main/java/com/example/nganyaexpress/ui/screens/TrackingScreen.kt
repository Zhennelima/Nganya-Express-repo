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
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.example.nganyaexpress.data.model.*
import com.example.nganyaexpress.data.repository.MatatuRepository
import com.example.nganyaexpress.ui.components.*
import kotlinx.coroutines.flow.collect
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackingScreen(
    modifier: Modifier = Modifier,
    routeId: String = "",
    onNavigateToDriverProfile: (String) -> Unit = {},
    onNavigateToSafetyReport: (String, String, String) -> Unit = { _, _, _ -> },
    onNavigateToRating: (String, String, String) -> Unit = { _, _, _ -> }
) {
    val repository = remember { MatatuRepository() }
    var selectedRoute by remember { mutableStateOf<Route?>(null) }
    var matatus by remember { mutableStateOf<List<Matatu>>(emptyList()) }
    var matatuLocations by remember { mutableStateOf<Map<String, MatatuLocation>>(emptyMap()) }
    var selectedStop by remember { mutableStateOf<RouteStop?>(null) }
    var arrivalPredictions by remember { mutableStateOf<List<ArrivalPrediction>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var drivers by remember { mutableStateOf<Map<String, Driver>>(emptyMap()) }
    var safetyAlerts by remember { mutableStateOf<List<SafetyReport>>(emptyList()) }

    // Load route data
    LaunchedEffect(routeId) {
        if (routeId.isNotEmpty()) {
            repository.getRouteById(routeId).collect { route ->
                selectedRoute = route
                if (route != null) {
                    selectedStop = route.stops.firstOrNull()
                }
            }
        }
    }

    // Initial camera position (Nairobi CBD approx)
    val nairobi = remember { LatLng(-1.286389, 36.817223) }
    val cameraPositionState: CameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(nairobi, 12f)
    }

    // Load matatus for the route
    LaunchedEffect(selectedRoute) {
        selectedRoute?.let { route ->
            repository.getMatatusForRoute(route.number).collect { routeMatatus ->
                matatus = routeMatatus
                isLoading = false
            }
        }
    }

    // Load matatu locations
    LaunchedEffect(Unit) {
        repository.getMatatuLocations().collect { locations ->
            matatuLocations = locations
        }
    }

    // Load arrival predictions
    LaunchedEffect(selectedStop) {
        selectedStop?.let { stop ->
            repository.getArrivalPredictions(stop.id).collect { predictions ->
                arrivalPredictions = predictions
            }
        }
    }

    // Load driver information
    LaunchedEffect(matatus) {
        val driverIds = matatus.mapNotNull { it.driverId }.distinct()
        driverIds.forEach { driverId ->
            repository.getDriverById(driverId).collect { driver ->
                if (driver != null) {
                    drivers = drivers + (driverId to driver)
                }
            }
        }
    }

    // Load safety alerts
    LaunchedEffect(Unit) {
        repository.getSafetyAlerts().collect { alerts ->
            safetyAlerts = alerts
        }
    }

    // Start real-time updates
    LaunchedEffect(Unit) {
        repository.startRealTimeUpdates().collect {
            // Updates are handled by the location flow
        }
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Map section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .padding(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            GoogleMap(
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(zoomControlsEnabled = false),
                properties = MapProperties(isMyLocationEnabled = false) // enable after runtime permission
            ) {
                // Plot matatu markers
                matatus.forEach { matatu ->
                    val loc = matatuLocations[matatu.id]
                    if (loc != null) {
                        Marker(
                            position = LatLng(loc.latitude, loc.longitude),
                            title = matatu.operator,
                            snippet = "Speed: ${loc.speed.toInt()} km/h"
                        )
                    }
                }

                // Plot selected stop
                selectedStop?.let { stop ->
                    Marker(
                        position = LatLng(stop.latitude, stop.longitude),
                        title = stop.name,
                        snippet = "Stop #${stop.sequence}"
                    )
                }
            }
        }

        // Header
        if (selectedRoute != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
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
                        Column {
                            Text(
                                text = "Route ${selectedRoute!!.number}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = selectedRoute!!.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "KES ${selectedRoute!!.fare}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Stop Selection
        if (selectedRoute != null) {
            Text(
                text = "Select Stop",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyColumn(
                modifier = Modifier.height(120.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(selectedRoute!!.stops) { stop ->
                    StopCard(
                        stop = stop,
                        isSelected = selectedStop?.id == stop.id,
                        onClick = { selectedStop = stop }
                    )
                }
            }
        }

        // Safety Alerts
        if (safetyAlerts.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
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
                            contentDescription = "Safety Alert",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Safety Alert",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "There are ${safetyAlerts.size} active safety reports on this route. Please be cautious.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Real-time Matatus
        if (matatus.isNotEmpty()) {
            Text(
                text = "Live Matatus",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
            )
            
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(matatus) { matatu ->
                    val location = matatuLocations[matatu.id]
                    val driver = matatu.driverId?.let { drivers[it] }
                    MatatuCard(
                        matatu = matatu,
                        location = location,
                        driver = driver,
                        onClick = { /* Show matatu details */ },
                        onDriverClick = { driverId ->
                            if (driverId != null) {
                                onNavigateToDriverProfile(driverId)
                            }
                        },
                        onSafetyReport = { matatuId, driverId ->
                            onNavigateToSafetyReport(matatuId, driverId, routeId)
                        },
                        onRating = { matatuId, driverId ->
                            onNavigateToRating(matatuId, driverId, routeId)
                        }
                    )
                }
            }
        } else if (!isLoading) {
            EmptyState(
                title = "No Matatus Available",
                description = "No matatus are currently running on this route. Check back later.",
                icon = Icons.Default.Info
            )
        }

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
fun StopCard(
    stop: RouteStop,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
            ) {
                Text(
                    text = stop.sequence.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Text(
                text = stop.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
fun MatatuCard(
    matatu: Matatu,
    location: MatatuLocation?,
    driver: Driver?,
    onClick: () -> Unit,
    onDriverClick: (String?) -> Unit = {},
    onSafetyReport: (String, String) -> Unit = { _, _ -> },
    onRating: (String, String) -> Unit = { _, _ -> },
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
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (matatu.isAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ) {
                        Text(
                            text = matatu.routeNumber,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (matatu.isAvailable) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Column {
                        Text(
                            text = matatu.operator,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (matatu.isAvailable) "Available" else "Not Available",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (matatu.isAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }
                }
                
                if (location != null) {
                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "${location.speed.toInt()} km/h",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Speed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Driver Information
            if (driver != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Driver",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = driver.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Rating",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format("%.1f", driver.rating),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Vehicle Information
            if (matatu.licensePlate != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.DirectionsBus,
                        contentDescription = "Vehicle",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${matatu.licensePlate} • ${matatu.vehicleModel ?: "Unknown Model"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Passenger count
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.People,
                    contentDescription = "Passengers",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${matatu.currentPassengers}/${matatu.capacity} passengers",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            
            if (location != null) {
                Spacer(modifier = Modifier.height(4.dp))
                
                // Last updated
                val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                Text(
                    text = "Last updated: ${timeFormat.format(Date(location.timestamp))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onDriverClick(matatu.driverId) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Driver Profile",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Driver", style = MaterialTheme.typography.bodySmall)
                }
                
                OutlinedButton(
                    onClick = { onSafetyReport(matatu.id, matatu.driverId ?: "") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Report,
                        contentDescription = "Report Issue",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Report", style = MaterialTheme.typography.bodySmall)
                }
                
                OutlinedButton(
                    onClick = { onRating(matatu.id, matatu.driverId ?: "") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = "Rate",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Rate", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
