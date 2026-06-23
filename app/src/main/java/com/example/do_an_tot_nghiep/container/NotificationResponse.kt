// File: NotificationResponse.kt
package com.example.do_an_tot_nghiep.container

import com.google.gson.annotations.SerializedName

data class NotificationResponse(
    @SerializedName("status") val status: String,
    @SerializedName("data") val data: List<NotificationDTO>
)

data class SingleNotificationResponse(
    @SerializedName("status") val status: String,
    @SerializedName("data") val data: NotificationDTO
)

data class NotificationData(
    @SerializedName("status") val status: String? = null,
    @SerializedName("appointmentId") val appointmentId: Int? = null,
)

data class NotificationDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String? = null,
    @SerializedName("body") val body: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("data") val data: NotificationData? = null,
    @SerializedName("isRead") val isRead: Boolean = false,
    @SerializedName("createdAt") val createdAt: String? = null
)