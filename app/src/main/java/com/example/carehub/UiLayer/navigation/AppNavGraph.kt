package com.example.carehub.UiLayer.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.carehub.UiLayer.viewmodels.AuthViewModel
import com.example.carehub.UiLayer.viewmodels.PatientViewModel
import com.example.carehub.UiLayer.viewmodels.DoctorViewModel
import com.example.carehub.ui.screens.auth.LoginScreen
import com.example.carehub.ui.screens.auth.RegisterScreen
import com.example.carehub.UiLayer.screens.doctor.DoctorHomeScreen
import com.example.carehub.UiLayer.screens.doctor.DoctorAppointmentsScreen
import com.example.carehub.UiLayer.screens.doctor.DoctorServicesScreen
import com.example.carehub.UiLayer.screens.patient.AppointmentsScreen
import com.example.carehub.UiLayer.screens.patient.BookAppointmentScreen
import com.example.carehub.UiLayer.screens.patient.DoctorDetailScreen
import com.example.carehub.UiLayer.screens.patient.PatientHomeScreen
import com.example.carehub.ui.screens.splash.SplashScreen
import com.example.carehub.UiLayer.screens.profile.ProfileScreen

@Composable
fun AppNavGraph(start: String = Route.Login.route) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "splash") {

        // SPLASH
        composable("splash") {
            SplashScreen {
                navController.navigate(Route.Login.route) {
                    popUpTo("splash") { inclusive = true }
                }
            }
        }

        // LOGIN
        composable(Route.Login.route) {
            val vm: AuthViewModel = hiltViewModel()
            val state = vm.uiState.collectAsState()

            LoginScreen(
                onLogin = { email, password ->
                    vm.login(email, password)
                },
                onNavigateToRegister = {
                    navController.navigate(Route.Register.route)
                },
                uiState = state.value
            )

            LaunchedEffect(state.value.success) {
                if (state.value.success && state.value.user != null) {
                    val user = state.value.user!!

                    when (user.role) {
                        "Doctor" -> navController.navigate(Route.DoctorHome.route) {
                            popUpTo(Route.Login.route) { inclusive = true }
                        }
                        else -> navController.navigate(Route.PatientHome.route) {
                            popUpTo(Route.Login.route) { inclusive = true }
                        }
                    }
                }
            }
        }

        // REGISTER
        composable(Route.Register.route) {
            val vm: AuthViewModel = hiltViewModel()
            val state = vm.uiState.collectAsState()

            RegisterScreen(
                onRegister = { fullName, email, password, role ->
                    vm.register(fullName, email, password, role)
                },
                onNavigateToLogin = { navController.popBackStack() },
                uiState = state.value
            )

            LaunchedEffect(state.value.success) {
                if (state.value.success && state.value.user != null) {
                    val user = state.value.user!!

                    when (user.role) {
                        "Doctor" -> navController.navigate(Route.DoctorHome.route) {
                            popUpTo(Route.Register.route) { inclusive = true }
                        }
                        else -> navController.navigate(Route.PatientHome.route) {
                            popUpTo(Route.Register.route) { inclusive = true }
                        }
                    }
                }
            }
        }

        // DOCTOR HOME WITH BOTTOM NAV
        composable(Route.DoctorHome.route) {
            DoctorMainScreen(navController = navController)
        }

        // PATIENT HOME WITH BOTTOM NAV
        composable(Route.PatientHome.route) {
            PatientMainScreen(navController = navController)
        }

        // DOCTOR DETAIL
        composable(
            route = Route.DoctorDetail.route,
            arguments = listOf(navArgument("doctorId") { type = NavType.StringType })
        ) { backStackEntry ->
            val doctorId = backStackEntry.arguments?.getString("doctorId") ?: ""
            DoctorDetailScreen(
                doctorId = doctorId,
                onBookAppointment = { docId ->
                    navController.navigate(Route.BookAppointment.createRoute(docId))
                }
            )
        }

        // BOOK APPOINTMENT
        composable(
            route = Route.BookAppointment.route,
            arguments = listOf(navArgument("serviceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val serviceId = backStackEntry.arguments?.getString("serviceId") ?: ""
            val vm: PatientViewModel = hiltViewModel()
            val patientId = vm.currentUserId ?: ""

            BookAppointmentScreen(
                patientId = patientId,
                serviceId = serviceId,
                onAppointmentBooked = {
                    // ✅ CORRECTION: Naviguer vers PatientHome et laisser le bottomNav gérer le reste
                    navController.navigate(Route.PatientHome.route) {
                        popUpTo(Route.PatientHome.route) { inclusive = true }
                    }
                }
            )
        }
    }
}

// ============================================
// DOCTOR MAIN SCREEN WITH BOTTOM NAVIGATION
// ============================================

@Composable
fun DoctorMainScreen(navController: androidx.navigation.NavHostController) {
    val bottomNavController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                // Dashboard Tab
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") },
                    selected = currentDestination?.hierarchy?.any { it.route == "doctor_dashboard_tab" } == true,
                    onClick = {
                        bottomNavController.navigate("doctor_dashboard_tab") {
                            popUpTo(bottomNavController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )

                // Appointments Tab
                NavigationBarItem(
                    icon = { Icon(Icons.Default.CalendarToday, contentDescription = "Appointments") },
                    label = { Text("Appointments") },
                    selected = currentDestination?.hierarchy?.any { it.route == "doctor_appointments_tab" } == true,
                    onClick = {
                        bottomNavController.navigate("doctor_appointments_tab") {
                            popUpTo(bottomNavController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )

                // Services Tab
                NavigationBarItem(
                    icon = { Icon(Icons.Default.MedicalServices, contentDescription = "Services") },
                    label = { Text("Services") },
                    selected = currentDestination?.hierarchy?.any { it.route == "doctor_services_tab" } == true,
                    onClick = {
                        bottomNavController.navigate("doctor_services_tab") {
                            popUpTo(bottomNavController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )

                // Profile Tab
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") },
                    selected = currentDestination?.hierarchy?.any { it.route == "doctor_profile_tab" } == true,
                    onClick = {
                        bottomNavController.navigate("doctor_profile_tab") {
                            popUpTo(bottomNavController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = "doctor_dashboard_tab",
            modifier = Modifier.padding(innerPadding)
        ) {
            // Dashboard Tab
            composable("doctor_dashboard_tab") {
                DoctorHomeScreen()
            }

            // Appointments Tab
            composable("doctor_appointments_tab") {
                DoctorAppointmentsScreen()
            }

            // Services Tab
            composable("doctor_services_tab") {
                DoctorServicesScreen()
            }

            // Profile Tab
            composable("doctor_profile_tab") {
                ProfileScreen(
                    onLogout = {
                        navController.navigate(Route.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

// PATIENT MAIN SCREEN WITH BOTTOM NAVIGATION
// ============================================

@Composable
fun PatientMainScreen(
    navController: androidx.navigation.NavHostController,
    startDestination: String = "services_tab"  // ✅ Paramètre pour contrôler le tab initial
) {
    val bottomNavController = rememberNavController()
    val vm: PatientViewModel = hiltViewModel()
    val patientId = vm.currentUserId ?: ""

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                // Services Tab
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Services") },
                    label = { Text("Services") },
                    selected = currentDestination?.hierarchy?.any { it.route == "services_tab" } == true,
                    onClick = {
                        bottomNavController.navigate("services_tab") {
                            popUpTo(bottomNavController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )

                // Appointments Tab
                NavigationBarItem(
                    icon = { Icon(Icons.Default.CalendarToday, contentDescription = "Appointments") },
                    label = { Text("Appointments") },
                    selected = currentDestination?.hierarchy?.any { it.route == "appointments_tab" } == true,
                    onClick = {
                        bottomNavController.navigate("appointments_tab") {
                            popUpTo(bottomNavController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )

                // Profile Tab
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") },
                    selected = currentDestination?.hierarchy?.any { it.route == "profile_tab" } == true,
                    onClick = {
                        bottomNavController.navigate("profile_tab") {
                            popUpTo(bottomNavController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = startDestination,  // ✅ Utiliser le paramètre
            modifier = Modifier.padding(innerPadding)
        ) {
            // Services Tab
            composable("services_tab") {
                PatientHomeScreen(
                    patientId = patientId,
                    onSelectDoctor = { doctorId ->
                        navController.navigate(Route.DoctorDetail.createRoute(doctorId))
                    }
                )
            }

            // Appointments Tab
            composable("appointments_tab") {
                AppointmentsScreen(
                    patientId = patientId,
                    onViewDoctor = { doctorId ->
                        navController.navigate(Route.DoctorDetail.createRoute(doctorId))
                    }
                )
            }

            // Profile Tab
            composable("profile_tab") {
                ProfileScreen(
                    onLogout = {
                        navController.navigate(Route.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}