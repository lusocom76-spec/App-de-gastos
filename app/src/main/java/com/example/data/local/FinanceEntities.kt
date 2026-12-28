package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["dateEpochMillis"]),
        Index(value = ["type"]),
        Index(value = ["category"]),
        Index(value = ["externalKey"], unique = true),
    ],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val amount: Double,
    val type: String,
    val category: String,
    val note: String = "",
    val dateEpochMillis: Long,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val sourceApp: String = "",
    val externalKey: String? = null,
)

@Entity(
    tableName = "pending_detected_transactions",
    indices = [Index(value = ["externalKey"], unique = true)],
)
data class PendingDetectedTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val amount: Double,
    val type: String,
    val category: String,
    val note: String = "",
    val sourceApp: String,
    val rawSnippet: String = "",
    val externalKey: String,
    val detectedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "budgets",
    indices = [Index(value = ["category", "year", "month"], unique = true)],
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val category: String,
    val monthlyLimit: Double,
    val year: Int,
    val month: Int, // 1..12
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double = 0.0,
    val targetDateMillis: Long? = null,
    val colorKey: String = "emerald",
    val iconKey: String = "savings",
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "savings_contributions",
    foreignKeys = [
        ForeignKey(
            entity = SavingsGoalEntity::class,
            parentColumns = ["id"],
            childColumns = ["goalId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["goalId"])],
)
data class SavingsContributionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val goalId: Long,
    val amount: Double, // Positive for deposit, negative for withdrawal
    val note: String = "",
    val dateEpochMillis: Long = System.currentTimeMillis(),
)
