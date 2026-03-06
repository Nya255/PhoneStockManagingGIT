package com.example.phonestockmanaging

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.phonestockmanaging.databinding.ActivityPendingOrdersBinding
import java.util.Calendar

class PendingOrdersActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPendingOrdersBinding
    private lateinit var currentUser: User
    private lateinit var adapter: TicketAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPendingOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Identify the Manager
        currentUser = intent.getParcelableExtra("CURRENT_USER")!!

        // 2. Setup Back Button
        binding.btnBack.setOnClickListener { finish() }
// --- QUICK EXPORT SHORTCUT ---
        binding.btnQuickExport.setOnClickListener {
            val intent = android.content.Intent(this, ExportActivity::class.java)
            intent.putExtra("CURRENT_USER", currentUser)
            startActivity(intent)
        }
        // 3. Setup the RecyclerView List
        binding.rvPendingOrders.layoutManager = LinearLayoutManager(this)

        // 4. Initialize the Adapter and bind the 3 Spells
        adapter = TicketAdapter(
            ticketList = getMyOrders(),
            onDelayClick = { ticket -> showDatePickerForDelay(ticket) },
            onCancelClick = { ticket ->
                Repository.cancelOrder(this, ticket, currentUser.username)
                Toast.makeText(this, "Đã hủy đơn hàng (Cancelled)", Toast.LENGTH_SHORT).show()
                refreshList() // Reload the UI
            },
            onDeliverClick = { ticket ->
                Repository.deliverOrder(this, ticket, currentUser.username)
                Toast.makeText(this, "Đã giao hàng (Delivered)", Toast.LENGTH_SHORT).show()
                refreshList() // Reload the UI
            }
        )
        binding.rvPendingOrders.adapter = adapter

        // Check if there are orders right when the screen opens
        refreshList()
    }
    // This triggers automatically every time the screen "wakes up" or comes back to the foreground
    override fun onResume() {
        super.onResume()
        refreshList()
    }
    // Helper: Only grab tickets belonging to this manager's warehouse
    private fun getMyOrders(): List<PendingOrder> {
        return Repository.pendingOrdersList.filter { it.location == currentUser.warehouseName }
    }

    // Helper: Update the list and show/hide the "No Orders" text
    private fun refreshList() {
        val currentOrders = getMyOrders()
        adapter.updateData(currentOrders)

        if (currentOrders.isEmpty()) {
            binding.tvEmptyState.visibility = View.VISIBLE
            binding.rvPendingOrders.visibility = View.GONE
        } else {
            binding.tvEmptyState.visibility = View.GONE
            binding.rvPendingOrders.visibility = View.VISIBLE
        }
    }

    // Helper: The Calendar popup for the "Dời" (Delay) button
    private fun showDatePickerForDelay(ticket: PendingOrder) {
        val calendar = Calendar.getInstance()

        val datePickerDialog = android.app.DatePickerDialog(
            this,
            { _, pickedYear, pickedMonth, pickedDay ->
                val pickedCalendar = Calendar.getInstance()
                pickedCalendar.set(pickedYear, pickedMonth, pickedDay)

                // Update the ticket in the database with the new time
                Repository.delayOrder(this, ticket, pickedCalendar.timeInMillis)
                Toast.makeText(this, "Đã dời ngày giao (Delayed)", Toast.LENGTH_SHORT).show()
                refreshList() // Reload the UI to show the new date
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        // Prevent them from delaying it to the past
        datePickerDialog.datePicker.minDate = calendar.timeInMillis
        datePickerDialog.show()
    }
}