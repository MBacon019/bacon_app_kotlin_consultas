// presentation/navigation/Screen.kt
package com.clinicapp.presentation.navigation

sealed class Screen(val route: String) {
    // Auth
    data object Login    : Screen("login")
    data object Register : Screen("register")

    // Client
    data object Home     : Screen("home")
    data object MisCitas : Screen("mis-citas")
    data class  CitaDetail(val id: Int = 0) : Screen("citas/{id}") {
        fun createRoute(id: Int) = "citas/$id"
    }
    data object Perfil   : Screen("perfil")

    // Admin
    data object AdminDashboard      : Screen("admin")
    data object AdminEspecialidades : Screen("admin/especialidades")
    data object AdminMedicos        : Screen("admin/medicos")
    data object AdminPacientes      : Screen("admin/pacientes")
    data object AdminCitas          : Screen("admin/citas")
    data object AdminConsultas      : Screen("admin/consultas")
    data object AdminHorarios       : Screen("admin/horarios")
}