package com.example.do_an_tot_nghiep.page.Search

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.do_an_tot_nghiep.adapter.ServiceSearchAdapter
import com.example.do_an_tot_nghiep.databinding.ActivitySearchBinding
import com.example.do_an_tot_nghiep.page.PackAge.ServiceDetailActivity
import kotlinx.coroutines.launch

class SearchActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySearchBinding
    private val viewModel: SearchViewModel by viewModels()
    private lateinit var adapter: ServiceSearchAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = ServiceSearchAdapter(emptyList()) { service ->
            // Xử lý khi nhấn vào dịch vụ (vd: mở Detail)
            val intent = Intent(this, ServiceDetailActivity::class.java)
            intent.putExtra("SERVICE_ID", service.id)
            startActivity(intent)
        }
        binding.rvServices.layoutManager = LinearLayoutManager(this)
        binding.rvServices.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnCancel.setOnClickListener { finish() }

        binding.edtSearch.setOnEditorActionListener { v, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val query = binding.edtSearch.text.toString()
                viewModel.searchServices(query)
                binding.txtTitle.text = if (query.isEmpty()) "Gói khám phổ biến" else "Kết quả tìm kiếm"
                true
            } else false
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.services.collect { services ->
                adapter.updateData(services)
            }
        }

        lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                binding.progressBar.isVisible = isLoading
                binding.rvServices.isVisible = !isLoading
            }
        }
    }
}