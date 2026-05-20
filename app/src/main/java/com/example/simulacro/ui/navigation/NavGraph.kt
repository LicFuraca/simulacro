package com.example.simulacro.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.simulacro.ui.favorites.FavoritesScreen
import com.example.simulacro.ui.home.HomeScreen
import com.example.simulacro.ui.login.LoginScreen
import com.example.simulacro.ui.register.RegisterScreen

/**
 * Grafo de navegación.
 *
 * El [startDestination] lo decide [com.example.simulacro.MainActivity] según
 * haya o no una sesión de Firebase abierta: si ya hay usuario, arranca en Home;
 * si no, en Login.
 */
@Composable
fun NavGraph(startDestination: String) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.Home.route) {
                        // Sacamos Login del back stack: el botón atrás no
                        // debe volver a la pantalla de login ya logueados.
                        popUpTo(Routes.Login.route) { inclusive = true }
                    }
                },
                onRegisterClick = {
                    navController.navigate(Routes.Register.route)
                }
            )
        }
        composable(Routes.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Routes.Home.route) {
                        // Limpiamos Login y Register: tras registrarse, el
                        // back stack queda sólo con Home.
                        popUpTo(Routes.Login.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.Home.route) {
            HomeScreen(
                onFavoritesClick = {
                    navController.navigate(Routes.Favorites.route)
                },
                onLogoutClick = {
                    navController.navigate(Routes.Login.route) {
                        popUpTo(Routes.Home.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.Favorites.route) {
            FavoritesScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
