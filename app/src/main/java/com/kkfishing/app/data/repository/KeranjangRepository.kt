package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.KeranjangItem
import com.kkfishing.app.data.remote.KeranjangApi

class KeranjangRepository(private val api: KeranjangApi) {
    suspend fun getKeranjang(): List<KeranjangItem> = api.getKeranjang().data ?: emptyList()
    suspend fun addItem(userId: Int, produkKantinId: Int, jumlah: Int): KeranjangItem =
        api.addItem(com.kkfishing.app.data.remote.AddKeranjangRequest(userId, produkKantinId, jumlah)).data!!
    suspend fun updateItem(id: Int, jumlah: Int): KeranjangItem =
        api.updateItem(id, com.kkfishing.app.data.remote.UpdateKeranjangRequest(jumlah)).data!!
    suspend fun removeItem(id: Int) = api.removeItem(id)
}
