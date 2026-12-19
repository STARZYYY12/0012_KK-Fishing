package com.kkfishing.app.presentation.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kkfishing.app.data.local.Session

@Composable
fun HomeScreen(
    onCanteenClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onCashierClick: () -> Unit,
    onTransaksiClick: () -> Unit,
    onHasilPancingClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user = Session.currentUser
    val role = user?.role
    val isCustomer = role == "CUSTOMER"
    val isKasir = role == "KASIR"
    val isAdmin = role == "ADMIN"

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Home Screen",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(user?.name ?: "User", style = MaterialTheme.typography.titleMedium)
            Text(user?.email ?: "-", style = MaterialTheme.typography.bodyMedium)
            Text("Role: ${user?.role ?: "-"}", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(24.dp))

            // Customer: canteen, pesanan (miliknya), transaksi (miliknya), hasil pancing (miliknya)
            if (isCustomer) {
                MenuButton(onCanteenClick) { Text("Canteen") }
                Spacer(modifier = Modifier.height(8.dp))
                MenuButton(onOrdersClick) { Text("Pesanan") }
                Spacer(modifier = Modifier.height(8.dp))
                MenuButton(onTransaksiClick) { Text("Transaksi") }
                Spacer(modifier = Modifier.height(8.dp))
                MenuButton(onHasilPancingClick) { Text("Hasil Pancing") }
            }

            // Kasir: hanya pesanan masuk (proses) + logout
            if (isKasir) {
                MenuButton(onCashierClick) { Text("Pesanan Masuk") }
            }

            // Admin: semua menu (dashboard belum ada layar)
            if (isAdmin) {
                MenuButton(onCanteenClick) { Text("Canteen") }
                Spacer(modifier = Modifier.height(8.dp))
                MenuButton(onOrdersClick) { Text("Pesanan") }
                Spacer(modifier = Modifier.height(8.dp))
                MenuButton(onCashierClick) { Text("Pesanan Masuk (Kasir)") }
                Spacer(modifier = Modifier.height(8.dp))
                MenuButton(onTransaksiClick) { Text("Transaksi") }
                Spacer(modifier = Modifier.height(8.dp))
                MenuButton(onHasilPancingClick) { Text("Hasil Pancing") }
            }

            Spacer(modifier = Modifier.height(8.dp))
            MenuButton(onLogoutClick) { Text("Logout") }
        }
    }
}

@Composable
private fun MenuButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) { content() }
}
