package com.dev.trackone.feature.expiry.presentation.screen

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.dev.trackone.core.common.util.DateUtils
import com.dev.trackone.core.ui.soft.ChipTone
import com.dev.trackone.core.ui.soft.SoftTheme
import com.dev.trackone.feature.expiry.domain.model.ExpiryItem

/** Within this many days an item counts as "expiring soon". */
internal const val SOON_DAYS = 30L

/** Within this many days it is urgent and turns red. */
private const val URGENT_DAYS = 7L

/** Where an item stands, driving its chip, colour and filter tab. */
internal enum class ExpiryState { EXPIRED, URGENT, SOON, ACTIVE }

internal fun ExpiryItem.state(now: Long = System.currentTimeMillis()): ExpiryState {
    val days = DateUtils.daysUntil(expiryDate)
    return when {
        expiryDate < now -> ExpiryState.EXPIRED
        days <= URGENT_DAYS -> ExpiryState.URGENT
        days <= SOON_DAYS -> ExpiryState.SOON
        else -> ExpiryState.ACTIVE
    }
}

/** What the list shows as the item's name — its label when it has one. */
internal val ExpiryItem.displayName: String get() = label.ifBlank { name }

/** "Expired" / "Today" / "1 day left" / "23 days left". */
internal fun ExpiryItem.daysLeftLabel(now: Long = System.currentTimeMillis()): String {
    val days = DateUtils.daysUntil(expiryDate)
    return when {
        expiryDate < now -> "Expired"
        days == 0L -> "Today"
        days == 1L -> "1 day left"
        else -> "$days days left"
    }
}

/** How far through its paid-for term the item is, 0..1. */
internal fun ExpiryItem.termUsed(now: Long = System.currentTimeMillis()): Float {
    val span = expiryDate - purchasedDate
    if (span <= 0L) return 1f
    return ((now - purchasedDate).toFloat() / span).coerceIn(0f, 1f)
}

internal fun ExpiryState.tone(): ChipTone = when (this) {
    ExpiryState.EXPIRED, ExpiryState.URGENT -> ChipTone.Negative
    ExpiryState.SOON -> ChipTone.Accent
    ExpiryState.ACTIVE -> ChipTone.Positive
}

/** Text/progress colour for the state — strong enough to read on a tile. */
@Composable
internal fun ExpiryState.color(): Color {
    val p = SoftTheme.palette
    return when (this) {
        ExpiryState.EXPIRED, ExpiryState.URGENT -> p.negative
        // The scheme's tertiary is the readable, darker peach.
        ExpiryState.SOON -> MaterialTheme.colorScheme.tertiary
        ExpiryState.ACTIVE -> p.positive
    }
}

/** Soft wash behind the state, for hero cards. */
@Composable
internal fun ExpiryState.wash(): Color {
    val p = SoftTheme.palette
    return when (this) {
        ExpiryState.EXPIRED, ExpiryState.URGENT -> p.negativeSoft
        ExpiryState.SOON -> p.peachSoft
        ExpiryState.ACTIVE -> p.mintSoft
    }
}
