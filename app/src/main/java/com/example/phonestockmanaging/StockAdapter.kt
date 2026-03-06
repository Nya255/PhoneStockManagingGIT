package com.example.phonestockmanaging

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.phonestockmanaging.databinding.ItemStockBinding

class StockAdapter(private val stockList: List<PhoneItem>) :
    RecyclerView.Adapter<StockAdapter.StockViewHolder>() {
        //VIEWHOLDER: Bộ nhớ đệm các View giúp chúng ta
        // không phải tìm lại chúng nhiều lần (Tăng hiệu năng).
    inner class StockViewHolder(val binding: ItemStockBinding) : RecyclerView.ViewHolder(binding.root)
    //ON CREATE: Chỉ chạy khi một dòng mới được tạo ra.
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StockViewHolder {
        val binding = ItemStockBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return StockViewHolder(binding)
    }
    //ON BIND: Chạy mỗi khi một dòng được cuộn vào màn hình.
    override fun onBindViewHolder(holder: StockViewHolder, position: Int) {
        val item = stockList[position]
        holder.binding.tvModelName.text = item.modelName
        val formatter = java.text.NumberFormat.getInstance(java.util.Locale("vi", "VN"))
        // Format all 3 numbers
        val norm = formatter.format(item.normalCount)
        val flt = formatter.format(item.faultyCount)
        val ret = formatter.format(item.returnedCount)
        holder.binding.tvQuantity.text = "Tồn: $norm | Lỗi: $flt | Trả: $ret"        // // DYNAMIC IMAGES: cách hệ thống chọn ảnh tương ứng với tên
        val imageRes = when (item.modelName) {
            "iPhone 11" -> R.drawable.ip11
            "iPhone 12" -> R.drawable.ip12
            "iPhone 13" -> R.drawable.ip13
            "iPhone 14" -> R.drawable.ip14
            "iPhone 15" -> R.drawable.ip15
            "iPhone 16" -> R.drawable.ip16
            else -> android.R.drawable.ic_menu_call // Fallback ảnh mặc định
        }

        holder.binding.imgPhone.setImageResource(imageRes)
        // -----------------------------
    }

    override fun getItemCount() = stockList.size
}