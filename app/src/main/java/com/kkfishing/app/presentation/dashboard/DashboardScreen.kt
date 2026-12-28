package com.kkfishing.app.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kkfishing.app.data.model.LaporanPendapatan
import com.kkfishing.app.ui.components.AutoHapusPesan
import com.kkfishing.app.ui.components.PesanBar
import com.kkfishing.app.ui.components.WhenState

// Fase 3: Dashboard & laporan pendapatan (ADMIN).
// Pendapatan = jumlah total transaksi LUNAS pada rentang dibayar_pada.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onBack: () -> Unit,
    viewModel: DashboardViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pesan by viewModel.pesan.collectAsStateWithLifecycle()
    AutoHapusPesan(pesan, viewModel::bersihkanPesan)

    val filterAwal = viewModel.filter
    var dari by remember { mutableStateOf(filterAwal.dari) }
    var sampai by remember { mutableStateOf(filterAwal.sampai) }
    var grup by remember { mutableStateOf(filterAwal.grup) }
    var metode by remember { mutableStateOf(filterAwal.metodeBayar) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard & Laporan") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } },
                actions = { TextButton(onClick = { viewModel.muat() }) { Text("Refresh") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            PesanBar(pesan)

            WhenState(state, onRetry = viewModel::muat) { ui ->
                // ===== Ringkasan hari ini / bulan ini =====
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    KartuAngka(
                        judul = "Pendapatan hari ini",
                        nilai = rupiah(ui.ringkasan.pendapatanHariIni),
                        catatan = "${ui.ringkasan.transaksiLunasHariIni} transaksi lunas",
                        modifier = Modifier.weight(1f)
                    )
                    KartuAngka(
                        judul = "Pendapatan bulan ini",
                        nilai = rupiah(ui.ringkasan.pendapatanBulanIni),
                        catatan = "${ui.ringkasan.transaksiLunasBulanIni} transaksi lunas",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    KartuAngka(
                        judul = "Belum lunas",
                        nilai = "${ui.ringkasan.transaksiBelumLunas} trx",
                        catatan = rupiah(ui.ringkasan.nominalBelumLunas),
                        modifier = Modifier.weight(1f)
                    )
                    KartuAngka(
                        judul = "Booking menunggu",
                        nilai = "${ui.ringkasan.bookingMenungguPersetujuan}",
                        catatan = "perlu disetujui",
                        modifier = Modifier.weight(1f)
                    )
                    KartuAngka(
                        judul = "Pesanan berjalan",
                        nilai = "${ui.ringkasan.pesananBerjalan}",
                        catatan = "belum selesai",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    "Kolam: ${ui.ringkasan.jumlahKolam} · Produk: ${ui.ringkasan.jumlahProduk} · Staf aktif: ${ui.ringkasan.jumlahStafAktif}",
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(Modifier.height(16.dp))

                // ===== Filter laporan =====
                Text("Laporan pendapatan", style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = dari,
                        onValueChange = { dari = it },
                        label = { Text("Dari") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = sampai,
                        onValueChange = { sampai = it },
                        label = { Text("Sampai") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = grup == "hari", onClick = { grup = "hari" }, label = { Text("Per hari") })
                    FilterChip(selected = grup == "bulan", onClick = { grup = "bulan" }, label = { Text("Per bulan") })
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = metode == null, onClick = { metode = null }, label = { Text("Semua metode") })
                    FilterChip(selected = metode == "TUNAI", onClick = { metode = "TUNAI" }, label = { Text("TUNAI") })
                    FilterChip(selected = metode == "TRANSFER", onClick = { metode = "TRANSFER" }, label = { Text("TRANSFER") })
                }

                Button(
                    onClick = { viewModel.terapkanFilter(dari, sampai, grup, metode) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Terapkan") }

                Spacer(Modifier.height(8.dp))

                // ===== Total periode + grafik batang =====
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "Total ${ui.laporan.dari} s/d ${ui.laporan.sampai}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            rupiah(ui.laporan.totalPendapatan),
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text("${ui.laporan.jumlahTransaksi} transaksi lunas", style = MaterialTheme.typography.bodySmall)

                        if (ui.laporan.perPeriode.isEmpty()) {
                            Text("Belum ada pendapatan pada rentang ini.", style = MaterialTheme.typography.bodySmall)
                        } else {
                            Spacer(Modifier.height(12.dp))
                            GrafikBatang(ui.laporan)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // ===== Rincian transaksi lunas =====
                Text("Rincian transaksi lunas", style = MaterialTheme.typography.titleMedium)
                if (ui.laporan.transaksi.isEmpty()) {
                    Text("Tidak ada transaksi.", style = MaterialTheme.typography.bodySmall)
                }
                ui.laporan.transaksi.forEach { t ->
                    Card(modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${t.kode ?: "TRX-${t.id}"} · ${t.target}", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${t.metodeBayar} · ${rupiah(t.totalBayar)} · ${t.dibayarPada ?: "-"}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun KartuAngka(judul: String, nilai: String, catatan: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(judul, style = MaterialTheme.typography.bodySmall)
            Text(nilai, style = MaterialTheme.typography.titleMedium)
            Text(catatan, style = MaterialTheme.typography.bodySmall)
        }
    }
}

// Grafik batang sederhana (tanpa library tambahan): tinggi batang proporsional terhadap nilai maksimum.
@Composable
private fun GrafikBatang(laporan: LaporanPendapatan) {
    val maksimum = laporan.perPeriode.maxOfOrNull { it.total } ?: 0.0
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        laporan.perPeriode.forEach { titik ->
            val rasio = if (maksimum > 0) (titik.total / maksimum).toFloat() else 0f
            val tinggi = (8 + rasio * 88).dp
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(tinggi)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Text(
                    text = if (laporan.grup == "bulan") titik.periode.substring(5, 7) else titik.periode.takeLast(2),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

private fun rupiah(nilai: Double): String {
    val bulat = nilai.toLong()
    val teks = bulat.toString()
    return "Rp " + teks.reversed().chunked(3).joinToString(".").reversed()
}
