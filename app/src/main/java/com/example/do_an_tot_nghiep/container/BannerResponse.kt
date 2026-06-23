package com.example.do_an_tot_nghiep.container

import com.google.gson.annotations.SerializedName

data class BannerResponse(
    @SerializedName("status") val status: String,
    @SerializedName("data") val data: List<BannerDTO>
)

data class BannerDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("imageUrl") val imageUrl: String,
    @SerializedName("targetUrl") val targetUrl: String,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String
)