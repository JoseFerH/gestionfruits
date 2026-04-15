package com.example.rpgfinance.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.rpgfinance.data.model.Transaction
import com.example.rpgfinance.data.model.TransactionType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(org.robolectric.RobolectricTestRunner::class)
class TransactionDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var transactionDao: TransactionDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(
            context, AppDatabase::class.java
        ).build()
        transactionDao = db.transactionDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    fun insertAndGetTransactionsOrderedByDate() = runBlocking {
        val transaction1 = Transaction(id = 1, amount = 100.0, description = "Groceries", type = TransactionType.EXPENSE, date = 1000L, experienceGained = 10)
        val transaction2 = Transaction(id = 2, amount = 200.0, description = "Salary", type = TransactionType.INCOME, date = 3000L, experienceGained = 20)
        val transaction3 = Transaction(id = 3, amount = 50.0, description = "Snacks", type = TransactionType.EXPENSE, date = 2000L, experienceGained = 5)

        transactionDao.insertTransaction(transaction1)
        transactionDao.insertTransaction(transaction2)
        transactionDao.insertTransaction(transaction3)

        val transactions = transactionDao.getAllTransactions().first()

        assertEquals(3, transactions.size)
        // Should be ordered by date DESC: transaction2 (3000L), transaction3 (2000L), transaction1 (1000L)
        assertEquals(transaction2, transactions[0])
        assertEquals(transaction3, transactions[1])
        assertEquals(transaction1, transactions[2])
    }

    @Test
    fun deleteTransaction() = runBlocking {
        val transaction = Transaction(id = 1, amount = 100.0, description = "Groceries", type = TransactionType.EXPENSE, date = 1000L, experienceGained = 10)
        transactionDao.insertTransaction(transaction)

        var transactions = transactionDao.getAllTransactions().first()
        assertEquals(1, transactions.size)

        transactionDao.deleteTransaction(transaction)
        transactions = transactionDao.getAllTransactions().first()
        assertEquals(0, transactions.size)
    }
}
