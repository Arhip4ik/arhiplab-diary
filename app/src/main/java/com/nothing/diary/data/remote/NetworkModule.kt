package com.nothing.diary.data.remote

import com.nothing.diary.BuildConfig
import com.nothing.diary.data.local.AppLogger
import com.nothing.diary.data.local.SessionManager
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {

    private const val FALLBACK_BASE_URL = "https://authedu.mosreg.ru/"

    fun createOkHttpClient(sessionManager: SessionManager): OkHttpClient {
        val logging = HttpLoggingInterceptor { message ->
            if (message.startsWith("-->") || message.startsWith("<--")) {
                AppLogger.log("HTTP", message.take(180), isError = message.contains(" 40") || message.contains(" 50") || message.contains("FAILED"))
            }
        }.apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        return OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    fun createDiaryApi(sessionManager: SessionManager): DiaryApi {
        val rawUrl = sessionManager.getPortalUrl()
        val parsed = rawUrl.toHttpUrlOrNull()
        val baseUrl = if (parsed != null && parsed.isHttps) {
            "https://${parsed.host}" +
                (if (parsed.port != 443) ":${parsed.port}" else "") + "/"
        } else {
            FALLBACK_BASE_URL
        }

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(createOkHttpClient(sessionManager))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DiaryApi::class.java)
    }
}
