package com.example.phonestockmanaging

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.phonestockmanaging.databinding.ActivityImportBinding

class ImportActivity : AppCompatActivity() {
    private lateinit var binding: ActivityImportBinding
    private lateinit var currentUser: User

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImportBinding.inflate(layoutInflater)
        // --- LIVE THOUSANDS FORMATTER ---
        binding.edtQuantity.addTextChangedListener(object : android.text.TextWatcher {
            private var isFormatting = false // Prevents infinite loops

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: android.text.Editable?) {
                if (isFormatting || s.isNullOrEmpty()) return

                isFormatting = true

                // 1. Strip away any existing dots or commas to get the raw numbers
                val rawString = s.toString().replace(Regex("[.,]"), "")
                val parsedNumber = rawString.toLongOrNull()

                if (parsedNumber != null) {
                    // 2. Format it cleanly
                    val formatter = java.text.NumberFormat.getInstance(java.util.Locale("vi", "VN"))
                    val formattedString = formatter.format(parsedNumber)

                    // 3. Put it back in the EditText and move cursor to the end
                    binding.edtQuantity.setText(formattedString)
                    binding.edtQuantity.setSelection(formattedString.length)
                }

                isFormatting = false
            }
        })
        // --------------------------------
        setContentView(binding.root)
        currentUser = intent.getParcelableExtra("CURRENT_USER")!!

        val models =
            listOf("iPhone 11", "iPhone 12", "iPhone 13", "iPhone 14", "iPhone 15", "iPhone 16")
        binding.spnModels.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, models)
        binding.btnCancel.setOnClickListener {
            finish() // đóng, không làm gì thêm
        }
        binding.btnConfirm.setOnClickListener {
            // STRIP THE DOTS BEFORE CONVERTING TO INT
            val rawText = binding.edtQuantity.text.toString().replace(Regex("[.,]"), "")
            val qty = rawText.toIntOrNull()
            //kiểm tra dữ liệu số hợp lệ
            if (qty == null || qty <= 0) {
                Toast.makeText(this, "Please enter a valid number", Toast.LENGTH_SHORT).show()
            } else {
                val model = binding.spnModels.selectedItem.toString()
                val status = when (binding.rgStatus.checkedRadioButtonId) {
                    R.id.rbFaulty -> "FAULTY"
                    R.id.rbReturned -> "RETURNED"
                    else -> "NORMAL" // Default to normal
                }// Đọc radio
                //Gọi Repository
                //ta truyền 'this' để Repository có thể dùng nó lưu dữ liệu vào SharedPreferences.
                val isSuccess = Repository.addStock(this, model, qty, currentUser.warehouseName, status, currentUser.username)
                if (isSuccess) {
                    Toast.makeText(this, "Import Success", Toast.LENGTH_SHORT).show()
                    finish() // Close screen
                } else {
                    // Trigger the Capacity Warning!
                    Toast.makeText(
                        this,
                        "WAREHOUSE FULL! Max capacity is 10.000.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}