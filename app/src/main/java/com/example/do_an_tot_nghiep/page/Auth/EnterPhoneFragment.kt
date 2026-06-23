package com.example.do_an_tot_nghiep.page.Auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.container.sendOTPReq
import com.example.do_an_tot_nghiep.databinding.FragmentEnterPhoneBinding
import kotlinx.coroutines.launch

class EnterPhoneFragment : Fragment() {
    private var _binding: FragmentEnterPhoneBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RegisterViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEnterPhoneBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val purpose = requireActivity().intent.getStringExtra("purpose") ?: ""

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                binding.btnConfirm.isEnabled = !isLoading
                binding.btnConfirm.text = if (isLoading) "Đang gửi..." else getString(R.string.reg_confirm)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.message.collect { msg ->
                msg?.let {
                    Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                    viewModel.clearMessage() // Xóa message sau khi hiển thị
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isOtpSend.collect { isSend ->
                if (isSend) {
                    viewModel.resetOtpStatus() // Reset lại trạng thái
                    findNavController().navigate(R.id.action_enterPhone_to_verifyOtp)
                }
            }
        }

        // 4. Xử lý sự kiện bấm nút Xác nhận
        binding.btnConfirm.setOnClickListener {
            val phone = binding.etPhone.text.toString().trim()
            if (phone.isEmpty()) {
                binding.etPhone.error = "Vui lòng nhập số điện thoại"
                return@setOnClickListener
            }

            // Lưu SĐT vào ViewModel và gọi API
            viewModel.setPhoneNumber(phone)
            viewModel.setPurpose(purpose)
            viewModel.sendOTP(sendOTPReq(phone = phone, purpose = purpose))
        }

//        binding.btnBack.setOnClickListener {
//            findNavController().popBackStack()
//        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}