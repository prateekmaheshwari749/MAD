package com.queueeasy.app.ui.owner

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.queueeasy.app.ui.components.OwnerBottomNavBar
import com.queueeasy.app.data.model.QueueStatus
import com.queueeasy.app.navigation.Screen
import com.queueeasy.app.viewmodel.AuthViewModel
import com.queueeasy.app.viewmodel.OwnerViewModel

import com.queueeasy.app.utils.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerDashboardScreen(
    navController: NavHostController, 
    viewModel: OwnerViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val ownerId = currentUser?.uid ?: ""
    val business by viewModel.business.collectAsState()
    val waitingCustomers by viewModel.waitingCustomers.collectAsState()
    val servingCustomer by viewModel.servingCustomer.collectAsState()

    LaunchedEffect(ownerId) {
        if (ownerId.isNotEmpty()) {
            viewModel.loadOwnerBusiness(ownerId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(business?.name ?: "Owner Dashboard") },
                actions = {
                    Switch(
                        checked = business?.isOpen ?: false,
                        onCheckedChange = { viewModel.toggleQueueStatus(it) }
                    )
                }
            )
        },
        bottomBar = { OwnerBottomNavBar(navController) }
    ) { padding ->
        business?.let { b ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "CURRENTLY SERVING", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = if (servingCustomer != null) "#${servingCustomer?.tokenNumber}" else "None",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (servingCustomer != null) {
                            Text(text = servingCustomer?.userName ?: "", style = MaterialTheme.typography.titleMedium)
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            DashboardInfoItem("WAITING", "${waitingCustomers.size}")
                            DashboardInfoItem("TOTAL TODAY", "${b.totalTokens}")
                        }

                        if (servingCustomer != null) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.completeCustomer(servingCustomer!!.queueId) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                                ) {
                                    Text("Complete")
                                }
                                OutlinedButton(
                                    onClick = { viewModel.skipCustomer(servingCustomer!!.queueId) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Skip")
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.callNext() },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = MaterialTheme.shapes.medium,
                    enabled = waitingCustomers.isNotEmpty()
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("CALL NEXT CUSTOMER")
                }

                Spacer(modifier = Modifier.height(24.dp))
                
                Text(text = "Waiting List", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(waitingCustomers) { customer ->
                        CustomerItem(customer) { status ->
                            if (status == QueueStatus.SKIPPED) viewModel.skipCustomer(customer.queueId)
                            else viewModel.updateQueueStatus(customer.queueId, status)
                        }
                    }
                }
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🏪", style = MaterialTheme.typography.headlineLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Text("No business registered.")
                Button(onClick = { navController.navigate(Screen.BusinessSetup.route) }) {
                    Text("Create Business")
                }
            }
        }
    }
}

@Composable
fun CustomerItem(customer: com.queueeasy.app.data.model.QueueEntry, onAction: (QueueStatus) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "#${customer.tokenNumber}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = customer.userName, style = MaterialTheme.typography.bodyLarge)
                Text(text = "Joined ${TimeUtils.getRelativeTime(customer.createdAt)}", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = { onAction(QueueStatus.SKIPPED) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Skip", tint = Color.Gray)
            }
        }
    }
}

@Composable
fun DashboardInfoItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.bodySmall)
        Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}
