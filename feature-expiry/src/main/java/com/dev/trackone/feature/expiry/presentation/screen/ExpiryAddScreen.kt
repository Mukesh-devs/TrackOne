package com.dev.trackone.feature.expiry.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.dev.trackone.core.common.util.DateUtils
import com.dev.trackone.core.ui.component.TrackOneDatePicker
import com.dev.trackone.core.ui.soft.ChipTone
import com.dev.trackone.core.ui.soft.CircleIconButton
import com.dev.trackone.core.ui.soft.PrimaryPillButton
import com.dev.trackone.core.ui.soft.SoftCard
import com.dev.trackone.core.ui.soft.SoftDateField
import com.dev.trackone.core.ui.soft.SoftExpandableCard
import com.dev.trackone.core.ui.soft.SoftFieldLabel
import com.dev.trackone.core.ui.soft.SoftTextField
import com.dev.trackone.core.ui.soft.SoftTheme
import com.dev.trackone.core.ui.soft.ToneChip
import com.dev.trackone.feature.expiry.presentation.ExpiryFormState
import java.util.concurrent.TimeUnit

/**
 * Add/Edit screen for expiry items.
 *
 * Required fields (name, provider, both dates) sit up front; label, amount,
 * notes and sign-in details fold away so the screen opens short. When editing,
 * a folded section starts open if it already holds something.
 */
