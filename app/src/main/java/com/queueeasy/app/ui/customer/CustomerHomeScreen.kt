package com.queueeasy.app.ui.customer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.queueeasy.app.data.model.Business
import com.queueeasy.app.navigation.Screen
import com.queueeasy.app.ui.components.CustomerBottomNavBar
import com.queueeasy.app.viewmodel.AuthViewModel
import com.queueeasy.app.viewmodel.CustomerViewModel

import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import android.os.Build

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun CustomerHomeScreen(
    navController: NavHostController, 
    viewModel: CustomerViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val businesses by viewModel.businesses.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    
    // Notification Permission
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val permissionState = rememberPermissionState(android.Manifest.permission.POST_NOTIFICATIONS)
        LaunchedEffect(Unit) {
            if (!permissionState.status.isGranted) {
                permissionState.launchPermissionRequest()
            }
        }
    }

    val categories = listOf("All", "Salon", "Clinic", "Restaurant", "Repair", "Service Center", "Other")

    LaunchedEffect(Unit) {
        viewModel.loadBusinesses()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hello, ${currentUser?.name ?: "User"} 👋") }
            )
        },
        bottomBar = { CustomerBottomNavBar(navController) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Search Bar
            OutlinedTextField(
                value = "",
                onValueChange = {},
                placeholder = { Text("Search businesses...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = MaterialTheme.shapes.medium
            )

            // Categories
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { viewModel.loadBusinesses(category) },
                        label = { Text(category) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Nearby Businesses",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp),
                fontWeight = FontWeight.Bold
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (businesses.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No businesses found.")
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(businesses) { business ->
                        BusinessCard(business) {
                            navController.navigate(Screen.BusinessDetails.createRoute(business.businessId))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BusinessCard(business: Business, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = business.imageUrl.ifEmpty { "https://via.placeholder.com/150" },
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = business.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = business.category, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val statusColor = if (business.isOpen) Color(0xFF4CAF50) else Color.Red
                    val statusText = if (business.isOpen) "Open" else "Closed"
                    
                    Box(modifier = Modifier.size(8.dp).padding(4.dp)) // Placeholder for dot
                    Text(text = statusText, color = statusColor, style = MaterialTheme.typography.bodySmall)
                }
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "${business.totalTokens - business.currentToken} waiting", style = MaterialTheme.typography.bodySmall)
                Text(text = "~${(business.totalTokens - business.currentToken) * business.averageServiceTime} min", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
