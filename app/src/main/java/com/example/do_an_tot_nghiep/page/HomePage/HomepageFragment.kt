package com.example.do_an_tot_nghiep.page.HomePage

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.viewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.CompositePageTransformer
import androidx.viewpager2.widget.MarginPageTransformer
import com.bumptech.glide.Glide
import com.example.do_an_tot_nghiep.MainActivity
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.adapter.BannerAdapter
import com.example.do_an_tot_nghiep.adapter.NewsAdapter
import com.example.do_an_tot_nghiep.adapter.ServiceAdapter
import com.example.do_an_tot_nghiep.databinding.FragmentHomepageBinding
import com.example.do_an_tot_nghiep.helper.SessionManager
import com.example.do_an_tot_nghiep.page.Appointment.AppointmentActivity
import com.example.do_an_tot_nghiep.page.Appointment.AppointmentDetailActivity
import com.example.do_an_tot_nghiep.page.Appointment.AppointmentViewModel
import com.example.do_an_tot_nghiep.page.Auth.LoginViewModel
import com.example.do_an_tot_nghiep.page.PackAge.ServiceDetailActivity
import com.example.do_an_tot_nghiep.page.Profile.MedicalResultActivity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Date
import android.provider.AlarmClock
import android.util.Log
import com.example.do_an_tot_nghiep.adapter.AppointmentQueueAdapter
import com.example.do_an_tot_nghiep.adapter.NearestAppointmentAdapter
import com.example.do_an_tot_nghiep.helper.Helper.formatQueueStatus
import com.example.do_an_tot_nghiep.helper.Helper.formatStatus
import com.example.do_an_tot_nghiep.page.Profile.ProfileViewModel
import com.example.do_an_tot_nghiep.page.Search.SearchActivity
import java.util.Calendar

class HomepageFragment : Fragment() {

    private var _binding: FragmentHomepageBinding? = null
    private val binding get() = _binding!!

    private lateinit var bannerAdapter: BannerAdapter
    private lateinit var serviceAdapter: ServiceAdapter
    private lateinit var newsAdapter: NewsAdapter
    // HomepageFragment.kt
    private lateinit var nearestAdapter: NearestAppointmentAdapter
    private lateinit var queueAdapter: AppointmentQueueAdapter // Thêm dòng này

