package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.ProdukKantin
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

data class ProdukRequest(
    val kode: String? = null,
    val nama: String,
    val kategoriId: Int,
    val harga: Double,
    val stok: Int = 0,
    val isAktif: Boolean = true
)

interface ProdukApi {
    @GET("api/produk")
    suspend fun getProduk(): Response<ResponseData<List<ProdukKantin>>>

    @GET("api/produk/{id}")
    suspend fun getProduk(@Path("id") id: Int): Response<ResponseData<ProdukKantin>>

    @POST("api/produk")
    suspend fun createProduk(@Body body: ProdukRequest): Response<ResponseData<ProdukKantin>>

    @PUT("api/produk/{id}")
    suspend fun updateProduk(@Path("id") id: Int, @Body body: ProdukRequest): Response<ResponseData<ProdukKantin>>

    @DELETE("api/produk/{id}")
    suspend fun deleteProduk(@Path("id") id: Int): Response<ResponseData<Any>>

    // Foto produk: JPEG/PNG maks 2 MB, hanya admin.
    @Multipart
    @POST("api/produk/{id}/foto")
    suspend fun uploadFoto(@Path("id") id: Int, @Part foto: MultipartBody.Part): Response<ResponseData<ProdukKantin>>
}
