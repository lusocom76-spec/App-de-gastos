package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.data.model.CurrencyOption
import com.example.data.model.MonthlySummary
import com.example.data.model.TransactionType
import com.example.ui.components.AnimatedFinanceProgressBar
import com.example.ui.components.ExpenseDonutChart
import com.example.ui.components.FinanceCard
import com.example.ui.components.Formatters
import com.example.ui.components.IncomeExpenseBarChart
import com.example.ui.components.MonthSelectorPill
import com.example.ui.components.TransactionRow
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.viewmodel.FinanceUiState
import kotlin.math.roundToInt

@Composable
fun HomeDashboardScreen(
    uiState: FinanceUiState,
    isAutoCaptureConnected: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onTogglePrivacy: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAutoCapture: () -> Unit,
    onQuickAddTransaction: (TransactionType) -> Unit,
    onQuickAddBudget: () -> Unit,
    onQuickAddGoal: () -> Unit,
    onNavigateToMovements: () -> Unit,
    onNavigateToBudgets: () -> Unit,
    onNavigateToSavings: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val summary = uiState.monthlySummary
    val currency = uiState.preferences.currency
    val hidden = uiState.preferences.hideBalances
    val financeColors = LocalFinanceColors.current
    val pendingCount = uiState.pendingDetected.size

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top bar header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mis Gastos Ultimate",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = if (isAutoCaptureConnected) {
                                "Conexión automática activa"
                            } else {
                                "Resumen financiero personal"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isAutoCaptureConnected) {
                                financeColors.income
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                    IconButton(
                        onClick = onTogglePrivacy,
                        modifier = Modifier.testTag("home_privacy_button"),
                    ) {
                        Icon(
                            imageVector = if (hidden) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = stringResource(R.string.cd_toggle_privacy),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Month switcher
            item {
                MonthSelectorPill(
                    selectedMonth = uiState.selectedMonth,
                    onPrevious = onPreviousMonth,
                    onNext = onNextMonth,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Editorial Emerald Hero Balance Card
            item {
                HeroBalanceCard(
                    summary = summary,
                    currency = currency,
                    hideBalances = hidden,
                )
            }

            // Auto-capture status or pending review CTA
            if (!isAutoCaptureConnected || pendingCount > 0) {
                item {
                    val accent = if (pendingCount > 0) financeColors.warning else MaterialTheme.colorScheme.primary
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenAutoCapture)
                            .testTag("home_auto_capture_banner"),
                        shape = RoundedCornerShape(18.dp),
                        color = accent.copy(alpha = 0.09f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = stringResource(R.string.cd_auto_capture),
                                    tint = accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (pendingCount > 0) {
                                        "$pendingCount movimiento(s) detectado(s)"
                                    } else {
                                        "Conecta los gastos de tu celular"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = if (pendingCount > 0) {
                                        "Toca para aprobar o descartar alertas"
                                    } else {
                                        "Registra alertas de bancos y billeteras al instante"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            // Quick Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickActionTile(
                        label = stringResource(R.string.action_new_income),
                        icon = Icons.Rounded.ArrowDownward,
                        tint = financeColors.income,
                        onClick = { onQuickAddTransaction(TransactionType.INCOME) },
                        testTag = "quick_add_income",
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionTile(
                        label = stringResource(R.string.action_new_expense),
                        icon = Icons.Rounded.ArrowUpward,
                        tint = financeColors.expense,
                        onClick = { onQuickAddTransaction(TransactionType.EXPENSE) },
                        testTag = "quick_add_expense",
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionTile(
                        label = stringResource(R.string.action_new_budget),
                        icon = Icons.Rounded.PieChart,
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = onQuickAddBudget,
                        testTag = "quick_add_budget",
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionTile(
                        label = stringResource(R.string.action_new_goal),
                        icon = Icons.Rounded.Savings,
                        tint = financeColors.savings,
                        onClick = onQuickAddGoal,
                        testTag = "quick_add_goal",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // KPI Duo: Budgets health & Savings total
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CompactKpiCard(
                        title = "Presupuestos",
                        value = if (summary.totalBudgetLimit > 0) {
                            "${((summary.totalBudgetSpent / summary.totalBudgetLimit) * 100).roundToInt()}%"
                        } else {
                            "Sin definir"
                        },
                        subtitle = if (summary.totalBudgetLimit > 0) {
                            if (summary.exceededBudgetsCount > 0) {
                                "${summary.exceededBudgetsCount} excedido(s)"
                            } else {
                                "De ${Formatters.formatCompactMoney(summary.totalBudgetLimit, currency)}"
                            }
                        } else {
                            "Toca para configurar"
                        },
                        icon = Icons.Rounded.PieChart,
                        accent = if (summary.exceededBudgetsCount > 0) financeColors.expense else MaterialTheme.colorScheme.primary,
                        progress = if (summary.totalBudgetLimit > 0) {
                            (summary.totalBudgetSpent / summary.totalBudgetLimit).toFloat()
                        } else null,
                        onClick = onNavigateToBudgets,
                        modifier = Modifier.weight(1f),
                    )
                    CompactKpiCard(
                        title = "Ahorro acumulado",
                        value = Formatters.formatMoney(summary.totalSavedInGoals, currency, hidden),
                        subtitle = if (summary.totalSavingsTarget > 0) {
                            val pct = ((summary.totalSavedInGoals / summary.totalSavingsTarget) * 100).roundToInt()
                            "$pct% de tus metas"
                        } else {
                            "Crea tu primera meta"
                        },
                        icon = Icons.Rounded.Savings,
                        accent = financeColors.savings,
                        progress = if (summary.totalSavingsTarget > 0) {
                            (summary.totalSavedInGoals / summary.totalSavingsTarget).toFloat()
                        } else null,
                        onClick = onNavigateToSavings,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // 6-Month Cash Flow Bar Chart
            item {
                FinanceCard {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Flujo de los últimos 6 meses",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Comparativa mensual entre ingresos y gastos",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(14.dp))
                        IncomeExpenseBarChart(
                            points = summary.sixMonthTrend,
                            currency = currency,
                            hideBalances = hidden,
                        )
                    }
                }
            }

            // Expense Breakdown Donut Chart
            item {
                FinanceCard {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Distribución de gastos",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(14.dp))
                        if (summary.expenseBreakdown.isEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Sin gastos en este mes",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Cuando registres gastos verás aquí el desglose por categoría.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        } else {
                            ExpenseDonutChart(
                                breakdown = summary.expenseBreakdown,
                                totalExpense = summary.totalExpense,
                                currency = currency,
                                hideBalances = hidden,
                            )
                        }
                    }
                }
            }

            // Recent Transactions Preview
            item {
                FinanceCard {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Movimientos recientes",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = onNavigateToMovements,
                                modifier = Modifier.testTag("home_see_all_movements"),
                            ) {
                                Text("Ver todo")
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }

                        if (summary.monthTransactions.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ReceiptLong,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp),
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Empieza registrando tu primer movimiento",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Usa los botones de arriba o el botón + para llevar control de tu dinero.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            val recent = summary.monthTransactions.take(5)
                            recent.forEachIndexed { idx, tx ->
                                TransactionRow(
                                    transaction = tx,
                                    currency = currency,
                                    hideBalances = hidden,
                                    onClick = { onEditTransaction(tx) },
                                )
                                if (idx < recent.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant,
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBalanceCard(
    summary: MonthlySummary,
    currency: CurrencyOption,
    hideBalances: Boolean,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_balance_bg)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp)),
    ) {
        AsyncImage(
            model = R.drawable.img_balance_bg,
            contentDescription = stringResource(R.string.cd_hero_texture),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .matchParentSize(),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xD9052B24),
                            Color(0x99083A31),
                            Color(0x66062E27),
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Balance del mes",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFD8EBE4),
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = CircleShape,
                    color = Color(0x33FFFFFF),
                ) {
                    Text(
                        text = if (summary.totalIncome > 0) {
                            "Ahorro ${summary.savingsRatePercent}%"
                        } else {
                            currency.code
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFFF3D58D),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = Formatters.formatMoney(summary.balance, currency, hideBalances, showSign = summary.balance > 0),
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Saldo acumulado total: ${Formatters.formatMoney(summary.allTimeBalance, currency, hideBalances)}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFBFD9D0),
            )

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HeroStatPill(
                    label = "Ingresos",
                    value = Formatters.formatMoney(summary.totalIncome, currency, hideBalances),
                    icon = Icons.Rounded.ArrowDownward,
                    accent = Color(0xFF7CEBC8),
                    modifier = Modifier.weight(1f),
                )
                HeroStatPill(
                    label = "Gastos",
                    value = Formatters.formatMoney(summary.totalExpense, currency, hideBalances),
                    icon = Icons.Rounded.ArrowUpward,
                    accent = Color(0xFFFFAC99),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun HeroStatPill(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color(0x26FFFFFF),
        border = BorderStroke(1.dp, Color(0x29FFFFFF)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFD0E6DE),
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val borderColor = LocalFinanceColors.current.cardBorder
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CompactKpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    progress: Float?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FinanceCard(
        modifier = modifier,
        onClick = onClick,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (progress != null) {
                Spacer(Modifier.height(10.dp))
                AnimatedFinanceProgressBar(
                    progress = progress,
                    color = accent,
                    height = 6.dp,
                )
            }
        }
    }
}
