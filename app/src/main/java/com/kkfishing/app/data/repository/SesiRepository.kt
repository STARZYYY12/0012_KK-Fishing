package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.SesiKolam
import com.kkfishing.app.data.remote.SesiApi
import com.kkfishing.app.data.remote.SesiRequest
import com.kkfishing.app.data.remote.ambilData
import com.kkfishing.app.data.remote.ambilList

class SesiRepository(private val api: SesiApi) {

    suspend fun getSesi(kolamId: Int): List<SesiKolam> = api.getSesi(kolamId).ambilList()

    suspend fun createSesi(
        kolamId: Int,
        nama: String,
        jamMulai: String,
        jamSelesai: String,
        isAktif: Boolean = true
    ): SesiKolam = api.createSesi(kolamId, SesiRequest(nama, jamMulai, jamSelesai, isAktif)).ambilData()

    suspend fun updateSesi(
        kolamId: Int,
        id: Int,
        nama: String,
        jamMulai: String,
        jamSelesai: String,
        isAktif: Boolean
    ): SesiKolam = api.updateSesi(kolamId, id, SesiRequest(nama, jamMulai, jamSelesai, isAktif)).ambilData()

    suspend fun deleteSesi(kolamId: Int, id: Int) {
        api.deleteSesi(kolamId, id).ambilData()
    }
}
