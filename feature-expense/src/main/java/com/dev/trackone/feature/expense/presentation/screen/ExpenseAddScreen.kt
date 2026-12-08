package com.dev.trackone.feature.expense.presentation.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dev.trackone.core.common.util.CurrencyUtils
import com.dev.trackone.core.common.util.DateUtils
import com.dev.trackone.core.ui.component.TrackOneDatePicker
import com.dev.trackone.feature.expense.domain.model.ExpenseCategory
import com.dev.trackone.feature.expense.domain.model.PaymentMode
import com.dev.trackone.feature.expense.presentation.ExpenseFormState
import com.dev.trackone.feature.expense.presentation.components.ExpenseCard
import com.dev.trackone.feature.expense.presentation.components.IconTile
import com.dev.trackone.feature.expense.presentation.components.PrimaryPillButton
import com.dev.trackone.feature.expense.presentation.components.SegmentedTabs
import com.dev.trackone.feature.expense.presentation.theme.ExpenseTheme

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
    val p = ExpenseTheme.palette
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

        ExpenseCard(modifier = Modifier.fillMaxWidth()) {
            FieldLabel("Title", hint = "Required")
            Spacer(modifier = Modifier.height(10.dp))
            InputField(
                value = formState.title,
                onValueChange = onTitleChange,
                placeholder = if (formState.isIncome) "e.g., Salary, Refund" else "e.g., Groceries, Fuel",
                leadingIcon = Icons.Rounded.EditNote,
                error = formState.titleError,
            )

            Spacer(modifier = Modifier.height(18.dp))

            FieldLabel("Date", hint = "Required")
            Spacer(modifier = Modifier.height(10.dp))
            DateField(
                date = formState.date,
                error = formState.dateError,
                onClick = { showDatePicker = true },
            )
        }

        ExpenseCard(modifier = Modifier.fillMaxWidth()) {
            FieldLabel("Category", hint = "Optional")
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                categories.forEach { category ->
                    SelectChip(
                        label = category.displayName,
                        icon = categoryIcon(category),
                        accent = categoryColor(category),
                        selected = formState.category == category,
                        onClick = { onCategoryChange(category) },
                    )
                }
            }
            formState.categoryError?.let { ErrorText(it) }
        }

        ExpenseCard(modifier = Modifier.fillMaxWidth()) {
            FieldLabel("Payment mode", hint = "Required")
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PaymentMode.entries.forEach { mode ->
                    SelectChip(
                        label = mode.displayName,
                        icon = paymentModeIcon(mode),
                        accent = paymentModeColor(mode),
                        selected = formState.paymentMode == mode,
                        onClick = { onPaymentModeChange(mode) },
                    )
                }
            }
            formState.paymentModeError?.let { ErrorText(it) }
        }

        ExpenseCard(modifier = Modifier.fillMaxWidth()) {
            FieldLabel("Notes", hint = "Optional")
            Spacer(modifier = Modifier.height(10.dp))
            InputField(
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
    val p = ExpenseTheme.palette
    val wash = if (isIncome) p.mintSoft else p.peachSoft
    val style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold, color = p.textPrimary)

    ExpenseCard(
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
        error?.let { ErrorText(it) }
    }
}

// ── Form pieces ───────────────────────────────────────────────────────────────

@Composable
private fun FieldLabel(text: String, hint: String? = null) {
    val p = ExpenseTheme.palette
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = p.textPrimary,
            modifier = Modifier.weight(1f),
        )
        if (hint != null) {
            Text(text = hint, style = MaterialTheme.typography.labelSmall, color = p.textTertiary)
        }
    }
}

@Composable
private fun ErrorText(message: String) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        color = ExpenseTheme.palette.negative,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp),
    )
}

/** Soft filled field: no outline until focused, then a forest-green ring. */
@Composable
private fun InputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector? = null,
    error: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    imeAction: ImeAction = ImeAction.Next,
) {
    val p = ExpenseTheme.palette
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        when {
            error != null -> p.negative
            focused -> p.forest
            else -> p.cardBorder
        },
        label = "field_border",
    )
    val shape = RoundedCornerShape(18.dp)
    val textStyle = MaterialTheme.typography.bodyLarge.copy(color = p.textPrimary)

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        interactionSource = interaction,
        singleLine = singleLine,
        minLines = minLines,
        textStyle = textStyle,
        cursorBrush = SolidColor(p.forest),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = imeAction,
        ),
        modifier = Modifier.fillMaxWidth(),
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(p.tile)
                    .border(if (focused || error != null) 1.5.dp else 1.dp, borderColor, shape)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (focused) p.forest else p.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(text = placeholder, style = textStyle.copy(color = p.textTertiary))
                    }
                    inner()
                }
            }
        },
    )
    error?.let { ErrorText(it) }
}

@Composable
private fun DateField(date: Long?, error: String?, onClick: () -> Unit) {
    val p = ExpenseTheme.palette
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(p.tile)
            .border(if (error != null) 1.5.dp else 1.dp, if (error != null) p.negative else p.cardBorder, shape)
            .clickable(onClickLabel = "Choose date", onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTile(
            icon = Icons.Rounded.CalendarMonth,
            tint = p.forest,
            background = p.mintSoft,
            size = 40.dp,
            iconSize = 20.dp,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = date?.let { DateUtils.formatDate(it, "EEE, dd MMM yyyy") } ?: "Pick a date",
                style = MaterialTheme.typography.titleSmall,
                color = if (date != null) p.textPrimary else p.textTertiary,
            )
            Text(text = "Tap to change", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = p.textSecondary,
        )
    }
    error?.let { ErrorText(it) }
}

/** Selectable pill with a tinted icon; turns forest green when chosen. */
@Composable
private fun SelectChip(
    label: String,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val p = ExpenseTheme.palette
    val bg by animateColorAsState(if (selected) p.forest else p.tile, label = "chip_bg")
    val fg by animateColorAsState(if (selected) p.onForest else p.textPrimary, label = "chip_fg")
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, if (selected) Color.Transparent else p.cardBorder, CircleShape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(start = 5.dp, end = 14.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (selected) p.onForest.copy(alpha = 0.18f) else accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) p.onForest else accent,
                modifier = Modifier.size(16.dp),
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = fg)
    }
}
