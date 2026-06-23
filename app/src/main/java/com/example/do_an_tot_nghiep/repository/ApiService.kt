package com.example.do_an_tot_nghiep.repository

import com.example.do_an_tot_nghiep.container.AppointmentUpdateRequest
import com.example.do_an_tot_nghiep.container.AppointmentUpdateResponse
import com.example.do_an_tot_nghiep.container.AppointmentsResponse
import com.example.do_an_tot_nghiep.container.BannerResponse
import com.example.do_an_tot_nghiep.container.BookingRequest
import com.example.do_an_tot_nghiep.container.BookingResponse
import com.example.do_an_tot_nghiep.container.DeleteResponse
import com.example.do_an_tot_nghiep.container.DeviceTokenRequest
import com.example.do_an_tot_nghiep.container.FamilyResponse
import com.example.do_an_tot_nghiep.container.HistoryResponse
import com.example.do_an_tot_nghiep.container.LoginRequest
import com.example.do_an_tot_nghiep.container.LoginResponse
import com.example.do_an_tot_nghiep.container.MedicalRecordResponse
import com.example.do_an_tot_nghiep.container.MessageRequest
import com.example.do_an_tot_nghiep.container.MessageResponse
import com.example.do_an_tot_nghiep.container.NotificationResponse
import com.example.do_an_tot_nghiep.container.ProfileCreateUserRequest
import com.example.do_an_tot_nghiep.container.ProfileResponse
import com.example.do_an_tot_nghiep.container.SearchRes
import com.example.do_an_tot_nghiep.container.ServiceDetailResponse
import com.example.do_an_tot_nghiep.container.ServiceResponse
import com.example.do_an_tot_nghiep.container.SingleNotificationResponse
import com.example.do_an_tot_nghiep.container.SupportReq
import com.example.do_an_tot_nghiep.container.SupportRes
import com.example.do_an_tot_nghiep.container.ThreadRequest
import com.example.do_an_tot_nghiep.container.ThreadResponse
import com.example.do_an_tot_nghiep.container.ThreadsResponse
import com.example.do_an_tot_nghiep.container.sendOTPReq
import com.example.do_an_tot_nghiep.container.sendOTPRes
import com.example.do_an_tot_nghiep.container.setPasswordReq
import com.example.do_an_tot_nghiep.container.setPasswordRes
import com.example.do_an_tot_nghiep.container.updateProfileReq
import com.example.do_an_tot_nghiep.container.updateProfileRes
import com.example.do_an_tot_nghiep.container.verifyOTPReq
import com.example.do_an_tot_nghiep.container.verifyOTPRes
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("api/home/banners")
    suspend fun getBanners(): BannerResponse

    @GET("api/services")
    suspend fun getServices(
        @Query("tag") tag: String? = null,
        @Query("category") category: String? = null,
    ): ServiceResponse

    // Detail
    @GET("api/services/{id}")
    suspend fun getServiceDetail(
        @Path("id") id: Int
    ): ServiceDetailResponse


//    get profile
    @GET("api/profile/users/{id}?includeRecords=true&includeResults=true")
    suspend fun getProfile(
        @Path("id") id: Int
    ): ProfileResponse

    @GET("api/profile/medical-records/{id}")
    suspend fun getMedicalRecord(
        @Path("id") id: Int
    ): MedicalRecordResponse


    @POST("api/profile/users")
    suspend fun createProfileUser(
        @Body request: ProfileCreateUserRequest
    ): ProfileResponse

    @PATCH("api/profile/users/{id}")
    suspend fun updateProfile(
        @Path("id") id: Int,
        @Body request: ProfileCreateUserRequest
    ): ProfileResponse

//    get appointment
    @GET("api/appointments")
    suspend fun getAppointments(
        @Query("userId") userId: Int? = null
        ): AppointmentsResponse

    @GET("api/profile/users/{userId}/family")
    suspend fun getFamilyMembers(
        @Path("userId") userId: Int,
        @Query("direction") direction: String = "to"
    ): FamilyResponse

    @POST("api/appointments")
    suspend fun createAppointment(@Body request: BookingRequest): BookingResponse

    @PATCH("api/appointments/{id}")
    suspend fun updateAppointment(
        @Path("id") id: Int,
        @Body request: AppointmentUpdateRequest // Thêm @Body ở đây
    ): AppointmentUpdateResponse

    // Thêm vào interface ApiService
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    // Thêm các phương thức mới vào interface ApiService
// Thay đổi từ Map<String, Any> sang DeviceTokenRequest
    @POST("api/notifications/device-token")
    suspend fun registerDeviceToken(@Body request: DeviceTokenRequest): Any

    @GET("api/notifications")
    suspend fun getNotifications(
        @Query("userId") userId: Int,
        @Query("unreadOnly") unreadOnly: Boolean? = null,
        @Query("limit") limit: Int = 20
    ): NotificationResponse

    @PATCH("api/notifications/{id}/read")
    suspend fun markAsRead(@Path("id") id: Int): SingleNotificationResponse

    @PATCH("api/notifications/read-all")
    suspend fun markAllAsRead(@Query("userId") userId: Int): Any

    @GET("/api/services/search")
    suspend fun searchServices(
        @Query("q") q: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): SearchRes

    @POST("/api/chatbot/threads")
    suspend fun createThread(
        @Body request : ThreadRequest
    ) : ThreadResponse

    @POST("/api/chatbot/messages")
    suspend fun sendMessage(@Body body: MessageRequest): MessageResponse

    @GET("/api/chatbot/threads/{threadId}/messages")
    suspend fun getHistory(
        @Path("threadId") threadId: Int,
        @Query("userId") userId: Int,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): HistoryResponse

    @DELETE("/api/chatbot/threads/{threadId}")
    suspend fun deleteThread(
        @Path("threadId") threadId: Int,
        @Query("userId") userId: Int
    ): DeleteResponse

    @GET("/api/chatbot/threads")
    suspend fun getThreads(
        @Query("userId") userId: Int,
        @Query("limit") limit: Int = 20,
    ): ThreadsResponse

    @POST("/api/support-requests")
    suspend fun createSupport(
        @Body req : SupportReq
    ) : SupportRes


    @POST("/api/auth/send-otp")
    suspend fun sendOtp(@Body request: sendOTPReq): sendOTPRes

    @POST("/api/auth/verify-otp")
    suspend fun verifyOtp(@Body request: verifyOTPReq): verifyOTPRes

    @POST("/api/auth/register/set-password")
    suspend fun setPassword(@Body request: setPasswordReq): setPasswordRes

    @POST("/api/auth/forgot-password/set-password")
    suspend fun forgotPassword(@Body request: setPasswordReq): setPasswordRes

    @POST("/api/auth/register/profile")
    suspend fun registerProfile(
        @Header("Authorization") token: String,
        @Body request: updateProfileReq
    ): updateProfileRes

}