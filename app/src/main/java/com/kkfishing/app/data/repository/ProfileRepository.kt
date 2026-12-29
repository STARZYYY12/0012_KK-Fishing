package com.kkfishing.app.data.repository

import com.kkfishing.app.data.local.Session
import com.kkfishing.app.data.model.User
import com.kkfishing.app.data.remote.ProfileApi
import com.kkfishing.app.data.remote.UpdateProfileRequest
import com.kkfishing.app.data.remote.ambilData

class ProfileRepository(private val api: ProfileApi) {

    suspend fun getProfil(): User {
        val user = api.getProfile().ambilData()
        Session.currentUser = user
        return user
    }

    // Hanya name yang diubah; email & role tidak dikirim (backend akan menolak).
    suspend fun ubahNama(name: String): User {
        val user = api.updateProfile(UpdateProfileRequest(name)).ambilData()
        Session.currentUser = user
        return user
    }
}
