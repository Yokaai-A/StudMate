package com.example.studmate.data.remote

import com.example.studmate.BuildConfig
import com.example.studmate.data.prefs.SessionStore
import com.example.studmate.util.LocalNetworkAccess
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

val ApiJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    encodeDefaults = true
    coerceInputValues = true
}

/** Thrown for any failed API call; [message] is already user-facing Indonesian text. */
class ApiException(message: String, val status: Int = 0) : Exception(message)

object ApiClient {

    fun create(session: SessionStore, onUnauthorized: () -> Unit): StudMateApi {
        val auth = Interceptor { chain ->
            val token = runBlocking { session.tokenNow() }
            val request = chain.request().newBuilder().apply {
                if (token != null) header("Authorization", "Bearer $token")
            }.build()
            val response = chain.proceed(request)
            if (response.code == 401 && token != null && !request.url.encodedPath.contains("/mobile/auth/")) onUnauthorized()
            response
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(auth)
            .apply {
                if (BuildConfig.DEBUG) addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
            }
            .build()
        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(ApiJson.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(StudMateApi::class.java)
    }
}

/** Runs an API call and turns transport/HTTP failures into an [ApiException] with a readable message. */
suspend fun <T> apiCall(block: suspend () -> T): T = try {
    block()
} catch (e: HttpException) {
    val raw = e.response()?.errorBody()?.string()
    val parsed = raw?.let { runCatching { ApiJson.decodeFromString(ApiError.serializer(), it) }.getOrNull() }
    val message = when (val m = parsed?.message) {
        is JsonPrimitive -> m.content
        is JsonArray -> m.joinToString("\n") { (it as? JsonPrimitive)?.content ?: it.toString() }
        else -> null
    }
    throw ApiException(
        message ?: when (e.code()) {
            401 -> "Sesi berakhir, silakan masuk lagi."
            403 -> "Kamu tidak punya akses untuk tindakan ini."
            404 -> "Data tidak ditemukan."
            429 -> "Terlalu banyak percobaan. Coba lagi sebentar lagi."
            in 500..599 -> "Server sedang bermasalah. Coba lagi nanti."
            else -> "Permintaan gagal (${e.code()})."
        },
        e.code(),
    )
} catch (e: IOException) {
    if (LocalNetworkAccess.blocked) throw ApiException(
        "StudMate belum diizinkan mengakses jaringan lokal. Buka Setelan → Aplikasi → StudMate → Izin, " +
            "lalu izinkan \"Perangkat di sekitar / jaringan lokal\".",
    )
    throw ApiException("Tidak dapat terhubung ke server StudMate. Periksa koneksi internet kamu.")
}
