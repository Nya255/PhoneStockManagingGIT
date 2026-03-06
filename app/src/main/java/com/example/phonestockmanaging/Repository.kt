package com.example.phonestockmanaging

import android.content.Context
import android.os.Parcelable
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.parcelize.Parcelize
import java.util.Date
//Nó đóng gói Đối tượng phức tạp này
// thành một định dạng phẳng để chúng ta có thể chuyển nó qua Intent.
@Parcelize//Nó đóng gói Đối tượng phức tạp này
// thành một định dạng phẳng để chúng ta có thể chuyển nó qua Intent.
data class User(
    val username: String,
    var pass: String,             // Changed to 'var' so Admin can change it
    var warehouseName: String,    // Changed to 'var' so Admin can transfer them
    var isActive: Boolean = true, // NEW: The Kill Switch
    val role: String = "MANAGER"  // NEW: Admin vs Manager Rank
) : Parcelable
// Replace your old PhoneItem with this:
data class PhoneItem(
    val modelName: String,
    var normalCount: Int = 0,
    var faultyCount: Int = 0,
    var returnedCount: Int = 0,
    val location: String
) {
    // Math helper to get the real physical space taken up
    fun getTotalPhysical(): Int = normalCount + faultyCount + returnedCount
}
data class HistoryLog(
    val id: Long,
    val date: Date,
    val type: String,
    val modelName: String,
    val amount: Int,
    val location: String,
    val performedBy: String       // NEW: Accountability Tracker
)
data class PendingOrder(
    val id: Long,             // Unique ticket ID
    val customerName: String, // The new name field!
    val modelName: String,
    val amount: Int,
    val deliveryDate: Long,   // The calendar date
    val location: String      // Which warehouse has the order
)
//Đây là Singleton Pattern nên dùng object, Thiết kế này giúp đảm bảo chỉ
// có một đối tượng duy nhất được tạo ra và dùng chung cho toàn bộ các màn hình trong ứng dụng.
object Repository {
    var users = mutableListOf<User>()
    // Lưu data vào bộ nhớ của thiết bị
    // Sử dụng MutableList vì chúng ta cần thêm hoặc xóa các phần tử một cách linh hoạt.
    var stockList = mutableListOf<PhoneItem>()
    var historyList = mutableListOf<HistoryLog>()
    var pendingOrdersList = mutableListOf<PendingOrder>()
    // GSON: thư viện chuyển hóa Objects (List) -> String (JSON)
    private const val PREFS_NAME = "StockAppPrefs"
    private lateinit var gson: Gson

    // 1. Khởi động ứng dụng
    //Để truy cập vào SharedPreferences (hệ thống tệp tin), chúng ta cần một Context.

    fun init(context: Context) {
        // 1. Spawn the engine tools FIRST
        gson = Gson()
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // 2. NOW we can use 'prefs' and 'gson' to load Users
        val usersJson = prefs.getString("USERS_DATA", null)
        if (usersJson != null) {
            val type = object : TypeToken<MutableList<User>>() {}.type
            users = gson.fromJson(usersJson, type)
        } else {
            // First time ever opening the app! Spawn the Admin and default Managers.
            users.add(User(username = "admin", pass = "456", warehouseName = "All", role = "ADMIN"))
            users.add(User(username = "manager1", pass = "123", warehouseName = "Cơ sở Sư Vạn Hạnh"))
            users.add(User(username = "manager2", pass = "123", warehouseName = "Cơ sở Hoocmon"))
            users.add(User(username = "manager3", pass = "123", warehouseName = "Cơ sở Gò Vấp"))
            saveData(context)
        }

        // 3. Load Stock
        val stockJson = prefs.getString("STOCK_DATA", null)
        if (stockJson != null) {
            val type = object : TypeToken<MutableList<PhoneItem>>() {}.type
            stockList = gson.fromJson(stockJson, type)
        } else {
            loadFirstData() // Hiện dữ liệu các đt ở trạng thái ban đầu bằng 0
            saveData(context)
        }

        // 4. Load History
        val historyJson = prefs.getString("HISTORY_DATA", null)
        if (historyJson != null) {
            val type = object : TypeToken<MutableList<HistoryLog>>() {}.type
            historyList = gson.fromJson(historyJson, type)
        }

        // 5. Load Pending Orders
        val ordersJson = prefs.getString("ORDERS_DATA", null)
        if (ordersJson != null) {
            val type = object : TypeToken<MutableList<PendingOrder>>() {}.type
            pendingOrdersList = gson.fromJson(ordersJson, type)
        }
    }

