package com.example.katalogperpus7.data.model

import com.google.gson.annotations.SerializedName

data class Buku(
    @SerializedName("id")
    val id: Long = 0,

    @SerializedName("judul_buku")
    val judulBuku: String,

    @SerializedName("tahun_terbit")
    val tahunTerbit: Int,

    @SerializedName("jumlah_eksemplar")
    val jumlahEksemplar: Int,

    @SerializedName("foto_sampul")
    val fotoSampul: String? = null,

    @SerializedName("dibuat_pada")
    val dibuatPada: String? = null
)
