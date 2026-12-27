package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.ProdukKantin
import com.kkfishing.app.data.remote.ProdukApi
import com.kkfishing.app.data.remote.ambilData
import com.kkfishing.app.data.remote.ambilList

class ProdukRepository(private val api: ProdukApi) {
    suspend fun getProduk(): List<ProdukKantin> = api.getProduk().ambilList()
    suspend fun getProduk(id: Int): ProdukKantin = api.getProduk(id).ambilData()
}
