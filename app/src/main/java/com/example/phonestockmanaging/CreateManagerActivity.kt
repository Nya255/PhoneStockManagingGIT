package com.example.phonestockmanaging

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.phonestockmanaging.databinding.ActivityCreateManagerBinding

class CreateManagerActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCreateManagerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateManagerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Cancel button simply closes the screen
        binding.btnCancel.setOnClickListener { finish() }

        // Confirm button attempts to spawn the new account
        binding.btnConfirmCreate.setOnClickListener {
            val username = binding.edtNewUsername.text.toString().trim()
            val password = binding.edtNewPassword.text.toString().trim()

            // 1. Validate Inputs (No empty fields allowed)
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ tài khoản và mật khẩu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener // Stop the function here
            }

            // 2. Read the RadioGroup to figure out their Spawn Point
            val warehouseName = when (binding.rgNewWarehouse.checkedRadioButtonId) {
                R.id.rbSuVanHanh -> "Cơ sở Sư Vạn Hạnh"
                R.id.rbHoocmon -> "Cơ sở Hoocmon"
                R.id.rbGoVap -> "Cơ sở Gò Vấp"
                else -> "Cơ sở Sư Vạn Hạnh" // Default fallback
            }

            // 3. Construct the new User DNA
            // Notice we force the role to "MANAGER" so they don't accidentally create another Admin
            val newUser = User(
                username = username,
                pass = password,
                warehouseName = warehouseName,
                isActive = true,
                role = "MANAGER"
            )

            // 4. Fire the Repository Spell
            val success = Repository.addManager(this, newUser)

            if (success) {
                Toast.makeText(this, "Tạo tài khoản thành công!", Toast.LENGTH_SHORT).show()
                finish() // Close screen and return to the Manager List
            } else {
                Toast.makeText(this, "Tên đăng nhập đã tồn tại! Vui lòng chọn tên khác.", Toast.LENGTH_LONG).show()
            }
        }
    }
}