package com.example.phonestockmanaging

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.phonestockmanaging.databinding.ActivityExportBinding

class ExportActivity : AppCompatActivity() {
    private lateinit var binding: ActivityExportBinding
    private lateinit var currentUser: User

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExportBinding.inflate(layoutInflater)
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

        val models = listOf("iPhone 11", "iPhone 12", "iPhone 13", "iPhone 14", "iPhone 15", "iPhone 16")
        binding.spnModels.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, models)
        binding.btnCancel.setOnClickListener {
            finish() // Đóng, quay về màn hình trước
        }
        // --- CALENDAR LOGIC ---
        // --- CALENDAR & NAME LOGIC ---
        var selectedTimestamp: Long? = null

        binding.swReserved.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                // Show the Name input and Date text
                binding.llReserveDetails.visibility = android.view.View.VISIBLE

                val calendar = java.util.Calendar.getInstance()
                val year = calendar.get(java.util.Calendar.YEAR)
                val month = calendar.get(java.util.Calendar.MONTH)
                val day = calendar.get(java.util.Calendar.DAY_OF_MONTH)

                val datePickerDialog = android.app.DatePickerDialog(
                    this,
                    { _, pickedYear, pickedMonth, pickedDay ->
                        val pickedCalendar = java.util.Calendar.getInstance()
                        pickedCalendar.set(pickedYear, pickedMonth, pickedDay)
                        selectedTimestamp = pickedCalendar.timeInMillis

                        val dateString = "$pickedDay/${pickedMonth + 1}/$pickedYear"
                        binding.tvSelectedDate.text = "Giao ngày: $dateString"
                    },
                    year, month, day
                )

                datePickerDialog.datePicker.minDate = calendar.timeInMillis

                datePickerDialog.setOnCancelListener {
                    binding.swReserved.isChecked = false
                }

                datePickerDialog.show()

            } else {
                // Hide and clear everything if they turn the switch off
                binding.llReserveDetails.visibility = android.view.View.GONE
                binding.edtCustomerName.text.clear()
                binding.tvSelectedDate.text = "Chưa chọn ngày giao hàng"
                selectedTimestamp = null
            }
        }
        binding.btnConfirm.setOnClickListener {
            val rawText = binding.edtQuantity.text.toString().replace(Regex("[.,]"), "")
            val qty = rawText.toIntOrNull()
            //kiểm tra dữ liệu số hợp lệ
            if (qty == null || qty <= 0) {
                Toast.makeText(this, "Please enter a valid number", Toast.LENGTH_SHORT).show()

            } else {
                val model = binding.spnModels.selectedItem.toString()

                // --- NEW LOGIC: Is it a Reservation or a Normal Export? ---
                if (binding.swReserved.isChecked) {

                    val customerName = binding.edtCustomerName.text.toString()

                    // Safety checks: Did they enter a name and pick a date?
                    if (customerName.isEmpty() || selectedTimestamp == null) {
                        Toast.makeText(this, "Vui lòng nhập tên và chọn ngày!", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }

                    // Create the Ticket!
                    val success = Repository.createReservation(this, customerName, model, qty, selectedTimestamp!!, currentUser.warehouseName, currentUser.username)
                    if (success) {
                        Toast.makeText(this, "Reserved Successfully!", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, "Not enough Normal stock to reserve!", Toast.LENGTH_SHORT).show()
                    }

                } else {
                    // --- OLD LOGIC: Normal Export ---
                    val status = when (binding.rgStatus.checkedRadioButtonId) {
                        R.id.rbFaulty -> "FAULTY"
                        R.id.rbReturned -> "RETURNED"
                        else -> "NORMAL"
                    }
                    val success = Repository.removeStock(this, model, qty, currentUser.warehouseName, status, currentUser.username)
                    if (success) {
                        Toast.makeText(this, "Exported successfully", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, "Not enough stock!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}