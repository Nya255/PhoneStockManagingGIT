package com.example.phonestockmanaging

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.phonestockmanaging.databinding.ItemManagerBinding

class ManagerAdapter(
    private var userList: List<User>,
    private val onManagerClick: (User) -> Unit
) : RecyclerView.Adapter<ManagerAdapter.ManagerVH>() {

    inner class ManagerVH(val binding: ItemManagerBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ManagerVH {
        val binding = ItemManagerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ManagerVH(binding)
    }

    override fun onBindViewHolder(holder: ManagerVH, position: Int) {
        val user = userList[position]

        holder.binding.tvManagerName.text = user.username
        holder.binding.tvManagerWarehouse.text = user.warehouseName

        // Visual indicator for the Admin
        if (user.isActive) {
            holder.binding.tvManagerStatus.text = "Đang hoạt động"
            holder.binding.tvManagerStatus.setTextColor(Color.parseColor("#4CAF50")) // Green
        } else {
            holder.binding.tvManagerStatus.text = "Vô hiệu hóa"
            holder.binding.tvManagerStatus.setTextColor(Color.parseColor("#F44336")) // Red
        }

        // When the Admin taps a manager, open the Edit screen
        holder.binding.root.setOnClickListener { onManagerClick(user) }
    }

    override fun getItemCount() = userList.size

    fun updateData(newList: List<User>) {
        userList = newList
        notifyDataSetChanged()
    }
}