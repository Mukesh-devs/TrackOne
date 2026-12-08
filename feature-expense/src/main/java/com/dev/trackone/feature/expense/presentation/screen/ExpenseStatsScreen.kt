package com.dev.trackone.feature.expense.presentation.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dev.trackone.feature.expense.domain.model.ExpenseItem
import com.dev.trackone.feature.expense.presentation.ExpenseUiState
import com.dev.trackone.feature.expense.presentation.SpendingFilter
import com.dev.trackone.feature.expense.presentation.TimePeriod
import com.dev.trackone.feature.expense.presentation.components.AutoSizeText
import com.dev.trackone.feature.expense.presentation.components.ExpenseCard
import com.dev.trackone.feature.expense.presentation.components.ExpenseEmptyState
import com.dev.trackone.feature.expense.presentation.components.ExpenseTopBar
import com.dev.trackone.feature.expense.presentation.components.IconTile
import com.dev.trackone.feature.expense.presentation.components.SegmentedTabs
import com.dev.trackone.feature.expense.presentation.components.StatTile
import com.dev.trackone.feature.expense.presentation.components.ToneChip
import com.dev.trackone.feature.expense.presentation.components.formatMoney
import com.dev.trackone.feature.expense.presentation.components.signedMoney
import com.dev.trackone.feature.expense.presentation.components.softShadow
import com.dev.trackone.feature.expense.presentation.theme.ExpenseTheme
import kotlin.math.roundToInt

private val Gutter = Modifier.padding(horizontal = 20.dp)

private data class Slice(
    val label: String,
    val amount: Double,
    val fraction: Float,
    val count: Int,
    val color: Color,
    val icon: ImageVector,
    /** What this slice narrows to when tapped. */
    val filter: SpendingFilter,
)

/**
 * The two ways the same spend can be sliced. They share one card and one chart
 * so both are a single tap apart — stacking a second chart underneath the first
 * would bury payment modes below the fold.
 */
private enum class Breakdown(val label: String) {
    CATEGORY("Category"),
    PAYMENT_MODE("Payment Mode"),
}

