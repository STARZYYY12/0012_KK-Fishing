package com.kkfishing.app.presentation.staf

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kkfishing.app.data.model.StafAkun
import com.kkfishing.app.ui.components.AutoHapusPesan
import com.kkfishing.app.ui.components.PesanBar
import com.kkfishing.app.ui.components.WhenState

// Manajemen akun staf (ADMIN/KASIR): lihat, cari, buat, ubah, nonaktifkan.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StafScreen(
    onBack: () -> Unit,
    viewModel: StafViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    AutoHapusPesan(pesan, viewModel::bersihkanPesan)

    var cari by remember { mutableStateOf("") }
    var roleFilter by remember { mutableStateOf<String?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var sedangedit by remember { mutableStateOf<StafAkun?>(null) }
    var konfirmasiNonaktif by remember { mutableStateOf<StafAkun?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Akun Staf") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } },
                actions = {
                    TextButton(onClick = {
                        sedangedit = null
                        showForm = true
                    }) { Text("Tambah") }
                    TextButton(onClick = { viewModel.muat() }) { Text("Refresh") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp)
        ) {
            PesanBar(pesan)

            OutlinedTextField(
                value = cari,
                onValueChange = { cari = it },
                label = { Text("Cari nama/email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                FilterChip(
                    selected = roleFilter == null,
                    onClick = {
                        roleFilter = null
                        viewModel.cari(null, cari)
                    },
                    label = { Text("Semua") }
                )
                FilterChip(
                    selected = roleFilter == "ADMIN",
                    onClick = {
                        roleFilter = "ADMIN"
                        viewModel.cari("ADMIN", cari)
                    },
                    label = { Text("Admin") }
                )
                FilterChip(
                    selected = roleFilter == "KASIR",
                    onClick = {
                        roleFilter = "KASIR"
                        viewModel.cari("KASIR", cari)
                    },
                    label = { Text("Kasir") }
                )
                Button(onClick = { viewModel.cari(roleFilter, cari) }) { Text("Cari") }
            }

            WhenState(state, onRetry = viewModel::muat, pesanKosong = "Belum ada akun staf") { list ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(list) { s ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(s.name, style = MaterialTheme.typography.titleMedium)
                                Text("${s.email} · ${s.role} · ${if (s.isActive) "AKTIF" else "NONAKTIF"}")
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = {
                                        sedangedit = s
                                        showForm = true
                                    }) { Text("Ubah") }
                                    OutlinedButton(onClick = {
                                        if (s.isActive) konfirmasiNonaktif = s else viewModel.ubahAktif(s.id, true)
                                    }) {
                                        Text(if (s.isActive) "Nonaktifkan" else "Aktifkan")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        val awal = sedangedit
        var nama by remember { mutableStateOf(awal?.name ?: "") }
        var email by remember { mutableStateOf(awal?.email ?: "") }
        var role by remember { mutableStateOf(awal?.role ?: "KASIR") }
        var password by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (awal == null) "Tambah Akun Staf" else "Ubah Akun") },
            text = {
                Column {
                    OutlinedTextField(
                        value = nama, onValueChange = { nama = it },
                        label = { Text("Nama") }, singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = email, onValueChange = { email = it },
                        label = { Text("Email") }, singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = role == "KASIR",
                            onClick = { role = "KASIR" },
                            label = { Text("KASIR") }
                        )
                        FilterChip(
                            selected = role == "ADMIN",
                            onClick = { role = "ADMIN" },
                            label = { Text("ADMIN") }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(if (awal == null) "Password (min. 8)" else "Password baru (kosongkan bila tetap)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showForm = false
                    viewModel.simpan(
                        id = awal?.id,
                        nama = nama.trim(),
                        email = email.trim(),
                        role = role,
                        password = password.trim().ifBlank { null }
                    )
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )
    }

    // Dialog konfirmasi sebelum menonaktifkan akun (akun nonaktif tidak bisa login).
    val akanNonaktif = konfirmasiNonaktif
    if (akanNonaktif != null) {
        AlertDialog(
            onDismissRequest = { konfirmasiNonaktif = null },
            title = { Text("Nonaktifkan akun?") },
            text = {
                Text("${akanNonaktif.name} (${akanNonaktif.email}) tidak akan bisa login atau memperpanjang sesi sampai diaktifkan lagi.")
            },
            confirmButton = {
                TextButton(onClick = {
                    konfirmasiNonaktif = null
                    viewModel.ubahAktif(akanNonaktif.id, false)
                }) { Text("Ya, nonaktifkan") }
            },
            dismissButton = { TextButton(onClick = { konfirmasiNonaktif = null }) { Text("Batal") } }
        )
    }
}
