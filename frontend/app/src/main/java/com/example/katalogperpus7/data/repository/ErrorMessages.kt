package com.example.katalogperpus7.data.repository

import com.example.katalogperpus7.data.model.ApiResponse
import com.google.gson.Gson
import retrofit2.HttpException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Mengubah error jaringan/HTTP menjadi pesan yang bisa dibaca pengguna. */
internal fun Throwable.toUserMessage(): String = when (this) {
    is HttpException -> {
        val raw = try { response()?.errorBody()?.string() } catch (ignored: Exception) { null }
        val pesan = try { Gson().fromJson(raw, ApiResponse::class.java)?.pesan } catch (ignored: Exception) { null }
        pesan ?: "Server membalas kesalahan (HTTP ${code()})"
    }
    is UnknownHostException, is ConnectException, is SocketTimeoutException ->
        "Tidak dapat terhubung ke server. Periksa koneksi internet."
    else -> localizedMessage ?: "Terjadi kesalahan"
}
