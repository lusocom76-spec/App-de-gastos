package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.CategoryBreakdown
import com.example.data.model.CurrencyOption
import com.example.data.model.MonthlyTrendPoint
import com.example.ui.theme.LocalFinanceColors
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun ExpenseDonutChart(
    breakdown: List<CategoryBreakdown>,
    totalExpense: Double,
    currency: CurrencyOption,
    hideBalances: Boolean,
    modifier: Modifier = Modifier,
    chartSize: Dp = 152.dp,
) {
    val animationProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "donut_progress",
    )
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Box(
            modifier = Modifier.size(chartSize),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 18.dp.toPx()
                val diameter = size.minDimension - strokeWidth
                val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                val arcSize = Size(diameter, diameter)

                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth),
                )

                var startAngle = -90f
                val gapDegrees = if (breakdown.size > 1) 2.8f else 0f
                breakdown.forEach { item ->
                    val rawSweep = item.percentage * 360f * animationProgress
                    val drawSweep = (rawSweep - gapDegrees).coerceAtLeast(1f)
                    drawArc(
                        color = item.category.color,
                        startAngle = startAngle,
                        sweepAngle = drawSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                    )
                    startAngle += rawSweep
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Total",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (hideBalances) "••••" else Formatters.formatCompactMoney(totalExpense, currency),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            breakdown.take(4).forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(item.category.color),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = item.category.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${(item.percentage * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (breakdown.size > 4) {
                val othersPct = breakdown.drop(4).sumOf { it.percentage.toDouble() } * 100.0
                Text(
                    text = "+${breakdown.size - 4} categorías (${othersPct.roundToInt()}%)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun IncomeExpenseBarChart(
    points: List<MonthlyTrendPoint>,
    currency: CurrencyOption,
    hideBalances: Boolean,
    modifier: Modifier = Modifier,
) {
    val financeColors = LocalFinanceColors.current
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val maxVal = max(
        1.0,
        points.maxOfOrNull { max(it.income, it.expense) } ?: 1.0,
    )
    val anim by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "bar_anim",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LegendDot(color = financeColors.income, label = "Ingresos")
            LegendDot(color = financeColors.expense, label = "Gastos")
            Spacer(Modifier.weight(1f))
            if (!hideBalances) {
                Text(
                    text = "Máx. ${Formatters.formatCompactMoney(maxVal, currency)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp),
        ) {
            val chartHeight = size.height - 6.dp.toPx()
            val slotWidth = if (points.isEmpty()) size.width else size.width / points.size
            val barWidth = (slotWidth * 0.28f).coerceAtMost(16.dp.toPx())
            val pairGap = 4.dp.toPx()
            val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())

            // Subtle horizontal guide lines
            listOf(0f, 0.5f, 1f).forEach { fraction ->
                val y = chartHeight * fraction + 2.dp.toPx()
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            points.forEachIndexed { index, point ->
                val centerX = slotWidth * index + slotWidth / 2f
                val incomeHeight = ((point.income / maxVal).toFloat() * chartHeight * anim)
                    .coerceAtLeast(if (point.income > 0) 4.dp.toPx() else 0f)
                val expenseHeight = ((point.expense / maxVal).toFloat() * chartHeight * anim)
                    .coerceAtLeast(if (point.expense > 0) 4.dp.toPx() else 0f)

                if (incomeHeight > 0f) {
                    drawRoundRect(
                        color = financeColors.income,
                        topLeft = Offset(centerX - barWidth - pairGap / 2f, chartHeight - incomeHeight + 2.dp.toPx()),
                        size = Size(barWidth, incomeHeight),
                        cornerRadius = corner,
                    )
                }
                if (expenseHeight > 0f) {
                    drawRoundRect(
                        color = financeColors.expense,
                        topLeft = Offset(centerX + pairGap / 2f, chartHeight - expenseHeight + 2.dp.toPx()),
                        size = Size(barWidth, expenseHeight),
                        cornerRadius = corner,
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEachIndexed { index, point ->
                val isCurrent = index == points.lastIndex
                Text(
                    text = point.shortLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (isCurrent) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun LegendDot(
    color: androidx.compose.ui.graphics.Color,
    label: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
