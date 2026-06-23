package com.example.do_an_tot_nghiep.page.Support

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.do_an_tot_nghiep.adapter.ThreadHistoryAdapter
import com.example.do_an_tot_nghiep.databinding.FragmentChatHistoryBinding
import com.example.do_an_tot_nghiep.helper.SessionManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ChatHistoryFragment : Fragment() {
    private var _binding: FragmentChatHistoryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SupportViewModel by activityViewModels() // Sử dụng chung ViewModel với Activity
    private lateinit var adapter: ThreadHistoryAdapter
    private lateinit var sessionManager: SessionManager

    // Interface để báo cho Activity biết khi 1 thread được chọn
    var onThreadSelected: ((Int) -> Unit)? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentChatHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        setupRecyclerView()
        observeViewModel()

        // Gọi API lấy danh sách thread
        viewModel.fetchThreads(sessionManager.getUserId())
    }

    private fun setupRecyclerView() {
        adapter = ThreadHistoryAdapter(emptyList()) { thread ->
            onThreadSelected?.invoke(thread.id)
        }
        binding.rvHistory.layoutManager = LinearLayoutManager(context)
        binding.rvHistory.adapter = adapter
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.threads.collectLatest { threads ->
                adapter.updateData(threads)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}