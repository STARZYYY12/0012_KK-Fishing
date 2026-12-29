package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.Ketersediaan
import com.kkfishing.app.data.remote.KetersediaanApi
import com.kkfishing.app.data.remote.ambilData

class KetersediaanRepository(private val api: KetersediaanApi) {

    suspend fun getKetersediaan(kolamId: Int, tanggal: String): Ketersediaan =
        api.getKetersediaan(kolamId, tanggal).ambilData()
}
