package com.example.do_an_tot_nghiep.page.Appointment

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.do_an_tot_nghiep.helper.NotificationHelper
import com.example.do_an_tot_nghiep.helper.SessionManager
import com.example.do_an_tot_nghiep.MainActivity
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.adapter.DateAdapter
import com.example.do_an_tot_nghiep.adapter.TimeAdapter
import com.example.do_an_tot_nghiep.container.AppointmentDTO
import com.example.do_an_tot_nghiep.container.AppointmentUpdateRequest
import com.example.do_an_tot_nghiep.container.BookingRequest
import com.example.do_an_tot_nghiep.databinding.ActivityAppointmentBinding
import com.example.do_an_tot_nghiep.databinding.DialogBookingSuccessBinding
import com.example.do_an_tot_nghiep.databinding.DialogConfirmAppointmentBinding
import com.example.do_an_tot_nghiep.model.Appointments
import com.example.do_an_tot_nghiep.page.Profile.ChoosePeopleActivity
import com.example.do_an_tot_nghiep.page.Profile.ProfileActivity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar

class AppointmentActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAppointmentBinding
    private val viewModel: AppointmentViewModel by viewModels()

    private val dateAdapter = DateAdapter { viewModel.updateSelectedDate(it) }
    private val timeAdapter = TimeAdapter { viewModel.updateSelectedTime(it) }

    private var selectedPhone: String? = null
    private var selectedAddress: String? = null

    private var serviceId: Int? = null
    private var memberId: Int = -1

    private var editingAppointment: Appointments? = null
    private var isEditMode = false

    // 1. Đăng ký launcher để nhận kết quả trả về
    private val choosePeopleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ){
            result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val memberName = data?.getStringExtra("SELECTED_NAME")
            memberId = data?.getIntExtra("SELECTED_ID", -1) ?: -1
            selectedPhone = data?.getStringExtra("SELECTED_PHONE")
            selectedAddress = data?.getStringExtra("SELECTED_ADDRESS")

            // 2. Cập nhật tên người khám lên giao diện
            binding.tvPatientName.text = memberName

            // (Tùy chọn) Lưu ID vào ViewModel để gửi lên server sau này
            // viewModel.setSelectedPatientId(memberId)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAppointmentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }



        setupRecyclerViews()
        setupObservers()
        setupListeners()

        editingAppointment = intent.getSerializableExtra("EDIT_APPOINTMENT_DATA") as? Appointments
        if (editingAppointment != null) {
            isEditMode = true
            setupEditUI()
        } else {
            // Chỉ mặc định tải ca sáng nếu KHÔNG ở chế độ sửa
            viewModel.generateTimes("MORNING")
        }

        Log.d("DEBUG_UPDATE",editingAppointment.toString() )

        val receivedServiceId = intent.getIntExtra("SERVICE_ID", -1)
        if (receivedServiceId != -1) {
            serviceId = receivedServiceId
        }
    }

    private fun setupEditUI() {
        val appointment = editingAppointment!!
        binding.tvTitle.text = "Chỉnh sửa lịch hẹn"
        binding.btnBooking.text = "Cập nhật lịch hẹn"

        // Điền thông tin cũ
        binding.tvPatientName.text = appointment.name
        binding.edtReason.setText(appointment.serviceName)
        selectedAddress = appointment.address
        selectedPhone = appointment.phoneNumber
        viewModel.selectOldDate(appointment.day, appointment.month, appointment.year)

        // 3. Xử lý load lại Ca (Shift) và Giờ cũ
        // logic: Dựa vào giờ bắt đầu để đoán Ca (Sáng/Chiều/Tối)
        val startTime = appointment.time.split(" - ")[0] // VD: "08:30"
        val hour = startTime.split(":")[0].toInt()

        val shift = when {
            hour < 12 -> "MORNING"
            hour < 18 -> "AFTERNOON"
            else -> "EVENING"
        }

        // Cập nhật ToggleButton trên UI
        val buttonId = when(shift) {
            "MORNING" -> R.id.btnMorning
            "AFTERNOON" -> R.id.btnAfternoon
            else -> R.id.btnEvening
        }
        binding.toggleGroupShift.check(buttonId)

        // Yêu cầu ViewModel sinh lại danh sách giờ cho ca đó và chọn giờ cũ
        viewModel.generateTimes(shift)
        viewModel.selectOldTime(appointment.time)

        // 4. (Tùy chọn) Cuộn RecyclerView đến vị trí được chọn
        scrollToSelectedItems()
    }

    private fun scrollToSelectedItems() {
        // Cuộn danh sách ngày
        val datePos = viewModel.availableDates.value.indexOfFirst { it.isSelected }
        if (datePos != -1) binding.rvDates.post { binding.rvDates.scrollToPosition(datePos) }

        // Cuộn danh sách giờ
        val timePos = viewModel.availableTimes.value.indexOfFirst { it.isSelected }
        if (timePos != -1) binding.rvTimes.post { binding.rvTimes.scrollToPosition(timePos) }
    }

    private fun setupRecyclerViews() {
        binding.rvDates.adapter = dateAdapter
        binding.rvTimes.apply {
            adapter = timeAdapter
            layoutManager = GridLayoutManager(this@AppointmentActivity, 3)
        }
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.availableDates.collect { dateAdapter.setData(it) }
        }
        lifecycleScope.launch {
            viewModel.availableTimes.collect { timeAdapter.setData(it) }
        }

        lifecycleScope.launch {
            viewModel.bookingResult.collect { response ->
                if (response?.status == "ok") {
                    showSuccessDialog(response.data!!)
                }
            }
        }

        lifecycleScope.launch {
            viewModel.updateResult.collect { response ->
                if (response?.status == "ok") {
                    showSuccessDialog(response.data!!)
                }
            }
        }
    }

    // Thêm vào AppointmentActivity.kt

    private fun showConfirmDialog() {
        val dialog = android.app.Dialog(this)
        val dialogBinding = DialogConfirmAppointmentBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        // Làm cho nền dialog trong suốt để bo góc hoạt động
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialog.show() // PHẢI gọi show() trước khi chỉnh kích thước

        // --- ĐOẠN CODE CHỈNH KÍCH THƯỚC NẰM Ở ĐÂY ---
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90).toInt(), // Chiếm 90% chiều rộng màn hình
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT     // Chiều cao tự co giãn
        )
        // 1. Lấy dữ liệu từ ViewModel/UI
        val selectedDate = viewModel.availableDates.value.find { it.isSelected }
        val selectedTime = viewModel.availableTimes.value.find { it.isSelected }
        val patientName = binding.tvPatientName.text.toString()
        // 2. Hiển thị lên Dialog
        dialogBinding.tvConfirmDate.text = selectedDate?.let {
            val sdf = java.text.SimpleDateFormat("EEEE, dd 'tháng' MM", java.util.Locale("vi"))
            sdf.format(it.fullDate)
        } ?: "Chưa chọn"

        dialogBinding.tvConfirmTime.text = "${selectedTime?.time} CA ${when(binding.toggleGroupShift.checkedButtonId) {
            R.id.btnMorning -> "SÁNG"
            R.id.btnAfternoon -> "CHIỀU"
            else -> "TỐI"
        }}"

        dialogBinding.tvConfirmPatient.text = patientName
        // dialogBinding.tvConfirmPhone.text = ... (Lấy từ thông tin người được chọn nếu có)
        dialogBinding.tvConfirmAddress.text = selectedAddress ?: "Chưa cập nhật địa chỉ"        // 3. Xử lý nút bấm
        val sessionManager = SessionManager(this)
        val currentUserId = sessionManager.getUserId()

        dialogBinding.btnDialogConfirm.setOnClickListener {
            val selectedDate = viewModel.availableDates.value.find { it.isSelected }
            val selectedTime = viewModel.availableTimes.value.find { it.isSelected }

            if (isEditMode) {
                val request = AppointmentUpdateRequest(
                    scheduledDate = SimpleDateFormat("yyyy-MM-dd").format(selectedDate!!.fullDate),
                    timeSlot = selectedTime!!.time,
                    address = selectedAddress ?: "",
                    reason = binding.edtReason.text.toString()
                )
                viewModel.updateAppointment(editingAppointment!!.id.toInt(), request)
            } else {
                val request = BookingRequest(
                    fullName = binding.tvPatientName.text.toString(),
                    phone = selectedPhone ?: "",
                    serviceId = this.serviceId,
                    userIdBook = currentUserId,
                    userId = memberId,
                    scheduledDate = SimpleDateFormat("yyyy-MM-dd").format(selectedDate!!.fullDate),
                    timeSlot = selectedTime!!.time,
                    address = selectedAddress ?: "",
                    reason = binding.edtReason.text.toString()
                )
                viewModel.createAppointment(request)
            }
            dialog.dismiss()
        }

        dialogBinding.btnDialogCancel.setOnClickListener {
            dialog.dismiss()
        }

        // Làm cho nền dialog trong suốt để bo góc hoạt động
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialog.show()

    }

    private fun showSuccessDialog(appointment: AppointmentDTO) {
        // Trigger local notification
//        val notifyTitle = if (isEditMode) "Cập nhật lịch hẹn thành công" else "Đặt lịch hẹn thành công"
//        val notifyMessage = "Lịch hẹn của bạn lúc ${appointment.timeSlot} ngày ${appointment.scheduledDate} đã được ghi nhận."
//        NotificationHelper.showNotification(
//            this,
//            notifyTitle,
//            notifyMessage,
//            appointment.id.toString()
//        )

        val dialog = android.app.Dialog(this)
        val dialogBinding = DialogBookingSuccessBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // --- XỬ LÝ HIỂN THỊ DỮ LIỆU ---
        if(isEditMode){
            dialogBinding.txtSuccessTitle.text = "Cập nhật thành công!"
        }
        // 1. Xử lý Ngày và Tháng từ scheduledDate (ISO 8601)
        try {
            val isoFormat = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault())
            isoFormat.timeZone = java.util.TimeZone.getTimeZone("UTC")
            val date = isoFormat.parse(appointment.scheduledDate)

            if (date != null) {
                val cal = java.util.Calendar.getInstance()
                cal.time = date

                dialogBinding.tvSuccessDay.text = cal.get(Calendar.DAY_OF_MONTH).toString()
                dialogBinding.tvSuccessMonth.text = "Tháng ${cal.get(java.util.Calendar.MONTH) + 1}"
            }
        } catch (e: Exception) {
            dialogBinding.tvSuccessDay.text = "--"
        }

        // 2. Xử lý Ca và Giờ từ timeSlot (Ví dụ: "09:00 - 09:30 CA SANG")
        val timeParts = appointment.timeSlot.split(" ")
        if (timeParts.size >= 5) {
            // Lấy "09:00 - 09:30"
            dialogBinding.tvSuccessTimeRange.text = "${timeParts[0]} ${timeParts[1]} ${timeParts[2]}"
            // Lấy "CA SÁNG" (ghép phần còn lại)
            dialogBinding.tvSuccessShift.text = "${timeParts[3]} ${timeParts[4]}".uppercase()
        } else {
            dialogBinding.tvSuccessTimeRange.text = appointment.timeSlot
            dialogBinding.tvSuccessShift.text = "LỊCH HẸN"
        }

        // 3. Hiển thị địa chỉ
        dialogBinding.tvSuccessAddress.text = appointment.address ?: "Địa chỉ chưa cập nhật"

        // --- CÁC SỰ KIỆN NÚT BẤM ---
        dialogBinding.btnGoToAppointment.setOnClickListener {
            if (isEditMode) {
                // Nếu là cập nhật, chỉ cần đóng dialog và quay lại màn hình trước đó
                dialog.dismiss()
                finish()
            } else {
                // Nếu là tạo mới, chuyển đến màn hình chi tiết lịch hẹn
                val intent = Intent(this, AppointmentDetailActivity::class.java)
                intent.putExtra("APPOINTMENT_ID", appointment.id.toString())
                startActivity(intent)
                finish()
            }
        }

        dialogBinding.btnBackToHome.setOnClickListener {
            setResult(RESULT_OK)
            dialog.dismiss()
            finish()
        }

        dialog.show()

        // Chỉnh width 90%
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90).toInt(),
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.toggleGroupShift.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                val shift = when(checkedId) {
                    R.id.btnMorning -> "MORNING"
                    R.id.btnAfternoon -> "AFTERNOON"
                    else -> "EVENING"
                }
                viewModel.generateTimes(shift)
            }
        }

        binding.btnBooking.setOnClickListener {
            if (validateInputs()) {
                showConfirmDialog()
            }
        }
        binding.nameCard.setOnClickListener {
            // 3. Sử dụng launcher thay vì startActivity thông thường
            val intent = Intent(this, ChoosePeopleActivity::class.java)
            choosePeopleLauncher.launch(intent)
        }

    }

    private fun validateInputs(): Boolean {
        // 1. Lấy dữ liệu từ ViewModel và UI
        val selectedDate = viewModel.availableDates.value.find { it.isSelected }
        val selectedTime = viewModel.availableTimes.value.find { it.isSelected }
        val patientName = binding.tvPatientName.text.toString()
        val reason = binding.edtReason.text.toString().trim()

        // 2. Thực hiện kiểm tra theo thứ tự
        return when {
            // Kiểm tra đã chọn người khám chưa
            patientName == getString(R.string.choose_patient_default) || patientName.isEmpty() -> {
                showToast(getString(R.string.error_select_patient))
                false
            }
            // Kiểm tra lý do khám (bắt buộc)
            reason.isEmpty() -> {
                showToast(getString(R.string.error_enter_reason))
                false
            }
            // Kiểm tra ngày đã được chọn chưa
            selectedDate == null -> {
                showToast(getString(R.string.error_select_date))
                false
            }
            // Kiểm tra giờ (phải là giờ còn khả dụng và đã được chọn)
            selectedTime == null || !selectedTime.isAvailable -> {
                showToast(getString(R.string.error_select_time))
                false
            }
            else -> true
        }
    }

    // Hàm helper để hiện Toast nhanh
    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
