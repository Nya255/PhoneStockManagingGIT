package com.example.phonestockmanaging

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.phonestockmanaging.databinding.ActivityStockBinding
import android.widget.Toast


class StockActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStockBinding
    private lateinit var currentUser: User

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStockBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // Nhận dữ liệu của manager hiện tại
        currentUser = intent.getParcelableExtra("CURRENT_USER")!!
        // Hiển thị tên kho
        binding.tvWarehouseName.text = currentUser.warehouseName

        setupRecycler()

        binding.btnGoHistory.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            intent.putExtra("CURRENT_USER", currentUser)
            startActivity(intent)
        }
        // --- PORTAL TO RESERVED ORDERS ---
        binding.btnPendingOrders.setOnClickListener {
            val intent = android.content.Intent(this, PendingOrdersActivity::class.java)
            // CRITICAL: We must pass the user data so the screen knows whose warehouse to load!
            intent.putExtra("CURRENT_USER", currentUser)
            startActivity(intent)
        }
        binding.btnLogout.setOnClickListener {
            //về trang log in, đóng các trang hiện tại
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        }
    }
    //Luôn chạy onResume mỗi khi trang xuất hiện, kể kả khi quay về từ history
    //    Đảm bảo trang không bị trễ data
    override fun onResume() {
        super.onResume()
        setupRecycler()
    }

    private fun setupRecycler() {
        Repository.ensureDefaultStock(this, currentUser.warehouseName)
        //chỉ nhận và hiện dữ liệu của các manager tương ứng
        val myStock = Repository.getStockByLocation(currentUser.warehouseName)
        //Liên kết datalist và RecyclerView
        val adapter = StockAdapter(myStock)
        binding.rvStock.layoutManager = LinearLayoutManager(this)
        binding.rvStock.adapter = adapter

    }
}