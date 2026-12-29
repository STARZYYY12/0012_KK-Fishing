package com.kkfishing.app.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

// Home: menu berbeda per role (Customer / Kasir / Admin).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onBookingClick: () -> Unit,
    onKolamClick: () -> Unit,
    onStafClick: () -> Unit,
    onCanteenClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onCashierClick: () -> Unit,
    onTransaksiClick: () -> Unit,
    onDashboardClick: () -> Unit,
    onProdukClick: () -> Unit,
    onProfilClick: () -> Unit,
    onLogoutSelesai: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val user by viewModel.user.collectAsStateWithLifecycle()
    val logoutSelesai by viewModel.logoutSelesai.collectAsStateWithLifecycle()

    LaunchedEffect(logoutSelesai) {
        if (logoutSelesai) onLogoutSelesai()
    }

    val role = user?.role
    val isCustomer = role == "CUSTOMER"
    val isKasir = role == "KASIR"
    val isAdmin = role == "ADMIN"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("KK Fishing") },
                actions = {
                    // Ikon profil di ujung kanan atas: satu-satunya jalan ke layar Profil.
                    IconButton(onClick = onProfilClick) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = "Profil saya",
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Halo, ${user?.name ?: "User"}", style = MaterialTheme.typography.titleLarge)
            Text("${user?.email ?: "-"} · ${role ?: "-"}", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))

            if (isCustomer) {
                Menu("Booking Kolam", onBookingClick)
                Menu("Canteen", onCanteenClick)
                Menu("Pesanan Saya", onOrdersClick)
            }

            if (isKasir) {
                Menu("Pesanan Masuk", onCashierClick)
                Menu("Daftar Pesanan", onOrdersClick)
            }

            if (isAdmin) {
                Menu("Dashboard & Laporan", onDashboardClick)
                Menu("Booking Kolam (setujui)", onBookingClick)
                Menu("Kelola Kolam & Tarif", onKolamClick)
                Menu("Akun Staf", onStafClick)
                Menu("Canteen", onCanteenClick)
                Menu("Daftar Pesanan", onOrdersClick)
                Menu("Pesanan Masuk (Kasir)", onCashierClick)
                Menu("Transaksi", onTransaksiClick)
                Menu("Kelola Produk", onProdukClick)
            }

            Spacer(modifier = Modifier.height(16.dp))
            // Profil tidak lagi berupa menu: akses lewat ikon profil di kanan atas.
            OutlinedButton(onClick = { viewModel.logout() }, modifier = Modifier.fillMaxWidth()) {
                Text("Logout")
            }
        }
    }
}

@Composable
private fun Menu(label: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(label) }
}
