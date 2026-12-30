package com.example.jejaksehat.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Ok<T>(val value: T) : ApiResult<T>
    data class Err(val message: String, val code: Int? = null) : ApiResult<Nothing>
}

/**
 * Password yang ditempel dari chat sering membawa karakter baris baru di ujungnya.
 * Karakter itu tidak pernah bagian dari password, jadi dibuang sebelum dikirim.
 */
private fun String.noLineBreaks(): String = replace("\r", "").replace("\n", "")

class JejakSehatRepository(
    private val api: JejakSehatApi,
    private val store: SessionStore,
    val files: FileManager
) {
    suspend fun <T> safe(block: suspend () -> T): ApiResult<T> = withContext(Dispatchers.IO) {
        try {
            ApiResult.Ok(block())
        } catch (e: Exception) {
            ApiResult.Err(
                describe(e), (e as? HttpException)?.code())
        }
    }

    suspend fun login(email: String, password: String): ApiResult<User> =
        when (val r = safe { api.login(LoginRequest(email.trim(), password.noLineBreaks())) }) {
            is ApiResult.Ok -> {
                store.saveTokens(r.value.accessToken, r.value.refreshToken)
                store.saveUser(r.value.user)
                ApiResult.Ok(r.value.user)
            }
            is ApiResult.Err -> r
        }

    suspend fun register(nama: String, email: String, telepon: String, password: String): ApiResult<User> =
        safe { api.register(RegisterRequest(nama.trim(), email.trim().lowercase(), telepon.trim(), password.noLineBreaks())) }

    suspend fun me(): ApiResult<User> = when (val r = safe { api.me() }) {
        is ApiResult.Ok -> { store.saveUser(r.value); r }
        is ApiResult.Err -> r
    }

    suspend fun logout() {
        safe { api.logout() }
        store.clear()
    }

    suspend fun cachedUser(): User? = withContext(Dispatchers.IO) { store.cachedUser() }
    suspend fun hasToken(): Boolean = withContext(Dispatchers.IO) { store.accessToken() != null }

    suspend fun members() = safe { api.members() }
    suspend fun createMember(body: MemberRequest) = safe { api.createMember(body) }
    suspend fun updateMember(id: Int, body: MemberRequest) = safe { api.updateMember(id, body) }
    suspend fun deleteMember(id: Int) = safe { api.deleteMember(id) }

    suspend fun records() = safe { api.records() }
    suspend fun createRecord(body: RecordRequest) = safe { api.createRecord(body) }
    suspend fun updateRecord(id: Int, body: RecordRequest) = safe { api.updateRecord(id, body) }
    suspend fun deleteRecord(id: Int) = safe { api.deleteRecord(id) }

    suspend fun visits() = safe { api.visits() }
    suspend fun createVisit(body: VisitRequest) = safe { api.createVisit(body) }
    suspend fun updateVisit(id: Int, body: VisitRequest) = safe { api.updateVisit(id, body) }
    suspend fun deleteVisit(id: Int) = safe { api.deleteVisit(id) }

    suspend fun documents() = safe { api.documents() }
    suspend fun createDocument(body: DocumentRequest) = safe { api.createDocument(body) }
    suspend fun updateDocument(id: Int, body: DocumentRequest) = safe { api.updateDocument(id, body) }
    suspend fun deleteDocument(id: Int) = safe { api.deleteDocument(id) }

    suspend fun facilities() = safe { api.facilities() }
    suspend fun createFacility(body: FacilityRequest) = safe { api.createFacility(body) }
    suspend fun updateFacility(id: Int, body: FacilityRequest) = safe { api.updateFacility(id, body) }
    suspend fun deleteFacility(id: Int) = safe { api.deleteFacility(id) }

    private fun describe(e: Exception): String = when (e) {
        is HttpException -> {
            val server = runCatching {
                val raw = e.response()?.errorBody()?.string()
                org.json.JSONObject(raw.orEmpty()).optString("message")
            }.getOrNull().orEmpty().ifBlank { null }
            server ?: when (e.code()) {
                401 -> "Sesi tidak valid. Silakan masuk kembali."
                403 -> "Anda tidak memiliki akses ke data ini."
                404 -> "Data tidak ditemukan."
                409 -> "Data bertentangan dengan data lain."
                422 -> "Data yang dikirim tidak valid."
                else -> "Server menolak permintaan (${e.code()})."
            }
        }
        is java.net.ConnectException -> "Tidak bisa terhubung ke backend. Pastikan server berjalan."
        is java.net.SocketTimeoutException -> "Koneksi ke backend timeout. Coba lagi."
        is java.net.UnknownHostException -> "Alamat server tidak ditemukan."
        is IOException -> "Koneksi terputus. Periksa jaringan lalu coba lagi."
        else -> "Terjadi kesalahan: ${e.javaClass.simpleName}"
    }
}
