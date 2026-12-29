package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.Kolam
import com.kkfishing.app.data.remote.KolamApi
import com.kkfishing.app.data.remote.KolamRequest
import com.kkfishing.app.data.remote.ambilData
import com.kkfishing.app.data.remote.ambilList

class KolamRepository(private val api: KolamApi) {

    suspend fun getKolam(): List<Kolam> = api.getKolam().ambilList()

    suspend fun createKolam(nama: String, kode: String?, jenisIkan: String?, kapasitas: Int, harga: Double, durasiJam: Int, sistem: String, jamBuka: String?, jamTutup: String?, status: String?): Kolam =
        api.createKolam(
            KolamRequest(kode = kode, nama = nama, jenisIkan = jenisIkan, kapasitas = kapasitas, harga = harga, durasiJam = durasiJam, sistem = sistem, jamBuka = jamBuka, jamTutup = jamTutup, status = status)
        ).ambilData()

    suspend fun updateKolam(id: Int, nama: String, kode: String?, jenisIkan: String?, kapasitas: Int, harga: Double, durasiJam: Int, sistem: String, jamBuka: String?, jamTutup: String?, status: String?): Kolam =
        api.updateKolam(
            id,
            KolamRequest(kode = kode, nama = nama, jenisIkan = jenisIkan, kapasitas = kapasitas, harga = harga, durasiJam = durasiJam, sistem = sistem, jamBuka = jamBuka, jamTutup = jamTutup, status = status)
        ).ambilData()

    suspend fun deleteKolam(id: Int) {
        api.deleteKolam(id).ambilData()
    }
}
