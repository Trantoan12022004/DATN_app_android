package com.example.do_an_tot_nghiep.container

import com.google.gson.annotations.SerializedName

data class ProfileResponse(
    @SerializedName("status") val status: String,
    @SerializedName("data") val data: ProfileDTO
)

data class ProfileDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("username") val username: String?,
    @SerializedName("fullName") val fullName: String?, // Đổi từ full_name -> fullName
    @SerializedName("phone") val phone: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("birthDate") val birthDate: String?, // Đổi từ birth_date -> birthDate
    @SerializedName("gender") val gender: String?,
    @SerializedName("avatarUrl") val avatarUrl: String?, // Đổi từ avatar -> avatarUrl
    @SerializedName("province") val province: String?,
    @SerializedName("district") val district: String?,
    @SerializedName("ward") val ward: String?,
    @SerializedName("addressDetail") val addressDetail: String?, // Đổi từ address_detail -> addressDetail
    @SerializedName("createdAt") val createdAt: String?,
    @SerializedName("updatedAt") val updatedAt: String?,
    @SerializedName("confirmedAppointments") val confirmedAppointments: Int?,
    @SerializedName(value= "specialization") val specialization: String,
    @SerializedName("medicalRecords") val medicalRecords: List<MedicalRecordDTO>? // Đổi từ medical_records -> medicalRecords
)

data class MedicalRecordDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("medicalRecordName") val medicalRecordName: String?,
    @SerializedName("sid") val sid: String?,
    @SerializedName("visitDate") val visitDate: String?,
    @SerializedName("note") val note: String?,
    @SerializedName("userId") val userId: Int,
    @SerializedName("createdAt") val createdAt: String?,
    @SerializedName("updatedAt") val updatedAt: String?,
    @SerializedName("labResults") val labResults: List<LabResultDTO>?,
    @SerializedName("imagingResults") val imagingResults: List<ImagingResultDTO>?
)

data class LabResultDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("testName") val testName: String?,
    @SerializedName("resultValue") val resultValue: String?,
    @SerializedName("normalRange") val normalRange: String?,
    @SerializedName("unit") val unit: String?,
    @SerializedName("medicalRecordId") val medicalRecordId: Int,
    @SerializedName("createdAt") val createdAt: String?,
    @SerializedName("updatedAt") val updatedAt: String?
)

data class ImagingResultDTO(
    @SerializedName("id") val id: Int,
    @SerializedName("imageUrls") val imageUrls: List<String>?,
    @SerializedName("resultText") val resultText: String?,
    @SerializedName("conclusionText") val conclusionText: String?,
    @SerializedName("medicalRecordId") val medicalRecordId: Int,
    @SerializedName("createdAt") val createdAt: String?,
    @SerializedName("updatedAt") val updatedAt: String?
)

data class MedicalRecordResponse(
    @SerializedName("status") val status: String,
    @SerializedName("data") val data: MedicalRecordDTO
)

data class ProfileCreateUserRequest(
    @SerializedName("fullName") val fullName: String?,
    @SerializedName("phone") val phone: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("hashPassword") val hashPassword: String?,
    @SerializedName("birthDate") val birthDate: String?,
    @SerializedName("gender") val gender: String?,
    @SerializedName("province") val province: String?,
    @SerializedName("district") val district: String?,
    @SerializedName("ward") val ward: String?,
    @SerializedName("addressDetail") val addressDetail: String?,
    @SerializedName("avatarUrl") val avatarUrl: String?,
    @SerializedName("relation") val relation: Relation
)
//data class ProfileUpdateRequest(
//    @SerializedName("fullName") val fullName: String,
//    @SerializedName("phone") val phone: String,
//    @SerializedName("email") val email: String?,
//    @SerializedName("birthDate") val birthDate: String?,
//    @SerializedName("gender") val gender: String?,
//    @SerializedName("province") val province: String?,
//    @SerializedName("district") val district: String?,
//    @SerializedName("ward") val ward: String?,
//    @SerializedName("addressDetail") val addressDetail: String?,
//    @SerializedName("avatarUrl") val avatarUrl: String?,
//    @SerializedName("relation") val relation: Relation
//)

data class Relation(
    @SerializedName("toUserId") val toUserId: Int,
    @SerializedName("type") val type: String,
    @SerializedName("note") val note: String?,
    @SerializedName("createReverse") val createReverse: Boolean
)
