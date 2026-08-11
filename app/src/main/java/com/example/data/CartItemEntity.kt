package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val itemId: Int,
    val name: String,
    val hindiName: String,
    val price: Double,
    val quantity: Int,
    val isVeg: Boolean,
    val category: String,
    val specialNotes: String = ""
)
