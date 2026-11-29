package com.example.jejaksehat.data

import com.example.jejaksehat.BuildConfig
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface JejakSehatApi {
    @POST("auth/register") suspend fun register(@Body body: RegisterRequest): User
    @POST("auth/login") suspend fun login(@Body body: LoginRequest): LoginResponse
    @POST("auth/refresh") suspend fun refresh(@Body body: RefreshRequest): RefreshResponse
    @POST("auth/logout") suspend fun logout()
    @GET("auth/me") suspend fun me(): User

    @GET("anggota") suspend fun members(@Query("q") q: String = ""): List<Member>
    @POST("anggota") suspend fun createMember(@Body body: MemberRequest): Member
    @PUT("anggota/{id}") suspend fun updateMember(@Path("id") id: Int, @Body body: MemberRequest)
    @DELETE("anggota/{id}") suspend fun deleteMember(@Path("id") id: Int)

    @GET("riwayat") suspend fun records(
        @Query("anggota_id") anggotaId: Int? = null,
        @Query("kategori") kategori: String? = null,
        @Query("q") q: String = ""
    ): List<HealthRecord>
    @POST("riwayat") suspend fun createRecord(@Body body: RecordRequest): HealthRecord
    @PUT("riwayat/{id}") suspend fun updateRecord(@Path("id") id: Int, @Body body: RecordRequest)
    @DELETE("riwayat/{id}") suspend fun deleteRecord(@Path("id") id: Int)

    @GET("kunjungan") suspend fun visits(@Query("q") q: String = ""): List<Visit>
    @POST("kunjungan") suspend fun createVisit(@Body body: VisitRequest): Visit
    @PUT("kunjungan/{id}") suspend fun updateVisit(@Path("id") id: Int, @Body body: VisitRequest)
    @DELETE("kunjungan/{id}") suspend fun deleteVisit(@Path("id") id: Int)

    @GET("dokumen") suspend fun documents(@Query("q") q: String = ""): List<MedicalDocument>
    @POST("dokumen") suspend fun createDocument(@Body body: DocumentRequest): MedicalDocument
    @PUT("dokumen/{id}") suspend fun updateDocument(@Path("id") id: Int, @Body body: DocumentRequest)
    @DELETE("dokumen/{id}") suspend fun deleteDocument(@Path("id") id: Int)

    @GET("faskes") suspend fun facilities(@Query("q") q: String = ""): List<Facility>
    @POST("faskes") suspend fun createFacility(@Body body: FacilityRequest): Facility
    @PUT("faskes/{id}") suspend fun updateFacility(@Path("id") id: Int, @Body body: FacilityRequest)
    @DELETE("faskes/{id}") suspend fun deleteFacility(@Path("id") id: Int)
}

private fun responseCount(response: okhttp3.Response): Int {
    var count = 1
    var prior = response.priorResponse
    while (prior != null) { count++; prior = prior.priorResponse }
    return count
}

/**
 * Mencoba host aktif lalu host alternatif (127.0.0.1 / 10.0.2.2) agar APK tetap
 * terhubung walau `adb reverse` lupa dijalankan.
 */
private class HostFallbackInterceptor(baseUrl: String) : okhttp3.Interceptor {
    private val primaryHost: String = baseUrl.toHttpUrlOrNull()?.host ?: "127.0.0.1"
    private val alternates = listOf("10.0.2.2", "127.0.0.1", "localhost").filter { it != primaryHost }
    @Volatile private var activeHost: String = primaryHost

    override fun intercept(chain: okhttp3.Interceptor.Chain): okhttp3.Response {
        val request = chain.request()
        var lastError: java.io.IOException? = null
        for (host in (listOf(activeHost) + alternates).distinct()) {
            val url = request.url.newBuilder().host(host).build()
            try {
                val response = chain.proceed(request.newBuilder().url(url).build())
                activeHost = host
                return response
            } catch (e: java.io.IOException) {
                lastError = e
            }
        }
        throw lastError ?: java.io.IOException("Tidak dapat terhubung ke server")
    }
}

object ApiClient {
    private val BASE_URL: String = BuildConfig.API_BASE_URL
    private val hostFallback = HostFallbackInterceptor(BASE_URL)

    fun create(store: SessionStore): JejakSehatApi {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        val refreshClient = OkHttpClient.Builder()
            .addInterceptor(hostFallback)
            .addInterceptor(logging)
            .build()
        val refreshApi = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(refreshClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(JejakSehatApi::class.java)

        val client = OkHttpClient.Builder()
            .addInterceptor(hostFallback)
            // AuthInterceptor: menyisipkan Bearer token pada setiap request.
            .addInterceptor { chain ->
                val request = chain.request().newBuilder().apply {
                    store.accessTokenBlocking()?.let { header("Authorization", "Bearer $it") }
                }.build()
                chain.proceed(request)
            }
            // TokenAuthenticator: 401 -> refresh -> ulangi request.
            .authenticator { _, response ->
                if (responseCount(response) >= 2) return@authenticator null
                if (response.request.header("Authorization") == null) return@authenticator null
                val refresh = store.refreshTokenBlocking() ?: return@authenticator null
                try {
                    val token = runBlocking { refreshApi.refresh(RefreshRequest(refresh)).accessToken }
                    runBlocking { store.saveTokens(token, refresh) }
                    response.request.newBuilder().header("Authorization", "Bearer $token").build()
                } catch (_: Exception) {
                    store.clearBlocking()
                    store.sessionExpired.tryEmit(Unit)
                    null
                }
            }
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(JejakSehatApi::class.java)
    }
}
