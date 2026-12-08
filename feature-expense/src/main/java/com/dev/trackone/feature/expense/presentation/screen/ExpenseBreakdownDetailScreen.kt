package com.dev.trackone.feature.expense.presentation.screen

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dev.trackone.core.common.util.DateUtils
import com.dev.trackone.feature.expense.domain.model.ExpenseItem
import com.dev.trackone.feature.expense.presentation.SpendingFilter
import com.dev.trackone.feature.expense.presentation.components.AutoSizeText
import com.dev.trackone.feature.expense.presentation.components.ChipTone
import com.dev.trackone.feature.expense.presentation.components.ExpenseCard
import com.dev.trackone.feature.expense.presentation.components.ExpenseEmptyState
import com.dev.trackone.feature.expense.presentation.components.ExpenseTopBar
import com.dev.trackone.feature.expense.presentation.components.IconTile
import com.dev.trackone.feature.expense.presentation.components.ToneChip
import com.dev.trackone.feature.expense.presentation.components.formatMoney
import com.dev.trackone.feature.expense.presentation.theme.ExpenseTheme
import java.util.Calendar
import kotlin.math.roundToInt

private val Gutter = Modifier.padding(horizontal = 20.dp)

/**
 * The transactions behind one slice of the statistics breakdown.
 *
 * Opened by tapping a ranked row, so it inherits that slice's accent colour and
 * icon — with the chart gone from the screen, those are what say which slice
 * you are looking at. [items] is already narrowed to the period the chart was
 * showing, so this only has to apply [filter] on top.
 */
@Composable
fun ExpenseBreakdownDetailScreen(
    filter: SpendingFilter,
    items: List<ExpenseItem>,
    periodLabel: String,
    periodTotal: Double,
    onItemClick: (ExpenseItem) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = ExpenseTheme.palette
    val matching = remember(items, filter) { items.filter(filter::matches) }
    val total = remember(matching) { matching.sumOf { it.amount } }
    val grouped = remember(matching) {
        matching
            .sortedByDescending { it.date }
            .groupBy { DateUtils.getStartOfDay(it.date) }
            .toSortedMap(compareByDescending { it })
    }
    val share = if (periodTotal > 0.0) (total / periodTotal).toFloat() else 0f
    val accent = filter.accentColor()

    val cal = Calendar.getInstance()
    val todayStart = DateUtils.getStartOfDay(cal.timeInMillis)
    cal.add(Calendar.DAY_OF_YEAR, -1)
    val yesterdayStart = DateUtils.getStartOfDay(cal.timeInMillis)

    Column(modifier = modifier.fillMaxSize()) {
        ExpenseTopBar(
            title = filter.label,
            subtitle = periodLabel,
            onBack = onBack,
        )

        LazyColumn(
            contentPadding = PaddingValues(
                top = 8.dp,
                bottom = 32.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                SummaryCard(
                    icon = filter.icon(),
                    total = total,
                    count = matching.size,
                    share = share,
                    periodLabel = periodLabel,
                    accent = accent,
                    modifier = Gutter,
                )
            }

            if (grouped.isEmpty()) {
                item {
                    ExpenseCard(modifier = Gutter.fillMaxWidth()) {
                        ExpenseEmptyState(
                            icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                            title = "No transactions",
                            subtitle = "Nothing spent on ${filter.label} in $periodLabel.",
                        )
                    }
                }
            } else {
                grouped.forEach { (dayMillis, itemsForDay) ->
                    item(key = "header_$dayMillis") {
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
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = formatMoney(itemsForDay.sumOf { it.amount }),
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

@Composable
private fun SummaryCard(
    icon: ImageVector,
    total: Double,
    count: Int,
    share: Float,
    periodLabel: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val p = ExpenseTheme.palette
    val animatedShare by animateFloatAsState(
        targetValue = share.coerceIn(0f, 1f),
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "share_bar",
    )

    ExpenseCard(
        modifier = modifier.fillMaxWidth(),
        brush = Brush.linearGradient(listOf(accent.copy(alpha = if (p.isDark) 0.22f else 0.18f), p.card)),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(
                icon = icon,
                tint = accent,
                background = p.tile,
                size = 46.dp,
                iconSize = 22.dp,
                shape = RoundedCornerShape(16.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Total spent", style = MaterialTheme.typography.bodyMedium, color = p.textSecondary)
                Text(
                    text = if (count == 1) "1 transaction" else "$count transactions",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textTertiary,
                )
            }
            ToneChip(
                text = "${(share * 100).roundToInt()}% of total",
                tone = ChipTone.Neutral,
                filled = true,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        AutoSizeText(
            text = formatMoney(total),
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
            color = p.textPrimary,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(p.track),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedShare)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(accent),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Share of all spending in $periodLabel",
            style = MaterialTheme.typography.bodySmall,
            color = p.textSecondary,
        )
    }
}
