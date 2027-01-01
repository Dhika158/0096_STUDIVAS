package com.example.studivasapp.core.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.*
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

// Emulator: 10.0.2.2. HP fisik: ganti dengan IP laptop.
const val BASE_URL = "http://127.0.0.1:3000/api/"

interface Api {
    @GET suspend fun get(@Url path: String, @Query("q") q: String? = null): JsonElement
    @POST suspend fun post(@Url path: String, @Body body: JsonObject): JsonElement
    @PUT suspend fun put(@Url path: String, @Body body: JsonObject): JsonElement
    @DELETE suspend fun delete(@Url path: String): JsonElement
}

fun JsonObject.str(key: String): String? = get(key)?.takeUnless { it.isJsonNull }?.asString
fun json(vararg pairs: Pair<String, String>) = JsonObject().apply { pairs.forEach { addProperty(it.first, it.second) } }

fun errorText(e: Throwable): String = if (e is HttpException) {
    runCatching { JsonParser.parseString(e.response()!!.errorBody()!!.string()).asJsonObject.str("message") }
        .getOrNull() ?: "Gagal (${e.code()})"
} else "Tidak dapat terhubung ke server"

object Repo {
    private lateinit var prefs: SharedPreferences
    val loggedIn = MutableStateFlow(false)

    fun init(context: Context) {
        val key = MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
        prefs = EncryptedSharedPreferences.create(context, "session", key,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM)
        loggedIn.value = prefs.contains("refresh")
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val b = chain.request().newBuilder()
            prefs.getString("access", null)?.let { b.header("Authorization", "Bearer $it") }
            chain.proceed(b.build())
        }
        .authenticator { _, response -> refresh(response) }
        .build()

    private fun refresh(response: Response): Request? {
        if (response.priorResponse != null || "/auth/" in response.request.url.encodedPath) return null
        val body = json("refresh_token" to (prefs.getString("refresh", null) ?: return null))
            .toString().toRequestBody("application/json".toMediaType())
        return runCatching {
            OkHttpClient().newCall(Request.Builder().url(BASE_URL + "auth/refresh").post(body).build()).execute().use {
                if (it.code == 401) { clear(); return null }
                val token = JsonParser.parseString(it.body!!.string()).asJsonObject.str("access_token")!!
                prefs.edit().putString("access", token).apply()
                response.request.newBuilder().header("Authorization", "Bearer $token").build()
            }
        }.getOrNull()
    }

    val api: Api = Retrofit.Builder().baseUrl(BASE_URL).client(client)
        .addConverterFactory(GsonConverterFactory.create(GsonBuilder().serializeNulls().create()))
        .build().create(Api::class.java)

    suspend fun login(email: String, password: String) {
        val r = api.post("auth/login", json("email" to email, "password" to password)).asJsonObject
        prefs.edit().putString("access", r.str("access_token")).putString("refresh", r.str("refresh_token")).apply()
        loggedIn.value = true
    }

    suspend fun logout() {
        prefs.getString("refresh", null)?.let { runCatching { api.post("auth/logout", json("refresh_token" to it)) } }
        clear()
    }

    private fun clear() { prefs.edit().clear().apply(); loggedIn.value = false }
}
