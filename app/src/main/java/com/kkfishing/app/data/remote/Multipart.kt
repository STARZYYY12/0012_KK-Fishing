package com.kkfishing.app.data.remote

import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

// Membuat bagian multipart untuk upload gambar dari ByteArray hasil Photo Picker.
// tipeContoh: "image/png" atau "image/jpeg".
fun partGambar(field: String, bytes: ByteArray, namaFile: String, tipe: String): MultipartBody.Part {
    val body = bytes.toRequestBody(tipe.toMediaTypeOrNull())
    return MultipartBody.Part.createFormData(field, namaFile, body)
}
