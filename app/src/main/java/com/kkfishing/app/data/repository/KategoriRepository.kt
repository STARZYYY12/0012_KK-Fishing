package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.Kategori
import com.kkfishing.app.data.remote.KategoriApi
import com.kkfishing.app.data.remote.KategoriRequest
import com.kkfishing.app.data.remote.ambilData
import com.kkfishing.app.data.remote.ambilList

class KategoriRepository(private val api: KategoriApi) {
    suspend fun getKategori(): List<Kategori> = api.getKategori().ambilList()
    suspend fun getKategori(id: Int): Kategori = api.getKategori(id).ambilData()

    suspend fun createKategori(nama: String): Kategori =
        api.createKategori(KategoriRequest(nama)).ambilData()

    suspend fun updateKategori(id: Int, nama: String): Kategori =
        api.updateKategori(id, KategoriRequest(nama)).ambilData()

    suspend fun deleteKategori(id: Int) {
        api.deleteKategori(id).ambilData()
    }
}
