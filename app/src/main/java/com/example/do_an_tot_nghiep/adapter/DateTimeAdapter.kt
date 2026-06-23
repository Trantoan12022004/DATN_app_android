package com.example.do_an_tot_nghiep.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.databinding.ItemDateBinding
import com.example.do_an_tot_nghiep.databinding.ItemTimeBinding
import com.example.do_an_tot_nghiep.model.DateModel
import com.example.do_an_tot_nghiep.model.TimeModel

class DateAdapter(private val onDateSelected: (DateModel) -> Unit) : RecyclerView.Adapter<DateAdapter.ViewHolder>() {

    private var list = listOf<DateModel>()

    fun setData(newList: List<DateModel>) {
        list = newList
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDateBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.apply {
            tvDayOfWeek.text = item.dayOfWeek
            tvDayOfMonth.text = item.dayOfMonth
            
            val context = holder.itemView.context
            if (item.isSelected) {
                layoutDate.setBackgroundResource(R.drawable.bg_selected_date)
                tvDayOfWeek.setTextColor(ContextCompat.getColor(context, R.color.white))
                tvDayOfMonth.setTextColor(ContextCompat.getColor(context, R.color.white))
            } else {
                layoutDate.setBackgroundResource(R.drawable.bg_unselected_date)
                tvDayOfWeek.setTextColor(ContextCompat.getColor(context, R.color.black))
                tvDayOfMonth.setTextColor(ContextCompat.getColor(context, R.color.black))
            }
            
            root.setOnClickListener { onDateSelected(item) }
        }
    }

    override fun getItemCount(): Int = list.size

    inner class ViewHolder(val binding: ItemDateBinding) : RecyclerView.ViewHolder(binding.root)
}

class TimeAdapter(private val onTimeSelected: (TimeModel) -> Unit) : RecyclerView.Adapter<TimeAdapter.TimeViewHolder>() {

    private var list = listOf<TimeModel>()

    fun setData(newList: List<TimeModel>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TimeViewHolder {
        val binding = ItemTimeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TimeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TimeViewHolder, position: Int) {
        val item = list[position]
        holder.binding.tvTime.text = item.time

        val context = holder.itemView.context
        when {
            item.isSelected -> {
                holder.binding.cardTime.setCardBackgroundColor(ContextCompat.getColor(context, R.color.main))
                holder.binding.tvTime.setTextColor(ContextCompat.getColor(context, R.color.white))
            }
            !item.isAvailable -> {
                holder.binding.cardTime.setCardBackgroundColor(ContextCompat.getColor(context, R.color.gray_light))
                holder.binding.tvTime.setTextColor(ContextCompat.getColor(context, R.color.black))
            }
            else -> {
                holder.binding.cardTime.setCardBackgroundColor(ContextCompat.getColor(context, R.color.white))
                holder.binding.tvTime.setTextColor(ContextCompat.getColor(context, R.color.black))
            }
        }

        holder.itemView.setOnClickListener {
            if (item.isAvailable) {
                onTimeSelected(item)
            } else {
                Toast.makeText(context, "Đã qua thời gian đăng ký", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount() = list.size
    class TimeViewHolder(val binding: ItemTimeBinding) : RecyclerView.ViewHolder(binding.root)
}
