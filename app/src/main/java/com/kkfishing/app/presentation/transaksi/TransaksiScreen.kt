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
import androidx.compose.foundation.layout.size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import com.kkfishing.app.core.UrlUnggahan
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kkfishing.app.ui.components.AutoHapusPesan
import com.kkfishing.app.ui.components.PesanBar
import com.kkfishing.app.ui.components.TanggalField
import com.kkfishing.app.ui.components.WhenState
import com.kkfishing.app.ui.Rupiah

// Transaksi (KASIR, RBAC versi 3): catat pembayaran pesanan/booking, filter, tandai LUNAS dengan metode.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransaksiScreen(
    onBack: () -> Unit,
    viewModel: TransaksiViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    AutoHapusPesan(pesan, viewModel::bersihkanPesan)

    var statusFilter by remember { mutableStateOf<String?>(null) }
    var metodeFilter by remember { mutableStateOf<String?>(null) }
    var dariFilter by remember { mutableStateOf("") }
    var sampaiFilter by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var lunasUntuk by remember { mutableStateOf<Int?>(null) }

    // Photo Picker untuk bukti bayar (tanpa permission tambahan).
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var targetBukti by remember { mutableStateOf<Int?>(null) }
    val pemilihBukti = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val id = targetBukti
        targetBukti = null
        if (uri != null && id != null) {
            val tipe = context.contentResolver.getType(uri) ?: "image/jpeg"
            scope.launch {
                val bytes = withContext(Dispatchers.IO) {
                    runCatching { context.contentResolver.openInputStream(uri)?.use { it.readBytes() } }.getOrNull()
                }
                viewModel.unggahBukti(id, bytes, tipe)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transaksi") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } },
                actions = {
                    TextButton(onClick = { showDialog = true }) { Text("Catat") }
                    TextButton(onClick = { viewModel.muat() }) { Text("Refresh") }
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
            PesanBar(pesan)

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

            Row(verticalAlignment = Alignment.CenterVertically) {
                TanggalField(
                    label = "Dari",
                    tanggal = dariFilter,
                    onTanggal = { dariFilter = it },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                TanggalField(
                    label = "Sampai",
                    tanggal = sampaiFilter,
                    onTanggal = { sampaiFilter = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = {
                    viewModel.terapkanFilter(
                        statusFilter,
                        metodeFilter,
                        dariFilter.ifBlank { null },
                        sampaiFilter.ifBlank { null }
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Terapkan Filter") }

            Spacer(modifier = Modifier.height(4.dp))

            WhenState(
                state = state,
                onRetry = viewModel::muat,
                pesanKosong = "Belum ada transaksi untuk filter ini"
            ) { list ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(list) { t ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    "${t.kode ?: "TRX-${t.id}"} · ${t.target}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text("Metode: ${t.metodeBayar ?: "Bayar nanti"} · Status: ${t.status}")
                                Text("Total: ${Rupiah.format(t.totalBayar)}" +
                                    if (t.beratKg != null) " · berat ${t.beratKg} kg" else "")
                                Text("Dibayar pada: ${t.dibayarPada ?: "-"}")

                                // Bukti bayar (hanya relevan untuk TRANSFER)
                                val urlBukti = UrlUnggahan.penuh(t.buktiBayar)
                                if (urlBukti != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    AsyncImage(
                                        model = urlBukti,
                                        contentDescription = "Bukti bayar ${t.kode ?: t.id}",
                                        modifier = Modifier.size(96.dp),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (t.metodeBayar == "TRANSFER") {
                                        OutlinedButton(onClick = {
                                            targetBukti = t.id
                                            pemilihBukti.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }) { Text(if (t.buktiBayar == null) "Unggah Bukti" else "Ganti Bukti") }
                                    }
                                    if (t.status != "LUNAS") {
                                        OutlinedButton(onClick = { lunasUntuk = t.id }) {
                                            Text("Tandai Lunas")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    lunasUntuk?.let { id ->
        AlertDialog(
            onDismissRequest = { lunasUntuk = null },
            title = { Text("Tandai lunas") },
            text = { Text("Pilih metode pembayaran yang diterima kasir.") },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = {
                        lunasUntuk = null
                        viewModel.tandaiLunas(id, "TUNAI")
                    }) { Text("TUNAI") }
                    Button(onClick = {
                        lunasUntuk = null
                        viewModel.tandaiLunas(id, "TRANSFER")
                    }) { Text("TRANSFER") }
                }
            },
            dismissButton = { TextButton(onClick = { lunasUntuk = null }) { Text("Batal") } }
        )
    }

    if (showDialog) {
        var tipe by remember { mutableStateOf("PESANAN") }
        var idTarget by remember { mutableStateOf("") }
        var metode by remember { mutableStateOf("TUNAI") }
        var berat by remember { mutableStateOf("") }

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
                    // Berat hanya untuk booking kolam kiloan; server menghitung total = berat x harga/kg.
                    OutlinedTextField(
                        value = berat,
                        onValueChange = { input -> berat = input.filter { it.isDigit() || it == '.' || it == ',' } },
                        label = { Text("Berat (kg) — khusus booking kolam kiloan") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = berat.isNotBlank() && (berat.replace(',', '.').toDoubleOrNull() ?: 0.0) <= 0.0
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Total dihitung otomatis server dari pesanan/booking. " +
                            "Untuk kolam kiloan, total = berat x harga per kg.",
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
                            viewModel.catat(
                                if (tipe == "PESANAN") id else null,
                                if (tipe == "BOOKING") id else null,
                                metode,
                                berat.replace(',', '.').toDoubleOrNull()
                            )
                        }
                    }
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Batal") } }
        )
    }
}
