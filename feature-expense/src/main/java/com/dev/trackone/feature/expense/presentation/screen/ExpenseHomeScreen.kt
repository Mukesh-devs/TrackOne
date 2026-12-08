package com.dev.trackone.feature.expense.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dev.trackone.feature.expense.domain.model.ExpenseCategory
import com.dev.trackone.feature.expense.domain.model.ExpenseItem
import com.dev.trackone.feature.expense.presentation.ExpenseUiState
import com.dev.trackone.feature.expense.presentation.TimePeriod
import com.dev.trackone.feature.expense.presentation.components.AutoSizeText
import com.dev.trackone.feature.expense.presentation.components.BarDatum
import com.dev.trackone.feature.expense.presentation.components.ChipTone
import com.dev.trackone.feature.expense.presentation.components.CircleIconButton
import com.dev.trackone.feature.expense.presentation.components.ComparisonBar
import com.dev.trackone.feature.expense.presentation.components.ExpenseCard
import com.dev.trackone.feature.expense.presentation.components.ExpenseEmptyState
import com.dev.trackone.feature.expense.presentation.components.ExpenseTopBar
import com.dev.trackone.feature.expense.presentation.components.IconTile
import com.dev.trackone.feature.expense.presentation.components.SectionHeader
import com.dev.trackone.feature.expense.presentation.components.ToneChip
import com.dev.trackone.feature.expense.presentation.components.TrendBarChart
import com.dev.trackone.feature.expense.presentation.components.formatMoney
import com.dev.trackone.feature.expense.presentation.components.signedMoney
import com.dev.trackone.feature.expense.presentation.theme.ExpenseTheme
import com.dev.trackone.feature.expense.sms.presentation.detected.DetectedTransactionsBadgeButton
import java.text.DateFormatSymbols
import java.util.Calendar
import kotlin.math.roundToInt

private val Gutter = Modifier.padding(horizontal = 20.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseHomeScreen(
    uiState: ExpenseUiState,
    dateLabel: String,
    onPeriodChange: (TimePeriod) -> Unit,
    onNavigateDate: (Boolean) -> Unit,
    onPickDate: (Long) -> Unit,
    onItemClick: (ExpenseItem) -> Unit,
    onViewAllClick: () -> Unit,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    pendingDetectedCount: Int = 0,
    onDetectedTransactionsClick: () -> Unit = {},
    onStatsClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val p = ExpenseTheme.palette
    val recent = remember(uiState.items) {
        uiState.items.sortedByDescending { it.date }.take(5)
    }
    val trend = remember(uiState.expenseItems, uiState.selectedPeriod, uiState.currentDate) {
        trendBars(uiState.expenseItems, uiState.selectedPeriod, uiState.currentDate)
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 130.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                ExpenseTopBar(
                    title = "Expense Tracker",
                    subtitle = greeting(),
                    leading = {
                        IconTile(
                            icon = Icons.Rounded.AccountBalanceWallet,
                            tint = p.onForest,
                            background = p.forest,
                            size = 46.dp,
                            iconSize = 22.dp,
                        )
                    },
                    actions = {
                        DetectedTransactionsBadgeButton(
                            count = pendingDetectedCount,
                            onClick = onDetectedTransactionsClick,
                        )
                    },
                )
            }

            item {
                PeriodSelector(
                    selectedPeriod = uiState.selectedPeriod,
                    onPeriodChange = onPeriodChange,
                    dateLabel = dateLabel,
                    currentDate = uiState.currentDate,
                    onNavigateDate = onNavigateDate,
                    onPickDate = onPickDate,
                    modifier = Gutter,
                )
            }

            item {
                SpentHeroCard(
                    totalSpent = uiState.totalExpense,
                    totalIncome = uiState.totalIncome,
                    balance = uiState.balance,
                    transactionCount = uiState.items.size,
                    dateLabel = dateLabel,
                    onStatsClick = onStatsClick,
                    modifier = Gutter,
                )
            }

            item {
                TrendCard(
                    period = uiState.selectedPeriod,
                    bars = trend,
                    modifier = Gutter,
                )
            }

            item {
                SectionHeader(
                    title = "Recent Transactions",
                    actionLabel = "View all",
                    onAction = onViewAllClick,
                    modifier = Gutter.padding(top = 4.dp),
                )
            }

            item {
                if (recent.isEmpty()) {
                    ExpenseCard(modifier = Gutter.fillMaxWidth()) {
                        ExpenseEmptyState(
                            icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                            title = "No transactions yet",
                            subtitle = "Nothing recorded for $dateLabel. Tap + to add one.",
                        )
                    }
                } else {
                    TransactionGroupCard(
                        items = recent,
                        onItemClick = onItemClick,
                        showDate = uiState.selectedPeriod != TimePeriod.DAY,
                        modifier = Gutter,
                    )
                }
            }
        }
    }
}

// ── Hero: total spent ─────────────────────────────────────────────────────────

