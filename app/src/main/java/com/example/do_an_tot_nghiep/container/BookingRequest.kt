package com.example.do_an_tot_nghiep.container

data class BookingRequest(
    val fullName: String,
    val phone: String,
    val serviceId: Int?,
    val userId: Int,
    val userIdBook : Int,
    val scheduledDate: String, // Định dạng "yyyy-MM-dd"
    val timeSlot: String,
    val address: String,
    val reason: String
)

data class BookingResponse(
    val status: String,
    val data: AppointmentDTO? // Dùng lại DTO đã có
)