package com.tokli.user.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.tokli.user.data.model.Product
import com.tokli.user.databinding.ItemProductBinding

class ProductAdapter(
    private val onClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductVH>() {

    private val data = mutableListOf<Product>()

    fun submit(newItems: List<Product>) {
        data.clear()
        data.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductVH {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductVH(binding)
    }

    override fun onBindViewHolder(holder: ProductVH, position: Int) = holder.bind(data[position])
    override fun getItemCount() = data.size

    inner class ProductVH(private val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Product) {
            binding.tvName.text = item.name
            binding.tvPrice.text = "$${item.price}"
            binding.tvDescription.text = item.description
            binding.root.setOnClickListener { onClick(item) }
        }
    }
}
