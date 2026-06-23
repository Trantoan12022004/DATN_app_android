package com.example.do_an_tot_nghiep.page.Profile

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.viewModels
import androidx.compose.ui.graphics.Color
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.databinding.DialogLogoutBinding
import com.example.do_an_tot_nghiep.databinding.FragmentProfileBinding
import com.example.do_an_tot_nghiep.helper.Helper.formatDob
import com.example.do_an_tot_nghiep.helper.Helper.formatGender
import com.example.do_an_tot_nghiep.helper.SessionManager
import com.example.do_an_tot_nghiep.page.Auth.LoginActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import kotlin.getValue

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProfileViewModel by viewModels()
    private val viewModel1: ChoosePeopleViewModel by viewModels()


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupOnClickListeners()
        observeViewModel()


    }

    private fun setupOnClickListeners() {
        // Sử dụng .root để truy cập vào CardView bên trong layout được include
        binding.btnProfile.root.setOnClickListener {
            val intent = Intent(requireContext(), ProfileActivity::class.java)
            startActivity(intent)
        }

        
        // Bạn có thể thêm cho các nút khác tương tự
        binding.btnFamily.root.setOnClickListener {
            val intent = Intent(requireContext(), ChoosePeopleActivity::class.java)
            startActivity(intent)
        }

        // Nút Đăng xuất
        binding.btnLogout.root.setOnClickListener {
            showLogoutConfirmationDialog()
        }

    }



    private fun observeViewModel() {


        val sessionManager = SessionManager(requireContext())
        val currentUserId = sessionManager.getUserId()

            viewModel.loadProfile(currentUserId)
            viewModel1.getFamilyMembers(currentUserId)


        // Sử dụng lifecycleScope để lắng nghe dữ liệu từ StateFlow
        lifecycleScope.launch {
            viewModel.profile.collect { profile ->

                Log.d("DEBUG_PROFILE", profile.toString())
                profile?.let {
                    // Cập nhật thông tin cơ bản
                    binding.tvUserName.setText(it.fullName)
                    binding.tvBirthDate.setText(formatDob(it.birthDate))


                    // Load ảnh đại diện bằng Glide
                    Glide.with(this@ProfileFragment)
                        .load(it.avatarUrl)
                        .placeholder(R.drawable.ic_avatar_man) // Ảnh mặc định
                        .into(binding.imgAvatar)
                }
            }
        }

        lifecycleScope.launch {
            viewModel1.familyMembers.collect { members ->
                val count = members?.size ?: 0
                binding.btnFamily.countFamily.text = "($count)"
            }
        }




    }
// ... trong class ProfileFragment ...

    private fun showLogoutConfirmationDialog() {
        val dialog = Dialog(requireContext())
        val dialogBinding = DialogLogoutBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        // Làm cho nền dialog trong suốt để bo góc hoạt động
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialog.show() // PHẢI gọi show() trước khi chỉnh kích thước

        // --- ĐOẠN CODE CHỈNH KÍCH THƯỚC NẰM Ở ĐÂY ---
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90).toInt(), // Chiếm 90% chiều rộng màn hình
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT     // Chiều cao tự co giãn
        )

        dialogBinding.btnConfirmLogout.setOnClickListener {
            dialog.dismiss()
            performLogout() // Hàm thực hiện xóa session và chuyển màn Login
        }

        dialogBinding.btnCancelLogout.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun performLogout() {
        // 1. Khởi tạo SessionManager và xóa dữ liệu
        val sessionManager = SessionManager(requireContext())
        sessionManager.logout()

        // 2. Điều hướng về LoginActivity
        val intent = Intent(requireContext(), LoginActivity::class.java)

        // 3. Xóa sạch Stack để không thể quay lại màn hình chính khi bấm Back
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        requireActivity().finish() // Đóng Activity hiện tại (MainActivity)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
