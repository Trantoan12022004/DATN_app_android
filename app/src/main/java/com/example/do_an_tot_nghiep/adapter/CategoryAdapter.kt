package com.example.do_an_tot_nghiep.adapter
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.do_an_tot_nghiep.databinding.ItemCategoryBinding
import com.example.do_an_tot_nghiep.model.Category

class CategoryAdapter(
    private var category: List<Category>,
    private val onItemClick: (Int, String) -> Unit
): RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>(){
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CategoryViewHolder {
        val binding = ItemCategoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CategoryViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: CategoryViewHolder,
        position: Int
    ) {
        val category = category[position]
        holder.binding.apply {
            root.setOnClickListener {
                onItemClick(category.id, category.name) // Gọi callback và truyền ID
            }
            tvCategoryName.text = category.name
            ivCategoryIcon.setImageResource(category.iconRes)
        }
    }

    override fun getItemCount(): Int = category.size

    fun updateData(newCategories: List<Category>) {
        this.category = newCategories
        notifyDataSetChanged()
    }

    inner class CategoryViewHolder(val binding: ItemCategoryBinding) : RecyclerView.ViewHolder(binding.root)

}