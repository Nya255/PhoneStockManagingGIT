package com.example.phonestockmanaging

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.phonestockmanaging.databinding.ActivityManagerListBinding

class ManagerListActivity : AppCompatActivity() {
    private lateinit var binding: ActivityManagerListBinding
    private lateinit var adapter: ManagerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManagerListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        // Portal to the Create screen
        binding.btnCreateManager.setOnClickListener {
            startActivity(Intent(this, CreateManagerActivity::class.java))
        }

        // Setup the list
        binding.rvManagers.layoutManager = LinearLayoutManager(this)

        adapter = ManagerAdapter(getManagers()) { clickedUser ->
            // Portal to the Edit screen, passing the username so it knows who to load!
            val intent = Intent(this, EditManagerActivity::class.java)
            intent.putExtra("TARGET_USERNAME", clickedUser.username)
            startActivity(intent)
        }

        binding.rvManagers.adapter = adapter
    }

    // onResume runs every time this screen becomes visible again
    // (like when you finish creating or editing a manager and come back)
    override fun onResume() {
        super.onResume()
        refreshList()
    }

    private fun getManagers(): List<User> {
        // Return everyone EXCEPT the Admin (Safety lock!)
        return Repository.users.filter { it.role != "ADMIN" }
    }

    private fun refreshList() {
        val managers = getManagers()
        adapter.updateData(managers)

        if (managers.isEmpty()) {
            binding.tvEmptyState.visibility = View.VISIBLE
            binding.rvManagers.visibility = View.GONE
        } else {
            binding.tvEmptyState.visibility = View.GONE
            binding.rvManagers.visibility = View.VISIBLE
        }
    }
}