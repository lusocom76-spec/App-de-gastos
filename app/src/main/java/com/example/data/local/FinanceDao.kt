package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {
    // Transactions
    @Query("SELECT * FROM transactions ORDER BY dateEpochMillis DESC, id DESC")
    fun observeAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT COUNT(*) FROM transactions WHERE externalKey = :externalKey")
    suspend fun countTransactionByExternalKey(externalKey: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTransactionIgnoreDuplicate(entity: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(entity: TransactionEntity): Long

    @Update
    suspend fun updateTransaction(entity: TransactionEntity)

    @Query(
        "UPDATE transactions SET title = :title, amount = :amount, type = :type, category = :category, note = :note, dateEpochMillis = :dateEpochMillis WHERE id = :id",
    )
    suspend fun updateTransactionDetails(
        id: Long,
        title: String,
        amount: Double,
        type: String,
        category: String,
        note: String,
        dateEpochMillis: Long,
    )

    @Delete
    suspend fun deleteTransaction(entity: TransactionEntity)

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    // Pending auto-detected transactions
    @Query("SELECT * FROM pending_detected_transactions ORDER BY detectedAtMillis DESC, id DESC")
    fun observePendingDetected(): Flow<List<PendingDetectedTransactionEntity>>

    @Query("SELECT COUNT(*) FROM pending_detected_transactions WHERE externalKey = :externalKey")
    suspend fun countPendingByExternalKey(externalKey: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPendingDetected(entity: PendingDetectedTransactionEntity): Long

    @Delete
    suspend fun deletePendingDetected(entity: PendingDetectedTransactionEntity)

    @Query("DELETE FROM pending_detected_transactions")
    suspend fun clearPendingDetected()

    @Transaction
    suspend fun approvePendingDetected(item: PendingDetectedTransactionEntity) {
        insertTransactionIgnoreDuplicate(
            TransactionEntity(
                title = item.title,
                amount = item.amount,
                type = item.type,
                category = item.category,
                note = item.note,
                dateEpochMillis = item.detectedAtMillis,
                sourceApp = item.sourceApp,
                externalKey = item.externalKey,
            ),
        )
        deletePendingDetected(item)
    }

    // Budgets
    @Query("SELECT * FROM budgets WHERE year = :year AND month = :month ORDER BY category ASC")
    fun observeBudgetsForMonth(year: Int, month: Int): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets ORDER BY year DESC, month DESC, category ASC")
    fun observeAllBudgets(): Flow<List<BudgetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(entity: BudgetEntity): Long

    @Delete
    suspend fun deleteBudget(entity: BudgetEntity)

    @Query("DELETE FROM budgets")
    suspend fun clearBudgets()

    // Savings Goals
    @Query("SELECT * FROM savings_goals ORDER BY createdAtMillis DESC")
    fun observeSavingsGoals(): Flow<List<SavingsGoalEntity>>

    @Query("SELECT * FROM savings_goals WHERE id = :goalId LIMIT 1")
    suspend fun getSavingsGoalById(goalId: Long): SavingsGoalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoal(entity: SavingsGoalEntity): Long

    @Update
    suspend fun updateSavingsGoal(entity: SavingsGoalEntity)

    @Delete
    suspend fun deleteSavingsGoal(entity: SavingsGoalEntity)

    @Query("DELETE FROM savings_goals")
    suspend fun clearSavingsGoals()

    // Savings Contributions
    @Query("SELECT * FROM savings_contributions ORDER BY dateEpochMillis DESC, id DESC")
    fun observeAllContributions(): Flow<List<SavingsContributionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContribution(entity: SavingsContributionEntity): Long

    @Query("DELETE FROM savings_contributions")
    suspend fun clearContributions()

    @Transaction
    suspend fun applyContribution(goalId: Long, deltaAmount: Double, note: String, dateEpochMillis: Long) {
        val goal = getSavingsGoalById(goalId) ?: return
        val updatedTotal = (goal.currentAmount + deltaAmount).coerceAtLeast(0.0)
        val effectiveDelta = updatedTotal - goal.currentAmount
        updateSavingsGoal(goal.copy(currentAmount = updatedTotal))
        if (effectiveDelta != 0.0) {
            insertContribution(
                SavingsContributionEntity(
                    goalId = goalId,
                    amount = effectiveDelta,
                    note = note,
                    dateEpochMillis = dateEpochMillis,
                ),
            )
        }
    }

    @Transaction
    suspend fun clearAllData() {
        clearContributions()
        clearSavingsGoals()
        clearBudgets()
        clearPendingDetected()
        clearTransactions()
    }
}
