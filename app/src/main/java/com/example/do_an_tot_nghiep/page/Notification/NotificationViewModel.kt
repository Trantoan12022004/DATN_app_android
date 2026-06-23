// File: app/src/main/java/com/example/do_an_tot_nghiep/page/Notification/NotificationViewModel.kt
package com.example.do_an_tot_nghiep.page.Notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.do_an_tot_nghiep.configuration.RetrofitClient
import com.example.do_an_tot_nghiep.container.NotificationDTO
import com.example.do_an_tot_nghiep.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NotificationViewModel : ViewModel() {
    private val repository = NotificationRepository(RetrofitClient.apiService)
    private val _notifications = MutableStateFlow<List<NotificationDTO>>(emptyList())
    val notifications = _notifications.asStateFlow()
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()
    fun fetchNotifications(userId: Int) {
        android.util.Log.d("NotificationVM", "Fetching notifications for userId: $userId")
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.getNotifications(userId)
                android.util.Log.d("NotificationVM", "Response status: ${response.status}, data size: ${response.data.size}")
                if (response.status == "ok") _notifications.value = response.data
            } catch (e: Exception) {
                android.util.Log.e("NotificationVM", "Error fetching notifications: ${e.message}")
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun markAsRead(id: Int) {
        viewModelScope.launch {
            try {
                repository.markAsRead(id)
                // Cập nhật lại UI tại chỗ
                _notifications.value = _notifications.value.map {
                    if (it.id == id) it.copy(isRead = true) else it
                }
            } catch (e: Exception) { e.printStackTrace() }
        }
    }
}