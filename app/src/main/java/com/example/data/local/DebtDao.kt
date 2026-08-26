package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtDao {
    @Query("SELECT * FROM debt_records ORDER BY isSettled ASC, dueDateMillis ASC, createdAtMillis DESC")
    fun getAllDebts(): Flow<List<DebtEntity>>

    @Query("SELECT * FROM debt_records WHERE type = :type ORDER BY isSettled ASC, dueDateMillis ASC, createdAtMillis DESC")
    fun getDebtsByType(type: String): Flow<List<DebtEntity>>

    @Query("SELECT * FROM debt_records WHERE id = :id")
    suspend fun getDebtById(id: Long): DebtEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebt(debt: DebtEntity): Long

    @Update
    suspend fun updateDebt(debt: DebtEntity)

    @Delete
    suspend fun deleteDebt(debt: DebtEntity)

    @Query("DELETE FROM debt_records WHERE id = :id")
    suspend fun deleteDebtById(id: Long)

    @Query("UPDATE debt_records SET paidAmount = :newPaidAmount, isSettled = :isSettled WHERE id = :id")
    suspend fun updateDebtPaymentStatus(id: Long, newPaidAmount: Long, isSettled: Boolean)
}
