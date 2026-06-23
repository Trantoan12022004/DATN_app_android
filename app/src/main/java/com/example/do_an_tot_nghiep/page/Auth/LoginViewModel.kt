package com.example.do_an_tot_nghiep.page.Auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.do_an_tot_nghiep.configuration.RetrofitClient
import com.example.do_an_tot_nghiep.container.LoginResponse
import com.example.do_an_tot_nghiep.model.Profile
import com.example.do_an_tot_nghiep.repository.AuthRepository
import com.example.do_an_tot_nghiep.repository.NotificationRepository
import com.example.do_an_tot_nghiep.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel(){
    private val repository = AuthRepository(RetrofitClient.apiService)

    private val notificationRepository = NotificationRepository(RetrofitClient.apiService)
    private val _loginRes = MutableStateFlow<LoginResponse?>(null)
    val loginRes: StateFlow<LoginResponse?> = _loginRes

    private val _isLoading = MutableStateFlow(false)
        val isLoading: StateFlow<Boolean> = _isLoading

    private val _errMessage = MutableStateFlow<String?>(null)
        val errMessage: StateFlow<String?> = _errMessage

    fun login(phone: String, pass: String) {
        viewModelScope.launch {
            _errMessage.value = null // Xóa thông báo lỗi cũ
            _isLoading.value = true
            try {
                val response = repository.login(phone, pass)
                Log.d("DEBUG_LOGIN", response.toString())
                if (response.status == "ok") {
                    _loginRes.value = response
                } else {
                    // Thường server trả về message lỗi cụ thể, nếu không thì dùng mặc định
                    _errMessage.value = "Số điện thoại hoặc mật khẩu không chính xác"
                }
            } catch (e: Exception) {
                _errMessage.value = "Lỗi kết nối: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearLoginResponse() {
        _loginRes.value = null
    }

    fun clearErrorMessage() {
        _errMessage.value = null
    }

    // Đăng ký FCM Token lên server
    fun registerFCMToken(userId: Int, token: String) {
        viewModelScope.launch {
            try {
                notificationRepository.registerFCMToken(userId, token)
                Log.d("FCM_DEBUG", "Token registered successfully for userId: $userId, token: $token")
            } catch (e: Exception) {
                Log.e("FCM", "Failed to register token: ${e.message}")
            }
        }
    }
}