// File: AppointmentViewModel.kt
package com.example.do_an_tot_nghiep.page.Appointment

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.do_an_tot_nghiep.configuration.RetrofitClient
import com.example.do_an_tot_nghiep.container.AppointmentDTO
import com.example.do_an_tot_nghiep.container.AppointmentUpdateRequest
import com.example.do_an_tot_nghiep.container.AppointmentUpdateResponse
import com.example.do_an_tot_nghiep.container.BookingRequest
import com.example.do_an_tot_nghiep.container.BookingResponse
import com.example.do_an_tot_nghiep.helper.NotificationHelper
import com.example.do_an_tot_nghiep.helper.SessionManager
import com.example.do_an_tot_nghiep.model.Appointments
import com.example.do_an_tot_nghiep.model.DateModel
import com.example.do_an_tot_nghiep.model.TimeModel
import com.example.do_an_tot_nghiep.repository.AppointmentRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class AppointmentViewModel(application: Application) : AndroidViewModel(application) {
    private val _appointmentList = MutableStateFlow<List<Appointments>>(emptyList())
    val appointmentList = _appointmentList.asStateFlow()

    private val statusCache = mutableMapOf<String, String>() // Lưu trạng thái cũ để so sánh

    private var currentShift = "MORNING"
    private val _availableDates = MutableStateFlow<List<DateModel>>(emptyList())
    val availableDates = _availableDates.asStateFlow()

    private val _availableTimes = MutableStateFlow<List<TimeModel>>(emptyList())
    val availableTimes = _availableTimes.asStateFlow()

    private val _cancelSuccess = MutableStateFlow<Boolean?>(null)
    val cancelSuccess = _cancelSuccess.asStateFlow()
    private val _bookingResult = MutableStateFlow<BookingResponse?>(null)
    val bookingResult = _bookingResult.asStateFlow()
    val titles = listOf("Chờ xác nhận", "Đã xác nhận", "Đang thực hiện", "Hoàn thành", "Đã hủy")

    val badgeCounts: StateFlow<Map<String, Int>> = _appointmentList
        .map { list ->
            list.groupBy { it.status }.mapValues { it.value.size }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
//    private val _isRefreshing = MutableStateFlow(false)
//    val isRefreshing = _isRefreshing.asStateFlow()

    private val _updateResult = MutableStateFlow<AppointmentUpdateResponse?>(null)
    val updateResult = _updateResult.asStateFlow()


    val nearestAppointments: StateFlow<List<Appointments>> = _appointmentList
        .map { list ->
            Log.d("resultList", list.toString())
            val resultList = mutableListOf<Appointments>()

            // 1. Lấy tất cả lịch hẹn đang ở viện (Đang thực hiện hoặc đã có số STT) -> Cho vào Queue
            val activeAppointments = list.filter {
                it.status == "Đang thực hiện" || (!it.queueStatus.isNullOrEmpty() && it.queueStatus != "null")
            }
            resultList.addAll(activeAppointments)

            // 2. Luôn tìm thêm các lịch "Đã xác nhận" gần nhất (Nearest) nhưng chưa vào hàng chờ
            val now = Calendar.getInstance()
            val confirmedAppointments = list.filter { it.status == "Đã xác nhận" }
                .filter { appt ->
                    (appt.queueStatus.isNullOrEmpty() || appt.queueStatus == "null") &&
                            appt.fullDate != null && (appt.fullDate.after(now.time) || isSameDay(appt.fullDate, now.time))
                }

            val minDate = confirmedAppointments.minByOrNull { it.fullDate!!.time }?.fullDate
            if (minDate != null) {
                val nearestConfirmed = confirmedAppointments.filter { it.fullDate?.time == minDate.time }
                resultList.addAll(nearestConfirmed)
            }

            Log.d("AppointmentViewModel", "Found ${activeAppointments.size} active and ${resultList.size - activeAppointments.size} nearest appointments")
            resultList.distinctBy { it.id } // Loại bỏ trùng lặp nếu có
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun isSameDay(date1: Date, date2: Date): Boolean {
        val cal1 = Calendar.getInstance().apply { time = date1 }
        val cal2 = Calendar.getInstance().apply { time = date2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
    // Giữ lại cái này để không làm hỏng các logic cũ nếu có (trả về item đầu tiên)
//    val nearestAppointment : StateFlow<Appointments?> = nearestAppointments
//        .map { it.firstOrNull() }
//        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)


    private val repository = AppointmentRepository(RetrofitClient.apiService)

    init {
        generateDates()

    }
    fun getAppointmentsByStatus(status: String) = _appointmentList.map { list ->
        list.filter { it.status == status }
    }

    fun startPolling(userId: Int) {
        viewModelScope.launch {
            while (isActive) {
                fetchAppointments(userId)
                delay(45000) // Polling mỗi 45 giây theo AGENT.md
            }
        }
    }

    fun createAppointment(request: BookingRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.createAppointment(request)
                _bookingResult.value = response
            } catch (e: Exception) {
                Log.e("Booking", "Error: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun cancelAppointment(appointmentId: Int, reason: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val request = AppointmentUpdateRequest(
                status = "CANCELED",
                cancelReason = reason
            )

            val result = repository.updateAppointment(appointmentId, request)

            if (result != null) {
                Log.d("Appointment", "Update thành công")
                _cancelSuccess.value = true // Đánh dấu thành công
            } else {
                Log.e("Appointment", "Update thất bại")
                _cancelSuccess.value = false
            }
            _isLoading.value = false
        }
    }

    fun updateAppointment(appointmentId: Int, request: AppointmentUpdateRequest){
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.updateAppointment(appointmentId, request)
                _updateResult.value = response
            } catch (e: Exception) {
                Log.e("Appointment", "Error updating: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Hàm tìm và chọn ngày dựa trên Day, Month, Year từ model Appointments
     */
    fun selectOldDate(day: String, month: String, year: String) {
        _availableDates.value = _availableDates.value.map { dateModel ->
            val cal = Calendar.getInstance().apply { time = dateModel.fullDate }
            val mDay = cal.get(Calendar.DAY_OF_MONTH).toString()
            val mMonth = "Tháng ${cal.get(Calendar.MONTH) + 1}"
            val mYear = cal.get(Calendar.YEAR).toString()

            val matches = mDay == day && mMonth == month && mYear == year
            dateModel.copy(isSelected = matches)
        }
    }

    /**
     * Hàm tìm và chọn khung giờ cũ
     */
    fun selectOldTime(oldTime: String) {
        _availableTimes.value = _availableTimes.value.map {
            it.copy(isSelected = it.time == oldTime)
        }
    }
    fun resetUpdateStatus() {
        _updateResult.value = null
    }
    // Thêm hàm reset để dùng cho lần sau
    fun resetCancelStatus() {
        _cancelSuccess.value = null
    }
    suspend fun fetchAppointments(userId: Int) {
        if (userId == -1) {
            Log.w("AppointmentViewModel", "fetchAppointments: Invalid userId (-1)")
            return
        }
        _isLoading.value = true
        try {
            val response = repository.fetchAppointments(userId)
            Log.d("AppointmentViewModel", "fetchAppointments for userId $userId. Response: $response")
            if (response != null) {
                val mappedList = response.map { mapToAppointments(it) }
                
                // Kiểm tra thay đổi trạng thái để thông báo
                if (_appointmentList.value.isNotEmpty()) {
                    mappedList.forEach { newItem ->
                        val oldStatus = statusCache[newItem.id]
//                        if (oldStatus != null && oldStatus != newItem.status) {
//                            NotificationHelper.showNotification(
//                                getApplication(),
//                                "Cập nhật lịch hẹn",
//                                "Lịch hẹn #${newItem.id} đã thay đổi trạng thái sang: ${newItem.status}",
//                                newItem.id
//                            )
//                        }
                        statusCache[newItem.id] = newItem.status
                    }
                } else {
                    // Lần đầu tải, chỉ lưu cache
                    mappedList.forEach { statusCache[it.id] = it.status }
                }

                _appointmentList.value = mappedList

            }
        } catch (e: Exception) {
            Log.e("AppointmentViewModel", "Error: ${e.message}")
        } finally {
            _isLoading.value = false
        }
    }

    private fun mapToAppointments(dto: AppointmentDTO): Appointments {
        // 1. Xử lý ngày tháng từ ISO 8601 (2026-06-14T07:00:00.000Z)
        val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        isoFormat.timeZone = TimeZone.getTimeZone("UTC")
        val date = isoFormat.parse(dto.scheduledDate) ?: Calendar.getInstance().time
        val calendar = Calendar.getInstance()
        calendar.time = date

        // 2. Map trạng thái (Status)
        val displayStatus = when (dto.status) {
            "PENDING" -> "Chờ xác nhận"
            "CONFIRMED" -> "Đã xác nhận"
            "IN_PROGRESS" -> "Đang thực hiện"
            "COMPLETED" -> "Hoàn thành"
            "CANCELED" -> "Đã hủy"
            else -> dto.status
        }

        // 3. Tách lấy khung giờ (Ví dụ từ "20:00 - 20:30 CA TOI" -> "20:00 - 20:30")
        val timeParts = dto.timeSlot.split(" ")
        val timeDisplay = timeParts.take(3).joinToString(" ")

        // 4. Cập nhật giờ/phút thực tế từ timeSlot vào fullDate để tính toán thời gian chính xác
        try {
            val startTimeStr = timeParts[0] // Lấy "20:00"
            val hourMin = startTimeStr.split(":")
            if (hourMin.size == 2) {
                calendar.set(Calendar.HOUR_OF_DAY, hourMin[0].toInt())
                calendar.set(Calendar.MINUTE, hourMin[1].toInt())
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
            }
        } catch (_: Exception) {
            Log.e("AppointmentViewModel", "Error merging time: ${dto.timeSlot}")
        }

        val day = calendar.get(Calendar.DAY_OF_MONTH).toString()
        val month = "Tháng ${calendar.get(Calendar.MONTH) + 1}"
        val year = calendar.get(Calendar.YEAR).toString()
        return Appointments(
            id = dto.id.toString(),
            type = if (dto.serviceId != null) "Gói dịch vụ" else "Tại viện",
            day = day,
            month = month,
            year = year,
            time = timeDisplay,
            serviceName = dto.reason ?: "Khám tổng quát",
            address = dto.address ?: "Địa chỉ chưa cập nhật",
            name = dto.fullName,
            phoneNumber = dto.phone,
            patientTag = dto.ownerRelationLabel,
            status = displayStatus,
            medicalRecordId = dto.medicalRecord?.id,
            groupMonthYear = "$month, $year",
            fullDate = calendar.time,

            // Thêm mới
            doctorName = dto.doctor?.fullName,
            specialization = dto.doctor?.specialization,   // ⚠️ xem ghi chú bên dưới
            queuePosition = dto.queuePosition,
            queueStatus = dto.queueStatus,
            currentExaminingOrder = dto.currentExaminingOrder
        )
    }


    // --- Giữ nguyên các hàm sinh ngày giờ cho màn hình Đặt lịch ---
    private fun generateDates() {
        val dates = mutableListOf<DateModel>()
        val calendar = Calendar.getInstance()
        val sdfDay = SimpleDateFormat("EE", Locale("vi"))
        val sdfDate = SimpleDateFormat("dd", Locale.getDefault())

        for (i in 0 until 14) {
            dates.add(DateModel(
                sdfDay.format(calendar.time).uppercase(),
                sdfDate.format(calendar.time),
                calendar.time,
                i == 0
            ))
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        _availableDates.value = dates
    }

    fun updateSelectedDate(selected: DateModel) {
        _availableDates.value = _availableDates.value.map {
            it.copy(isSelected = it.fullDate == selected.fullDate)
        }
        generateTimes(currentShift)
    }

    fun generateTimes(shift: String) {
        currentShift = shift
        // Lấy ngày đang được chọn
        val selectedDate = _availableDates.value.find { it.isSelected }?.fullDate ?: Calendar.getInstance().time

        val times = when (shift) {
            "MORNING" -> listOf(
                "07:30 - 08:00", "08:00 - 08:30", "08:30 - 09:00", "09:00 - 09:30",
                "09:30 - 10:00", "10:00 - 10:30", "10:30 - 11:00", "11:00 - 11:30"
            )
            "AFTERNOON" -> listOf(
                "13:30 - 14:00", "14:00 - 14:30", "14:30 - 15:00", "15:00 - 15:30",
                "15:30 - 16:00", "16:00 - 16:30", "16:30 - 17:00", "17:00 - 17:30"
            )
            "EVENING" -> listOf(
                "18:00 - 18:30", "18:30 - 19:00", "19:00 - 19:30", "19:30 - 20:00", "20:00 - 20:30"
            )
            else -> emptyList()
        }.map { timeStr ->
            // Kiểm tra xem khung giờ đã trôi qua chưa
            val isPassed = isTimeSlotPassed(timeStr, selectedDate)
            TimeModel(timeStr, isSelected = false, isAvailable = !isPassed)
        }

        // Tự động chọn khung giờ đầu tiên còn khả dụng
        times.find { it.isAvailable }?.isSelected = true

        _availableTimes.value = times
    }

    fun updateSelectedTime(selected: TimeModel) {
        _availableTimes.value = _availableTimes.value.map {
            it.copy(isSelected = it.time == selected.time)
        }
    }
    private fun isTimeSlotPassed(timeSlot: String, selectedDate: Date): Boolean {
        val now = Calendar.getInstance()
        val selected = Calendar.getInstance().apply { time = selectedDate }

        // So sánh ngày/tháng/năm
        if (selected.get(Calendar.YEAR) < now.get(Calendar.YEAR)) return true
        if (selected.get(Calendar.YEAR) > now.get(Calendar.YEAR)) return false
        if (selected.get(Calendar.DAY_OF_YEAR) < now.get(Calendar.DAY_OF_YEAR)) return true
        if (selected.get(Calendar.DAY_OF_YEAR) > now.get(Calendar.DAY_OF_YEAR)) return false

        // Nếu là cùng ngày hôm nay, mới so sánh đến giờ và phút
        val startTimeStr = timeSlot.split(" - ")[0] // Lấy "07:30"
        val timeParts = startTimeStr.split(":")
        val startHour = timeParts[0].toInt()
        val startMinute = timeParts[1].toInt()

        val currentHour = now.get(Calendar.HOUR_OF_DAY)
        val currentMinute = now.get(Calendar.MINUTE)

        return if (startHour < currentHour) {
            true
        } else if (startHour == currentHour) {
            startMinute <= currentMinute
        } else {
            false
        }
    }
}
