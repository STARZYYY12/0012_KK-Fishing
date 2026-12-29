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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kkfishing.app.data.local.Session
import com.kkfishing.app.ui.UiState
import com.kkfishing.app.ui.components.AutoHapusPesan
import com.kkfishing.app.ui.components.JamField
import com.kkfishing.app.ui.components.PesanBar
import com.kkfishing.app.ui.components.TanggalField
import com.kkfishing.app.ui.components.TanggalUtil
import com.kkfishing.app.ui.components.WhenState
import com.kkfishing.app.ui.Rupiah
import com.kkfishing.app.ui.WaktuTampil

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
    val admin = Session.currentUser?.role == "ADMIN"
    AutoHapusPesan(pesan, viewModel::bersihkanPesan)

    var showForm by remember { mutableStateOf(false) }

    // Teks pencarian dikelola sebagai state lokal (ViewHoldernya di ViewModel lewat cari()),
    // karena nilai dari collectAsStateWithLifecycle bersifat val dan tidak bisa di-assign.
    var kataKunciTeks by remember { mutableStateOf("") }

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

            // Pencarian booking: kode booking, nama kolam, dan (admin) nama customer.
            OutlinedTextField(
                value = kataKunciTeks,
                onValueChange = { teks ->
                    kataKunciTeks = teks
                    viewModel.cari(teks)
                },
                label = {
                    Text(
                        if (admin) "Cari kode booking / nama kolam / nama customer"
                        else "Cari kode booking / nama kolam"
                    )
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )

            WhenState(state, onRetry = viewModel::muat, pesanKosong = "Tidak ada booking yang cocok") { ui ->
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
                                Text("Kolam: ${b.kolamNama ?: "#${b.kolamId}"}" +
                                    if (ui.admin && b.customerNama != null) " · Customer: ${b.customerNama}" else "")
                                Text("${b.tanggal} · ${b.jamMulai ?: "-"}–${b.jamSelesai ?: "-"}")
                                Text("Total: ${Rupiah.format(b.totalHarga)}")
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
    val ketersediaan by viewModel.ketersediaan.collectAsStateWithLifecycle()
    val daftarSesiTersedia = ketersediaan?.sesi ?: emptyList()

    // Setiap kali kolam atau tanggal berubah, ambil ketersediaan (jam + sisa kuota).
    LaunchedEffect(kolamTerpilih, tanggal) {
        val idKolam = kolamTerpilih ?: 0
        if (idKolam > 0 && tanggal.isNotBlank()) viewModel.muatKetersediaan(idKolam, tanggal)
    }

    if (showForm) {
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text("Booking Baru") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        "Pilih kolam, lalu tanggal. Kolam SESI memakai jam sesi yang ditentukan admin " +
                            "(beserta sisa kuota); kolam KILOAN buka sesuai jam operasional dan dibayar per kg.",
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
                                        jamMulai = ""
                                        jamSelesai = ""
                                    },
                                    label = { Text(k.nama) }
                                )
                                Text(
                                    if (k.sistem == "KILOAN") {
                                        // Kolam kiloan tidak punya batas lapak.
                                        "Jenis pemancingan: ${k.jenisIkan ?: "-"}"
                                    } else {
                                        "Jenis pemancingan: ${k.jenisIkan ?: "-"} · ${k.kapasitas} lapak"
                                    },
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    when (k.sistem) {
                                        "KILOAN" -> buildString {
                                            append("${Rupiah.format(k.harga)} / kg")
                                            if (k.jamBuka != null && k.jamTutup != null) {
                                                append(" · buka ${WaktuTampil.jam(k.jamBuka)} sampai ${WaktuTampil.jam(k.jamTutup)}")
                                            }
                                            append(" · dibayar setelah ditimbang")
                                        }
                                        else -> "${Rupiah.format(k.harga)} / sesi · ${k.durasiJam} jam per sesi"
                                    },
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
                        // Kiloan: jam operasional + jam kedatangan opsional (boleh kosong).
                        val buka = ketersediaan?.jamBuka ?: kolamDipilih.jamBuka
                        val tutup = ketersediaan?.jamTutup ?: kolamDipilih.jamTutup
                        Text(
                            "Kolam buka terus (kiloan)" +
                                if (buka != null && tutup != null) {
                                    " pada ${WaktuTampil.jam(buka)} sampai ${WaktuTampil.jam(tutup)} WIB."
                                } else ".",
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (ketersediaan?.sisaKuota != null) {
                            Text(
                                "Terisi: ${ketersediaan?.terisi} · Sisa kuota: ${ketersediaan?.sisaKuota}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (ketersediaan != null && ketersediaan?.bisaDipesan == false) {
                            Text(
                                "Tidak bisa dipesan: ${ketersediaan?.alasan}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            JamField(
                                label = "Jam kedatangan (opsional)",
                                jam = jamMulai,
                                onJam = { jamMulai = it },
                                jamAwal = 8 to 0,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { jamMulai = "" }) { Text("Kosongkan") }
                        }
                        Text(
                            "Dibayar per kg setelah ditimbang (${Rupiah.format(kolamDipilih.harga)}/kg).",
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else if (kolamDipilih != null) {
                        Text(
                            "Sesi mancing (jam ditentukan admin)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        when {
                            ketersediaan == null -> Text(
                                "Memuat jadwal sesi…",
                                style = MaterialTheme.typography.bodySmall
                            )

                            daftarSesiTersedia.isEmpty() -> Text(
                                "Kolam ini belum punya jadwal sesi. Hubungi admin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )

                            else -> daftarSesiTersedia.forEach { s ->
                                val judul = "${s.nama} (${WaktuTampil.jam(s.jamMulai)} sampai ${WaktuTampil.jam(s.jamSelesai)})" +
                                    " · sisa ${s.sisaKuota ?: "-"}"
                                Column {
                                    FilterChip(
                                        selected = sesiTerpilih == s.id,
                                        onClick = {
                                            if (s.bisaDipesan) {
                                                sesiTerpilih = s.id
                                                jamMulai = s.jamMulai.take(5)
                                                jamSelesai = s.jamSelesai.take(5)
                                            }
                                        },
                                        enabled = s.bisaDipesan,
                                        label = { Text(judul) },
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                    if (!s.bisaDipesan && s.alasan != null) {
                                        Text(
                                            "  ${s.alasan}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                        if (daftarSesiTersedia.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                if (sesiTerpilih == null) "Pilih salah satu sesi di atas."
                                else "Jam booking mengikuti sesi: ${WaktuTampil.jam(jamMulai)} sampai ${WaktuTampil.jam(jamSelesai)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    // Ringkasan harga sebelum Simpan (tampilan saja; total tetap dihitung server).
                    val kd = kolamDipilih
                    if (kd != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                if (kd.sistem == "KILOAN") {
                                    Text(
                                        "Dibayar per kg setelah ditimbang (${Rupiah.format(kd.harga)}/kg)",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                } else if (sesiTerpilih != null) {
                                    Text(
                                        "Total ${Rupiah.format(kd.harga)}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        "${WaktuTampil.jam(jamMulai)} sampai ${WaktuTampil.jam(jamSelesai)}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                } else {
                                    Text(
                                        "Pilih sesi untuk melihat total",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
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
