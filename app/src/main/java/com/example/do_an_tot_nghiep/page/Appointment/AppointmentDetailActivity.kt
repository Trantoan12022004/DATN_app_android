package com.example.do_an_tot_nghiep.page.Appointment

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.launch
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.databinding.ActivityAppointmentDetailBinding
import com.example.do_an_tot_nghiep.helper.SessionManager
import com.example.do_an_tot_nghiep.model.Appointments
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.google.android.material.bottomsheet.BottomSheetDialog
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import com.example.do_an_tot_nghiep.MainActivity
import com.example.do_an_tot_nghiep.databinding.LayoutBottomSheetCancelBinding
import com.example.do_an_tot_nghiep.page.Profile.MedicalResultActivity


class AppointmentDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAppointmentDetailBinding
    private val viewModel: AppointmentViewModel by viewModels()

    private lateinit var sessionManager: SessionManager // Thêm khai báo này

    private var currentAppointment : Appointments? = null


    private val editAppointmentLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            // Nếu AppointmentActivity trả về RESULT_OK, gọi API lấy dữ liệu mới ngay lập tức
            val userId = sessionManager.getUserId()
            lifecycleScope.launch {
                viewModel.fetchAppointments(userId)
            }
            Toast.makeText(this, "Đã cập nhật dữ liệu mới", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAppointmentDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        sessionManager = SessionManager(this)
        setupAction()
        observeData()
    }

    private fun setupAction() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnCancel.setOnClickListener {
            currentAppointment?.let { showCancelBottomSheet(it) }
        }

        binding.btnEdit.setOnClickListener {
            currentAppointment?.let { appointment ->
                val intent = Intent(this, AppointmentActivity::class.java).apply {
                    putExtra("EDIT_APPOINTMENT_DATA", appointment)
                }
                editAppointmentLauncher.launch(intent) // Dùng launcher thay vì startActivity
            }
        }
    }

    private fun showCancelBottomSheet(item: Appointments) {
        val dialog = BottomSheetDialog(this)
        // Sử dụng ViewBinding cho BottomSheet
        val sheetBinding = LayoutBottomSheetCancelBinding.inflate(layoutInflater)
        dialog.setContentView(sheetBinding.root)

        sheetBinding.apply {
            tvWarning.text = "Lịch hẹn của bạn diễn ra lúc ${item.time} ngày ${item.day}/${item.month}. Bạn chắc chắn muốn hủy lịch hẹn này?"

            btnClose.setOnClickListener { dialog.dismiss() }
            btnExit.setOnClickListener { dialog.dismiss() }

            btnConfirm.setOnClickListener {
                val selectedId = rgReasons.checkedRadioButtonId
                if (selectedId == -1) {
                    Toast.makeText(this@AppointmentDetailActivity, "Vui lòng chọn lý do hủy", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val radioButton = root.findViewById<RadioButton>(selectedId)
                val reason = radioButton.text.toString()

                viewModel.cancelAppointment(item.id.toInt(), reason)
                dialog.dismiss()
            }
        }
        dialog.show()
    }
    private fun observeData() {
        val appointmentId = intent.getStringExtra("APPOINTMENT_ID") ?: return
        val userId = sessionManager.getUserId()
        viewModel.startPolling(userId)

        lifecycleScope.launch {
            // Quan sát danh sách lịch hẹn
            launch {
                viewModel.appointmentList.collectLatest { list ->
                    val item = list.find { it.id == appointmentId }
                    item?.let {
                        currentAppointment = it

                        Log.d("DEBUG_APPOINTMENT", currentAppointment.toString())
                        bindData(it)
                    }
                }
            }

            // Quan sát trạng thái hủy thành công
            launch {
                viewModel.cancelSuccess.collectLatest { success ->
                    if (success == true) {
                        showSuccessNotification()
                        viewModel.resetCancelStatus()
                    } else if (success == false) {
                        Toast.makeText(this@AppointmentDetailActivity, "Hủy lịch thất bại, vui lòng thử lại", Toast.LENGTH_SHORT).show()
                        viewModel.resetCancelStatus()
                    }
                }
            }
        }
    }

    // 3. Hàm hiển thị thông báo push-down và chuyển về Home
    private fun showSuccessNotification() {
        binding.layoutNotification.apply {
            visibility = View.VISIBLE
            alpha = 0f
            translationY = -100f

            // Hiệu ứng đẩy xuống
            animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(500)
                .withEndAction {
                    // Đợi 1.5 giây rồi chuyển về Home
                    postDelayed({
                        val intent = Intent(
                            this@AppointmentDetailActivity,
                            MainActivity::class.java
                        ).apply {
                            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            putExtra("NAVIGATE_TO", R.id.navigation_home) // ID của tab Home
                        }
                        startActivity(intent)
                        finish()
                    }, 500)
                }
                .start()
        }
    }
//    private fun observeData() {
//        val appointmentId = intent.getStringExtra("APPOINTMENT_ID") ?: return
//        Log.d("DEBUG_APPOINTMENT", "appointmentId: $appointmentId")
//
//        // Kích hoạt lấy dữ liệu từ server
//        val userId = sessionManager.getUserId()
//        viewModel.startPolling(userId)
//
//        lifecycleScope.launch {
//            viewModel.appointmentList.collectLatest { list ->
//                // Khi dữ liệu được tải về, list sẽ không còn rỗng và tìm thấy item
//                val item = list.find { it.id == appointmentId }
//                Log.d("DEBUG_APPOINTMENT", "appointmentDetail: $item")
//                item?.let { bindData(it) }
//            }
//        }
//    }

    private fun bindData(item: Appointments) {
        binding.apply {
            tvName.text = "Họ tên: ${item.name}"
            tvPhone.text = "SĐT liên hệ: ${item.phoneNumber}"
            tvAddress.text = "Địa chỉ lấy mẫu: ${item.address}"
            tvTag.text = item.patientTag
            tvReason.text = "Lý do: ${item.serviceName}"

            // Cập nhật Timeline dựa trên status
            val timeline = layoutTimeline
            timeline.tvStatusTitle.text = item.status

            when (item.status) {
                "Đã xác nhận" -> {
                    timeline.tvResultStatus.setTextColor(getColor(R.color.blue_primary))
                    timeline.tvStatusDesc.text = "Bạn vui lòng chú ý lịch hẹn và thông báo để đến đúng giờ"
                }

                "Đang thực hiện" -> {
                    timeline.tvResultStatus.setTextColor(getColor(R.color.blue_primary))
                    timeline.tvStatusDesc.text = "Lịch hẹn đang được thực hiện"
                    btnCancel.visibility = View.GONE
                    btnEdit.visibility = View.GONE
                }

                "Hoàn thành" -> {
                    btnEdit.visibility = View.GONE
                    timeline.dot2.setImageResource(R.drawable.ic_dot_blue)
                    timeline.tvResultStatus.text = "Đã có kết quả. Nhấn để xem"
                    timeline.tvResultStatus.setTextColor(getColor(R.color.blue_primary))
                    timeline.tvResultStatus.setOnClickListener {
                        Log.d("DEBUG_MEDICAL1", item.toString())

                            val medicalRecordId = item.medicalRecordId
                        if (medicalRecordId != null) {
                            val intent = Intent(
                                this@AppointmentDetailActivity,
                                MedicalResultActivity::class.java
                            ).apply {

                                putExtra("EXTRA_MEDICAL_RECORD_ID", medicalRecordId)

                            }

                            startActivity(intent)

                        } else {
                            Toast.makeText(
                                this@AppointmentDetailActivity,
                                "Dữ liệu kết quả đang được tải, vui lòng thử lại sau",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    timeline.tvStatusDesc.text = "Bạn vui lòng chọn xem phần kết quả ở phía duới"
                    btnCancel.visibility = View.GONE
                }
                "Đã hủy" -> {
                    btnEdit.visibility = View.GONE
                    timeline.cardStatus.setCardBackgroundColor(getColor(R.color.text_gray))
                    timeline.tvStatusDesc.text = "Lịch hẹn này đã bị hủy."
                    btnCancel.visibility = View.GONE
                }
                else -> {
                    // Mặc định là Chờ xác nhận / Đang thực hiện
                }
            }
        }
    }
}
