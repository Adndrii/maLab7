package com.example.lab7.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lab7.model.FinanceItem
import com.example.lab7.ui.theme.AppTheme
import com.example.lab7.ui.theme.ExtendedTheme
import com.example.lab7.ui.theme.ThemePreviews
import com.example.lab7.viewmodel.ListViewModel

// Task 2 — View subscribes to ViewModel state via collectAsStateWithLifecycle
// Navigation callbacks remain as View parameters (Task 5)
@Composable
fun ListScreen(
    viewModel: ListViewModel,
    onItemClick: (Int) -> Unit
) {
    val isLoading     by viewModel.isLoading.collectAsStateWithLifecycle()
    val filteredItems by viewModel.filteredItems.collectAsStateWithLifecycle()
    val filterState   by viewModel.filterState.collectAsStateWithLifecycle()

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Фінансові операції", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))

            // Filter chips — user action passed to ViewModel method (not setState in View)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                viewModel.filterCategories.forEach { category ->
                    FilterChip(
                        selected = filterState == category,
                        onClick = { viewModel.setFilter(category) },
                        label = { Text(category) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Відображено: ${filteredItems.size} операцій",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        HorizontalDivider()

        if (filteredItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "Операцій не знайдено",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredItems, key = { it.id }) { item ->
                    FinanceListItem(item = item, onClick = { onItemClick(item.id) })
                }
            }
        }
    }
}

@Composable
fun FinanceListItem(item: FinanceItem, onClick: () -> Unit) {
    val accentColor = if (item.isExpense) ExtendedTheme.colors.expense else ExtendedTheme.colors.income
    val containerColor = if (item.isExpense) ExtendedTheme.colors.expenseContainer else ExtendedTheme.colors.incomeContainer
    val onContainerColor = if (item.isExpense) ExtendedTheme.colors.onExpenseContainer else ExtendedTheme.colors.onIncomeContainer

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (item.isExpense) Icons.Filled.TrendingDown else Icons.Filled.TrendingUp,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(item.title, style = MaterialTheme.typography.titleSmall, color = onContainerColor)
                    Text(item.date, style = MaterialTheme.typography.bodySmall, color = onContainerColor)
                }
            }
            Text(
                text = if (item.isExpense) "- ${item.amount} грн" else "+ ${item.amount} грн",
                style = MaterialTheme.typography.titleSmall,
                color = accentColor
            )
        }
    }
}

@ThemePreviews
@Composable
fun ListScreenPreview() {
    AppTheme {
        ListScreen(
            viewModel = viewModel(factory = ListViewModel.factory()),
            onItemClick = {}
        )
    }
}
