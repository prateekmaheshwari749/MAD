package com.queueeasy.app.ui.customer

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.queueeasy.app.ui.components.CustomerBottomNavBar
import com.queueeasy.app.data.model.Business
import com.queueeasy.app.data.model.QueueEntry
import com.queueeasy.app.viewmodel.AuthViewModel
import com.queueeasy.app.viewmodel.CustomerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyQueueScreen(
    navController: NavHostController, 
    viewModel: CustomerViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val userId = currentUser?.uid ?: ""
    val activeQueue by viewModel.activeQueue.collectAsState()
    
    val businessDetails by viewModel.businessDetails.collectAsState()
    
    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            viewModel.observeActiveQueue(userId)
        }
    }

    LaunchedEffect(activeQueue) {
        activeQueue?.let {
            viewModel.loadBusinessDetails(it.businessId)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My Queue") })
        },
        bottomBar = { CustomerBottomNavBar(navController) }
    ) { padding ->
        activeQueue?.let { entry ->
            val b = businessDetails
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "YOUR TOKEN", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "#${entry.tokenNumber}",
                    style = MaterialTheme.typography.headlineLarge,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "CURRENTLY SERVING", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "#${b?.currentToken ?: "..."}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                val ahead = if (b != null) (entry.tokenNumber - b.currentToken - 1).coerceAtLeast(0) else "..."
                val waitTime = if (b != null) (ahead as Int) * b.averageServiceTime else "..."
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    QueueStatusItem("PEOPLE AHEAD", ahead.toString())
                    QueueStatusItem("ESTIMATED WAIT", "$waitTime MIN")
                }
                
                Spacer(modifier = Modifier.height(48.dp))
                
                if (b != null && entry.tokenNumber == b.currentToken) {
                    Text(
                        text = "IT'S YOUR TURN!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.Bold
                    )
                    Text("Please proceed to the counter.")
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                OutlinedButton(
                    onClick = { viewModel.cancelQueue(entry.queueId) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.Close, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("CANCEL QUEUE")
                }
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🎫", fontSize = 64.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text("You haven't joined any queue.")
                TextButton(onClick = { navController.popBackStack() }) {
                    Text("Find a business")
                }
            }
        }
    }
}

@Composable
fun QueueStatusItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.bodySmall)
        Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}
