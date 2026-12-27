package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.User
import retrofit2.Response
import retrofit2.http.GET

// Profil user yang sedang login (dipakai untuk memulihkan sesi saat aplikasi dibuka).
interface ProfileApi {
    @GET("api/profile")
    suspend fun getProfile(): Response<ResponseData<User>>
}
