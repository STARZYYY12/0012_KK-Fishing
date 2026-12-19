package com.kkfishing.app.presentation.keranjang

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kkfishing.app.data.local.Session
import com.kkfishing.app.data.model.KeranjangItem
import com.kkfishing.app.data.remote.ApiClient
import com.kkfishing.app.data.remote.KeranjangApi
import com.kkfishing.app.data.repository.KeranjangRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeranjangScreen(
    onBack: () -> Unit,
    onCheckout: () -> Unit
) {
    val context = LocalContext.current
    val keranjangRepo = remember { KeranjangRepository(ApiClient.retrofit.create(KeranjangApi::class.java)) }

    var items by remember { mutableStateOf<List<KeranjangItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf<String?>(null) }

    suspend fun load() {
        isLoading = true
        items = runCatching { keranjangRepo.getKeranjang() }.getOrDefault(emptyList())
        isLoading = false
    }

    LaunchedEffect(Unit) { load() }

    val total = remember(items) {
        items.sumOf { (it.produk?.harga ?: 0.0) * it.jumlah }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Keranjang") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Back") }
                },
                actions = {
                    TextButton(onClick = {
                        runCatching { keranjangRepo.addItem(Session.currentUser?.id ?: 0, 0, 1) }
                        load()
                    }) { Text("Refresh") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (items.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Keranjang kosong")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items) { item ->
                        val produk = item.produk
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(produk?.nama ?: "Produk ${item.produkKantinId}", style = MaterialTheme.typography.titleMedium)
                                Text("Rp ${produk?.harga ?: 0.0} x ${item.jumlah}")
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val newJumlah = (item.jumlah - 1).coerceAtLeast(1)
                                            runCatching { keranjangRepo.updateItem(item.id, newJumlah) }
                                            load()
                                        }
                                    ) { Text("-") }
                                    OutlinedButton(
                                        onClick = {
                                            runCatching { keranjangRepo.updateItem(item.id, item.jumlah + 1) }
                                            load()
                                        }
                                    ) { Text("+") }
                                    TextButton(onClick = {
                                        runCatching { keranjangRepo.removeItem(item.id) }
                                        load()
                                    }) { Text("Hapus") }
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Total: Rp $total",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.titleMedium
                )
                Button(
                    onClick = onCheckout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Text("Buat Pesanan")
                }
            }

            message?.let {
                Text(it, modifier = Modifier.padding(12.dp))
            }
        }
    }
}
