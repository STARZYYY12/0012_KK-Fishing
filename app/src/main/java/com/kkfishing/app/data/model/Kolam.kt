package com.kkfishing.app.data.model

data class Kolam(
    val id: Int,
    val kode: String? = null,
    val nama: String,
    // Jenis pemancingan (mis. Nila, Lele, Mas).
    val jenisIkan: String? = null,
    // Jumlah lapak yang tersedia di kolam.
    val kapasitas: Int = 0,
    // Tarif sewa per jam; wajib > 0 agar customer bisa membuat booking.
    val harga: Double = 0.0,
    // Durasi standar satu sesi sewa (jam). Dipakai untuk mengisi jam selesai booking.
    val durasiJam: Int = 1,
    // SESI = jadwal sesi tetap dari admin; KILOAN = buka terus, bayar per kg.
    val sistem: String = "SESI",
    // Jam operasional (hanya kolam KILOAN; null untuk SESI).
    val jamBuka: String? = null,
    val jamTutup: String? = null,
    val status: String = "TERSEDIA"
)
