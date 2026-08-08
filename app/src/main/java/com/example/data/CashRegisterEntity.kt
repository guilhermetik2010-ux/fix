package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cash_registers")
data class CashRegisterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val openedTimestamp: Long = System.currentTimeMillis(),
    val openedDate: String = "",
    val initialAmount: Double = 0.0,
    val closedTimestamp: Long? = null,
    val closedDate: String? = null,
    val totalCash: Double = 0.0,
    val totalPix: Double = 0.0,
    val totalDebit: Double = 0.0,
    val totalCredit: Double = 0.0,
    val totalOther: Double = 0.0,
    val totalOutflows: Double = 0.0,
    val expectedTotal: Double = 0.0,
    val reportedTotal: Double? = null,
    val difference: Double? = null,
    val status: String = "Aberto", // Aberto, Fechado
    val notes: String = ""
)

@Entity(tableName = "cash_movements")
data class CashMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cashRegisterId: Long,
    val type: String, // Venda, Entrada, Saída/Sangria, Aporte
    val amount: Double,
    val description: String,
    val paymentMethod: String = "Dinheiro",
    val timestamp: Long = System.currentTimeMillis()
)
