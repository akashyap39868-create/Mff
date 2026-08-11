package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val timestamp: Long,
    val itemsSummary: String, // E.g., "2x Veg Burger, 1x Paneer Butter Masala"
    val itemCount: Int,
    val totalAmount: Double,
    val deliveryAddress: String,
    val customerName: String,
    val customerPhone: String,
    val paymentMethod: String, // "Cash on Delivery (COD)", "UPI / Google Pay", "Card"
    val status: String, // "Placed", "Confirmed", "Preparing", "Out for Delivery", "Delivered"
    val driverName: String = "Raju Sharma",
    val driverPhone: String = "+91 98765 43210",
    val estimatedMinutes: Int = 25
)
