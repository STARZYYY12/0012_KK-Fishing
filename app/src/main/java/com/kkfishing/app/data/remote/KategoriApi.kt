package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.Kategori
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class KategoriRequest(val nama: String)

interface KategoriApi {
    @GET("api/kategori")
    suspend fun getKategori(): Response<ResponseData<List<Kategori>>>

    @GET("api/kategori/{id}")
    suspend fun getKategori(@Path("id") id: Int): Response<ResponseData<Kategori>>

    // CRUD kategori: ADMIN saja (kasir & customer 403 di server).
    @POST("api/kategori")
    suspend fun createKategori(@Body body: KategoriRequest): Response<ResponseData<Kategori>>

    @PUT("api/kategori/{id}")
    suspend fun updateKategori(@Path("id") id: Int, @Body body: KategoriRequest): Response<ResponseData<Kategori>>

    @DELETE("api/kategori/{id}")
    suspend fun deleteKategori(@Path("id") id: Int): Response<ResponseData<Unit>>
}
