package com.queueeasy.app.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")
    
    // Customer Screens
    object CustomerHome : Screen("customer_home")
    object BusinessDetails : Screen("business_details/{businessId}") {
        fun createRoute(businessId: String) = "business_details/$businessId"
    }
    object MyQueue : Screen("my_queue")
    object CustomerHistory : Screen("customer_history")
    
    // Owner Screens
    object OwnerDashboard : Screen("owner_dashboard")
    object OwnerQueue : Screen("owner_queue")
    object OwnerHistory : Screen("owner_history")
    object BusinessSetup : Screen("business_setup")
    object BusinessSettings : Screen("business_settings")
    
    object Profile : Screen("profile")
}
