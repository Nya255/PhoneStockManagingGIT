package com.example.phonestockmanaging

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.phonestockmanaging.databinding.ItemHistoryBinding
import java.text.SimpleDateFormat
import java.util.Locale

class HistoryAdapter(private val list: List<HistoryLog>) : RecyclerView.Adapter<HistoryAdapter.HistoryVH>() {

    inner class HistoryVH(val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryVH {
        val binding = ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HistoryVH(binding)
    }

    override fun onBindViewHolder(holder: HistoryVH, position: Int) {
        val item = list[position]

        // 1. Basic Text Binding
        holder.binding.tvModel.text = item.modelName
        holder.binding.tvDate.text = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(item.date)
        holder.binding.tvPerformedBy.text = "${item.performedBy}"
        // Show the exact text saved in the database (e.g., "IMPORT (FAULTY)")
        holder.binding.tvType.text = item.type

        // 2. Determine the Sign (+ or -)
        val sign = if (item.type.contains("IMPORT")) "+" else "-"
        holder.binding.tvAmount.text = "$sign${item.amount}"

        // 3. Determine the Color based on the keywords!
        val textColor = when {
            item.type.contains("FAULTY") -> android.graphics.Color.parseColor("#FF9800")   // Orange
            item.type.contains("RETURNED") -> android.graphics.Color.parseColor("#FFD600") // Yellow
            item.type.contains("IMPORT") -> android.graphics.Color.parseColor("#4CAF50")   // Green (Normal Import)
            else -> android.graphics.Color.parseColor("#F44336")                           // Red (Normal Export)
        }

        // 4. Apply the color to both the Action type and the Amount
        holder.binding.tvType.setTextColor(textColor)
        holder.binding.tvAmount.setTextColor(textColor)
    }


    override fun getItemCount() = list.size
}