package com.example.do_an_tot_nghiep.page.Profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.do_an_tot_nghiep.configuration.RetrofitClient
import com.example.do_an_tot_nghiep.container.FamilyDTO
import com.example.do_an_tot_nghiep.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


class ChoosePeopleViewModel() : ViewModel() {
    private val repository = ProfileRepository(RetrofitClient.apiService)
    private val _familyMembers = MutableStateFlow<List<FamilyDTO>?>(null)
    val familyMembers: StateFlow<List<FamilyDTO>?> = _familyMembers

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    private val _selectedMember = MutableStateFlow<FamilyDTO?>(null)
    val selectedMember: StateFlow<FamilyDTO?> = _selectedMember

    fun getFamilyMembers(id: Int) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                // 2. Sử dụng ?: emptyList() để đảm bảo luôn có danh sách trả về
                val result = repository.fetchFamilyMembers(id)
                _familyMembers.value = result ?: emptyList()
                if (!result.isNullOrEmpty()) {
                    _selectedMember.value = result[0]
                }
            } catch (e: Exception) {
                _familyMembers.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun setSelectedMember(member: FamilyDTO) {
        _selectedMember.value = member
    }
}