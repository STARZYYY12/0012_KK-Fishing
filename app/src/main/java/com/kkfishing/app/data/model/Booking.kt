package com.kkfishing.app.data.model

// Booking kolam. totalHarga = snapshot tarif kolam x durasi (dihitung server).
data class Booking(
    val id: Int,
    val kode: String? = null,
    val userId: Int,
    val kolamId: Int,
    val tanggal: String,
    val jamMulai: String? = null,
    val jamSelesai: String? = null,
    val status: String,
    val totalHarga: Double = 0.0
)
