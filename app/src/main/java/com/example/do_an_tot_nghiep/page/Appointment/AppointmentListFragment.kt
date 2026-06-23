package com.example.do_an_tot_nghiep.page.Appointment

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.launch
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.adapter.AppointmentAdapter
import com.example.do_an_tot_nghiep.databinding.FragmentAppointmentListBinding
import com.example.do_an_tot_nghiep.helper.SessionManager
import com.example.do_an_tot_nghiep.page.PackAge.ServiceDetailActivity
import kotlinx.coroutines.launch
import kotlin.getValue

class AppointmentListFragment : Fragment() {
    private var _binding: FragmentAppointmentListBinding? = null
    private val binding get() = _binding!!
    private lateinit var status: String
    private lateinit var adapter: AppointmentAdapter
    private lateinit var sessionManager: SessionManager

    private val viewModel: AppointmentViewModel by activityViewModels()


    // File: AppointmentListFragment.kt
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAppointmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

//        sessionManager = SessionManager(requireContext())
//        val userId = sessionManager.getUserId()
////        viewModel.startPolling(userId)

        status = arguments?.getString("STATUS") ?: ""

        adapter = AppointmentAdapter(emptyList()){ appointment ->
            val intent = Intent(requireContext(), AppointmentDetailActivity::class.java).apply {
                putExtra("APPOINTMENT_ID", appointment.id)
            }
            startActivity(intent)

        }
        binding.rvAppointmentList.layoutManager = LinearLayoutManager(context)
        binding.rvAppointmentList.adapter = adapter
        binding.btnBookNow.setOnClickListener {
            val intent = Intent(requireContext(), AppointmentActivity::class.java)
            startActivity(intent)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            // Lấy dữ liệu đã lọc sẵn từ ViewModel
            viewModel.getAppointmentsByStatus(status).collect { filteredList ->
                adapter.updateData(filteredList)

                // Chỉ xử lý logic ẩn hiện View
                val isEmpty = filteredList.isEmpty()
                binding.rvAppointmentList.visibility = if (isEmpty) View.GONE else View.VISIBLE
                binding.layoutEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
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


    companion object {
        fun newInstance(status: String) = AppointmentListFragment().apply {
            arguments = Bundle().apply { putString("STATUS", status) }
        }
    }
}