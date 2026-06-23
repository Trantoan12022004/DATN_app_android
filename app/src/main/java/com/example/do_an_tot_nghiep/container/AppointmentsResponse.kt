package com.example.do_an_tot_nghiep.container

import com.google.gson.annotations.SerializedName

/**
 * Lớp phản hồi từ API khi lấy danh sách lịch hẹn.
 * Khớp với cấu trúc model Appointment từ backend Prisma.
 */
data class AppointmentsResponse(
    @SerializedName("status") val status: String,
    @SerializedName("data") val data: List<AppointmentDTO>
)

/**
 * Data Transfer Object (DTO) đại diện cho một bản ghi Appointment.
 */
data class AppointmentDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("userId") val userId: Int?,
    @SerializedName("serviceId") val serviceId: Int?,
    @SerializedName("fullName") val fullName: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("address") val address: String?,
    @SerializedName("reason") val reason: String?,

    // Prisma DateTime sẽ được trả về dưới dạng String (ISO 8601)
    @SerializedName("scheduledDate") val scheduledDate: String,

    // Ví dụ: "09:00 - 09:30 CA SANG"
    @SerializedName("timeSlot") val timeSlot: String,

    // Các giá trị của AppointmentStatus Enum (PENDING, CONFIRMED, v.v.)
    @SerializedName("status") val status: String,

    @SerializedName("cancelReason") val cancelReason: String?,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String,
    @SerializedName("ownerRelationLabel") val ownerRelationLabel: String,
    @SerializedName("ownerRelation") val ownerRelation: String,
    @SerializedName("medicalRecord") val medicalRecord: MedicalRecordDTO? = null,
    @SerializedName("doctor") val doctor: ProfileDTO? = null,
    @SerializedName("queuePosition") val queuePosition: Int? = null,
    @SerializedName("queueStatus") val queueStatus: String? = null,
    @SerializedName("currentExaminingOrder") val currentExaminingOrder: Int? = null,

)


data class AppointmentUpdateRequest(
    @SerializedName("status") val status: String? = null,
    @SerializedName("scheduledDate") val scheduledDate:String? = null,
    @SerializedName("timeSlot") val timeSlot: String? = null,
    @SerializedName("reason") val reason: String? = null,
    @SerializedName("address") val address: String? = null,
    @SerializedName("cancelReason") val cancelReason: String? = null,
)

data class AppointmentUpdateResponse(
    @SerializedName("status") val status: String,
    @SerializedName("data") val data: AppointmentDTO? = null
)
