package com.example.do_an_tot_nghiep.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.do_an_tot_nghiep.databinding.ItemMedicalHistoryBinding
import com.example.do_an_tot_nghiep.helper.Helper
import com.example.do_an_tot_nghiep.model.MedicalRecord

class MedicalHistoryAdapter(
    private var list: List<MedicalRecord> = emptyList(),
    private val onItemClick: (MedicalRecord) -> Unit
) : RecyclerView.Adapter<MedicalHistoryAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemMedicalHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMedicalHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        with(holder.binding) {
            // Hiển thị ngày khám (Cần format lại nếu cần, ở đây tạm thời lấy chuỗi gốc)
            tvDate.text = Helper.formatDob(item.visitDate)
            tvSID.text = "SID: ${item.sid ?: "N/A"}"

            // Xử lý sự kiện click vào item hoặc nút "Kết quả khám"
            root.setOnClickListener { onItemClick(item) }
            // btnResult.setOnClickListener { onItemClick(item) } // Nếu bạn đặt ID cho nút Button
        }
    }

    override fun getItemCount(): Int = list.size

    // Hàm cập nhật dữ liệu mới cho Adapter
    fun updateData(newList: List<MedicalRecord>) {
        list = newList
        notifyDataSetChanged()
    }
}