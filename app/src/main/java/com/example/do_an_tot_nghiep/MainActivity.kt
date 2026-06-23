package com.example.do_an_tot_nghiep

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import androidx.transition.Visibility
import com.example.do_an_tot_nghiep.databinding.ActivityMainBinding
import com.example.do_an_tot_nghiep.page.Appointment.AppointmentActivity
import com.example.do_an_tot_nghiep.page.Appointment.AppointmentDetailActivity
import com.example.do_an_tot_nghiep.page.Support.SupportActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isMenuOpen = false
    private var isMenuOpen1 = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
        // 1. Tìm NavHostFragment
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment

        // 2. Lấy NavController
        val navController = navHostFragment.navController

        // 3. Kết nối BottomNavigationView với NavController
        binding.bottomNav.setupWithNavController(navController)

        binding.fabBooking.setOnClickListener {
            toggleBookingMenu()
        }

        // Đóng menu khi bấm vào lớp phủ mờ
        binding.viewDimBackground.setOnClickListener {
            toggleBookingMenu()
        }
        binding.viewDimBackground1.setOnClickListener {
            toggleSupportMenu()
        }

        // Xử lý click item
        binding.btnBookAtHospital.setOnClickListener {
            // Chuyển Fragment đặt lịch tại viện
            val intent = Intent(this, AppointmentActivity::class.java)
            startActivity(intent)
            toggleBookingMenu() // Đóng menu sau khi chọn
        }

        binding.btnSupportIcon.setOnClickListener {
            toggleSupportMenu()
        }

        binding.supportMenu.cardHotline.setOnClickListener {
            val phoneNumber = "19001000"

            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$phoneNumber")
            }

            startActivity(intent)
        }

        binding.supportMenu.cardMessenger.setOnClickListener {
            val url = "https://www.facebook.com/messages/t/314059678765252"

            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(url)
            }

            startActivity(intent)
        }

        binding.supportMenu.cardAiSupport.setOnClickListener {
            val intent = Intent(this, SupportActivity::class.java)
            startActivity(intent)
            toggleSupportMenu()
        }

        handleNavigation(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNavigation(intent)
    }

    private fun toggleBookingMenu() {
        if (!isMenuOpen) {
            // Mở menu
            binding.viewDimBackground.visibility = View.VISIBLE
            binding.layoutBookingMenu.visibility = View.VISIBLE

            // Animation (Tùy chọn)
            binding.layoutBookingMenu.alpha = 0f
            binding.layoutBookingMenu.translationY = 50f
            binding.layoutBookingMenu.animate().alpha(1f).translationY(0f).setDuration(200).start()

            binding.fabBooking.setImageResource(R.drawable.ic_close) // Đổi icon sang dấu X
            isMenuOpen = true
        } else {
            // Đóng menu
            binding.viewDimBackground.visibility = View.GONE
            binding.layoutBookingMenu.visibility = View.GONE
            binding.fabBooking.setImageResource(R.drawable.ic_add) // Đổi lại dấu cộng
            isMenuOpen = false
        }
    }

    private fun toggleSupportMenu(){
        if (!isMenuOpen1) {
            // Mở menu
            binding.viewDimBackground1.visibility = View.VISIBLE
            binding.layoutSupportMenuContainer.visibility = View.VISIBLE

            // Animation (Tùy chọn)
            binding.layoutSupportMenuContainer.alpha = 0f
            binding.layoutSupportMenuContainer.translationY = 50f
            binding.layoutSupportMenuContainer.animate().alpha(1f).translationY(0f).setDuration(200).start()

            binding.btnSupportIcon.setImageResource(R.drawable.ic_close) // Đổi icon sang dấu X
            isMenuOpen1 = true
        } else {
            // Đóng menu
            binding.viewDimBackground1.visibility = View.GONE
            binding.layoutSupportMenuContainer.visibility = View.GONE
            binding.btnSupportIcon.setImageResource(R.drawable.ic_support) // Đổi lại dấu cộng
            isMenuOpen1 = false
        }
    }

// Trong MainActivity.kt
fun navigateToTab(navId: Int) {
    binding.bottomNav.selectedItemId = navId
}
    private fun handleNavigation(intent: Intent?) {

        // 1. Kiểm tra chuyển hướng đến chi tiết lịch hẹn (từ dữ liệu FCM)
        // Kiểm tra cả 2 trường hợp key thường gặp: lowercase (từ Server) và uppercase (từ NotificationHelper)
        val appointmentId = intent?.getStringExtra("appointmentId") ?: intent?.getStringExtra("APPOINTMENT_ID")

        if (!appointmentId.isNullOrEmpty()) {
            val detailIntent = Intent(this, AppointmentDetailActivity::class.java).apply {
                putExtra("APPOINTMENT_ID", appointmentId)
            }
            startActivity(detailIntent)

            // Xóa extras để tránh việc bị điều hướng lại khi xoay màn hình (re-creation)
            intent?.removeExtra("appointmentId")
            intent?.removeExtra("APPOINTMENT_ID")
            return // Thoát sớm nếu đã xử lý điều hướng chuyên sâu
        }


        val navId = intent?.getIntExtra("NAVIGATE_TO", -1) ?: -1
        if (navId != -1) {
            binding.bottomNav.selectedItemId = navId

            // Xóa extra để tránh việc bị điều hướng lại khi xoay màn hình
            intent?.removeExtra("NAVIGATE_TO")
        }
    }
}