package com.example.do_an_tot_nghiep.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.container.BannerDTO
import com.example.do_an_tot_nghiep.databinding.ItemBannerBinding


class BannerAdapter(
    private var banners: List<BannerDTO>,
    private val onBannerClick: (String) -> Unit
) : RecyclerView.Adapter<BannerAdapter.BannerViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BannerViewHolder {
        val binding = ItemBannerBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BannerViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: BannerViewHolder,
        position: Int
    ) {
        val banner = banners[position]
        // Sử dụng Glide để tải ảnh từ URL
        Glide.with(holder.itemView.context)
            .load(banner.imageUrl)
            .placeholder(R.drawable.contact_info) // Ảnh mặc định khi đang tải
            .error(R.drawable.contact_info)       // Ảnh hiển thị nếu lỗi
            .into(holder.binding.imgBanner)
        // Thiết lập sự kiện click để mở URL
        holder.itemView.setOnClickListener {
            onBannerClick(banner.targetUrl)
        }
    }

    override fun getItemCount(): Int = banners.size

    // Hàm cập nhật dữ liệu khi ViewModel có thay đổi (chuyển sang nhận List<String>)
    fun updateData(newBanners: List<BannerDTO>) {
        this.banners = newBanners
        notifyDataSetChanged()
    }

    inner class BannerViewHolder(val binding: ItemBannerBinding) : RecyclerView.ViewHolder(binding.root)
}
