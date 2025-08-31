package com.tidybitz.spendly.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tidybitz.spendly.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date
import java.util.Calendar

sealed class CategoryState {
    object Loading : CategoryState()
    data class Success(val categoriesMap: Map<ParentCategory, List<SubCategory>>) : CategoryState()
}

data class MonthlyTotal(
    val date: Date,
    val totalAmount: Double
)

data class CategoryBreakdown(
    val category: SubCategory,
    val totalAmount: Double
)

class TransactionViewModel(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao
) : ViewModel() {

    private val _categories = MutableStateFlow<CategoryState>(CategoryState.Loading)
    val categories: StateFlow<CategoryState> = _categories.asStateFlow()

    val allParentCategories: StateFlow<List<ParentCategory>> =
        categoryDao.getAllParentCategories()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList()
            )

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch(Dispatchers.IO) {
            val parentCategories = categoryDao.getAllParentCategoriesList()
            val categoriesMap = mutableMapOf<ParentCategory, List<SubCategory>>()
            parentCategories.forEach { parent ->
                val subCategories = categoryDao.getSubCategoriesList(parent.id)
                categoriesMap[parent] = subCategories
            }
            _categories.value = CategoryState.Success(categoriesMap)
        }
    }

    val transactionsWithDetails: StateFlow<List<TransactionWithDetails>> =
        transactionDao.getAllTransactionsWithDetails()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList()
            )

    val totalExpenses: StateFlow<Double> =
        transactionsWithDetails.map { transactions ->
            transactions
                .filter { it.transaction.type == TransactionType.EXPENSE }
                .sumOf { it.transaction.amount }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = 0.0
        )

    val totalIncome: StateFlow<Double> =
        transactionsWithDetails.map { transactions ->
            transactions
                .filter { it.transaction.type == TransactionType.INCOME }
                .sumOf { it.transaction.amount }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = 0.0
        )

    val monthlyExpenses: StateFlow<List<MonthlyTotal>> =
        transactionsWithDetails.map { transactions ->
            transactions
                .filter { it.transaction.type == TransactionType.EXPENSE }
                .groupBy { transaction ->
                    // Group by month and year
                    val calendar = Calendar.getInstance().apply { time = transaction.transaction.date }
                    Pair(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH))
                }
                .map { (month, transactionsInMonth) ->
                    MonthlyTotal(
                        date = transactionsInMonth.first().transaction.date,
                        totalAmount = transactionsInMonth.sumOf { it.transaction.amount }
                    )
                }
                .sortedBy { it.date }
                .takeLast(6)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val expenseCategoryBreakdown: StateFlow<List<CategoryBreakdown>> =
        transactionsWithDetails.map { transactions ->
            val now = Calendar.getInstance()
            transactions
                .filter { it.transaction.type == TransactionType.EXPENSE }
                .filter { transaction ->
                    // Filter for the current month
                    val transactionDate = Calendar.getInstance().apply { time = transaction.transaction.date }
                    now.get(Calendar.YEAR) == transactionDate.get(Calendar.YEAR) &&
                            now.get(Calendar.MONTH) == transactionDate.get(Calendar.MONTH)
                }
                .groupBy { it.subCategory }
                .map { (subCategory, transactionsInCat) ->
                    CategoryBreakdown(
                        category = subCategory,
                        totalAmount = transactionsInCat.sumOf { it.transaction.amount }
                    )
                }
                .sortedByDescending { it.totalAmount }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val incomeCategoryBreakdown: StateFlow<List<CategoryBreakdown>> =
        transactionsWithDetails.map { transactions ->
            val now = Calendar.getInstance()
            transactions
                .filter { it.transaction.type == TransactionType.INCOME }
                .filter { transaction ->
                    // Filter for the current month
                    val transactionDate = Calendar.getInstance().apply { time = transaction.transaction.date }
                    now.get(Calendar.YEAR) == transactionDate.get(Calendar.YEAR) &&
                            now.get(Calendar.MONTH) == transactionDate.get(Calendar.MONTH)
                }
                .groupBy { it.subCategory }
                .map { (subCategory, transactionsInCat) ->
                    CategoryBreakdown(
                        category = subCategory,
                        totalAmount = transactionsInCat.sumOf { it.transaction.amount }
                    )
                }
                .sortedByDescending { it.totalAmount }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    fun addExpenseTransaction(subCategory: SubCategory, amount: Double, description: String?, date: Date) {
        viewModelScope.launch(Dispatchers.IO) {
            val newTransaction = Transaction(
                subCategoryId = subCategory.id,
                amount = amount,
                currency = "$",
                description = description,
                type = TransactionType.EXPENSE,
                date = date
            )
            transactionDao.insert(newTransaction)
        }
    }

    fun addIncomeTransaction(subCategory: SubCategory, amount: Double, description: String?, date: Date) {
        viewModelScope.launch(Dispatchers.IO) {
            val newTransaction = Transaction(
                subCategoryId = subCategory.id,
                amount = amount,
                currency = "$",
                description = description,
                type = TransactionType.INCOME,
                date = date
            )
            transactionDao.insert(newTransaction)
        }
    }
}

class TransactionViewModelFactory(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TransactionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TransactionViewModel(transactionDao, categoryDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}