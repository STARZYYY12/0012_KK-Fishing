package com.kkfishing.app.data.model

data class Pesanan(
    val id: Int,
    val kode: String? = null,
    val bookingId: Int,
    val kolamId: Int,
    val userId: Int,
    // Lapak pengantaran (1..kapasitas kolam booking).
    val nomorLapak: Int? = null,
    val status: String,
    val totalHarga: Double
)
