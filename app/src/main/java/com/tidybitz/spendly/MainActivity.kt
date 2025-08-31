package com.tidybitz.spendly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.tidybitz.spendly.data.AppDatabase
import com.tidybitz.spendly.ui.screens.HomeScreen
import com.tidybitz.spendly.ui.theme.SpendlyTheme
import com.tidybitz.spendly.viewmodel.TransactionViewModel
import com.tidybitz.spendly.viewmodel.TransactionViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize the database and DAOs
        val database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "spendly-database"
        ).build()

        val transactionDao = database.transactionDao()
        val categoryDao = database.categoryDao()

        setContent {
            SpendlyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val transactionViewModel: TransactionViewModel = viewModel(
                        factory = TransactionViewModelFactory(transactionDao, categoryDao)
                    )
                    HomeScreen(transactionViewModel = transactionViewModel)
                }
            }
        }
    }
}