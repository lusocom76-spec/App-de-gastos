package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.data.model.FinanceCategory
import com.example.data.model.TransactionType
import com.example.ui.components.FinanceCard
import com.example.ui.components.Formatters
import com.example.ui.components.IllustratedEmptyState
import com.example.ui.components.MonthSelectorPill
import com.example.ui.components.TransactionRow
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.viewmodel.FinanceUiState

@Composable
fun MovementsScreen(
    uiState: FinanceUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onTypeFilterChange: (TransactionType?) -> Unit,
    onCategoryFilterChange: (FinanceCategory?) -> Unit,
    onClearFilters: () -> Unit,
    onOpenAutoCapture: () -> Unit,
    onAddTransaction: (TransactionType) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currency = uiState.preferences.currency
    val hidden = uiState.preferences.hideBalances
    val financeColors = LocalFinanceColors.current
    val filter = uiState.movementFilter

    val groupedByDay = remember(uiState.filteredTransactions) {
        uiState.filteredTransactions
            .groupBy { Formatters.dayStartKey(it.dateEpochMillis) }
            .entries
            .sortedByDescending { it.key }
    }

    val filteredIncome = remember(uiState.filteredTransactions) {
        uiState.filteredTransactions.filter { it.type == TransactionType.INCOME.key }.sumOf { it.amount }
    }
    val filteredExpense = remember(uiState.filteredTransactions) {
        uiState.filteredTransactions.filter { it.type == TransactionType.EXPENSE.key }.sumOf { it.amount }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Movimientos",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Historial de ingresos y gastos",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onOpenAutoCapture,
                        modifier = Modifier.testTag("movements_auto_capture_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = stringResource(R.string.cd_auto_capture),
                            tint = if (uiState.pendingDetected.isNotEmpty()) {
                                financeColors.warning
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                        )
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

            if (uiState.pendingDetected.isNotEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenAutoCapture),
                        shape = RoundedCornerShape(16.dp),
                        color = financeColors.warningContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = financeColors.warning,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "${uiState.pendingDetected.size} alerta(s) detectada(s) · Toca para revisar",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = filter.query,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Buscar por concepto, nota o categoría") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (filter.query.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("movements_search_input"),
                )
            }

            // Type Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterPill(
                        label = "Todos",
                        selected = filter.type == null,
                        onClick = { onTypeFilterChange(null) },
                        testTag = "filter_all",
                    )
                    FilterPill(
                        label = "Ingresos",
                        selected = filter.type == TransactionType.INCOME,
                        onClick = { onTypeFilterChange(TransactionType.INCOME) },
                        testTag = "filter_income",
                    )
                    FilterPill(
                        label = "Gastos",
                        selected = filter.type == TransactionType.EXPENSE,
                        onClick = { onTypeFilterChange(TransactionType.EXPENSE) },
                        testTag = "filter_expense",
                    )
                    if (filter.category != null) {
                        FilterPill(
                            label = "${filter.category.label} ×",
                            selected = true,
                            onClick = { onCategoryFilterChange(null) },
                            testTag = "filter_clear_category",
                        )
                    }
                }
            }

            // Summary strip
            if (uiState.filteredTransactions.isNotEmpty()) {
                item {
                    FinanceCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Ingresos",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = Formatters.formatMoney(filteredIncome, currency, hidden),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = financeColors.income,
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Gastos",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = Formatters.formatMoney(filteredExpense, currency, hidden),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = financeColors.expense,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Registros",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "${uiState.filteredTransactions.size}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            if (groupedByDay.isEmpty()) {
                item {
                    val hasFilter = filter.query.isNotBlank() || filter.type != null || filter.category != null
                    FinanceCard {
                        IllustratedEmptyState(
                            fallbackIcon = Icons.Rounded.ReceiptLong,
                            title = if (hasFilter) "Sin resultados" else "No hay movimientos en este mes",
                            subtitle = if (hasFilter) {
                                "Prueba limpiando los filtros o buscando otro término."
                            } else {
                                "Registra tus ingresos y gastos para ver tu historial organizado por día."
                            },
                            buttonLabel = if (hasFilter) "Limpiar filtros" else "Registrar gasto",
                            onActionClick = {
                                if (hasFilter) onClearFilters() else onAddTransaction(TransactionType.EXPENSE)
                            },
                            actionTestTag = "movements_empty_action",
                        )
                    }
                }
            } else {
                groupedByDay.forEach { (dayStart, txs) ->
                    item(key = "day_$dayStart") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = Formatters.formatDateDayHeader(dayStart),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 6.dp, top = 4.dp),
                            )
                            FinanceCard {
                                Column {
                                    txs.forEachIndexed { idx, tx ->
                                        TransactionRow(
                                            transaction = tx,
                                            currency = currency,
                                            hideBalances = hidden,
                                            onClick = { onEditTransaction(tx) },
                                        )
                                        if (idx < txs.lastIndex) {
                                            HorizontalDivider(
                                                modifier = Modifier.padding(horizontal = 16.dp),
                                                color = MaterialTheme.colorScheme.outlineVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        modifier = Modifier
            .height(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = CircleShape,
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else LocalFinanceColors.current.cardBorder,
        ),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
        }
    }
}
