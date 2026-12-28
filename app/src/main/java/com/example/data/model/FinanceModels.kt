package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.local.BudgetEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity
import com.example.ui.theme.CatEducation
import com.example.ui.theme.CatEntertainment
import com.example.ui.theme.CatFood
import com.example.ui.theme.CatFreelance
import com.example.ui.theme.CatGift
import com.example.ui.theme.CatHealth
import com.example.ui.theme.CatHousing
import com.example.ui.theme.CatInvestments
import com.example.ui.theme.CatOtherExpense
import com.example.ui.theme.CatOtherIncome
import com.example.ui.theme.CatSalary
import com.example.ui.theme.CatSales
import com.example.ui.theme.CatShopping
import com.example.ui.theme.CatSubscriptions
import com.example.ui.theme.CatTransport
import com.example.ui.theme.CatUtilities
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.JadeSecondary
import com.example.ui.theme.SavingsGold

enum class TransactionType(val key: String, val label: String) {
    INCOME("INCOME", "Ingreso"),
    EXPENSE("EXPENSE", "Gasto"),
    ;

    companion object {
        fun fromKey(key: String): TransactionType =
            entries.firstOrNull { it.key == key } ?: EXPENSE
    }
}

enum class FinanceCategory(
    val key: String,
    val label: String,
    val type: TransactionType,
    val icon: ImageVector,
    val color: Color,
) {
    // Expense categories
    FOOD("FOOD", "Alimentación", TransactionType.EXPENSE, Icons.Rounded.Restaurant, CatFood),
    TRANSPORT("TRANSPORT", "Transporte", TransactionType.EXPENSE, Icons.Rounded.DirectionsCar, CatTransport),
    HOUSING("HOUSING", "Vivienda", TransactionType.EXPENSE, Icons.Rounded.Home, CatHousing),
    UTILITIES("UTILITIES", "Servicios", TransactionType.EXPENSE, Icons.Rounded.Bolt, CatUtilities),
    HEALTH("HEALTH", "Salud", TransactionType.EXPENSE, Icons.Rounded.HealthAndSafety, CatHealth),
    ENTERTAINMENT("ENTERTAINMENT", "Ocio", TransactionType.EXPENSE, Icons.Rounded.Movie, CatEntertainment),
    EDUCATION("EDUCATION", "Educación", TransactionType.EXPENSE, Icons.Rounded.School, CatEducation),
    SHOPPING("SHOPPING", "Compras", TransactionType.EXPENSE, Icons.Rounded.ShoppingBag, CatShopping),
    SUBSCRIPTIONS("SUBSCRIPTIONS", "Suscripciones", TransactionType.EXPENSE, Icons.Rounded.Subscriptions, CatSubscriptions),
    OTHER_EXPENSE("OTHER_EXPENSE", "Otros", TransactionType.EXPENSE, Icons.Rounded.MoreHoriz, CatOtherExpense),

    // Income categories
    SALARY("SALARY", "Salario", TransactionType.INCOME, Icons.Rounded.Payments, CatSalary),
    FREELANCE("FREELANCE", "Freelance", TransactionType.INCOME, Icons.Rounded.LaptopMac, CatFreelance),
    INVESTMENTS("INVESTMENTS", "Inversiones", TransactionType.INCOME, Icons.Rounded.TrendingUp, CatInvestments),
    SALES("SALES", "Ventas", TransactionType.INCOME, Icons.Rounded.Storefront, CatSales),
    GIFT("GIFT", "Regalo", TransactionType.INCOME, Icons.Rounded.CardGiftcard, CatGift),
    OTHER_INCOME("OTHER_INCOME", "Otros ingresos", TransactionType.INCOME, Icons.Rounded.AccountBalance, CatOtherIncome),
    ;

    companion object {
        fun fromKey(key: String): FinanceCategory =
            entries.firstOrNull { it.key == key } ?: OTHER_EXPENSE

        fun forType(type: TransactionType): List<FinanceCategory> =
            entries.filter { it.type == type }

        val expenseCategories: List<FinanceCategory>
            get() = entries.filter { it.type == TransactionType.EXPENSE }
    }
}

