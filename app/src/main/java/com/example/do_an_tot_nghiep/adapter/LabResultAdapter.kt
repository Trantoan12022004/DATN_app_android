package com.example.do_an_tot_nghiep.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.do_an_tot_nghiep.databinding.ItemMedicalResultBinding
import com.example.do_an_tot_nghiep.model.LabResult

class LabResultAdapter(private val list: List<LabResult>) :
    RecyclerView.Adapter<LabResultAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemMedicalResultBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMedicalResultBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        with(holder.binding) {
            // Textview 1: Tên xét nghiệm (Dùng TextView đầu tiên trong layout của bạn)
            val tvName = layoutTableHeader.getChildAt(0) as android.widget.TextView
            tvName.text = item.testName ?: "N/A"

            // Textview 2: Kết quả
            val tvValue = layoutTableHeader.getChildAt(1) as android.widget.TextView
            tvValue.text = "${item.resultValue ?: ""} ${item.unit ?: ""}"

            // Textview 3: Khoảng bình thường
            val tvNormal = layoutTableHeader.getChildAt(2) as android.widget.TextView
            tvNormal.text = item.normalRange ?: "N/A"
        }
    }

    override fun getItemCount(): Int = list.size
}