    private val viewModel: HomePageViewModel by viewModels()
    private val viewModel1: AppointmentViewModel by viewModels()
    private val viewModel2: ProfileViewModel by viewModels()
    private var bannerScrollJob: Job? = null

    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomepageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())
        val fullName = sessionManager.getUserName()
        binding.txtUserName.text = "Chào, ${fullName ?: "Khách"}"
        val avatarUrl = sessionManager.getAvatarUrl()
        Glide.with(this@HomepageFragment)
            .load(avatarUrl)
            .placeholder(R.drawable.ic_avatar_man)
            .into(binding.imgAvatar)
        val userId = sessionManager.getUserId()
        Log.d("HomepageFragment", "userId retrieved: $userId")
        viewModel1.startPolling(userId)
        viewModel2.loadProfile(userId)
        setupAdapters()
        setupBannerConfig()
        setupRecyclerViews()
        observeViewModel()
        setupListeners()
        setupSwipeRefresh()
        observeAppointmentData() // Thêm dòng này
    }


    private fun updateAppointmentUI(showQueue: Boolean, hasData: Boolean) {
        if (!hasData) {
            binding.vpQueueAppointments.visibility = View.GONE
            binding.vpNearestAppointments.visibility = View.GONE
            binding.layoutEmptyAppointment.visibility = View.VISIBLE
            return
        }

        binding.layoutEmptyAppointment.visibility = View.GONE
        if (showQueue) {
            binding.vpQueueAppointments.visibility = View.VISIBLE
            binding.vpNearestAppointments.visibility = View.GONE
        } else {
            binding.vpQueueAppointments.visibility = View.GONE
            binding.vpNearestAppointments.visibility = View.VISIBLE
        }
    }



    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            // Lấy userId từ session
            val userId = sessionManager.getUserId()

            // Gọi lệnh tải dữ liệu từ server
            viewLifecycleOwner.lifecycleScope.launch {
                viewModel1.fetchAppointments(userId)
            }
        }
    }

    private fun observeAppointmentData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                // 1. Cập nhật số lượng lịch hẹn khi dữ liệu thay đổi
                launch {
                    viewModel1.badgeCounts.collect { counts ->
                        val confirmedCount = counts["Đã xác nhận"] ?: 0
                        binding.txtAppointmentStatus.text = if (confirmedCount > 0) {
                            "Bạn có $confirmedCount lịch hẹn đã xác nhận"
                        } else {
                            "Bạn không có lịch hẹn nào"
                        }
                    }
                }

                // 2. Tự động dừng vòng quay SwipeRefresh khi tải xong
                launch {
                    viewModel1.isLoading.collect { isLoading ->
                        binding.swipeRefreshLayout.isRefreshing = isLoading
                    }
                }

                // Tìm đoạn code này trong HomepageFragment.kt
                launch {
                    viewModel1.nearestAppointments.collect { list ->
                        val queueList = list.filter {
                            it.queueStatus == "IN_PROGRESS" || it.queueStatus == "PENDING" || it.queueStatus == "CONFIRMED"
                        }
                        val nearestList = list.filter {
                            it.status == "Đã xác nhận" && (it.queueStatus.isNullOrEmpty() || it.queueStatus == "null")
                        }

                        queueAdapter.updateData(queueList)
                        nearestAdapter.updateData(nearestList)

                        if (queueList.isNotEmpty() || nearestList.isNotEmpty()) {
                            binding.cgAppointmentTabs.visibility = View.VISIBLE

                            // LOGIC CHỌN TAB MẶC ĐỊNH & TỰ ĐỘNG CHUYỂN TAB
                            val isQueueSelected = binding.chipQueue.isChecked

                            if (queueList.isNotEmpty() && (isQueueSelected || !binding.chipNearest.isChecked)) {
                                // Nếu có dữ liệu Queue và đang chọn Queue (hoặc chưa chọn gì): Ưu tiên Queue
                                binding.chipQueue.isChecked = true
                                updateAppointmentUI(showQueue = true, hasData = true)
                            } else if (nearestList.isNotEmpty() && (binding.chipNearest.isChecked || queueList.isEmpty())) {
                                // Nếu có dữ liệu Nearest VÀ (đang chọn Nearest HOẶC Queue không có dữ liệu)
                                binding.chipNearest.isChecked = true
                                updateAppointmentUI(showQueue = false, hasData = true)
                            } else if (queueList.isNotEmpty()) {
                                // Fallback: Nếu vì lý do nào đó không rơi vào 2 case trên nhưng có Queue
                                binding.chipQueue.isChecked = true
                                updateAppointmentUI(showQueue = true, hasData = true)
                            }
                        } else {
                            binding.cgAppointmentTabs.visibility = View.GONE
                            updateAppointmentUI(showQueue = false, hasData = false)
                        }
                    }
                }
            }
        }
    }


    private fun setupListeners() {

        binding.chipQueue.setOnClickListener {
            val hasData = queueAdapter.itemCount > 0
            updateAppointmentUI(showQueue = true, hasData = hasData)
        }

        binding.chipNearest.setOnClickListener {
            val hasData = nearestAdapter.itemCount > 0
            updateAppointmentUI(showQueue = false, hasData = hasData)
        }
        // --- 1. Header Section ---
        binding.btnSearch.setOnClickListener {
             startActivity(Intent(context, SearchActivity::class.java))
        }

        binding.btnNotification.setOnClickListener {
            Toast.makeText(context, "Bạn không có thông báo mới", Toast.LENGTH_SHORT).show()
        }
        binding.imgAvatar.setOnClickListener {
            (activity as? MainActivity)?.navigateToTab(R.id.navigation_profile)
        }

        // --- 2. CTA Banner & Booking ---
        binding.btnBookNow.setOnClickListener {
            startActivity(Intent(context, AppointmentActivity::class.java))
        }

        // --- 3. Quick Services Section ---


        binding.layoutHistory.setOnClickListener {
            // Chuyển sang tab Lịch hẹn trên BottomNav
            (activity as? MainActivity)?.navigateToTab(R.id.navigation_appointment)        }

        binding.layoutHospital.setOnClickListener {
            startActivity(Intent(context, AppointmentActivity::class.java))
        }

        binding.layoutLab.setOnClickListener {
            Toast.makeText(context, "Tính năng BMI đang phát triển", Toast.LENGTH_SHORT).show()
        }

        // --- 4. BMI Section ---
//        binding.btnBmi.setOnClickListener {
//            Toast.makeText(context, "Tính năng BMI đang phát triển", Toast.LENGTH_SHORT).show()
//        }

        // --- 5. Services & News See More ---
//        binding.btnSeeMoreNews.setOnClickListener {
//            Toast.makeText(context, "Đang tải thêm tin tức...", Toast.LENGTH_SHORT).show()
//        }

        // Nút xem thêm dịch vụ
        binding.txtSeeMoreServices.setOnClickListener {
            (activity as? MainActivity)?.navigateToTab(R.id.navigation_package)
        }

        // Trong HomepageFragment.kt -> setupListeners()
        binding.btnNotification.setOnClickListener {
            findNavController().navigate(R.id.navigation_notifications)
        }
    }

    private fun setupAdapters() {

// Trong hàm setupAdapters()
        nearestAdapter = NearestAppointmentAdapter(emptyList(), { appointment ->
            // Detail click (đã có)
            val intent = Intent(requireContext(), AppointmentDetailActivity::class.java).apply {
                putExtra("APPOINTMENT_ID", appointment.id)
            }
            startActivity(intent)
        }, { appointment ->
//             Alarm click - Cập nhật logic này:
            val calendar = Calendar.getInstance()
            appointment.fullDate?.let { date ->
                calendar.time = date
                val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                    putExtra(AlarmClock.EXTRA_HOUR, calendar.get(Calendar.HOUR_OF_DAY))
                    putExtra(AlarmClock.EXTRA_MINUTES, calendar.get(Calendar.MINUTE))
                    putExtra(AlarmClock.EXTRA_MESSAGE, getString(R.string.alarm_message_prefix) + appointment.serviceName)
                    putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                }
                if (intent.resolveActivity(requireContext().packageManager) != null) {
                    startActivity(intent)
                } else {
                    Toast.makeText(context, getString(R.string.error_alarm_not_found), Toast.LENGTH_SHORT).show()
                }
            }
        })
        binding.vpNearestAppointments.adapter = nearestAdapter
        // Thêm hiệu ứng cho ViewPager nếu muốn
        binding.vpNearestAppointments.offscreenPageLimit = 3

        queueAdapter = AppointmentQueueAdapter(emptyList(), { appointment ->
            val intent = Intent(requireContext(), AppointmentDetailActivity::class.java).apply {
                putExtra("APPOINTMENT_ID", appointment.id)
            }
            startActivity(intent)
        }, { appointment ->
            // Logic đặt báo thức cho hàng chờ
        })
        binding.vpQueueAppointments.adapter = queueAdapter
        binding.vpQueueAppointments.offscreenPageLimit = 3

        bannerAdapter = BannerAdapter(emptyList()){ targetUrl ->
            if (targetUrl.isNotEmpty()) {
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                    startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(context, "Không thể mở liên kết", Toast.LENGTH_SHORT).show()
                }
            }

        }
        serviceAdapter = ServiceAdapter(emptyList()){serviceId ->
            val intent = Intent(context, ServiceDetailActivity::class.java)
            intent.putExtra("SERVICE_ID", serviceId)
            startActivity(intent)

        }
        newsAdapter = NewsAdapter(emptyList())

        binding.viewPagerBanner.adapter = bannerAdapter
        binding.rvServices.adapter = serviceAdapter
