package com.kkfishing.app.presentation.cashier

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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kkfishing.app.ui.components.AutoHapusPesan
import com.kkfishing.app.ui.components.PesanBar
import com.kkfishing.app.ui.components.WhenState
import com.kkfishing.app.ui.Rupiah

// Layar Kasir: proses pesanan + batalkan sebelum DIPROSES (stok kembali).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashierScreen(
    onBack: () -> Unit,
    // ADMIN hanya membaca (RBAC versi 3); KASIR memproses pesanan.
    bolehProses: Boolean = true,
    viewModel: CashierViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    AutoHapusPesan(pesan, viewModel::bersihkanPesan)

    var selectedStatus by remember { mutableStateOf<String?>(null) }
    var konfirmasiBatalId by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (bolehProses) "Pesanan Masuk" else "Daftar Pesanan") },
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

            WhenState(state, onRetry = viewModel::muat, pesanKosong = "Belum ada pesanan masuk") { list ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedStatus == null,
                        onClick = { selectedStatus = null },
                        label = { Text("Semua") }
                    )
                    FilterChip(
                        selected = selectedStatus == "PENDING",
                        onClick = { selectedStatus = "PENDING" },
                        label = { Text("Pending") }
                    )
                    FilterChip(
                        selected = selectedStatus == "DITERIMA",
                        onClick = { selectedStatus = "DITERIMA" },
                        label = { Text("Diterima") }
                    )
                    FilterChip(
                        selected = selectedStatus == "SELESAI",
                        onClick = { selectedStatus = "SELESAI" },
                        label = { Text("Selesai") }
                    )
                }

                val filtered = if (selectedStatus == null) list else list.filter { it.status == selectedStatus }
                val bisaBatal = setOf("PENDING", "DITERIMA")

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered) { pesanan ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    "Pesanan ${pesanan.kode ?: pesanan.id}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text("Booking: ${pesanan.bookingId} · Kolam: ${pesanan.kolamId}")
                                Text("Total: ${Rupiah.format(pesanan.totalHarga)}")
                                Text("Status: ${pesanan.status}")
                                Spacer(modifier = Modifier.height(8.dp))

                                if (bolehProses) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.ubahStatus(pesanan.id, "DITERIMA") },
                                        enabled = pesanan.status == "PENDING"
                                    ) { Text("Terima") }
                                    Button(
                                        onClick = { viewModel.ubahStatus(pesanan.id, "DIPROSES") },
                                        enabled = pesanan.status == "DITERIMA"
                                    ) { Text("Proses") }
                                    Button(
                                        onClick = { viewModel.ubahStatus(pesanan.id, "SIAP_DIANTAR") },
                                        enabled = pesanan.status == "DIPROSES"
                                    ) { Text("Siap") }
                                    Button(
                                        onClick = { viewModel.ubahStatus(pesanan.id, "SELESAI") },
                                        enabled = pesanan.status == "SIAP_DIANTAR"
                                    ) { Text("Selesai") }
                                }

                                if (bolehProses) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = { konfirmasiBatalId = pesanan.id },
                                        enabled = pesanan.status in bisaBatal
                                    ) {
                                        Text(if (pesanan.status in bisaBatal) "Batalkan Pesanan" else "Tidak bisa dibatalkan (sudah DIPROSES)")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val idBatal = konfirmasiBatalId
    if (idBatal != null) {
        AlertDialog(
            onDismissRequest = { konfirmasiBatalId = null },
            title = { Text("Batalkan pesanan?") },
            text = { Text("Pesanan #$idBatal akan dibatalkan dan stok produk dikembalikan.") },
            confirmButton = {
                TextButton(onClick = {
                    konfirmasiBatalId = null
                    viewModel.batalkan(idBatal)
                }) { Text("Ya, batalkan") }
            },
            dismissButton = {
                TextButton(onClick = { konfirmasiBatalId = null }) { Text("Tidak") }
            }
        )
    }
}
