package com.kkfishing.app.presentation.transaksi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kkfishing.app.data.model.Transaksi

// Layar transaksi: HANYA untuk ADMIN (backend mengembalikan 403 untuk kasir/customer).
// Admin mencatat pembayaran pesanan/booking, melihat daftar, memfilter, dan menandai LUNAS.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransaksiScreen(
    transaksiList: List<Transaksi>,
    pesan: String?,
    onRefresh: () -> Unit,
    onTerapkanFilter: (status: String?, metodeBayar: String?, dari: String?, sampai: String?) -> Unit,
    onTandaiLunas: (Int) -> Unit,
    onCreateTransaksi: (pesananId: Int?, bookingId: Int?, metodeBayar: String) -> Unit,
    onBack: () -> Unit
) {
    var statusFilter by remember { mutableStateOf<String?>(null) }
    var metodeFilter by remember { mutableStateOf<String?>(null) }
    var dariFilter by remember { mutableStateOf("") }
    var sampaiFilter by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transaksi (Admin)") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } },
                actions = {
                    TextButton(onClick = { showDialog = true }) { Text("Catat") }
                    TextButton(onClick = onRefresh) { Text("Refresh") }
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
            // Filter status
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = statusFilter == null,
                    onClick = { statusFilter = null },
                    label = { Text("Semua") }
                )
                FilterChip(
                    selected = statusFilter == "BELUM_LUNAS",
                    onClick = { statusFilter = "BELUM_LUNAS" },
                    label = { Text("Belum Lunas") }
                )
                FilterChip(
                    selected = statusFilter == "LUNAS",
                    onClick = { statusFilter = "LUNAS" },
                    label = { Text("Lunas") }
                )
            }

            // Filter metode
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = metodeFilter == null,
                    onClick = { metodeFilter = null },
                    label = { Text("Semua metode") }
                )
                FilterChip(
                    selected = metodeFilter == "TUNAI",
                    onClick = { metodeFilter = "TUNAI" },
                    label = { Text("TUNAI") }
                )
                FilterChip(
                    selected = metodeFilter == "TRANSFER",
                    onClick = { metodeFilter = "TRANSFER" },
                    label = { Text("TRANSFER") }
                )
            }

            // Filter tanggal (dibayar_pada)
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = dariFilter,
                    onValueChange = { dariFilter = it },
                    label = { Text("Dari (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = sampaiFilter,
                    onValueChange = { sampaiFilter = it },
                    label = { Text("Sampai") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = {
                    onTerapkanFilter(
                        statusFilter,
                        metodeFilter,
                        dariFilter.ifBlank { null },
                        sampaiFilter.ifBlank { null }
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Terapkan Filter") }

            Spacer(modifier = Modifier.height(4.dp))

            if (pesan != null) {
                Text(pesan, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(4.dp))
            }

            if (transaksiList.isEmpty()) {
                Text("Belum ada transaksi untuk filter ini.")
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(transaksiList) { t ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "${t.kode ?: "TRX-${t.id}"} · ${t.target}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text("Metode: ${t.metodeBayar} · Status: ${t.status}")
                            Text("Total: Rp ${formatRupiah(t.totalBayar)}")
                            Text("Dibayar pada: ${t.dibayarPada ?: "-"}")
                            if (t.buktiBayar != null) Text("Bukti: ${t.buktiBayar}")
                            if (t.status != "LUNAS") {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(onClick = { onTandaiLunas(t.id) }) {
                                    Text("Tandai Lunas")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        var tipe by remember { mutableStateOf("PESANAN") }
        var idTarget by remember { mutableStateOf("") }
        var metode by remember { mutableStateOf("TUNAI") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Catat Transaksi") },
            text = {
                Column {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = tipe == "PESANAN",
                            onClick = { tipe = "PESANAN" },
                            label = { Text("Pesanan") }
                        )
                        FilterChip(
                            selected = tipe == "BOOKING",
                            onClick = { tipe = "BOOKING" },
                            label = { Text("Booking") }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = idTarget,
                        onValueChange = { idTarget = it.filter { c -> c.isDigit() } },
                        label = { Text(if (tipe == "PESANAN") "ID Pesanan" else "ID Booking") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = metode == "TUNAI",
                            onClick = { metode = "TUNAI" },
                            label = { Text("TUNAI") }
                        )
                        FilterChip(
                            selected = metode == "TRANSFER",
                            onClick = { metode = "TRANSFER" },
                            label = { Text("TRANSFER") }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Total dihitung otomatis oleh server dari data pesanan/booking. " +
                            "Bukti bayar (opsional, khusus TRANSFER) diunggah lewat web/API admin.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = idTarget.isNotBlank(),
                    onClick = {
                        val id = idTarget.toIntOrNull()
                        if (id != null) {
                            showDialog = false
                            onCreateTransaksi(
                                if (tipe == "PESANAN") id else null,
                                if (tipe == "BOOKING") id else null,
                                metode
                            )
                        }
                    }
                ) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Batal") }
            }
        )
    }
}

private fun formatRupiah(nilai: Double): String {
    val bulat = nilai.toLong()
    val teks = bulat.toString()
    val reversed = teks.reversed().chunked(3).joinToString(".").reversed()
    return reversed
}
