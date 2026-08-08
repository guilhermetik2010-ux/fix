package com.example.util

import com.example.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SupabaseClient {

    val supabaseUrl: String = try {
        BuildConfig.SUPABASE_URL.ifEmpty { "https://nehdbtfjbhdntgugswlg.supabase.co" }
    } catch (e: Exception) {
        "https://nehdbtfjbhdntgugswlg.supabase.co"
    }

    val publishableKey: String = try {
        BuildConfig.SUPABASE_PUBLISHABLE_KEY.ifEmpty { "sb_publishable_Ltc-9qUxDrmuaSwnz6QM-A__ZeLI0F-" }
    } catch (e: Exception) {
        "sb_publishable_Ltc-9qUxDrmuaSwnz6QM-A__ZeLI0F-"
    }

    private val client = OkHttpClient.Builder().build()
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun getTable(tableName: String): String = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("$supabaseUrl/rest/v1/$tableName?select=*")
            .addHeader("apikey", publishableKey)
            .addHeader("Authorization", "Bearer $publishableKey")
            .get()
            .build()

        client.newCall(request).execute().use { response ->
            response.body?.string() ?: ""
        }
    }

    suspend fun postTable(tableName: String, jsonPayload: String): Boolean = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("$supabaseUrl/rest/v1/$tableName")
            .addHeader("apikey", publishableKey)
            .addHeader("Authorization", "Bearer $publishableKey")
            .addHeader("Content-Type", "application/json")
            .addHeader("Prefer", "return=minimal")
            .post(jsonPayload.toRequestBody(jsonMediaType))
            .build()

        client.newCall(request).execute().use { response ->
            response.isSuccessful
        }
    }
}
