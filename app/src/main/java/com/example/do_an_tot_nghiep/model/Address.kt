package com.example.do_an_tot_nghiep.model

import com.google.gson.annotations.SerializedName

data class Province(
    @SerializedName("name") val name: String,
    @SerializedName("code") val code: Int,
    @SerializedName("districts") val districts: List<District>
)

data class District(
    @SerializedName("name") val name: String,
    @SerializedName("code") val code: Int,
    @SerializedName("wards") val wards: List<Ward>
)

data class Ward(
    @SerializedName("name") val name: String,
    @SerializedName("code") val code: Int
)

data class FullAddress(
    val province: String,
    val district: String,
    val ward: String
) {
    override fun toString(): String {
        return "$ward, $district, $province"
    }
}
