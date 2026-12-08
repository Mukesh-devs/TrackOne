package com.dev.trackone.feature.expense.sms.presentation.detected

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dev.trackone.feature.expense.R
import com.dev.trackone.feature.expense.presentation.components.CircleIconButton
import com.dev.trackone.feature.expense.presentation.theme.ExpenseTheme

private const val MAX_BADGE_COUNT = 99

/** Round bell in the header; the peach badge shows how many detected transactions await review. */
@Composable
fun DetectedTransactionsBadgeButton(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = ExpenseTheme.palette
    val description = if (count > 0) {
        pluralStringResource(R.plurals.detected_transactions_pending_description, count, count)
    } else {
        stringResource(R.string.detected_transactions_title)
    }
    CircleIconButton(
        icon = Icons.Outlined.Notifications,
        contentDescription = description,
        onClick = onClick,
        modifier = modifier,
        badge = if (count > 0) {
            {
                // The button's description already carries the count.
                Box(
                    modifier = Modifier
                        .offset(x = 4.dp, y = (-2).dp)
                        .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
                        .clip(CircleShape)
                        .background(p.peach)
                        .border(2.dp, p.tile, CircleShape)
                        .padding(horizontal = 5.dp)
                        .clearAndSetSemantics { },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (count > MAX_BADGE_COUNT) {
                            stringResource(R.string.detected_transactions_badge_overflow)
                        } else {
                            count.toString()
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = p.onPeach,
                    )
                }
            }
        } else {
            null
        },
    )
}
