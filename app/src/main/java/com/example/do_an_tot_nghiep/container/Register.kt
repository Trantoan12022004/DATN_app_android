package com.example.do_an_tot_nghiep.container


//SEND OTP
data class sendOTPReq(
    val phone: String,
    val purpose: String
)
data class sendOTPRes(
    val status: String,
    val message: String,
    val data: sendOTPDTO? = null
)

data class sendOTPDTO(
    val phone: String,
    val purpose: String,
    val expiresIn: Int
)

//VERIFY OTP

data class verifyOTPReq(
    val phone: String,
    val otp: String,
    val purpose: String
)
data class verifyOTPRes(
    val status: String,
    val message: String,
    val data: verifyOTPDTO? = null
)

data class verifyOTPDTO(
    val phone: String,
    val purpose: String,
    val verifyToken: String,
    val verifyExpiresIn : Int
)

// SET PASSWORD

data class setPasswordReq(
    val phone: String,
    val verifyToken: String,
    val password: String
)

data class setPasswordRes(
    val status: String,
    val message: String,
    val data: setPasswordDTO? = null
)

data class setPasswordDTO(
    val user: ProfileDTO,
    val token: String
)

// --- UPDATE PROFILE ---
data class updateProfileReq(
    val fullName: String,
    val gender: String, // MALE, FEMALE, OTHER
    val birthDate: String, // yyyy-MM-dd
    val province: String,
    val referralCode: String? = null
)

data class updateProfileRes(
    val status: String,
    val message: String,
    val data: updateProfileDTO? = null
)

data class updateProfileDTO(
    val user: ProfileDTO
)
