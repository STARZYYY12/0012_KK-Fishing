package com.kkfishing.app.presentation.kategori

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kkfishing.app.data.model.Kategori
import com.kkfishing.app.ui.components.AutoHapusPesan
import com.kkfishing.app.ui.components.PesanBar
import com.kkfishing.app.ui.components.WhenState

// Data master kategori kantin (ADMIN). CRUD lewat ViewModel -> repository.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KategoriScreen(
    onBack: () -> Unit,
    viewModel: KategoriViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    AutoHapusPesan(pesan, viewModel::bersihkanPesan)

    var dialogTambah by remember { mutableStateOf(false) }
    var dialogUbah by remember { mutableStateOf<Kategori?>(null) }
    var dialogHapus by remember { mutableStateOf<Kategori?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kategori Kantin") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } },
                actions = { TextButton(onClick = viewModel::muat) { Text("Refresh") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp)) {
            Button(
                onClick = { dialogTambah = true },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            ) { Text("Tambah Kategori") }
            PesanBar(pesan)

            WhenState(state, onRetry = viewModel::muat, pesanKosong = "Belum ada kategori") { daftar ->
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(daftar, key = { it.id }) { kategori ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    kategori.nama,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(onClick = { dialogUbah = kategori }) { Text("Ubah") }
                                TextButton(onClick = { dialogHapus = kategori }) { Text("Hapus") }
                            }
                        }
                    }
                }
            }
        }
    }

    if (dialogTambah) {
        DialogNamaKategori(
            judul = "Tambah Kategori",
            awal = "",
            onTutup = { dialogTambah = false },
            onSimpan = {
                dialogTambah = false
                viewModel.simpan(null, it)
            }
        )
    }
    dialogUbah?.let { kategori ->
        DialogNamaKategori(
            judul = "Ubah Kategori",
            awal = kategori.nama,
            onTutup = { dialogUbah = null },
            onSimpan = {
                dialogUbah = null
                viewModel.simpan(kategori.id, it)
            }
        )
    }
    dialogHapus?.let { kategori ->
        AlertDialog(
            onDismissRequest = { dialogHapus = null },
            title = { Text("Hapus kategori?") },
            text = { Text("\"${kategori.nama}\" akan dihapus. Produk yang masih memakainya tidak bisa dihapus kategorinya.") },
            confirmButton = {
                Button(onClick = {
                    dialogHapus = null
                    viewModel.hapus(kategori.id)
                }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { dialogHapus = null }) { Text("Batal") } }
        )
    }
}

@Composable
private fun DialogNamaKategori(
    judul: String,
    awal: String,
    onTutup: () -> Unit,
    onSimpan: (String) -> Unit
) {
    var nama by remember { mutableStateOf(awal) }
    var galat by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onTutup,
        title = { Text(judul) },
        text = {
            Column {
                OutlinedTextField(
                    value = nama,
                    onValueChange = {
                        nama = it
                        galat = null
                    },
                    label = { Text("Nama kategori") },
                    singleLine = true,
                    isError = galat != null,
                    modifier = Modifier.fillMaxWidth()
                )
                if (galat != null) {
                    Text(galat!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (nama.isBlank()) galat = "Nama kategori wajib diisi" else onSimpan(nama)
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onTutup) { Text("Batal") } }
    )
}
