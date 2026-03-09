package com.example.automobile.ui.user

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.automobile.viewmodel.AuthViewModel
import com.example.automobile.viewmodel.UserViewModel

@Composable
fun UserMainScreen(
    parentNavController: NavHostController,
    authViewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    val userViewModel: UserViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return UserViewModel(context) as T
            }
        }
    )

    val userNavController = rememberNavController()
    var selectedItem by remember { mutableIntStateOf(0) }
    val items = listOf("Home", "History", "Alerts", "Settings", "About")
    val icons = listOf(Icons.Default.Home, Icons.Default.History, Icons.Default.Notifications, Icons.Default.Settings, Icons.Default.Info)

    Scaffold(
        bottomBar = {
            NavigationBar {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(icons[index], contentDescription = item) },
                        label = { Text(item) },
                        selected = selectedItem == index,
                        onClick = {
                            selectedItem = index
                            val route = when (index) {
                                0 -> "user_home_feed"
                                1 -> "user_history"
                                2 -> "user_notifications"
                                3 -> "user_settings"
                                4 -> "user_about"
                                else -> "user_home_feed"
                            }
                            userNavController.navigate(route) {
                                popUpTo(userNavController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = userNavController,
            startDestination = "user_home_feed",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("user_home_feed") {
                UserHomeFeedScreen(
                    userViewModel = userViewModel,
                    onCarSelected = { carId ->
                        userNavController.navigate("user_car_detail/$carId")
                    }
                )
            }
            composable("user_history") {
                UserHistoryScreen(userViewModel = userViewModel)
            }
            composable("user_notifications") {
                UserNotificationsScreen()
            }
            composable("user_settings") {
                UserSettingsScreen(
                    authViewModel = authViewModel,
                    onLogout = {
                        authViewModel.signOut {
                            parentNavController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }
            composable("user_about") {
                UserAboutScreen()
            }
            composable("user_car_detail/{carId}") { backStackEntry ->
                val carId = backStackEntry.arguments?.getString("carId") ?: return@composable
                UserCarDetailScreen(
                    carId = carId,
                    userViewModel = userViewModel,
                    onNavigateBack = { userNavController.popBackStack() }
                )
            }
        }
    }
}
