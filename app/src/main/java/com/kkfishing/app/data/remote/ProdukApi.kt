package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.ProdukKantin
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface ProdukApi {
    @GET("api/produk")
    suspend fun getProduk(): Response<ResponseData<List<ProdukKantin>>>

    @GET("api/produk/{id}")
    suspend fun getProduk(@Path("id") id: Int): Response<ResponseData<ProdukKantin>>
}
