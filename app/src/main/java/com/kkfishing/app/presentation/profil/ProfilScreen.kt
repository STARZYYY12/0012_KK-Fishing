package com.kkfishing.app.presentation.profil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kkfishing.app.ui.components.AutoHapusPesan
import com.kkfishing.app.ui.components.PesanBar
import com.kkfishing.app.ui.components.WhenState

// Profil semua role: lihat data akun, ubah nama (email & role terkunci), logout.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfilViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    val logoutSelesai by viewModel.logoutSelesai.collectAsStateWithLifecycle()

    AutoHapusPesan(pesan, viewModel::bersihkanPesan)

    LaunchedEffect(logoutSelesai) {
        if (logoutSelesai) onLogout()
    }

    var nama by remember { mutableStateOf("") }
    var konfirmasiLogout by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profil Saya") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            PesanBar(pesan)

            WhenState(state, onRetry = viewModel::muat) { user ->
                LaunchedEffect(user.name) { nama = user.name }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(user.name, style = MaterialTheme.typography.titleLarge)
                        Text("Email: ${user.email}")
                        Text("Role: ${user.role}")
                        Text("Kode akun: ${user.kode ?: "-"}")
                        Text("Status: ${if (user.isActive) "Aktif" else "Nonaktif"}")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Ubah profil", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Email dan role tidak bisa diubah dari sini.",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { viewModel.ubahNama(nama) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = nama.trim().length >= 3 && nama.trim() != user.name
                ) { Text("Simpan Nama") }

                Spacer(modifier = Modifier.height(24.dp))
                OutlinedButton(
                    onClick = { konfirmasiLogout = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Logout") }
            }
        }
    }

    if (konfirmasiLogout) {
        AlertDialog(
            onDismissRequest = { konfirmasiLogout = false },
            title = { Text("Logout?") },
            text = { Text("Kamu akan keluar dari akun ini dan kembali ke layar Login.") },
            confirmButton = {
                TextButton(onClick = {
                    konfirmasiLogout = false
                    viewModel.logout()
                }) { Text("Ya, logout") }
            },
            dismissButton = { TextButton(onClick = { konfirmasiLogout = false }) { Text("Batal") } }
        )
    }
}
