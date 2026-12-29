package com.kkfishing.app.data.repository

import com.kkfishing.app.data.local.Session
import com.kkfishing.app.data.local.TokenStore
import com.kkfishing.app.data.model.User
import com.kkfishing.app.data.remote.AuthApi
import com.kkfishing.app.data.remote.AuthPayload
import com.kkfishing.app.data.remote.LoginRequest
import com.kkfishing.app.data.remote.LogoutRequest
import com.kkfishing.app.data.remote.ProfileApi
import com.kkfishing.app.data.remote.RefreshRequest
import com.kkfishing.app.data.remote.RegisterRequest
import com.kkfishing.app.data.remote.ResponseData
import kotlinx.coroutines.flow.first
import retrofit2.Response

data class AuthResult(
    val success: Boolean,
    val message: String,
    val user: User? = null,
    val accessToken: String? = null,
    val refreshToken: String? = null
)

class AuthRepository(
    private val authApi: AuthApi,
    private val profileApi: ProfileApi,
    private val tokenStore: TokenStore
) {
    private val gson = com.google.gson.Gson()

    // Ambil pesan asli dari backend pada respons 4xx/5xx (body() null saat error).
    private fun pesanGagal(response: Response<*>): String {
        val mentah = runCatching { response.errorBody()?.string() }.getOrNull()
        val json = runCatching { gson.fromJson(mentah, com.google.gson.JsonObject::class.java) }.getOrNull()
        val pesan = json?.get("message")?.takeIf { !it.isJsonNull }?.asString
        if (!pesan.isNullOrBlank()) return pesan
        val errorPertama = json?.getAsJsonArray("errors")?.firstOrNull()
            ?.takeIf { it.isJsonObject }?.asJsonObject?.get("msg")?.takeIf { !it.isJsonNull }?.asString
        if (!errorPertama.isNullOrBlank()) return errorPertama
        return when (response.code()) {
            401 -> "Email atau password salah"
            403 -> "Akun tidak aktif atau akses ditolak"
            else -> "Permintaan gagal (HTTP ${response.code()})"
        }
    }

    private suspend fun handle(
        response: Response<ResponseData<AuthPayload>>,
        save: Boolean
    ): AuthResult {
        return try {
            val body = response.body()
            val payload = if (response.isSuccessful) body?.data else null
            if (payload != null) {
                if (save) tokenStore.saveTokens(payload.accessToken, payload.refreshToken)
                AuthResult(true, body?.message ?: "Berhasil", payload.user, payload.accessToken, payload.refreshToken)
            } else {
                AuthResult(false, pesanGagal(response))
            }
        } catch (e: Exception) {
            AuthResult(false, "Gagal konek ke server: ${e.message ?: "unknown"}")
        }
    }

    suspend fun login(email: String, password: String): AuthResult =
        handle(authApi.login(LoginRequest(email, password)), save = true)

    suspend fun register(name: String, email: String, password: String): AuthResult =
        handle(authApi.register(RegisterRequest(name, email, password)), save = true)

    suspend fun refresh(): AuthResult {
        val rt = tokenStore.refreshToken.first() ?: return AuthResult(false, "Refresh token kosong")
        return handle(authApi.refresh(RefreshRequest(rt)), save = true)
    }

    suspend fun logout() {
        // REQ-AUTH-7: cabut refresh token di server dulu (wajib login/Bearer).
        // Kalau jaringan gagal, logout tetap dilanjutkan supaya pengguna tidak tertahan.
        runCatching {
            val rt = tokenStore.refreshToken.first()
            if (rt != null) authApi.logout(LogoutRequest(rt))
        }
        tokenStore.clearTokens()
        Session.currentUser = null
    }

    // Dipanggil saat aplikasi dibuka: pulihkan token dari DataStore lalu ambil profil.
    // 401 ditangani otomatis oleh ApiClient (tukar refresh token lalu ulangi sekali).
    suspend fun pulihkanSesi(): User? {
        val adaToken = tokenStore.muatKeMemori()
        if (!adaToken) return null
        val response = runCatching { profileApi.getProfile() }.getOrNull() ?: return null
        val user = if (response.isSuccessful) response.body()?.data else null
        if (user != null) Session.currentUser = user
        return user
    }
}
