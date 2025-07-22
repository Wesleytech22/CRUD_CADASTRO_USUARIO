package com.cadastro.app.data

// Define as rotas das telas para a navegação.
sealed class Screen(val route: String) {
    object Home : Screen("home_screen")
    object NewRegistration : Screen("new_registration_screen")
    object List : Screen("list_screen")
    object RegistrationDetail : Screen("registration_detail_screen/{registrationId}") {
        fun createRoute(registrationId: String) = "registration_detail_screen/$registrationId"
    }
    object EditRegistration : Screen("edit_registration_screen/{registrationId}") {
        fun createRoute(registrationId: String) = "edit_registration_screen/$registrationId"
    }
}