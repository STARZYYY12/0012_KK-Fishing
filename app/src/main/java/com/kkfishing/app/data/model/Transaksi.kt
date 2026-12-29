package com.kkfishing.app.data.model

// Transaksi (Fase 2): pembayaran untuk satu pesanan ATAU satu booking.
// totalBayar & dibayarPada diisi server; klien tidak mengirim nominal.
data class Transaksi(
    val id: Int,
    val kode: String? = null,
    val pesananId: Int? = null,
    val bookingId: Int? = null,
    // Null = "bayar nanti" (BELUM_LUNAS). LUNAS selalu punya metode (TUNAI/TRANSFER).
    val metodeBayar: String? = null,
    val status: String,
    val totalBayar: Double,
    // Berat timbangan (kg) untuk transaksi booking kolam KILOAN; null untuk SESI/pesanan.
    val beratKg: Double? = null,
    val buktiBayar: String? = null,
    val dibayarPada: String? = null,
    // Id KASIR yang mencatat transaksi (RBAC versi 3).
    val dicatatOleh: Int? = null
) {
    val target: String
        get() = when {
            pesananId != null -> "Pesanan #$pesananId"
            bookingId != null -> "Booking #$bookingId"
            else -> "-"
        }
}
