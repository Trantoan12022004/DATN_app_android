package com.example.do_an_tot_nghiep.page.Profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.do_an_tot_nghiep.adapter.MedicalHistoryAdapter
import com.example.do_an_tot_nghiep.databinding.FragmentMedicalHistoryBinding
import com.example.do_an_tot_nghiep.helper.Helper.formatDob
import kotlinx.coroutines.launch

class MedicalHistoryFragment : Fragment() {

    private var _binding: FragmentMedicalHistoryBinding? = null
    private val binding get() = _binding!!
    private var userId: Int = 1
    // 1. Khởi tạo ViewModel (sử dụng chung logic với Profile)
    private val viewModel: ProfileViewModel by viewModels()

    // 2. Khai báo Adapter
    private lateinit var historyAdapter: MedicalHistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMedicalHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()
        arguments?.let {
            userId = it.getInt(ARG_USER_ID, 1)
        }
        // 3. Load dữ liệu (Ví dụ userId = 1, bạn có thể thay đổi linh hoạt).
        viewModel.loadProfile(userId)
    }

    private fun setupRecyclerView() {
        historyAdapter = MedicalHistoryAdapter(emptyList()) { record ->
            // Xử lý khi click vào một bản ghi (ví dụ: mở màn hình chi tiết)

            val intent = Intent(requireContext(), MedicalResultActivity::class.java).apply {
                putExtra("EXTRA_MEDICAL_RECORD_ID", record.id)
                // Lấy tên và ngày sinh từ profile hiện tại trong ViewModel
                putExtra("EXTRA_PATIENT_NAME", viewModel.profile.value?.fullName)
                putExtra("EXTRA_PATIENT_DOB", viewModel.profile.value?.birthDate)
            }
            startActivity(intent)
        }

        binding.rvMedicalHistory.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = historyAdapter
        }
    }

    private fun observeViewModel() {
        // Lắng nghe dữ liệu profile từ ViewModel
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.profile.collect { profile ->
                profile?.let {
                    // Cập nhật thông tin header
                    binding.tvPatientName.text = "Khách hàng: ${it.fullName}"
                    binding.tvPatientDOB.text = "Ngày sinh: ${formatDob(it.birthDate)}"

                    // Cập nhật danh sách lịch sử vào RecyclerView
                    historyAdapter.updateData(it.medicalRecords)
                }
            }
        }

        // Lắng nghe trạng thái loading
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                // Hiển thị ProgressBar nếu cần
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_USER_ID = "user_id"

        @JvmStatic
        fun newInstance(userId: Int) = MedicalHistoryFragment().apply {
            arguments = Bundle().apply {
                putInt(ARG_USER_ID, userId)
            }
        }
    }
}