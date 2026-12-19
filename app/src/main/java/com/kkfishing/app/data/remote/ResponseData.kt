package com.kkfishing.app.data.remote

data class ResponseData<T>(
    val success: Boolean? = null,
    val message: String? = null,
    val data: T? = null,
    val errors: List<Any>? = null
)
