package com.example.katalogperpus7.data.remote

import com.example.katalogperpus7.data.model.ApiResponse
import com.example.katalogperpus7.data.model.Buku
import com.example.katalogperpus7.data.model.LoginData
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface BukuApi {

    @FormUrlEncoded
    @POST("auth_login.php")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): Response<ApiResponse<LoginData>>

    @GET("buku_list.php")
    suspend fun getDaftarBuku(
        @Query("q") query: String? = null,
        @Query("status") status: String? = null
    ): ApiResponse<List<Buku>>

    @GET("buku_detail.php")
    suspend fun getDetailBuku(
        @Query("id") id: Long
    ): ApiResponse<Buku>

    @Multipart
    @POST("buku_tambah.php")
    suspend fun tambahBuku(
        @Part("judul_buku") judulBuku: RequestBody,
        @Part("tahun_terbit") tahunTerbit: RequestBody,
        @Part("jumlah_eksemplar") jumlahEksemplar: RequestBody,
        @Part fotoSampul: MultipartBody.Part? = null
    ): ApiResponse<Buku>

    @Multipart
    @POST("buku_ubah.php")
    suspend fun ubahBuku(
        @Part("id") id: RequestBody,
        @Part("judul_buku") judulBuku: RequestBody,
        @Part("tahun_terbit") tahunTerbit: RequestBody,
        @Part("jumlah_eksemplar") jumlahEksemplar: RequestBody,
        @Part fotoSampul: MultipartBody.Part? = null
    ): ApiResponse<Buku>

    @FormUrlEncoded
    @POST("buku_hapus.php")
    suspend fun hapusBuku(
        @Field("id") id: Long
    ): ApiResponse<Unit>
}
