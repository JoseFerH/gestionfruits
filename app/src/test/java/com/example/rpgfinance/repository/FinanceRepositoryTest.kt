package com.example.rpgfinance.repository

import com.example.rpgfinance.data.local.TransactionDao
import com.example.rpgfinance.data.local.UserStatsDao
import com.example.rpgfinance.data.model.Transaction
import com.example.rpgfinance.data.model.TransactionType
import com.example.rpgfinance.data.model.UserStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class FakeTransactionDao : TransactionDao {
    val transactions = mutableListOf<Transaction>()
    private val transactionsFlow = MutableStateFlow<List<Transaction>>(emptyList())

    override fun getAllTransactions(): Flow<List<Transaction>> = transactionsFlow

    override suspend fun insertTransaction(transaction: Transaction) {
        transactions.add(transaction)
        transactionsFlow.value = transactions.toList()
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        transactions.remove(transaction)
        transactionsFlow.value = transactions.toList()
    }
}

class FakeUserStatsDao : UserStatsDao {
    val statsFlow = MutableStateFlow<UserStats?>(null)

    override fun getUserStats(): Flow<UserStats?> = statsFlow

    override suspend fun insertUserStats(userStats: UserStats) {
        statsFlow.value = userStats
    }

    override suspend fun updateUserStats(userStats: UserStats) {
        statsFlow.value = userStats
    }
}

class FinanceRepositoryTest {

    private lateinit var fakeTransactionDao: FakeTransactionDao
    private lateinit var fakeUserStatsDao: FakeUserStatsDao
    private lateinit var repository: FinanceRepository

    @Before
    fun setup() {
        fakeTransactionDao = FakeTransactionDao()
        fakeUserStatsDao = FakeUserStatsDao()
        repository = FinanceRepository(fakeTransactionDao, fakeUserStatsDao)
    }

    @Test
    fun `addTransaction INCOME increases balance and adds transaction`() = runBlocking {
        // Given initial state
        fakeUserStatsDao.insertUserStats(UserStats(totalBalance = 100.0, currentExperience = 0, level = 1, maxExperienceForLevel = 100))

        // When adding income
        repository.addTransaction(50.0, "Salary", TransactionType.INCOME)

        // Then transaction is added
        val transactions = fakeTransactionDao.transactions
        assertEquals(1, transactions.size)
        assertEquals(50.0, transactions[0].amount, 0.0)
        assertEquals("Salary", transactions[0].description)
        assertEquals(TransactionType.INCOME, transactions[0].type)
        assertEquals(50, transactions[0].experienceGained)

        // And user stats are updated
        val updatedStats = fakeUserStatsDao.statsFlow.first()!!
        assertEquals(150.0, updatedStats.totalBalance, 0.0)
        assertEquals(50, updatedStats.currentExperience)
        assertEquals(1, updatedStats.level)
    }

    @Test
    fun `addTransaction EXPENSE decreases balance and adds transaction`() = runBlocking {
        // Given initial state
        fakeUserStatsDao.insertUserStats(UserStats(totalBalance = 100.0, currentExperience = 0, level = 1, maxExperienceForLevel = 100))

        // When adding expense
        repository.addTransaction(30.0, "Groceries", TransactionType.EXPENSE)

        // Then transaction is added
        val transactions = fakeTransactionDao.transactions
        assertEquals(1, transactions.size)
        assertEquals(30.0, transactions[0].amount, 0.0)
        assertEquals(TransactionType.EXPENSE, transactions[0].type)
        assertEquals(30, transactions[0].experienceGained)

        // And user stats are updated
        val updatedStats = fakeUserStatsDao.statsFlow.first()!!
        assertEquals(70.0, updatedStats.totalBalance, 0.0)
        assertEquals(30, updatedStats.currentExperience)
        assertEquals(1, updatedStats.level)
    }

    @Test
    fun `addTransaction triggers level up when experience reaches max`() = runBlocking {
        // Given initial state
        fakeUserStatsDao.insertUserStats(UserStats(totalBalance = 0.0, currentExperience = 90, level = 1, maxExperienceForLevel = 100))

        // When adding income that crosses the threshold (amount 20 -> 20 XP)
        repository.addTransaction(20.0, "Bonus", TransactionType.INCOME)

        // Then user levels up
        val updatedStats = fakeUserStatsDao.statsFlow.first()!!
        assertEquals(2, updatedStats.level)
        assertEquals(10, updatedStats.currentExperience) // 90 + 20 - 100 = 10
        assertEquals(150, updatedStats.maxExperienceForLevel) // 100 * 1.5 = 150
    }

    @Test
    fun `addTransaction triggers multiple level ups for massive transaction`() = runBlocking {
        // Given initial state
        fakeUserStatsDao.insertUserStats(UserStats(totalBalance = 0.0, currentExperience = 0, level = 1, maxExperienceForLevel = 100))

        // When adding massive income (amount 300 -> 300 XP)
        // Level 1 -> 2 costs 100, remaining 200
        // Level 2 -> 3 costs 150, remaining 50
        // Expected level 3, current XP 50, max XP 225 (150 * 1.5)
        repository.addTransaction(300.0, "Lottery", TransactionType.INCOME)

        // Then user levels up multiple times
        val updatedStats = fakeUserStatsDao.statsFlow.first()!!
        assertEquals(3, updatedStats.level)
        assertEquals(50, updatedStats.currentExperience)
        assertEquals(225, updatedStats.maxExperienceForLevel)
    }
}
