package com.example.do_an_tot_nghiep.page.PackAge

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.configuration.RetrofitClient
import com.example.do_an_tot_nghiep.model.Category
import com.example.do_an_tot_nghiep.model.Service
import com.example.do_an_tot_nghiep.model.ServiceItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.do_an_tot_nghiep.repository.HomeRepository

class PackAgeViewModel : ViewModel() {

    private val _services = MutableStateFlow<List<Service>>(emptyList())
    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val services: StateFlow<List<Service>> = _services
    val categories: StateFlow<List<Category>> = _categories

    private val _tags = MutableStateFlow<List<String>>(emptyList())
    val tags : StateFlow<List<String>> = _tags
    private val repository = HomeRepository(RetrofitClient.apiService)
    init {
        loadServices()
        loadCategories()
        loadTags()
    }

    private fun loadServices(tag: String = "FEATURED") {
        viewModelScope.launch {
            try {
                val serviceData = repository.fetchServices(tag = tag)
                Log.d("ServiceData", "Service Data: $serviceData")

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
                        // Xử lý an toàn khi items là null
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
    }

    fun loadCategories() {
        _categories.value = listOf(
            Category(1, "Dành cho trẻ em\n(dưới 16 tuổi)", R.drawable.ic_bmi),
            Category(3, "Lây truyền tình\ndục - Nam khoa", R.drawable.ic_male),
            Category(4, "Bệnh lây truyền", R.drawable.ic_bmi),
            Category(5, "Sức khỏe tổng\nquát", R.drawable.ic_bmi),
            Category(6, "Tầm soát ung\nthư", R.drawable.ic_bmi),
            Category(7, "Tiền hôn nhân", R.drawable.ic_bmi),
            Category(8, "Viêm gan B", R.drawable.ic_bmi),
            Category(9, "Sản khoa", R.drawable.ic_bmi),
            Category(10, "Phụ khoa", R.drawable.ic_bmi)

        )
    }

    fun loadTags() {
        _tags.value = listOf(
            "MOST_BOOKED",
            "FEATURED",
            "TOP_SEARCHED",
            "FREE_DISCOUNT"
        )
    }
}
