package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CartItemEntity
import com.example.data.FoodRepository
import com.example.data.MenuItemEntity
import com.example.data.OrderEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class FoodViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = FoodRepository(db.foodDao())

    val selectedCategory = MutableStateFlow("All")
    val searchQuery = MutableStateFlow("")
    val isVegOnlyFilter = MutableStateFlow(false)

    // Applied Promo
    val appliedDiscount = MutableStateFlow(0.0)
    val appliedPromoName = MutableStateFlow<String?>(null)

    // Address fields
    val customerName = MutableStateFlow("Rahul Kumar")
    val customerPhone = MutableStateFlow("9876543210")
    val deliveryAddress = MutableStateFlow("House No 42, Main Market Road, Near City Bank")
    val deliveryLandmark = MutableStateFlow("Behind Green Park")
    val selectedPaymentMethod = MutableStateFlow("Cash on Delivery (COD)")

    init {
        viewModelScope.launch {
            repository.populateMenuIfEmpty()
        }
    }

    val menuItems: StateFlow<List<MenuItemEntity>> = repository.menuItems
        .combine(selectedCategory) { items, cat ->
            if (cat == "All") items else items.filter { it.category == cat }
        }
        .combine(searchQuery) { items, query ->
            if (query.isBlank()) items
            else items.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.hindiName.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true)
            }
        }
        .combine(isVegOnlyFilter) { items, vegOnly ->
            if (vegOnly) items.filter { it.isVeg } else items
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val cartItems: StateFlow<List<CartItemEntity>> = repository.cartItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val orders: StateFlow<List<OrderEntity>> = repository.orders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addToCart(item: MenuItemEntity) {
        viewModelScope.launch {
            val currentCart = cartItems.value
            val existing = currentCart.find { it.itemId == item.id }
            if (existing != null) {
                repository.updateCartQuantity(item.id, existing.quantity + 1)
            } else {
                repository.addToCart(item)
            }
        }
    }

    fun updateCartQuantity(itemId: Int, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(itemId, quantity)
        }
    }

    fun applyPromoCode(code: String): String {
        val trimmed = code.trim().uppercase()
        return when (trimmed) {
            "ZAIKA50" -> {
                appliedDiscount.value = 50.0
                appliedPromoName.value = "ZAIKA50 (₹50 OFF)"
                "Success: ₹50 discount applied!"
            }
            "TASTY20" -> {
                appliedDiscount.value = 40.0
                appliedPromoName.value = "TASTY20 (₹40 OFF)"
                "Success: ₹40 discount applied!"
            }
            "FREEDEL" -> {
                appliedDiscount.value = 25.0
                appliedPromoName.value = "FREEDEL (Free Delivery Off)"
                "Success: Delivery Fee Discount applied!"
            }
            else -> "Invalid Coupon Code! Try ZAIKA50 or TASTY20"
        }
    }

    fun placeOrder(onSuccess: (String) -> Unit) {
        val cart = cartItems.value
        if (cart.isEmpty()) return

        val itemTotal = cart.sumOf { it.price * it.quantity }
        val deliveryFee = if (itemTotal >= 200.0) 0.0 else 25.0
        val finalAmount = (itemTotal + deliveryFee - appliedDiscount.value).coerceAtLeast(0.0)

        val summary = cart.joinToString(", ") { "${it.quantity}x ${it.name}" }
        val newOrderId = "ZKF-" + System.currentTimeMillis().toString().takeLast(6)

        val order = OrderEntity(
            orderId = newOrderId,
            timestamp = System.currentTimeMillis(),
            itemsSummary = summary,
            itemCount = cart.sumOf { it.quantity },
            totalAmount = finalAmount,
            deliveryAddress = "${deliveryAddress.value}, ${deliveryLandmark.value}".trim(
                ',',
                ' '
            ),
            customerName = customerName.value,
            customerPhone = customerPhone.value,
            paymentMethod = selectedPaymentMethod.value,
            status = "Placed",
            driverName = "Ramesh Kumar (Delivery Agent)",
            driverPhone = "+91 98123 45678",
            estimatedMinutes = 25
        )

        viewModelScope.launch {
            repository.placeOrder(order)
            appliedDiscount.value = 0.0
            appliedPromoName.value = null
            onSuccess(newOrderId)
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
        }
    }

    fun reorderItems(orderSummary: String) {
        viewModelScope.launch {
            val allMenu = repository.menuItems.stateIn(viewModelScope).value
            // Try to match items by name
            allMenu.forEach { menu ->
                if (orderSummary.contains(menu.name, ignoreCase = true)) {
                    repository.addToCart(menu)
                }
            }
        }
    }
}
