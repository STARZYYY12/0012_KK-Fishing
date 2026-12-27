package com.kkfishing.app.data.remote

import com.kkfishing.app.data.model.StafAkun
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Akun staf (ADMIN/KASIR) — hanya untuk admin.
// password null saat update = password tidak diubah.
data class StafRequest(
    val name: String,
    val email: String,
    val role: String,
    val password: String? = null
)

interface StafApi {
    @GET("api/users")
    suspend fun getUsers(
        @Query("role") role: String? = null,
        @Query("cari") cari: String? = null,
        @Query("aktif") aktif: Boolean? = null
    ): Response<ResponseData<List<StafAkun>>>

    @POST("api/users")
    suspend fun createUser(@Body body: StafRequest): Response<ResponseData<StafAkun>>

    @PUT("api/users/{id}")
    suspend fun updateUser(@Path("id") id: Int, @Body body: StafRequest): Response<ResponseData<StafAkun>>

    @PATCH("api/users/{id}/nonaktifkan")
    suspend fun nonaktifkan(@Path("id") id: Int): Response<ResponseData<StafAkun>>

    @PATCH("api/users/{id}/aktifkan")
    suspend fun aktifkan(@Path("id") id: Int): Response<ResponseData<StafAkun>>
}
