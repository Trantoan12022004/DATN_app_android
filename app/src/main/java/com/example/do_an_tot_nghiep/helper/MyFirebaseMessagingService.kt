package com.example.do_an_tot_nghiep.helper

import android.util.Log
import com.example.do_an_tot_nghiep.configuration.RetrofitClient
import com.example.do_an_tot_nghiep.container.DeviceTokenRequest
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d("FCM", "Nhận thông báo từ: ${remoteMessage.from}")


        // Lấy dữ liệu từ payload
        val title = remoteMessage.data["title"] ?: remoteMessage.notification?.title ?: "Umbrella Health"
        val message = remoteMessage.data["body"] ?: remoteMessage.notification?.body ?: "Bạn có thông báo mới"
        val appointmentId = remoteMessage.data["appointmentId"]

        // Lấy link ảnh từ data payload hoặc notification object
        val imageUrl = remoteMessage.data["image"] ?: remoteMessage.notification?.imageUrl?.toString()

        Log.d("FCM", "Title: $title, Image: $imageUrl, message: $message")

        // Hiển thị thông báo
        NotificationHelper.showNotification(
            applicationContext,
            title,
            message,
            appointmentId,
            imageUrl
        )
    }

    override fun onNewToken(token: String) {
        Log.d("FCM", "Token mới: $token")
        val sessionManager = SessionManager(applicationContext)
        val userId = sessionManager.getUserId()
        if (userId != -1) {
            GlobalScope.launch {
                try {
                    val request = DeviceTokenRequest(userId = userId, token = token, platform = "ANDROID")
                    RetrofitClient.apiService.registerDeviceToken(request)
                    Log.d("FCM", "Token đã được gửi lên Server thành công")
                } catch (e: Exception) {
                    Log.e("FCM", "Gửi token thất bại: ${e.message}")
                }
            }
        }
    }
}