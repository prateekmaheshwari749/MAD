package com.queueeasy.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.queueeasy.app.ui.owner.OwnerDashboardScreen
import com.queueeasy.app.ui.owner.BusinessSetupScreen
import com.queueeasy.app.ui.customer.BusinessDetailScreen
import com.queueeasy.app.ui.customer.CustomerHomeScreen
import com.queueeasy.app.ui.customer.MyQueueScreen
import com.queueeasy.app.ui.auth.ForgotPasswordScreen
import com.queueeasy.app.ui.auth.LoginScreen
import com.queueeasy.app.ui.auth.RegisterScreen
import com.queueeasy.app.ui.splash.SplashScreen
import com.queueeasy.app.ui.onboarding.OnboardingScreen
import com.queueeasy.app.ui.profile.ProfileScreen
import com.queueeasy.app.ui.history.HistoryScreen
import com.queueeasy.app.viewmodel.AuthViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun NavGraph(navController: NavHostController, authViewModel: AuthViewModel = viewModel()) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController, authViewModel)
        }
        composable(Screen.Onboarding.route) {
            OnboardingScreen(navController)
        }
        composable(Screen.Login.route) {
            LoginScreen(navController, authViewModel)
        }
        composable(Screen.Register.route) {
            RegisterScreen(navController, authViewModel)
        }
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(navController, authViewModel)
        }
        composable(Screen.CustomerHome.route) {
            CustomerHomeScreen(navController, authViewModel = authViewModel)
        }
        composable(
            route = Screen.BusinessDetails.route
        ) { backStackEntry ->
            val businessId = backStackEntry.arguments?.getString("businessId") ?: ""
            BusinessDetailScreen(businessId, navController, authViewModel = authViewModel)
        }
        composable(Screen.MyQueue.route) {
            MyQueueScreen(navController, authViewModel = authViewModel)
        }
        composable(Screen.OwnerDashboard.route) {
            OwnerDashboardScreen(navController, authViewModel = authViewModel)
        }
        composable(Screen.BusinessSetup.route) {
            BusinessSetupScreen(navController, authViewModel = authViewModel)
        }
        composable(Screen.Profile.route) {
            ProfileScreen(navController, authViewModel = authViewModel)
        }
        composable(Screen.CustomerHistory.route) {
            HistoryScreen(navController)
        }
    }
}
