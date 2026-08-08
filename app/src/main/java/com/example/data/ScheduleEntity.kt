package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "schedule")
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val osNumber: String? = null,
    val title: String,
    val description: String = "",
    val date: String, // yyyy-MM-dd or dd/MM/yyyy
    val time: String = "",
    val isDelayed: Boolean = false,
    val isCompleted: Boolean = false,
    val clientName: String = "",
    val phone: String = ""
)
