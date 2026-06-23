package com.example.do_an_tot_nghiep.container

import com.google.gson.annotations.SerializedName

data class ServiceResponse(
    @SerializedName("status") val status: String,
    @SerializedName("data") val data: List<ServiceDTO>
)
data class ServiceDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("serviceName") val serviceName: String,
    @SerializedName("currentPrice") val currentPrice: String,
    @SerializedName("oldPrice") val oldPrice: String?,
    @SerializedName("discount") val discount: String?,
    @SerializedName("imageUrl") val imageUrl: String,
    @SerializedName("tags") val tags: List<String>,
    @SerializedName("category") val category: String,
    @SerializedName("methods") val methods: List<String>,
    @SerializedName("gender") val gender: String,
    @SerializedName("ageRange") val ageRange: String,
    @SerializedName("description") val description: String,
    @SerializedName("items") val items: List<ServiceItemDTO>? // Cho phép null
)
data class ServiceItemDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("order") val order: Int
)

data class ServiceDetailResponse(
    @SerializedName("status") val status: String,
    @SerializedName("data") val data: ServiceDTO
)
