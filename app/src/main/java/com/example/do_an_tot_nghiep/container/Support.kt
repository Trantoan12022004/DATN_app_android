package com.example.do_an_tot_nghiep.container

import com.example.do_an_tot_nghiep.model.MedicalRecord
import java.sql.Date

data class SupportReq(
    val userId: Int,
    val medicalRecordId: Int? = null,
    val type: String,
    val description: String? = null,
    val specialty: String? = null,
    val attachments: List<String>? = null,
    val scheduledDate: String? = null,
    val timeSlot: String? = null,
    val note: String? = null
)

data class SupportRes(
    val status: String,
)