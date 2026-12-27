package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.KeranjangItem
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

data class AddKeranjangRequest(val userId: Int, val produkKantinId: Int, val jumlah: Int)
data class UpdateKeranjangRequest(val jumlah: Int)

interface KeranjangApi {
    @GET("api/keranjang")
    suspend fun getKeranjang(): Response<ResponseData<List<KeranjangItem>>>

    @POST("api/keranjang")
    suspend fun addItem(@Body body: AddKeranjangRequest): Response<ResponseData<KeranjangItem>>

    @PATCH("api/keranjang/{id}")
    suspend fun updateItem(@Path("id") id: Int, @Body body: UpdateKeranjangRequest): Response<ResponseData<KeranjangItem>>

    @DELETE("api/keranjang/{id}")
    suspend fun removeItem(@Path("id") id: Int): Response<ResponseData<Any>>
}
