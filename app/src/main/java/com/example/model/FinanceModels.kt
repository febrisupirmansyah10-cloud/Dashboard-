package com.example.model

enum class DebtType(val label: String, val description: String) {
    HUTANG("Hutang Saya", "Uang yang saya pinjam (Kewajiban bayar)"),
    PIUTANG("Piutang Teman", "Uang yang dipinjamkan ke orang lain (Hak tagih)")
}

enum class DebtStatusFilter(val label: String) {
    ALL("Semua"),
    UNPAID("Belum Lunas"),
    SETTLED("Sudah Lunas")
}

enum class IncomeTimeFilter(val label: String) {
    ALL("Semua Waktu"),
    THIS_MONTH("Bulan Ini"),
    LAST_30_DAYS("30 Hari Terakhir"),
    THIS_YEAR("Tahun Ini")
}

data class CategoryItem(
    val id: String,
    val name: String,
    val iconName: String
)

val DEFAULT_INCOME_CATEGORIES = listOf(
    CategoryItem("GAJI", "Gaji Pokok", "payments"),
    CategoryItem("USAHA", "Bisnis / Dagang", "store"),
    CategoryItem("FREELANCE", "Freelance / Side Job", "work"),
    CategoryItem("BONUS", "Bonus & THR", "card_giftcard"),
    CategoryItem("INVESTASI", "Hasil Investasi", "trending_up"),
    CategoryItem("LAINNYA", "Pemasukan Lain", "account_balance_wallet")
)

data class FinancialSummary(
    val totalIncome: Long = 0L,
    val totalIncomeThisMonth: Long = 0L,
    val totalDebtRemaining: Long = 0L, // Total sisa hutang saya yang belum dibayar
    val totalDebtPaid: Long = 0L, // Total hutang saya yang sudah dibayar
    val totalPiutangRemaining: Long = 0L, // Total piutang yang belum ditagih/diterima
    val totalPiutangPaid: Long = 0L, // Total piutang yang sudah diterima
    val activeDebtCount: Int = 0,
    val activePiutangCount: Int = 0
) {
    // Saldo Bersih = (Pemasukan + Piutang Diterima) - (Hutang Dibayar + Sisa Hutang)
    // Sisa Uang Kas = Total Pemasukan + Piutang Diterima - Hutang Dibayar
    val currentCashFlowBalance: Long
        get() = (totalIncome + totalPiutangPaid) - totalDebtPaid

    // Net Worth / Kekayaan Bersih = (Total Pemasukan + Sisa Piutang) - Sisa Hutang
    val netFinancialHealth: Long
        get() = (totalIncome + totalPiutangRemaining) - totalDebtRemaining

    // Rasio Hutang terhadap Pemasukan (Debt to Income Ratio %)
    val debtToIncomeRatio: Float
        get() {
            val income = if (totalIncomeThisMonth > 0) totalIncomeThisMonth.toFloat() else totalIncome.coerceAtLeast(1L).toFloat()
            return if (income > 0) {
                ((totalDebtRemaining.toFloat() / income) * 100f).coerceIn(0f, 999f)
            } else 0f
        }

    val healthStatusText: String
        get() = when {
            totalDebtRemaining == 0L -> "Bebas Hutang (Sangat Sehat)"
            debtToIncomeRatio < 30f -> "Keuangan Sehat (Rasio <30%)"
            debtToIncomeRatio < 50f -> "Perlu Waspada (Rasio 30-50%)"
            else -> "Beban Hutang Tinggi (>50%)"
        }
}

data class PayoffStrategyItem(
    val debtName: String,
    val remainingAmount: Long,
    val monthlyPayment: Long,
    val monthsToSettle: Int
)

data class PayoffPlan(
    val monthlyAllocation: Long,
    val totalDebt: Long,
    val monthsNeeded: Int,
    val debtFreeDateEstimateMillis: Long,
    val items: List<PayoffStrategyItem>
)
