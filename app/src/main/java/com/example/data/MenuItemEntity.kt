package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val hindiName: String,
    val category: String, // "Fast Food", "Indian Food", "Chinese", "Beverages"
    val price: Double,
    val description: String,
    val isVeg: Boolean,
    val spicyLevel: Int, // 0: Mild, 1: Medium, 2: Spicy
    val rating: Double,
    val prepTimeMinutes: Int,
    val isBestseller: Boolean = false,
    val imageUrl: String = ""
)
