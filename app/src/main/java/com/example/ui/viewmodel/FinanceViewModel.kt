package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.capture.ParsedExpense
import com.example.data.local.BudgetEntity
import com.example.data.local.PendingDetectedTransactionEntity
import com.example.data.local.SavingsContributionEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.BudgetSummary
import com.example.data.model.CategoryBreakdown
import com.example.data.model.CurrencyOption
import com.example.data.model.FinanceCategory
import com.example.data.model.MonthlySummary
import com.example.data.model.MonthlyTrendPoint
import com.example.data.model.MovementFilter
import com.example.data.model.SavingsGoalSummary
import com.example.data.model.TransactionType
import com.example.data.model.YearMonthKey
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.FinanceRepository
import com.example.ui.components.Formatters
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class AppDestination {
    HOME,
    MOVEMENTS,
    BUDGETS,
    SAVINGS,
}

data class FinanceUiState(
    val selectedMonth: YearMonthKey = Formatters.currentYearMonth(),
    val preferences: UserPreferences = UserPreferences(),
    val monthlySummary: MonthlySummary = MonthlySummary(),
    val filteredTransactions: List<TransactionEntity> = emptyList(),
    val pendingDetected: List<PendingDetectedTransactionEntity> = emptyList(),
    val movementFilter: MovementFilter = MovementFilter(),
    val budgetSummaries: List<BudgetSummary> = emptyList(),
    val savingsGoalSummaries: List<SavingsGoalSummary> = emptyList(),
    val contributionsByGoal: Map<Long, List<SavingsContributionEntity>> = emptyMap(),
)

