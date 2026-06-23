package com.example.do_an_tot_nghiep.container

import com.google.gson.annotations.SerializedName

data class FamilyResponse(
    @SerializedName("status") val status: String,
    @SerializedName("data") val data: List<FamilyDTO>
)

//"addressDetail": "12 Tran Thai Tong",
//"province": "TP. Ho Chi Minh",
//"district": "Binh Thanh",
//"ward": "Phuong 25",

data class FamilyDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("fullName") val fullName: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("gender") val gender: String,
    @SerializedName("birthDate") val birthDate: String?,
    @SerializedName("avatarUrl") val avatarUrl: String?,
    @SerializedName("addressDetail") val addressDetail: String?,
    @SerializedName("province") val province: String?,
    @SerializedName("district") val district: String?,
    @SerializedName("ward") val ward: String?,
    @SerializedName("relationType") val relationType: String?,
    @SerializedName("relationLabel") val relationLabel: String?
)
