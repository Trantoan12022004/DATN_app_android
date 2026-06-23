package com.example.do_an_tot_nghiep.page.Profile

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.adapter.ProfilePagerAdapter
import com.example.do_an_tot_nghiep.databinding.ActivityProfileBinding
import com.example.do_an_tot_nghiep.helper.SessionManager
import com.google.android.material.tabs.TabLayoutMediator

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private var userId: Int = 1 // Mặc định là 1 nếu không có dữ liệu truyền vào

    private var isAddMode: Boolean = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Khởi tạo ViewBinding
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Xử lý WindowInsets để tránh bị lẹm vào status bar/navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime()) // Lấy thông tin bàn phím

            // Sử dụng maxOf để lấy giá trị lớn nhất giữa thanh điều hướng và bàn phím
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                maxOf(systemBars.bottom, ime.bottom)
            )
            insets
        }

        val sessionManager = SessionManager(this)
        val currentUserId = sessionManager.getUserId()

        isAddMode = intent.getBooleanExtra("IS_ADD_MODE", false)

        val userIdFromFamily = intent.getIntExtra("USER_ID", -1)

        userId = if (userIdFromFamily != -1) {
            userIdFromFamily
        } else {
            currentUserId
        }

        setupViewPager()
        setupListeners()
        val selectedTab = intent.getIntExtra("SELECT_TAB", 0)
        val userId = intent.getIntExtra("USER_ID", 0)
        if (selectedTab != 0) {
            binding.viewPager.post { // Dùng post để đảm bảo ViewPager đã load xong adapter
                binding.viewPager.setCurrentItem(selectedTab, false)
            }
        }
    }

    private fun setupViewPager() {
        // Khởi tạo Adapter
        val adapter = ProfilePagerAdapter(this, userId, isAddMode)
        binding.viewPager.adapter = adapter

        // Kết nối TabLayout và ViewPager2
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> getString(R.string.profile_info)
                1 -> getString(R.string.medical_history)
                else -> null
            }
        }.attach()
    }

    private fun setupListeners() {
        // Xử lý nút quay lại
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }
}