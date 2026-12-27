package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.Kategori
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface KategoriApi {
    @GET("api/kategori")
    suspend fun getKategori(): Response<ResponseData<List<Kategori>>>

    @GET("api/kategori/{id}")
    suspend fun getKategori(@Path("id") id: Int): Response<ResponseData<Kategori>>
}
