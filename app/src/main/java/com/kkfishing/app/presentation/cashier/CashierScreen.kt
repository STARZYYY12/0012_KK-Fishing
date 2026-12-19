package com.kkfishing.app.presentation.cashier

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kkfishing.app.data.model.Pesanan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashierScreen(
    pesananList: List<Pesanan>,
    onRefresh: () -> Unit,
    onUpdateStatus: (Int, String) -> Unit
) {
    var selectedStatus by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kasir") },
                actions = {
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

            val filtered = if (selectedStatus == null) pesananList
                else pesananList.filter { it.status == selectedStatus }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered) { pesanan ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Pesanan ${pesanan.kode}", style = MaterialTheme.typography.titleMedium)
                            Text("Booking: ${pesanan.bookingId}, Kolam: ${pesanan.kolamId}")
                            Text("Total: Rp ${pesanan.totalHarga}")
                            Text("Status: ${pesanan.status}")
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onUpdateStatus(pesanan.id, "DITERIMA") },
                                    enabled = pesanan.status == "PENDING"
                                ) { Text("Terima") }
                                Button(
                                    onClick = { onUpdateStatus(pesanan.id, "DIPROSES") },
                                    enabled = pesanan.status == "DITERIMA"
                                ) { Text("Proses") }
                                Button(
                                    onClick = { onUpdateStatus(pesanan.id, "SIAP_DIANTAR") },
                                    enabled = pesanan.status == "DIPROSES"
                                ) { Text("Siap Diantar") }
                                Button(
                                    onClick = { onUpdateStatus(pesanan.id, "SELESAI") },
                                    enabled = pesanan.status == "SIAP_DIANTAR"
                                ) { Text("Selesai") }
                            }
                        }
                    }
                }
            }
        }
    }
}
