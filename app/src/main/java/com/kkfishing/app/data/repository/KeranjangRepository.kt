package com.kkfishing.app.data.repository

import com.kkfishing.app.data.local.Session
import com.kkfishing.app.data.model.KeranjangItem
import com.kkfishing.app.data.remote.AddKeranjangRequest
import com.kkfishing.app.data.remote.KeranjangApi
import com.kkfishing.app.data.remote.UpdateKeranjangRequest
import com.kkfishing.app.data.remote.ambilData
import com.kkfishing.app.data.remote.ambilList

class KeranjangRepository(private val api: KeranjangApi) {

    suspend fun getKeranjang(): List<KeranjangItem> = api.getKeranjang().ambilList()

    suspend fun addItem(produkKantinId: Int, jumlah: Int = 1): KeranjangItem {
        val userId = Session.currentUser?.id
            ?: throw IllegalStateException("Sesi tidak ditemukan, silakan login ulang")
        return api.addItem(AddKeranjangRequest(userId, produkKantinId, jumlah)).ambilData()
    }

    suspend fun updateItem(id: Int, jumlah: Int): KeranjangItem =
        api.updateItem(id, UpdateKeranjangRequest(jumlah)).ambilData()

    suspend fun removeItem(id: Int) {
        api.removeItem(id).ambilData()
    }
}
