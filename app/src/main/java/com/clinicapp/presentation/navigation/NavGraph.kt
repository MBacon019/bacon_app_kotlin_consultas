// presentation/navigation/NavGraph.kt
package com.clinicapp.presentation.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.clinicapp.presentation.components.LoadingScreen
import com.clinicapp.presentation.ui.admin.AdminScaffold
import com.clinicapp.presentation.ui.admin.citas.CitasAdminScreen
import com.clinicapp.presentation.ui.admin.consultas.ConsultasAdminScreen
import com.clinicapp.presentation.ui.admin.dashboard.DashboardScreen
import com.clinicapp.presentation.ui.admin.especialidades.EspecialidadesAdminScreen
import com.clinicapp.presentation.ui.admin.horarios.HorariosAdminScreen
import com.clinicapp.presentation.ui.admin.medicos.MedicosAdminScreen
import com.clinicapp.presentation.ui.admin.pacientes.PacientesAdminScreen
import com.clinicapp.presentation.ui.auth.LoginScreen
import com.clinicapp.presentation.ui.auth.RegisterScreen
import com.clinicapp.presentation.ui.client.miscitas.MisCitasScreen
import com.clinicapp.presentation.ui.client.profile.ProfileScreen
import com.clinicapp.presentation.ui.uipublic.home.HomeScreen
import com.clinicapp.presentation.viewmodel.AuthViewModel
import com.clinicapp.theme.Surface

@Composable
fun NavGraph(authViewModel: AuthViewModel) {
    val navController     = rememberNavController()
    val isCheckingSession by authViewModel.isCheckingSession.collectAsState()
    val isAuthenticated   by authViewModel.isAuthenticated.collectAsState()
    val isStaff           by authViewModel.isStaff.collectAsState()
    val currentUser       by authViewModel.currentUser.collectAsState()

    if (isCheckingSession) {
        LoadingScreen("Iniciando ClinicApp...")
        return
    }

    val startDestination = when {
        !isAuthenticated -> Screen.Login.route
        isStaff          -> Screen.AdminDashboard.route
        else             -> Screen.Home.route
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute      = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.MisCitas.route,
        Screen.Perfil.route,
    )

    Scaffold(
        containerColor = Surface,
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(navController = navController)
            }
        },
    ) { innerPadding ->

        NavHost(
            navController    = navController,
            startDestination = startDestination,
            modifier         = Modifier.padding(innerPadding),
        ) {

            // ── AUTH ────────────────────────────────────────────
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = { staff ->
                        val dest = if (staff) Screen.AdminDashboard.route else Screen.Home.route
                        navController.navigate(dest) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                    viewModel            = authViewModel,
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = { staff ->
                        val dest = if (staff) Screen.AdminDashboard.route else Screen.Home.route
                        navController.navigate(dest) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() },
                    viewModel         = authViewModel,
                )
            }

            // ── CLIENT ──────────────────────────────────────────
            composable(Screen.Home.route) {
                HomeScreen(
                    onMisCitasClick = {
                        navController.navigate(Screen.MisCitas.route) {
                            launchSingleTop = true
                        }
                    },
                )
            }

            composable(Screen.MisCitas.route) {
                if (!isAuthenticated) {
                    LaunchedEffect(Unit) {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Home.route)
                        }
                    }
                } else {
                    MisCitasScreen()
                }
            }

            composable(Screen.Perfil.route) {
                if (!isAuthenticated) {
                    LaunchedEffect(Unit) {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Home.route)
                        }
                    }
                } else {
                    ProfileScreen(
                        authViewModel = authViewModel,
                        onLogout = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                    )
                }
            }

            // ── ADMIN ───────────────────────────────────────────
            composable(Screen.AdminDashboard.route) {
                AdminRoute(isStaff, navController, Screen.AdminDashboard.route, "Dashboard",
                    authViewModel, onLogout = { authViewModel.logout() }) {
                    DashboardScreen(onNavigate = { route -> navController.navigate(route) })
                }
            }

            composable(Screen.AdminEspecialidades.route) {
                AdminRoute(isStaff, navController, Screen.AdminEspecialidades.route,
                    "Especialidades", authViewModel, onLogout = { authViewModel.logout() }) {
                    EspecialidadesAdminScreen()
                }
            }

            composable(Screen.AdminMedicos.route) {
                AdminRoute(isStaff, navController, Screen.AdminMedicos.route,
                    "Médicos", authViewModel, onLogout = { authViewModel.logout() }) {
                    MedicosAdminScreen()
                }
            }

            composable(Screen.AdminPacientes.route) {
                AdminRoute(isStaff, navController, Screen.AdminPacientes.route,
                    "Pacientes", authViewModel, onLogout = { authViewModel.logout() }) {
                    PacientesAdminScreen()
                }
            }

            composable(Screen.AdminCitas.route) {
                AdminRoute(isStaff, navController, Screen.AdminCitas.route,
                    "Citas", authViewModel, onLogout = { authViewModel.logout() }) {
                    CitasAdminScreen()
                }
            }

            composable(Screen.AdminConsultas.route) {
                AdminRoute(isStaff, navController, Screen.AdminConsultas.route,
                    "Consultas", authViewModel, onLogout = { authViewModel.logout() }) {
                    ConsultasAdminScreen()
                }
            }

            composable(Screen.AdminHorarios.route) {
                AdminRoute(isStaff, navController, Screen.AdminHorarios.route,
                    "Horarios", authViewModel, onLogout = { authViewModel.logout() }) {
                    HorariosAdminScreen()
                }
            }
        }
    }
}

// ── Helper para rutas admin ────────────────────────────────────

@Composable
private fun AdminRoute(
    isStaff:       Boolean,
    navController: NavController,
    currentRoute:  String,
    title:         String,
    authViewModel: AuthViewModel,
    onLogout:      () -> Unit,
    content:       @Composable () -> Unit,
) {
    if (!isStaff) {
        LaunchedEffect(Unit) {
            navController.navigate(Screen.Home.route) { popUpTo(0) }
        }
        return
    }

    val currentUser by authViewModel.currentUser.collectAsState()

    AdminScaffold(
        currentRoute = currentRoute,
        user         = currentUser,
        title        = title,
        onNavClick   = { route ->
            navController.navigate(route) {
                launchSingleTop = true
                restoreState    = true
            }
        },
        onStoreClick = {
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.AdminDashboard.route) { inclusive = false }
            }
        },
        onLogout = {
            onLogout()
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) { content() }
    }
}
