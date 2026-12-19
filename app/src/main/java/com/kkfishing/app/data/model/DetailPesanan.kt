package com.kkfishing.app.data.model

data class DetailPesanan(
    val id: Int,
    val pesananId: Int,
    val produkKantinId: Int,
    val jumlah: Int,
    val hargaSatuan: Double
)
