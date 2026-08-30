package com.queueeasy.app.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.queueeasy.app.data.model.UserRole
import com.queueeasy.app.navigation.Screen
import com.queueeasy.app.viewmodel.AuthState
import com.queueeasy.app.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.queueeasy.app.ui.theme.QueueEasyTheme

@Preview(showBackground = true)
@Composable
fun SplashPreview() {
    QueueEasyTheme {
        SplashScreen(rememberNavController())
    }
}

@Composable
fun SplashScreen(navController: NavHostController, viewModel: AuthViewModel = viewModel()) {
    val alpha = remember { Animatable(0f) }
    val authState by viewModel.authState.collectAsState()

    LaunchedEffect(Unit) {
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000)
        )
        delay(1000) // Reduced delay for smoother transition
        
        when (val state = authState) {
            is AuthState.Success -> {
                if (state.user.role == UserRole.CUSTOMER) {
                    navController.navigate(Screen.CustomerHome.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                } else {
                    navController.navigate(Screen.OwnerDashboard.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            }
            else -> {
                // Not logged in or loading/error
                navController.navigate(Screen.Onboarding.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.primary
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.List,
                contentDescription = null,
                modifier = Modifier.size(100.dp),
                tint = Color.White
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "QueueEasy",
                style = MaterialTheme.typography.headlineLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Skip the waiting. Join the queue digitally.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White.copy(alpha = 0.8f)
                )
            )
        }
    }
}
