package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.Booking
import com.kkfishing.app.data.remote.BookingApi
import com.kkfishing.app.data.remote.CreateBookingRequest
import com.kkfishing.app.data.remote.UpdateBookingStatusRequest
import com.kkfishing.app.data.remote.ambilData
import com.kkfishing.app.data.remote.ambilList

class BookingRepository(private val api: BookingApi) {

    suspend fun getBookings(): List<Booking> = api.getBookings().ambilList()

    // jamMulai/jamSelesai harus format HH:MM (dipakai server untuk hitung durasi).
    suspend fun createBooking(kolamId: Int, tanggal: String, jamMulai: String, jamSelesai: String): Booking =
        api.createBooking(CreateBookingRequest(kolamId, tanggal, jamMulai, jamSelesai)).ambilData()

    suspend fun updateStatus(id: Int, status: String): Booking =
        api.updateStatus(id, UpdateBookingStatusRequest(status)).ambilData()

    suspend fun cancel(id: Int): Booking = api.cancel(id).ambilData()
}
