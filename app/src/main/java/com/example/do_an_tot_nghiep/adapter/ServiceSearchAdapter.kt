package com.example.do_an_tot_nghiep.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.do_an_tot_nghiep.container.ServiceDTO
import com.example.do_an_tot_nghiep.databinding.ItemServiceSearchBinding

class ServiceSearchAdapter(
    private var services: List<ServiceDTO>,
    private val onItemClick: (ServiceDTO) -> Unit
) : RecyclerView.Adapter<ServiceSearchAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemServiceSearchBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemServiceSearchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = services[position]
        holder.binding.apply {
            txtServiceName.text = item.serviceName
            txtCurrentPrice.text = item.currentPrice

            if (item.oldPrice != null) {
                txtOldPrice.visibility = View.VISIBLE
                txtOldPrice.text = item.oldPrice
                txtOldPrice.paintFlags = txtOldPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                txtOldPrice.visibility = View.GONE
            }

            if (item.discount != null) {
                txtDiscountBadge.visibility = View.VISIBLE
                txtDiscountBadge.text = item.discount
            } else {
                txtDiscountBadge.visibility = View.GONE
            }

            Glide.with(imgService.context)
                .load(item.imageUrl)
                .into(imgService)

            root.setOnClickListener { onItemClick(item) }
            btnDetail.setOnClickListener { onItemClick(item) }
        }
    }

    override fun getItemCount() = services.size

    fun updateData(newServices: List<ServiceDTO>) {
        this.services = newServices
        notifyDataSetChanged()
    }
}