package com.tidybitz.spendly.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction as DbTransaction // Use an alias to avoid name clash
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert
    fun insert(transaction: Transaction): Long

    // This is an advanced query that fetches transactions and their related subcategory data together.
    @DbTransaction
    @Query("SELECT * FROM transactions ORDER BY id DESC")
    fun getAllTransactionsWithDetails(): Flow<List<TransactionWithDetails>>
}