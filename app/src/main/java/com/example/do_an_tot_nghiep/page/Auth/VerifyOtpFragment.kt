package com.example.do_an_tot_nghiep.page.Auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.do_an_tot_nghiep.databinding.FragmentVerifyOtpBinding
import kotlinx.coroutines.launch
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.container.sendOTPReq

class VerifyOtpFragment : Fragment() {
    private var _binding: FragmentVerifyOtpBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RegisterViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentVerifyOtpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Hiển thị số điện thoại đã nhập từ bước trước
        binding.tvOtpDesc.text = "Mã xác nhận đã được gửi vào số: ${viewModel.phoneNumber.value}"

        binding.btnVerify.setOnClickListener {
            val otp = binding.etOtp.text.toString().trim()
            if (otp.length < 6) {
                binding.etOtp.error = "Vui lòng nhập đủ 6 số"
                return@setOnClickListener
            }
            viewModel.verifyOTP(otp, purpose = viewModel.purpose.value)
        }

        binding.tvResend.setOnClickListener {
            val phone = viewModel.phoneNumber.value
            val purpose = viewModel.purpose.value
            if (phone.isNotEmpty()) {
                viewModel.sendOTP(sendOTPReq(phone, purpose))
                // startCountdown() đã được gọi trong viewModel.sendOTP thành công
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

        //  Theo dõi bộ đếm ngược
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.timerSeconds.collect { seconds ->
                val minutes = seconds / 60
                val remainingSeconds = seconds % 60
                binding.tvTimer.text = String.format("Có hiệu lực trong %02d:%02d", minutes, remainingSeconds)
            }
        }

        // Theo dõi trạng thái nút Gửi lại
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.canResend.collect { canResend ->
                binding.tvResend.isEnabled = canResend
                if (canResend) {
                    binding.tvResend.setTextColor(ContextCompat.getColor(requireContext(), R.color.main))
                    binding.tvResend.text = "Gửi lại mã ngay"
                } else {
                    binding.tvResend.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_gray))
                    binding.tvResend.text = "Gửi lại mã (đang chờ)"
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isOtpVerified.collect { isOtpVerified ->
                if (isOtpVerified) {
                    findNavController().navigate(R.id.action_verifyOtp_to_setPassword)
                }
            }
        }

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}