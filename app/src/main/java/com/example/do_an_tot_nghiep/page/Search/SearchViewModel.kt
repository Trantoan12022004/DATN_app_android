package com.example.do_an_tot_nghiep.page.Search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.do_an_tot_nghiep.configuration.RetrofitClient
import com.example.do_an_tot_nghiep.container.ServiceDTO
import com.example.do_an_tot_nghiep.repository.HomeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SearchViewModel : ViewModel() {
    private val repository = HomeRepository(RetrofitClient.apiService)

    private val _services = MutableStateFlow<List<ServiceDTO>>(emptyList())
    val services: StateFlow<List<ServiceDTO>> = _services

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        fetchPopularServices()
    }

    fun fetchPopularServices() {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.fetchServices(tag = "MOST_BOOKED")
            _services.value = result
            _isLoading.value = false
        }
    }

    fun searchServices(query: String) {
        if (query.isEmpty()) {
            fetchPopularServices()
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.fetchSearchService(query)
            _services.value = result
            _isLoading.value = false
        }
    }
}