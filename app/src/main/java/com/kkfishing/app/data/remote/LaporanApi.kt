package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.DashboardRingkasan
import com.kkfishing.app.data.model.LaporanPendapatan
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

// Fase 3: dashboard & laporan pendapatan (ADMIN saja; kasir/customer 403 di server).
interface LaporanApi {
    @GET("api/dashboard")
    suspend fun getDashboard(): Response<ResponseData<DashboardRingkasan>>

    @GET("api/laporan/pendapatan")
    suspend fun getPendapatan(
        @Query("dari") dari: String? = null,
        @Query("sampai") sampai: String? = null,
        @Query("grup") grup: String? = null,
        @Query("metodeBayar") metodeBayar: String? = null
    ): Response<ResponseData<LaporanPendapatan>>
}
