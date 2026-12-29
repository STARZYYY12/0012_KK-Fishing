package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.Pesanan
import com.kkfishing.app.data.remote.CreatePesananRequest
import com.kkfishing.app.data.remote.PesananApi
import com.kkfishing.app.data.remote.UpdateStatusRequest
import com.kkfishing.app.data.remote.ambilData
import com.kkfishing.app.data.remote.ambilList

class PesananRepository(private val api: PesananApi) {

    suspend fun getPesanan(): List<Pesanan> = api.getPesanan().ambilList()

    suspend fun getPesanan(id: Int): Pesanan = api.getPesanan(id).ambilData()

    suspend fun createFromCart(bookingId: Int, kolamId: Int, nomorLapak: Int, itemIds: List<Int>): Pesanan =
        api.createFromCart(CreatePesananRequest(bookingId, kolamId, nomorLapak, itemIds)).ambilData()

    suspend fun updateStatus(id: Int, status: String): Pesanan =
        api.updateStatus(id, UpdateStatusRequest(status)).ambilData()

    // Batal pesanan (KASIR saja): stok dikembalikan oleh server.
    suspend fun batalPesanan(id: Int): Pesanan = api.cancel(id).ambilData()
}
