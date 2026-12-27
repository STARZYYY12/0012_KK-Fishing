package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.Booking
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

// totalHarga TIDAK dikirim: server menghitung tarif kolam x durasi.
data class CreateBookingRequest(
    val kolamId: Int,
    val tanggal: String,
    val jamMulai: String,
    val jamSelesai: String
)

data class UpdateBookingStatusRequest(val status: String)

interface BookingApi {
    @GET("api/bookings")
    suspend fun getBookings(): Response<ResponseData<List<Booking>>>

    @POST("api/bookings")
    suspend fun createBooking(@Body body: CreateBookingRequest): Response<ResponseData<Booking>>

    @PATCH("api/bookings/{id}/status")
    suspend fun updateStatus(@Path("id") id: Int, @Body body: UpdateBookingStatusRequest): Response<ResponseData<Booking>>

    @PATCH("api/bookings/{id}/cancel")
    suspend fun cancel(@Path("id") id: Int): Response<ResponseData<Booking>>
}
