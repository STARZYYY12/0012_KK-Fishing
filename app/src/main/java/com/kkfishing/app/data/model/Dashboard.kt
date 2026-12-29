package com.kkfishing.app.data.model

// Ringkasan dashboard admin (GET /api/dashboard).
data class DashboardRingkasan(
    val tanggal: String,
    val pendapatanHariIni: Double = 0.0,
    val transaksiLunasHariIni: Int = 0,
    val pendapatanBulanIni: Double = 0.0,
    val transaksiLunasBulanIni: Int = 0,
    val transaksiBelumLunas: Int = 0,
    val nominalBelumLunas: Double = 0.0,
    val bookingMenungguPersetujuan: Int = 0,
    val pesananBerjalan: Int = 0,
    val jumlahBooking: Int = 0,
    val jumlahPesanan: Int = 0,
    val jumlahKolam: Int = 0,
    val jumlahProduk: Int = 0,
    val jumlahStafAktif: Int = 0
)

data class PendapatanPeriode(
    val periode: String,
    val total: Double = 0.0,
    val jumlah: Int = 0
)

// Satu batang grafik dashboard: total pendapatan LUNAS pada tanggal (YYYY-MM-DD).
data class PendapatanHarian(
    val tanggal: String,
    val total: Double = 0.0
)

data class TransaksiRingkas(
    val id: Int,
    val kode: String? = null,
    val pesananId: Int? = null,
    val bookingId: Int? = null,
    val metodeBayar: String,
    val totalBayar: Double,
    val dibayarPada: String? = null
) {
    val target: String
        get() = when {
            pesananId != null -> "Pesanan #$pesananId"
            bookingId != null -> "Booking #$bookingId"
            else -> "-"
        }
}

// Laporan pendapatan per periode (GET /api/laporan/pendapatan).
data class LaporanPendapatan(
    val dari: String,
    val sampai: String,
    val grup: String,
    val metodeBayar: String? = null,
    val totalPendapatan: Double = 0.0,
    val jumlahTransaksi: Int = 0,
    // Deret semua hari pada rentang (hari tanpa pendapatan = 0) untuk grafik batang.
    val deretHarian: List<PendapatanHarian> = emptyList(),
    val perPeriode: List<PendapatanPeriode> = emptyList(),
    val transaksi: List<TransaksiRingkas> = emptyList()
)
