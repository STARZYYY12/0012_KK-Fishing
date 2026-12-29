package com.kkfishing.app.data.remote

import com.kkfishing.app.core.AppContextHolder
import com.kkfishing.app.data.local.AuthEvents
import com.kkfishing.app.data.local.TokenMemory
import com.kkfishing.app.data.local.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    private const val BASE_URL = com.kkfishing.app.core.Konfigurasi.BASE_URL

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    // Menambahkan "Authorization: Bearer <token>" bila sesi tersedia.
    private val authInterceptor = Interceptor { chain ->
        val token = TokenMemory.accessToken
        val request = if (token.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        chain.proceed(request)
    }

    // Client terpisah untuk menukar refresh token (tanpa authenticator -> tidak rekursif).
    private val refreshClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val refreshRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(refreshClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Tukar refresh token -> access token baru. null bila gagal.
    private fun tukarRefreshToken(): String? {
        val refresh = TokenMemory.refreshToken ?: return null
        val api = refreshRetrofit.create(AuthApi::class.java)
        val response = runCatching { runBlocking { api.refresh(RefreshRequest(refresh)) } }.getOrNull() ?: return null
        val payload = if (response.isSuccessful) response.body()?.data else null
        if (payload == null) return null
        runCatching { TokenStore.get(AppContextHolder.require()).saveTokensAsync(payload.accessToken, payload.refreshToken) }
        TokenMemory.set(payload.accessToken, payload.refreshToken)
        return payload.accessToken
    }

    private fun jumlahPercobaan(response: Response): Int {
        var jumlah = 1
        var sebelumnya = response.priorResponse
        while (sebelumnya != null) {
            jumlah++
            sebelumnya = sebelumnya.priorResponse
        }
        return jumlah
    }

    // 401 -> tukar refresh token, lalu ulangi request SEKALI. Gagal -> sesi dihapus + ke Login.
    private val authenticator = Authenticator { _: Route?, response: Response ->
        if (jumlahPercobaan(response) >= 2) return@Authenticator null

        val tokenGagal = response.request.header("Authorization")?.removePrefix("Bearer ")?.trim()
        val tokenSekarang = TokenMemory.accessToken

        // Request lain sudah memperbarui token: cukup ulangi dengan token terbaru.
        if (!tokenSekarang.isNullOrBlank() && tokenSekarang != tokenGagal) {
            return@Authenticator response.request.newBuilder()
                .header("Authorization", "Bearer $tokenSekarang")
                .build()
        }

        val tokenBaru = tukarRefreshToken()
        if (tokenBaru == null) {
            TokenMemory.clear()
            runCatching { TokenStore.get(AppContextHolder.require()).clearTokensAsync() }
            AuthEvents.kirimSesiBerakhir()
            null
        } else {
            response.request.newBuilder()
                .header("Authorization", "Bearer $tokenBaru")
                .build()
        }
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(authInterceptor)
        .addInterceptor(logging)
        .authenticator(authenticator)
        .build()

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // URL lengkap untuk file upload (path dari backend berbentuk '/uploads/...').
    fun urlPenuh(path: String?): String? = com.kkfishing.app.core.UrlUnggahan.penuh(path)
}
