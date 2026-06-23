package com.example.do_an_tot_nghiep.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.do_an_tot_nghiep.databinding.ActivityServiceDetailBinding
import com.example.do_an_tot_nghiep.model.ServiceDetail
import com.example.do_an_tot_nghiep.model.ServiceItem

class ServiceDetailAdapter(private var serviceDetail: ServiceDetail) : RecyclerView.Adapter<ServiceDetailAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ActivityServiceDetailBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val serviceDetail = serviceDetail
        holder.binding.apply {
//            Thông tin chi tiết dịch vụ
            tvServiceName.text = serviceDetail.serviceName
            tvCurrentPrice.text = "${serviceDetail.currentPrice} đ"
            tvDiscount.text = serviceDetail.discount ?: ""
            tvOldPrice.text = serviceDetail.oldPrice?.let { "${it} đ" }
            //            Thông tin chi tiết dịch vụ

            tvGender.text = serviceDetail.gender
            tvMethod.text = serviceDetail.methods.joinToString(", ")
            tvAge.text = serviceDetail.ageRange
            
//            Mô tả chi tiết dịch vụ
            tvDescription.text = serviceDetail.description

            rvItems.adapter = ItemAdapter(serviceDetail.items)
            
        }
    }

    // Adapter cho danh sách các hạng mục (Hạng mục 1, 2, 3...)
    inner class ItemAdapter(val items: List<ServiceItem>) : RecyclerView.Adapter<ItemAdapter.ItemViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
            // Bạn nên tạo 1 file layout item_service_item.xml đơn giản
            // Ở đây tôi giả định bạn dùng một layout đơn giản có TextView
            val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_1, parent, false)
            return ItemViewHolder(view)
        }

        override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
            val item = items[position]
            (holder.itemView as TextView).text = "• ${item.name}" // Giả sử ServiceItem có thuộc tính name
        }

        override fun getItemCount(): Int = items.size

        inner class ItemViewHolder(view: View) : RecyclerView.ViewHolder(view)
    }

    override fun getItemCount(): Int = 1

    inner class ViewHolder(val binding : ActivityServiceDetailBinding) : RecyclerView.ViewHolder(binding.root)
}