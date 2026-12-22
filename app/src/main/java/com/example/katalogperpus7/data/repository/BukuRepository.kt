package com.example.katalogperpus7.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import com.example.katalogperpus7.data.model.ApiResponse
import com.example.katalogperpus7.data.model.Buku
import com.example.katalogperpus7.data.model.LoginData
import com.example.katalogperpus7.data.remote.ApiClient
import com.example.katalogperpus7.data.remote.BukuApi
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

class BukuRepository(
    private val api: BukuApi = ApiClient.bukuApi
) {

    suspend fun getDaftarBuku(query: String? = null, status: String? = null): Result<List<Buku>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getDaftarBuku(query, status)
            if (response.status && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.pesan ?: "Gagal memuat daftar buku"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.toUserMessage()))
        }
    }

    suspend fun getDetailBuku(id: Long): Result<Buku> = withContext(Dispatchers.IO) {
        try {
            val response = api.getDetailBuku(id)
            if (response.status && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.pesan ?: "Buku tidak ditemukan"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.toUserMessage()))
        }
    }

    suspend fun tambahBuku(
        context: Context,
        judul: String,
        tahun: Int,
        stok: Int,
        imageFile: File?
    ): Result<Buku> = withContext(Dispatchers.IO) {
        try {
            val judulPart = judul.toRequestBody("text/plain".toMediaTypeOrNull())
            val tahunPart = tahun.toString().toRequestBody("text/plain".toMediaTypeOrNull())
            val stokPart = stok.toString().toRequestBody("text/plain".toMediaTypeOrNull())

            var fotoPart: MultipartBody.Part? = null
            if (imageFile != null && imageFile.exists()) {
                val compressedFile = compressAndRotateImage(context, imageFile)
                val requestFile = compressedFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
                fotoPart = MultipartBody.Part.createFormData("foto_sampul", compressedFile.name, requestFile)
            }

            val response = api.tambahBuku(judulPart, tahunPart, stokPart, fotoPart)
            if (response.status && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.pesan ?: "Gagal menambah buku"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.toUserMessage()))
        }
    }

    suspend fun ubahBuku(
        context: Context,
        id: Long,
        judul: String,
        tahun: Int,
        stok: Int,
        imageFile: File?
    ): Result<Buku> = withContext(Dispatchers.IO) {
        try {
            val idPart = id.toString().toRequestBody("text/plain".toMediaTypeOrNull())
            val judulPart = judul.toRequestBody("text/plain".toMediaTypeOrNull())
            val tahunPart = tahun.toString().toRequestBody("text/plain".toMediaTypeOrNull())
            val stokPart = stok.toString().toRequestBody("text/plain".toMediaTypeOrNull())

            var fotoPart: MultipartBody.Part? = null
            if (imageFile != null && imageFile.exists()) {
                val compressedFile = compressAndRotateImage(context, imageFile)
                val requestFile = compressedFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
                fotoPart = MultipartBody.Part.createFormData("foto_sampul", compressedFile.name, requestFile)
            }

            val response = api.ubahBuku(idPart, judulPart, tahunPart, stokPart, fotoPart)
            if (response.status && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.pesan ?: "Gagal memperbarui buku"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.toUserMessage()))
        }
    }

    suspend fun hapusBuku(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = api.hapusBuku(id)
            if (response.status) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.pesan ?: "Gagal menghapus buku"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.toUserMessage()))
        }
    }

    suspend fun login(username: String, password: String): Result<LoginData> = withContext(Dispatchers.IO) {
        try {
            val response = api.login(username, password)
            val body = response.body() ?: parseErrorBody(response.errorBody()?.string())
            val data = body?.data
            if (response.isSuccessful && body?.status == true && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(body?.pesan ?: "Login gagal (HTTP ${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.toUserMessage()))
        }
    }

    private fun parseErrorBody(raw: String?): ApiResponse<LoginData>? = try {
        Gson().fromJson(raw, object : TypeToken<ApiResponse<LoginData>>() {}.type)
    } catch (ignored: Exception) {
        null
    }

    private fun compressAndRotateImage(context: Context, file: File): File {
        val maxDimension = 1024
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, options)

        var sampleSize = 1
        while (options.outWidth / sampleSize > maxDimension || options.outHeight / sampleSize > maxDimension) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        var bitmap = BitmapFactory.decodeFile(file.absolutePath, decodeOptions) ?: return file

        try {
            val exif = ExifInterface(file.absolutePath)
            val orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED)
            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            }
            if (!matrix.isIdentity) {
                bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            }
        } catch (ignored: Exception) {}

        val outFile = File(context.cacheDir, "compressed_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
        }
        return outFile
    }
}
