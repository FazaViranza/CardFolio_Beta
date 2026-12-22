package com.example.cardfolio_beta.data.remote

import com.example.cardfolio_beta.BuildConfig
import com.google.gson.Gson
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    val BASE_URL: String = BuildConfig.CARDFOLIO_API_BASE_URL

    fun create(tokenStore: TokenStore): CardfolioApi {
        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val token = tokenStore.accessToken()?.takeUnless { original.url.encodedPath.substringAfterLast("/") in setOf("login", "register", "refresh", "logout") }
            val request = if (!token.isNullOrBlank()) {
                original.newBuilder().header("Authorization", "Bearer $token").build()
            } else original
            chain.proceed(request)
        }

        val refreshClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

        val refreshAuthenticator = okhttp3.Authenticator { _, response ->
            if (response.priorResponse != null || response.request.header("Authorization") == null ||
                response.request.url.encodedPath.substringAfterLast("/") in setOf("login", "register", "refresh", "logout")
            ) return@Authenticator null
            synchronized(ApiClient) {
                val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ")
                val currentToken = tokenStore.accessToken()

                if (!currentToken.isNullOrBlank() && currentToken != failedToken) {
                    response.request.newBuilder()
                        .header("Authorization", "Bearer $currentToken")
                        .build()
                } else {
                    val refreshToken = tokenStore.refreshToken()
                    if (refreshToken.isNullOrBlank()) {
                        tokenStore.clear()
                        null
                    } else {
                        runCatching {
                            val body = Gson().toJson(RefreshRequest(refreshToken))
                                .toRequestBody("application/json; charset=utf-8".toMediaType())
                            val request = Request.Builder()
                                .url("${BASE_URL}api/auth/refresh")
                                .post(body)
                                .build()
                            refreshClient.newCall(request).execute().use { refreshResponse ->
                                if (!refreshResponse.isSuccessful) {
                                    if (refreshResponse.code == 401) tokenStore.clear()
                                    null
                                } else {
                                    val payload = Gson().fromJson(
                                        refreshResponse.body?.string(),
                                        AuthResponse::class.java
                                    )
                                    tokenStore.save(payload.accessToken, payload.refreshToken)
                                    response.request.newBuilder()
                                        .header("Authorization", "Bearer ${payload.accessToken}")
                                        .build()
                                }
                            }
                        }.getOrElse {
                            null
                        }
                    }
                }
            }
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
            redactHeader("Authorization")
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .authenticator(refreshAuthenticator)
            .addInterceptor(logging)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CardfolioApi::class.java)
    }
}
