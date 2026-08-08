package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val photoUri: String? = null,
    val code: String,
    val barcode: String = "",
    val name: String,
    val category: String,
    val brand: String,
    val model: String,
    val serialNumber: String = "",
    val description: String = "",
    val price: Double,
    val costPrice: Double = 0.0,
    val quantity: Int = 1,
    val minStock: Int = 1,
    val location: String = "",
    val condition: String = "Novo", // Novo, Usado, Recondicionado, Consertado
    val status: String = "Disponível", // Disponível, Reservado, Vendido
    val dateAdded: String,
    val soldTimestamp: Long? = null
)

