package com.kkfishing.app.data.model

data class ProdukKantin(
    val id: Int,
    val kode: String? = null,
    val nama: String,
    val kategoriId: Int,
    val harga: Double,
    val stok: Int,
    val fotoUrl: String?,
    val isAktif: Boolean
)
