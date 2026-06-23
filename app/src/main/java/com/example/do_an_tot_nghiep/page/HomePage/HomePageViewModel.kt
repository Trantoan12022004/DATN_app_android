package com.example.do_an_tot_nghiep.page.HomePage

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.configuration.RetrofitClient
import com.example.do_an_tot_nghiep.container.BannerDTO
import com.example.do_an_tot_nghiep.model.News
import com.example.do_an_tot_nghiep.model.Service
import com.example.do_an_tot_nghiep.model.ServiceDetail
import com.example.do_an_tot_nghiep.model.ServiceItem
import com.example.do_an_tot_nghiep.repository.AuthRepository
import com.example.do_an_tot_nghiep.repository.HomeRepository
import com.example.do_an_tot_nghiep.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomePageViewModel : ViewModel() {

    private val _banners = MutableStateFlow<List<BannerDTO>>(emptyList())
    val banners: StateFlow<List<BannerDTO>> = _banners

    private val _services = MutableStateFlow<List<Service>>(emptyList())
    val services: StateFlow<List<Service>> = _services

    private val _serviceDetail = MutableStateFlow<ServiceDetail?>(null)
    val serviceDetail: StateFlow<ServiceDetail?> = _serviceDetail

    private val _newsList = MutableStateFlow<List<News>>(emptyList())
    val newsList: StateFlow<List<News>> = _newsList

    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing
    private val repository = HomeRepository(RetrofitClient.apiService)


    init {
        loadData()
    }
    private fun loadData() {
        viewModelScope.launch {
            try {
                val bannerData = repository.fetchBanners()
                _banners.value = bannerData
            } catch (e: Exception) {
                _banners.value = emptyList()
            }
        }

        viewModelScope.launch {
            try {
                val serviceData = repository.fetchServices(tag = "FEATURED")
                _services.value = serviceData.map { dto ->
                    Service(
                        id = dto.id,
                        serviceName = dto.serviceName,
                        currentPrice = dto.currentPrice,
                        oldPrice = dto.oldPrice,
                        discount = dto.discount,
                        imageUrl = dto.imageUrl,
                        tags = dto.tags,
                        category = dto.category,
                        methods = dto.methods,
                        gender = dto.gender,
                        ageRange = dto.ageRange,
                        description = dto.description,
                        items = dto.items?.map { itemDto ->
                            ServiceItem(
                                id = itemDto.id,
                                name = itemDto.name,
                                order = itemDto.order
                            )
                        } ?: emptyList()
                    )
                }
            } catch (e: Exception) {
                Log.e("HomePageViewModel", "Error loading services", e)
                _services.value = emptyList()
            }
        }

        _newsList.value = listOf(
            News(1, "Tin tức 1", "01/01/2024", "Sức khỏe", R.drawable.contact_info),
            News(2, "Tin tức 2", "15/02/2024", "Dinh dưỡng", R.drawable.contact_info),
            News(3, "Tin tức 3", "10/03/2024", "Khuyến mãi", R.drawable.contact_info),
            News(4, "Tin tức 4", "20/04/2024", "Sự kiện", R.drawable.contact_info)
        )
    }

    fun fetchServiceDetail(id: Int) {
        viewModelScope.launch {
            try {
                val serviceDetailData = repository.fetchServiceDetail(id)
                _serviceDetail.value = serviceDetailData?.let { it ->
                    ServiceDetail(
                        id = it.id,
                        serviceName = it.serviceName,
                        currentPrice = it.currentPrice,
                        oldPrice = it.oldPrice,
                        discount = it.discount,
                        imageUrl = it.imageUrl,
                        tags = it.tags,
                        category = it.category,
                        methods = it.methods,
                        gender = it.gender,
                        ageRange = it.ageRange,
                        description = it.description,
                        items = it.items?.map { itemDto ->
                            ServiceItem(itemDto.id, itemDto.name, itemDto.order)
                        } ?: emptyList()
                    )
                }
            } catch (e: Exception) {
                Log.e("HomePageViewModel", "Error loading service detail", e)
                _serviceDetail.value = null
            }
        }
    }

    fun getCategoryNameById(id: Int): String {
        return when (id) {
            1 -> "CHILDREN"
            3 -> "STD_MALE"
            4 -> "INFECTIOUS_DISEASE"
            5 -> "GENERAL_HEALTH"
            6 -> "CANCER_SCREENING"
            7 -> "PRE_MARRIAGE"
            8 -> "HEPATITIS_B"
            9 -> "OBSTETRICS"
            10 -> "HEALTH_INSURANCE" // hoặc FEMALE nếu bạn tách riêng phụ khoa
            else -> "GENERAL_HEALTH"
        }
    }

    // Hàm lấy danh sách dịch vụ theo Category
    fun fetchServicesByCategory(categoryName: String) {
        viewModelScope.launch {
            try {
                // Gọi repository với tham số category
                val serviceData = repository.fetchServices(category = categoryName)
                _services.value = serviceData.map { dto ->
                    Service(
                        id = dto.id,
                        serviceName = dto.serviceName,
                        currentPrice = dto.currentPrice,
                        oldPrice = dto.oldPrice,
                        discount = dto.discount,
                        imageUrl = dto.imageUrl,
                        tags = dto.tags,
                        category = dto.category,
                        methods = dto.methods,
                        gender = dto.gender,
                        ageRange = dto.ageRange,
                        description = dto.description,
                        items = emptyList() // Hoặc map items nếu cần
                    )
                }
            } catch (e: Exception) {
                _services.value = emptyList()
            }
        }
    }

    fun fetchServicesByTag(tagName: String) {
        viewModelScope.launch {
            try {
                // Gọi repository với tham số category
                val serviceData = repository.fetchServices(tag = tagName)
                _services.value = serviceData.map { dto ->
                    Service(
                        id = dto.id,
                        serviceName = dto.serviceName,
                        currentPrice = dto.currentPrice,
                        oldPrice = dto.oldPrice,
                        discount = dto.discount,
                        imageUrl = dto.imageUrl,
                        tags = dto.tags,
                        category = dto.category,
                        methods = dto.methods,
                        gender = dto.gender,
                        ageRange = dto.ageRange,
                        description = dto.description,
                        items = emptyList() // Hoặc map items nếu cần
                    )
                }
            } catch (e: Exception) {
                _services.value = emptyList()
            }
        }
    }
}
