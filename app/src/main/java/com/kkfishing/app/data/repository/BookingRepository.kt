package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.Booking
import com.kkfishing.app.data.remote.BookingApi
import com.kkfishing.app.data.remote.CreateBookingRequest
import com.kkfishing.app.data.remote.UpdateBookingStatusRequest
import com.kkfishing.app.data.remote.ambilData
import com.kkfishing.app.data.remote.ambilList

class BookingRepository(private val api: BookingApi) {

    suspend fun getBookings(
        search: String? = null,
        status: String? = null,
        tanggal: String? = null
    ): List<Booking> = api.getBookings(search, status, tanggal).ambilList()

    // kolam SESI berjadwal: cukup sesiId. kolam SESI lama: jamMulai+jamSelesai.
    // kolam KILOAN: jamMulai saja (jam selesai diisi server, total sewa 0).
    suspend fun createBooking(
        kolamId: Int,
        tanggal: String,
        sesiId: Int? = null,
        jamMulai: String? = null,
        jamSelesai: String? = null
    ): Booking =
        api.createBooking(CreateBookingRequest(kolamId, tanggal, sesiId, jamMulai, jamSelesai)).ambilData()

    suspend fun updateStatus(
        id: Int,
        status: String,
        metodeBayar: String? = null,
        beratKg: Double? = null
    ): Booking =
        api.updateStatus(id, UpdateBookingStatusRequest(status, metodeBayar, beratKg)).ambilData()

    suspend fun cancel(id: Int): Booking = api.cancel(id).ambilData()
}
