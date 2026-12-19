package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.Pesanan
import com.kkfishing.app.data.remote.CreatePesananRequest
import com.kkfishing.app.data.remote.PesananApi
import com.kkfishing.app.data.remote.UpdateStatusRequest

class PesananRepository(private val api: PesananApi) {
    suspend fun getPesanan(): List<Pesanan> = api.getPesanan().data ?: emptyList()
    suspend fun getPesanan(id: Int): Pesanan = api.getPesanan(id).data!!
    suspend fun createFromCart(userId: Int, bookingId: Int, kolamId: Int, itemIds: List<Int>): Pesanan =
        api.createFromCart(CreatePesananRequest(userId, bookingId, kolamId, itemIds)).data!!
    suspend fun updateStatus(id: Int, status: String): Pesanan = api.updateStatus(id, UpdateStatusRequest(status)).data!!
}
