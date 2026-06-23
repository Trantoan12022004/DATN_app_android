package com.example.do_an_tot_nghiep.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.container.NotificationDTO
import com.example.do_an_tot_nghiep.databinding.ItemNotificationBinding

class NotificationAdapter(
    private var items: List<NotificationDTO>,
    private val onItemClick: (NotificationDTO) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemNotificationBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.apply {
            txtNotifTitle.text = item.title ?: "Thông báo"
            txtNotifBody.text = item.body ?: ""
            txtNotifTime.text = item.createdAt ?: ""

            // Đổi màu nền nếu chưa đọc
            layoutNotificationItem.setBackgroundResource(if (item.isRead) R.color.white else R.color.blue_light_bg)
            viewUnreadIndicator.visibility = if (item.isRead) View.GONE else View.VISIBLE

            root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<NotificationDTO>) {
        items = newItems
        notifyDataSetChanged()
    }
}