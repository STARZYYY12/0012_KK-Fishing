package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

// Profil: hanya name yang bisa diubah (email & role ditolak backend).
data class UpdateProfileRequest(val name: String)

interface ProfileApi {
    @GET("api/profile")
    suspend fun getProfile(): Response<ResponseData<User>>

    @PUT("api/profile")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): Response<ResponseData<User>>
}
