package com.example.do_an_tot_nghiep.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.do_an_tot_nghiep.databinding.ItemNewsBinding
import com.example.do_an_tot_nghiep.model.News

class NewsAdapter(private var list: List<News>) : RecyclerView.Adapter<NewsAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemNewsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val item = list[position]
        holder.binding.apply {
            txtNewsTitle.text = item.title
            txtNewsDate.text = item.date
            imgNews.setImageResource(item.imageRes)
        }

    }

    fun updateData(newList: List<News>) {
        this.list = newList
        notifyDataSetChanged()
    }

    override fun getItemCount() = list.size

    inner class ViewHolder(val binding: ItemNewsBinding) : RecyclerView.ViewHolder(binding.root)
}