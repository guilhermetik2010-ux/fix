package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "equipment")
data class EquipmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val osNumber: String,
    val clientName: String,
    val clientPhone: String,
    val clientWhatsapp: String = "",
    val clientCpf: String = "",
    val clientAddress: String = "",
    val equipmentName: String,
    val category: String,
    val brand: String,
    val model: String,
    val serialNumber: String = "",
    val color: String = "",
    val accessories: String = "",
    val password: String = "",
    val reportedDefect: String,
    val internalNotes: String = "",
    val budgetAmount: Double = 0.0,
    val finalAmount: Double = 0.0,
    val entryDate: String,
    val entryTimestamp: Long = System.currentTimeMillis(),
    val estimatedDeliveryDate: String = "",
    val status: String = "Recebido", // Recebido, Aguardando orçamento, Aguardando aprovação, Aguardando peça, Em manutenção, Consertado, Aguardando retirada, Entregue, Cancelado
    val isDelivered: Boolean = false,
    val isPaid: Boolean = false
)
