package com.example.ternakku.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object HewanList : Screen("hewan_list")
    data object HewanAdd : Screen("hewan_add")

    data object HewanDetail : Screen("hewan_detail/{hewanId}") {
        fun createRoute(hewanId: Int): String = "hewan_detail/$hewanId"
    }

    data object HewanEdit : Screen("hewan_edit/{hewanId}") {
        fun createRoute(hewanId: Int): String = "hewan_edit/$hewanId"
    }
}
