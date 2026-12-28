package com.example.data.repository

import com.example.data.local.BudgetEntity
import com.example.data.local.FinanceDao
import com.example.data.local.PendingDetectedTransactionEntity
import com.example.data.local.SavingsContributionEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity
import kotlinx.coroutines.flow.Flow

class FinanceRepository(private val dao: FinanceDao) {
    val allTransactions: Flow<List<TransactionEntity>> = dao.observeAllTransactions()
    val pendingDetected: Flow<List<PendingDetectedTransactionEntity>> = dao.observePendingDetected()
    val allBudgets: Flow<List<BudgetEntity>> = dao.observeAllBudgets()
    val savingsGoals: Flow<List<SavingsGoalEntity>> = dao.observeSavingsGoals()
    val savingsContributions: Flow<List<SavingsContributionEntity>> = dao.observeAllContributions()

    suspend fun insertTransaction(entity: TransactionEntity): Long = dao.insertTransaction(entity)
    suspend fun insertTransactionIgnoreDuplicate(entity: TransactionEntity): Long =
        dao.insertTransactionIgnoreDuplicate(entity)
    suspend fun updateTransaction(entity: TransactionEntity) = dao.updateTransaction(entity)
    suspend fun updateTransactionDetails(
        id: Long,
        title: String,
        amount: Double,
        type: String,
        category: String,
        note: String,
        dateEpochMillis: Long,
    ) = dao.updateTransactionDetails(id, title, amount, type, category, note, dateEpochMillis)
    suspend fun deleteTransaction(entity: TransactionEntity) = dao.deleteTransaction(entity)

    suspend fun insertPendingDetected(entity: PendingDetectedTransactionEntity): Long =
        dao.insertPendingDetected(entity)
    suspend fun approvePendingDetected(item: PendingDetectedTransactionEntity) =
        dao.approvePendingDetected(item)
    suspend fun deletePendingDetected(item: PendingDetectedTransactionEntity) =
        dao.deletePendingDetected(item)

    suspend fun isDuplicateExternalKey(externalKey: String): Boolean {
        return dao.countTransactionByExternalKey(externalKey) > 0 ||
            dao.countPendingByExternalKey(externalKey) > 0
    }

    suspend fun upsertBudget(entity: BudgetEntity): Long = dao.upsertBudget(entity)
    suspend fun deleteBudget(entity: BudgetEntity) = dao.deleteBudget(entity)

    suspend fun insertSavingsGoal(entity: SavingsGoalEntity): Long = dao.insertSavingsGoal(entity)
    suspend fun updateSavingsGoal(entity: SavingsGoalEntity) = dao.updateSavingsGoal(entity)
    suspend fun deleteSavingsGoal(entity: SavingsGoalEntity) = dao.deleteSavingsGoal(entity)

    suspend fun applyContribution(goalId: Long, deltaAmount: Double, note: String, dateEpochMillis: Long) {
        dao.applyContribution(goalId, deltaAmount, note, dateEpochMillis)
    }

    suspend fun clearAllData() = dao.clearAllData()
}
