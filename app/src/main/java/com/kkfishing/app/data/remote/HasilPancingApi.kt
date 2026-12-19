package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.HasilPancing
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class CreateHasilPancingRequest(
    val userId: Int,
    val kolamId: Int,
    val jumlahIkan: Int,
    val bobotTotal: Double?,
    val tanggal: String,
    val catatan: String?
)

data class UpdateHasilPancingRequest(
    val userId: Int? = null,
    val kolamId: Int? = null,
    val jumlahIkan: Int? = null,
    val bobotTotal: Double? = null,
    val tanggal: String? = null,
    val catatan: String? = null
)

interface HasilPancingApi {
    @GET("api/hasil-pancing")
    suspend fun getHasilPancing(): ResponseData<List<HasilPancing>>

    @GET("api/hasil-pancing/{id}")
    suspend fun getHasilPancing(@Path("id") id: Int): ResponseData<HasilPancing>

    @POST("api/hasil-pancing")
    suspend fun createHasilPancing(@Body body: CreateHasilPancingRequest): ResponseData<HasilPancing>

    @PUT("api/hasil-pancing/{id}")
    suspend fun updateHasilPancing(@Path("id") id: Int, @Body body: UpdateHasilPancingRequest): ResponseData<HasilPancing>

    @DELETE("api/hasil-pancing/{id}")
    suspend fun deleteHasilPancing(@Path("id") id: Int): ResponseData<HasilPancing>
}
