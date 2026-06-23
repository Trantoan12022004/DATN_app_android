package com.example.do_an_tot_nghiep.page.Auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.do_an_tot_nghiep.configuration.RetrofitClient
import com.example.do_an_tot_nghiep.container.sendOTPReq
import com.example.do_an_tot_nghiep.container.setPasswordReq
import com.example.do_an_tot_nghiep.container.updateProfileReq
import com.example.do_an_tot_nghiep.container.verifyOTPReq
import com.example.do_an_tot_nghiep.repository.AppointmentRepository
import com.example.do_an_tot_nghiep.repository.AuthRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {

    private val repository = AuthRepository(RetrofitClient.apiService)
    // Lưu số điện thoại
    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber = _phoneNumber.asStateFlow()

    private val _purpose = MutableStateFlow("")
    val purpose = _purpose.asStateFlow()

    // Lưu OTP (giả lập hoặc thực tế)
    private val _otpCode = MutableStateFlow("")

    // Lưu mật khẩu
    private val _password = MutableStateFlow("")

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    // trạng thái để theo dõi việc gửi OTP thành công
    private val _isOtpSend = MutableStateFlow(false)
    val isOtpSend = _isOtpSend.asStateFlow()

    // trạng thái để theo dõi việc xác thực OTP thành công
    private val _isOtpVerified = MutableStateFlow(false)
    val isOtpVerified = _isOtpVerified.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    private val _timerSeconds = MutableStateFlow(0)
    val timerSeconds = _timerSeconds.asStateFlow()

    private val _canResend = MutableStateFlow(false)
    val canResend = _canResend.asStateFlow()

    private var timerJob: Job? = null

    private val _verifyToken = MutableStateFlow("")
    private val _isPasswordSet = MutableStateFlow(false)
    val isPasswordSet = _isPasswordSet.asStateFlow()

    private val _jwtToken = MutableStateFlow("")
    private val _isProfileUpdated = MutableStateFlow(false)
    val isProfileUpdated = _isProfileUpdated.asStateFlow()

// HÀM DÙNG CHUNG
    fun clearMessage() {
        _message.value = null
    }

    fun resetOtpStatus() {
        _isOtpSend.value = false
    }

    fun startCountdown(seconds: Int = 180) { // 3 phút = 180s
        timerJob?.cancel() // Hủy bộ đếm cũ nếu đang chạy
        _timerSeconds.value = seconds
        _canResend.value = false
        timerJob = viewModelScope.launch {
            while (_timerSeconds.value > 0) {
                delay(1000)
                _timerSeconds.value -= 1
            }
            _canResend.value = true
        }
    }

//    SEND OTP

    fun sendOTP(req: sendOTPReq) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.sendOTP(req)
                Log.d("sendOTP", "Response: $response")
                _message.value = response.message
                if (response.status == "ok") {
                    _isOtpSend.value = true
                    startCountdown()
                }
            } catch (e: Exception) {
                _message.value = "Lỗi kết nối: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
// VERIFY OTP
    fun verifyOTP(otp: String, purpose: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val req = verifyOTPReq(_phoneNumber.value, otp , purpose)
                val response = repository.verifyOTP(req)
                _message.value = response.message
                if (response.status == "ok") {
                    _isOtpVerified.value = true
                    _verifyToken.value = response.data?.verifyToken ?: ""
                }
            } catch (e: Exception) {
                _message.value = "Lỗi xác thực: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }


//    SET PASSWORD

    fun setPasswordApi(pass: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val req = setPasswordReq(_phoneNumber.value, _verifyToken.value, pass)
                val response = if (_purpose.value == "FORGOT_PASSWORD") {
                    repository.forgotPassword(req)
                } else {
                    repository.setPassword(req)
                }
                _message.value = response.message
                if (response.status == "ok") {
                    _jwtToken.value = response.data?.token ?: "" // LƯU TOKEN Ở ĐÂY
                    _isPasswordSet.value = true
                }
            } catch (e: Exception) {
                _message.value = "Lỗi thiết lập mật khẩu: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Hàm gọi API update profile
    fun updateProfile(fullName: String, gender: String, birthDate: String, province: String, refCode: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val req = updateProfileReq(fullName, gender, birthDate, province, refCode)
                val response = repository.registerProfile(_jwtToken.value, req)
                Log.d("sendOTP", "Response: $response")
                if (response.status == "ok") {
                    _isProfileUpdated.value = true
                }
                _message.value = response.message
            } catch (e: Exception) { _message.value = "Lỗi: ${e.message}" }
            finally { _isLoading.value = false }
        }
    }


    fun setPhoneNumber(phone: String) {
        _phoneNumber.value = phone
    }
//    purpose

    fun setPurpose(purpose: String){
        _purpose.value = purpose
    }
    fun setOtpCode(otp: String) {
        _otpCode.value = otp
    }

    fun setPassword(pass: String) {
        _password.value = pass
    }

    // Các logic gọi API đăng ký, gửi OTP sẽ thực hiện tại đây
}