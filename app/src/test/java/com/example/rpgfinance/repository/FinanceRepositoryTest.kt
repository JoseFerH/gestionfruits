package com.example.rpgfinance.repository

import com.example.rpgfinance.data.local.TransactionDao
import com.example.rpgfinance.data.local.UserStatsDao
import com.example.rpgfinance.data.model.Transaction
import com.example.rpgfinance.data.model.TransactionType
import com.example.rpgfinance.data.model.UserStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class FakeUserStatsDao : UserStatsDao {
    private val statsFlow = MutableStateFlow<UserStats?>(UserStats())
    var latestStats: UserStats? = UserStats()
        private set

    override fun getUserStats(): Flow<UserStats?> = statsFlow

    override suspend fun insertUserStats(userStats: UserStats) {
        latestStats = userStats
        statsFlow.value = userStats
    }

    override suspend fun updateUserStats(userStats: UserStats) {
        latestStats = userStats
        statsFlow.value = userStats
    }
}

class FakeTransactionDao : TransactionDao {
    val transactions = mutableListOf<Transaction>()

    override fun getAllTransactions(): Flow<List<Transaction>> {
        return MutableStateFlow(transactions.toList())
    }

    override suspend fun insertTransaction(transaction: Transaction) {
        transactions.add(transaction)
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        transactions.remove(transaction)
    }
}

class FinanceRepositoryTest {

    private lateinit var fakeUserStatsDao: FakeUserStatsDao
    private lateinit var fakeTransactionDao: FakeTransactionDao
    private lateinit var repository: FinanceRepository

    @Before
    fun setup() {
        fakeUserStatsDao = FakeUserStatsDao()
        fakeTransactionDao = FakeTransactionDao()
        repository = FinanceRepository(fakeTransactionDao, fakeUserStatsDao)
    }

    @Test
    fun `no level up when experience gained is less than maxExp`() = runBlocking {
        // Initial state: Level 1, 0 EXP, 100 maxExp
        repository.addTransaction(50.0, "Test Income", TransactionType.INCOME)

        val updatedStats = fakeUserStatsDao.latestStats!!
        assertEquals(1, updatedStats.level)
        assertEquals(50, updatedStats.currentExperience)
        assertEquals(100, updatedStats.maxExperienceForLevel)
    }

    @Test
    fun `single level up with excess experience`() = runBlocking {
        // Initial state: Level 1, 0 EXP, 100 maxExp
        repository.addTransaction(150.0, "Test Income", TransactionType.INCOME)

        // 150 exp. 150 >= 100. Level up.
        // new EXP = 50. maxExp = 100 * 1.5 = 150.
        val updatedStats = fakeUserStatsDao.latestStats!!
        assertEquals(2, updatedStats.level)
        assertEquals(50, updatedStats.currentExperience)
        assertEquals(150, updatedStats.maxExperienceForLevel)
    }

    @Test
    fun `exact experience needed for level up`() = runBlocking {
        // Initial state: Level 1, 0 EXP, 100 maxExp
        repository.addTransaction(100.0, "Test Income", TransactionType.INCOME)

        // 100 exp. 100 >= 100. Level up.
        // new EXP = 0. maxExp = 100 * 1.5 = 150.
        val updatedStats = fakeUserStatsDao.latestStats!!
        assertEquals(2, updatedStats.level)
        assertEquals(0, updatedStats.currentExperience)
        assertEquals(150, updatedStats.maxExperienceForLevel)
    }

    @Test
    fun `multiple level ups triggered by a large transaction`() = runBlocking {
        // Initial state: Level 1, 0 EXP, 100 maxExp
        repository.addTransaction(1000.0, "Massive Income", TransactionType.INCOME)

        // Level 1 -> 2: cost 100, remaining 900. Next maxExp = 150
        // Level 2 -> 3: cost 150, remaining 750. Next maxExp = 225
        // Level 3 -> 4: cost 225, remaining 525. Next maxExp = 337
        // Level 4 -> 5: cost 337, remaining 188. Next maxExp = 505
        // 188 < 505, loop ends.

        val updatedStats = fakeUserStatsDao.latestStats!!
        assertEquals(5, updatedStats.level)
        assertEquals(188, updatedStats.currentExperience)
        assertEquals(505, updatedStats.maxExperienceForLevel)
    }
}
