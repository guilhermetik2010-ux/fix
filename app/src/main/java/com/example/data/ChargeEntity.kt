package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "charges")
data class ChargeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val equipmentId: Long? = null,
    val osNumber: String = "",
    val clientName: String,
    val clientPhone: String = "",
    val clientWhatsapp: String = "",
    val description: String,
    val amount: Double,
    val paymentMethod: String = "PIX", // PIX, Dinheiro, Cartão de Crédito, Cartão de Débito, Transferência
    val dueDate: String = "",
    val createdDate: String = "",
    val createdTimestamp: Long = System.currentTimeMillis(),
    val paidDate: String? = null,
    val paidTimestamp: Long? = null,
    val status: String = "Pendente", // Pendente, Pago, Cancelado, Atrasado
    val isPaid: Boolean = false,
    val notes: String = ""
)
