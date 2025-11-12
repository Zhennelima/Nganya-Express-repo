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
import com.example.nganyaexpress.data.model.Route
import com.example.nganyaexpress.data.repository.MatatuRepository
import com.example.nganyaexpress.ui.components.RouteCard


@Composable
fun FavoritesScreen(
    modifier: Modifier = Modifier
) {
    val repository = remember { MatatuRepository() }
    var favoriteRoutes by remember { mutableStateOf<List<Route>>(emptyList()) }
    var recentRoutes by remember { mutableStateOf<List<Route>>(emptyList()) }

    LaunchedEffect(Unit) {
        // Load some mock favorites and recent routes
        repository.getAllRoutes().collect { allRoutes ->
            favoriteRoutes = allRoutes.take(2) // Mock favorites
            recentRoutes = allRoutes.drop(2).take(3) // Mock recent
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "My Favorites",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        if (favoriteRoutes.isEmpty()) {
            item {
                EmptyState(
                    title = "No Favorites Yet",
                    description = "Add routes to your favorites for quick access. Tap the heart icon on any route card.",
                    icon = Icons.Default.FavoriteBorder
                )
            }
        } else {
            items(favoriteRoutes) { route ->
                RouteCard(
                    route = route,
                    onClick = { /* Navigate to tracking */ },
                    showFavorite = true
                )
            }
        }

        item {
            Text(
                text = "Recent Routes",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (recentRoutes.isEmpty()) {
            item {
                        EmptyState(
                    title = "No Recent Routes",
                    description = "Routes you've recently viewed will appear here.",
                            icon = Icons.Default.Info
                )
            }
        } else {
            items(recentRoutes) { route ->
                RouteCard(
                    route = route,
                    onClick = { /* Navigate to tracking */ },
                    showFavorite = true
                )
            }
        }

        item {
            // Quick Actions
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Quick Actions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ActionButton(
                            text = "Clear Favorites",
                            icon = Icons.Default.Clear,
                            onClick = { /* Clear favorites */ }
                        )
                        
                        ActionButton(
                            text = "Clear Recent",
                            icon = Icons.Default.History,
                            onClick = { /* Clear recent */ }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text)
    }
}
