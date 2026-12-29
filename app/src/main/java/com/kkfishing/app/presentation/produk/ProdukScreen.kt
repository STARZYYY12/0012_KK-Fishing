package com.kkfishing.app.presentation.produk

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.kkfishing.app.data.model.ProdukKantin
import com.kkfishing.app.core.UrlUnggahan
import com.kkfishing.app.ui.UiState
import com.kkfishing.app.ui.components.AutoHapusPesan
import com.kkfishing.app.ui.components.PesanBar
import com.kkfishing.app.ui.components.WhenState
import com.kkfishing.app.ui.Rupiah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Kelola produk kantin + foto produk (ADMIN).
// Foto dipilih lewat Android Photo Picker (tanpa permission tambahan) lalu diunggah
// ke backend yang menyimpannya di uploads/produk/.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProdukScreen(
    onBack: () -> Unit,
    viewModel: ProdukViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    AutoHapusPesan(pesan, viewModel::bersihkanPesan)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showForm by remember { mutableStateOf(false) }
    var sedangedit by remember { mutableStateOf<ProdukKantin?>(null) }
    var hapusId by remember { mutableStateOf<Int?>(null) }
    var targetFoto by remember { mutableStateOf<Int?>(null) }

    // Photo Picker: tidak butuh izin storage/kamera.
    val pemilihFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val id = targetFoto
        targetFoto = null
        if (uri != null && id != null) {
            val tipe = context.contentResolver.getType(uri) ?: "image/jpeg"
            scope.launch {
                val bytes = withContext(Dispatchers.IO) {
                    runCatching { context.contentResolver.openInputStream(uri)?.use { it.readBytes() } }.getOrNull()
                }
                viewModel.uploadFoto(id, bytes, tipe)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelola Produk") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } },
                actions = {
                    TextButton(onClick = {
                        sedangedit = null
                        showForm = true
                    }) { Text("Tambah") }
                    TextButton(onClick = { viewModel.muat() }) { Text("Refresh") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            PesanBar(pesan)

            WhenState(state, onRetry = viewModel::muat, pesanKosong = "Belum ada produk") { ui ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ui.produk) { p ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val url = UrlUnggahan.penuh(p.fotoUrl)
                                AsyncImage(
                                    model = url,
                                    contentDescription = if (url == null) null else "Foto ${p.nama}",
                                    modifier = Modifier
                                        .size(64.dp)
                                        .padding(end = 12.dp),
                                    contentScale = ContentScale.Crop
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.nama, style = MaterialTheme.typography.titleMedium)
                                    Text("Kode: ${p.kode ?: "-"} · ${Rupiah.format(p.harga)} · Stok ${p.stok}")
                                    Text("Kategori #${p.kategoriId} · ${if (p.isAktif) "Aktif" else "Nonaktif"}")
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = {
                                            sedangedit = p
                                            showForm = true
                                        }) { Text("Ubah") }
                                        OutlinedButton(onClick = {
                                            targetFoto = p.id
                                            pemilihFoto.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }) { Text(if (p.fotoUrl == null) "Pilih Foto" else "Ganti Foto") }
                                        OutlinedButton(onClick = { hapusId = p.id }) { Text("Hapus") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        val awal = sedangedit
        val daftarKategori = (state as? UiState.Success<ProdukUi>)?.data?.kategori ?: emptyList()

        var nama by remember { mutableStateOf(awal?.nama ?: "") }
        var kode by remember { mutableStateOf(awal?.kode ?: "") }
        var kategoriId by remember { mutableStateOf(awal?.kategoriId ?: 0) }
        var harga by remember { mutableStateOf(awal?.harga?.takeIf { it > 0 }?.toInt()?.toString() ?: "") }
        var stok by remember { mutableStateOf((awal?.stok ?: 0).toString()) }
        var aktif by remember { mutableStateOf(awal?.isAktif ?: true) }

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (awal == null) "Tambah Produk" else "Ubah Produk") },
            text = {
                Column {
                    OutlinedTextField(
                        value = nama, onValueChange = { nama = it },
                        label = { Text("Nama produk") }, singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = kode, onValueChange = { kode = it },
                        label = { Text("Kode (mis. PRD006)") }, singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Kategori", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        daftarKategori.forEach { k ->
                            FilterChip(
                                selected = kategoriId == k.id,
                                onClick = { kategoriId = k.id },
                                label = { Text(k.nama) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = harga,
                        onValueChange = { harga = it.filter { c -> c.isDigit() } },
                        label = { Text("Harga (Rp)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = stok,
                        onValueChange = { stok = it.filter { c -> c.isDigit() } },
                        label = { Text("Stok") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = aktif, onClick = { aktif = true }, label = { Text("Aktif") })
                        FilterChip(selected = !aktif, onClick = { aktif = false }, label = { Text("Nonaktif") })
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    // Foto produk di dalam form: hanya untuk produk yang sudah tersimpan.
                    if (awal != null) {
                        OutlinedButton(onClick = {
                            showForm = false
                            targetFoto = awal.id
                            pemilihFoto.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }) {
                            Text(if (awal.fotoUrl == null) "Pilih Foto Produk" else "Ganti Foto Produk")
                        }
                        val urlForm = UrlUnggahan.penuh(awal.fotoUrl)
                        if (urlForm != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            AsyncImage(
                                model = urlForm,
                                contentDescription = "Foto ${awal.nama}",
                                modifier = Modifier.size(80.dp),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Text(
                        "Foto produk memakai Android Photo Picker, JPEG/PNG maksimal 2 MB. " +
                            "Untuk produk baru, simpan dulu lalu pilih fotonya.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showForm = false
                    viewModel.simpan(
                        id = awal?.id,
                        kode = kode.trim().ifBlank { null },
                        nama = nama,
                        kategoriId = kategoriId,
                        harga = harga.toDoubleOrNull() ?: 0.0,
                        stok = stok.toIntOrNull() ?: 0,
                        isAktif = aktif
                    )
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )
    }

    val idHapus = hapusId
    if (idHapus != null) {
        AlertDialog(
            onDismissRequest = { hapusId = null },
            title = { Text("Hapus produk?") },
            text = { Text("Produk #$idHapus dan fotonya akan dihapus.") },
            confirmButton = {
                TextButton(onClick = {
                    hapusId = null
                    viewModel.hapus(idHapus)
                }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { hapusId = null }) { Text("Batal") } }
        )
    }
}
