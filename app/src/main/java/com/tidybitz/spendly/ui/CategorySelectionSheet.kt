package com.tidybitz.spendly.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.accompanist.flowlayout.FlowRow
import com.tidybitz.spendly.data.SubCategory
import com.tidybitz.spendly.viewmodel.CategoryState
import com.tidybitz.spendly.viewmodel.TransactionViewModel

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CategorySelectionSheet(
    viewModel: TransactionViewModel,
    onCategorySelected: (SubCategory) -> Unit
) {
    val categoriesState by viewModel.categories.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search categories...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )

        LazyColumn {
            when (val state = categoriesState) {
                is CategoryState.Loading -> {
                    item { CircularProgressIndicator() }
                }
                is CategoryState.Success -> {
                    state.categoriesMap.forEach { (parent, subCategories) ->
                        stickyHeader {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(parent.emoji)
                                    Spacer(Modifier.width(8.dp))
                                    Text(parent.name, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                        item {
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp, bottom = 16.dp, start = 8.dp, end = 8.dp),
                                mainAxisSpacing = 8.dp,
                                crossAxisSpacing = 4.dp
                            ) {
                                subCategories.forEach { subCategory ->
                                    AssistChip(
                                        onClick = { onCategorySelected(subCategory) },
                                        label = { Text(subCategory.name) },
                                        leadingIcon = { Text(subCategory.emoji) }
                                    )
                                }
                                // Placeholder for "Add subcategory" button
                                AssistChip(
                                    onClick = { /* TODO: Implement add subcategory feature */ },
                                    label = { Text("Add") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Add,
                                            contentDescription = "Add Subcategory"
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}