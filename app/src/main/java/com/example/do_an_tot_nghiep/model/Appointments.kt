package com.example.do_an_tot_nghiep.model

import java.io.Serializable
import java.util.Date

data class Appointments(
    val id: String,
    val type: String,        // "Tại viện,Gói dịch vụ"
    val day: String,         // "13"
    val month: String,       // "Tháng 3"
    val year: String,        // "2026"
    val time: String,        // "07:30 - 08:00"
    val serviceName: String,  // "Khám tổng quát"
    val address: String,     // "Hoàn Mai, Hà Nội"
    val name: String,  // "Trần Văn Toàn"
    val phoneNumber: String, // "0363870102"
    val patientTag: String,  // "Tôi"
    val status: String,      // "Đã hủy"
    val medicalRecordId: Int? = null,
    val groupMonthYear: String, // "Tháng 3, 2026" - Dùng để nhóm tiêu đề danh sách
    val fullDate: Date? = null,
    val queueStatus: String? = null,
    val queuePosition: Int? = null,
    val doctorName: String? = null,
    val specialization: String? = null,
    val currentExaminingOrder: Int? = null
) : Serializable

data class DateModel(
    val dayOfWeek: String, // VD: T2, T3
    val dayOfMonth: String, // VD: 05, 06
    val fullDate: Date,     // Dùng để so sánh hoặc gửi API
    var isSelected: Boolean = false
)

data class TimeModel(
    val time: String,      // VD: "08:00"
    var isSelected: Boolean = false,
    var isAvailable: Boolean = true
)
