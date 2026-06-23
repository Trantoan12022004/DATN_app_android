package com.example.do_an_tot_nghiep.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.do_an_tot_nghiep.container.ThreadData
import com.example.do_an_tot_nghiep.databinding.ItemFaqBinding
import com.example.do_an_tot_nghiep.model.FAQItem
import com.example.do_an_tot_nghiep.model.SupportType

class SupportAdapter(
    private val items: List<FAQItem>,
    private val onItemClick: (SupportType) -> Unit
) :
    RecyclerView.Adapter<SupportAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemFaqBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFaqBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.apply {
            ivIcon.setImageResource(item.iconResId)
            tvTitle.text = item.title
            tvDesc.text = item.description
            root.setOnClickListener {
                onItemClick(item.type)
            }
        }
    }

    override fun getItemCount() = items.size
}