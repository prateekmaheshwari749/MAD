package com.queueeasy.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.queueeasy.app.navigation.Screen

@Composable
fun CustomerBottomNavBar(navController: NavHostController) {
    val items = listOf(
        Triple("Home", Screen.CustomerHome.route, Icons.Default.Home),
        Triple("My Queue", Screen.MyQueue.route, Icons.Default.List),
        Triple("History", Screen.CustomerHistory.route, Icons.Default.Refresh),
        Triple("Profile", Screen.Profile.route, Icons.Default.Person)
    )
    
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    NavigationBar {
        items.forEach { (label, route, icon) ->
            NavigationBarItem(
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) },
                selected = currentRoute == route,
                onClick = {
                    if (currentRoute != route) {
                        navController.navigate(route) {
                            popUpTo(Screen.CustomerHome.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun OwnerBottomNavBar(navController: NavHostController) {
    val items = listOf(
        Triple("Dashboard", Screen.OwnerDashboard.route, Icons.Default.Build),
        Triple("History", Screen.OwnerHistory.route, Icons.Default.Refresh),
        Triple("Profile", Screen.Profile.route, Icons.Default.Person)
    )
    
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    NavigationBar {
        items.forEach { (label, route, icon) ->
            NavigationBarItem(
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) },
                selected = currentRoute == route,
                onClick = {
                    if (currentRoute != route) {
                        navController.navigate(route) {
                            popUpTo(Screen.OwnerDashboard.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}
