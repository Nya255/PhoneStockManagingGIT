package com.example.phonestockmanaging
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.phonestockmanaging.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Gắn layout cho activity, dùng viewbinding để tối ưu hóa
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // Gọi Repository và lấy dữ liệu
        // Dùng 'applicationContext' để tránh mất dữ liệu
        Repository.init(this)
        binding.btnLogin.setOnClickListener {
            val username = binding.edtUsername.text.toString().trim()
            val password = binding.edtPassword.text.toString().trim()

            // 1. Find the user in the database
            val user = Repository.users.find { it.username == username && it.pass == password }

            if (user != null) {
                // 2. SECURITY CHECK: Is this account frozen?
                if (!user.isActive) {
                    android.widget.Toast.makeText(this, "Tài khoản đã bị vô hiệu hóa! (Account Deactivated)", android.widget.Toast.LENGTH_SHORT).show()
                    return@setOnClickListener // Stop them from logging in
                }

                // 3. ROUTING: Are they an Admin or a Manager?
                if (user.role == "ADMIN") {
                    // Send Admin to the Command Center
                    val intent = android.content.Intent(this, ManagerListActivity::class.java)
                    startActivity(intent)
                    finish() // Close login screen
                } else {
                    // Send Managers to the Warehouse
                    val intent = android.content.Intent(this, StockActivity::class.java)
                    intent.putExtra("CURRENT_USER", user) // Pass their DNA so it loads the right stock
                    startActivity(intent)
                    finish() // Close login screen
                }

            } else {
                android.widget.Toast.makeText(this, "Sai tài khoản hoặc mật khẩu! (Wrong credentials)", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }
}