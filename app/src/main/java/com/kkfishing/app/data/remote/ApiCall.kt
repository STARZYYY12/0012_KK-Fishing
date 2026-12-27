package com.kkfishing.app.data.remote

import com.google.gson.Gson
import retrofit2.Response

// Error dari backend (4xx/5xx) yang membawa pesan asli server.
class ApiException(val kode: Int, override val message: String) : Exception(message)

private val gson = Gson()

private fun Response<*>.pesanError(): String {
    val mentah = runCatching { errorBody()?.string() }.getOrNull()
    val dariServer = runCatching { gson.fromJson(mentah, ResponseData::class.java)?.message }.getOrNull()
    return dariServer ?: "Permintaan gagal (HTTP ${code()})"
}

// Ambil data tunggal; lempar ApiException bila skema respons tidak sesuai.
fun <T> Response<ResponseData<T>>.ambilData(): T {
    val body = body()
    if (!isSuccessful || body?.success != true) throw ApiException(code(), pesanError())
    return body.data ?: throw ApiException(code(), "Respons server kosong")
}

// Ambil list; null dianggap list kosong.
fun <T> Response<ResponseData<List<T>>>.ambilList(): List<T> {
    val body = body()
    if (!isSuccessful || body?.success != true) throw ApiException(code(), pesanError())
    return body.data ?: emptyList()
}
