package com.kkfishing.app.data.model

data class KeranjangItem(
    val id: Int,
    val userId: Int,
    val produkKantinId: Int,
    val jumlah: Int,
    val produk: ProdukKantin? = null
)
