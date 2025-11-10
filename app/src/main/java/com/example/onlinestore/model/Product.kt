package com.example.onlinestore.model

data class Product(
    val id: Long = 0,
    val name: String,
    val description: String,
    val price: Double,
    val imageUri: String? = null
)
