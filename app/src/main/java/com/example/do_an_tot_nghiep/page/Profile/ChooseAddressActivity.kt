package com.example.do_an_tot_nghiep.page.Profile

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.adapter.AddressAdapter
import com.example.do_an_tot_nghiep.databinding.ActivityChooseAddressBinding
import com.example.do_an_tot_nghiep.model.District
import com.example.do_an_tot_nghiep.model.Province
import com.example.do_an_tot_nghiep.model.Ward
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ChooseAddressActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChooseAddressBinding
    private lateinit var addressAdapter: AddressAdapter

    private var provinces = listOf<Province>()
    private var selectedProvince: Province? = null
    private var selectedDistrict: District? = null
    private var selectedWard: Ward? = null

    // Cấp độ chọn: 0 - Tỉnh, 1 - Huyện, 2 - Xã
    private var currentLevel = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityChooseAddressBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        loadProvinceData()
        updateUI()
        setupListeners()
    }

    private fun setupRecyclerView() {
        addressAdapter = AddressAdapter { name ->
            handleItemClick(name)
        }
        binding.rvAddress.apply {
            layoutManager = LinearLayoutManager(this@ChooseAddressActivity)
            adapter = addressAdapter
        }
    }

    private fun loadProvinceData() {
        val jsonString = assets.open("provinces.json").bufferedReader().use { it.readText() }
        val type = object : TypeToken<List<Province>>() {}.type
        provinces = Gson().fromJson(jsonString, type)
    }

    private fun handleItemClick(name: String) {
        when (currentLevel) {
            0 -> {
                selectedProvince = provinces.find { it.name == name }
                currentLevel = 1
            }

            1 -> {
                selectedDistrict = selectedProvince?.districts?.find { it.name == name }
                currentLevel = 2
            }

            2 -> {
                selectedWard = selectedDistrict?.wards?.find { it.name == name }
                finishSelection()
            }
        }
        updateUI()
    }

    private fun updateUI() {
        // Cập nhật danh sách hiển thị
        val listToShow = when (currentLevel) {
            0 -> provinces.map { it.name }
            1 -> selectedProvince?.districts?.map { it.name } ?: listOf()
            2 -> selectedDistrict?.wards?.map { it.name } ?: listOf()
            else -> listOf()
        }
        addressAdapter.submitList(listToShow)

        // Cập nhật Breadcrumbs (Tiến trình chọn)
        binding.tvStepProvince.text = selectedProvince?.name ?: "Chọn Tỉnh/Thành phố"
        binding.tvStepDistrict.apply {
            visibility = if (currentLevel >= 1) View.VISIBLE else View.GONE
            text = selectedDistrict?.name ?: "Chọn Quận/Huyện"
        }
        binding.tvStepWard.apply {
            visibility = if (currentLevel >= 2) View.VISIBLE else View.GONE
            text = selectedWard?.name ?: "Chọn Phường/Xã"
        }

        // Cập nhật Label tiêu đề hiện tại
        binding.tvCurrentLevelLabel.text = when (currentLevel) {
            0 -> "Tỉnh/Thành phố"
            1 -> "Quận/Huyện"
            else -> "Phường/Xã"
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { onBackPressed() }

        binding.tvReset.setOnClickListener {
            resetSelection()
        }

        // Cho phép nhấn vào breadcrumb để quay lại bước trước
        binding.tvStepProvince.setOnClickListener {
            if (currentLevel > 0) {
                currentLevel = 0
                selectedProvince = null
                selectedDistrict = null
                selectedWard = null
                updateUI()
            }
        }

        binding.tvStepDistrict.setOnClickListener {
            if (currentLevel > 1) {
                currentLevel = 1
                selectedDistrict = null
                selectedWard = null
                updateUI()
            }
        }
    }

    private fun resetSelection() {
        currentLevel = 0
        selectedProvince = null
        selectedDistrict = null
        selectedWard = null
        updateUI()
    }

    private fun finishSelection() {
        val fullAddress =
            "${selectedWard?.name}, ${selectedDistrict?.name}, ${selectedProvince?.name}"
        val resultIntent = Intent().apply {
            putExtra("SELECTED_ADDRESS", fullAddress)
            putExtra("PROVINCE", selectedProvince?.name)
            putExtra("DISTRICT", selectedDistrict?.name)
            putExtra("WARD", selectedWard?.name)
        }
        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }

    override fun onBackPressed() {
        if (currentLevel > 0) {
            currentLevel--
            if (currentLevel == 0) selectedProvince = null
            if (currentLevel == 1) selectedDistrict = null
            updateUI()
        } else {
            super.onBackPressed()
        }
    }
}