enum class CurrencyOption(
    val code: String,
    val symbol: String,
    val displayName: String,
) {
    USD("USD", "$", "Dólar (USD)"),
    EUR("EUR", "€", "Euro (EUR)"),
    MXN("MXN", "$", "Peso mexicano (MXN)"),
    COP("COP", "$", "Peso colombiano (COP)"),
    ARS("ARS", "$", "Peso argentino (ARS)"),
    PEN("PEN", "S/", "Sol peruano (PEN)"),
    CLP("CLP", "$", "Peso chileno (CLP)"),
    GBP("GBP", "£", "Libra (GBP)"),
    ;

    companion object {
        fun fromCode(code: String): CurrencyOption =
            entries.firstOrNull { it.code == code } ?: USD
    }
}

enum class GoalColorOption(val key: String, val label: String, val color: Color) {
    EMERALD("emerald", "Esmeralda", EmeraldPrimary),
    JADE("jade", "Jade", JadeSecondary),
    GOLD("gold", "Dorado", SavingsGold),
    BLUE("blue", "Azul", CatTransport),
    VIOLET("violet", "Violeta", CatEntertainment),
    CORAL("coral", "Coral", ExpenseCoral),
    ;

    companion object {
        fun fromKey(key: String): GoalColorOption =
            entries.firstOrNull { it.key == key } ?: EMERALD
    }
}

enum class GoalIconOption(val key: String, val label: String, val icon: ImageVector) {
    SAVINGS("savings", "Alcancía", Icons.Rounded.Savings),
    SHIELD("shield", "Emergencia", Icons.Rounded.Shield),
    TRAVEL("travel", "Viaje", Icons.Rounded.Flight),
    HOME("home", "Hogar", Icons.Rounded.Home),
    CAR("car", "Vehículo", Icons.Rounded.DirectionsCar),
    EDUCATION("education", "Estudios", Icons.Rounded.School),
    INVEST("invest", "Inversión", Icons.Rounded.TrendingUp),
    ;

    companion object {
        fun fromKey(key: String): GoalIconOption =
            entries.firstOrNull { it.key == key } ?: SAVINGS
    }
}

data class YearMonthKey(
    val year: Int,
    val month: Int, // 1..12
) {
    fun previous(): YearMonthKey =
        if (month == 1) YearMonthKey(year - 1, 12) else YearMonthKey(year, month - 1)

    fun next(): YearMonthKey =
        if (month == 12) YearMonthKey(year + 1, 1) else YearMonthKey(year, month + 1)

    fun shift(offsetMonths: Int): YearMonthKey {
        val total = year * 12 + (month - 1) + offsetMonths
        val newYear = Math.floorDiv(total, 12)
        val newMonth = Math.floorMod(total, 12) + 1
        return YearMonthKey(newYear, newMonth)
    }
}

data class CategoryBreakdown(
    val category: FinanceCategory,
    val amount: Double,
    val percentage: Float,
)

data class MonthlyTrendPoint(
    val yearMonth: YearMonthKey,
    val shortLabel: String,
    val income: Double,
    val expense: Double,
)

data class BudgetSummary(
    val budget: BudgetEntity,
    val category: FinanceCategory,
    val spent: Double,
) {
    val remaining: Double get() = budget.monthlyLimit - spent
    val progress: Float
        get() = if (budget.monthlyLimit <= 0.0) 0f else (spent / budget.monthlyLimit).toFloat()
    val isExceeded: Boolean get() = spent > budget.monthlyLimit
    val isWarning: Boolean get() = !isExceeded && progress >= 0.75f
}

data class SavingsGoalSummary(
    val goal: SavingsGoalEntity,
    val progress: Float,
) {
    val remaining: Double get() = (goal.targetAmount - goal.currentAmount).coerceAtLeast(0.0)
    val isCompleted: Boolean get() = goal.targetAmount > 0 && goal.currentAmount >= goal.targetAmount
}

data class MovementFilter(
    val query: String = "",
    val type: TransactionType? = null,
    val category: FinanceCategory? = null,
)

data class MonthlySummary(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val allTimeBalance: Double = 0.0,
    val savingsRatePercent: Int = 0,
    val totalSavedInGoals: Double = 0.0,
    val totalSavingsTarget: Double = 0.0,
    val totalBudgetLimit: Double = 0.0,
    val totalBudgetSpent: Double = 0.0,
    val exceededBudgetsCount: Int = 0,
    val warningBudgetsCount: Int = 0,
    val monthTransactions: List<TransactionEntity> = emptyList(),
    val expenseBreakdown: List<CategoryBreakdown> = emptyList(),
    val sixMonthTrend: List<MonthlyTrendPoint> = emptyList(),
)
