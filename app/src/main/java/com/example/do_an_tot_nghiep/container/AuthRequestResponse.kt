package com.example.do_an_tot_nghiep.container

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("phone") val phone: String,
    @SerializedName("hashPassword") val hashPassword: String
)

data class LoginResponse(
    @SerializedName("status") val status: String,
    @SerializedName("data1") val data1: ProfileDTO
)

data class DeviceTokenRequest(
    @SerializedName("userId") val userId: Int,
    @SerializedName("token") val token: String,
    @SerializedName("platform") val platform: String = "ANDROID"
)
