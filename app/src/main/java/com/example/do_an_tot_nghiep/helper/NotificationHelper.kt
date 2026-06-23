package com.example.do_an_tot_nghiep.helper

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.TaskStackBuilder
import androidx.core.content.ContextCompat
import com.example.do_an_tot_nghiep.MainActivity
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.page.Appointment.AppointmentDetailActivity
import java.net.HttpURLConnection
import java.net.URL

object NotificationHelper {
    private const val CHANNEL_ID = "umbrella_health_channel"

    fun showNotification(
        context: Context,
        title: String,
        message: String,
        appointmentId: String? = null,
        imageUrl: String? = null
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // 1. Tạo Channel (cho Android 8.0+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Lịch hẹn & Thông báo",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Kênh thông báo cho các lịch hẹn và cập nhật y tế"
                enableLights(true)
                lightColor = ContextCompat.getColor(context, R.color.main)
                enableVibration(true)
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // 2. Tạo Intent điều hướng
        val pendingIntent = if (!appointmentId.isNullOrEmpty()) {
            val detailIntent = Intent(context, AppointmentDetailActivity::class.java).apply {
                putExtra("APPOINTMENT_ID", appointmentId)
            }
            TaskStackBuilder.create(context).run {
                addNextIntentWithParentStack(detailIntent)
                getPendingIntent(
                    System.currentTimeMillis().toInt(),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            }
        } else {
            val mainIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra("NAVIGATE_TO", R.id.navigation_notifications)
            }
            PendingIntent.getActivity(
                context, 0, mainIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        // 3. Xây dựng thông báo chuyên nghiệp
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification) // Icon nhỏ trên thanh trạng thái
            .setColor(ContextCompat.getColor(context, R.color.main)) // Màu chủ đạo của app
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)

        // 4. Xử lý hiển thị ảnh lớn (BigPictureStyle) nếu có imageUrl
        if (!imageUrl.isNullOrEmpty()) {
            val bitmap = getBitmapFromUrl(imageUrl)
            if (bitmap != null) {
                builder.setLargeIcon(bitmap) // Icon lớn bên phải khi thu gọn
                builder.setStyle(
                    NotificationCompat.BigPictureStyle()
                        .bigPicture(bitmap)
                        .bigLargeIcon(null as Bitmap?) // Ẩn large icon khi mở rộng để thông báo gọn hơn
                )
            } else {
                builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
            }
        } else {
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(message))
        }

        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }

    // Hàm phụ tải ảnh từ URL
    private fun getBitmapFromUrl(imageUrl: String): Bitmap? {
        return try {
            val url = URL(imageUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.doInput = true
            connection.connect()
            val input = connection.inputStream
            BitmapFactory.decodeStream(input)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}