package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.Ketersediaan
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// Ketersediaan kolam per tanggal: jam sesi (SESI) atau jam buka-tutup (KILOAN)
// beserta jumlah terisi dan sisa kuota. Publik (tanpa token).
interface KetersediaanApi {
    @GET("api/kolam/{kolamId}/ketersediaan")
    suspend fun getKetersediaan(
        @Path("kolamId") kolamId: Int,
        @Query("tanggal") tanggal: String
    ): Response<ResponseData<Ketersediaan>>
}
