package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BudgetEntity
import com.example.data.model.BudgetSummary
import com.example.data.model.CurrencyOption
import com.example.ui.components.AnimatedFinanceProgressBar
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.FinanceCard
import com.example.ui.components.Formatters
import com.example.ui.components.IllustratedEmptyState
import com.example.ui.components.MonthSelectorPill
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.viewmodel.FinanceUiState
import kotlin.math.roundToInt

@Composable
fun BudgetsScreen(
    uiState: FinanceUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onAddBudget: () -> Unit,
    onEditBudget: (BudgetEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currency = uiState.preferences.currency
    val hidden = uiState.preferences.hideBalances
    val summary = uiState.monthlySummary
    val financeColors = LocalFinanceColors.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Presupuestos",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Controla tus límites mensuales por categoría",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = onAddBudget,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("budgets_add_button"),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Nuevo", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            item {
                MonthSelectorPill(
                    selectedMonth = uiState.selectedMonth,
                    onPrevious = onPreviousMonth,
                    onNext = onNextMonth,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (uiState.budgetSummaries.isEmpty()) {
                item {
                    FinanceCard {
                        IllustratedEmptyState(
                            imageRes = R.drawable.img_budget_empty,
                            imageContentDescription = stringResource(R.string.cd_empty_budgets),
                            title = "Aún no tienes presupuestos este mes",
                            subtitle = "Define un tope mensual para alimentación, transporte u ocio y recibe alertas visuales antes de pasarte.",
                            buttonLabel = "Crear primer presupuesto",
                            onActionClick = onAddBudget,
                            actionTestTag = "budgets_empty_cta",
                        )
                    }
                }
            } else {
                // Global Budget Overview Card
                item {
                    val overallProgress = if (summary.totalBudgetLimit > 0) {
                        (summary.totalBudgetSpent / summary.totalBudgetLimit).toFloat()
                    } else 0f
                    val remaining = summary.totalBudgetLimit - summary.totalBudgetSpent
                    val barColor = when {
                        overallProgress > 1f -> financeColors.expense
                        overallProgress >= 0.75f -> financeColors.warning
                        else -> financeColors.income
                    }
                    FinanceCard {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Presupuesto total",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = barColor.copy(alpha = 0.14f),
                                ) {
                                    Text(
                                        text = "${(overallProgress * 100f).roundToInt()}% usado",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = barColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = Formatters.formatMoney(summary.totalBudgetSpent, currency, hidden),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "de ${Formatters.formatMoney(summary.totalBudgetLimit, currency, hidden)} asignados",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(12.dp))
                            AnimatedFinanceProgressBar(
                                progress = overallProgress,
                                color = barColor,
                                height = 10.dp,
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (remaining >= 0) {
                                        "Disponible: ${Formatters.formatMoney(remaining, currency, hidden)}"
                                    } else {
                                        "Excedido por ${Formatters.formatMoney(-remaining, currency, hidden)}"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (remaining >= 0) financeColors.income else financeColors.expense,
                                    modifier = Modifier.weight(1f),
                                )
                                if (summary.exceededBudgetsCount > 0 || summary.warningBudgetsCount > 0) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = if (summary.exceededBudgetsCount > 0) financeColors.expense else financeColors.warning,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${summary.exceededBudgetsCount + summary.warningBudgetsCount} en alerta",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (summary.exceededBudgetsCount > 0) financeColors.expense else financeColors.warning,
                                    )
                                }
                            }
                        }
                    }
                }

                items(
                    items = uiState.budgetSummaries,
                    key = { it.budget.id },
                ) { item ->
                    BudgetItemCard(
                        summary = item,
                        currency = currency,
                        hideBalances = hidden,
                        onClick = { onEditBudget(item.budget) },
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetItemCard(
    summary: BudgetSummary,
    currency: CurrencyOption,
    hideBalances: Boolean,
    onClick: () -> Unit,
) {
    val financeColors = LocalFinanceColors.current
    val statusColor = when {
        summary.isExceeded -> financeColors.expense
        summary.isWarning -> financeColors.warning
        else -> financeColors.income
    }
    val pct = (summary.progress * 100f).roundToInt()

    FinanceCard(
        onClick = onClick,
        modifier = Modifier.testTag("budget_card_${summary.category.key.lowercase()}"),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryIconBadge(
                    icon = summary.category.icon,
                    tint = summary.category.color,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.category.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${Formatters.formatMoney(summary.spent, currency, hideBalances)} / ${
                            Formatters.formatMoney(summary.budget.monthlyLimit, currency, hideBalances)
                        }",
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = statusColor,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            AnimatedFinanceProgressBar(
                progress = summary.progress,
                color = statusColor,
                height = 8.dp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (summary.isExceeded) {
                    "Te pasaste por ${Formatters.formatMoney(-summary.remaining, currency, hideBalances)}"
                } else if (summary.isWarning) {
                    "Cerca del límite · Te quedan ${Formatters.formatMoney(summary.remaining, currency, hideBalances)}"
                } else {
                    "Te quedan ${Formatters.formatMoney(summary.remaining, currency, hideBalances)}"
                },
                style = MaterialTheme.typography.labelMedium,
                color = if (summary.isExceeded) financeColors.expense else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
