package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.SesiKolam
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Jadwal sesi mancing per kolam. Baca publik, tulis khusus ADMIN (backend yang menjaga).
data class SesiRequest(
    val nama: String,
    val jamMulai: String,
    val jamSelesai: String,
    val isAktif: Boolean = true,
    // Kuota peserta sesi (null = pakai kapasitas kolam).
    val kuota: Int? = null
)

interface SesiApi {
    @GET("api/kolam/{kolamId}/sesi")
    suspend fun getSesi(@Path("kolamId") kolamId: Int): Response<ResponseData<List<SesiKolam>>>

    @POST("api/kolam/{kolamId}/sesi")
    suspend fun createSesi(
        @Path("kolamId") kolamId: Int,
        @Body body: SesiRequest
    ): Response<ResponseData<SesiKolam>>

    @PUT("api/kolam/{kolamId}/sesi/{id}")
    suspend fun updateSesi(
        @Path("kolamId") kolamId: Int,
        @Path("id") id: Int,
        @Body body: SesiRequest
    ): Response<ResponseData<SesiKolam>>

    @DELETE("api/kolam/{kolamId}/sesi/{id}")
    suspend fun deleteSesi(
        @Path("kolamId") kolamId: Int,
        @Path("id") id: Int
    ): Response<ResponseData<Any>>
}
