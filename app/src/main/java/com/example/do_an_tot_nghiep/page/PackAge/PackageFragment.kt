package com.example.do_an_tot_nghiep.page.PackAge

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.adapter.CategoryAdapter
import com.example.do_an_tot_nghiep.adapter.ServiceAdapter
import com.example.do_an_tot_nghiep.databinding.FragmentPackageBinding
import com.example.do_an_tot_nghiep.model.Service
import com.example.do_an_tot_nghiep.page.Search.SearchActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PackageFragment : Fragment() {
    private var _binding: FragmentPackageBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PackAgeViewModel by viewModels()
    private lateinit var serviceAdapter: ServiceAdapter
    private lateinit var categoryAdapter: CategoryAdapter

    // Dùng biến flag để tránh đính kèm SnapHelper nhiều lần gây crash/lag
    private var isSnapHelperAttached = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPackageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAdapters()
        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupAdapters() {
        // Khởi tạo ServiceAdapter
        serviceAdapter = ServiceAdapter(emptyList()) { serviceId ->
            val intent = Intent(requireContext(), ServiceDetailActivity::class.java)
            intent.putExtra("SERVICE_ID", serviceId)
            startActivity(intent)
        }

        // Khởi tạo CategoryAdapter (Lưu ý: callback nhận 2 tham số id và name)
        categoryAdapter = CategoryAdapter(emptyList()) { categoryId, categoryName ->
            val intent = Intent(requireContext(), ServiceCategoryActivity::class.java)
            intent.putExtra("CATEGORY_ID", categoryId)
            intent.putExtra("SCREEN_TITLE", categoryName)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        // Setup rvServices (Danh sách gói dịch vụ - Ngang)
        binding.rvServices.apply {
            adapter = serviceAdapter
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

            if (!isSnapHelperAttached) {
                LinearSnapHelper().attachToRecyclerView(this)
                isSnapHelperAttached = true
            }
        }

        // Setup rvCategory (Danh sách danh mục - Lưới 3 cột)
        binding.rvCategory.apply {
            adapter = categoryAdapter
            layoutManager = GridLayoutManager(context, 3)
            isNestedScrollingEnabled = false
        }
    }


    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Tách thành 2 launch riêng biệt để không chặn lẫn nhau
                launch {
                    viewModel.services.collectLatest { list ->
                        if (list.isNotEmpty()) {
                            serviceAdapter.updateData(list)
                        }
                    }
                }

                launch {
                    viewModel.categories.collectLatest { list ->
                        if (list.isNotEmpty()) {
                            categoryAdapter.updateData(list)
                        }
                    }
                }

            }
        }
    }

    private fun setupListeners() {
        // Thiết lập sự kiện click cho từng Chip Tag dựa trên ID trong XML
        binding.tag1.setOnClickListener {
            startServiceTagActivity("MOST_BOOKED", "#Đặt mua nhiều nhất")
        }
        binding.tag2.setOnClickListener {
            startServiceTagActivity("FREE_DISCOUNT", "#Gói miễn phí - Giảm giá sâu")
        }
        binding.tag3.setOnClickListener {
            startServiceTagActivity("FEATURED", "#Dịch vụ nổi bật")
        }
        binding.tag4.setOnClickListener {
            startServiceTagActivity("TOP_SEARCHED", "#Tìm kiếm hàng đầu")
        }

        // Sự kiện click nút "Xem thêm"
        binding.tvSeeMore.setOnClickListener {
            startServiceTagActivity("FEATURED", "Dịch vụ nổi bật")
        }
        binding.btnSearch.setOnClickListener {
            startActivity(Intent(context, SearchActivity::class.java))
        }
    }


    private fun startServiceTagActivity(tagName: String, title: String) {
        val intent = Intent(requireContext(), ServiceCategoryActivity::class.java)
        intent.putExtra("TAG_NAME", tagName)
        intent.putExtra("SCREEN_TITLE", title)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}