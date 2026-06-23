package com.example.do_an_tot_nghiep.repository

import com.example.do_an_tot_nghiep.container.BannerDTO

class HomeRepository(private val apiService: ApiService) {
    suspend fun fetchBanners(): List<BannerDTO> {
        return try {
            val response = apiService.getBanners()
            if (response.status == "ok") response.data else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun fetchServices(tag: String? = null, category: String? = null) = try {
        val response = apiService.getServices(tag, category)
        if (response.status == "ok") response.data else emptyList()
    } catch (e: Exception) {
        emptyList()
    }

    suspend fun fetchServiceDetail(id: Int) = try {
        val response = apiService.getServiceDetail(id)
        if (response.status == "ok") response.data else null
    } catch (e: Exception) {
        null
    }

    suspend fun fetchSearchService(q: String) = try {
        val response = apiService.searchServices(q)
        if (response.status == "ok") response.data else emptyList()
    } catch (e: Exception) {
        emptyList()
    }
}