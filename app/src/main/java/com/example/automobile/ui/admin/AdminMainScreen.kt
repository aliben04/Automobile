package com.example.automobile.ui.admin

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.automobile.viewmodel.AdminViewModel
import com.example.automobile.viewmodel.AuthViewModel

@Composable
fun AdminMainScreen(
    parentNavController: NavHostController,
    authViewModel: AuthViewModel = viewModel(),
    adminViewModel: AdminViewModel = viewModel()
) {
    val adminNavController = rememberNavController()
    var selectedItem by remember { mutableIntStateOf(0) }
    val items = listOf("Home", "Add Car", "Logout")
    val icons = listOf(Icons.Default.Home, Icons.Default.Add, Icons.Default.Logout)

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
                            when (index) {
                                0 -> adminNavController.navigate("admin_home_feed") {
                                    popUpTo("admin_home_feed") { inclusive = true }
                                }
                                1 -> adminNavController.navigate("admin_add_car")
                                2 -> {
                                    authViewModel.signOut {
                                        parentNavController.navigate("login") {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = adminNavController,
            startDestination = "admin_home_feed",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("admin_home_feed") {
                AdminHomeFeedScreen(
                    adminViewModel = adminViewModel,
                    onCarSelected = { carId ->
                        adminNavController.navigate("admin_car_detail/$carId")
                    }
                )
            }
            composable("admin_add_car") {
                AdminAddCarScreen(
                    adminViewModel = adminViewModel,
                    onNavigateBack = {
                        adminNavController.popBackStack()
                        selectedItem = 0
                    }
                )
            }
            composable("admin_car_detail/{carId}") { backStackEntry ->
                val carId = backStackEntry.arguments?.getString("carId") ?: return@composable
                AdminCarDetailScreen(
                    carId = carId,
                    adminViewModel = adminViewModel,
                    onNavigateBack = { adminNavController.popBackStack() },
                    onNavigateToEdit = { adminNavController.navigate("admin_edit_car/$carId") }
                )
            }
            composable("admin_edit_car/{carId}") { backStackEntry ->
                val carId = backStackEntry.arguments?.getString("carId") ?: return@composable
                AdminAddCarScreen(
                    carId = carId,
                    adminViewModel = adminViewModel,
                    onNavigateBack = { adminNavController.popBackStack() }
                )
            }
        }
    }
}
