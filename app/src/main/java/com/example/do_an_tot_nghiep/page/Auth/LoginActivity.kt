package com.example.do_an_tot_nghiep.page.Auth

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.do_an_tot_nghiep.MainActivity
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.databinding.ActivityLoginBinding
import com.example.do_an_tot_nghiep.helper.SessionManager
import kotlinx.coroutines.launch
import kotlin.getValue
import android.view.View
import androidx.core.widget.addTextChangedListener
import com.google.firebase.messaging.FirebaseMessaging

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()

    private var isPasswordVisible = false

    private lateinit var sessionManager: SessionManager
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)
    // 1. Kiểm tra session ngay lập tức
        if (sessionManager.isLoggedIn()) {
            navigateToMain()
            return
        }
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupListeners()
        setupObservers()


    }
    
    private fun setupListeners() {

//        CHUYỂN SANG MÀN ĐĂNG KÍ

        binding.tvRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            intent.putExtra("purpose", "REGISTER")
            startActivity(intent)
        }


        binding.tvForgotPassword.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            intent.putExtra("purpose", "FORGOT_PASSWORD")
            startActivity(intent)
        }
        // Toggle ẩn/hiện mật khẩu
        binding.ivTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                binding.etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                binding.ivTogglePassword.setImageResource(R.drawable.ic_eye_off) // Đảm bảo bạn có icon này
            } else {
                binding.etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                binding.ivTogglePassword.setImageResource(R.drawable.ic_eye)
            }
            binding.etPassword.setSelection(binding.etPassword.text.length)
        }

        binding.btnLogin.setOnClickListener {
            val phone = binding.etPhone.text.toString().trim()
            val pass = binding.etPassword.text.toString().trim()

            if (validateInput(phone, pass)) {
                viewModel.login(phone, pass)
            }
        }



        val savedPhone = sessionManager.getUserPhone()
        if (!savedPhone.isNullOrEmpty()) {
            binding.etPhone.setText(savedPhone)
        }

        binding.etPhone.addTextChangedListener { s ->
            binding.ivClearPhone.visibility = if (s.isNullOrEmpty()) View.GONE else View.VISIBLE
        }

        // Xử lý khi nhấn nút X
        binding.ivClearPhone.setOnClickListener {
            binding.etPhone.text?.clear()
            sessionManager.clearSavedPhone() // Xóa cả trong bộ nhớ SharedPreferences
            binding.ivClearPhone.visibility = View.GONE
        }
    }

    private fun validateInput(phone: String, pass: String): Boolean {
        if (phone.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập số điện thoại", Toast.LENGTH_SHORT).show()
            return false
        }
        if (pass.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mật khẩu", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.loginRes.collect { response ->
                response?.let {
                    // 2. Lưu thông tin vào SessionManager khi thành công
                    val profile = it.data1
                    Log.d("DEBUG_PROFILE", profile.toString())
                    sessionManager.saveLoginSession(
                        userId = profile.id,
                        phone = profile.phone ?: "",
                        fullName = profile.fullName,
                        avatarUrl = profile.avatarUrl, // Bổ sung dòng này
                        dob = profile.birthDate,
                        confirmedAppointments = profile.confirmedAppointments // Bổ sung dòng này (nếu có trong DTO)
                    )

                    Toast.makeText(this@LoginActivity, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()
                    try {
                        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val token = task.result
                                viewModel.registerFCMToken(profile.id, token)
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace() // Log lỗi nhưng không làm crash app
                    }
                    navigateToMain()
                    viewModel.clearLoginResponse()
                }
            }
        }

        // 3. Quan sát và hiển thị lỗi sai pass/phone
        lifecycleScope.launch {
            viewModel.errMessage.collect { msg ->
                msg?.let {
                    Toast.makeText(this@LoginActivity, it, Toast.LENGTH_LONG).show()
                }
            }
        }

        // 4. Quan sát loading để disable nút bấm
        lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                binding.btnLogin.isEnabled = !isLoading
                binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            }
        }
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtras(getIntent())
        startActivity(intent)
        finish()
    }


}