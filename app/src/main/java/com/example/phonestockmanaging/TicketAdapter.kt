package com.example.phonestockmanaging

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.phonestockmanaging.databinding.ItemTicketBinding
import java.text.SimpleDateFormat
import java.util.Locale

class TicketAdapter(
    private var ticketList: List<PendingOrder>,
    private val onDelayClick: (PendingOrder) -> Unit,
    private val onCancelClick: (PendingOrder) -> Unit,
    private val onDeliverClick: (PendingOrder) -> Unit
) : RecyclerView.Adapter<TicketAdapter.TicketVH>() {

    inner class TicketVH(val binding: ItemTicketBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketVH {
        val binding = ItemTicketBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TicketVH(binding)
    }

    override fun onBindViewHolder(holder: TicketVH, position: Int) {
        val ticket = ticketList[position]

        // 1. Fill the text fields
        holder.binding.tvCustomerName.text = ticket.customerName

        // Show something like "100x iPhone 16"
        holder.binding.tvOrderDetails.text = "${ticket.amount}x ${ticket.modelName}"

        // Format the calendar date back into a readable string
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        holder.binding.tvDeliveryDate.text = "Giao: ${dateFormat.format(ticket.deliveryDate)}"

        // 2. Connect the 3 Action Buttons
        holder.binding.btnDelay.setOnClickListener { onDelayClick(ticket) }
        holder.binding.btnCancel.setOnClickListener { onCancelClick(ticket) }
        holder.binding.btnDeliver.setOnClickListener { onDeliverClick(ticket) }
    }

    override fun getItemCount() = ticketList.size

    // Quick function to refresh the list when a ticket is deleted
    fun updateData(newList: List<PendingOrder>) {
        ticketList = newList
        notifyDataSetChanged()
    }
}