package com.example.do_an_tot_nghiep.page.PackAge

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.adapter.ServiceCategoryAdapter
import com.example.do_an_tot_nghiep.databinding.ActivityServiceCategoryBinding
import com.example.do_an_tot_nghiep.page.HomePage.HomePageViewModel
import kotlinx.coroutines.launch

class ServiceCategoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityServiceCategoryBinding

    // Sử dụng chung ViewModel với HomePage để lấy dữ liệu tập trung
    private val viewModel: HomePageViewModel by viewModels()
    private lateinit var ServiceCategoryAdapter: ServiceCategoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Khởi tạo ViewBinding
        binding = ActivityServiceCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 2. Xử lý khoảng cách thanh hệ thống (StatusBar/NavBar)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

//        Nhận categoryId từ Intent nếu cần thiết
        val categoryId = intent.getIntExtra("CATEGORY_ID", -1)
        val tagName = intent.getStringExtra("TAG_NAME")
        val screenTitle = intent.getStringExtra("SCREEN_TITLE")
        // Cập nhật tiêu đề màn hình
        binding.tvTitle.text = screenTitle

        if(categoryId != -1){
            val categoryName = viewModel.getCategoryNameById(categoryId)
            viewModel.fetchServicesByCategory(categoryName)

        }
        if(!tagName.isNullOrEmpty()){
            viewModel.fetchServicesByTag(tagName)
        }
//        binding.tvTitle.text = screenTitle

        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        // 3. Khởi tạo Adapter với callback khi click vào item
        ServiceCategoryAdapter = ServiceCategoryAdapter(emptyList()) { serviceId ->
            val intent = Intent(this, ServiceDetailActivity::class.java)
            intent.putExtra("SERVICE_ID", serviceId)
            startActivity(intent)
        }

        // 4. Thiết lập RecyclerView hiển thị dạng lưới (2 cột)
        binding.rvServiceCategory.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            adapter = ServiceCategoryAdapter
        }
    }

    private fun setupListeners() {
        // Nút quay lại
        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun observeViewModel() {
        // 5. Lắng nghe dữ liệu từ ViewModel
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.services.collect { services ->
                    // Cập nhật danh sách vào Adapter
                    ServiceCategoryAdapter.updateData(services)
                }
            }
        }
//        lifecycleScope.launch {
//            viewModel.services.collect { services ->
//                ServiceCategoryAdapter.updateData(services)
//            }
//        }
    }
}