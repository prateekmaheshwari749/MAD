package com.queueeasy.app.ui.customer

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.queueeasy.app.navigation.Screen
import com.queueeasy.app.viewmodel.AuthViewModel
import com.queueeasy.app.viewmodel.CustomerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessDetailScreen(
    businessId: String,
    navController: NavHostController,
    viewModel: CustomerViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val business by viewModel.businessDetails.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    
    LaunchedEffect(businessId) {
        viewModel.loadBusinessDetails(businessId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(business?.name ?: "Business Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        business?.let { b ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                AsyncImage(
                    model = b.imageUrl.ifEmpty { "https://via.placeholder.com/400x200" },
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentScale = ContentScale.Crop
                )
                
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = b.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(text = b.category, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = b.description, style = MaterialTheme.typography.bodyMedium)
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        InfoItem("Currently Serving", "#${b.currentToken}")
                        InfoItem("Waiting", "${b.totalTokens - b.currentToken}")
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    val waitTime = (b.totalTokens - b.currentToken) * b.averageServiceTime
                    Text(
                        text = "Estimated Waiting Time: ~$waitTime min",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    Spacer(modifier = Modifier.weight(1f))
                    
                    Button(
                        onClick = {
                            currentUser?.let { user ->
                                viewModel.joinQueue(b.businessId, user.uid, user.name) { entry, error ->
                                    if (entry != null) {
                                        navController.navigate(Screen.MyQueue.route)
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = b.isOpen
                    ) {
                        Text(text = if (b.isOpen) "JOIN QUEUE" else "CLOSED")
                    }
                }
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}

@Composable
fun InfoItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.bodySmall)
        Text(text = value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    }
}
