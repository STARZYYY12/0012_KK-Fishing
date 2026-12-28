package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.DashboardRingkasan
import com.kkfishing.app.data.model.LaporanPendapatan
import com.kkfishing.app.data.remote.LaporanApi
import com.kkfishing.app.data.remote.ambilData

class LaporanRepository(private val api: LaporanApi) {

    suspend fun getDashboard(): DashboardRingkasan = api.getDashboard().ambilData()

    suspend fun getPendapatan(
        dari: String? = null,
        sampai: String? = null,
        grup: String = "hari",
        metodeBayar: String? = null
    ): LaporanPendapatan = api.getPendapatan(dari = dari, sampai = sampai, grup = grup, metodeBayar = metodeBayar).ambilData()
}
