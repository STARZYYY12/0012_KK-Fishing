package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.HasilPancing
import com.kkfishing.app.data.remote.CreateHasilPancingRequest
import com.kkfishing.app.data.remote.HasilPancingApi
import com.kkfishing.app.data.remote.UpdateHasilPancingRequest

class HasilPancingRepository(private val api: HasilPancingApi) {
    suspend fun getHasilPancing(): List<HasilPancing> = api.getHasilPancing().data ?: emptyList()
    suspend fun getHasilPancing(id: Int): HasilPancing = api.getHasilPancing(id).data!!
    suspend fun createHasilPancing(userId: Int, kolamId: Int, jumlahIkan: Int, bobotTotal: Double?, tanggal: String, catatan: String?): HasilPancing =
        api.createHasilPancing(CreateHasilPancingRequest(userId, kolamId, jumlahIkan, bobotTotal, tanggal, catatan)).data!!
    suspend fun updateHasilPancing(id: Int, userId: Int?, kolamId: Int?, jumlahIkan: Int?, bobotTotal: Double?, tanggal: String?, catatan: String?): HasilPancing =
        api.updateHasilPancing(id, UpdateHasilPancingRequest(userId, kolamId, jumlahIkan, bobotTotal, tanggal, catatan)).data!!
    suspend fun deleteHasilPancing(id: Int): HasilPancing = api.deleteHasilPancing(id).data!!
}
