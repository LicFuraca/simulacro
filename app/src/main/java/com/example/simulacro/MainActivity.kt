package com.example.simulacro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.simulacro.domain.repository.AuthRepository
import com.example.simulacro.ui.navigation.NavGraph
import com.example.simulacro.ui.navigation.Routes
import com.example.simulacro.ui.theme.SimulacroTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Inyección de campo: como una Activity no tiene `@Inject constructor`,
    // Hilt completa esta propiedad después de `super.onCreate()`.
    @Inject
    lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Sesión persistente: si Firebase ya tiene un usuario logueado,
        // abrimos directo en Home y nos salteamos el Login.
        val startDestination = if (authRepository.isLoggedIn()) {
            Routes.Home.route
        } else {
            Routes.Login.route
        }

        setContent {
            SimulacroTheme {
                NavGraph(startDestination = startDestination)
            }
        }
    }
}