    // 2. Lưu dữ liệu vào máy TỰ ĐỘNG ngay sau import/export
    private fun saveData(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        //Chuyển List thành JSON string
        val stockJson = gson.toJson(stockList)
        val historyJson = gson.toJson(historyList)
        val ordersJson = gson.toJson(pendingOrdersList)
        editor.putString("ORDERS_DATA", ordersJson)
        editor.putString("STOCK_DATA", stockJson)
        editor.putString("HISTORY_DATA", historyJson)
        val usersJson = gson.toJson(users)
        editor.putString("USERS_DATA", usersJson)
        editor.apply() // lưu dữ liệu nhưng không dừng toàn bộ họat động như commit()
    }

    private fun loadFirstData() {
        stockList.add(PhoneItem("iPhone 11", 0, location = "Cơ sở Sư Vạn Hạnh"))
        stockList.add(PhoneItem("iPhone 12", 0, location = "Cơ sở Sư Vạn Hạnh"))
        stockList.add(PhoneItem("iPhone 13", 0, location = "Cơ sở Sư Vạn Hạnh"))
        stockList.add(PhoneItem("iPhone 14", 0, location = "Cơ sở Sư Vạn Hạnh"))
        stockList.add(PhoneItem("iPhone 15", 0, location = "Cơ sở Sư Vạn Hạnh"))
        stockList.add(PhoneItem("iPhone 16", 0, location ="Cơ sở Sư Vạn Hạnh"))
        stockList.add(PhoneItem("iPhone 11", 0, location ="Cơ sở Hoocmon"))
        stockList.add(PhoneItem("iPhone 12", 0, location ="Cơ sở Hoocmon"))
        stockList.add(PhoneItem("iPhone 13", 0, location ="Cơ sở Hoocmon"))
        stockList.add(PhoneItem("iPhone 14", 0, location ="Cơ sở Hoocmon"))
        stockList.add(PhoneItem("iPhone 15", 0, location ="Cơ sở Hoocmon"))
        stockList.add(PhoneItem("iPhone 16", 0, location ="Cơ sở Hoocmon"))
        stockList.add(PhoneItem("iPhone 11", 0, location ="Cơ sở Gò Vấp"))
        stockList.add(PhoneItem("iPhone 12", 0, location ="Cơ sở Gò Vấp"))
        stockList.add(PhoneItem("iPhone 13", 0, location ="Cơ sở Gò Vấp"))
        stockList.add(PhoneItem("iPhone 14", 0, location ="Cơ sở Gò Vấp"))
        stockList.add(PhoneItem("iPhone 15", 0, location ="Cơ sở Gò Vấp"))
        stockList.add(PhoneItem("iPhone 16", 0, location ="Cơ sở Gò Vấp"))
    }

    fun getStockByLocation(location: String): List<PhoneItem> {
        //Chỉ hiện dữ liệu kho với các manager tương ứng nhờ filter và location
        return stockList.filter { it.location == location }
    }

    fun getHistoryByLocation(location: String): List<HistoryLog> {
        return historyList.filter { it.location == location }
    }
    // We added ": Boolean" to the end so it can report success or failure
    // Notice the new 'status: String' parameter at the end
    // Creates a new user and saves them to the device memory
    fun addManager(context: Context, newUser: User): Boolean {
        // SECURITY CHECK: Does this username already exist?
        val exists = users.any { it.username.lowercase() == newUser.username.lowercase() }

        if (exists) {
            return false // Spawn failed: Username taken
        }
        users.add(newUser)
        saveData(context)
        return true // Spawn successful
    }
    // Updates the database after modifying a user's DNA
    fun updateUserDatabase(context: Context) {
        saveData(context)
    }
    fun addStock(context: Context, model: String, amount: Int, location: String, status: String, performedBy: String): Boolean {

        // 1. Capacity Check (Uses the new getTotalPhysical function)
        var currentTotal = 0
        for (phone in stockList) {
            if (phone.location == location) {
                currentTotal += phone.getTotalPhysical()
            }
        }

        if (currentTotal + amount > 10000) return false

        // 2. Add to the correct bucket
        var item = stockList.find { it.modelName == model && it.location == location }

        if (item == null) {
            // Create a blank item if it doesn't exist yet
            item = PhoneItem(modelName = model, location = location)
            stockList.add(item)
        }

        // The Switch Statement: Where does the number go?
        when (status) {
            "NORMAL" -> item.normalCount += amount
            "FAULTY" -> item.faultyCount += amount
            "RETURNED" -> item.returnedCount += amount
        }

        logTransaction(context, "IMPORT ($status)", model, amount, location, performedBy)
        saveData(context)
        return true
    }

