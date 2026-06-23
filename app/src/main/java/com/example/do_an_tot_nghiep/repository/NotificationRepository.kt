package com.example.do_an_tot_nghiep.repository

import com.example.do_an_tot_nghiep.container.DeviceTokenRequest
import com.example.do_an_tot_nghiep.container.NotificationResponse
import com.example.do_an_tot_nghiep.container.SingleNotificationResponse

class NotificationRepository(private val apiService: ApiService) {

    // Lấy danh sách thông báo
    suspend fun getNotifications(userId: Int): NotificationResponse {
        android.util.Log.d("NotificationRepo", "getNotifications for userId: $userId")
        return apiService.getNotifications(userId)
    }

    // Đánh dấu 1 thông báo đã đọc
    suspend fun markAsRead(id: Int): SingleNotificationResponse {
        return apiService.markAsRead(id)
    }

    // Đánh dấu tất cả là đã đọc
    suspend fun markAllAsRead(userId: Int): Any {
        return apiService.markAllAsRead(userId)
    }

    // Đăng ký FCM Token lên server (Khớp với yêu cầu 2.1 của Backend)
    suspend fun registerFCMToken(userId: Int, token: String): Any {
        // Tạo object từ data class đã định nghĩa
        val request = DeviceTokenRequest(
            userId = userId,
            token = token,
            platform = "ANDROID"
        )
        return apiService.registerDeviceToken(request)
    }
}