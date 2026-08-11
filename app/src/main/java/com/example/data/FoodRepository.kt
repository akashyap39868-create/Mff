package com.example.data

import kotlinx.coroutines.flow.Flow

class FoodRepository(private val foodDao: FoodDao) {

    val menuItems: Flow<List<MenuItemEntity>> = foodDao.getAllMenuItems()
    val cartItems: Flow<List<CartItemEntity>> = foodDao.getCartItems()
    val orders: Flow<List<OrderEntity>> = foodDao.getAllOrders()

    suspend fun populateMenuIfEmpty() {
        foodDao.insertMenuItems(DefaultMenuData.items)
    }

    suspend fun addToCart(menuItem: MenuItemEntity) {
        val cartItem = CartItemEntity(
            itemId = menuItem.id,
            name = menuItem.name,
            hindiName = menuItem.hindiName,
            price = menuItem.price,
            quantity = 1,
            isVeg = menuItem.isVeg,
            category = menuItem.category
        )
        foodDao.insertCartItem(cartItem)
    }

    suspend fun updateCartQuantity(itemId: Int, quantity: Int) {
        if (quantity <= 0) {
            foodDao.deleteCartItem(itemId)
        } else {
            foodDao.updateCartQuantity(itemId, quantity)
        }
    }

    suspend fun removeFromCart(itemId: Int) {
        foodDao.deleteCartItem(itemId)
    }

    suspend fun clearCart() {
        foodDao.clearCart()
    }

    suspend fun placeOrder(order: OrderEntity) {
        foodDao.insertOrder(order)
        foodDao.clearCart()
    }

    suspend fun updateOrderStatus(orderId: String, status: String) {
        foodDao.updateOrderStatus(orderId, status)
    }

    fun getOrderById(orderId: String): Flow<OrderEntity?> {
        return foodDao.getOrderById(orderId)
    }
}
