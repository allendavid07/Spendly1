package com.tidybitz.spendly.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.tidybitz.spendly.R

@Composable
fun ExpandableFAB(
    onIncomeClick: () -> Unit,
    onExpenseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val expanded = remember { mutableStateOf(false) }

    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.End
    ) {
        AnimatedVisibility(
            visible = expanded.value,
            enter = fadeIn(animationSpec = tween(durationMillis = 300)),
            exit = fadeOut(animationSpec = tween(durationMillis = 300))
        ) {
            Column(horizontalAlignment = Alignment.End) {
                SmallFloatingActionButton(
                    onClick = onIncomeClick,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(text = stringResource(R.string.income))
                }
                SmallFloatingActionButton(
                    onClick = onExpenseClick,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(text = stringResource(R.string.expenses))
                }
            }
        }
        FloatingActionButton(
            onClick = { expanded.value = !expanded.value },
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add")
        }
    }
}