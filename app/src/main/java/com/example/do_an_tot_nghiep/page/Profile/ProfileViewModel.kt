package com.example.do_an_tot_nghiep.page.Profile

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.example.do_an_tot_nghiep.configuration.RetrofitClient
import com.example.do_an_tot_nghiep.container.ProfileCreateUserRequest
import com.example.do_an_tot_nghiep.model.*
import com.example.do_an_tot_nghiep.repository.ApiService
import com.example.do_an_tot_nghiep.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.cloudinary.android.callback.UploadCallback
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ProfileViewModel : ViewModel() {

    // 1. Quản lý trạng thái UI bằng StateFlow
    private val _profile = MutableStateFlow<Profile?>(null)
    val profile: StateFlow<Profile?> = _profile

    private val _medicalRecord = MutableStateFlow<MedicalRecord?>(null)


    val medicalRecordNewId: StateFlow<Int?> =
        _profile
            .map { profile ->
                profile
                    ?.medicalRecords
                    ?.maxByOrNull { record ->
                        parseIsoDate(record.visitDate)?.time ?: 0L
                    }
                    ?.id
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                null
            )

    val medicalRecord: StateFlow<MedicalRecord?> = _medicalRecord

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    private val _avatarUrl = MutableStateFlow<String?>(null)
    val avatarUrl: StateFlow<String?> = _avatarUrl

    private val _isSuccess = MutableStateFlow(false)
    val isSuccess: StateFlow<Boolean> = _isSuccess

    // 2. Khởi tạo Repository (giống PackAgeViewModel)
    private val repository = ProfileRepository(RetrofitClient.apiService)

    private fun parseIsoDate(dateString: String?): Date? {
        return try {
            if (dateString.isNullOrEmpty()) return null

            val format = SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                Locale.getDefault()
            )
            format.timeZone = TimeZone.getTimeZone("UTC")
            format.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }
    // Hàm load dữ liệu (có thể gọi từ init hoặc từ Fragment khi có ID)
    fun loadProfile(userId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val dto = repository.fetchProfile(userId)

                Log.d("ProfileViewModel", "Fetched DTO: $dto")
                if (dto != null) {
                    // 3. Mapping từ ProfileDTO sang Profile Model (giống logic map của PackAge)
                    _profile.value = Profile(
                        id = dto.id,
                        fullName = dto.fullName ?: "N/A",
                        phone = dto.phone ?: "",
                        email = dto.email,
                        hashPassword = null,
                        birthDate = dto.birthDate,
                        gender = dto.gender,
                        avatarUrl = dto.avatarUrl, // Sửa từ dto.avatar thành dto.avatarUrl
                        province = dto.province,
                        district = dto.district,
                        ward = dto.ward,
                        addressDetail = dto.addressDetail,
                        createdAt = dto.createdAt,
                        updatedAt = dto.updatedAt,
                        medicalRecords = dto.medicalRecords?.map { recordDto ->
                            MedicalRecord(
                                id = recordDto.id,
                                medicalRecordName = recordDto.medicalRecordName,
                                sid = recordDto.sid,
                                visitDate = recordDto.visitDate,
                                note = recordDto.note,
                                userId = recordDto.userId,
                                createdAt = recordDto.createdAt,
                                updatedAt = recordDto.updatedAt,
                                labResults = recordDto.labResults?.map { labDto ->
                                    LabResult(
                                        id = labDto.id,
                                        testName = labDto.testName,
                                        resultValue = labDto.resultValue,
                                        normalRange = labDto.normalRange,
                                        unit = labDto.unit,
                                        medicalRecordId = labDto.medicalRecordId,
                                        createdAt = labDto.createdAt,
                                        updatedAt = labDto.updatedAt
                                    )
                                } ?: emptyList(),
                                imagingResults = recordDto.imagingResults?.map { imgDto ->
                                    ImagingResult(
                                        id = imgDto.id,
                                        imageUrls = imgDto.imageUrls ?: emptyList(),
                                        resultText = imgDto.resultText,
                                        conclusionText = imgDto.conclusionText,
                                        medicalRecordId = imgDto.medicalRecordId,
                                        createdAt = imgDto.createdAt,
                                        updatedAt = imgDto.updatedAt
                                    )
                                } ?: emptyList()
                            )
                        } ?: emptyList()
                    )
                    Log.d("ProfileViewModel", "Load profile success: ${dto.fullName}")
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error mapping profile data", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadMedicalRecord(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val dto = repository.fetchDetailMedicalRecord(id)
                if (dto != null) {
                    _medicalRecord.value = MedicalRecord(
                        id = dto.id,
                        medicalRecordName = dto.medicalRecordName,
                        sid = dto.sid,
                        visitDate = dto.visitDate,
                        note = dto.note,
                        userId = dto.userId,
                        createdAt = dto.createdAt,
                        updatedAt = dto.updatedAt,
                        labResults = dto.labResults?.map { labDto ->
                            LabResult(
                                id = labDto.id,
                                testName = labDto.testName,
                                resultValue = labDto.resultValue,
                                normalRange = labDto.normalRange,
                                unit = labDto.unit,
                                medicalRecordId = labDto.medicalRecordId,
                                createdAt = labDto.createdAt,
                                updatedAt = labDto.updatedAt
                            )
                        } ?: emptyList(),
                        imagingResults = dto.imagingResults?.map { imgDto ->
                            ImagingResult(
                                id = imgDto.id,
                                imageUrls = imgDto.imageUrls ?: emptyList(),
                                resultText = imgDto.resultText,
                                conclusionText = imgDto.conclusionText,
                                medicalRecordId = imgDto.medicalRecordId,
                                createdAt = imgDto.createdAt,
                                updatedAt = imgDto.updatedAt
                            )
                        } ?: emptyList()
                    )
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error loading medical record", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun medicalRecordNewId(){

    }

    fun createProfileUser(request: ProfileCreateUserRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _isSuccess.value = false // Reset trạng thái trước khi gọi
            try {
                repository.createProfileUser(request)
                _isSuccess.value = true // Đánh dấu thành công
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error creating profile", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun uploadToCloudinary(imageUri: Uri) {
        _isLoading.value = true
        MediaManager.get().upload(imageUri)
            .unsigned("doantotnghiep") // Tạo "Upload preset" là Unsigned trên web Cloudinary
            .callback(object : UploadCallback {
                override fun onStart(requestId: String) {}
                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}

                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    val url = resultData["secure_url"] as String
                    _avatarUrl.value = url
                    _isLoading.value = false
//                    Log.d("CLOUDINARY", "Upload thành công: $url")
                }

                override fun onError(requestId: String, error: ErrorInfo) {
                    Log.e("CLOUDINARY", "Lỗi upload: ${error.description}")
                    _isLoading.value = false
                }
                override fun onReschedule(requestId: String, error: ErrorInfo) {}
            }).dispatch()
    }
}