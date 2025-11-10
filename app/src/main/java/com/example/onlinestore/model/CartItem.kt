package com.example.onlinestore.model

data class CartItem(
    val id: Long = 0,
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val price: Double
)
