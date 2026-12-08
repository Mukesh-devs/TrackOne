package com.dev.trackone.feature.expense.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dev.trackone.core.common.util.DateUtils
import com.dev.trackone.feature.expense.domain.model.ExpenseItem
import com.dev.trackone.feature.expense.presentation.ExpenseUiState
import com.dev.trackone.feature.expense.presentation.TimePeriod
import com.dev.trackone.feature.expense.presentation.components.ExpenseCard
import com.dev.trackone.feature.expense.presentation.components.ExpenseEmptyState
import com.dev.trackone.feature.expense.presentation.components.ExpenseTopBar
import com.dev.trackone.feature.expense.presentation.components.SegmentedTabs
import com.dev.trackone.feature.expense.presentation.components.StatTile
import com.dev.trackone.feature.expense.presentation.components.formatMoney
import com.dev.trackone.feature.expense.presentation.theme.ExpenseTheme
import java.util.Calendar

private val Gutter = Modifier.padding(horizontal = 20.dp)

/** Which side of the ledger the list shows. */
private enum class LedgerFilter(val label: String) {
    ALL("All"),
    EXPENSES("Expenses"),
    INCOME("Income"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseTransactionsScreen(
    uiState: ExpenseUiState,
    dateLabel: String,
    onPeriodChange: (TimePeriod) -> Unit,
    onNavigateDate: (Boolean) -> Unit,
    onPickDate: (Long) -> Unit,
    onItemClick: (ExpenseItem) -> Unit,
    onBack: () -> Unit,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val p = ExpenseTheme.palette
    var filter by rememberSaveable { mutableStateOf(LedgerFilter.ALL) }

    val visible = remember(uiState.items, filter) {
        when (filter) {
            LedgerFilter.ALL -> uiState.items
            LedgerFilter.EXPENSES -> uiState.items.filter { !it.isIncome }
            LedgerFilter.INCOME -> uiState.items.filter { it.isIncome }
        }
    }
    // Group by day (start of day millis), newest first.
    val grouped = remember(visible) {
        visible
            .sortedByDescending { it.date }
            .groupBy { DateUtils.getStartOfDay(it.date) }
            .toSortedMap(compareByDescending { it })
    }

    val cal = Calendar.getInstance()
    val todayStart = DateUtils.getStartOfDay(cal.timeInMillis)
    cal.add(Calendar.DAY_OF_YEAR, -1)
    val yesterdayStart = DateUtils.getStartOfDay(cal.timeInMillis)

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 130.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                ExpenseTopBar(
                    title = "Transactions",
                    subtitle = if (uiState.items.size == 1) "1 entry" else "${uiState.items.size} entries",
                    onBack = onBack,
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
                Row(
                    modifier = Gutter
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatTile(
                        icon = Icons.Rounded.NorthEast,
                        label = "Spent",
                        value = formatMoney(uiState.totalExpense),
                        highlighted = true,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                    StatTile(
                        icon = Icons.Rounded.SouthWest,
                        label = "Received",
                        value = formatMoney(uiState.totalIncome),
                        valueColor = p.positive,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }

            item {
                SegmentedTabs(
                    options = LedgerFilter.entries,
                    selected = filter,
                    label = { it.label },
                    onSelect = { filter = it },
                    thumbColor = p.forest,
                    selectedTextColor = p.onForest,
                    modifier = Gutter,
                )
            }

            if (grouped.isEmpty()) {
                item {
                    ExpenseCard(modifier = Gutter.fillMaxWidth()) {
                        ExpenseEmptyState(
                            icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                            title = "No transactions",
                            subtitle = when (filter) {
                                LedgerFilter.ALL -> "Nothing recorded for $dateLabel."
                                LedgerFilter.EXPENSES -> "No expenses recorded for $dateLabel."
                                LedgerFilter.INCOME -> "No income recorded for $dateLabel."
                            },
                        )
                    }
                }
            } else {
                grouped.forEach { (dayMillis, itemsForDay) ->
                    item(key = "header_$dayMillis") {
                        val spent = itemsForDay.filter { !it.isIncome }.sumOf { it.amount }
                        val received = itemsForDay.filter { it.isIncome }.sumOf { it.amount }
                        Row(
                            modifier = Gutter
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = dayHeaderLabel(dayMillis, todayStart, yesterdayStart),
                                style = MaterialTheme.typography.titleSmall,
                                color = p.textPrimary,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                            Text(
                                text = if (filter == LedgerFilter.INCOME || (spent == 0.0 && received > 0.0)) {
                                    "Received ${formatMoney(received)}"
                                } else {
                                    "Spent ${formatMoney(spent)}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = p.textSecondary,
                            )
                        }
                    }
                    item(key = "group_$dayMillis") {
                        TransactionGroupCard(
                            items = itemsForDay,
                            onItemClick = onItemClick,
                            modifier = Gutter,
                        )
                    }
                }
            }
        }
    }
}
