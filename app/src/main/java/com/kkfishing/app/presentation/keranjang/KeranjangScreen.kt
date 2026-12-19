package com.kkfishing.app.presentation.keranjang

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kkfishing.app.data.model.KeranjangItem
import com.kkfishing.app.data.model.ProdukKantin
import com.kkfishing.app.data.remote.ApiClient
import com.kkfishing.app.data.remote.KeranjangApi
import com.kkfishing.app.data.remote.ProdukApi
import com.kkfishing.app.data.repository.KeranjangRepository
import com.kkfishing.app.data.repository.ProdukRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeranjangScreen(
    onBack: () -> Unit,
    onCheckout: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val keranjangRepo = remember { KeranjangRepository(ApiClient.retrofit.create(KeranjangApi::class.java)) }
    val produkRepo = remember { ProdukRepository(ApiClient.retrofit.create(ProdukApi::class.java)) }

    var items by remember { mutableStateOf<List<KeranjangItem>>(emptyList()) }
    var produkList by remember { mutableStateOf<List<ProdukKantin>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf<String?>(null) }

    suspend fun load() {
        isLoading = true
        val keranjang = runCatching { keranjangRepo.getKeranjang() }.getOrDefault(emptyList())
        val produks = runCatching { produkRepo.getProduk() }.getOrDefault(emptyList())
        items = keranjang
        produkList = produks
        isLoading = false
    }

    LaunchedEffect(Unit) { load() }

    val itemsWithProduk = remember(items, produkList) {
        items.map { it.copy(produk = produkList.find { p -> p.id == it.produkKantinId }) }
    }

    val total = remember(itemsWithProduk) {
        itemsWithProduk.sumOf { (it.produk?.harga ?: 0.0) * it.jumlah }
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
                        scope.launch { load() }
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
            } else if (itemsWithProduk.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Keranjang kosong")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(itemsWithProduk) { item ->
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
                                            scope.launch {
                                                runCatching { keranjangRepo.updateItem(item.id, newJumlah) }
                                                load()
                                            }
                                        }
                                    ) { Text("-") }
                                    OutlinedButton(
                                        onClick = {
                                            scope.launch {
                                                runCatching { keranjangRepo.updateItem(item.id, item.jumlah + 1) }
                                                load()
                                            }
                                        }
                                    ) { Text("+") }
                                    TextButton(onClick = {
                                        scope.launch {
                                            runCatching { keranjangRepo.removeItem(item.id) }
                                            load()
                                        }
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
