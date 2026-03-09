package com.example.automobile.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.automobile.ui.auth.LoginScreen
import com.example.automobile.ui.auth.SignUpScreen
import com.example.automobile.ui.auth.SplashScreen
import com.example.automobile.viewmodel.AuthViewModel

object Route {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val SIGN_UP = "signup"
    const val ADMIN_HOME = "admin_home"
    const val USER_HOME = "user_home"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()

    NavHost(navController = navController, startDestination = Route.SPLASH) {
        composable(Route.SPLASH) {
            SplashScreen(
                authViewModel = authViewModel,
                onNavigateToLogin = {
                    navController.navigate(Route.LOGIN) {
                        popUpTo(Route.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToHome = { role ->
                    val destination = if (role == "admin") Route.ADMIN_HOME else Route.USER_HOME
                    navController.navigate(destination) {
                        popUpTo(Route.SPLASH) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Route.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToSignUp = {
                    navController.navigate(Route.SIGN_UP)
                },
                onNavigateToHome = { role ->
                    val destination = if (role == "admin") Route.ADMIN_HOME else Route.USER_HOME
                    navController.navigate(destination) {
                        popUpTo(Route.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Route.SIGN_UP) {
            SignUpScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = { role ->
                    val destination = if (role == "admin") Route.ADMIN_HOME else Route.USER_HOME
                    navController.navigate(destination) {
                        popUpTo(Route.SIGN_UP) { inclusive = true }
                        popUpTo(Route.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        
        // Placeholders for Admin and User Home
        composable(Route.ADMIN_HOME) {
            // AdminHomeScreen(...)
        }
        
        composable(Route.USER_HOME) {
            // UserHomeScreen(...)
        }
    }
}
