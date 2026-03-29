package com.example.rpgfinance.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val amount: Double,
    val description: String,
    val type: TransactionType, // INCOME or EXPENSE
    val date: Long,
    val experienceGained: Int
)

enum class TransactionType {
    INCOME, EXPENSE
}
