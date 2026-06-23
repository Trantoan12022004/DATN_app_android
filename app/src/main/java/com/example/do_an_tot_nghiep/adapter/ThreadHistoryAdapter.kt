package com.example.do_an_tot_nghiep.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.do_an_tot_nghiep.container.ThreadData
import com.example.do_an_tot_nghiep.databinding.ItemThreadHistoryBinding

class ThreadHistoryAdapter(
    private var items: List<ThreadData>,
    private val onItemClick: (ThreadData) -> Unit
) : RecyclerView.Adapter<ThreadHistoryAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemThreadHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemThreadHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvThreadTitle.text = item.title
        holder.binding.tvThreadTime.text = item.createdAt.take(10) // Format lại ngày nếu cần
        holder.binding.root.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<ThreadData>) {
        items = newItems
        notifyDataSetChanged()
    }
}