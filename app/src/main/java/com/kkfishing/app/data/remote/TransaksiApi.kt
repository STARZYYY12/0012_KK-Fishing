package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.Transaksi
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

// Total TIDAK dikirim: server menghitung dari pesanan/booking.
// Isi tepat salah satu: pesananId atau bookingId (null otomatis tidak dikirim Gson).
data class CreateTransaksiRequest(
    val pesananId: Int? = null,
    val bookingId: Int? = null,
    val metodeBayar: String,
    // Hanya untuk booking kolam KILOAN: server menghitung total = beratKg x harga per kg.
    val beratKg: Double? = null
)

data class UpdateTransaksiStatusRequest(
    val status: String,
    // Wajib diisi saat menandai LUNAS: TUNAI atau TRANSFER.
    val metodeBayar: String? = null
)

interface TransaksiApi {
    @GET("api/transaksi")
    suspend fun getTransaksi(
        @Query("status") status: String? = null,
        @Query("metodeBayar") metodeBayar: String? = null,
        @Query("dari") dari: String? = null,
        @Query("sampai") sampai: String? = null,
        @Query("pesananId") pesananId: Int? = null,
        @Query("bookingId") bookingId: Int? = null
    ): Response<ResponseData<List<Transaksi>>>

    @POST("api/transaksi")
    suspend fun createTransaksi(@Body body: CreateTransaksiRequest): Response<ResponseData<Transaksi>>

    @PATCH("api/transaksi/{id}/status")
    suspend fun updateStatus(@Path("id") id: Int, @Body body: UpdateTransaksiStatusRequest): Response<ResponseData<Transaksi>>

    // Bukti bayar (opsional, hanya TRANSFER): JPEG/PNG maks 2 MB.
    @Multipart
    @POST("api/transaksi/{id}/bukti")
    suspend fun uploadBukti(@Path("id") id: Int, @Part bukti: MultipartBody.Part): Response<ResponseData<Transaksi>>
}
