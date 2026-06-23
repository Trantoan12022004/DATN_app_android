package com.example.do_an_tot_nghiep.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.do_an_tot_nghiep.container.ChatMessage
import com.example.do_an_tot_nghiep.databinding.ItemChatBotBinding
import com.example.do_an_tot_nghiep.databinding.ItemChatUserBinding
import io.noties.markwon.Markwon

class ChatBotAdapter(
    private var messages: List<ChatMessage>,
    private val onItemClick: (ChatMessage) -> Unit = {}
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_USER = 1
        private const val TYPE_BOT = 2
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].role == "USER") TYPE_USER else TYPE_BOT
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_USER) {
            val binding = ItemChatUserBinding.inflate(layoutInflater, parent, false)
            UserViewHolder(binding)
        } else {
            val binding = ItemChatBotBinding.inflate(layoutInflater, parent, false)
            BotViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = messages[position]
        when (holder) {
            is UserViewHolder -> holder.bind(item)
            is BotViewHolder -> holder.bind(item)
        }
    }

    override fun getItemCount() = messages.size

    fun updateData(newList: List<ChatMessage>) {
        this.messages = newList
        notifyDataSetChanged()
    }

    inner class UserViewHolder(val binding: ItemChatUserBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ChatMessage) {
            binding.tvMessage.text = item.content
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    inner class BotViewHolder(val binding: ItemChatBotBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ChatMessage) {
            if (item.id == -2) {
                binding.tvMessage.text = "Đang trả lời..."
                binding.tvMessage.alpha = 0.5f
            } else {
                val markwon = Markwon.create(binding.root.context)
                markwon.setMarkdown(binding.tvMessage, item.content)
                binding.tvMessage.alpha = 1.0f
            }
            binding.tvDisclaimer.visibility = android.view.View.GONE
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}