package com.dev.trackone.feature.expense.presentation.screen

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.dev.trackone.feature.expense.domain.model.ExpenseCategory
import com.dev.trackone.feature.expense.domain.model.PaymentMode
import com.dev.trackone.feature.expense.presentation.SpendingFilter

/**
 * Slice colours for the statistics breakdown, also used for each category's
 * icon tile.
 *
 * Mid-tone and slightly muted so they sit on the mint canvas without shouting,
 * yet still far enough apart in hue that neighbouring donut slices stay
 * distinguishable in both light and dark mode.
 *
 * Shared rather than file-private so the drill-down screen can carry the same
 * accent as the slice that opened it — that colour is the only thing tying the
 * two screens together once the chart is off-screen.
 */
internal fun categoryColor(c: ExpenseCategory): Color = when (c) {
    ExpenseCategory.FOOD -> Color(0xFFEE9A6C)
    ExpenseCategory.TRANSPORTATION -> Color(0xFF6A9FC6)
    ExpenseCategory.HOUSING -> Color(0xFF3F8A63)
    ExpenseCategory.UTILITIES -> Color(0xFF9D86CC)
    ExpenseCategory.HEALTHCARE -> Color(0xFFDE7676)
    ExpenseCategory.SHOPPING -> Color(0xFFE2B24F)
    ExpenseCategory.ENTERTAINMENT -> Color(0xFFD685AE)
    ExpenseCategory.EDUCATION -> Color(0xFF7A8BD6)
    ExpenseCategory.TRAVEL -> Color(0xFF4FAEA2)
    ExpenseCategory.PERSONAL -> Color(0xFFB58F6E)
    ExpenseCategory.INSURANCE -> Color(0xFF7F95A6)
    ExpenseCategory.SAVINGS -> Color(0xFF7CC096)
    ExpenseCategory.OTHER_EXPENSE -> Color(0xFF9DAAA2)
    ExpenseCategory.SALARY -> Color(0xFF3F8A63)
    ExpenseCategory.FREELANCE -> Color(0xFF5DAE80)
    ExpenseCategory.INVESTMENTS -> Color(0xFF4F9C94)
    ExpenseCategory.GIFTS_RECEIVED -> Color(0xFFEE9A6C)
    ExpenseCategory.OTHER_INCOME -> Color(0xFF7CC096)
}

internal fun categoryIcon(c: ExpenseCategory): ImageVector = when (c) {
    ExpenseCategory.FOOD -> Icons.Rounded.Restaurant
    ExpenseCategory.TRANSPORTATION -> Icons.Rounded.DirectionsCar
    ExpenseCategory.HOUSING -> Icons.Rounded.Home
    ExpenseCategory.UTILITIES -> Icons.Rounded.Bolt
    ExpenseCategory.HEALTHCARE -> Icons.Rounded.HealthAndSafety
    ExpenseCategory.SHOPPING -> Icons.Rounded.ShoppingBag
    ExpenseCategory.ENTERTAINMENT -> Icons.Rounded.Movie
    ExpenseCategory.EDUCATION -> Icons.Rounded.School
    ExpenseCategory.TRAVEL -> Icons.Rounded.Flight
    ExpenseCategory.PERSONAL -> Icons.Rounded.Person
    ExpenseCategory.INSURANCE -> Icons.Rounded.Shield
    ExpenseCategory.SAVINGS -> Icons.Rounded.Savings
    ExpenseCategory.OTHER_EXPENSE -> Icons.Rounded.Category
    ExpenseCategory.SALARY -> Icons.Rounded.Work
    ExpenseCategory.FREELANCE -> Icons.Rounded.Laptop
    ExpenseCategory.INVESTMENTS -> Icons.AutoMirrored.Rounded.ShowChart
    ExpenseCategory.GIFTS_RECEIVED -> Icons.Rounded.CardGiftcard
    ExpenseCategory.OTHER_INCOME -> Icons.Rounded.Payments
}

internal fun paymentModeColor(m: PaymentMode): Color = when (m) {
    PaymentMode.CREDIT_CARD -> Color(0xFF9D86CC)
    PaymentMode.DEBIT_CARD -> Color(0xFF6A9FC6)
    PaymentMode.UPI -> Color(0xFF3F8A63)
    PaymentMode.CASH -> Color(0xFFE2B24F)
    PaymentMode.NET_BANKING -> Color(0xFFEE9A6C)
    PaymentMode.OTHERS -> Color(0xFF9DAAA2)
}

internal fun paymentModeIcon(m: PaymentMode): ImageVector = when (m) {
    PaymentMode.CREDIT_CARD, PaymentMode.DEBIT_CARD -> Icons.Rounded.CreditCard
    PaymentMode.UPI -> Icons.Rounded.QrCode2
    PaymentMode.CASH -> Icons.Rounded.Payments
    PaymentMode.NET_BANKING -> Icons.Rounded.AccountBalance
    PaymentMode.OTHERS -> Icons.Rounded.Wallet
}

internal fun SpendingFilter.accentColor(): Color = when (this) {
    is SpendingFilter.ByCategory -> categoryColor(category)
    is SpendingFilter.ByPaymentMode -> paymentModeColor(mode)
}

internal fun SpendingFilter.icon(): ImageVector = when (this) {
    is SpendingFilter.ByCategory -> categoryIcon(category)
    is SpendingFilter.ByPaymentMode -> paymentModeIcon(mode)
}
