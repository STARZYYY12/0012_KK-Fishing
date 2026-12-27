package com.kkfishing.app.presentation.canteen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kkfishing.app.ui.components.AutoHapusPesan
import com.kkfishing.app.ui.components.PesanBar
import com.kkfishing.app.ui.components.WhenState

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
    AutoHapusPesan(pesan, viewModel::bersihkanPesan)

    var selectedKategori by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Canteen") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } },
                actions = { TextButton(onClick = onOpenKeranjang) { Text("Keranjang") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            PesanBar(pesan)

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
                                    Text("Rp ${p.harga} · Stok: ${p.stok}")
                                }
                                Button(
                                    onClick = { viewModel.tambahKeKeranjang(p.id) },
                                    enabled = p.stok > 0
                                ) { Text("+") }
                            }
                        }
                    }
                }
            }
        }
    }
}
