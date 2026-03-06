package com.example.phonestockmanaging

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.phonestockmanaging.databinding.ActivityHistoryBinding

class HistoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHistoryBinding
    private lateinit var currentUser: User

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentUser = intent.getParcelableExtra("CURRENT_USER")!!
        setupList()

        binding.btnImport.setOnClickListener {
            val intent = Intent(this, ImportActivity::class.java)
            intent.putExtra("CURRENT_USER", currentUser)
            startActivity(intent)
        }

        binding.btnExport.setOnClickListener {
            val intent = Intent(this, ExportActivity::class.java)
            intent.putExtra("CURRENT_USER", currentUser)
            startActivity(intent)
        }
        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        setupList()
    }

    private fun setupList() {
        val list = Repository.getHistoryByLocation(currentUser.warehouseName)
        val adapter = HistoryAdapter(list)
        binding.rvHistory.layoutManager = LinearLayoutManager(this)
        binding.rvHistory.adapter = adapter
    }
}