@Composable
fun ExpenseStatsScreen(
    uiState: ExpenseUiState,
    dateLabel: String,
    onPeriodChange: (TimePeriod) -> Unit,
    onNavigateDate: (Boolean) -> Unit,
    onPickDate: (Long) -> Unit,
    getCsvData: () -> String,
    onSliceClick: (SpendingFilter) -> Unit,
    onMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val p = ExpenseTheme.palette

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) {
            val data = getCsvData()
            if (data.isBlank()) {
                onMessage("No transactions to export")
            } else {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(data.toByteArray()) }
                }.onSuccess {
                    onMessage("Exported successfully")
                }.onFailure {
                    onMessage("Export failed")
                }
            }
        }
    }

    val byCategory = remember(uiState.expenseItems) { categorySlices(uiState.expenseItems) }
    val byPaymentMode = remember(uiState.expenseItems) { paymentModeSlices(uiState.expenseItems) }
    val savingsRate = if (uiState.totalIncome > 0) {
        (uiState.balance / uiState.totalIncome * 100).roundToInt()
    } else {
        null
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 130.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ExpenseTopBar(
                title = "Statistics",
                subtitle = "Analytics overview",
                actions = {
                    Surface(
                        onClick = { csvLauncher.launch("transactions_${dateLabel.replace(" ", "_")}.csv") },
                        shape = CircleShape,
                        color = p.forest,
                        contentColor = p.onForest,
                        modifier = Modifier
                            .height(46.dp)
                            .softShadow(CircleShape, 10.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export CSV", style = MaterialTheme.typography.labelLarge, color = p.onForest)
                        }
                    }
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
            ExpenseCard(
                modifier = Gutter.fillMaxWidth(),
                contentPadding = PaddingValues(12.dp),
            ) {
                Row(
                    modifier = Modifier.height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatTile(
                        icon = Icons.Rounded.NorthEast,
                        label = "Spent",
                        value = formatMoney(uiState.totalExpense),
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                    StatTile(
                        icon = Icons.Rounded.SouthWest,
                        label = "Income",
                        value = formatMoney(uiState.totalIncome),
                        valueColor = p.positive,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatTile(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        label = "Balance",
                        value = signedMoney(uiState.balance, isIncome = uiState.balance >= 0),
                        highlighted = true,
                        caption = "after expenses",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                    StatTile(
                        icon = Icons.Rounded.Savings,
                        label = "Saved",
                        value = savingsRate?.let { "$it%" } ?: "—",
                        valueColor = when {
                            savingsRate == null -> p.textPrimary
                            savingsRate < 0 -> p.negative
                            else -> p.textPrimary
                        },
                        caption = if (savingsRate != null) "of income kept" else "no income yet",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }
        }

        item {
            if (byCategory.isEmpty()) {
                ExpenseCard(modifier = Gutter.fillMaxWidth()) {
                    ExpenseEmptyState(
                        icon = Icons.Rounded.PieChart,
                        title = "No spending in this period",
                        subtitle = "Add an expense to see where your money goes.",
                    )
                }
            } else {
                SpendingBreakdownCard(
                    byCategory = byCategory,
                    byPaymentMode = byPaymentMode,
                    total = uiState.totalExpense,
                    onSliceClick = onSliceClick,
                    modifier = Gutter,
                )
            }
        }
    }
}

// ── Spending breakdown ────────────────────────────────────────────────────────

/**
 * One card, one chart, two ways to slice it. The toggle sits directly under the
 * title so Category and Payment Mode are equally reachable, and the donut's
 * centre keeps showing the same total either way — which is what makes the two
 * views comparable at a glance rather than two separate charts to scroll past.
 *
 * Each ranked row opens the transactions behind that slice.
 */
@Composable
private fun SpendingBreakdownCard(
    byCategory: List<Slice>,
    byPaymentMode: List<Slice>,
    total: Double,
    onSliceClick: (SpendingFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = ExpenseTheme.palette
    var breakdown by rememberSaveable { mutableStateOf(Breakdown.CATEGORY) }

    ExpenseCard(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(
                icon = Icons.Rounded.DonutLarge,
                tint = p.textPrimary,
                background = p.tile,
                size = 46.dp,
                iconSize = 22.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Spending Breakdown", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                Text(
                    "Tap a row to see its transactions",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SegmentedTabs(
            options = Breakdown.entries,
            selected = breakdown,
            label = { it.label },
            onSelect = { breakdown = it },
        )

        Spacer(modifier = Modifier.height(20.dp))

        AnimatedContent(
            targetState = breakdown,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
            label = "spending_breakdown",
        ) { mode ->
            val slices = when (mode) {
                Breakdown.CATEGORY -> byCategory
                Breakdown.PAYMENT_MODE -> byPaymentMode
            }
            Column {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    DonutChart(slices = slices)
                    // Capped to the ring's inner diameter so a long total
                    // shrinks instead of spilling over the arcs.
                    Column(
                        modifier = Modifier.widthIn(max = 124.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "Total spent",
                            style = MaterialTheme.typography.labelMedium,
                            color = p.textSecondary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        AutoSizeText(
                            text = formatMoney(total),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = p.textPrimary,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    slices.forEachIndexed { index, s ->
                        RankedSliceRow(rank = index + 1, slice = s, onClick = { onSliceClick(s.filter) })
                    }
                }
            }
        }
    }
}

@Composable
private fun RankedSliceRow(rank: Int, slice: Slice, onClick: () -> Unit) {
    val p = ExpenseTheme.palette
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(p.tile)
            .border(1.dp, p.cardBorder, shape)
            .clickable(onClickLabel = "View ${slice.label} transactions", onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = rank.toString().padStart(2, '0'),
            style = MaterialTheme.typography.labelMedium,
            color = p.textTertiary,
            modifier = Modifier.width(22.dp),
        )
        IconTile(
            icon = slice.icon,
            tint = slice.color,
            background = slice.color.copy(alpha = if (p.isDark) 0.22f else 0.16f),
            size = 44.dp,
            iconSize = 22.dp,
            shape = RoundedCornerShape(14.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = slice.label,
                style = MaterialTheme.typography.titleSmall,
                color = p.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (slice.count == 1) "1 transaction" else "${slice.count} transactions",
                style = MaterialTheme.typography.bodySmall,
                color = p.textSecondary,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatMoney(slice.amount),
                style = MaterialTheme.typography.titleSmall,
                color = p.textPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(slice.color),
                )
                Spacer(modifier = Modifier.width(6.dp))
                ToneChip(text = "${(slice.fraction * 100).roundToInt()}%")
            }
        }
    }
}

/**
 * Ring rather than a filled pie: it leaves the middle free for the total, and
 * the gap between arcs keeps two similarly-coloured neighbours apart.
 */
@Composable
private fun DonutChart(slices: List<Slice>, modifier: Modifier = Modifier) {
    val p = ExpenseTheme.palette
    val sweep = remember(slices) { Animatable(0f) }
    LaunchedEffect(slices) { sweep.animateTo(1f, tween(800, easing = FastOutSlowInEasing)) }

    Canvas(modifier = modifier.size(196.dp)) {
        val stroke = 26.dp.toPx()
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(stroke / 2f, stroke / 2f)
        drawArc(
            color = p.track,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke),
        )
        val gap = if (slices.size > 1) 2.5f else 0f
        var start = -90f
        slices.forEach { s ->
            val angle = s.fraction * 360f * sweep.value
            drawArc(
                color = s.color,
                startAngle = start,
                sweepAngle = (angle - gap).coerceAtLeast(0.6f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke),
            )
            start += angle
        }
    }
}

// ── Helpers ───────────────────────────────────────────────────────────────────

private fun categorySlices(items: List<ExpenseItem>): List<Slice> =
    slicesOf(items, { it.category }, ::categoryColor, ::categoryIcon, SpendingFilter::ByCategory)

private fun paymentModeSlices(items: List<ExpenseItem>): List<Slice> =
    slicesOf(items, { it.paymentMode }, ::paymentModeColor, ::paymentModeIcon, SpendingFilter::ByPaymentMode)

/** Groups spend by [keyOf] and turns each group into a share of the total. */
private fun <K> slicesOf(
    items: List<ExpenseItem>,
    keyOf: (ExpenseItem) -> K,
    colorOf: (K) -> Color,
    iconOf: (K) -> ImageVector,
    filterOf: (K) -> SpendingFilter,
): List<Slice> {
    val groups = items.groupBy(keyOf)
    val totals = groups
        .mapValues { entry -> entry.value.sumOf { it.amount } }
        .filter { it.value > 0.0 }
    val total = totals.values.sum()
    if (total <= 0.0) return emptyList()
    return totals.entries
        .sortedByDescending { it.value }
        .map { (key, amount) ->
            val filter = filterOf(key)
            Slice(
                label = filter.label,
                amount = amount,
                fraction = (amount / total).toFloat(),
                count = groups[key]?.size ?: 0,
                color = colorOf(key),
                icon = iconOf(key),
                filter = filter,
            )
        }
}

// Slice colours and icons live in ExpenseChartColors.kt — the drill-down screen shares them.
