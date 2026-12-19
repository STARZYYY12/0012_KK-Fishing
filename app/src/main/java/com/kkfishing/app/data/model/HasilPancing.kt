package com.kkfishing.app.data.model

data class HasilPancing(
    val id: Int,
    val kode: String,
    val userId: Int,
    val kolamId: Int,
    val jumlahIkan: Int,
    val bobotTotal: Double?,
    val tanggal: String,
    val catatan: String?
)
