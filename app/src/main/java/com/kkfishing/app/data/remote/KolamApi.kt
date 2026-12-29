package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.Kolam
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// harga = tarif sewa per jam (wajib > 0 agar booking bisa dibuat).
// durasiJam = durasi standar satu sesi (1-24 jam).
// jamBuka/jamTutup = jam operasional, wajib untuk KILOAN dan null untuk SESI.
data class KolamRequest(
    val kode: String? = null,
    val nama: String,
    val jenisIkan: String? = null,
    val kapasitas: Int = 0,
    val harga: Double = 0.0,
    val durasiJam: Int = 1,
    // SESI = jadwal sesi dari admin; KILOAN = buka terus, harga per kg.
    val sistem: String = "SESI",
    val jamBuka: String? = null,
    val jamTutup: String? = null,
    val status: String? = null
)

interface KolamApi {
    @GET("api/kolam")
    suspend fun getKolam(): Response<ResponseData<List<Kolam>>>

    @POST("api/kolam")
    suspend fun createKolam(@Body body: KolamRequest): Response<ResponseData<Kolam>>

    @PUT("api/kolam/{id}")
    suspend fun updateKolam(@Path("id") id: Int, @Body body: KolamRequest): Response<ResponseData<Kolam>>

    @DELETE("api/kolam/{id}")
    suspend fun deleteKolam(@Path("id") id: Int): Response<ResponseData<Any>>
}
