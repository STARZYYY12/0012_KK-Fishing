package com.kkfishing.app.presentation.booking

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kkfishing.app.ui.UiState
import com.kkfishing.app.ui.components.AutoHapusPesan
import com.kkfishing.app.ui.components.JamField
import com.kkfishing.app.ui.components.PesanBar
import com.kkfishing.app.ui.components.TanggalField
import com.kkfishing.app.ui.components.TanggalUtil
import com.kkfishing.app.ui.components.WhenState

// Booking kolam: customer membuat booking, admin menyetujui / mengubah status / membatalkan.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    onBack: () -> Unit,
    viewModel: BookingViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    val daftarKolam by viewModel.kolam.collectAsStateWithLifecycle()
    AutoHapusPesan(pesan, viewModel::bersihkanPesan)

    var showForm by remember { mutableStateOf(false) }

    // Data form (dipakai tombol "Booking Baru")
    var kolamTerpilih by remember { mutableStateOf<Int?>(null) }
    var sesiTerpilih by remember { mutableStateOf<Int?>(null) }
    var tanggal by remember { mutableStateOf("") }
    var jamMulai by remember { mutableStateOf("") }
    var jamSelesai by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Booking Kolam") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } },
                actions = {
                    TextButton(onClick = {
                        // Tanggal default hari ini, jam default 08:00-10:00 supaya
                        // form tinggal diubah lewat pemilih (tidak perlu ketik manual).
                        if (tanggal.isBlank()) tanggal = TanggalUtil.hariIni()
                        if (jamMulai.isBlank()) jamMulai = "08:00"
                        if (jamSelesai.isBlank()) jamSelesai = "10:00"
                        showForm = true
                    }) { Text("Booking Baru") }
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

            WhenState(state, onRetry = viewModel::muat, pesanKosong = "Belum ada booking") { ui ->
                if (ui.admin) {
                    Text(
                        "Sebagai ADMIN: setujui booking (PENDING -> DISETUJUI) atau ubah statusnya.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ui.bookings) { b ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    "Booking ${b.kode ?: b.id}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text("Kolam #${b.kolamId} · ${b.tanggal} · ${b.jamMulai ?: "-"}–${b.jamSelesai ?: "-"}")
                                Text("Total: Rp ${b.totalHarga}")
                                Text("Status: ${b.status}")

                                if (ui.admin) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { viewModel.ubahStatus(b.id, "DISETUJUI") },
                                            enabled = b.status == "PENDING"
                                        ) { Text("Setujui") }
                                        Button(
                                            onClick = { viewModel.ubahStatus(b.id, "BERLANGSUNG") },
                                            enabled = b.status == "DISETUJUI"
                                        ) { Text("Mulai") }
                                        Button(
                                            onClick = { viewModel.ubahStatus(b.id, "SELESAI") },
                                            enabled = b.status == "BERLANGSUNG"
                                        ) { Text("Selesai") }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = { viewModel.batalkan(b.id) },
                                        enabled = b.status == "PENDING" || b.status == "DISETUJUI"
                                    ) { Text("Batalkan") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val kolamDipilih = daftarKolam.firstOrNull { it.id == kolamTerpilih }
    val daftarSesi by viewModel.sesi.collectAsStateWithLifecycle()

    if (showForm) {
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text("Booking Baru") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        "Pilih kolam dulu. Kolam sistem SESI memakai jam yang ditentukan admin; " +
                            "kolam KILOAN buka terus dan dibayar per kg di kasir.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val kolamSiap = daftarKolam.filter { it.harga > 0 }
                    if (kolamSiap.isEmpty()) {
                        Text("Belum ada kolam dengan tarif. Admin harus mengisi harga kolam dulu di menu Kelola Kolam.")
                    }
                    kolamSiap.forEach { k ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                FilterChip(
                                    selected = kolamTerpilih == k.id,
                                    onClick = {
                                        kolamTerpilih = k.id
                                        sesiTerpilih = null
                                        // Ambil jadwal sesi kolam ini (kalau ada).
                                        viewModel.muatSesi(k.id)
                                        if (k.sistem != "KILOAN") {
                                            TanggalUtil.tambahJam(jamMulai, k.durasiJam)?.let { jamSelesai = it }
                                        }
                                    },
                                    label = { Text(k.nama) }
                                )
                                Text(
                                    "Jenis pemancingan: ${k.jenisIkan ?: "-"} · ${k.kapasitas} lapak",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    if (k.sistem == "KILOAN") "Buka terus · Rp ${k.harga}/kg"
                                    else "Rp ${k.harga}/jam · ${k.durasiJam} jam per sesi",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (k.status != "TERSEDIA") {
                                    Text(
                                        "Status: ${k.status}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TanggalField(
                        label = "Tanggal",
                        tanggal = tanggal,
                        onTanggal = { tanggal = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (kolamDipilih?.sistem == "KILOAN") {
                        // Kiloan: buka terus, cukup jam kedatangan.
                        Text(
                            "Kolam buka terus (kiloan). Jam selesai diisi server (perkiraan 1 jam), " +
                                "biaya sewa Rp 0 dan pembayaran ditimbang per kg di kasir.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            JamField(
                                label = "Jam datang",
                                jam = jamMulai,
                                onJam = { jamMulai = it },
                                jamAwal = 8 to 0,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else if (daftarSesi.isNotEmpty()) {
                        // Kolam sistem SESI berjadwal: pilih sesi, jam mengikuti admin.
                        Text("Sesi mancing (jam ditentukan admin)", style = MaterialTheme.typography.titleSmall)
                        daftarSesi.forEach { s ->
                            val judul = "${s.nama} · ${s.jamMulai.take(5)}-${s.jamSelesai.take(5)}"
                            FilterChip(
                                selected = sesiTerpilih == s.id,
                                onClick = {
                                    if (s.isAktif) {
                                        sesiTerpilih = s.id
                                        jamMulai = s.jamMulai.take(5)
                                        jamSelesai = s.jamSelesai.take(5)
                                    }
                                },
                                enabled = s.isAktif,
                                label = { Text(if (s.isAktif) judul else "$judul (nonaktif)") },
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            if (sesiTerpilih == null) "Pilih salah satu sesi di atas."
                            else "Jam booking mengikuti sesi: $jamMulai - $jamSelesai",
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        // Kolam SESI yang belum punya jadwal: isi jam manual seperti sebelumnya.
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            JamField(
                                label = "Jam mulai",
                                jam = jamMulai,
                                onJam = { jamMulai = it },
                                jamAwal = 8 to 0,
                                modifier = Modifier.weight(1f)
                            )
                            JamField(
                                label = "Jam selesai",
                                jam = jamSelesai,
                                onJam = { jamSelesai = it },
                                jamAwal = 10 to 0,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showForm = false
                    viewModel.buatBooking(
                        kolamId = kolamTerpilih ?: 0,
                        tanggal = tanggal.trim(),
                        sesiId = sesiTerpilih,
                        jamMulai = jamMulai.trim(),
                        jamSelesai = jamSelesai.trim()
                    )
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Batal") } }
        )
    }
}
