package com.kkfishing.app.data.model

data class Transaksi(
    val id: Int,
    val kode: String,
    val pesananId: Int,
    val metodeBayar: String,
    val status: String,
    val totalBayar: Double,
    val tanggalBayar: String?
)
