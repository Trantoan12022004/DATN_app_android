package com.example.do_an_tot_nghiep.page.PackAge

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.databinding.ActivityServiceDetailBinding
import com.example.do_an_tot_nghiep.model.ServiceDetail
import com.example.do_an_tot_nghiep.model.ServiceItem
import com.example.do_an_tot_nghiep.page.Appointment.AppointmentActivity
import com.example.do_an_tot_nghiep.page.HomePage.HomePageViewModel
import kotlinx.coroutines.launch
import kotlin.jvm.java

class ServiceDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityServiceDetailBinding
    private val viewModel: HomePageViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityServiceDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val serviceId = intent.getIntExtra("SERVICE_ID", -1)
        if (serviceId != -1) {
            viewModel.fetchServiceDetail(serviceId)
        } else {
            Toast.makeText(this, "Không tìm thấy thông tin dịch vụ", Toast.LENGTH_SHORT).show()
            finish()
        }

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnBooking.setOnClickListener {
            val serviceId = intent.getIntExtra("SERVICE_ID", -1)
            if (serviceId != -1) {
                // Logic chuyển sang màn hình đặt lịch hoặc thanh toán
                val intent = Intent(this, AppointmentActivity::class.java)
                intent.putExtra("SERVICE_ID", serviceId)
                startActivity(intent)
            }
        }

        binding.btnConsult.setOnClickListener {
            // Xử lý tư vấn
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.serviceDetail.collect { service ->
                    service?.let {
                        displayServiceDetail(it)
                    }
                }
            }
        }
    }

    private fun displayServiceDetail(service: ServiceDetail) {
        binding.apply {
            tvServiceName.text = service.serviceName
            tvCurrentPrice.text = "${service.currentPrice} đ"

            if (service.oldPrice != null) {
                tvOldPrice.visibility = View.VISIBLE
                tvOldPrice.text = "${service.oldPrice} đ"
            } else {
                tvOldPrice.visibility = View.GONE
            }

            if (service.discount != null) {
                tvDiscount.visibility = View.VISIBLE
                tvDiscount.text = "- ${service.discount}"
            } else {
                tvDiscount.visibility = View.GONE
            }

            tvGender.text = service.gender
            tvMethod.text = service.methods.joinToString(", ")
            tvAge.text = service.ageRange
            tvDescription.text = service.description
            tvCountItems.text = "(${service.items.size})"

            Glide.with(this@ServiceDetailActivity)
                .load(service.imageUrl)
                .placeholder(R.drawable.dichvu_yte)
                .into(imgService)

            rvItems.layoutManager = LinearLayoutManager(this@ServiceDetailActivity)
            rvItems.adapter = ServiceItemAdapter(service.items)
            rvItems.isNestedScrollingEnabled = false
        }
    }

    private inner class ServiceItemAdapter(private val items: List<ServiceItem>) :
        RecyclerView.Adapter<ServiceItemAdapter.ViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(android.R.layout.simple_list_item_1, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            (holder.itemView as TextView).apply {
                text = "• ${item.name}"
                textSize = 14f
                setTextColor(getColor(R.color.black))
            }
        }

        override fun getItemCount(): Int = items.size

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view)
    }
}
