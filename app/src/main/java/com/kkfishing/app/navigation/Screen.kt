package com.kkfishing.app.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
        object Canteen : Screen("canteen")
        object Keranjang : Screen("keranjang")
        object Orders : Screen("orders")
    object Cashier : Screen("cashier")
    object Transaksi : Screen("transaksi")
    object HasilPancing : Screen("hasil-pancing")
}
