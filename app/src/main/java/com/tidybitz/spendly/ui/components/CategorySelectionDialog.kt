package com.tidybitz.spendly.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.google.accompanist.flowlayout.FlowRow
import com.tidybitz.spendly.R
import com.tidybitz.spendly.data.ParentCategory
import com.tidybitz.spendly.data.SubCategory
import com.tidybitz.spendly.viewmodel.CategoryState
import com.tidybitz.spendly.viewmodel.TransactionViewModel

@Composable
fun CategorySelectionDialog(
    viewModel: TransactionViewModel,
    onDismissRequest: () -> Unit,
    onCategorySelected: (SubCategory) -> Unit
) {
    val categoryState by viewModel.categories.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text(stringResource(R.string.search_categories)) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                when (val state = categoryState) {
                    is CategoryState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    is CategoryState.Success -> {
                        val filteredCategories = state.categoriesMap.entries.mapNotNull { (parent, subs) ->
                            val filteredSubs = subs.filter {
                                it.name.contains(searchQuery, ignoreCase = true)
                            }
                            if (filteredSubs.isNotEmpty()) parent to filteredSubs else null
                        }.toMap()

                        LazyColumn {
                            filteredCategories.forEach { (parent, subcategories) ->
                                item {
                                    CategoryHeader(parent)
                                }
                                item {
                                    SubCategoryChips(subcategories, onCategorySelected)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryHeader(parentCategory: ParentCategory) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${parentCategory.emoji} ${parentCategory.name}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "+ Add subcategory",
            modifier = Modifier.clickable { /* TODO: Implement add subcategory */ },
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun SubCategoryChips(subCategories: List<SubCategory>, onCategorySelected: (SubCategory) -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        mainAxisSpacing = 8.dp,
        crossAxisSpacing = 8.dp
    ) {
        subCategories.forEach { sub ->
            InputChip(
                selected = false,
                onClick = { onCategorySelected(sub) },
                label = { Text(text = "${sub.emoji} ${sub.name}") }
            )
        }
    }
}