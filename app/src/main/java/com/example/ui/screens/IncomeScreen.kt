package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.IncomeEntity
import com.example.model.DEFAULT_INCOME_CATEGORIES
import com.example.model.IncomeTimeFilter
import com.example.ui.components.CurrencyUtils
import com.example.ui.components.IncomeItemCard
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.IncomeGreenLight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IncomeScreen(
    incomes: List<IncomeEntity>,
    searchQuery: String,
    categoryFilter: String,
    timeFilter: IncomeTimeFilter,
    onSearchQueryChange: (String) -> Unit,
    onCategoryFilterChange: (String) -> Unit,
    onTimeFilterChange: (IncomeTimeFilter) -> Unit,
    onAddIncomeClick: () -> Unit,
    onDeleteIncomeClick: (IncomeEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalFilteredIncome = incomes.sumOf { it.amount }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddIncomeClick,
                containerColor = IncomeGreen,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_add_income")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Pemasukan")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                // Search Box
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("income_search_bar"),
                    placeholder = { Text("Cari pemasukan...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Cari")
                    },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp)
                )
            }

            // Time Filter Chips
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IncomeTimeFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = timeFilter == filter,
                            onClick = { onTimeFilterChange(filter) },
                            label = { Text(filter.label) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = IncomeGreenLight,
                                selectedLabelColor = IncomeGreen
                            )
                        )
                    }
                }
            }

            // Category Filter Chips
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = categoryFilter == "ALL",
                        onClick = { onCategoryFilterChange("ALL") },
                        label = { Text("Semua Kategori") },
                        shape = RoundedCornerShape(50)
                    )
                    DEFAULT_INCOME_CATEGORIES.forEach { category ->
                        FilterChip(
                            selected = categoryFilter.equals(category.name, ignoreCase = true),
                            onClick = { onCategoryFilterChange(category.name) },
                            label = { Text(category.name) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }
            }

            // Total Filtered Stats Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = IncomeGreenLight.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Total Pemasukan (${incomes.size} transaksi)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = CurrencyUtils.formatRupiah(totalFilteredIncome),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = IncomeGreen
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = null,
                            tint = IncomeGreen,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            // Empty State
            if (incomes.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Belum ada catatan pemasukan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Klik tombol '+' di bawah untuk mencatat pemasukan baru",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(incomes, key = { it.id }) { income ->
                    IncomeItemCard(
                        income = income,
                        onDeleteClick = { onDeleteIncomeClick(income) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(60.dp))
            }
        }
    }
}
