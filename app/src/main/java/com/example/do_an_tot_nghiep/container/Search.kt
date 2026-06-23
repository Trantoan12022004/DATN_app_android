package com.example.do_an_tot_nghiep.container

import com.google.gson.annotations.SerializedName


data class SearchRes(
    @SerializedName("status") val status: String,
    @SerializedName("data") val data: List<ServiceDTO>
)
