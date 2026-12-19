package com.kkfishing.app.data.repository

import com.kkfishing.app.data.local.TokenStore
import com.kkfishing.app.data.model.User
import com.kkfishing.app.data.remote.AuthApi
import com.kkfishing.app.data.remote.LoginRequest
import com.kkfishing.app.data.remote.RefreshRequest
import com.kkfishing.app.data.remote.RegisterRequest
import kotlinx.coroutines.flow.first

data class AuthResult(
    val success: Boolean,
    val message: String,
    val user: User? = null,
    val accessToken: String? = null,
    val refreshToken: String? = null
)

class AuthRepository(
    private val authApi: AuthApi,
    private val tokenStore: TokenStore
) {
    suspend fun login(email: String, password: String): AuthResult {
        val res = authApi.login(LoginRequest(email, password))
        val payload = res.data
        return if (payload != null) {
            tokenStore.saveTokens(payload.accessToken, payload.refreshToken)
            AuthResult(true, "Berhasil login", payload.user, payload.accessToken, payload.refreshToken)
        } else {
            AuthResult(false, res.message ?: "Login gagal")
        }
    }

    suspend fun register(name: String, email: String, password: String): AuthResult {
        val res = authApi.register(RegisterRequest(name, email, password))
        val payload = res.data
        return if (payload != null) {
            tokenStore.saveTokens(payload.accessToken, payload.refreshToken)
            AuthResult(true, "Registrasi berhasil", payload.user, payload.accessToken, payload.refreshToken)
        } else {
            AuthResult(false, res.message ?: "Registrasi gagal")
        }
    }

    suspend fun refresh(): AuthResult {
        val rt = tokenStore.refreshToken.first() ?: return AuthResult(false, "Refresh token kosong")
        val res = authApi.refresh(RefreshRequest(rt))
        val payload = res.data
        return if (payload != null) {
            tokenStore.saveTokens(payload.accessToken, payload.refreshToken)
            AuthResult(true, "Token diperbarui", payload.user, payload.accessToken, payload.refreshToken)
        } else {
            AuthResult(false, res.message ?: "Refresh gagal")
        }
    }

    suspend fun logout() {
        tokenStore.clearTokens()
    }
}
