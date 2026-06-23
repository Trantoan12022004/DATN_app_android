package com.example.do_an_tot_nghiep.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.do_an_tot_nghiep.databinding.ItemUploadImageBinding

class UploadImageAdapter(
    private val images: MutableList<Uri>,
    private val onDelete: (Int) -> Unit
) : RecyclerView.Adapter<UploadImageAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemUploadImageBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemUploadImageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.ivUploadImage.setImageURI(images[position])
        holder.binding.btnRemoveImage.setOnClickListener { onDelete(holder.adapterPosition) }
    }

    override fun getItemCount(): Int = images.size
}