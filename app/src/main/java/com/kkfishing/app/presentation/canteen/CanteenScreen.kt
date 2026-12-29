package com.kkfishing.app.presentation.canteen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kkfishing.app.ui.components.WhenState
import com.kkfishing.app.ui.Rupiah

// Canteen: daftar produk + tambah ke keranjang. Data lewat CanteenViewModel (MVVM).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CanteenScreen(
    onBack: () -> Unit,
    onOpenKeranjang: () -> Unit,
    viewModel: CanteenViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    val jumlahKeranjang by viewModel.jumlahKeranjang.collectAsStateWithLifecycle()
    val sedangMenambah by viewModel.sedangMenambah.collectAsStateWithLifecycle()

    val snackbar = remember { SnackbarHostState() }

    // Konfirmasi "berhasil ditambahkan ke keranjang" (atau pesan gagal) tampil
    // sebagai snackbar di bagian bawah layar.
    LaunchedEffect(pesan) {
        val teks = pesan
        if (teks != null) {
            snackbar.showSnackbar(teks)
            viewModel.bersihkanPesan()
        }
    }

    var selectedKategori by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("Canteen") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } },
                actions = {
                    TextButton(onClick = {
                        viewModel.muatKeranjang()
                        onOpenKeranjang()
                    }) {
                        Icon(
                            Icons.Filled.ShoppingCart,
                            contentDescription = "Keranjang",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (jumlahKeranjang > 0) "Keranjang ($jumlahKeranjang)" else "Keranjang")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            WhenState(state, onRetry = viewModel::muat, pesanKosong = "Belum ada produk kantin") { ui ->
                val filter = if (selectedKategori == null) ui.produk
                else ui.produk.filter { it.kategoriId == selectedKategori }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedKategori == null,
                            onClick = { selectedKategori = null },
                            label = { Text("Semua") }
                        )
                    }
                    items(ui.kategori) { k ->
                        FilterChip(
                            selected = selectedKategori == k.id,
                            onClick = { selectedKategori = k.id },
                            label = { Text(k.nama) }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filter) { p ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.nama, style = MaterialTheme.typography.titleMedium)
                                    Text("${Rupiah.format(p.harga)} · Stok: ${p.stok}")
                                }
                                Button(
                                    onClick = { viewModel.tambahKeKeranjang(p) },
                                    enabled = p.stok > 0 && sedangMenambah == null
                                ) {
                                    if (sedangMenambah == p.id) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text(if (p.stok > 0) "+ Tambah" else "Habis")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
