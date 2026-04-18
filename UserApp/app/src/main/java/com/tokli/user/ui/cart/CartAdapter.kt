package com.tokli.user.ui.cart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.tokli.user.data.model.CartItem
import com.tokli.user.databinding.ItemCartBinding

class CartAdapter : RecyclerView.Adapter<CartAdapter.CartVH>() {
    private val data = mutableListOf<CartItem>()

    fun submit(items: List<CartItem>) {
        data.clear()
        data.addAll(items)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartVH {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartVH(binding)
    }

    override fun onBindViewHolder(holder: CartVH, position: Int) = holder.bind(data[position])
    override fun getItemCount() = data.size

    class CartVH(private val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CartItem) {
            binding.tvName.text = item.product.name
            binding.tvQty.text = "Qty: ${item.quantity}"
            binding.tvLineTotal.text = "$${item.lineTotal()}"
        }
    }
}
