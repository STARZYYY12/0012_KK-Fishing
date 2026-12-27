package com.kkfishing.app.data.model

data class Pesanan(
    val id: Int,
    val kode: String? = null,
    val bookingId: Int,
    val kolamId: Int,
    val userId: Int,
    val status: String,
    val totalHarga: Double
)
