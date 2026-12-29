package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.Booking
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// totalHarga TIDAK dikirim: server yang menghitung.
// - kolam SESI dengan jadwal  -> kirim sesiId saja (jam diambil dari sesi)
// - kolam SESI tanpa jadwal   -> kirim jamMulai & jamSelesai (perilaku lama)
// - kolam KILOAN              -> kirim jamMulai saja (total sewa 0, bayar per kg)
data class CreateBookingRequest(
    val kolamId: Int,
    val tanggal: String,
    val sesiId: Int? = null,
    val jamMulai: String? = null,
    val jamSelesai: String? = null
)

// metodeBayar: TUNAI/TRANSFER saat kasir menerima uang; null = bayar nanti.
// beratKg: wajib saat menyelesaikan booking kolam KILOAN (total = berat x harga/kg, dihitung server).
data class UpdateBookingStatusRequest(
    val status: String,
    val metodeBayar: String? = null,
    val beratKg: Double? = null
)

interface BookingApi {
    @GET("api/bookings")
    suspend fun getBookings(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("tanggal") tanggal: String? = null
    ): Response<ResponseData<List<Booking>>>

    @POST("api/bookings")
    suspend fun createBooking(@Body body: CreateBookingRequest): Response<ResponseData<Booking>>

    @PATCH("api/bookings/{id}/status")
    suspend fun updateStatus(@Path("id") id: Int, @Body body: UpdateBookingStatusRequest): Response<ResponseData<Booking>>

    @PATCH("api/bookings/{id}/cancel")
    suspend fun cancel(@Path("id") id: Int): Response<ResponseData<Booking>>
}
