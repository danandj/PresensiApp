package com.example.presensiapp

// Android
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

// Compose - UI
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

// Navigation
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

// Screens
import com.example.presensiapp.ui.screens.DashboardScreen
import com.example.presensiapp.ui.screens.HistoryPresensiScreen
import com.example.presensiapp.ui.screens.PresensiScreen
import com.example.presensiapp.ui.screens.ProfileScreen
import LoginScreen

// Theme
import com.example.presensiapp.ui.theme.PresensiAppTheme

// ViewModels
import com.example.presensiapp.ui.viewmodel.HistoryPresensiViewModel
import com.example.presensiapp.ui.viewmodel.ProfileViewModel
import com.example.presensiapp.viewmodel.DashboardViewModel
import com.example.presensiapp.viewmodel.PresensiViewModel

// Data
import com.example.presensiapp.data.PresensiRepository
import com.example.presensiapp.data.SessionManager
import com.example.presensiapp.ui.screens.InfoScreen

/**
 * Navigation Routes untuk aplikasi Presensi
 */
object Routes {
    const val Login = "login"
    const val Home = "home"
    const val PresensiMasuk = "presensi_masuk"
    const val PresensiPulang = "presensi_pulang"
    const val Profile = "profile"
    const val History = "history"
    const val Info = "info"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupWindow()
        enableEdgeToEdge()
        setContent {
            PresensiAppTheme {
                PresensiNavigation()
            }
        }
    }

    /**
     * Setup window properties untuk edge-to-edge display
     */
    private fun setupWindow() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
        }
    }

    /**
     * Main navigation composable dengan semua routes
     */
    @androidx.compose.runtime.Composable
    private fun PresensiNavigation() {
        val navController = rememberNavController()
        val context = this@MainActivity

        // Initialize shared ViewModels dan dependencies
        val sessionManager = remember { SessionManager(context) }
        val repository = remember { PresensiRepository() }

        val dashboardViewModel = remember { DashboardViewModel(repository, sessionManager) }
        val presensiViewModel = remember { PresensiViewModel(repository, sessionManager) }
        val profileViewModel = remember { ProfileViewModel(sessionManager) }
        val historyPresensiViewModel = remember { HistoryPresensiViewModel(repository, sessionManager) }

        NavHost(
            navController = navController,
            startDestination = Routes.Login,
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // Login Screen
            composable(Routes.Login) {
                LoginScreen(
                    onLoginSuccess = { _ ->
                        navController.navigate(Routes.Home) {
                            popUpTo(Routes.Login) { inclusive = true }
                        }
                    }
                )
            }

            // Dashboard / Home Screen
            composable(Routes.Home) {
                DashboardScreen(
                    onPresensiMasukClick = {
                        navController.navigate(Routes.PresensiMasuk)
                    },
                    onPresensiPulangClick = {
                        navController.navigate(Routes.PresensiPulang)
                    },
                    onProfileClick = {
                        navController.navigate(Routes.Profile)
                    },
                    onInfoClick = {
                        navController.navigate(Routes.Info)
                    },
                    onHistory = {
                        navController.navigate(Routes.History)
                    },
                    viewModel = dashboardViewModel
                )
            }

            // Presensi Masuk Screen
            composable(Routes.PresensiMasuk) {
                PresensiScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    jenis_presensi = "masuk",
                    viewModel = presensiViewModel
                )
            }

            // Presensi Pulang Screen
            composable(Routes.PresensiPulang) {
                PresensiScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    jenis_presensi = "pulang",
                    viewModel = presensiViewModel
                )
            }

            // Profile Screen
            composable(Routes.Profile) {
                ProfileScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onLogout = {
                        navController.navigate(Routes.Login) {
                            popUpTo(Routes.Profile) { inclusive = true }
                        }
                    },
                    viewModel = profileViewModel
                )
            }

            // History Screen
            composable(Routes.History) {
                HistoryPresensiScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    viewModel = historyPresensiViewModel
                )
            }

            // Info Screen
            composable(Routes.Info) {
                InfoScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                )
            }
        }
    }
}