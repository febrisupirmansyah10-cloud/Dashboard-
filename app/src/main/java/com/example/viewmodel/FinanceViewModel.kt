package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.DebtEntity
import com.example.data.local.DebtPaymentEntity
import com.example.data.local.IncomeEntity
import com.example.data.repository.FinanceRepository
import com.example.model.DebtStatusFilter
import com.example.model.FinancialSummary
import com.example.model.IncomeTimeFilter
import com.example.model.PayoffPlan
import com.example.model.PayoffStrategyItem
import com.example.ui.components.CurrencyUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class FinanceUiState(
    val incomeList: List<IncomeEntity> = emptyList(),
    val debtList: List<DebtEntity> = emptyList(),
    val filteredIncome: List<IncomeEntity> = emptyList(),
    val filteredDebts: List<DebtEntity> = emptyList(),
    val summary: FinancialSummary = FinancialSummary(),
    val selectedTab: Int = 0, // 0: Ringkasan, 1: Pemasukan, 2: Buku Hutang, 3: Kalkulator
    val incomeSearchQuery: String = "",
    val incomeCategoryFilter: String = "ALL",
    val incomeTimeFilter: IncomeTimeFilter = IncomeTimeFilter.ALL,
    val debtSearchQuery: String = "",
    val debtTypeFilter: String = "ALL", // ALL, HUTANG, PIUTANG
    val debtStatusFilter: DebtStatusFilter = DebtStatusFilter.ALL,
    val payoffMonthlyBudget: Long = 1000000L,
    val payoffPlan: PayoffPlan? = null,
    val isDemoDataLoaded: Boolean = false
)

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = FinanceRepository(
        incomeDao = database.incomeDao(),
        debtDao = database.debtDao(),
        debtPaymentDao = database.debtPaymentDao()
    )

    private val _selectedTab = MutableStateFlow(0)
    private val _incomeSearchQuery = MutableStateFlow("")
    private val _incomeCategoryFilter = MutableStateFlow("ALL")
    private val _incomeTimeFilter = MutableStateFlow(IncomeTimeFilter.ALL)

    private val _debtSearchQuery = MutableStateFlow("")
    private val _debtTypeFilter = MutableStateFlow("ALL")
    private val _debtStatusFilter = MutableStateFlow(DebtStatusFilter.ALL)

    private val _payoffMonthlyBudget = MutableStateFlow(1500000L)

    val allIncome: StateFlow<List<IncomeEntity>> = repository.allIncome
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDebts: StateFlow<List<DebtEntity>> = repository.allDebts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<FinanceUiState> = combine(
        allIncome,
        allDebts,
        _selectedTab,
        _incomeSearchQuery,
        _incomeCategoryFilter,
        _incomeTimeFilter,
        _debtSearchQuery,
        _debtTypeFilter,
        _debtStatusFilter,
        _payoffMonthlyBudget
    ) { args ->
        val incomes = args[0] as List<IncomeEntity>
        val debts = args[1] as List<DebtEntity>
        val tab = args[2] as Int
        val incSearch = args[3] as String
        val incCat = args[4] as String
        val incTime = args[5] as IncomeTimeFilter
        val debtSearch = args[6] as String
        val debtType = args[7] as String
        val debtStatus = args[8] as DebtStatusFilter
        val payoffBudget = args[9] as Long

        // Calculate Summary
        val nowCal = Calendar.getInstance()
        val currentMonth = nowCal.get(Calendar.MONTH)
        val currentYear = nowCal.get(Calendar.YEAR)

        var totalIncome = 0L
        var totalIncomeThisMonth = 0L
        incomes.forEach { item ->
            totalIncome += item.amount
            val itemCal = Calendar.getInstance().apply { timeInMillis = item.dateMillis }
            if (itemCal.get(Calendar.MONTH) == currentMonth && itemCal.get(Calendar.YEAR) == currentYear) {
                totalIncomeThisMonth += item.amount
            }
        }

        var totalDebtRemaining = 0L
        var totalDebtPaid = 0L
        var totalPiutangRemaining = 0L
        var totalPiutangPaid = 0L
        var activeDebtCount = 0
        var activePiutangCount = 0

        debts.forEach { debt ->
            val remaining = (debt.totalAmount - debt.paidAmount).coerceAtLeast(0L)
            if (debt.type == "HUTANG") {
                totalDebtPaid += debt.paidAmount
                if (!debt.isSettled) {
                    totalDebtRemaining += remaining
                    activeDebtCount++
                }
            } else {
                totalPiutangPaid += debt.paidAmount
                if (!debt.isSettled) {
                    totalPiutangRemaining += remaining
                    activePiutangCount++
                }
            }
        }

        val summary = FinancialSummary(
            totalIncome = totalIncome,
            totalIncomeThisMonth = totalIncomeThisMonth,
            totalDebtRemaining = totalDebtRemaining,
            totalDebtPaid = totalDebtPaid,
            totalPiutangRemaining = totalPiutangRemaining,
            totalPiutangPaid = totalPiutangPaid,
            activeDebtCount = activeDebtCount,
            activePiutangCount = activePiutangCount
        )

        // Filter Incomes
        val filteredIncomes = incomes.filter { item ->
            val matchesSearch = incSearch.isBlank() ||
                    item.title.contains(incSearch, ignoreCase = true) ||
                    item.note.contains(incSearch, ignoreCase = true) ||
                    item.category.contains(incSearch, ignoreCase = true)

            val matchesCategory = incCat == "ALL" || item.category.equals(incCat, ignoreCase = true)

            val matchesTime = when (incTime) {
                IncomeTimeFilter.ALL -> true
                IncomeTimeFilter.THIS_MONTH -> {
                    val itemCal = Calendar.getInstance().apply { timeInMillis = item.dateMillis }
                    itemCal.get(Calendar.MONTH) == currentMonth && itemCal.get(Calendar.YEAR) == currentYear
                }
                IncomeTimeFilter.LAST_30_DAYS -> {
                    val thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
                    item.dateMillis >= thirtyDaysAgo
                }
                IncomeTimeFilter.THIS_YEAR -> {
                    val itemCal = Calendar.getInstance().apply { timeInMillis = item.dateMillis }
                    itemCal.get(Calendar.YEAR) == currentYear
                }
            }

            matchesSearch && matchesCategory && matchesTime
        }

        // Filter Debts
        val filteredDebts = debts.filter { debt ->
            val matchesSearch = debtSearch.isBlank() ||
                    debt.personName.contains(debtSearch, ignoreCase = true) ||
                    debt.notes.contains(debtSearch, ignoreCase = true) ||
                    debt.contactPhone.contains(debtSearch, ignoreCase = true)

            val matchesType = debtType == "ALL" || debt.type.equals(debtType, ignoreCase = true)

            val matchesStatus = when (debtStatus) {
                DebtStatusFilter.ALL -> true
                DebtStatusFilter.UNPAID -> !debt.isSettled
                DebtStatusFilter.SETTLED -> debt.isSettled
            }

            matchesSearch && matchesType && matchesStatus
        }

        // Calculate Payoff Plan
        val activeDebtsOnly = debts.filter { it.type == "HUTANG" && !it.isSettled }
            .sortedBy { (it.totalAmount - it.paidAmount) } // Snowball: smallest first

        val payoffPlan = if (activeDebtsOnly.isNotEmpty() && payoffBudget > 0) {
            var currentMonthOffset = 0
            val items = mutableListOf<PayoffStrategyItem>()
            var remainingMonthlyAllocation = payoffBudget

            activeDebtsOnly.forEach { item ->
                val remAmount = (item.totalAmount - item.paidAmount).coerceAtLeast(0L)
                val monthsToPay = ((remAmount + payoffBudget - 1) / payoffBudget).toInt().coerceAtLeast(1)
                items.add(
                    PayoffStrategyItem(
                        debtName = item.personName,
                        remainingAmount = remAmount,
                        monthlyPayment = payoffBudget.coerceAtMost(remAmount),
                        monthsToSettle = monthsToPay
                    )
                )
            }

            val totalActiveDebt = activeDebtsOnly.sumOf { (it.totalAmount - it.paidAmount).coerceAtLeast(0L) }
            val totalMonths = ((totalActiveDebt + payoffBudget - 1) / payoffBudget).toInt().coerceAtLeast(1)

            val estCal = Calendar.getInstance().apply {
                add(Calendar.MONTH, totalMonths)
            }

            PayoffPlan(
                monthlyAllocation = payoffBudget,
                totalDebt = totalActiveDebt,
                monthsNeeded = totalMonths,
                debtFreeDateEstimateMillis = estCal.timeInMillis,
                items = items
            )
        } else null

        FinanceUiState(
            incomeList = incomes,
            debtList = debts,
            filteredIncome = filteredIncomes,
            filteredDebts = filteredDebts,
            summary = summary,
            selectedTab = tab,
            incomeSearchQuery = incSearch,
            incomeCategoryFilter = incCat,
            incomeTimeFilter = incTime,
            debtSearchQuery = debtSearch,
            debtTypeFilter = debtType,
            debtStatusFilter = debtStatus,
            payoffMonthlyBudget = payoffBudget,
            payoffPlan = payoffPlan
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FinanceUiState()
    )

    fun selectTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    fun setIncomeSearchQuery(query: String) {
        _incomeSearchQuery.value = query
    }

    fun setIncomeCategoryFilter(category: String) {
        _incomeCategoryFilter.value = category
    }

    fun setIncomeTimeFilter(filter: IncomeTimeFilter) {
        _incomeTimeFilter.value = filter
    }

    fun setDebtSearchQuery(query: String) {
        _debtSearchQuery.value = query
    }

    fun setDebtTypeFilter(type: String) {
        _debtTypeFilter.value = type
    }

    fun setDebtStatusFilter(status: DebtStatusFilter) {
        _debtStatusFilter.value = status
    }

    fun setPayoffMonthlyBudget(amount: Long) {
        _payoffMonthlyBudget.value = amount
    }

    // Income Operations
    fun addIncome(title: String, amount: Long, category: String, dateMillis: Long, note: String) {
        viewModelScope.launch {
            repository.insertIncome(
                IncomeEntity(
                    title = title,
                    amount = amount,
                    category = category,
                    dateMillis = dateMillis,
                    note = note
                )
            )
        }
    }

    fun deleteIncome(income: IncomeEntity) {
        viewModelScope.launch {
            repository.deleteIncome(income)
        }
    }

    // Debt Operations
    fun addDebt(
        type: String,
        personName: String,
        totalAmount: Long,
        dueDateMillis: Long?,
        contactPhone: String,
        notes: String
    ) {
        viewModelScope.launch {
            repository.insertDebt(
                DebtEntity(
                    type = type,
                    personName = personName,
                    totalAmount = totalAmount,
                    paidAmount = 0L,
                    dueDateMillis = dueDateMillis,
                    createdAtMillis = System.currentTimeMillis(),
                    isSettled = false,
                    contactPhone = contactPhone,
                    notes = notes
                )
            )
        }
    }

    fun updateDebt(debt: DebtEntity) {
        viewModelScope.launch {
            repository.updateDebt(debt)
        }
    }

    fun deleteDebt(debt: DebtEntity) {
        viewModelScope.launch {
            repository.deleteDebt(debt)
        }
    }

    fun toggleDebtSettled(debt: DebtEntity) {
        viewModelScope.launch {
            repository.markDebtSettled(debt.id, !debt.isSettled)
        }
    }

    fun recordPayment(debtId: Long, amount: Long, dateMillis: Long, note: String) {
        viewModelScope.launch {
            repository.recordPayment(debtId, amount, dateMillis, note)
        }
    }

    fun getPaymentsForDebt(debtId: Long): Flow<List<DebtPaymentEntity>> {
        return repository.getPaymentsForDebt(debtId)
    }

    fun deletePayment(payment: DebtPaymentEntity) {
        viewModelScope.launch {
            repository.deletePayment(payment)
        }
    }

    // Pre-populate sample Indonesian data for initial exploration
    fun loadSampleData() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val cal = Calendar.getInstance()

            // Incomes
            repository.insertIncome(
                IncomeEntity(
                    title = "Gaji Bulanan",
                    amount = 7500000L,
                    category = "Gaji Pokok",
                    dateMillis = now - (3L * 24 * 60 * 60 * 1000),
                    note = "Transfer payroll kantor"
                )
            )
            repository.insertIncome(
                IncomeEntity(
                    title = "Proyek Desain Web",
                    amount = 2300000L,
                    category = "Freelance / Side Job",
                    dateMillis = now - (7L * 24 * 60 * 60 * 1000),
                    note = "Client toko online"
                )
            )
            repository.insertIncome(
                IncomeEntity(
                    title = "Bagi Hasil Usaha Katering",
                    amount = 1400000L,
                    category = "Bisnis / Dagang",
                    dateMillis = now - (12L * 24 * 60 * 60 * 1000),
                    note = "Keuntungan mingguan"
                )
            )

            // Debts (Hutang Saya)
            val debt1Id = repository.insertDebt(
                DebtEntity(
                    type = "HUTANG",
                    personName = "Cicilan Laptop (Toko Sentra)",
                    totalAmount = 4500000L,
                    paidAmount = 1500000L,
                    dueDateMillis = now + (10L * 24 * 60 * 60 * 1000),
                    createdAtMillis = now - (40L * 24 * 60 * 60 * 1000),
                    isSettled = false,
                    contactPhone = "081234567890",
                    notes = "Cicilan 3x lagi @ Rp 1.000.000"
                )
            )
            repository.recordPayment(debt1Id, 1500000L, now - (15L * 24 * 60 * 60 * 1000), "Pembayaran cicilan ke-1")

            val debt2Id = repository.insertDebt(
                DebtEntity(
                    type = "HUTANG",
                    personName = "Pinjaman Modal Mas Joko",
                    totalAmount = 2000000L,
                    paidAmount = 500000L,
                    dueDateMillis = now + (3L * 24 * 60 * 60 * 1000),
                    createdAtMillis = now - (20L * 24 * 60 * 60 * 1000),
                    isSettled = false,
                    contactPhone = "085711223344",
                    notes = "Pinjam untuk belanja bahan"
                )
            )
            repository.recordPayment(debt2Id, 500000L, now - (5L * 24 * 60 * 60 * 1000), "Dicicil separuh")

            // Piutang Teman
            val piutangId = repository.insertDebt(
                DebtEntity(
                    type = "PIUTANG",
                    personName = "Andi Prasetyo",
                    totalAmount = 1200000L,
                    paidAmount = 400000L,
                    dueDateMillis = now + (5L * 24 * 60 * 60 * 1000),
                    createdAtMillis = now - (10L * 24 * 60 * 60 * 1000),
                    isSettled = false,
                    contactPhone = "089612345678",
                    notes = "Pinjam uang pas servis motor"
                )
            )
            repository.recordPayment(piutangId, 400000L, now - (2L * 24 * 60 * 60 * 1000), "Andi transfer via BCA")
        }
    }

    fun generateShareableSummary(): String {
        val state = uiState.value
        val summary = state.summary
        return buildString {
            appendLine("📊 *RINGKASAN KEUANGAN & BUKU HUTANG*")
            appendLine("📅 Tanggal: ${CurrencyUtils.formatDate(System.currentTimeMillis())}")
            appendLine("----------------------------------")
            appendLine("💰 *Pemasukan Total:* ${CurrencyUtils.formatRupiah(summary.totalIncome)}")
            appendLine("💵 *Pemasukan Bulan Ini:* ${CurrencyUtils.formatRupiah(summary.totalIncomeThisMonth)}")
            appendLine("----------------------------------")
            appendLine("🔴 *Hutang Saya (Sisa Belum Lunas):* ${CurrencyUtils.formatRupiah(summary.totalDebtRemaining)}")
            appendLine("   (Sudah Dibayar: ${CurrencyUtils.formatRupiah(summary.totalDebtPaid)})")
            appendLine("🔵 *Piutang Teman (Sisa Belum Diterima):* ${CurrencyUtils.formatRupiah(summary.totalPiutangRemaining)}")
            appendLine("   (Sudah Diterima: ${CurrencyUtils.formatRupiah(summary.totalPiutangPaid)})")
            appendLine("----------------------------------")
            appendLine("📈 *Saldo Kas Bersih:* ${CurrencyUtils.formatRupiah(summary.currentCashFlowBalance)}")
            appendLine("💎 *Kekayaan Bersih (Net Worth):* ${CurrencyUtils.formatRupiah(summary.netFinancialHealth)}")
            appendLine("🎯 *Status Kesehatan Keuangan:* ${summary.healthStatusText}")
            appendLine("----------------------------------")
            appendLine("_Dibuat dengan Aplikasi Catat Hutang & Pemasukan_")
        }
    }

    fun generateWhatsAppReminder(debt: DebtEntity): String {
        val remaining = (debt.totalAmount - debt.paidAmount).coerceAtLeast(0L)
        val dueStr = if (debt.dueDateMillis != null) {
            "sebelum tanggal ${CurrencyUtils.formatDate(debt.dueDateMillis)}"
        } else "dalam waktu dekat"

        return if (debt.type == "PIUTANG") {
            "Halo kak ${debt.personName}, sekadar mengingatkan mengenai catatan pinjaman sebesar ${CurrencyUtils.formatRupiah(remaining)} yang jatuh tempo $dueStr. Mohon konfirmasinya jika sudah ditransfer ya. Terima kasih banyak! 🙏"
        } else {
            "Halo kak ${debt.personName}, mau konfirmasi catatan hutang saya sebesar ${CurrencyUtils.formatRupiah(remaining)} dengan jatuh tempo $dueStr. Sedang saya siapkan pembayarannya. Terima kasih atas pengertiannya! 🙏"
        }
    }
}