@Composable
private fun SpentHeroCard(
    totalSpent: Double,
    totalIncome: Double,
    balance: Double,
    transactionCount: Int,
    dateLabel: String,
    onStatsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = ExpenseTheme.palette
    val scale = maxOf(totalSpent, totalIncome).takeIf { it > 0 } ?: 1.0

    ExpenseCard(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(
                icon = Icons.Rounded.Payments,
                tint = p.textPrimary,
                background = p.tile,
                size = 46.dp,
                iconSize = 22.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Total Spent",
                    style = MaterialTheme.typography.titleMedium,
                    color = p.textPrimary,
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                )
            }
            CircleIconButton(
                icon = Icons.Rounded.NorthEast,
                contentDescription = "Open statistics",
                onClick = onStatsClick,
                size = 44.dp,
                iconSize = 20.dp,
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            AutoSizeText(
                text = formatMoney(totalSpent),
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                color = p.textPrimary,
                modifier = Modifier.weight(1f, fill = false),
            )
            Spacer(modifier = Modifier.width(12.dp))
            if (totalIncome > 0) {
                val share = (totalSpent / totalIncome * 100).roundToInt()
                ToneChip(
                    text = "$share% of income",
                    tone = when {
                        share > 100 -> ChipTone.Negative
                        share >= 80 -> ChipTone.Accent
                        else -> ChipTone.Positive
                    },
                    filled = share <= 100,
                )
            } else {
                ToneChip(
                    text = if (transactionCount == 1) "1 entry" else "$transactionCount entries",
                    tone = ChipTone.Positive,
                    filled = true,
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        val innerShape = RoundedCornerShape(22.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(innerShape)
                .background(p.tile)
                .border(1.dp, p.cardBorder, innerShape)
                .padding(16.dp),
        ) {
            ComparisonBar(
                label = "Income",
                value = formatMoney(totalIncome),
                fraction = (totalIncome / scale).toFloat(),
                color = p.mint,
            )
            Spacer(modifier = Modifier.height(14.dp))
            ComparisonBar(
                label = "Expenses",
                value = formatMoney(totalSpent),
                fraction = (totalSpent / scale).toFloat(),
                color = p.peach,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Balance",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textSecondary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = signedMoney(balance, isIncome = balance >= 0),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (balance >= 0) p.positive else p.negative,
                )
            }
        }
    }
}

// ── Trend ─────────────────────────────────────────────────────────────────────

@Composable
private fun TrendCard(
    period: TimePeriod,
    bars: List<BarDatum>,
    modifier: Modifier = Modifier,
) {
    val p = ExpenseTheme.palette
    val (title, subtitle) = when (period) {
        TimePeriod.DAY -> "Top Categories" to "Where the day's money went"
        TimePeriod.MONTH -> "Spending Trend" to "Spent per week of the month"
        TimePeriod.YEAR -> "Spending Trend" to "Spent per month"
    }

    ExpenseCard(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(
                icon = Icons.Rounded.BarChart,
                tint = p.textPrimary,
                background = p.tile,
                size = 46.dp,
                iconSize = 22.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (bars.none { it.value > 0 }) {
            Text(
                text = "No spending recorded in this period yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = p.textSecondary,
                modifier = Modifier.padding(vertical = 24.dp),
            )
        } else {
            TrendBarChart(bars = bars)
        }
    }
}

/**
 * Buckets the period's spend into a handful of bars: categories for a single
 * day (time of day is unreliable for manually added entries), weeks for a
 * month, months for a year.
 */
private fun trendBars(items: List<ExpenseItem>, period: TimePeriod, currentDate: Long): List<BarDatum> =
    when (period) {
        TimePeriod.DAY -> items
            .groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
            .entries
            .sortedByDescending { it.value }
            .take(4)
            .map { BarDatum(shortCategoryLabel(it.key), it.value) }

        TimePeriod.MONTH -> {
            val daysInMonth = Calendar.getInstance()
                .apply { timeInMillis = currentDate }
                .getActualMaximum(Calendar.DAY_OF_MONTH)
            val buckets = DoubleArray(5)
            val cal = Calendar.getInstance()
            items.forEach {
                cal.timeInMillis = it.date
                val day = cal.get(Calendar.DAY_OF_MONTH)
                buckets[((day - 1) / 7).coerceIn(0, 4)] += it.amount
            }
            (0 until 5).mapNotNull { week ->
                val first = week * 7 + 1
                val last = if (week == 4) daysInMonth else first + 6
                if (first > daysInMonth) null else BarDatum("$first–$last", buckets[week])
            }
        }

        TimePeriod.YEAR -> {
            val buckets = DoubleArray(12)
            val cal = Calendar.getInstance()
            items.forEach {
                cal.timeInMillis = it.date
                buckets[cal.get(Calendar.MONTH)] += it.amount
            }
            val names = DateFormatSymbols.getInstance().shortMonths
            (0 until 12).map { BarDatum(names[it], buckets[it]) }
        }
    }

private fun shortCategoryLabel(c: ExpenseCategory): String = when (c) {
    ExpenseCategory.FOOD -> "Food"
    ExpenseCategory.TRANSPORTATION -> "Transport"
    ExpenseCategory.HEALTHCARE -> "Health"
    ExpenseCategory.SAVINGS -> "Savings"
    ExpenseCategory.PERSONAL -> "Personal"
    ExpenseCategory.ENTERTAINMENT -> "Leisure"
    ExpenseCategory.OTHER_EXPENSE -> "Other"
    else -> c.displayName
}

private fun greeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
}
