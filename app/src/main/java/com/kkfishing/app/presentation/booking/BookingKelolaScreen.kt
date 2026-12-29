package com.kkfishing.app.presentation.booking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kkfishing.app.data.model.Booking
import com.kkfishing.app.ui.Rupiah
import com.kkfishing.app.ui.components.AutoHapusPesan
import com.kkfishing.app.ui.components.PesanBar
import com.kkfishing.app.ui.components.StatusBadge
import com.kkfishing.app.ui.components.TanggalUtil
import com.kkfishing.app.ui.components.WhenState

// Daftar booking untuk KASIR (aksi ubah status + terima pembayaran) dan
// ADMIN (baca saja, tanpa tombol ubah status). RBAC v3.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingKelolaScreen(
    bolehUbah: Boolean,
    onBack: () -> Unit,
    viewModel: BookingKelolaViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    val memproses by viewModel.memproses.collectAsStateWithLifecycle()
    AutoHapusPesan(pesan, viewModel::bersihkanPesan)

    var cari by remember { mutableStateOf(viewModel.pencarian) }
    var dialogMulai by remember { mutableStateOf<Booking?>(null) }
    var dialogSelesai by remember { mutableStateOf<Booking?>(null) }
    var dialogBatal by remember { mutableStateOf<Booking?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (bolehUbah) "Kelola Booking" else "Daftar Booking") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Kembali") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp)) {
            OutlinedTextField(
                value = cari,
                onValueChange = {
                    cari = it
                    viewModel.cari(it)
                },
                label = { Text("Cari kode / nama customer / kolam") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            ) {
                FilterChip(
                    selected = viewModel.statusFilter == null,
                    onClick = { viewModel.saringStatus(null) },
                    label = { Text("Semua") }
                )
                FilterChip(
                    selected = viewModel.statusFilter == "PENDING",
                    onClick = { viewModel.saringStatus("PENDING") },
                    label = { Text("Pending") }
                )
                FilterChip(
                    selected = viewModel.statusFilter == "DISETUJUI",
                    onClick = { viewModel.saringStatus("DISETUJUI") },
                    label = { Text("Disetujui") }
                )
                FilterChip(
                    selected = viewModel.statusFilter == "BERLANGSUNG",
                    onClick = { viewModel.saringStatus("BERLANGSUNG") },
                    label = { Text("Berlangsung") }
                )
            }
            PesanBar(pesan)

            WhenState(state, onRetry = viewModel::muat, pesanKosong = "Belum ada booking") { daftar ->
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize().padding(bottom = 12.dp)
                ) {
                    items(daftar, key = { it.id }) { booking ->
                        KartuBookingKelola(
                            booking = booking,
                            bolehUbah = bolehUbah,
                            sedangDiproses = memproses == booking.id,
                            onSetujui = { viewModel.setujui(booking.id) },
                            onMulai = { dialogMulai = booking },
                            onSelesai = { dialogSelesai = booking },
                            onBatal = { dialogBatal = booking }
                        )
                    }
                }
            }
        }
    }

    dialogMulai?.let { booking ->
        val sesi = booking.kolamSistem != "KILOAN"
        DialogPembayaran(
            judul = if (sesi) "Terima pembayaran ${Rupiah.format(booking.totalHarga)}" else "Mulai booking",
            keterangan = if (sesi) {
                "Booking SESI dibayar di muka saat Mulai. Pilih metode atau bayar nanti."
            } else {
                "Kolam kiloan dibayar saat Selesai setelah ditimbang."
            },
            nominal = if (sesi) booking.totalHarga else 0.0,
            tampilkanPilihan = sesi,
            onTutup = { dialogMulai = null },
            onKonfirmasi = { metode ->
                dialogMulai = null
                viewModel.mulai(booking.id, metode)
            }
        )
    }

    dialogSelesai?.let { booking ->
        val kiloan = booking.kolamSistem == "KILOAN"
        DialogSelesai(
            booking = booking,
            kiloan = kiloan,
            onTutup = { dialogSelesai = null },
            onKonfirmasi = { berat, metode ->
                dialogSelesai = null
                viewModel.selesai(booking.id, berat, metode)
            }
        )
    }

    dialogBatal?.let { booking ->
        AlertDialog(
            onDismissRequest = { dialogBatal = null },
            title = { Text("Batalkan booking?") },
            text = { Text("${booking.kode ?: "Booking"} · ${booking.kolamNama ?: "-"} akan dibatalkan.") },
            confirmButton = {
                Button(onClick = {
                    dialogBatal = null
                    viewModel.batalkan(booking.id)
                }) { Text("Ya, batalkan") }
            },
            dismissButton = { TextButton(onClick = { dialogBatal = null }) { Text("Tidak") } }
        )
    }
}

