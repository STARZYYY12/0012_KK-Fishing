package com.kkfishing.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "auth_tokens")

// Penyimpanan token (DataStore). Singleton supaya bisa dipakai dari Application,
// ViewModel, dan OkHttp Authenticator lewat AppContextHolder.
class TokenStore private constructor(private val context: Context) {

    private val accessTokenKey = stringPreferencesKey("access_token")
    private val refreshTokenKey = stringPreferencesKey("refresh_token")

    // Scope untuk menyimpan token dari konteks non-suspend (mis. Authenticator).
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val accessToken: Flow<String?> = context.dataStore.data.map { it[accessTokenKey] }
    val refreshToken: Flow<String?> = context.dataStore.data.map { it[refreshTokenKey] }

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        context.dataStore.edit { prefs ->
            prefs[this.accessTokenKey] = accessToken
            prefs[this.refreshTokenKey] = refreshToken
        }
        TokenMemory.set(accessToken, refreshToken)
    }

    // Dipakai Authenticator (thread background OkHttp, bukan suspend function).
    fun saveTokensAsync(accessToken: String, refreshToken: String) {
        TokenMemory.set(accessToken, refreshToken)
        scope.launch { runCatching { saveTokens(accessToken, refreshToken) } }
    }

    suspend fun clearTokens() {
        context.dataStore.edit { prefs ->
            prefs.remove(accessTokenKey)
            prefs.remove(refreshTokenKey)
        }
        TokenMemory.clear()
    }

    fun clearTokensAsync() {
        TokenMemory.clear()
        scope.launch { runCatching { clearTokens() } }
    }

    // Muat token tersimpan ke memori saat aplikasi dibuka.
    suspend fun muatKeMemori(): Boolean {
        val access = accessToken.first()
        val refresh = refreshToken.first()
        if (access.isNullOrBlank() || refresh.isNullOrBlank()) {
            TokenMemory.clear()
            return false
        }
        TokenMemory.set(access, refresh)
        return true
    }

    companion object {
        @Volatile
        private var instance: TokenStore? = null

        fun get(context: Context): TokenStore =
            instance ?: synchronized(this) {
                instance ?: TokenStore(context.applicationContext).also { instance = it }
            }
    }
}
