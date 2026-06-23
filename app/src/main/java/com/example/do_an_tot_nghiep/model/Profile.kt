package com.example.do_an_tot_nghiep.model

import java.io.Serializable

data class Profile(
    val id: Int,
    val fullName: String,
    val phone: String,
    val email: String?,
    val hashPassword: String?,
    val birthDate: String?,
    val gender: String?,
    val avatarUrl: String?,
    val province: String?,
    val district: String?,
    val ward: String?,
    val addressDetail: String?,
    val createdAt: String?,
    val updatedAt: String?,
    val medicalRecords: List<MedicalRecord> = emptyList()
)

data class MedicalRecord(
    val id: Int,
    val medicalRecordName: String?,
    val sid: String?,
    val visitDate: String?,
    val note: String?,
    val userId: Int,
    val createdAt: String?,
    val updatedAt: String?,
    val labResults: List<LabResult> = emptyList(),
    val imagingResults: List<ImagingResult> = emptyList()
) : Serializable

data class LabResult(
    val id: Int,
    val testName: String?,
    val resultValue: String?,
    val normalRange: String?,
    val unit: String?,
    val medicalRecordId: Int,
    val createdAt: String?,
    val updatedAt: String?
) : Serializable

data class ImagingResult(
    val id: Int,
    val imageUrls: List<String> = emptyList(),
    val resultText: String?,
    val conclusionText: String?,
    val medicalRecordId: Int,
    val createdAt: String?,
    val updatedAt: String?
) : Serializable