@Composable
private fun KartuBookingKelola(
    booking: Booking,
    bolehUbah: Boolean,
    sedangDiproses: Boolean,
    onSetujui: () -> Unit,
    onMulai: () -> Unit,
    onSelesai: () -> Unit,
    onBatal: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        booking.kode ?: "Booking #${booking.id}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${booking.kolamNama ?: "-"} · ${booking.customerNama ?: "-"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                StatusBadge(booking.status)
            }
            Spacer(Modifier.height(6.dp))
            val jam = listOfNotNull(booking.jamMulai, booking.jamSelesai).joinToString(" - ")
            val sesi = booking.sesiNama?.let { "$it · " } ?: ""
            Text(
                sesi + TanggalUtil.formatIndonesia(booking.tanggal) + if (jam.isNotBlank()) " · $jam" else "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                if (booking.kolamSistem == "KILOAN") "Bayar per kg saat selesai" else Rupiah.format(booking.totalHarga),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            if (bolehUbah) {
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (booking.status) {
                        "PENDING" -> {
                            Button(onClick = onSetujui, enabled = !sedangDiproses) { Text("Setujui") }
                            OutlinedButton(onClick = onBatal, enabled = !sedangDiproses) { Text("Batal") }
                        }

                        "DISETUJUI" -> {
                            Button(onClick = onMulai, enabled = !sedangDiproses) { Text("Mulai") }
                            OutlinedButton(onClick = onBatal, enabled = !sedangDiproses) { Text("Batal") }
                        }

                        "BERLANGSUNG" -> {
                            Button(onClick = onSelesai, enabled = !sedangDiproses) { Text("Selesai") }
                        }
                    }
                }
            }
        }
    }
}

// Dialog "Terima pembayaran Rp..." untuk Mulai booking SESI.
@Composable
private fun DialogPembayaran(
    judul: String,
    keterangan: String,
    nominal: Double,
    tampilkanPilihan: Boolean,
    onTutup: () -> Unit,
    onKonfirmasi: (String?) -> Unit
) {
    AlertDialog(
        onDismissRequest = onTutup,
        title = { Text(judul) },
        text = {
            Column {
                Text(keterangan, style = MaterialTheme.typography.bodyMedium)
                if (nominal > 0) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        Rupiah.format(nominal),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (tampilkanPilihan) {
                    Spacer(Modifier.height(12.dp))
                    Text("Metode pembayaran:", style = MaterialTheme.typography.labelLarge)
                }
            }
        },
        confirmButton = {
            if (tampilkanPilihan) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = { onKonfirmasi("TUNAI") }) { Text("TUNAI") }
                    Button(onClick = { onKonfirmasi("TRANSFER") }) { Text("TRANSFER") }
                }
            } else {
                Button(onClick = { onKonfirmasi(null) }) { Text("Mulai") }
            }
        },
        dismissButton = {
            TextButton(onClick = {
                if (tampilkanPilihan) onKonfirmasi(null) else onTutup()
            }) {
                Text(if (tampilkanPilihan) "Bayar nanti" else "Tutup")
            }
        }
    )
}

// Dialog Selesai: kolam KILOAN wajib berat (kg), lalu pilihan terima uang sekarang / nanti.
@Composable
private fun DialogSelesai(
    booking: Booking,
    kiloan: Boolean,
    onTutup: () -> Unit,
    onKonfirmasi: (Double?, String?) -> Unit
) {
    var berat by remember { mutableStateOf("") }
    var galat by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onTutup,
        title = { Text("Selesaikan booking") },
        text = {
            Column {
                Text(
                    "${booking.kode ?: "-"} · ${booking.kolamNama ?: "-"}",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (kiloan) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = berat,
                        onValueChange = {
                            berat = it
                            galat = null
                        },
                        label = { Text("Berat timbangan (kg)") },
                        singleLine = true,
                        isError = galat != null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (galat != null) {
                        Text(galat!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        "Total dihitung server: berat x harga per kg.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text("Terima pembayaran sekarang?", style = MaterialTheme.typography.labelLarge)
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = {
                    val angka = berat.replace(',', '.').trim().toDoubleOrNull()
                    if (kiloan && (angka == null || angka <= 0.0)) {
                        galat = "Berat harus lebih besar dari 0"
                    } else {
                        onKonfirmasi(if (kiloan) angka else null, "TUNAI")
                    }
                }) { Text("TUNAI") }
                Button(onClick = {
                    val angka = berat.replace(',', '.').trim().toDoubleOrNull()
                    if (kiloan && (angka == null || angka <= 0.0)) {
                        galat = "Berat harus lebih besar dari 0"
                    } else {
                        onKonfirmasi(if (kiloan) angka else null, "TRANSFER")
                    }
                }) { Text("TRANSFER") }
            }
        },
        dismissButton = {
            TextButton(onClick = {
                val angka = berat.replace(',', '.').trim().toDoubleOrNull()
                if (kiloan && (angka == null || angka <= 0.0)) {
                    galat = "Berat harus lebih besar dari 0"
                } else {
                    onKonfirmasi(if (kiloan) angka else null, null)
                }
            }) { Text("Bayar nanti") }
        }
    )
}
