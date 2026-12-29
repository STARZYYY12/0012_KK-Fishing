package com.kkfishing.app.presentation.keranjang

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import com.kkfishing.app.ui.components.AutoHapusPesan
import com.kkfishing.app.ui.components.PesanBar
import com.kkfishing.app.ui.components.StatusBadge
import com.kkfishing.app.ui.components.TanggalUtil
import com.kkfishing.app.ui.components.WhenState
import com.kkfishing.app.ui.Rupiah

// Keranjang: ubah jumlah/hapus item lalu buat pesanan (butuh bookingId + kolamId).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeranjangScreen(
    onBack: () -> Unit,
    onPesananDibuat: () -> Unit,
    viewModel: KeranjangViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    val pesananDibuat by viewModel.pesananDibuat.collectAsStateWithLifecycle()
    val bookingAktif by viewModel.bookingAktif.collectAsStateWithLifecycle()
    val memuatBooking by viewModel.memuatBooking.collectAsStateWithLifecycle()

    AutoHapusPesan(pesan, viewModel::bersihkanPesan)

    LaunchedEffect(pesananDibuat) {
        if (pesananDibuat != null) {
            viewModel.resetPesananDibuat()
            onPesananDibuat()
        }
    }

    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Keranjang") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } },
                actions = { TextButton(onClick = { viewModel.muat() }) { Text("Refresh") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            PesanBar(pesan)

            WhenState(state, onRetry = viewModel::muat, pesanKosong = "Keranjang kosong") { ui ->
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ui.baris) { baris ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    baris.produk?.nama ?: "Produk ${baris.item.produkKantinId}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text("${Rupiah.format(baris.produk?.harga ?: 0.0)} x ${baris.item.jumlah} = ${Rupiah.format(baris.subtotal)}")
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = {
                                        viewModel.ubahJumlah(baris.item.id, baris.item.jumlah - 1)
                                    }) { Text("-") }
                                    OutlinedButton(onClick = {
                                        viewModel.ubahJumlah(baris.item.id, baris.item.jumlah + 1)
                                    }) { Text("+") }
                                    TextButton(onClick = { viewModel.hapus(baris.item.id) }) { Text("Hapus") }
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Total: ${Rupiah.format(ui.total)}",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.titleMedium
                )
                Button(
                    onClick = { showDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) { Text("Buat Pesanan") }
            }
        }
    }

    if (showDialog) {
        // ID booking & kolam TIDAK diketik: dipilih dari booking yang sudah disetujui kasir.
        var pilihan by remember { mutableStateOf<BookingPilihan?>(null) }
        var nomorLapak by remember { mutableStateOf("") }
        var galat by remember { mutableStateOf<String?>(null) }

        LaunchedEffect(showDialog) {
            if (showDialog) viewModel.muatBookingAktif()
        }
        LaunchedEffect(bookingAktif) {
            if (pilihan == null || bookingAktif.none { it.booking.id == pilihan?.booking?.id }) {
                pilihan = bookingAktif.firstOrNull()
            }
        }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Buat Pesanan") },
            text = {
                Column {
                    Text(
                        "Pilih booking yang sudah disetujui kasir. Kolam mengikuti booking tersebut.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    when {
                        memuatBooking -> Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.height(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Memuat booking…", style = MaterialTheme.typography.bodySmall)
                        }

                        bookingAktif.isEmpty() -> Text(
                            "Belum ada booking yang Disetujui/Berlangsung. Buat booking dulu, lalu tunggu kasir menyetujuinya.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )

                        else -> {
                            // Daftar booking milik customer (ID booking terisi otomatis).
                            bookingAktif.forEach { opsi ->
                                Row(
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { pilihan = opsi }
                                ) {
                                    RadioButton(
                                        selected = pilihan?.booking?.id == opsi.booking.id,
                                        onClick = { pilihan = opsi }
                                    )
                                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                        Text(
                                            opsi.kode + " · " + opsi.namaKolam,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                                        )
                                        val jam = opsi.sesi?.let { "$it · " } ?: ""
                                        Text(
                                            jam + TanggalUtil.formatIndonesia(opsi.booking.tanggal),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    StatusBadge(opsi.booking.status)
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                            }

                            // Kolam: hanya tampilan (read-only), diturunkan dari booking.
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                "Kolam: ${pilihan?.namaKolam ?: "-"}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                            )
                            val kapasitas = pilihan?.kapasitas ?: 0
                            Text(
                                if (kapasitas > 0) {
                                    "Nomor lapak 1–$kapasitas (lapak yang kamu dapat sebelum sesi dimulai)"
                                } else {
                                    "Isi nomor lapak yang kamu dapat sebelum sesi dimulai"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = nomorLapak,
                                onValueChange = {
                                    nomorLapak = it.filter { c -> c.isDigit() }
                                    galat = null
                                },
                                label = { Text("Nomor Lapak") },
                                singleLine = true,
                                isError = galat != null,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (galat != null) {
                                Text(
                                    galat!!,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = pilihan != null && nomorLapak.isNotBlank() && !memuatBooking,
                    onClick = {
                        val opsi = pilihan
                        val lapak = nomorLapak.toIntOrNull()
                        when {
                            opsi == null -> galat = "Pilih booking dulu"
                            lapak == null || lapak < 1 -> galat = "Nomor lapak minimal 1"
                            opsi.kapasitas > 0 && lapak > opsi.kapasitas ->
                                galat = "Nomor lapak maksimal ${opsi.kapasitas} untuk ${opsi.namaKolam}"

                            else -> {
                                showDialog = false
                                viewModel.buatPesanan(opsi, lapak)
                            }
                        }
                    }
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Batal") } }
        )
    }
}
