package com.example.jejaksehat.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

private val Context.dataStore by preferencesDataStore("jejaksehat_session")

class SessionStore(private val context: Context) {
    private object K {
        val access = stringPreferencesKey("access_token")
        val refresh = stringPreferencesKey("refresh_token")
        val userId = intPreferencesKey("user_id")
        val userName = stringPreferencesKey("user_nama")
        val userEmail = stringPreferencesKey("user_email")
        val userRole = stringPreferencesKey("user_role")
        val userPhone = stringPreferencesKey("user_telepon")
        val rememberedEmail = stringPreferencesKey("remembered_email")
        val rememberedPassword = stringPreferencesKey("remembered_password")
    }

    suspend fun getRememberedEmail(): String = context.dataStore.data.first()[K.rememberedEmail].orEmpty()
    suspend fun getRememberedPassword(): String = context.dataStore.data.first()[K.rememberedPassword].orEmpty()
    suspend fun saveRememberedEmail(email: String) = context.dataStore.edit { it[K.rememberedEmail] = email }

    /** Menyimpan email + password agar form login terisi lagi setelah logout. */
    suspend fun saveRememberedCredentials(email: String, password: String) = context.dataStore.edit {
        it[K.rememberedEmail] = email
        it[K.rememberedPassword] = password
    }

    suspend fun clearRememberedCredentials() = context.dataStore.edit {
        it.remove(K.rememberedEmail)
        it.remove(K.rememberedPassword)
    }

    /** Dipancarkan ketika refresh token gagal; UI wajib kembali ke login. */
    val sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    suspend fun accessToken(): String? = context.dataStore.data.first()[K.access]
    suspend fun refreshToken(): String? = context.dataStore.data.first()[K.refresh]
    fun accessTokenBlocking(): String? = runBlocking { accessToken() }
    fun refreshTokenBlocking(): String? = runBlocking { refreshToken() }

    suspend fun saveTokens(access: String, refresh: String) = context.dataStore.edit {
        it[K.access] = access
        it[K.refresh] = refresh
    }

    suspend fun saveUser(user: User) = context.dataStore.edit {
        it[K.userId] = user.id
        it[K.userName] = user.nama
        it[K.userEmail] = user.email
        it[K.userRole] = user.role
        if (user.telepon != null) it[K.userPhone] = user.telepon
    }

    suspend fun cachedUser(): User? {
        val p = context.dataStore.data.first()
        val id = p[K.userId] ?: return null
        return User(
            id = id,
            nama = p[K.userName].orEmpty(),
            email = p[K.userEmail].orEmpty(),
            role = p[K.userRole].orEmpty(),
            telepon = p[K.userPhone]
        )
    }

    /**
     * Hanya menghapus data sesi (token & profil). Kredensial "Ingat saya" sengaja
     * tidak ikut dihapus agar setelah logout pengguna tetap bisa masuk kembali.
     */
    suspend fun clear() = context.dataStore.edit {
        it.remove(K.access)
        it.remove(K.refresh)
        it.remove(K.userId)
        it.remove(K.userName)
        it.remove(K.userEmail)
        it.remove(K.userRole)
        it.remove(K.userPhone)
    }
    fun clearBlocking() = runBlocking { clear() }
}