@Composable
fun ExpiryAddScreen(
    formState: ExpiryFormState,
    onNameChange: (String) -> Unit,
    onProviderChange: (String) -> Unit,
    onLabelChange: (String) -> Unit,
    onPurchasedDateChange: (Long?) -> Unit,
    onExpiryDateChange: (Long?) -> Unit,
    onNotesChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSave: () -> Unit,
    onSaveSuccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = SoftTheme.palette
    var showPurchasedDatePicker by remember { mutableStateOf(false) }
    var showExpiryDatePicker by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var showCredentials by remember {
        mutableStateOf(
            formState.isEditing && (
                formState.username.isNotBlank() ||
                    formState.email.isNotBlank() ||
                    formState.password.isNotBlank()
                ),
        )
    }
    var showOptionalFields by remember {
        mutableStateOf(
            formState.isEditing && (
                formState.label.isNotBlank() ||
                    formState.amount.isNotBlank() ||
                    formState.notes.isNotBlank()
                ),
        )
    }

    LaunchedEffect(formState.saveSuccess) {
        if (formState.saveSuccess) onSaveSuccess()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // ── What it is ──────────────────────────────────────────────────────
        SoftCard(modifier = Modifier.fillMaxWidth()) {
            SoftFieldLabel("Name", hint = "Required")
            Spacer(modifier = Modifier.height(10.dp))
            SoftTextField(
                value = formState.name,
                onValueChange = onNameChange,
                placeholder = "e.g., Netflix Premium",
                leadingIcon = Icons.Rounded.EditNote,
                error = formState.nameError,
            )

            Spacer(modifier = Modifier.height(18.dp))

            SoftFieldLabel("Provider", hint = "Required")
            Spacer(modifier = Modifier.height(10.dp))
            SoftTextField(
                value = formState.provider,
                onValueChange = onProviderChange,
                placeholder = "e.g., Netflix, Adobe, GoDaddy",
                leadingIcon = Icons.Rounded.Storefront,
                error = formState.providerError,
            )
        }

        // ── When ────────────────────────────────────────────────────────────
        SoftCard(modifier = Modifier.fillMaxWidth()) {
            SoftFieldLabel("Purchased on", hint = "Required")
            Spacer(modifier = Modifier.height(10.dp))
            SoftDateField(
                text = formState.purchasedDate?.let { DateUtils.formatDate(it, "EEE, dd MMM yyyy") },
                placeholder = "Pick a date",
                icon = Icons.Rounded.EventAvailable,
                error = formState.purchasedDateError,
                onClick = { showPurchasedDatePicker = true },
            )

            Spacer(modifier = Modifier.height(18.dp))

            SoftFieldLabel("Expires on", hint = "Required")
            Spacer(modifier = Modifier.height(10.dp))
            SoftDateField(
                text = formState.expiryDate?.let { DateUtils.formatDate(it, "EEE, dd MMM yyyy") },
                placeholder = "Pick a date",
                icon = Icons.Rounded.EventBusy,
                error = formState.expiryDateError,
                onClick = { showExpiryDatePicker = true },
            )

            // Reading the term back catches a swapped pair of dates before save.
            val purchased = formState.purchasedDate
            val expiry = formState.expiryDate
            if (purchased != null && expiry != null) {
                Spacer(modifier = Modifier.height(14.dp))
                val termDays = TimeUnit.MILLISECONDS.toDays(expiry - purchased)
                if (termDays >= 0) {
                    ToneChip(
                        text = if (termDays == 1L) "Valid for 1 day" else "Valid for $termDays days",
                        tone = ChipTone.Positive,
                    )
                } else {
                    ToneChip(text = "Expiry is before the purchase date", tone = ChipTone.Negative)
                }
            }
        }

        // ── Optional ────────────────────────────────────────────────────────
        SoftExpandableCard(
            title = "Additional details",
            subtitle = "Label, amount and notes",
            icon = Icons.Rounded.Tune,
            expanded = showOptionalFields,
            onToggle = { showOptionalFields = !showOptionalFields },
        ) {
            SoftFieldLabel("Label")
            Spacer(modifier = Modifier.height(10.dp))
            SoftTextField(
                value = formState.label,
                onValueChange = onLabelChange,
                placeholder = "e.g., Personal, Family, Office",
                leadingIcon = Icons.AutoMirrored.Rounded.Label,
            )
            Spacer(modifier = Modifier.height(16.dp))
            SoftFieldLabel("Amount")
            Spacer(modifier = Modifier.height(10.dp))
            SoftTextField(
                value = formState.amount,
                onValueChange = onAmountChange,
                placeholder = "0.00",
                leadingIcon = Icons.Rounded.Payments,
                keyboardType = KeyboardType.Decimal,
            )
            Spacer(modifier = Modifier.height(16.dp))
            SoftFieldLabel("Notes")
            Spacer(modifier = Modifier.height(10.dp))
            SoftTextField(
                value = formState.notes,
                onValueChange = onNotesChange,
                placeholder = "Any additional notes…",
                leadingIcon = Icons.AutoMirrored.Rounded.Notes,
                singleLine = false,
                minLines = 3,
                imeAction = ImeAction.Default,
            )
        }

        SoftExpandableCard(
            title = "Sign-in details",
            subtitle = "Username, email and password",
            icon = Icons.Rounded.Key,
            expanded = showCredentials,
            onToggle = { showCredentials = !showCredentials },
        ) {
            SoftFieldLabel("Username")
            Spacer(modifier = Modifier.height(10.dp))
            SoftTextField(
                value = formState.username,
                onValueChange = onUsernameChange,
                placeholder = "Your login name",
                leadingIcon = Icons.Rounded.Person,
                capitalization = KeyboardCapitalization.None,
            )
            Spacer(modifier = Modifier.height(16.dp))
            SoftFieldLabel("Email")
            Spacer(modifier = Modifier.height(10.dp))
            SoftTextField(
                value = formState.email,
                onValueChange = onEmailChange,
                placeholder = "you@example.com",
                leadingIcon = Icons.Rounded.AlternateEmail,
                keyboardType = KeyboardType.Email,
                capitalization = KeyboardCapitalization.None,
            )
            Spacer(modifier = Modifier.height(16.dp))
            SoftFieldLabel("Password")
            Spacer(modifier = Modifier.height(10.dp))
            SoftTextField(
                value = formState.password,
                onValueChange = onPasswordChange,
                placeholder = "Password",
                leadingIcon = Icons.Rounded.Lock,
                keyboardType = KeyboardType.Password,
                capitalization = KeyboardCapitalization.None,
                imeAction = ImeAction.Done,
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailing = {
                    CircleIconButton(
                        icon = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                        onClick = { passwordVisible = !passwordVisible },
                        size = 42.dp,
                        iconSize = 20.dp,
                        containerColor = p.track,
                        contentColor = p.textSecondary,
                        elevated = false,
                    )
                },
            )
        }

        PrimaryPillButton(
            text = when {
                formState.isSaving -> "Saving…"
                formState.isEditing -> "Update item"
                else -> "Save item"
            },
            onClick = onSave,
            icon = Icons.Rounded.Check,
            loading = formState.isSaving,
            modifier = Modifier.fillMaxWidth(),
        )

        // Clears the floating navigation.
        Spacer(modifier = Modifier.height(110.dp))
    }

    if (showPurchasedDatePicker) {
        TrackOneDatePicker(
            onDateSelected = { onPurchasedDateChange(it) },
            onDismiss = { showPurchasedDatePicker = false },
            initialDate = formState.purchasedDate,
            title = "Purchase date",
        )
    }

    if (showExpiryDatePicker) {
        TrackOneDatePicker(
            onDateSelected = { onExpiryDateChange(it) },
            onDismiss = { showExpiryDatePicker = false },
            initialDate = formState.expiryDate,
            title = "Expiry date",
        )
    }
}
