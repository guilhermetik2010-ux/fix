package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stock_movements")
data class StockMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val productName: String,
    val type: String, // Entrada, Saída, Ajuste, Venda
    val quantity: Int,
    val reason: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val date: String = ""
)
