package com.example.do_an_tot_nghiep.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.databinding.ItemServiceBinding
import com.example.do_an_tot_nghiep.model.Service

class ServiceAdapter(
    private var service: List<Service>,
    private val onItemClick: (Int) -> Unit
) : RecyclerView.Adapter<ServiceAdapter.ServiceViewHolder>()  {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ServiceViewHolder {
        val binding = ItemServiceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ServiceViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ServiceViewHolder,
        position: Int
    ) {
        val item = service[position]
        holder.binding.apply {

            root.setOnClickListener {
                onItemClick(item.id) // Gọi callback và truyền ID
            }
            // Hiển thị tên dịch vụ
            txtServiceName.text = item.serviceName
            
            // Hiển thị giá hiện tại
            txtCurrentPrice.text = "${item.currentPrice} đ"
            
            // Hiển thị giá cũ và gạch ngang nếu có
            if (!item.oldPrice.isNullOrEmpty()) {
                txtOldPrice.text = "${item.oldPrice} đ"
                txtOldPrice.paintFlags = txtOldPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                txtOldPrice.text = ""
            }

            // Hiển thị phần trăm giảm giá
            txtDiscountBadge.text = item.discount ?: ""
            
            // Sử dụng Glide để tải ảnh từ URL
            Glide.with(holder.itemView.context)
                .load(item.imageUrl)
                .placeholder(R.drawable.contact_info)
                .error(R.drawable.contact_info)
                .into(imgService)
        }
    }

    override fun getItemCount(): Int = service.size

    fun updateData(newServices: List<Service>) {
        this.service = newServices
        notifyDataSetChanged()
    }

    inner class ServiceViewHolder(val binding: ItemServiceBinding) : RecyclerView.ViewHolder(binding.root)
}
