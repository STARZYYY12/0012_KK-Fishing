package com.kkfishing.app.data.local

// Cache token di memori: dibaca sinkron oleh interceptor/authenticator OkHttp.
// Sumber permanennya tetap DataStore (TokenStore); kelas ini hanya cermin cepatnya.
object TokenMemory {
    @Volatile
    var accessToken: String? = null
        private set

    @Volatile
    var refreshToken: String? = null
        private set

    fun set(access: String?, refresh: String?) {
        accessToken = access
        refreshToken = refresh
    }

    fun clear() {
        accessToken = null
        refreshToken = null
    }

    fun punyaSesi(): Boolean = !accessToken.isNullOrBlank() && !refreshToken.isNullOrBlank()
}
