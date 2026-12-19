package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.ProdukKantin
import com.kkfishing.app.data.remote.ProdukApi

class ProdukRepository(private val api: ProdukApi) {
    suspend fun getProduk(): List<ProdukKantin> = api.getProduk().data ?: emptyList()
    suspend fun getProduk(id: Int): ProdukKantin = api.getProduk(id).data!!
}