class FinanceViewModel(
    private val financeRepository: FinanceRepository,
    private val preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(Formatters.currentYearMonth())
    private val _filter = MutableStateFlow(MovementFilter())

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    val selectedMonth: StateFlow<YearMonthKey> = _selectedMonth.asStateFlow()

    private val baseDataFlow = combine(
        financeRepository.allTransactions,
        financeRepository.pendingDetected,
        financeRepository.allBudgets,
        financeRepository.savingsGoals,
        financeRepository.savingsContributions,
    ) { transactions, pending, budgets, goals, contributions ->
        RawFinanceData(transactions, pending, budgets, goals, contributions)
    }

    val uiState: StateFlow<FinanceUiState> = combine(
        baseDataFlow,
        _selectedMonth,
        _filter,
        preferencesRepository.preferences,
    ) { raw, selectedMonth, filter, prefs ->
        buildUiState(raw, selectedMonth, filter, prefs)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FinanceUiState(),
    )

    private fun buildUiState(
        raw: RawFinanceData,
        selectedMonth: YearMonthKey,
        filter: MovementFilter,
        prefs: UserPreferences,
    ): FinanceUiState {
        val monthTxs = raw.transactions.filter { tx ->
            Formatters.yearMonthOf(tx.dateEpochMillis) == selectedMonth
        }

        val totalIncome = monthTxs
            .filter { it.type == TransactionType.INCOME.key }
            .sumOf { it.amount }
        val totalExpense = monthTxs
            .filter { it.type == TransactionType.EXPENSE.key }
            .sumOf { it.amount }
        val monthBalance = totalIncome - totalExpense

        val allIncome = raw.transactions
            .filter { it.type == TransactionType.INCOME.key }
            .sumOf { it.amount }
        val allExpense = raw.transactions
            .filter { it.type == TransactionType.EXPENSE.key }
            .sumOf { it.amount }
        val allTimeBalance = allIncome - allExpense

        val savingsRatePercent = if (totalIncome > 0.0) {
            (((totalIncome - totalExpense) / totalIncome) * 100.0).roundToInt().coerceIn(-999, 100)
        } else {
            0
        }

        val expenseByCategory = monthTxs
            .filter { it.type == TransactionType.EXPENSE.key }
            .groupBy { FinanceCategory.fromKey(it.category) }
            .mapValues { (_, list) -> list.sumOf { it.amount } }

        val breakdown = expenseByCategory.entries
            .sortedByDescending { it.value }
            .map { (cat, amount) ->
                CategoryBreakdown(
                    category = cat,
                    amount = amount,
                    percentage = if (totalExpense > 0.0) (amount / totalExpense).toFloat() else 0f,
                )
            }

        val sixMonthTrend = (5 downTo 0).map { offset ->
            val ym = selectedMonth.shift(-offset)
            val txsInYm = raw.transactions.filter { Formatters.yearMonthOf(it.dateEpochMillis) == ym }
            MonthlyTrendPoint(
                yearMonth = ym,
                shortLabel = Formatters.formatMonthShort(ym),
                income = txsInYm.filter { it.type == TransactionType.INCOME.key }.sumOf { it.amount },
                expense = txsInYm.filter { it.type == TransactionType.EXPENSE.key }.sumOf { it.amount },
            )
        }

        val monthBudgets = raw.budgets.filter { it.year == selectedMonth.year && it.month == selectedMonth.month }
        val budgetSummaries = monthBudgets
            .map { budget ->
                val cat = FinanceCategory.fromKey(budget.category)
                BudgetSummary(
                    budget = budget,
                    category = cat,
                    spent = expenseByCategory[cat] ?: 0.0,
                )
            }
            .sortedByDescending { it.progress }

        val totalBudgetLimit = budgetSummaries.sumOf { it.budget.monthlyLimit }
        val totalBudgetSpent = budgetSummaries.sumOf { it.spent }
        val exceededCount = budgetSummaries.count { it.isExceeded }
        val warningCount = budgetSummaries.count { it.isWarning }

        val goalSummaries = raw.goals.map { goal ->
            val progress = if (goal.targetAmount > 0.0) {
                (goal.currentAmount / goal.targetAmount).toFloat().coerceAtLeast(0f)
            } else {
                0f
            }
            SavingsGoalSummary(goal = goal, progress = progress)
        }

        val totalSaved = raw.goals.sumOf { it.currentAmount }
        val totalTarget = raw.goals.sumOf { it.targetAmount }

        val normalizedQuery = filter.query.trim().lowercase()
        val filteredTxs = monthTxs.filter { tx ->
            val matchesType = filter.type == null || tx.type == filter.type.key
            val matchesCategory = filter.category == null || tx.category == filter.category.key
            val catLabel = FinanceCategory.fromKey(tx.category).label.lowercase()
            val matchesQuery = normalizedQuery.isEmpty() ||
                tx.title.lowercase().contains(normalizedQuery) ||
                tx.note.lowercase().contains(normalizedQuery) ||
                catLabel.contains(normalizedQuery)
            matchesType && matchesCategory && matchesQuery
        }

        val contributionsMap = raw.contributions.groupBy { it.goalId }

        return FinanceUiState(
            selectedMonth = selectedMonth,
            preferences = prefs,
            monthlySummary = MonthlySummary(
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                balance = monthBalance,
                allTimeBalance = allTimeBalance,
                savingsRatePercent = savingsRatePercent,
                totalSavedInGoals = totalSaved,
                totalSavingsTarget = totalTarget,
                totalBudgetLimit = totalBudgetLimit,
                totalBudgetSpent = totalBudgetSpent,
                exceededBudgetsCount = exceededCount,
                warningBudgetsCount = warningCount,
                monthTransactions = monthTxs,
                expenseBreakdown = breakdown,
                sixMonthTrend = sixMonthTrend,
            ),
            filteredTransactions = filteredTxs,
            pendingDetected = raw.pendingDetected,
            movementFilter = filter,
            budgetSummaries = budgetSummaries,
            savingsGoalSummaries = goalSummaries,
            contributionsByGoal = contributionsMap,
        )
    }

    fun selectPreviousMonth() {
        _selectedMonth.value = _selectedMonth.value.previous()
    }

    fun selectNextMonth() {
        _selectedMonth.value = _selectedMonth.value.next()
    }

    fun updateSearchQuery(query: String) {
        _filter.value = _filter.value.copy(query = query)
    }

    fun updateTypeFilter(type: TransactionType?) {
        val current = _filter.value
        val nextCategory = if (type != null && current.category?.type != type) null else current.category
        _filter.value = current.copy(type = type, category = nextCategory)
    }

    fun updateCategoryFilter(category: FinanceCategory?) {
        _filter.value = _filter.value.copy(category = category)
    }

    fun clearFilters() {
        _filter.value = MovementFilter()
    }

    fun saveTransaction(
        existingId: Long?,
        title: String,
        amount: Double,
        type: TransactionType,
        category: FinanceCategory,
        note: String,
        dateEpochMillis: Long,
    ) {
        viewModelScope.launch {
            val trimmedTitle = title.trim().ifEmpty { category.label }
            val trimmedNote = note.trim()
            if (existingId != null && existingId > 0L) {
                financeRepository.updateTransactionDetails(
                    id = existingId,
                    title = trimmedTitle,
                    amount = amount,
                    type = type.key,
                    category = category.key,
                    note = trimmedNote,
                    dateEpochMillis = dateEpochMillis,
                )
                _snackbarMessage.tryEmit("Movimiento actualizado")
            } else {
                financeRepository.insertTransaction(
                    TransactionEntity(
                        title = trimmedTitle,
                        amount = amount,
                        type = type.key,
                        category = category.key,
                        note = trimmedNote,
                        dateEpochMillis = dateEpochMillis,
                    ),
                )
                _selectedMonth.value = Formatters.yearMonthOf(dateEpochMillis)
                _snackbarMessage.tryEmit(
                    if (type == TransactionType.INCOME) "Ingreso registrado" else "Gasto registrado",
                )
            }
        }
    }

    fun deleteTransaction(entity: TransactionEntity) {
        viewModelScope.launch {
            financeRepository.deleteTransaction(entity)
            _snackbarMessage.tryEmit("Movimiento eliminado")
        }
    }

    fun saveBudget(
        existingId: Long?,
        category: FinanceCategory,
        monthlyLimit: Double,
    ) {
        val ym = _selectedMonth.value
        viewModelScope.launch {
            financeRepository.upsertBudget(
                BudgetEntity(
                    id = existingId ?: 0L,
                    category = category.key,
                    monthlyLimit = monthlyLimit,
                    year = ym.year,
                    month = ym.month,
                ),
            )
            _snackbarMessage.tryEmit("Presupuesto de ${category.label} guardado")
        }
    }

    fun deleteBudget(entity: BudgetEntity) {
        viewModelScope.launch {
            financeRepository.deleteBudget(entity)
            _snackbarMessage.tryEmit("Presupuesto eliminado")
        }
    }

    fun saveSavingsGoal(
        existing: SavingsGoalEntity?,
        name: String,
        targetAmount: Double,
        initialAmount: Double,
        targetDateMillis: Long?,
        colorKey: String,
        iconKey: String,
        note: String,
    ) {
        viewModelScope.launch {
            if (existing != null) {
                financeRepository.updateSavingsGoal(
                    existing.copy(
                        name = name.trim(),
                        targetAmount = targetAmount,
                        targetDateMillis = targetDateMillis,
                        colorKey = colorKey,
                        iconKey = iconKey,
                        note = note.trim(),
                    ),
                )
                _snackbarMessage.tryEmit("Meta de ahorro actualizada")
            } else {
                val id = financeRepository.insertSavingsGoal(
                    SavingsGoalEntity(
                        name = name.trim(),
                        targetAmount = targetAmount,
                        currentAmount = 0.0,
                        targetDateMillis = targetDateMillis,
                        colorKey = colorKey,
                        iconKey = iconKey,
                        note = note.trim(),
                    ),
                )
                if (initialAmount > 0.0) {
                    financeRepository.applyContribution(
                        goalId = id,
                        deltaAmount = initialAmount,
                        note = "Aporte inicial",
                        dateEpochMillis = System.currentTimeMillis(),
                    )
                }
                _snackbarMessage.tryEmit("Meta de ahorro creada")
            }
        }
    }

    fun deleteSavingsGoal(goal: SavingsGoalEntity) {
        viewModelScope.launch {
            financeRepository.deleteSavingsGoal(goal)
            _snackbarMessage.tryEmit("Meta eliminada")
        }
    }

    fun addSavingsContribution(
        goalId: Long,
        amount: Double,
        isWithdrawal: Boolean,
        note: String,
    ) {
        viewModelScope.launch {
            val delta = if (isWithdrawal) -amount else amount
            financeRepository.applyContribution(
                goalId = goalId,
                deltaAmount = delta,
                note = note.trim(),
                dateEpochMillis = System.currentTimeMillis(),
            )
            _snackbarMessage.tryEmit(if (isWithdrawal) "Retiro registrado" else "Aporte registrado")
        }
    }

    fun toggleHideBalances() {
        val current = uiState.value.preferences.hideBalances
        viewModelScope.launch {
            preferencesRepository.toggleHideBalances(current)
        }
    }

    fun setCurrency(currency: CurrencyOption) {
        viewModelScope.launch {
            preferencesRepository.setCurrency(currency)
            _snackbarMessage.tryEmit("Moneda cambiada a ${currency.code}")
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun approvePendingDetected(item: PendingDetectedTransactionEntity) {
        viewModelScope.launch {
            financeRepository.approvePendingDetected(item)
            _selectedMonth.value = Formatters.yearMonthOf(item.detectedAtMillis)
            _snackbarMessage.tryEmit("Movimiento aprobado y guardado")
        }
    }

    fun dismissPendingDetected(item: PendingDetectedTransactionEntity) {
        viewModelScope.launch {
            financeRepository.deletePendingDetected(item)
            _snackbarMessage.tryEmit("Alerta descartada")
        }
    }

    fun importParsedExpense(parsed: ParsedExpense) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val inserted = financeRepository.insertTransactionIgnoreDuplicate(
                TransactionEntity(
                    title = parsed.title,
                    amount = parsed.amount,
                    type = parsed.type.key,
                    category = parsed.category.key,
                    note = "Importado desde ${parsed.sourceApp}",
                    dateEpochMillis = now,
                    sourceApp = parsed.sourceApp,
                    externalKey = parsed.externalKey,
                ),
            )
            if (inserted == -1L) {
                _snackbarMessage.tryEmit("Ese movimiento ya estaba registrado")
            } else {
                _selectedMonth.value = Formatters.yearMonthOf(now)
                _snackbarMessage.tryEmit("${parsed.type.label} registrado: ${parsed.title}")
            }
        }
    }

    fun setAutoCaptureEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoCaptureEnabled(enabled)
        }
    }

    fun setAutoCaptureReviewBeforeSave(reviewFirst: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoCaptureReviewBeforeSave(reviewFirst)
        }
    }

    fun setAutoCaptureBanksOnly(banksOnly: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoCaptureBanksOnly(banksOnly)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            financeRepository.clearAllData()
            _snackbarMessage.tryEmit("Todos los datos locales fueron eliminados")
        }
    }

    private data class RawFinanceData(
        val transactions: List<TransactionEntity>,
        val pendingDetected: List<PendingDetectedTransactionEntity>,
        val budgets: List<BudgetEntity>,
        val goals: List<SavingsGoalEntity>,
        val contributions: List<SavingsContributionEntity>,
    )

    companion object {
        fun factory(
            financeRepository: FinanceRepository,
            preferencesRepository: UserPreferencesRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FinanceViewModel(financeRepository, preferencesRepository) as T
            }
        }
    }
}
