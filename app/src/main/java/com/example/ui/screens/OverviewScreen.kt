package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DebtEntity
import com.example.data.local.IncomeEntity
import com.example.model.FinancialSummary
import com.example.ui.components.CurrencyUtils
import com.example.ui.components.DebtItemCard
import com.example.ui.components.DueStatusType
import com.example.ui.components.FinancialCard
import com.example.ui.components.IncomeItemCard
import com.example.ui.theme.DebtRed
import com.example.ui.theme.DebtRedLight
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.IncomeGreenLight
import com.example.ui.theme.PiutangBlue
import com.example.ui.theme.PiutangBlueLight
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberLight

@Composable
fun OverviewScreen(
    summary: FinancialSummary,
    recentIncomes: List<IncomeEntity>,
    urgentDebts: List<DebtEntity>,
    onAddIncomeClick: () -> Unit,
    onAddDebtClick: () -> Unit,
    onNavigateToIncome: () -> Unit,
    onNavigateToDebts: () -> Unit,
    onNavigateToCalculator: () -> Unit,
    onShareSummaryClick: () -> Unit,
    onLoadSampleDataClick: () -> Unit,
    onRecordPaymentClick: (DebtEntity) -> Unit,
    onViewDebtDetailClick: (DebtEntity) -> Unit,
    onToggleDebtSettledClick: (DebtEntity) -> Unit,
    onShareDebtReminderClick: (DebtEntity) -> Unit,
    onDeleteDebtClick: (DebtEntity) -> Unit,
    onDeleteIncomeClick: (IncomeEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            // Financial Hero Summary Card
            FinancialCard(summary = summary)
        }

        // Quick Action Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionButton(
                    title = "+ Pemasukan",
                    subtitle = "Catat Masuk",
                    color = IncomeGreen,
                    backgroundColor = IncomeGreenLight,
                    icon = Icons.Default.Payments,
                    onClick = onAddIncomeClick,
                    modifier = Modifier.weight(1f),
                    testTag = "quick_add_income_btn"
                )

                QuickActionButton(
                    title = "+ Hutang",
                    subtitle = "Catat Pinjaman",
                    color = DebtRed,
                    backgroundColor = DebtRedLight,
                    icon = Icons.Default.CreditCard,
                    onClick = onAddDebtClick,
                    modifier = Modifier.weight(1f),
                    testTag = "quick_add_debt_btn"
                )

                QuickActionButton(
                    title = "Kalkulator",
                    subtitle = "Bebas Hutang",
                    color = MaterialTheme.colorScheme.primary,
                    backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                    icon = Icons.Default.AutoGraph,
                    onClick = onNavigateToCalculator,
                    modifier = Modifier.weight(1f),
                    testTag = "quick_calculator_btn"
                )
            }
        }

        // Action banner: Share summary or Load sample
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bagikan Ringkasan Keuangan",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (summary.totalIncome == 0L && summary.totalDebtRemaining == 0L) {
                            FilledTonalButton(
                                onClick = onLoadSampleDataClick,
                                shape = RoundedCornerShape(50)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Isi Contoh Data", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        Button(
                            onClick = onShareSummaryClick,
                            shape = RoundedCornerShape(50)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Bagikan", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Urgent / Pending Debts Section
        if (urgentDebts.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hutang & Piutang Aktif",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Lihat Semua",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onNavigateToDebts() }
                    )
                }
            }

            items(urgentDebts.take(3), key = { "debt_${it.id}" }) { debt ->
                DebtItemCard(
                    debt = debt,
                    onRecordPaymentClick = { onRecordPaymentClick(debt) },
                    onViewDetailClick = { onViewDebtDetailClick(debt) },
                    onToggleSettledClick = { onToggleDebtSettledClick(debt) },
                    onShareReminderClick = { onShareDebtReminderClick(debt) },
                    onDeleteClick = { onDeleteDebtClick(debt) }
                )
            }
        }

        // Recent Incomes Section
        if (recentIncomes.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pemasukan Terbaru",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Lihat Semua",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onNavigateToIncome() }
                    )
                }
            }

            items(recentIncomes.take(3), key = { "inc_${it.id}" }) { income ->
                IncomeItemCard(
                    income = income,
                    onDeleteClick = { onDeleteIncomeClick(income) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QuickActionButton(
    title: String,
    subtitle: String,
    color: Color,
    backgroundColor: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Surface(
        modifier = modifier
            .testTag(testTag)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = color,
                fontSize = 12.sp,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                maxLines = 1
            )
        }
    }
}
