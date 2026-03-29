package com.example.rpgfinance.repository

import com.example.rpgfinance.data.local.TransactionDao
import com.example.rpgfinance.data.local.UserStatsDao
import com.example.rpgfinance.data.model.Transaction
import com.example.rpgfinance.data.model.TransactionType
import com.example.rpgfinance.data.model.UserStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class FinanceRepository(
    private val transactionDao: TransactionDao,
    private val userStatsDao: UserStatsDao
) {
    val userStats: Flow<UserStats?> = userStatsDao.getUserStats()
    val transactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()

    suspend fun addTransaction(amount: Double, description: String, type: TransactionType) {
        // Calculate experience based on amount (e.g., 1 XP per 1 unit of currency)
        val experienceGained = amount.toInt()
        val transaction = Transaction(
            amount = amount,
            description = description,
            type = type,
            date = System.currentTimeMillis(),
            experienceGained = experienceGained
        )
        transactionDao.insertTransaction(transaction)

        // Update User Stats
        val currentUserStats = userStatsDao.getUserStats().firstOrNull() ?: UserStats()

        var newTotalBalance = currentUserStats.totalBalance
        if (type == TransactionType.INCOME) {
            newTotalBalance += amount
        } else {
            newTotalBalance -= amount
        }

        var newExperience = currentUserStats.currentExperience + experienceGained
        var newLevel = currentUserStats.level
        var maxExp = currentUserStats.maxExperienceForLevel

        // Level up logic
        while (newExperience >= maxExp) {
            newExperience -= maxExp
            newLevel++
            // Increase required EXP for next level (e.g., multiply by 1.5)
            maxExp = (maxExp * 1.5).toInt()
        }

        val updatedStats = currentUserStats.copy(
            level = newLevel,
            currentExperience = newExperience,
            totalBalance = newTotalBalance,
            maxExperienceForLevel = maxExp
        )

        userStatsDao.insertUserStats(updatedStats)
    }
}
