package com.example.rpgfinance.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey
    val id: Int = 1, // Only one user stats record
    val level: Int = 1,
    val currentExperience: Int = 0,
    val totalBalance: Double = 0.0,
    val maxExperienceForLevel: Int = 100 // Experience needed for next level
)