//        binding.rvNews.adapter = newsAdapter
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Cập nhật Banner
                launch {
                    viewModel.banners.collectLatest { banners ->
                        bannerAdapter.updateData(banners)
                        autoScrollBanner(banners.size)
                    }
                }

                // Cập nhật Services
                launch {
                    viewModel.services.collectLatest { services ->
                        serviceAdapter.updateData(services.take(4))
                    }
                }

                // Cập nhật News
                launch {
                    viewModel.newsList.collectLatest { newsList ->
                        newsAdapter.updateData(newsList)
                    }
                }

                launch {
                    viewModel2.medicalRecordNewId.collect { id ->
                        Log.d("DEBUG", "id = $id")
                        if (id != null) {
                            binding.layoutResult.setOnClickListener {
                                val intent = Intent(requireContext(), MedicalResultActivity::class.java)
                                intent.putExtra("EXTRA_MEDICAL_RECORD_ID", id)
                                startActivity(intent)
                            }
                        } else {
                            binding.layoutResult.setOnClickListener {
                                Toast.makeText(
                                    requireContext(),
                                    "Chưa có kết quả khám",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun setupBannerConfig() {
        val compositePageTransformer = CompositePageTransformer().apply {
            addTransformer(MarginPageTransformer(20))
            addTransformer { page, position ->
                val r = 1 - Math.abs(position)
                page.scaleY = 0.85f + r * 0.15f
            }
        }
        binding.viewPagerBanner.apply {
            setPageTransformer(compositePageTransformer)
            offscreenPageLimit = 3
            getChildAt(0).overScrollMode = View.OVER_SCROLL_NEVER
        }
    }

    private fun setupRecyclerViews() {
        binding.rvServices.layoutManager = GridLayoutManager(context, 2)
//        binding.rvNews.layoutManager = LinearLayoutManager(context)
    }

    private fun autoScrollBanner(size: Int) {
        bannerScrollJob?.cancel()// Thêm kiểm tra size ở đây
        if (size <= 0) return

        bannerScrollJob = viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (isActive) {
                    delay(3000)
                    if (_binding != null) {
                        val nextItem = (binding.viewPagerBanner.currentItem + 1) % size
                        binding.viewPagerBanner.setCurrentItem(nextItem, true)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Cập nhật lại dữ liệu ngay lập tức khi quay lại màn hình
        val userId = sessionManager.getUserId()
        if (userId != -1) {
            viewLifecycleOwner.lifecycleScope.launch {
                viewModel1.fetchAppointments(userId)
                viewModel2.loadProfile(userId)
            }
        }
    }

    override fun onDestroyView() {
        bannerScrollJob?.cancel()
        _binding = null
        super.onDestroyView()
    }
}
