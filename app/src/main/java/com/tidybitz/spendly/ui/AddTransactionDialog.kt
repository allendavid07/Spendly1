package com.tidybitz.spendly.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.tidybitz.spendly.R
import com.tidybitz.spendly.data.SubCategory
import com.tidybitz.spendly.data.TransactionType
import com.tidybitz.spendly.viewmodel.TransactionViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AddTransactionDialog(
    transactionType: TransactionType,
    onDismissRequest: () -> Unit,
    viewModel: TransactionViewModel
) {
    val amount = remember { mutableStateOf("") }
    val description = remember { mutableStateOf("") }
    val selectedDate = remember { mutableStateOf(Calendar.getInstance()) }
    val selectedSubCategory = remember { mutableStateOf<SubCategory?>(null) }
    val showDatePicker = remember { mutableStateOf(false) }
    val showCategoryDialog = remember { mutableStateOf(false) }

    val dialogTitle = if (transactionType == TransactionType.INCOME) {
        stringResource(R.string.add_income)
    } else {
        stringResource(R.string.add_expense)
    }

    if (showCategoryDialog.value) {
        CategorySelectionDialog(
            viewModel = viewModel,
            onDismissRequest = { showCategoryDialog.value = false },
            onCategorySelected = { category ->
                selectedSubCategory.value = category
                showCategoryDialog.value = false
            }
        )
    }

    if (showDatePicker.value) {
        MyDatePickerDialog(
            onDateSelected = { date ->
                selectedDate.value = date
                showDatePicker.value = false
            },
            onDismissRequest = { showDatePicker.value = false }
        )
    }

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier.padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = dialogTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = amount.value,
                    onValueChange = { amount.value = it },
                    label = { Text(stringResource(R.string.amount_label)) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                TransactionInput(
                    label = stringResource(R.string.category_label),
                    value = selectedSubCategory.value?.name ?: "Choose...",
                    onClick = { showCategoryDialog.value = true }
                )

                Spacer(modifier = Modifier.height(16.dp))

                TransactionInput(
                    label = stringResource(R.string.date_label),
                    value = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(selectedDate.value.time),
                    onClick = { showDatePicker.value = true }
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = description.value,
                    onValueChange = { description.value = it },
                    label = { Text(stringResource(R.string.note_label)) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismissRequest) {
                        Text(stringResource(R.string.cancel))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val selectedAmount = amount.value.toDoubleOrNull()
                            if (selectedAmount != null && selectedSubCategory.value != null) {
                                if (transactionType == TransactionType.EXPENSE) {
                                    viewModel.addExpenseTransaction(
                                        subCategory = selectedSubCategory.value!!,
                                        amount = selectedAmount,
                                        description = description.value.ifBlank { null },
                                        date = selectedDate.value.time
                                    )
                                } else {
                                    viewModel.addIncomeTransaction(
                                        subCategory = selectedSubCategory.value!!,
                                        amount = selectedAmount,
                                        description = description.value.ifBlank { null },
                                        date = selectedDate.value.time
                                    )
                                }
                                onDismissRequest()
                            }
                        }
                    ) {
                        Text(stringResource(R.string.add))
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionInput(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = {},
        label = { Text(label) },
        readOnly = true,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    )
}