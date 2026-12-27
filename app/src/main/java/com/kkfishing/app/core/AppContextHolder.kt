package com.kkfishing.app.core

import android.content.Context

// Menyimpan application context agar komponen data-layer (mis. OkHttp Authenticator)
// bisa mengakses TokenStore tanpa mengoper Context lewat constructor network.
object AppContextHolder {
    @Volatile
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun require(): Context =
        appContext ?: throw IllegalStateException("AppContextHolder belum di-init (Application.onCreate)")
}
