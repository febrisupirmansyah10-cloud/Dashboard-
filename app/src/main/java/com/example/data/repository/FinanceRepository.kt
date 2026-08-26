package com.example.data.repository

import com.example.data.local.DebtDao
import com.example.data.local.DebtEntity
import com.example.data.local.DebtPaymentDao
import com.example.data.local.DebtPaymentEntity
import com.example.data.local.IncomeDao
import com.example.data.local.IncomeEntity
import kotlinx.coroutines.flow.Flow

class FinanceRepository(
    private val incomeDao: IncomeDao,
    private val debtDao: DebtDao,
    private val debtPaymentDao: DebtPaymentDao
) {
    // Income
    val allIncome: Flow<List<IncomeEntity>> = incomeDao.getAllIncome()

    suspend fun insertIncome(income: IncomeEntity): Long = incomeDao.insertIncome(income)

    suspend fun updateIncome(income: IncomeEntity) = incomeDao.updateIncome(income)

    suspend fun deleteIncome(income: IncomeEntity) = incomeDao.deleteIncome(income)

    suspend fun deleteIncomeById(id: Long) = incomeDao.deleteIncomeById(id)

    // Debts
    val allDebts: Flow<List<DebtEntity>> = debtDao.getAllDebts()

    fun getDebtsByType(type: String): Flow<List<DebtEntity>> = debtDao.getDebtsByType(type)

    suspend fun getDebtById(id: Long): DebtEntity? = debtDao.getDebtById(id)

    suspend fun insertDebt(debt: DebtEntity): Long = debtDao.insertDebt(debt)

    suspend fun updateDebt(debt: DebtEntity) = debtDao.updateDebt(debt)

    suspend fun deleteDebt(debt: DebtEntity) = debtDao.deleteDebt(debt)

    suspend fun deleteDebtById(id: Long) = debtDao.deleteDebtById(id)

    suspend fun markDebtSettled(debtId: Long, settled: Boolean) {
        val debt = debtDao.getDebtById(debtId) ?: return
        val newPaid = if (settled) debt.totalAmount else debt.paidAmount
        debtDao.updateDebtPaymentStatus(debtId, newPaid, settled)
    }

    // Payments / Installments
    fun getPaymentsForDebt(debtId: Long): Flow<List<DebtPaymentEntity>> =
        debtPaymentDao.getPaymentsForDebt(debtId)

    suspend fun recordPayment(debtId: Long, amount: Long, dateMillis: Long, note: String) {
        val debt = debtDao.getDebtById(debtId) ?: return
        val newPaidAmount = (debt.paidAmount + amount).coerceAtMost(debt.totalAmount)
        val isSettled = newPaidAmount >= debt.totalAmount

        debtPaymentDao.insertPayment(
            DebtPaymentEntity(
                debtId = debtId,
                amount = amount,
                paymentDateMillis = dateMillis,
                note = note
            )
        )
        debtDao.updateDebtPaymentStatus(debtId, newPaidAmount, isSettled)
    }

    suspend fun deletePayment(payment: DebtPaymentEntity) {
        val debt = debtDao.getDebtById(payment.debtId)
        if (debt != null) {
            val newPaidAmount = (debt.paidAmount - payment.amount).coerceAtLeast(0L)
            val isSettled = newPaidAmount >= debt.totalAmount
            debtDao.updateDebtPaymentStatus(debt.id, newPaidAmount, isSettled)
        }
        debtPaymentDao.deletePayment(payment)
    }
}
