package com.kkfishing.app.presentation.canteen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kkfishing.app.data.local.Session
import com.kkfishing.app.data.model.Kategori
import com.kkfishing.app.data.model.ProdukKantin
import com.kkfishing.app.data.remote.ApiClient
import com.kkfishing.app.data.remote.KategoriApi
import com.kkfishing.app.data.remote.KeranjangApi
import com.kkfishing.app.data.remote.ProdukApi
import com.kkfishing.app.data.repository.KategoriRepository
import com.kkfishing.app.data.repository.KeranjangRepository
import com.kkfishing.app.data.repository.ProdukRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CanteenScreen(
    onBack: () -> Unit,
    onOpenKeranjang: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val kategoriRepo = remember { KategoriRepository(ApiClient.retrofit.create(KategoriApi::class.java)) }
    val produkRepo = remember { ProdukRepository(ApiClient.retrofit.create(ProdukApi::class.java)) }
    val keranjangRepo = remember { KeranjangRepository(ApiClient.retrofit.create(KeranjangApi::class.java)) }

    var kategoriList by remember { mutableStateOf<List<Kategori>>(emptyList()) }
    var produkList by remember { mutableStateOf<List<ProdukKantin>>(emptyList()) }
    var selectedKategori by remember { mutableStateOf<Int?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        isLoading = true
        kategoriList = runCatching { kategoriRepo.getKategori() }.getOrDefault(emptyList())
        produkList = runCatching { produkRepo.getProduk() }.getOrDefault(emptyList())
        isLoading = false
    }

    val filtered = remember(produkList, selectedKategori) {
        if (selectedKategori == null) produkList
        else produkList.filter { it.kategoriId == selectedKategori }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Canteen") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Back") }
                },
                actions = {
                    TextButton(onClick = onOpenKeranjang) { Text("Keranjang") }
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
            } else {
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
                    items(kategoriList) { k ->
                        FilterChip(
                            selected = selectedKategori == k.id,
                            onClick = { selectedKategori = k.id },
                            label = { Text(k.nama) }
                        )
                    }
                }

                message?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered) { p ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.nama, style = MaterialTheme.typography.titleMedium)
                                    Text("Rp ${p.harga} | Stok: ${p.stok}")
                                }
                                Button(
                                    onClick = {
                                        val userId = Session.currentUser?.id ?: 0
                                        if (userId == 0) {
                                            message = "Login dulu"
                                        } else {
                                            scope.launch {
                                                runCatching { keranjangRepo.addItem(userId, p.id, 1) }
                                                message = "Ditambahkan ke keranjang"
                                            }
                                        }
                                    },
                                    enabled = p.stok > 0
                                ) {
                                    Text("+")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
