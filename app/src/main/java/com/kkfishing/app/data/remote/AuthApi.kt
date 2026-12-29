package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val name: String, val email: String, val password: String)
data class RefreshRequest(val refreshToken: String)

// Body logout: refresh token yang mau dicabut (server yang menghapus dari database).
data class LogoutRequest(val refreshToken: String?)

data class AuthPayload(
    // /api/auth/refresh tidak selalu mengirim user -> nullable.
    val user: User? = null,
    val accessToken: String,
    val refreshToken: String
)

interface AuthApi {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ResponseData<AuthPayload>>

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ResponseData<AuthPayload>>

    @POST("api/auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): Response<ResponseData<AuthPayload>>

    // Logout wajib login (Bearer) + mencabut refresh token di server (REQ-AUTH-7).
    @POST("api/auth/logout")
    suspend fun logout(@Body body: LogoutRequest): Response<ResponseData<Any>>
}
