package com.tokli.user.ui.orders

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.tokli.user.data.model.Order
import com.tokli.user.databinding.ItemOrderBinding

class OrderAdapter : RecyclerView.Adapter<OrderAdapter.OrderVH>() {
    private val data = mutableListOf<Order>()

    fun submit(items: List<Order>) {
        data.clear()
        data.addAll(items)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderVH {
        val binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderVH(binding)
    }

    override fun onBindViewHolder(holder: OrderVH, position: Int) = holder.bind(data[position])
    override fun getItemCount() = data.size

    class OrderVH(private val binding: ItemOrderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Order) {
            binding.tvOrderId.text = "Order #${item.id.take(6)}"
            binding.tvStatus.text = "Status: ${item.status}"
            binding.tvAmount.text = "Total: $${item.totalPrice}"
        }
    }
}
