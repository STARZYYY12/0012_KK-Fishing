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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kkfishing.app.data.model.SesiKolam
import com.kkfishing.app.ui.components.AutoHapusPesan
import com.kkfishing.app.ui.components.JamField
import com.kkfishing.app.ui.components.PesanBar
import com.kkfishing.app.ui.components.WhenState
import com.kkfishing.app.ui.Rupiah
import com.kkfishing.app.ui.WaktuTampil

// ADMIN menentukan jam sesi mancing untuk satu kolam, mis.
// Sesi 1 14:00-17:00 dan Sesi 2 20:00-23:00 (berlaku setiap hari).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SesiScreen(
    kolamId: Int,
    onBack: () -> Unit,
    viewModel: SesiViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    AutoHapusPesan(pesan, viewModel::bersihkanPesan)

    LaunchedEffect(kolamId) { viewModel.mulai(kolamId) }

    var showForm by remember { mutableStateOf(false) }
    var sedangedit by remember { mutableStateOf<SesiKolam?>(null) }
    var hapusId by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jadwal Sesi") },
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

            WhenState(state, onRetry = viewModel::muat, pesanKosong = "Belum ada sesi untuk kolam ini") { ui ->
                Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                    val kolam = ui.kolam
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(kolam?.nama ?: "Kolam #$kolamId", style = MaterialTheme.typography.titleMedium)
                            Text("Sistem: ${kolam?.sistem ?: "-"} · ${Rupiah.format(kolam?.harga ?: 0.0)} " +
                                if (kolam?.sistem == "KILOAN") "/ kg" else "/ sesi")
                            if (kolam?.sistem == "KILOAN") {
                                Text(
                                    "Kolam kiloan buka terus: sesi tidak dipakai untuk booking, " +
                                        "pembayaran dihitung per kg di kasir.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ui.sesi) { s ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(s.nama, style = MaterialTheme.typography.titleMedium)
                                Text("Jam: ${WaktuTampil.jam(s.jamMulai)} sampai ${WaktuTampil.jam(s.jamSelesai)}")
                                Text("Kuota: ${s.kuota ?: "ikut kapasitas kolam"}")
                                Text(
                                    if (s.isAktif) "Status: AKTIF" else "Status: NONAKTIF",
                                    color = if (s.isAktif) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = {
                                        sedangedit = s
                                        showForm = true
                                    }) { Text("Ubah") }
                                    OutlinedButton(onClick = {
                                        if (s.isAktif) {
                                            viewModel.ubahAktif(s, false)
                                        } else {
                                            viewModel.ubahAktif(s, true)
                                        }
                                    }) { Text(if (s.isAktif) "Nonaktifkan" else "Aktifkan") }
                                    OutlinedButton(onClick = { hapusId = s.id }) { Text("Hapus") }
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
        var jamMulai by remember { mutableStateOf(awal?.jamMulai?.take(5) ?: "14:00") }
        var jamSelesai by remember { mutableStateOf(awal?.jamSelesai?.take(5) ?: "17:00") }
        var aktif by remember { mutableStateOf(awal?.isAktif ?: true) }
        var kuota by remember { mutableStateOf(awal?.kuota?.toString() ?: "") }

        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (awal == null) "Tambah Sesi" else "Ubah Sesi") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = nama, onValueChange = { nama = it },
                        label = { Text("Nama sesi (mis. Sesi 1)") }, singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    JamField(
                        label = "Jam mulai",
                        jam = jamMulai,
                        onJam = { jamMulai = it },
                        jamAwal = 14 to 0,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    JamField(
                        label = "Jam selesai",
                        jam = jamSelesai,
                        onJam = { jamSelesai = it },
                        jamAwal = 17 to 0,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = kuota,
                        onValueChange = { kuota = it.filter { c -> c.isDigit() } },
                        label = { Text("Kuota peserta (kosong = kapasitas kolam)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = aktif, onClick = { aktif = true }, label = { Text("Aktif") })
                        FilterChip(selected = !aktif, onClick = { aktif = false }, label = { Text("Nonaktif") })
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Sesi berlaku setiap hari untuk kolam ini. Jam sesi aktif tidak boleh bertabrakan.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showForm = false
                    viewModel.simpan(awal?.id, nama, jamMulai, jamSelesai, aktif, kuota.toIntOrNull())
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )
    }

    val idHapus = hapusId
    if (idHapus != null) {
        AlertDialog(
            onDismissRequest = { hapusId = null },
            title = { Text("Hapus sesi?") },
            text = { Text("Sesi ini akan dihapus dari jadwal kolam.") },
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
