package com.example.phonestockmanaging

import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.phonestockmanaging.databinding.ActivityEditManagerBinding

class EditManagerActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditManagerBinding
    private lateinit var targetUser: User

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditManagerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Figure out WHO we are editing
        val targetUsername = intent.getStringExtra("TARGET_USERNAME")
        val foundUser = Repository.users.find { it.username == targetUsername }

        // Safety check: If for some reason the user isn't found, close the screen
        if (foundUser == null) {
            Toast.makeText(this, "Lỗi: Không tìm thấy tài khoản!", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        targetUser = foundUser

        // 2. Setup the Initial UI
        binding.tvEditTitle.text = "Chỉnh Sửa: ${targetUser.username}"

        // Set the radio button to their current warehouse
        when (targetUser.warehouseName) {
            "Cơ sở Sư Vạn Hạnh" -> binding.rgEditWarehouse.check(R.id.rbEditSuVanHanh)
            "Cơ sở Hoocmon" -> binding.rgEditWarehouse.check(R.id.rbEditHoocmon)
            "Cơ sở Gò Vấp" -> binding.rgEditWarehouse.check(R.id.rbEditGoVap)
        }

        // Set the color and text of the Deactivate/Reactivate button
        updateToggleButtonUI()

        // 3. Save Changes Logic (Password & Warehouse)
        binding.btnSaveChanges.setOnClickListener {
            // Check if they typed a new password. If empty, we just keep the old one!
            val newPassword = binding.edtEditPassword.text.toString().trim()
            if (newPassword.isNotEmpty()) {
                targetUser.pass = newPassword
            }

            // Update their warehouse assignment
            targetUser.warehouseName = when (binding.rgEditWarehouse.checkedRadioButtonId) {
                R.id.rbEditSuVanHanh -> "Cơ sở Sư Vạn Hạnh"
                R.id.rbEditHoocmon -> "Cơ sở Hoocmon"
                R.id.rbEditGoVap -> "Cơ sở Gò Vấp"
                else -> targetUser.warehouseName
            }

            // Tell the engine to save!
            Repository.updateUserDatabase(this)
            Toast.makeText(this, "Đã lưu thay đổi thành công!", Toast.LENGTH_SHORT).show()
            finish() // Close the screen
        }

        // 4. The Kill Switch (Deactivate / Reactivate)
        binding.btnToggleStatus.setOnClickListener {
            val actionName = if (targetUser.isActive) "Vô hiệu hóa" else "Kích hoạt lại"

            // Pop up the Confirmation Dialog you requested!
            AlertDialog.Builder(this)
                .setTitle("Xác nhận")
                .setMessage("Bạn có chắc muốn $actionName tài khoản này không?")
                .setPositiveButton("Đồng ý") { _, _ ->

                    // Flip the DNA switch!
                    targetUser.isActive = !targetUser.isActive
                    Repository.updateUserDatabase(this)

                    // Update the button colors on the screen immediately
                    updateToggleButtonUI()

                    Toast.makeText(this, "Đã $actionName tài khoản!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Hủy", null) // Do nothing if they hit cancel
                .show()
        }
    }

    // A helper function to change the Red/Green colors of the button dynamically
    private fun updateToggleButtonUI() {
        if (targetUser.isActive) {
            binding.btnToggleStatus.text = "VÔ HIỆU HÓA TÀI KHOẢN (DEACTIVATE)"
            binding.btnToggleStatus.setBackgroundColor(Color.parseColor("#F44336")) // Red
        } else {
            binding.btnToggleStatus.text = "KÍCH HOẠT LẠI TÀI KHOẢN (REACTIVATE)"
            binding.btnToggleStatus.setBackgroundColor(Color.parseColor("#4CAF50")) // Green
        }
    }
}