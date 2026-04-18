package com.tokli.admin.ui.orders

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.tokli.admin.data.model.Order
import com.tokli.admin.databinding.ItemAdminOrderBinding

class OrderAdminAdapter(
    private val onStatusChange: (Order, String) -> Unit
) : RecyclerView.Adapter<OrderAdminAdapter.OrderVH>() {

    private val data = mutableListOf<Order>()

    fun submit(items: List<Order>) {
        data.clear()
        data.addAll(items)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderVH {
        val binding = ItemAdminOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderVH(binding)
    }

    override fun onBindViewHolder(holder: OrderVH, position: Int) = holder.bind(data[position])
    override fun getItemCount() = data.size

    inner class OrderVH(private val binding: ItemAdminOrderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Order) {
            binding.tvOrderId.text = "Order #${item.id.take(6)}"
            binding.tvAmount.text = "Total: $${item.totalPrice}"
            binding.tvStatus.text = "Status: ${item.status}"

            binding.btnPending.setOnClickListener { onStatusChange(item, "Pending") }
            binding.btnShipped.setOnClickListener { onStatusChange(item, "Shipped") }
            binding.btnDelivered.setOnClickListener { onStatusChange(item, "Delivered") }
        }
    }
}
