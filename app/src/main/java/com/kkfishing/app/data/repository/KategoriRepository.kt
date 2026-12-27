package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.Kategori
import com.kkfishing.app.data.remote.KategoriApi
import com.kkfishing.app.data.remote.ambilData
import com.kkfishing.app.data.remote.ambilList

class KategoriRepository(private val api: KategoriApi) {
    suspend fun getKategori(): List<Kategori> = api.getKategori().ambilList()
    suspend fun getKategori(id: Int): Kategori = api.getKategori(id).ambilData()
}
