package com.example.do_an_tot_nghiep.repository

import retrofit2.HttpException
import com.google.gson.Gson
import android.util.Log
import com.example.do_an_tot_nghiep.container.LoginRequest
import com.example.do_an_tot_nghiep.container.LoginResponse
import com.example.do_an_tot_nghiep.container.sendOTPReq
import com.example.do_an_tot_nghiep.container.sendOTPRes
import com.example.do_an_tot_nghiep.container.setPasswordReq
import com.example.do_an_tot_nghiep.container.setPasswordRes
import com.example.do_an_tot_nghiep.container.updateProfileReq
import com.example.do_an_tot_nghiep.container.updateProfileRes
import com.example.do_an_tot_nghiep.container.verifyOTPReq
import com.example.do_an_tot_nghiep.container.verifyOTPRes

class AuthRepository(private val apiService: ApiService) {
    suspend fun login(phone: String, pass: String): LoginResponse {
        return apiService.login(LoginRequest(phone, pass))
    }

    suspend fun sendOTP(request: sendOTPReq): sendOTPRes {
        Log.d("sendOTP", "Request: $request")

        return try {
            val response = apiService.sendOtp(request)
            Log.d("sendOTP", "Response: $response")
            response
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            Log.d("sendOTP", "Error Response: $errorBody")

            if (!errorBody.isNullOrEmpty()) {
                Gson().fromJson(errorBody, sendOTPRes::class.java)
            } else {
                sendOTPRes(
                    status = "error",
                    message = "Gửi OTP thất bại"
                )
            }
        } catch (e: Exception) {
            Log.d("sendOTP", "Exception: ${e.message}")

            sendOTPRes(
                status = "error",
                message = "Không thể kết nối máy chủ"
            )
        }
    }

    suspend fun verifyOTP(result: verifyOTPReq): verifyOTPRes {
        Log.d("verifyOTP", "Request: $result")

        return try {
            val response = apiService.verifyOtp(result)
            Log.d("verifyOTP", "Response: $response")
            response
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            Log.d("verifyOTP", "Error Response: $errorBody")

            if (!errorBody.isNullOrEmpty()) {
                Gson().fromJson(errorBody, verifyOTPRes::class.java)
            } else {
                verifyOTPRes(
                    status = "error",
                    message = "Xác thực OTP thất bại"
                )
            }
        } catch (e: Exception) {
            Log.d("verifyOTP", "Exception: ${e.message}")
            verifyOTPRes(
                status = "error",
                message = "Không thể kết nối máy chủ"
            )
        }
    }
    
    suspend fun setPassword(request: setPasswordReq): setPasswordRes {
        Log.d("setPassword", "Request: $request")

        return try {
            val response = apiService.setPassword(request)
            Log.d("setPassword", "Response: $response")
            response
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            Log.d("setPassword", "Error Response: $errorBody")

            if (!errorBody.isNullOrEmpty()) {
                Gson().fromJson(errorBody, setPasswordRes::class.java)
            } else {
                setPasswordRes(
                    status = "error",
                    message = "Đặt mật khẩu thất bại"
                )
            }
        } catch (e: Exception) {
            Log.d("setPassword", "Exception: ${e.message}")
            setPasswordRes(
                status = "error",
                message = "Không thể kết nối máy chủ"
            )
        }
    }

    suspend fun forgotPassword(request: setPasswordReq): setPasswordRes {
        Log.d("setPassword", "Request: $request")

        return try {
            val response = apiService.forgotPassword(request)
            Log.d("setPassword", "Response: $response")
            response
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            Log.d("setPassword", "Error Response: $errorBody")

            if (!errorBody.isNullOrEmpty()) {
                Gson().fromJson(errorBody, setPasswordRes::class.java)
            } else {
                setPasswordRes(
                    status = "error",
                    message = "Đặt mật khẩu thất bại"
                )
            }
        } catch (e: Exception) {
            Log.d("setPassword", "Exception: ${e.message}")
            setPasswordRes(
                status = "error",
                message = "Không thể kết nối máy chủ"
            )
        }
    }


    suspend fun registerProfile(token: String, request: updateProfileReq): updateProfileRes {
        Log.d("setPassword", "Request: $request")
        return try {
            // Đảm bảo token có tiền tố "Bearer "
            val bearerToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            apiService.registerProfile(bearerToken, request)
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            Gson().fromJson(errorBody, updateProfileRes::class.java) ?: updateProfileRes(
                "error",
                "Lỗi server"
            )
        } catch (e: Exception) {
            updateProfileRes("error", "Không thể kết nối máy chủ")
        }
    }

//    suspend fun register(request: RegisterRequest): RegisterResponse {
//        Log.d("register", "Request: $request")
//
//        return try {
//            val response = apiService.register(request)
//            Log.d("register", "Response: $response")
//            response
//        } catch (e: HttpException) {
//            val errorBody = e.response()?.errorBody()?.string()
//            Log.d("register", "Error Response: $errorBody")
//
//            if (!errorBody.isNullOrEmpty()) {
//                Gson().fromJson(errorBody, RegisterResponse::class.java)
//            } else {
//                RegisterResponse(
//                    status = "error",
//                    message = "Đăng ký thất bại"
//                )
//            }
//        } catch (e: Exception) {
//            Log.d("register", "Exception: ${e.message}")
//            RegisterResponse(
//                status = "error",
//                message = "Không thể kết nối máy chủ"
//            )
//        }
//    }
}