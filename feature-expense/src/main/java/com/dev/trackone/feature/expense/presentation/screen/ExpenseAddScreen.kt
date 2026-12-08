package com.dev.trackone.feature.expense.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dev.trackone.core.common.util.CurrencyUtils
import com.dev.trackone.core.common.util.DateUtils
import com.dev.trackone.core.ui.component.TrackOneDatePicker
import com.dev.trackone.feature.expense.domain.model.ExpenseCategory
import com.dev.trackone.feature.expense.domain.model.PaymentMode
import com.dev.trackone.feature.expense.presentation.ExpenseFormState
import com.dev.trackone.core.ui.soft.SoftCard
import com.dev.trackone.core.ui.soft.IconTile
import com.dev.trackone.core.ui.soft.SoftDateField
import com.dev.trackone.core.ui.soft.SoftSelectChip
import com.dev.trackone.core.ui.soft.SoftTextField
import com.dev.trackone.core.ui.soft.SoftErrorText
import com.dev.trackone.core.ui.soft.SoftFieldLabel
import com.dev.trackone.core.ui.soft.PrimaryPillButton
import com.dev.trackone.core.ui.soft.SegmentedTabs
import com.dev.trackone.core.ui.soft.SoftTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpenseAddScreen(
    formState: ExpenseFormState,
    onTitleChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onTypeChange: (Boolean) -> Unit,
    onCategoryChange: (ExpenseCategory) -> Unit,
    onPaymentModeChange: (PaymentMode) -> Unit,
    onDateChange: (Long?) -> Unit,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit,
    onSaveSuccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = SoftTheme.palette
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(formState.saveSuccess) {
        if (formState.saveSuccess) onSaveSuccess()
    }

    val categories = if (formState.isIncome) {
        ExpenseCategory.getIncomeCategories()
    } else {
        ExpenseCategory.getExpenseCategories()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SegmentedTabs(
            options = listOf(false, true),
            selected = formState.isIncome,
            label = { isIncome -> if (isIncome) "Income" else "Expense" },
            onSelect = onTypeChange,
            thumbColor = p.forest,
            selectedTextColor = p.onForest,
            height = 50.dp,
        )

        AmountCard(
            amount = formState.amount,
            onAmountChange = onAmountChange,
            isIncome = formState.isIncome,
            error = formState.amountError,
        )

        SoftCard(modifier = Modifier.fillMaxWidth()) {
            SoftFieldLabel("Title", hint = "Required")
            Spacer(modifier = Modifier.height(10.dp))
            SoftTextField(
                value = formState.title,
                onValueChange = onTitleChange,
                placeholder = if (formState.isIncome) "e.g., Salary, Refund" else "e.g., Groceries, Fuel",
                leadingIcon = Icons.Rounded.EditNote,
                error = formState.titleError,
            )

            Spacer(modifier = Modifier.height(18.dp))

            SoftFieldLabel("Date", hint = "Required")
            Spacer(modifier = Modifier.height(10.dp))
            SoftDateField(
                text = formState.date?.let { DateUtils.formatDate(it, "EEE, dd MMM yyyy") },
                placeholder = "Pick a date",
                error = formState.dateError,
                onClick = { showDatePicker = true },
            )
        }

        SoftCard(modifier = Modifier.fillMaxWidth()) {
            SoftFieldLabel("Category", hint = "Optional")
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                categories.forEach { category ->
                    SoftSelectChip(
                        label = category.displayName,
                        icon = categoryIcon(category),
                        accent = categoryColor(category),
                        selected = formState.category == category,
                        onClick = { onCategoryChange(category) },
                    )
                }
            }
            formState.categoryError?.let { SoftErrorText(it) }
        }

        SoftCard(modifier = Modifier.fillMaxWidth()) {
            SoftFieldLabel("Payment mode", hint = "Required")
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PaymentMode.entries.forEach { mode ->
                    SoftSelectChip(
                        label = mode.displayName,
                        icon = paymentModeIcon(mode),
                        accent = paymentModeColor(mode),
                        selected = formState.paymentMode == mode,
                        onClick = { onPaymentModeChange(mode) },
                    )
                }
            }
            formState.paymentModeError?.let { SoftErrorText(it) }
        }

        SoftCard(modifier = Modifier.fillMaxWidth()) {
            SoftFieldLabel("Notes", hint = "Optional")
            Spacer(modifier = Modifier.height(10.dp))
            SoftTextField(
                value = formState.notes,
                onValueChange = onNotesChange,
                placeholder = "Add a note…",
                singleLine = false,
                minLines = 3,
                imeAction = ImeAction.Default,
            )
        }

        PrimaryPillButton(
            text = when {
                formState.isSaving -> "Saving…"
                formState.isEditing -> "Update transaction"
                else -> "Save transaction"
            },
            onClick = onSave,
            icon = Icons.Rounded.Check,
            loading = formState.isSaving,
            modifier = Modifier.fillMaxWidth(),
        )

        // Clears the floating navigation.
        Spacer(modifier = Modifier.height(110.dp))
    }

    if (showDatePicker) {
        TrackOneDatePicker(
            onDateSelected = { onDateChange(it) },
            onDismiss = { showDatePicker = false },
            initialDate = formState.date,
            title = "Select date",
        )
    }
}

// ── Amount ────────────────────────────────────────────────────────────────────

@Composable
private fun AmountCard(
    amount: String,
    onAmountChange: (String) -> Unit,
    isIncome: Boolean,
    error: String?,
) {
    val p = SoftTheme.palette
    val wash = if (isIncome) p.mintSoft else p.peachSoft
    val style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold, color = p.textPrimary)

    SoftCard(
        modifier = Modifier.fillMaxWidth(),
        brush = Brush.linearGradient(listOf(wash, p.card)),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(
                icon = if (isIncome) Icons.Rounded.SouthWest else Icons.Rounded.NorthEast,
                tint = p.textPrimary,
                background = p.tile.copy(alpha = if (p.isDark) 0.4f else 0.85f),
                size = 36.dp,
                iconSize = 18.dp,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = if (isIncome) "Amount received" else "Amount spent",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = p.textSecondary,
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = CurrencyUtils.getCurrencySymbol(),
                style = style.copy(color = p.textSecondary, fontWeight = FontWeight.SemiBold),
            )
            Spacer(modifier = Modifier.width(8.dp))
            BasicTextField(
                value = amount,
                onValueChange = onAmountChange,
                singleLine = true,
                textStyle = style,
                cursorBrush = SolidColor(p.forest),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next,
                ),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    Box {
                        if (amount.isEmpty()) {
                            Text(text = "0", style = style.copy(color = p.textTertiary))
                        }
                        inner()
                    }
                },
            )
        }
        error?.let { SoftErrorText(it) }
    }
}
