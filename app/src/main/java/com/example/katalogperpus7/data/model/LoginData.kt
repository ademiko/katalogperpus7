package com.example.katalogperpus7.data.model

import com.google.gson.annotations.SerializedName

data class LoginData(
    @SerializedName("token")
    val token: String,

    @SerializedName("role")
    val role: String,

    @SerializedName("expires_at")
    val expiresAt: Long
)
