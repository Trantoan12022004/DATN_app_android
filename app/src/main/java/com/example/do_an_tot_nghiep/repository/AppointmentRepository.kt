package com.example.do_an_tot_nghiep.repository

import com.example.do_an_tot_nghiep.container.AppointmentDTO
import com.example.do_an_tot_nghiep.container.AppointmentUpdateRequest
import com.example.do_an_tot_nghiep.container.AppointmentUpdateResponse
import com.example.do_an_tot_nghiep.container.BookingRequest

class AppointmentRepository(private val apiService: ApiService) {
    // Trả về danh sách (List) vì một user có nhiều lịch hẹn
    suspend fun fetchAppointments(userId: Int): List<AppointmentDTO>? {
        return try {
            val response = apiService.getAppointments(userId)
            if (response.status == "ok") response.data else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun createAppointment(request: BookingRequest) = apiService.createAppointment(request)


    suspend fun updateAppointment(id: Int, request: AppointmentUpdateRequest): AppointmentUpdateResponse? {
        return try {
            val response = apiService.updateAppointment(id, request)
            // Kiểm tra status từ backend (theo quy ước dự án là "ok")
            if (response.status == "ok") response else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}