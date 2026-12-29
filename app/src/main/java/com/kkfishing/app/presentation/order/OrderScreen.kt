package com.kkfishing.app.presentation.order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kkfishing.app.ui.components.WhenState
import com.kkfishing.app.ui.Rupiah

// Daftar pesanan (tampilan saja). Ubah status/batal hanya di layar Kasir.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderScreen(
    onBack: () -> Unit,
    viewModel: OrderViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var selectedStatus by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pesanan") },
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
            WhenState(state, onRetry = viewModel::muat, pesanKosong = "Belum ada pesanan") { list ->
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
                        selected = selectedStatus == "DIPROSES",
                        onClick = { selectedStatus = "DIPROSES" },
                        label = { Text("Diproses") }
                    )
                    FilterChip(
                        selected = selectedStatus == "SELESAI",
                        onClick = { selectedStatus = "SELESAI" },
                        label = { Text("Selesai") }
                    )
                }

                val filtered = if (selectedStatus == null) list else list.filter { it.status == selectedStatus }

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
                            }
                        }
                    }
                }
            }
        }
    }
}
