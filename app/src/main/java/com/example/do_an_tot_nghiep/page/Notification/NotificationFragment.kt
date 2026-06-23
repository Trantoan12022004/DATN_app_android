package com.example.do_an_tot_nghiep.page.Notification

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.navigateUp
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.adapter.NotificationAdapter
import com.example.do_an_tot_nghiep.databinding.FragmentNotificationBinding
import com.example.do_an_tot_nghiep.helper.SessionManager
import com.example.do_an_tot_nghiep.page.Appointment.AppointmentDetailActivity
import kotlinx.coroutines.launch

class NotificationFragment : Fragment(R.layout.fragment_notification) {
    private lateinit var binding: FragmentNotificationBinding
    private val viewModel: NotificationViewModel by viewModels()
    private lateinit var adapter: NotificationAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        android.util.Log.d("NotificationFragment", "onViewCreated called")
        binding = FragmentNotificationBinding.bind(view)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val userId = SessionManager(requireContext()).getUserId()
        android.util.Log.d("NotificationFragment", "userId: $userId")

        adapter = NotificationAdapter(emptyList()) { notification ->
            viewModel.markAsRead(notification.id)
            
            // Chỉ chuyển màn hình nếu có appointmentId
            notification.data?.appointmentId?.let { id ->
                val intent = Intent(context, AppointmentDetailActivity::class.java).apply {
                    putExtra("APPOINTMENT_ID", id.toString())
                }
                startActivity(intent)
            }
        }

        binding.rvNotifications.layoutManager = LinearLayoutManager(context)
        binding.rvNotifications.adapter = adapter
        binding.btnBack.setOnClickListener {
            // Sử dụng Navigation Controller để quay lại màn hình trước đó
            findNavController().navigateUp()
        }
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.fetchNotifications(userId)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.notifications.collect {
                adapter.updateData(it)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                binding.swipeRefresh.isRefreshing = isLoading
            }
        }

        viewModel.fetchNotifications(userId)
    }
}