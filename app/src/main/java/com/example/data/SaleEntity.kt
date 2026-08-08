package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val saleNumber: String,
    val totalAmount: Double,
    val discountAmount: Double = 0.0,
    val finalAmount: Double,
    val paymentMethod: String, // Dinheiro, Pix, Cartão de Débito, Cartão de Crédito, Outros
    val amountReceived: Double = 0.0,
    val changeAmount: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val date: String = "",
    val time: String = "",
    val clientId: Long? = null,
    val clientName: String = "",
    val cashRegisterId: Long? = null,
    val notes: String = ""
)

@Entity(tableName = "sale_items")
data class SaleItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val saleId: Long,
    val productId: Long? = null,
    val equipmentId: Long? = null,
    val itemCode: String = "",
    val description: String,
    val unitPrice: Double,
    val quantity: Int,
    val totalPrice: Double
)
