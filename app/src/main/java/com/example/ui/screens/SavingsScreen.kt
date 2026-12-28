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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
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
import com.example.data.local.SavingsGoalEntity
import com.example.data.model.CurrencyOption
import com.example.data.model.GoalColorOption
import com.example.data.model.GoalIconOption
import com.example.data.model.SavingsGoalSummary
import com.example.ui.components.AnimatedFinanceProgressBar
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.FinanceCard
import com.example.ui.components.Formatters
import com.example.ui.components.IllustratedEmptyState
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.viewmodel.FinanceUiState
import kotlin.math.roundToInt

@Composable
fun SavingsScreen(
    uiState: FinanceUiState,
    onAddGoal: () -> Unit,
    onOpenGoal: (SavingsGoalEntity) -> Unit,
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
                            text = "Ahorros",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Metas y fondos personales",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = onAddGoal,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("savings_add_button"),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Meta", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (uiState.savingsGoalSummaries.isEmpty()) {
                item {
                    FinanceCard {
                        IllustratedEmptyState(
                            imageRes = R.drawable.img_savings_empty,
                            imageContentDescription = stringResource(R.string.cd_empty_savings),
                            title = "Haz crecer tu patrimonio",
                            subtitle = "Crea metas para tu fondo de emergencia, un viaje o cualquier proyecto y sigue tu avance aporte a aporte.",
                            buttonLabel = "Crear primera meta",
                            onActionClick = onAddGoal,
                            actionTestTag = "savings_empty_cta",
                        )
                    }
                }
            } else {
                item {
                    val overallProgress = if (summary.totalSavingsTarget > 0) {
                        (summary.totalSavedInGoals / summary.totalSavingsTarget).toFloat()
                    } else 0f
                    FinanceCard {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Total ahorrado",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = financeColors.savings.copy(alpha = 0.16f),
                                ) {
                                    Text(
                                        text = "${uiState.savingsGoalSummaries.size} meta(s)",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = financeColors.savings,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = Formatters.formatMoney(summary.totalSavedInGoals, currency, hidden),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "de ${Formatters.formatMoney(summary.totalSavingsTarget, currency, hidden)} proyectados (${(overallProgress * 100f).roundToInt()}%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(12.dp))
                            AnimatedFinanceProgressBar(
                                progress = overallProgress,
                                color = financeColors.savings,
                                height = 10.dp,
                            )
                        }
                    }
                }

                items(
                    items = uiState.savingsGoalSummaries,
                    key = { it.goal.id },
                ) { goalSummary ->
                    SavingsGoalCard(
                        summary = goalSummary,
                        currency = currency,
                        hideBalances = hidden,
                        onOpen = { onOpenGoal(goalSummary.goal) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SavingsGoalCard(
    summary: SavingsGoalSummary,
    currency: CurrencyOption,
    hideBalances: Boolean,
    onOpen: () -> Unit,
) {
    val goal = summary.goal
    val accent = GoalColorOption.fromKey(goal.colorKey).color
    val icon = GoalIconOption.fromKey(goal.iconKey).icon
    val pct = (summary.progress * 100f).roundToInt()

    FinanceCard(
        onClick = onOpen,
        modifier = Modifier.testTag("goal_card_${goal.id}"),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryIconBadge(icon = icon, tint = accent)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = goal.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (summary.isCompleted) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Meta completada",
                                tint = accent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    goal.targetDateMillis?.let { dateMillis ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Objetivo: ${Formatters.formatDateShort(dateMillis)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(
                        text = Formatters.formatMoney(goal.currentAmount, currency, hideBalances),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "de ${Formatters.formatMoney(goal.targetAmount, currency, hideBalances)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FilledTonalButton(
                    onClick = onOpen,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("goal_contribute_button_${goal.id}"),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Aportar", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(Modifier.height(10.dp))
            AnimatedFinanceProgressBar(
                progress = summary.progress,
                color = accent,
                height = 8.dp,
            )
            if (!summary.isCompleted) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Faltan ${Formatters.formatMoney(summary.remaining, currency, hideBalances)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "¡Meta alcanzada!",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = accent,
                )
            }
        }
    }
}
