package com.example.rpgfinance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.rpgfinance.data.local.AppDatabase
import com.example.rpgfinance.repository.FinanceRepository
import com.example.rpgfinance.ui.DashboardScreen
import com.example.rpgfinance.viewmodel.FinanceViewModel
import com.example.rpgfinance.viewmodel.FinanceViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize dependencies manually for simplicity
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = FinanceRepository(database.transactionDao(), database.userStatsDao())

        val viewModel: FinanceViewModel by viewModels {
            FinanceViewModelFactory(repository)
        }

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val userStats by viewModel.userStats.collectAsState()
                    val transactions by viewModel.transactions.collectAsState()

                    DashboardScreen(
                        userStats = userStats,
                        transactions = transactions,
                        onAddTransaction = { amount, desc, type ->
                            viewModel.addTransaction(amount, desc, type)
                        }
                    )
                }
            }
        }
    }
}
