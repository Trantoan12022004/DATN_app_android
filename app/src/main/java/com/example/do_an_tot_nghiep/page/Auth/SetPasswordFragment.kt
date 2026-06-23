package com.example.do_an_tot_nghiep.page.Auth

import android.content.Intent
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
import com.example.do_an_tot_nghiep.databinding.FragmentSetPasswordBinding
import kotlinx.coroutines.launch

class SetPasswordFragment : Fragment() {
    private var _binding: FragmentSetPasswordBinding? = null
    private val binding get() = _binding!!

    // Sử dụng activityViewModels để dùng chung dữ liệu với EnterPhone/VerifyOtp
    private val viewModel: RegisterViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSetPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        val purpose = viewModel.purpose.value

        binding.btnConfirmPass.setOnClickListener {
            val pass = binding.etPass.text.toString().trim()
            val rePass = binding.etRePass.text.toString().trim()

            if (validatePasswords(pass, rePass)) {
                viewModel.setPasswordApi(pass)
            }
        }

        // Theo dõi thông báo từ server (Toast)
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.message.collect { msg ->
                msg?.let {
                    Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                    viewModel.clearMessage()
                }
            }
        }

        // Theo dõi trạng thái đặt mật khẩu thành công để chuyển màn hình
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isPasswordSet.collect { isSuccess ->
                if (isSuccess) {

                    if (purpose == "FORGOT_PASSWORD"){
                        Toast.makeText(context, "Bạn đổi mật khẩu thành công vui lòng đăng nhập", Toast.LENGTH_LONG).show()
                        val intent = Intent(requireActivity(), LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                    }
                    else{
                        findNavController().navigate(R.id.action_setPassword_to_updateProfile)
                    }
                }
            }
        }

        // Theo dõi Loading (tùy chọn: có thể ẩn/hiện ProgressBar)
    }

    private fun validatePasswords(pass: String, rePass: String): Boolean {
        if (pass.length < 6) {
            binding.tilPass.error = "Mật khẩu phải có ít nhất 6 ký tự"
            return false
        }
        if (pass != rePass) {
            binding.tilRePass.error = "Mật khẩu nhập lại không khớp"
            return false
        }
        binding.tilPass.error = null
        binding.tilRePass.error = null
        return true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}