package com.kkfishing.app.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    private const val BASE_URL = "http://10.0.2.2:3000/"

    // Token disimpan di memori setelah login/refresh (sumber utama tetap DataStore).
    @Volatile
    private var accessToken: String? = null

    fun setToken(token: String?) {
        accessToken = token
    }

    fun clearToken() {
        accessToken = null
    }

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    // Menambahkan "Authorization: Bearer <token>" ke setiap request bila token tersedia.
    // Tanpa ini semua endpoint ber-Bearer (pesanan, transaksi, booking) akan 401.
    private val authInterceptor = okhttp3.Interceptor { chain ->
        val token = accessToken
        val request = if (token.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        chain.proceed(request)
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(authInterceptor)
        .addInterceptor(logging)
        .build()

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}
