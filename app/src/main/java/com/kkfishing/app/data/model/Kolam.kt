package com.kkfishing.app.data.model

data class Kolam(
    val id: Int,
    val kode: String? = null,
    val nama: String,
    val jenisIkan: String? = null,
    val kapasitas: Int = 0,
    // Tarif sewa per jam; wajib > 0 agar customer bisa membuat booking.
    val harga: Double = 0.0,
    val status: String = "TERSEDIA"
)
