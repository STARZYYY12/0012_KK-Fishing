package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.Pesanan
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.Path

data class CreatePesananRequest(
    val userId: Int,
    val bookingId: Int,
    val kolamId: Int,
    val itemIds: List<Int>
)

data class UpdateStatusRequest(val status: String)

interface PesananApi {
    @GET("api/pesanan")
    suspend fun getPesanan(): ResponseData<List<Pesanan>>

    @GET("api/pesanan/{id}")
    suspend fun getPesanan(@Path("id") id: Int): ResponseData<Pesanan>

    @POST("api/pesanan/from-cart")
    suspend fun createFromCart(@Body body: CreatePesananRequest): ResponseData<Pesanan>

    @PATCH("api/pesanan/{id}/status")
    suspend fun updateStatus(@Path("id") id: Int, @Body body: UpdateStatusRequest): ResponseData<Pesanan>
}
