package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.DebtEntity
import com.example.data.local.IncomeEntity
import com.example.ui.components.AddDebtDialog
import com.example.ui.components.AddIncomeDialog
import com.example.ui.components.AddPaymentDialog
import com.example.ui.components.DebtDetailDialog
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.DebtScreen
import com.example.ui.screens.IncomeScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.theme.CatatHutangTheme
import com.example.ui.theme.TealPrimary
import com.example.viewmodel.FinanceViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: FinanceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CatatHutangTheme {
                MainAppScreen(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: FinanceViewModel) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Dialog States
    var showAddIncomeDialog by remember { mutableStateOf(false) }
    var showAddDebtDialog by remember { mutableStateOf(false) }
    var addDebtInitialType by remember { mutableStateOf("HUTANG") }

    var debtForPayment by remember { mutableStateOf<DebtEntity?>(null) }
    var debtForDetail by remember { mutableStateOf<DebtEntity?>(null) }
    var debtToDelete by remember { mutableStateOf<DebtEntity?>(null) }
    var incomeToDelete by remember { mutableStateOf<IncomeEntity?>(null) }

    var showMenuDropdown by remember { mutableStateOf(false) }

    fun shareText(text: String, title: String) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, title)
        context.startActivity(shareIntent)
    }

    fun openWhatsAppReminder(debt: DebtEntity) {
        val message = viewModel.generateWhatsAppReminder(debt)
        val phoneDigits = debt.contactPhone.replace(Regex("[^0-9]"), "")
        if (phoneDigits.isNotBlank()) {
            val formattedPhone = if (phoneDigits.startsWith("0")) {
                "62" + phoneDigits.substring(1)
            } else phoneDigits

            val url = "https://api.whatsapp.com/send?phone=$formattedPhone&text=${Uri.encode(message)}"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                // Fallback to regular share if WhatsApp isn't installed
                shareText(message, "Kirim Pengingat Tagihan")
            }
        } else {
            shareText(message, "Kirim Pengingat Tagihan")
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (uiState.selectedTab) {
                            0 -> "Ringkasan Keuangan"
                            1 -> "Buku Pemasukan"
                            2 -> "Buku Hutang & Piutang"
                            3 -> "Kalkulator Pelunasan"
                            else -> "Hutang & Pemasukan"
                        },
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = {
                    IconButton(onClick = { shareText(viewModel.generateShareableSummary(), "Bagikan Laporan") }) {
                        Icon(Icons.Default.Share, contentDescription = "Bagikan Laporan")
                    }

                    Box {
                        IconButton(onClick = { showMenuDropdown = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu Lainnya")
                        }
                        DropdownMenu(
                            expanded = showMenuDropdown,
                            onDismissRequest = { showMenuDropdown = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Isi Contoh Data Simulasi") },
                                onClick = {
                                    showMenuDropdown = false
                                    viewModel.loadSampleData()
                                    Toast.makeText(context, "Contoh data berhasil dimuat!", Toast.LENGTH_SHORT).show()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Bagikan Ringkasan") },
                                onClick = {
                                    showMenuDropdown = false
                                    shareText(viewModel.generateShareableSummary(), "Bagikan Ringkasan Keuangan")
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                // Tab 0: Ringkasan
                NavigationBarItem(
                    selected = uiState.selectedTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.selectedTab == 0) Icons.Default.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet,
                            contentDescription = "Ringkasan"
                        )
                    },
                    label = { Text("Ringkasan") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_overview")
                )

                // Tab 1: Pemasukan
                NavigationBarItem(
                    selected = uiState.selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.selectedTab == 1) Icons.Default.Payments else Icons.Outlined.Payments,
                            contentDescription = "Pemasukan"
                        )
                    },
                    label = { Text("Pemasukan") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_income")
                )

                // Tab 2: Hutang & Piutang
                NavigationBarItem(
                    selected = uiState.selectedTab == 2,
                    onClick = { viewModel.selectTab(2) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.selectedTab == 2) Icons.Default.CreditCard else Icons.Outlined.CreditCard,
                            contentDescription = "Buku Hutang"
                        )
                    },
                    label = { Text("Buku Hutang") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_debts")
                )

                // Tab 3: Kalkulator
                NavigationBarItem(
                    selected = uiState.selectedTab == 3,
                    onClick = { viewModel.selectTab(3) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.selectedTab == 3) Icons.Default.Calculate else Icons.Outlined.Calculate,
                            contentDescription = "Kalkulator"
                        )
                    },
                    label = { Text("Kalkulator") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_tab_calculator")
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (uiState.selectedTab) {
                0 -> OverviewScreen(
                    summary = uiState.summary,
                    recentIncomes = uiState.incomeList,
                    urgentDebts = uiState.debtList.filter { !it.isSettled },
                    onAddIncomeClick = { showAddIncomeDialog = true },
                    onAddDebtClick = {
                        addDebtInitialType = "HUTANG"
                        showAddDebtDialog = true
                    },
                    onNavigateToIncome = { viewModel.selectTab(1) },
                    onNavigateToDebts = { viewModel.selectTab(2) },
                    onNavigateToCalculator = { viewModel.selectTab(3) },
                    onShareSummaryClick = { shareText(viewModel.generateShareableSummary(), "Bagikan Ringkasan") },
                    onLoadSampleDataClick = {
                        viewModel.loadSampleData()
                        Toast.makeText(context, "Contoh data simulasi dimuat!", Toast.LENGTH_SHORT).show()
                    },
                    onRecordPaymentClick = { debtForPayment = it },
                    onViewDebtDetailClick = { debtForDetail = it },
                    onToggleDebtSettledClick = { viewModel.toggleDebtSettled(it) },
                    onShareDebtReminderClick = { openWhatsAppReminder(it) },
                    onDeleteDebtClick = { debtToDelete = it },
                    onDeleteIncomeClick = { incomeToDelete = it }
                )

                1 -> IncomeScreen(
                    incomes = uiState.filteredIncome,
                    searchQuery = uiState.incomeSearchQuery,
                    categoryFilter = uiState.incomeCategoryFilter,
                    timeFilter = uiState.incomeTimeFilter,
                    onSearchQueryChange = { viewModel.setIncomeSearchQuery(it) },
                    onCategoryFilterChange = { viewModel.setIncomeCategoryFilter(it) },
                    onTimeFilterChange = { viewModel.setIncomeTimeFilter(it) },
                    onAddIncomeClick = { showAddIncomeDialog = true },
                    onDeleteIncomeClick = { incomeToDelete = it }
                )

                2 -> DebtScreen(
                    debts = uiState.filteredDebts,
                    searchQuery = uiState.debtSearchQuery,
                    typeFilter = uiState.debtTypeFilter,
                    statusFilter = uiState.debtStatusFilter,
                    onSearchQueryChange = { viewModel.setDebtSearchQuery(it) },
                    onTypeFilterChange = { viewModel.setDebtTypeFilter(it) },
                    onStatusFilterChange = { viewModel.setDebtStatusFilter(it) },
                    onAddDebtClick = { initialType ->
                        addDebtInitialType = initialType
                        showAddDebtDialog = true
                    },
                    onRecordPaymentClick = { debtForPayment = it },
                    onViewDetailClick = { debtForDetail = it },
                    onToggleSettledClick = { viewModel.toggleDebtSettled(it) },
                    onShareReminderClick = { openWhatsAppReminder(it) },
                    onDeleteClick = { debtToDelete = it }
                )

                3 -> CalculatorScreen(
                    summary = uiState.summary,
                    monthlyBudget = uiState.payoffMonthlyBudget,
                    payoffPlan = uiState.payoffPlan,
                    onBudgetChange = { viewModel.setPayoffMonthlyBudget(it) }
                )
            }
        }
    }

    // Add Income Dialog
    if (showAddIncomeDialog) {
        AddIncomeDialog(
            onDismiss = { showAddIncomeDialog = false },
            onSave = { title, amount, category, dateMillis, note ->
                viewModel.addIncome(title, amount, category, dateMillis, note)
                showAddIncomeDialog = false
                Toast.makeText(context, "Pemasukan berhasil dicatat", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Add Debt Dialog
    if (showAddDebtDialog) {
        AddDebtDialog(
            initialType = addDebtInitialType,
            onDismiss = { showAddDebtDialog = false },
            onSave = { type, personName, totalAmount, dueDateMillis, contactPhone, notes ->
                viewModel.addDebt(type, personName, totalAmount, dueDateMillis, contactPhone, notes)
                showAddDebtDialog = false
                val label = if (type == "HUTANG") "Hutang" else "Piutang"
                Toast.makeText(context, "$label berhasil dicatat", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Record Payment Dialog
    debtForPayment?.let { debt ->
        AddPaymentDialog(
            debt = debt,
            onDismiss = { debtForPayment = null },
            onConfirm = { amount, dateMillis, note ->
                viewModel.recordPayment(debt.id, amount, dateMillis, note)
                debtForPayment = null
                Toast.makeText(context, "Pembayaran berhasil disimpan", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // View Debt Detail & History Dialog
    debtForDetail?.let { debt ->
        DebtDetailDialog(
            debt = debt,
            paymentsFlow = viewModel.getPaymentsForDebt(debt.id),
            onDismiss = { debtForDetail = null },
            onDeletePayment = { payment -> viewModel.deletePayment(payment) },
            onSendWhatsApp = { openWhatsAppReminder(it) }
        )
    }

    // Delete Debt Confirmation Dialog
    debtToDelete?.let { debt ->
        AlertDialog(
            onDismissRequest = { debtToDelete = null },
            title = { Text("Hapus Catatan?") },
            text = { Text("Apakah Anda yakin ingin menghapus catatan ${if (debt.type == "HUTANG") "hutang" else "piutang"} '${debt.personName}'?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteDebt(debt)
                        debtToDelete = null
                        Toast.makeText(context, "Catatan dihapus", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { debtToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }

    // Delete Income Confirmation Dialog
    incomeToDelete?.let { income ->
        AlertDialog(
            onDismissRequest = { incomeToDelete = null },
            title = { Text("Hapus Pemasukan?") },
            text = { Text("Apakah Anda yakin ingin menghapus catatan pemasukan '${income.title}' sebesar Rp ${income.amount}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteIncome(income)
                        incomeToDelete = null
                        Toast.makeText(context, "Pemasukan dihapus", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { incomeToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}
