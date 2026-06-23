package com.example.do_an_tot_nghiep.model

data class Service(
    val id: Int,
    val serviceName: String,
    val currentPrice: String,
    val oldPrice: String?,
    val discount: String?,
    val imageUrl: String,

    val tags: List<String>,
    val category: String,

    val methods: List<String>,
    val gender: String,
    val ageRange: String,

    val description: String,
    val items: List<ServiceItem>
)

data class ServiceDetail(
    val id: Int,
    val serviceName: String,
    val currentPrice: String,
    val oldPrice: String?,
    val discount: String?,
    val imageUrl: String,

    val tags: List<String>,
    val category: String,

    val methods: List<String>,
    val gender: String,
    val ageRange: String,

    val description: String,
    val items: List<ServiceItem>
)
data class ServiceItem(
    val id: Int,
    val name: String,
    val order: Int
)

enum class ServiceTag {
    MOST_BOOKED,
    FEATURED,
    TOP_SEARCHED,
    FREE_DISCOUNT
}

enum class ServiceCategory {
    CHILDREN,
    STD_MALE,
    INFECTIOUS_DISEASE,
    GENERAL_HEALTH,
    CANCER_SCREENING,
    PRE_MARRIAGE,
    HEPATITIS_B,
    OBSTETRICS,
    HEALTH_INSURANCE
}

enum class ServiceGender {
    MALE,
    FEMALE,
    ALL
}

enum class ServiceMethod {
    AT_HOME,
    AT_HOSPITAL
}