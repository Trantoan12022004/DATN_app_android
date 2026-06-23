package com.example.do_an_tot_nghiep.page.Appointment
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.text.color
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.example.do_an_tot_nghiep.adapter.AppointmentPagerAdapter
import com.example.do_an_tot_nghiep.databinding.FragmentAppointmentBinding
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.helper.SessionManager


class AppointmentFragment : Fragment() {
    private var _binding: FragmentAppointmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AppointmentViewModel by activityViewModels()
    private lateinit var sessionManager: SessionManager
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentAppointmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAppointmentBinding.bind(view)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        sessionManager = SessionManager(requireContext())
        val userId = sessionManager.getUserId()
        viewModel.startPolling(userId)

        val titles = viewModel.titles
        val pagerAdapter = AppointmentPagerAdapter(this, titles)
        binding.viewPager.adapter = pagerAdapter


//        Setup TabLayout with ViewPager2 using TabLayoutMediator
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = titles[position]
        }.attach()

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.badgeCounts.collect { counts ->
                titles.forEachIndexed { index, status ->
                    val count = counts[status] ?: 0
                    val tab = binding.tabLayout.getTabAt(index)
                    val badge = tab?.getOrCreateBadge()
                    badge?.apply {
                        number = count
                        backgroundColor = ContextCompat.getColor(requireContext(), R.color.red)

                    }
                }
            }
        }
        setupSwipeRefresh()




    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            // Lấy userId từ session
            val userId = sessionManager.getUserId()

            // Gọi lệnh tải dữ liệu từ server
            viewLifecycleOwner.lifecycleScope.launch {
                viewModel.startPolling(userId)
                binding.swipeRefreshLayout.isRefreshing = false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Tự động làm mới dữ liệu khi quay lại tab Lịch hẹn
        val userId = sessionManager.getUserId()
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.fetchAppointments(userId)
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


}