package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.Kategori
import com.kkfishing.app.data.remote.KategoriApi

class KategoriRepository(private val api: KategoriApi) {
    suspend fun getKategori(): List<Kategori> = api.getKategori().data ?: emptyList()
    suspend fun getKategori(id: Int): Kategori = api.getKategori(id).data!!
}
