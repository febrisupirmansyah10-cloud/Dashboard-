package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "income_records")
data class IncomeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val amount: Long,
    val category: String, // Gaji, Usaha/Bisnis, Freelance, Bonus, Investasi, Lainnya
    val dateMillis: Long,
    val note: String = ""
)
