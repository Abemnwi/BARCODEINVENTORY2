package com.example.barcodeinventory.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey val barcode: String,
    val name: String,
    val description: String,
    val quantity: Int,
    val price: Double,
    val category: String
)
