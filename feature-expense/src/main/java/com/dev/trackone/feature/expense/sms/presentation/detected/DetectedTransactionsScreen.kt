package com.dev.trackone.feature.expense.sms.presentation.detected

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dev.trackone.core.common.util.CurrencyUtils
import com.dev.trackone.feature.expense.R
import com.dev.trackone.feature.expense.presentation.components.ChipTone
import com.dev.trackone.feature.expense.presentation.components.CircleIconButton
import com.dev.trackone.feature.expense.presentation.components.ExpenseCard
import com.dev.trackone.feature.expense.presentation.components.ExpenseEmptyState
import com.dev.trackone.feature.expense.presentation.components.ExpenseTopBar
import com.dev.trackone.feature.expense.presentation.components.IconTile
import com.dev.trackone.feature.expense.presentation.components.ToneChip
import com.dev.trackone.feature.expense.presentation.theme.ExpenseTheme
import com.dev.trackone.feature.expense.sms.domain.model.DetectedTransaction
import com.dev.trackone.feature.expense.sms.domain.model.TransactionType
import java.math.BigDecimal

/**
 * Transactions found in bank SMS, waiting for the user to accept (upload) or
 * decline (delete) each one.
 */
@Composable
fun DetectedTransactionsScreen(
    items: List<DetectedTransaction>,
    onAccept: (Long) -> Unit,
    onDecline: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        ExpenseTopBar(
            title = stringResource(R.string.detected_transactions_title),
            subtitle = if (items.isNotEmpty()) {
                pluralStringResource(R.plurals.detected_transactions_waiting, items.size, items.size)
            } else {
                null
            },
            onBack = onBack,
        )

        if (items.isEmpty()) {
            ExpenseCard(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .fillMaxWidth(),
            ) {
                ExpenseEmptyState(
                    icon = Icons.Outlined.NotificationsNone,
                    title = stringResource(R.string.detected_transactions_empty_title),
                    subtitle = stringResource(R.string.detected_transactions_empty_subtitle),
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text(
                        text = stringResource(R.string.detected_transactions_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ExpenseTheme.palette.textSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                    )
                }
                items(items, key = { it.id }) { item ->
                    DetectedTransactionRow(
                        item = item,
                        onAccept = { onAccept(item.id) },
                        onDecline = { onDecline(item.id) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}

@Composable
private fun DetectedTransactionRow(
    item: DetectedTransaction,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = ExpenseTheme.palette
    val context = LocalContext.current
    val isCredit = item.type == TransactionType.CREDIT
    val formattedAmount = CurrencyUtils.formatAmount(BigDecimal.valueOf(item.amountPaise, 2).toDouble())
    // Sign, arrow and word all say the direction, so it never rests on colour alone.
    val signedAmount = stringResource(
        if (isCredit) R.string.detected_transaction_credit_amount else R.string.detected_transaction_debit_amount,
        formattedAmount,
    )
    val typeLabel = stringResource(if (isCredit) R.string.detected_transaction_credit else R.string.detected_transaction_debit)
    // Device locale and time zone.
    val dateTime = DateUtils.formatDateTime(
        context,
        item.occurredAt,
        DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_MONTH,
    )

    ExpenseCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        contentPadding = PaddingValues(start = 14.dp, end = 12.dp, top = 14.dp, bottom = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(
                icon = if (isCredit) Icons.Rounded.SouthWest else Icons.Rounded.NorthEast,
                tint = if (isCredit) p.positive else (if (p.isDark) p.peach else p.onPeach),
                background = if (isCredit) p.mintSoft else p.peachSoft,
                size = 48.dp,
                iconSize = 22.dp,
                shape = RoundedCornerShape(16.dp),
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .semantics(mergeDescendants = true) { },
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = p.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = dateTime,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = signedAmount,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isCredit) p.positive else p.textPrimary,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ToneChip(
                        text = typeLabel,
                        tone = if (isCredit) ChipTone.Positive else ChipTone.Accent,
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            CircleIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.detected_transaction_decline, item.name),
                onClick = onDecline,
                size = 42.dp,
                iconSize = 20.dp,
                containerColor = p.track,
                contentColor = p.textSecondary,
                elevated = false,
            )
            Spacer(modifier = Modifier.width(8.dp))
            CircleIconButton(
                icon = Icons.Rounded.Check,
                contentDescription = stringResource(R.string.detected_transaction_accept, item.name),
                onClick = onAccept,
                size = 42.dp,
                iconSize = 20.dp,
                containerColor = p.forest,
                contentColor = p.onForest,
            )
        }
    }
}
