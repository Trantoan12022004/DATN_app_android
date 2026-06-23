package com.example.do_an_tot_nghiep.repository

import android.util.Log
import com.example.do_an_tot_nghiep.container.FamilyDTO
import com.example.do_an_tot_nghiep.container.MedicalRecordDTO
import com.example.do_an_tot_nghiep.container.ProfileCreateUserRequest
import com.example.do_an_tot_nghiep.container.ProfileDTO
// Xóa import BannerDTO không sử dụng

class ProfileRepository(private val apiService: ApiService) {
    suspend fun fetchProfile(id: Int): ProfileDTO? { // Thêm tham số id vào đây
        return try {
            val response = apiService.getProfile(id) // Truyền id vào hàm gọi API
            if (response.status == "ok") response.data else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    suspend fun fetchFamilyMembers(id: Int): List<FamilyDTO>? {
        return try {
            val response = apiService.getFamilyMembers(id)
            if (response.status == "ok") response.data else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    suspend fun fetchDetailMedicalRecord(id: Int): MedicalRecordDTO? {
        return try {
            val response = apiService.getMedicalRecord(id)
            if (response.status == "ok") response.data else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun createProfileUser(request: ProfileCreateUserRequest): ProfileDTO? {
        return try {
            val response = apiService.createProfileUser(request)
            Log.d("API_DEBUG", "Response: $response")
            if (response.status == "ok") response.data else null
        } catch (e: Exception) {
            Log.e("API_DEBUG", "Error creating profile: ${e.message}", e)
            null
        }
    }
}