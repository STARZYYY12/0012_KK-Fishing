package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.Pesanan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

// kolamId tetap dikirim untuk pemeriksaan silang, tetapi server menurunkannya dari booking.
// nomorLapak wajib (1..kapasitas kolam booking).
data class CreatePesananRequest(
    val bookingId: Int,
    val kolamId: Int,
    val nomorLapak: Int,
    val itemIds: List<Int>
)

data class UpdateStatusRequest(val status: String)

interface PesananApi {
    @GET("api/pesanan")
    suspend fun getPesanan(): Response<ResponseData<List<Pesanan>>>

    @GET("api/pesanan/{id}")
    suspend fun getPesanan(@Path("id") id: Int): Response<ResponseData<Pesanan>>

    @POST("api/pesanan/from-cart")
    suspend fun createFromCart(@Body body: CreatePesananRequest): Response<ResponseData<Pesanan>>

    @PATCH("api/pesanan/{id}/status")
    suspend fun updateStatus(@Path("id") id: Int, @Body body: UpdateStatusRequest): Response<ResponseData<Pesanan>>

    // Batalkan pesanan (KASIR): hanya sebelum DIPROSES, stok dikembalikan server.
    @PATCH("api/pesanan/{id}/cancel")
    suspend fun cancel(@Path("id") id: Int): Response<ResponseData<Pesanan>>
}
