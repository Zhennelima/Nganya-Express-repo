@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.nganyaexpress.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nganyaexpress.ui.theme.LocalThemeController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    onNavigateToSafetyDashboard: () -> Unit = {}
) {
    val themeController = LocalThemeController.current
    var notificationsEnabled by remember { mutableStateOf(true) }
    var locationEnabled by remember { mutableStateOf(true) }
    val darkMode = themeController.isDark
    var autoRefresh by remember { mutableStateOf(true) }
    var refreshInterval by remember { mutableStateOf(30) }
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            SettingsSection(
                title = "Notifications",
                items = listOf(
                    SettingsItem(
                        title = "Push Notifications",
                        subtitle = "Get notified about matatu arrivals",
                        icon = Icons.Default.Notifications,
                        trailing = {
                            Switch(
                                checked = notificationsEnabled,
                                onCheckedChange = {
                                    notificationsEnabled = it
                                    LaunchedEffect(notificationsEnabled) {
                                        snackbarHostState.showSnackbar(
                                            if (notificationsEnabled) "Notifications enabled" else "Notifications disabled"
                                        )
                                    }
                                }
                            )
                        }
                    ),
                    SettingsItem(
                        title = "Arrival Alerts",
                        subtitle = "Alert when your matatu is nearby",
                        icon = Icons.Default.Info,
                        trailing = {
                            Switch(
                                checked = notificationsEnabled,
                                onCheckedChange = {
                                    notificationsEnabled = it
                                    LaunchedEffect(notificationsEnabled) {
                                        snackbarHostState.showSnackbar(
                                            if (notificationsEnabled) "Arrival alerts enabled" else "Arrival alerts disabled"
                                        )
                                    }
                                }
                            )
                        }
                    )
                )
            )
        }

        item {
            SettingsSection(
                title = "Location & Tracking",
                items = listOf(
                    SettingsItem(
                        title = "Location Services",
                        subtitle = "Allow app to access your location",
                        icon = Icons.Default.LocationOn,
                        trailing = {
                            Switch(
                                checked = locationEnabled,
                                onCheckedChange = {
                                    locationEnabled = it
                                    LaunchedEffect(locationEnabled) {
                                        snackbarHostState.showSnackbar(
                                            if (locationEnabled) "Location enabled" else "Location disabled"
                                        )
                                    }
                                }
                            )
                        }
                    ),
                    SettingsItem(
                        title = "Auto Refresh",
                        subtitle = "Automatically update matatu positions",
                        icon = Icons.Default.Refresh,
                        trailing = {
                            Switch(
                                checked = autoRefresh,
                                onCheckedChange = {
                                    autoRefresh = it
                                    LaunchedEffect(autoRefresh) {
                                        snackbarHostState.showSnackbar(
                                            if (autoRefresh) "Auto refresh enabled" else "Auto refresh disabled"
                                        )
                                    }
                                }
                            )
                        }
                    )
                )
            )
        }

        item {
            SettingsSection(
                title = "Appearance",
                items = listOf(
                    SettingsItem(
                        title = "Dark Mode",
                        subtitle = "Use dark theme",
                        icon = Icons.Default.Info,
                        trailing = {
                            Switch(
                                checked = darkMode,
                                onCheckedChange = { themeController.setDark(it) }
                            )
                        }
                    )
                )
            )
        }

        item {
            SettingsSection(
                title = "Safety & Security",
                items = listOf(
                    SettingsItem(
                        title = "Safety Dashboard",
                        subtitle = "View safety reports and driver performance",
                        icon = Icons.Default.Info,
                        onClick = onNavigateToSafetyDashboard
                    ),
                    SettingsItem(
                        title = "Emergency Contacts",
                        subtitle = "Manage emergency contact information",
                        icon = Icons.Default.Info,
                        onClick = { /* Open emergency contacts */ }
                    )
                )
            )
        }

        item {
            SettingsSection(
                title = "Data & Privacy",
                items = listOf(
                    SettingsItem(
                        title = "Privacy Policy",
                        subtitle = "Read our privacy policy",
                        icon = Icons.Default.Info,
                        onClick = {
                            LaunchedEffect(Unit) {
                                snackbarHostState.showSnackbar("Opening Privacy Policy...")
                            }
                        }
                    ),
                    SettingsItem(
                        title = "Terms of Service",
                        subtitle = "Read our terms of service",
                        icon = Icons.Default.Info,
                        onClick = {
                            LaunchedEffect(Unit) {
                                snackbarHostState.showSnackbar("Opening Terms of Service...")
                            }
                        }
                    ),
                    SettingsItem(
                        title = "Clear Cache",
                        subtitle = "Clear app cache and data",
                        icon = Icons.Default.Info,
                        onClick = {
                            LaunchedEffect(Unit) {
                                snackbarHostState.showSnackbar("Cache cleared")
                            }
                        }
                    )
                )
            )
        }

        item {
            SettingsSection(
                title = "About",
                items = listOf(
                    SettingsItem(
                        title = "App Version",
                        subtitle = "1.0.0",
                        icon = Icons.Default.Info,
                        onClick = { /* Show version info */ }
                    ),
                    SettingsItem(
                        title = "Contact Support",
                        subtitle = "Get help with the app",
                        icon = Icons.Default.Info,
                        onClick = {
                            LaunchedEffect(Unit) {
                                snackbarHostState.showSnackbar("Opening support...")
                            }
                        }
                    ),
                    SettingsItem(
                        title = "Rate App",
                        subtitle = "Rate us on Google Play",
                        icon = Icons.Default.Star,
                        onClick = {
                            LaunchedEffect(Unit) {
                                snackbarHostState.showSnackbar("Opening Play Store...")
                            }
                        }
                    )
                )
            )
        }

        item {
            // App Info Card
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
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "NganyaExpress",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "NganyaExpress",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Text(
                        text = "Making your commute easier",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Version 1.0.0",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
    }
}

@Composable
fun SettingsSection(
    title: String,
    items: List<SettingsItem>
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column {
                items.forEachIndexed { index, item ->
                    SettingsItemRow(
                        item = item,
                        showDivider = index < items.size - 1
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsItemRow(
    item: SettingsItem,
    showDivider: Boolean
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            
            if (item.trailing != null) {
                item.trailing()
            } else if (item.onClick != null) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = "Navigate",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
        
        if (showDivider) {
            Divider(
                modifier = Modifier.padding(start = 56.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
        }
    }
}

data class SettingsItem(
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val trailing: (@Composable () -> Unit)? = null,
    val onClick: (() -> Unit)? = null
)
