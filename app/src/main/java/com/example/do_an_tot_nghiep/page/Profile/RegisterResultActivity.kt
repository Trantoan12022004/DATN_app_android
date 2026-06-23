package com.example.do_an_tot_nghiep.page.Profile

import android.app.Dialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.adapter.DateAdapter
import com.example.do_an_tot_nghiep.adapter.TimeAdapter
import com.example.do_an_tot_nghiep.container.SupportReq
import com.example.do_an_tot_nghiep.databinding.ActivityRegisterResultBinding
import com.example.do_an_tot_nghiep.databinding.DialogSupportSuccessBinding
import com.example.do_an_tot_nghiep.helper.SessionManager
import com.example.do_an_tot_nghiep.model.MedicalRecord
import com.example.do_an_tot_nghiep.page.Appointment.AppointmentViewModel
import com.example.do_an_tot_nghiep.page.Support.SupportViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.TimeZone

class RegisterResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterResultBinding
    private val viewModel: AppointmentViewModel by viewModels()

    private val supportViewModel: SupportViewModel by viewModels()
    private val dateAdapter = DateAdapter { viewModel.updateSelectedDate(it) }
    private val timeAdapter = TimeAdapter { viewModel.updateSelectedTime(it) }
    private var medicalRecord: MedicalRecord? = null
    private var userId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            // Sử dụng giá trị lớn nhất giữa lề hệ thống và chiều cao bàn phím
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                maxOf(systemBars.bottom, ime.bottom)
            )
            insets
        }

        // Nhận dữ liệu từ intent
        medicalRecord = intent.getSerializableExtra("EXTRA_MEDICAL_RECORD") as? MedicalRecord

        setupUI()
        setupRecyclerViews()
        setupObservers()
        setupListeners()

        // Khởi tạo dữ liệu giờ mặc định (Ca sáng)
        val key = getCurrentTimeSlotKeyGMT7()
        viewModel.generateTimes(key)
        val sessionManager = SessionManager(this)
        userId = sessionManager.getUserId()
        val currentName = sessionManager.getUserName()
        val currentPhone = sessionManager.getUserPhone()
        binding.tvName.text = currentName
        binding.tvPhone.text = currentPhone

    }

    private fun getCurrentTimeSlotKeyGMT7(): String {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("GMT+7"))
        val hour = calendar.get(Calendar.HOUR_OF_DAY)

        return when (hour) {
            in 0..11 -> "MORNING"
            in 12..17 -> "AFTERNOON"
            else -> "EVENING"
        }
    }

    private fun setupUI() {
        medicalRecord?.let {
            binding.tvSID.text = "#SID: ${it.sid}"
        }
    }

    private fun setupListeners() {

        binding.btnSubmit.setOnClickListener {
            val description = binding.edtReason.text.toString().trim()
            if (description.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập mô tả chi tiết", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val selectedDate = viewModel.availableDates.value.find { it.isSelected }
            val selectedTime = viewModel.availableTimes.value.find { it.isSelected }

            if (selectedDate == null || selectedTime == null) {
                Toast.makeText(this, "Vui lòng chọn ngày và giờ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

                // Bước 2: Sau khi có URL ảnh, tạo request gửi lên server
                val request = SupportReq(
                    userId = userId,
                    type = "RESULT", // DISEASE, PRODUCT_SERVICE...
                    description = description,
                    medicalRecordId = medicalRecord?.id,
                    scheduledDate = SimpleDateFormat("yyyy-MM-dd").format(selectedDate!!.fullDate),
                    timeSlot = selectedTime!!.time
                )

            Log.d("DEBUG_REQUEST", request.toString())
                supportViewModel.submitSupport(request)
        }
        binding.btnBack.setOnClickListener { finish() }

        // Xử lý chọn ca khám
        binding.toggleGroupShift.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.btnMorning -> viewModel.generateTimes("MORNING")
                    R.id.btnAfternoon -> viewModel.generateTimes("AFTERNOON")
                    R.id.btnEvening -> viewModel.generateTimes("EVENING")
                }
            }
        }
    }

    private fun setupObservers() {
        // Quan sát danh sách ngày
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.availableDates.collect { dateAdapter.setData(it) }
            }
        }
        // Quan sát danh sách giờ
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.availableTimes.collect { timeAdapter.setData(it) }
            }
        }

//        // --- BỔ SUNG: Quan sát trạng thái gửi yêu cầu ---
//        lifecycleScope.launch {
//            repeatOnLifecycle(Lifecycle.State.STARTED) {
//                supportViewModel.submitSuccess.collect { success ->
//                    success?.let {
//                        if (it) {
//                            Toast.makeText(this@RegisterResultActivity, "Gửi yêu cầu thành công!", Toast.LENGTH_SHORT).show()
//                            finish() // Đóng màn hình sau khi thành công
//                        } else {
//                            Toast.makeText(this@RegisterResultActivity, "Gửi yêu cầu thất bại. Vui lòng thử lại.", Toast.LENGTH_SHORT).show()
//                        }
//                    }
//                }
//            }
//        }

        // Quan sát kết quả gửi yêu cầu hỗ trợ (GIỮ LẠI CÁI NÀY VÀ XÓA CÁI Ở TRÊN)
        lifecycleScope.launch {
            supportViewModel.submitSuccess.collect { success ->
                if (success == true) {
                    resetForm()
                    showConfirmDialog()
                } else if (success == false) {
                }
            }
        }

        lifecycleScope.launch {
            supportViewModel.isLoading.collectLatest { isLoading ->
                binding.btnSubmit.isEnabled = !isLoading

                binding.btnSubmit.text = if (isLoading) {
                    "Đang gửi dữ liệu..."
                } else {
                    "Gửi tư vấn"
                }

                binding.btnSubmit.alpha = if (isLoading) 0.6f else 1f
            }
        }
    }

    private fun resetForm() {
//        // 1. Xóa nội dung nhập liệu
        binding.edtReason.text?.clear()
//
//        // 2. Reset chuyên khoa về mặc định
//        binding.textView4.text = ""
//
//        // 3. Xóa danh sách ảnh đã chọn
//        selectedImages.clear()
//        imageAdapter.notifyDataSetChanged()
//
//        // 4. Cập nhật lại ẩn hiện của tiêu đề ảnh
//        updateImageVisibility()
//
//        // 5. (Tùy chọn) Reset người thân về mặc định nếu cần
//        // viewModel.setSelectedMember(null)
    }


    private fun showConfirmDialog() {
        val dialog = Dialog(this)
        val dialogBinding = DialogSupportSuccessBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        // Làm cho nền dialog trong suốt để bo góc hoạt động
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialog.show() // PHẢI gọi show() trước khi chỉnh kích thước

        // --- ĐOẠN CODE CHỈNH KÍCH THƯỚC NẰM Ở ĐÂY ---
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90).toInt(), // Chiếm 90% chiều rộng màn hình
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT     // Chiều cao tự co giãn
        )

        dialogBinding.btnClose.setOnClickListener {
            dialog.dismiss()
            supportViewModel.resetSubmitStatus()
        }
        // Làm cho nền dialog trong suốt để bo góc hoạt động
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialog.show()

    }

    private fun setupRecyclerViews() {
        binding.rvDates.adapter = dateAdapter
        binding.rvTimes.apply {
            adapter = timeAdapter
            layoutManager = GridLayoutManager(this@RegisterResultActivity, 3)
        }
    }
}