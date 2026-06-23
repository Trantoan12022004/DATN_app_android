package com.example.do_an_tot_nghiep.helper

import java.text.SimpleDateFormat
import java.util.Locale

object Helper {

    fun formatGender(gender: String?): String {
        return when (gender) {
            "MALE" -> "Nam"
            "FEMALE" -> "Nữ"
            "OTHER" -> "Khác"
            "UNKNOWN", null, "" -> "Chưa cập nhật"
            else -> "Chưa cập nhật"
        }
    }

    fun formatStatus(status: String?): String {
        return when (status) {
            "PENDING" -> "Chờ xác nhận"
            "CONFIRMED" -> "Đã xác nhận"
            "IN_PROGRESS" -> "Đang khám"
            "COMPLETED", "Hoàn thành" -> "Hoàn thành"
            "CANCELLED" -> "Đã hủy"
            else -> status ?: "Không xác định"
        }
    }

    fun formatQueueStatus(status: String?): String {
        return when (status) {
            "PENDING" -> "Chờ vào phòng khám"
            "CONFIRMED" -> "Đã đến lượt"
            "IN_PROGRESS" -> "Đang thực hiện"
            "COMPLETED" -> "Hoàn thành"
            "CANCELLED" -> "Đã hủy"
            else -> status ?: "Không xác định"
        }
    }

    fun formatDob(dateString: String?): String {
        if (dateString.isNullOrBlank()) return "Chưa cập nhật"

        return try {
            val inputFormat = SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                Locale.getDefault()
            )

            val outputFormat = SimpleDateFormat(
                "dd-MM-yyyy",
                Locale.getDefault()
            )

            val date = inputFormat.parse(dateString)
            outputFormat.format(date!!)
        } catch (e: Exception) {
            "Chưa cập nhật"
        }
    }


    fun formatFullAddress(
        addressDetail: String?,
        ward: String?,
        district: String?,
        province: String?
    ): String {
        // Tạo một danh sách chứa các thành phần không bị trống
        val parts = listOfNotNull(
            addressDetail?.takeIf { it.isNotBlank() },
            ward?.takeIf { it.isNotBlank() },
            district?.takeIf { it.isNotBlank() },
            province?.takeIf { it.isNotBlank() }
        )

        // Ghép các phần lại với nhau bằng dấu phẩy và khoảng trắng
        return if (parts.isEmpty()) {
            "Chưa cập nhật địa chỉ"
        } else {
            parts.joinToString(", ")
        }
    }
}