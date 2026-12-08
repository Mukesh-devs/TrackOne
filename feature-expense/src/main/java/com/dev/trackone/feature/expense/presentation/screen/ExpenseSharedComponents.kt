package com.dev.trackone.feature.expense.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dev.trackone.core.common.util.DateUtils
import com.dev.trackone.feature.expense.domain.model.ExpenseItem
import com.dev.trackone.feature.expense.presentation.TimePeriod
import com.dev.trackone.feature.expense.presentation.components.CircleIconButton
import com.dev.trackone.feature.expense.presentation.components.ExpenseCard
import com.dev.trackone.feature.expense.presentation.components.IconTile
import com.dev.trackone.feature.expense.presentation.components.PillTabs
import com.dev.trackone.feature.expense.presentation.components.ToneChip
import com.dev.trackone.feature.expense.presentation.components.signedMoney
import com.dev.trackone.feature.expense.presentation.theme.ExpenseTheme

/**
 * Day / Month / Year pills over a date stepper, shared by Home, Transactions
 * and Stats so the period is chosen the same way everywhere.
 *
 * The arrows step one period at a time; tapping the date in the middle opens a
 * picker instead, because stepping to a date a year back is a dozen taps.
 */
@Composable
fun PeriodSelector(
    selectedPeriod: TimePeriod,
    onPeriodChange: (TimePeriod) -> Unit,
    dateLabel: String,
    currentDate: Long,
    onNavigateDate: (Boolean) -> Unit,
    onPickDate: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = ExpenseTheme.palette
    var showPicker by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PillTabs(
            options = TimePeriod.entries,
            selected = selectedPeriod,
            label = { it.label },
            onSelect = onPeriodChange,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CircleIconButton(
                icon = Icons.Rounded.ChevronLeft,
                contentDescription = "Previous",
                onClick = { onNavigateDate(false) },
                size = 44.dp,
                elevated = false,
            )
            Surface(
                onClick = { showPicker = true },
                shape = CircleShape,
                color = p.tile,
                border = BorderStroke(1.dp, p.cardBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .semantics {
                        contentDescription = "$dateLabel. " + when (selectedPeriod) {
                            TimePeriod.DAY -> "Choose a day"
                            TimePeriod.MONTH -> "Choose a month"
                            TimePeriod.YEAR -> "Choose a year"
                        }
                    },
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = p.forest,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = p.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = p.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            CircleIconButton(
                icon = Icons.Rounded.ChevronRight,
                contentDescription = "Next",
                onClick = { onNavigateDate(true) },
                size = 44.dp,
                elevated = false,
            )
        }
    }

    if (showPicker) {
        PeriodPickerDialog(
            period = selectedPeriod,
            currentDate = currentDate,
            onPick = onPickDate,
            onDismiss = { showPicker = false },
        )
    }
}

/**
 * One transaction, styled like the reference's product rows: a tinted icon
 * tile, title and context on the left, signed amount and payment chip on the
 * right.
 *
 * @param showDate show the day instead of the time — for lists that are not
 * already grouped by day.
 */
@Composable
fun ExpenseListItem(
    item: ExpenseItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDate: Boolean = false,
) {
    val p = ExpenseTheme.palette
    val color = categoryColor(item.category)
    val shape = RoundedCornerShape(22.dp)
    val whenText = if (showDate) {
        DateUtils.formatDate(item.date, "dd MMM")
    } else {
        DateUtils.formatDate(item.date, "h:mm a")
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(p.tile)
            .border(1.dp, p.cardBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTile(
            icon = categoryIcon(item.category),
            tint = color,
            background = color.copy(alpha = if (p.isDark) 0.22f else 0.16f),
            size = 48.dp,
            iconSize = 24.dp,
            shape = RoundedCornerShape(16.dp),
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                color = p.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${item.category.displayName} · $whenText",
                style = MaterialTheme.typography.bodySmall,
                color = p.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = signedMoney(item.amount, item.isIncome),
                style = MaterialTheme.typography.titleSmall,
                color = if (item.isIncome) p.positive else p.textPrimary,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(4.dp))
            ToneChip(
                text = item.paymentMode.displayName,
                icon = paymentModeIcon(item.paymentMode),
            )
        }
    }
}

/** A frosted card holding a run of [ExpenseListItem]s. */
@Composable
fun TransactionGroupCard(
    items: List<ExpenseItem>,
    onItemClick: (ExpenseItem) -> Unit,
    modifier: Modifier = Modifier,
    showDate: Boolean = false,
) {
    ExpenseCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        contentPadding = PaddingValues(8.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items.forEach { item ->
                ExpenseListItem(item = item, onClick = { onItemClick(item) }, showDate = showDate)
            }
        }
    }
}

/** "Today, 08 Dec 2026" / "Yesterday, …" / "05 Dec 2026". */
internal fun dayHeaderLabel(dayStartMillis: Long, todayStart: Long, yesterdayStart: Long): String =
    when (dayStartMillis) {
        todayStart -> "Today, ${DateUtils.formatDate(dayStartMillis)}"
        yesterdayStart -> "Yesterday, ${DateUtils.formatDate(dayStartMillis)}"
        else -> DateUtils.formatDate(dayStartMillis)
    }
