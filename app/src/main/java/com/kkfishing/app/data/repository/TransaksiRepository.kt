package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.Transaksi
import com.kkfishing.app.data.remote.CreateTransaksiRequest
import com.kkfishing.app.data.remote.TransaksiApi
import com.kkfishing.app.data.remote.UpdateTransaksiRequest

class TransaksiRepository(private val api: TransaksiApi) {
    suspend fun getTransaksi(): List<Transaksi> = api.getTransaksi().data ?: emptyList()
    suspend fun getTransaksi(id: Int): Transaksi = api.getTransaksi(id).data!!
    suspend fun createTransaksi(pesananId: Int, metodeBayar: String, status: String, totalBayar: Double, tanggalBayar: String?): Transaksi =
        api.createTransaksi(CreateTransaksiRequest(pesananId, metodeBayar, status, totalBayar, tanggalBayar)).data!!
    suspend fun updateTransaksi(id: Int, metodeBayar: String?, status: String?, totalBayar: Double?, tanggalBayar: String?): Transaksi =
        api.updateTransaksi(id, UpdateTransaksiRequest(metodeBayar, status, totalBayar, tanggalBayar)).data!!
    suspend fun deleteTransaksi(id: Int): Transaksi = api.deleteTransaksi(id).data!!
}
