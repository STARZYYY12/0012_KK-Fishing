package com.kkfishing.app.data.repository

import com.kkfishing.app.data.model.StafAkun
import com.kkfishing.app.data.remote.StafApi
import com.kkfishing.app.data.remote.StafRequest
import com.kkfishing.app.data.remote.ambilData
import com.kkfishing.app.data.remote.ambilList

class StafRepository(private val api: StafApi) {

    suspend fun getStaf(role: String? = null, cari: String? = null, aktif: Boolean? = null): List<StafAkun> =
        api.getUsers(role = role, cari = cari, aktif = aktif).ambilList()

    suspend fun createStaf(name: String, email: String, role: String, password: String): StafAkun =
        api.createUser(StafRequest(name = name, email = email, role = role, password = password)).ambilData()

    suspend fun updateStaf(id: Int, name: String, email: String, role: String, password: String?): StafAkun =
        api.updateUser(id, StafRequest(name = name, email = email, role = role, password = password)).ambilData()

    suspend fun nonaktifkan(id: Int): StafAkun = api.nonaktifkan(id).ambilData()

    suspend fun aktifkan(id: Int): StafAkun = api.aktifkan(id).ambilData()
}
