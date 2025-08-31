package com.tidybitz.spendly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tidybitz.spendly.R
import com.tidybitz.spendly.data.TransactionType
import com.tidybitz.spendly.data.TransactionWithDetails
import com.tidybitz.spendly.ui.components.AddTransactionDialog
import com.tidybitz.spendly.ui.components.ExpandableFAB
import com.tidybitz.spendly.ui.theme.ExpenseColor
import com.tidybitz.spendly.ui.theme.IncomeColor
import com.tidybitz.spendly.viewmodel.TransactionViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun HomeScreen(transactionViewModel: TransactionViewModel = viewModel()) {
    val transactionsWithDetails by transactionViewModel.transactionsWithDetails.collectAsState()
    val totalExpenses by transactionViewModel.totalExpenses.collectAsState()
    val totalIncome by transactionViewModel.totalIncome.collectAsState()

    val balance = totalIncome - totalExpenses

    var isAddExpenseDialogVisible by remember { mutableStateOf(false) }
    var isAddIncomeDialogVisible by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Dashboard",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            item {
                SummarySection(
                    totalIncome = totalIncome,
                    totalExpenses = totalExpenses,
                    balance = balance
                )
            }
            item {
                Text(
                    text = stringResource(R.string.recent_transactions),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            if (transactionsWithDetails.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.no_transactions),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                items(transactionsWithDetails) { transaction ->
                    TransactionCard(transaction = transaction)
                }
            }
        }

        if (isAddExpenseDialogVisible) {
            AddTransactionDialog(
                transactionType = TransactionType.EXPENSE,
                onDismissRequest = { isAddExpenseDialogVisible = false },
                viewModel = transactionViewModel
            )
        }

        if (isAddIncomeDialogVisible) {
            AddTransactionDialog(
                transactionType = TransactionType.INCOME,
                onDismissRequest = { isAddIncomeDialogVisible = false },
                viewModel = transactionViewModel
            )
        }

        ExpandableFAB(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            onIncomeClick = { isAddIncomeDialogVisible = true },
            onExpenseClick = { isAddExpenseDialogVisible = true }
        )
    }
}

@Composable
fun SummarySection(totalIncome: Double, totalExpenses: Double, balance: Double) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Current Balance",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatCurrency(balance),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (balance >= 0) IncomeColor else ExpenseColor
            )
            Divider(
                modifier = Modifier.fillMaxWidth(0.8f),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SummaryItem(label = stringResource(R.string.income), amount = totalIncome, color = IncomeColor)
                SummaryItem(label = stringResource(R.string.expenses), amount = totalExpenses, color = ExpenseColor)
            }
        }
    }
}

@Composable
fun SummaryItem(label: String, amount: Double, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = color.copy(alpha = 0.8f)
        )
        Text(
            text = formatCurrency(amount),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
fun TransactionCard(transaction: TransactionWithDetails) {
    val isIncome = transaction.transaction.type == TransactionType.INCOME
    val transactionColor = if (isIncome) IncomeColor else ExpenseColor

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon or color indicator for type
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(transactionColor)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.subCategory.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = transaction.transaction.description ?: "",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatCurrency(transaction.transaction.amount),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = transactionColor
                )
                Text(
                    text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(transaction.transaction.date),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

fun formatCurrency(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale.getDefault())
    return format.format(amount)
}