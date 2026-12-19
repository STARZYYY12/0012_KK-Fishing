package com.kkfishing.app.presentation.transaksi

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kkfishing.app.data.model.Transaksi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransaksiScreen(
    transaksiList: List<Transaksi>,
    onRefresh: () -> Unit,
    onCreateTransaksi: (Int, String, String, Double, String?) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var pesananId by remember { mutableStateOf("") }
    var metodeBayar by remember { mutableStateOf("CASH") }
    var status by remember { mutableStateOf("LUNAS") }
    var totalBayar by remember { mutableStateOf("") }
    var tanggalBayar by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transaksi") },
                actions = {
                    TextButton(onClick = { showDialog = true }) { Text("Buat") }
                    TextButton(onClick = onRefresh) { Text("Refresh") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(transaksiList) { t ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Transaksi ${t.kode}", style = MaterialTheme.typography.titleMedium)
                            Text("Pesanan: ${t.pesananId}")
                            Text("Metode: ${t.metodeBayar}, Status: ${t.status}")
                            Text("Total: Rp ${t.totalBayar}, Tgl: ${t.tanggalBayar ?: "-"}")
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Buat Transaksi") },
            text = {
                Column {
                    OutlinedTextField(value = pesananId, onValueChange = { pesananId = it }, label = { Text("Pesanan ID") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = totalBayar, onValueChange = { totalBayar = it }, label = { Text("Total Bayar") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = tanggalBayar, onValueChange = { tanggalBayar = it }, label = { Text("Tanggal (YYYY-MM-DD)") })
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        FilterChip(selected = metodeBayar == "CASH", onClick = { metodeBayar = "CASH" }, label = { Text("CASH") })
                        Spacer(modifier = Modifier.width(8.dp))
                        FilterChip(selected = metodeBayar == "QRIS", onClick = { metodeBayar = "QRIS" }, label = { Text("QRIS") })
                        Spacer(modifier = Modifier.width(8.dp))
                        FilterChip(selected = metodeBayar == "E_WALLET", onClick = { metodeBayar = "E_WALLET" }, label = { Text("E-WALLET") })
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        FilterChip(selected = status == "LUNAS", onClick = { status = "LUNAS" }, label = { Text("Lunas") })
                        Spacer(modifier = Modifier.width(8.dp))
                        FilterChip(selected = status == "BELUM_LUNAS", onClick = { status = "BELUM_LUNAS" }, label = { Text("Belum Lunas") })
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    onCreateTransaksi(
                        pesananId.toIntOrNull() ?: 0,
                        metodeBayar,
                        status,
                        totalBayar.toDoubleOrNull() ?: 0.0,
                        tanggalBayar.ifEmpty { null }
                    )
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Batal") }
            }
        )
    }
}
