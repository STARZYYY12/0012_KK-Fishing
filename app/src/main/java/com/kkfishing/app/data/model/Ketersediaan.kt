package com.kkfishing.app.data.model

// Hasil GET /api/kolam/:id/ketersediaan?tanggal=YYYY-MM-DD
// SESI   -> daftar sesi beserta sisa kuota dan status bisa dipesan.
// KILOAN -> jam buka/tutup beserta jumlah terisi & sisa kuota.
data class Ketersediaan(
    val kolamId: Int,
    val nama: String,
    val tipe: String,
    val tanggal: String,
    // Khusus SESI
    val sesi: List<SesiTersedia> = emptyList(),
    // Khusus KILOAN
    val jamBuka: String? = null,
    val jamTutup: String? = null,
    val kuota: Int = 0,
    val terisi: Int = 0,
    val sisaKuota: Int? = null,
    val bisaDipesan: Boolean = true,
    val alasan: String? = null
)

data class SesiTersedia(
    val id: Int,
    val nama: String,
    val jamMulai: String,
    val jamSelesai: String,
    val isAktif: Boolean = true,
    val kuota: Int = 0,
    val terisi: Int = 0,
    val sisaKuota: Int? = null,
    val bisaDipesan: Boolean = true,
    val alasan: String? = null
)
