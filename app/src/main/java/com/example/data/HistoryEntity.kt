package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "EQUIPMENT" or "PRODUCT"
    val referenceId: Long = 0,
    val osOrCode: String,
    val title: String, // Client name or product name
    val subtitle: String, // Equipment name or brand/model
    val details: String = "",
    val amount: Double,
    val completedDate: String,
    val completedTimestamp: Long = System.currentTimeMillis()
)
