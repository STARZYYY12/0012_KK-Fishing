package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.Transaksi
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class CreateTransaksiRequest(
    val pesananId: Int,
    val metodeBayar: String,
    val status: String,
    val totalBayar: Double,
    val tanggalBayar: String?
)

data class UpdateTransaksiRequest(val metodeBayar: String? = null, val status: String? = null, val totalBayar: Double? = null, val tanggalBayar: String? = null)

interface TransaksiApi {
    @GET("api/transaksi")
    suspend fun getTransaksi(): ResponseData<List<Transaksi>>

    @GET("api/transaksi/{id}")
    suspend fun getTransaksi(@Path("id") id: Int): ResponseData<Transaksi>

    @POST("api/transaksi")
    suspend fun createTransaksi(@Body body: CreateTransaksiRequest): ResponseData<Transaksi>

    @PUT("api/transaksi/{id}")
    suspend fun updateTransaksi(@Path("id") id: Int, @Body body: UpdateTransaksiRequest): ResponseData<Transaksi>

    @DELETE("api/transaksi/{id}")
    suspend fun deleteTransaksi(@Path("id") id: Int): ResponseData<Transaksi>
}