    fun removeStock(context: Context, model: String, amount: Int, location: String, status: String, performedBy: String): Boolean {
        val item = stockList.find { it.modelName == model && it.location == location }

        if (item != null) {
            // 1. Check if the specific bucket has enough stock
            val hasEnough = when (status) {
                "NORMAL" -> item.normalCount >= amount
                "FAULTY" -> item.faultyCount >= amount
                "RETURNED" -> item.returnedCount >= amount
                else -> false
            }
            // 2. If we have enough, subtract from that specific bucket
            if (hasEnough) {
                when (status) {
                    "NORMAL" -> item.normalCount -= amount
                    "FAULTY" -> item.faultyCount -= amount
                    "RETURNED" -> item.returnedCount -= amount
                }
                logTransaction(context, "EXPORT ($status)", model, amount, location, performedBy)
                saveData(context)
                return true
            }
        }
        return false // Not enough stock, or item doesn't exist
    }
    //Tạo ticket cho đơn đặt sẽ giao trong tương lai
    fun createReservation(context: Context, customerName: String, model: String, amount: Int, deliveryDate: Long, location: String, performedBy: String): Boolean {        val item = stockList.find { it.modelName == model && it.location == location }

        // 1. Check if we actually have enough normal stock to reserve
        if (item != null && item.normalCount >= amount) {

            // 2. Take it out of the "Available to Sell" bucket
            item.normalCount -= amount

            // 3. Create the Ticket!
            val ticket = PendingOrder(
                id = System.currentTimeMillis(),
                customerName = customerName,
                modelName = model,
                amount = amount,
                deliveryDate = deliveryDate,
                location = location
            )
            pendingOrdersList.add(ticket)

            // 4. Log it in the history with the customer's name
            logTransaction(context, "RESERVED ($customerName)", model, amount, location, performedBy)
            // Save the new ticket to the database
            saveData(context)
            return true
        }
        return false // Not enough stock to make the reservation!
    }
    // We add 'performedBy' to the parameters here:
    private fun logTransaction(context: Context, type: String, model: String, amount: Int, location: String, performedBy: String) {
        saveData(context)
        historyList.add(0, HistoryLog(
            System.currentTimeMillis(), Date(), type, model, amount, location, performedBy
        ))
    }
    // ACTION 1: The customer cancels. We refund the stock and delete the ticket.
    fun cancelOrder(context: Context, ticket: PendingOrder, performedBy: String) {
        val item = stockList.find { it.modelName == ticket.modelName && it.location == ticket.location }
        if (item != null) {
            item.normalCount += ticket.amount // Refund the stock back to the shelf
        }

        pendingOrdersList.remove(ticket) // Delete ticket
        logTransaction(context, "CANCELLED (${ticket.customerName})", ticket.modelName, ticket.amount, ticket.location, performedBy)
        saveData(context)
    }

    // ACTION 2: The order is successfully delivered to the customer.
    fun deliverOrder(context: Context, ticket: PendingOrder, performedBy: String) {
        // Stock was already deducted when they reserved it, so no math needed here!
        pendingOrdersList.remove(ticket) // Delete ticket
        logTransaction(context, "DELIVERED (${ticket.customerName})", ticket.modelName, ticket.amount, ticket.location, performedBy)
        saveData(context)
    }

    // ACTION 3: The customer delays the order. We just update the date on the ticket.
    fun delayOrder(context: Context, ticket: PendingOrder, newDateTimestamp: Long) {
        val index = pendingOrdersList.indexOfFirst { it.id == ticket.id }
        if (index != -1) {
            // Replace the old ticket with a copy that has the new date
            pendingOrdersList[index] = ticket.copy(deliveryDate = newDateTimestamp)
            saveData(context)
        }
    }
    // AUTO-SEEDER: Guarantees every warehouse has a blank ledger for the standard models
    fun ensureDefaultStock(context: Context, location: String) {
        val defaultModels = listOf("iPhone 11", "iPhone 12", "iPhone 13", "iPhone 14", "iPhone 15", "iPhone 16")
        var dataChanged = false

        for (model in defaultModels) {
            // Check if this specific phone exists in this specific warehouse
            val itemExists = stockList.any { it.modelName == model && it.location == location }

            if (!itemExists) {
                // If it's missing, spawn it with 0 stock!
                stockList.add(PhoneItem(modelName = model, location = location))
                dataChanged = true
            }
        }

        // Only save to the device if we actually had to spawn new items
        if (dataChanged) {
            saveData(context)
        }
    }
}