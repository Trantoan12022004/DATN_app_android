package com.example.do_an_tot_nghiep.page.Profile

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.adapter.MedicalResultPagerAdapter
import com.example.do_an_tot_nghiep.databinding.ActivityMedicalResultBinding
import com.example.do_an_tot_nghiep.helper.Helper.formatDob
import com.example.do_an_tot_nghiep.helper.SessionManager
import com.example.do_an_tot_nghiep.model.MedicalRecord
import com.example.do_an_tot_nghiep.page.Appointment.AppointmentViewModel
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch
import kotlin.getValue

class MedicalResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMedicalResultBinding
    private var medicalRecord : MedicalRecord? = null
    private lateinit var sessionManager: SessionManager

    private val viewModel: ProfileViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMedicalResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Nhận dữ liệu từ Intent TRƯỚC
        val medicalRecordId = intent.getIntExtra("EXTRA_MEDICAL_RECORD_ID", -1)

        sessionManager = SessionManager(this)
        val patientName = sessionManager.getUserName()
        val patientDob = sessionManager.getUserDob()

        viewModel.loadMedicalRecord(medicalRecordId)
        // 2. Sau đó mới thiết lập UI
        setupViewPager()
        setupHeader(patientName, patientDob)
        setupActionButtons()
        observeData()

        binding.btnBack.setOnClickListener { finish() }
    }

    private fun observeData() {
        lifecycleScope.launch {
            viewModel.medicalRecord.collect { record ->
                record?.let {
                    medicalRecord = it
                    setupViewPager()
                    setupHeader(sessionManager.getUserName(), sessionManager.getUserDob())
                }
            }
        }
    }

    private fun setupHeader(name: String?, dob: String?) {
        medicalRecord?.let {
            binding.tvTitle.text = "Kết quả khám ${formatDob(it.visitDate)}"
            binding.tvSID.text = "#SID: ${it.sid}"
        }
        binding.tvName.text = "Khách hàng: $name"
        binding.tvDob.text = "Ngày sinh: ${formatDob(dob)}"
    }



//    historyAdapter = MedicalHistoryAdapter(emptyList()) { record ->
//        // Xử lý khi click vào một bản ghi (ví dụ: mở màn hình chi tiết)
//
//        val intent = Intent(requireContext(), MedicalResultActivity::class.java).apply {
//            putExtra("EXTRA_MEDICAL_RECORD", record)
//            // Lấy tên và ngày sinh từ profile hiện tại trong ViewModel
//            putExtra("EXTRA_PATIENT_NAME", viewModel.profile.value?.fullName)
//            putExtra("EXTRA_PATIENT_DOB", viewModel.profile.value?.birthDate)
//        }
//        startActivity(intent)
//    }
    private fun setupActionButtons() {
        binding.btnRegisterResult.setOnClickListener {
            medicalRecord?.let { record ->
                val intent = Intent(this, RegisterResultActivity::class.java)
                intent.putExtra("EXTRA_MEDICAL_RECORD", record)
                startActivity(intent)
            }
        }
    }

    private fun setupRefreshButton() {
        binding.btnRefesh.setOnClickListener {
            if (binding.update.visibility == View.GONE) {
                binding.update.visibility = View.VISIBLE
                binding.update.alpha = 0f
                binding.update.animate().alpha(1f).setDuration(300).setListener(null)
            } else {
                binding.update.animate().alpha(0f).setDuration(300).withEndAction {
                    binding.update.visibility = View.GONE
                }
            }
        }
        binding.update.setOnClickListener {
            binding.update.visibility = View.GONE
        }
    }

    private fun setupViewPager() {
        // TRUYỀN THÊM medicalRecord vào constructor ở đây để sửa lỗi biên dịch
        val adapter = MedicalResultPagerAdapter(this, medicalRecord)
        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "KQ xét nghiệm"
                1 -> "KQ hình ảnh"
                else -> null
            }
        }.attach()
    }
}