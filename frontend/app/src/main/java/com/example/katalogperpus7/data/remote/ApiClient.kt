package com.example.katalogperpus7.data.remote

import com.example.katalogperpus7.data.session.SessionManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    // 10.0.2.2 mewakili localhost PC dari dalam emulator Android.
    // Jika diuji di HP fisik, ganti dengan IP lokal Wi-Fi PC Anda (misal: "http://192.168.1.10/katalogperpus/api/")
    var BASE_URL = "http://192.168.14.125/katalogperpus/api/"
    const val APP_TOKEN = "token-rahasia-aplikasi"

    private val authInterceptor = Interceptor { chain ->
        val builder = chain.request().newBuilder()
            .addHeader("X-App-Token", APP_TOKEN)

        // Admin mengirim token sesi; pengunjung tidak mengirim apa pun.
        val adminToken = SessionManager.adminToken
        if (adminToken != null) {
            builder.addHeader("X-Admin-Token", adminToken)
        }

        val response = chain.proceed(builder.build())

        // Server menolak token admin (kedaluwarsa/tidak valid): hapus sesi agar aplikasi kembali ke mode pengunjung.
        if (response.code == 401 && adminToken != null) {
            SessionManager.logout()
        }
        response
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.HEADERS
        redactHeader("X-App-Token")
        redactHeader("X-Admin-Token")
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    val bukuApi: BukuApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BukuApi::class.java)
    }
}
