package com.example.do_an_tot_nghiep.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.container.FamilyDTO
import com.example.do_an_tot_nghiep.databinding.ItemFamilyMemberBinding

class FamilyMemberAdapter(
    private var members: List<FamilyDTO>,
    private val onItemClick: (FamilyDTO) -> Unit
) : RecyclerView.Adapter<FamilyMemberAdapter.ViewHolder>() {
    private var selectedId: Int? = null
    inner class ViewHolder(val binding: ItemFamilyMemberBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFamilyMemberBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = members[position]
        val isSelected = item.id == selectedId
        val context = holder.itemView.context
        holder.binding.tvMemberName.text = item.fullName
        holder.binding.tvRelation.text = item.relationLabel // Bạn có thể dùng helper để convert type sang tiếng Việt
        if (isSelected) {
            // Khi được chọn: Chữ xanh, Viền xanh đậm
            holder.binding.tvMemberName.setTextColor(context.getColor(R.color.main))
            holder.binding.imgAvatar.strokeColor = android.content.res.ColorStateList.valueOf(context.getColor(R.color.main))
            holder.binding.imgAvatar.strokeWidth = 6f // Làm viền dày hơn một chút
            holder.binding.imgSelected.visibility = View.VISIBLE

            // Hiệu ứng Scale (Phóng to nhẹ)
            holder.itemView.animate().scaleX(1.05f).scaleY(1.05f).setDuration(200).start()
        } else {
            // Khi không được chọn: Chữ đen, Viền trong suốt hoặc xám nhạt
            holder.binding.tvMemberName.setTextColor(context.getColor(R.color.black))
            holder.binding.imgAvatar.strokeColor = android.content.res.ColorStateList.valueOf(android.graphics.Color.TRANSPARENT)
            holder.binding.imgAvatar.strokeWidth = 0f
            holder.binding.imgSelected.visibility = View.GONE

            // Trả về kích thước bình thường
            holder.itemView.animate().scaleX(1.0f).scaleY(1.0f).setDuration(200).start()
        }
        Glide.with(holder.binding.imgAvatar.context)
            .load(item.avatarUrl)
            .placeholder(R.drawable.ic_avatar_1)
            .into(holder.binding.imgAvatar)

        holder.binding.root.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount() = members.size

    fun updateData(newMembers: List<FamilyDTO>) {
        this.members = newMembers
        notifyDataSetChanged()
    }
    // Hàm cập nhật ID mới và làm mới danh sách
    fun updateSelectedId(id: Int) {
        this.selectedId = id
        notifyDataSetChanged()
    }
}