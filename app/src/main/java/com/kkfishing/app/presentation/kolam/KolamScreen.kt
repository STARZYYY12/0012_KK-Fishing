package com.kkfishing.app.presentation.kolam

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kkfishing.app.data.model.Kolam
import com.kkfishing.app.ui.components.AutoHapusPesan
import com.kkfishing.app.ui.components.JamField
import com.kkfishing.app.ui.components.PesanBar
import com.kkfishing.app.ui.components.WhenState
import com.kkfishing.app.ui.Rupiah

// Kelola kolam + tarif per jam (ADMIN). Tarif wajib > 0 supaya customer bisa booking.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KolamScreen(
    onBack: () -> Unit,
    onAturSesi: (Int) -> Unit,
    viewModel: KolamViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    AutoHapusPesan(pesan, viewModel::bersihkanPesan)

    var showForm by remember { mutableStateOf(false) }
    var sedangedit by remember { mutableStateOf<Kolam?>(null) }
    var hapusId by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelola Kolam") },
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

            WhenState(state, onRetry = viewModel::muat, pesanKosong = "Belum ada kolam. Tambahkan kolam + tarif.") { list ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(list) { k ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    "${k.nama} (${k.kode ?: "-"})",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text("Jenis pemancingan: ${k.jenisIkan ?: "-"}")
                                Text("Jumlah lapak: ${k.kapasitas} lapak")
                                Text(
                                    if (k.sistem == "KILOAN") "Sistem: KILOAN (buka terus, bayar per kg)"
                                    else "Sistem: SESI (jadwal sesi ditentukan admin)"
                                )
                                Text(
                                    if (k.harga > 0) {
                                        if (k.sistem == "KILOAN") "Tarif: ${Rupiah.format(k.harga)} / kg"
                                        else "Tarif: ${Rupiah.format(k.harga)} / sesi · ${k.durasiJam} jam per sesi"
                                    } else {
                                        "Tarif BELUM diset (customer tidak bisa booking)"
                                    },
                                    color = if (k.harga > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error
                                )
                                Text("Status: ${k.status}")
                                if (k.sistem == "KILOAN" && k.jamBuka != null && k.jamTutup != null) {
                                    Text("Jam operasional: ${k.jamBuka.take(5)} - ${k.jamTutup.take(5)}")
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = {
                                        sedangedit = k
                                        showForm = true
                                    }) { Text("Ubah") }
                                    if (k.sistem == "SESI") {
                                        OutlinedButton(onClick = { onAturSesi(k.id) }) { Text("Atur Sesi") }
                                    }
                                    OutlinedButton(onClick = { hapusId = k.id }) { Text("Hapus") }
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
        var nama by remember { mutableStateOf(awal?.nama ?: "") }
        var kode by remember { mutableStateOf(awal?.kode ?: "") }
        var jenisIkan by remember { mutableStateOf(awal?.jenisIkan ?: "") }
        var kapasitas by remember { mutableStateOf((awal?.kapasitas ?: 0).toString()) }
        var harga by remember { mutableStateOf(awal?.harga?.takeIf { it > 0 }?.toInt()?.toString() ?: "") }
        var durasiJam by remember { mutableStateOf((awal?.durasiJam ?: 1).toString()) }
        var sistem by remember { mutableStateOf(awal?.sistem ?: "SESI") }
        var jamBuka by remember { mutableStateOf(awal?.jamBuka?.take(5) ?: "08:00") }
        var jamTutup by remember { mutableStateOf(awal?.jamTutup?.take(5) ?: "23:00") }
        var status by remember { mutableStateOf(awal?.status ?: "TERSEDIA") }

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (awal == null) "Tambah Kolam" else "Ubah Detail Kolam") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = nama, onValueChange = { nama = it },
                        label = { Text("Nama kolam") }, singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = kode, onValueChange = { kode = it },
                        label = { Text("Kode (mis. KF001)") }, singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Jenis pemancingan: pilih cepat atau tulis sendiri.
                    Text("Jenis pemancingan", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Nila", "Lele", "Mas", "Patin").forEach { j ->
                            FilterChip(
                                selected = jenisIkan.equals(j, ignoreCase = true),
                                onClick = { jenisIkan = j },
                                label = { Text(j) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = jenisIkan, onValueChange = { jenisIkan = it },
                        label = { Text("Jenis pemancingan (bisa diketik)") }, singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Sistem kolam menentukan cara booking-nya.
                    Text("Sistem kolam", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = sistem == "SESI",
                            onClick = { sistem = "SESI" },
                            label = { Text("SESI (jadwal)") }
                        )
                        FilterChip(
                            selected = sistem == "KILOAN",
                            onClick = { sistem = "KILOAN" },
                            label = { Text("KILOAN (buka terus)") }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    // Jam operasional hanya untuk kolam KILOAN (SESI memakai jam sesi).
                    if (sistem == "KILOAN") {
                        Text("Jam operasional (WIB)", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            JamField(
                                label = "Jam buka",
                                jam = jamBuka,
                                onJam = { jamBuka = it },
                                jamAwal = 8 to 0,
                                modifier = Modifier.weight(1f)
                            )
                            JamField(
                                label = "Jam tutup",
                                jam = jamTutup,
                                onJam = { jamTutup = it },
                                jamAwal = 23 to 0,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    OutlinedTextField(
                        value = kapasitas,
                        onValueChange = { kapasitas = it.filter { c -> c.isDigit() } },
                        label = { Text("Jumlah lapak") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = harga,
                        onValueChange = { harga = it.filter { c -> c.isDigit() } },
                        label = {
                            Text(if (sistem == "KILOAN") "Harga per kg (Rp)" else "Harga sewa per jam (Rp)")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Berapa jam satu sesi sewa (hanya untuk kolam sistem SESI).
                    if (sistem == "SESI") {
                        Text("Durasi per sesi (jam)", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1, 2, 3, 4).forEach { d ->
                                FilterChip(
                                    selected = durasiJam == d.toString(),
                                    onClick = { durasiJam = d.toString() },
                                    label = { Text("$d jam") }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = durasiJam,
                            onValueChange = { durasiJam = it.filter { c -> c.isDigit() } },
                            label = { Text("Durasi (1-24 jam)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Text("Status kolam", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("TERSEDIA", "PENGGUNAAN", "TERPAKAI").forEach { s ->
                            FilterChip(
                                selected = status == s,
                                onClick = { status = s },
                                label = { Text(s) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        if (sistem == "KILOAN") {
                            "Kolam KILOAN buka terus: customer tidak memilih jam sesi, " +
                                "pembayaran dihitung per kg saat timbang di kasir."
                        } else {
                            "Kolam SESI: atur jamnya lewat tombol \"Atur Sesi\" setelah kolam disimpan. " +
                                "Harga wajib > 0 dan durasi dipakai untuk mengisi jam selesai otomatis."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showForm = false
                    viewModel.simpan(
                        id = awal?.id,
                        nama = nama.trim(),
                        kode = kode.trim().ifBlank { null },
                        jenisIkan = jenisIkan.trim().ifBlank { null },
                        kapasitas = kapasitas.toIntOrNull() ?: 0,
                        harga = harga.toDoubleOrNull() ?: 0.0,
                        durasiJam = durasiJam.toIntOrNull() ?: 1,
                        sistem = sistem,
                        jamBuka = if (sistem == "KILOAN") jamBuka else null,
                        jamTutup = if (sistem == "KILOAN") jamTutup else null,
                        status = status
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
            title = { Text("Hapus kolam?") },
            text = { Text("Kolam #$idHapus akan dihapus permanen.") },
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
