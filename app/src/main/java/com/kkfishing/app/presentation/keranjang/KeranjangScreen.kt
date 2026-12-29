package com.kkfishing.app.presentation.keranjang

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
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kkfishing.app.ui.components.AutoHapusPesan
import com.kkfishing.app.ui.components.PesanBar
import com.kkfishing.app.ui.components.WhenState
import com.kkfishing.app.ui.Rupiah

// Keranjang: ubah jumlah/hapus item lalu buat pesanan (butuh bookingId + kolamId).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeranjangScreen(
    onBack: () -> Unit,
    onPesananDibuat: () -> Unit,
    viewModel: KeranjangViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    val pesananDibuat by viewModel.pesananDibuat.collectAsStateWithLifecycle()

    AutoHapusPesan(pesan, viewModel::bersihkanPesan)

    LaunchedEffect(pesananDibuat) {
        if (pesananDibuat != null) {
            viewModel.resetPesananDibuat()
            onPesananDibuat()
        }
    }

    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Keranjang") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } },
                actions = { TextButton(onClick = { viewModel.muat() }) { Text("Refresh") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            PesanBar(pesan)

            WhenState(state, onRetry = viewModel::muat, pesanKosong = "Keranjang kosong") { ui ->
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ui.baris) { baris ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    baris.produk?.nama ?: "Produk ${baris.item.produkKantinId}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text("${Rupiah.format(baris.produk?.harga ?: 0.0)} x ${baris.item.jumlah} = ${Rupiah.format(baris.subtotal)}")
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = {
                                        viewModel.ubahJumlah(baris.item.id, baris.item.jumlah - 1)
                                    }) { Text("-") }
                                    OutlinedButton(onClick = {
                                        viewModel.ubahJumlah(baris.item.id, baris.item.jumlah + 1)
                                    }) { Text("+") }
                                    TextButton(onClick = { viewModel.hapus(baris.item.id) }) { Text("Hapus") }
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Total: ${Rupiah.format(ui.total)}",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.titleMedium
                )
                Button(
                    onClick = { showDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) { Text("Buat Pesanan") }
            }
        }
    }

    if (showDialog) {
        var bookingId by remember { mutableStateOf("") }
        var kolamId by remember { mutableStateOf("") }
        var nomorLapak by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Buat Pesanan") },
            text = {
                Column {
                    Text(
                        "Pesanan butuh booking yang sudah DISETUJUI/BERLANGSUNG.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = bookingId,
                        onValueChange = { bookingId = it.filter { c -> c.isDigit() } },
                        label = { Text("ID Booking") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = kolamId,
                        onValueChange = { kolamId = it.filter { c -> c.isDigit() } },
                        label = { Text("ID Kolam") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // Nomor lapak = target pengantaran kasir (1..kapasitas kolam booking).
                    OutlinedTextField(
                        value = nomorLapak,
                        onValueChange = { nomorLapak = it.filter { c -> c.isDigit() } },
                        label = { Text("Nomor Lapak (1..kapasitas kolam)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = bookingId.isNotBlank() && kolamId.isNotBlank() && nomorLapak.isNotBlank(),
                    onClick = {
                        val b = bookingId.toIntOrNull()
                        val k = kolamId.toIntOrNull()
                        val l = nomorLapak.toIntOrNull()
                        if (b != null && k != null && l != null) {
                            showDialog = false
                            viewModel.buatPesanan(b, k, l)
                        }
                    }
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Batal") } }
        )
    }
}
