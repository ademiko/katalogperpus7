package com.example.katalogperpus7.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("data")
    val data: T? = null,

    @SerializedName("pesan")
    val pesan: String? = null
)
