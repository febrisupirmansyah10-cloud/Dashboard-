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
import androidx.compose.material.icons.filled.CreditCard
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DebtEntity
import com.example.model.DebtStatusFilter
import com.example.ui.components.CurrencyUtils
import com.example.ui.components.DebtItemCard
import com.example.ui.theme.DebtRed
import com.example.ui.theme.DebtRedLight
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.PiutangBlue
import com.example.ui.theme.PiutangBlueLight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DebtScreen(
    debts: List<DebtEntity>,
    searchQuery: String,
    typeFilter: String, // "ALL", "HUTANG", "PIUTANG"
    statusFilter: DebtStatusFilter,
    onSearchQueryChange: (String) -> Unit,
    onTypeFilterChange: (String) -> Unit,
    onStatusFilterChange: (DebtStatusFilter) -> Unit,
    onAddDebtClick: (type: String) -> Unit,
    onRecordPaymentClick: (DebtEntity) -> Unit,
    onViewDetailClick: (DebtEntity) -> Unit,
    onToggleSettledClick: (DebtEntity) -> Unit,
    onShareReminderClick: (DebtEntity) -> Unit,
    onDeleteClick: (DebtEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isHutangOnly = typeFilter == "HUTANG"
    val isPiutangOnly = typeFilter == "PIUTANG"

    val totalPending = debts.filter { !it.isSettled }.sumOf { (it.totalAmount - it.paidAmount).coerceAtLeast(0L) }
    val totalPaid = debts.sumOf { it.paidAmount }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onAddDebtClick(if (typeFilter == "PIUTANG") "PIUTANG" else "HUTANG") },
                containerColor = if (typeFilter == "PIUTANG") PiutangBlue else DebtRed,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_add_debt")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Hutang atau Piutang")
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
                // Top Segmented Type Selector: Semua, Hutang Saya, Piutang Teman
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = typeFilter == "ALL",
                        onClick = { onTypeFilterChange("ALL") },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3)
                    ) {
                        Text("Semua", fontWeight = FontWeight.SemiBold)
                    }
                    SegmentedButton(
                        selected = typeFilter == "HUTANG",
                        onClick = { onTypeFilterChange("HUTANG") },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3)
                    ) {
                        Text("Hutang Saya", fontWeight = FontWeight.SemiBold)
                    }
                    SegmentedButton(
                        selected = typeFilter == "PIUTANG",
                        onClick = { onTypeFilterChange("PIUTANG") },
                        shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3)
                    ) {
                        Text("Piutang", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            item {
                // Search Box
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("debt_search_bar"),
                    placeholder = { Text("Cari nama, no. hp, atau catatan...") },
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

            // Status Filter Chips (Belum Lunas, Lunas, Semua)
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DebtStatusFilter.entries.forEach { status ->
                        FilterChip(
                            selected = statusFilter == status,
                            onClick = { onStatusFilterChange(status) },
                            label = { Text(status.label) },
                            shape = RoundedCornerShape(50)
                        )
                    }
                }
            }

            // Filter Summary Banner
            item {
                val bannerBg = when (typeFilter) {
                    "HUTANG" -> DebtRedLight.copy(alpha = 0.7f)
                    "PIUTANG" -> PiutangBlueLight.copy(alpha = 0.7f)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                }
                val bannerTextColor = when (typeFilter) {
                    "HUTANG" -> DebtRed
                    "PIUTANG" -> PiutangBlue
                    else -> MaterialTheme.colorScheme.primary
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = bannerBg)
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
                                text = when (typeFilter) {
                                    "HUTANG" -> "Sisa Hutang Belum Dibayar"
                                    "PIUTANG" -> "Sisa Piutang Belum Ditagih"
                                    else -> "Sisa Pinjaman Belum Selesai"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = CurrencyUtils.formatRupiah(totalPending),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = bannerTextColor
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Sudah Terbayar",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = CurrencyUtils.formatRupiah(totalPaid),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = IncomeGreen
                            )
                        }
                    }
                }
            }

            // Empty State
            if (debts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CreditCard,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Tidak ada catatan ditemukan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Klik '+' di bawah untuk mencatat hutang atau piutang",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(debts, key = { it.id }) { debt ->
                    DebtItemCard(
                        debt = debt,
                        onRecordPaymentClick = { onRecordPaymentClick(debt) },
                        onViewDetailClick = { onViewDetailClick(debt) },
                        onToggleSettledClick = { onToggleSettledClick(debt) },
                        onShareReminderClick = { onShareReminderClick(debt) },
                        onDeleteClick = { onDeleteClick(debt) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(60.dp))
            }
        }
    }
}
