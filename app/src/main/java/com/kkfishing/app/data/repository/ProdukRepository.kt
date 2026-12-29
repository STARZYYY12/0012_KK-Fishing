package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.ProdukKantin
import com.kkfishing.app.data.remote.ProdukApi
import com.kkfishing.app.data.remote.ProdukRequest
import com.kkfishing.app.data.remote.ambilData
import com.kkfishing.app.data.remote.ambilList
import com.kkfishing.app.data.remote.partGambar

class ProdukRepository(private val api: ProdukApi) {

    suspend fun getProduk(): List<ProdukKantin> = api.getProduk().ambilList()

    suspend fun getProduk(id: Int): ProdukKantin = api.getProduk(id).ambilData()

    suspend fun createProduk(
        kode: String?,
        nama: String,
        kategoriId: Int,
        harga: Double,
        stok: Int,
        isAktif: Boolean
    ): ProdukKantin = api.createProduk(
        ProdukRequest(kode = kode, nama = nama, kategoriId = kategoriId, harga = harga, stok = stok, isAktif = isAktif)
    ).ambilData()

    suspend fun updateProduk(
        id: Int,
        kode: String?,
        nama: String,
        kategoriId: Int,
        harga: Double,
        stok: Int,
        isAktif: Boolean
    ): ProdukKantin = api.updateProduk(
        id,
        ProdukRequest(kode = kode, nama = nama, kategoriId = kategoriId, harga = harga, stok = stok, isAktif = isAktif)
    ).ambilData()

    suspend fun deleteProduk(id: Int) {
        api.deleteProduk(id).ambilData()
    }

    // Foto produk: JPEG/PNG maks 2 MB (validasi utama tetap di backend).
    suspend fun uploadFoto(id: Int, bytes: ByteArray, namaFile: String, tipe: String): ProdukKantin =
        api.uploadFoto(id, partGambar("foto", bytes, namaFile, tipe)).ambilData()
}
