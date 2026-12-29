package com.kkfishing.app.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Canteen : Screen("kantin") // tampil sebagai "Kantin"
    object Keranjang : Screen("keranjang")
    object Orders : Screen("orders")
    object Cashier : Screen("cashier")
    object Transaksi : Screen("transaksi")
    object Booking : Screen("booking")
    // Kelola booking (KASIR) / daftar baca saja (ADMIN).
    object BookingKelola : Screen("booking-kelola")
    object Kategori : Screen("kategori")
    object Kolam : Screen("kolam")
    // Jadwal sesi per kolam: route memakai argumen kolamId.
    object Sesi : Screen("sesi/{kolamId}") {
        fun route(kolamId: Int): String = "sesi/$kolamId"
    }
    object Staf : Screen("staf")
    object Dashboard : Screen("dashboard")
    object Produk : Screen("produk")
    object Profil : Screen("profil")
}
