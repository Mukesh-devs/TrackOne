package com.dev.trackone.feature.credential.presentation.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.dev.trackone.core.ui.soft.CircleIconButton
import com.dev.trackone.core.ui.soft.IconTile
import com.dev.trackone.core.ui.soft.PrimaryPillButton
import com.dev.trackone.core.ui.soft.SoftCard
import com.dev.trackone.core.ui.soft.SoftExpandableCard
import com.dev.trackone.core.ui.soft.SoftFieldLabel
import com.dev.trackone.core.ui.soft.SoftSelectChip
import com.dev.trackone.core.ui.soft.SoftTextField
import com.dev.trackone.core.ui.soft.SoftTheme
import com.dev.trackone.core.ui.soft.softSwitchColors
import com.dev.trackone.feature.credential.presentation.CredentialFormState

/**
 * Add / edit a credential.
 *
 * Mirrors the Expiry form: required fields up front in a "Sign-in details"
 * card, everything else tucked into collapsible sections so the screen opens
 * short and uncluttered. When editing, a section starts open if it already
 * holds something.
 *
 * @param suggestedCategories categories already in use, offered as one-tap
 * chips so the same category isn't typed three different ways.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CredentialAddScreen(
    formState: CredentialFormState,
    onTitleChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onUrlChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onFavoriteChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onSaveSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    suggestedCategories: List<String> = emptyList(),
) {
    val p = SoftTheme.palette
    var passwordVisible by remember { mutableStateOf(false) }
    var showOptionalFields by remember {
        mutableStateOf(formState.isEditing && (formState.url.isNotBlank() || formState.category.isNotBlank()))
    }
    var showNotes by remember { mutableStateOf(formState.isEditing && formState.notes.isNotBlank()) }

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
        // ── Sign-in details (required) ──────────────────────────────────────
        SoftCard(modifier = Modifier.fillMaxWidth()) {
            SoftFieldLabel("Service name", hint = "Required")
            Spacer(modifier = Modifier.height(10.dp))
            SoftTextField(
                value = formState.title,
                onValueChange = onTitleChange,
                placeholder = "e.g., Google, Netflix",
                leadingIcon = Icons.Rounded.Language,
                error = formState.titleError,
            )

            Spacer(modifier = Modifier.height(16.dp))

            SoftFieldLabel("Username", hint = "Optional")
            Spacer(modifier = Modifier.height(10.dp))
            SoftTextField(
                value = formState.username,
                onValueChange = onUsernameChange,
                placeholder = "Your login name",
                leadingIcon = Icons.Rounded.Person,
                capitalization = KeyboardCapitalization.None,
            )

            Spacer(modifier = Modifier.height(16.dp))

            SoftFieldLabel("Email", hint = "Optional")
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

            SoftFieldLabel("Password", hint = "Required")
            Spacer(modifier = Modifier.height(10.dp))
            SoftTextField(
                value = formState.password,
                onValueChange = onPasswordChange,
                placeholder = "Password",
                leadingIcon = Icons.Rounded.Key,
                error = formState.passwordError,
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

            // Live feedback while typing — no extra tap required.
            if (formState.password.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                PasswordStrengthMeter(password = formState.password)
            }
        }

        // ── Optional ────────────────────────────────────────────────────────
        SoftExpandableCard(
            title = "Additional details",
            subtitle = "Website and category",
            icon = Icons.Rounded.Link,
            expanded = showOptionalFields,
            onToggle = { showOptionalFields = !showOptionalFields },
        ) {
            SoftFieldLabel("Website")
            Spacer(modifier = Modifier.height(10.dp))
            SoftTextField(
                value = formState.url,
                onValueChange = onUrlChange,
                placeholder = "https://…",
                leadingIcon = Icons.Rounded.Link,
                keyboardType = KeyboardType.Uri,
                capitalization = KeyboardCapitalization.None,
            )
            Spacer(modifier = Modifier.height(16.dp))
            SoftFieldLabel("Category")
            Spacer(modifier = Modifier.height(10.dp))
            SoftTextField(
                value = formState.category,
                onValueChange = onCategoryChange,
                placeholder = "e.g., Social, Work, Finance",
                leadingIcon = Icons.Rounded.Category,
            )
            if (suggestedCategories.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    suggestedCategories.forEach { category ->
                        SoftSelectChip(
                            label = category,
                            selected = formState.category.equals(category, ignoreCase = true),
                            onClick = { onCategoryChange(category) },
                        )
                    }
                }
            }
        }

        SoftExpandableCard(
            title = "Notes",
            subtitle = "Recovery codes, security questions",
            icon = Icons.AutoMirrored.Rounded.Notes,
            expanded = showNotes,
            onToggle = { showNotes = !showNotes },
        ) {
            SoftTextField(
                value = formState.notes,
                onValueChange = onNotesChange,
                placeholder = "Anything you'll need later…",
                singleLine = false,
                minLines = 4,
                imeAction = ImeAction.Default,
            )
        }

        // ── Favourite ───────────────────────────────────────────────────────
        SoftCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(
                    icon = Icons.Rounded.Star,
                    tint = if (formState.isFavorite) p.onPeach else p.textSecondary,
                    background = if (formState.isFavorite) p.peach else p.track,
                    size = 40.dp,
                    iconSize = 20.dp,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mark as favourite",
                        style = MaterialTheme.typography.titleSmall,
                        color = p.textPrimary,
                    )
                    Text(
                        text = "Star this account in your list",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary,
                    )
                }
                Switch(
                    checked = formState.isFavorite,
                    onCheckedChange = onFavoriteChange,
                    colors = softSwitchColors(),
                )
            }
        }

        PrimaryPillButton(
            text = when {
                formState.isSaving -> "Saving…"
                formState.isEditing -> "Update credential"
                else -> "Save credential"
            },
            onClick = onSave,
            icon = Icons.Rounded.Check,
            loading = formState.isSaving,
            modifier = Modifier.fillMaxWidth(),
        )

        // Clears the floating navigation.
        Spacer(modifier = Modifier.height(110.dp))
    }
}

/** Four rounded segments that fill and recolour as the password gets stronger. */
@Composable
private fun PasswordStrengthMeter(password: String) {
    val p = SoftTheme.palette
    val score = remember(password) { passwordScore(password) }
    val accent = strengthColor(score)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            repeat(4) { index ->
                val fill by animateFloatAsState(if (index < score) 1f else 0f, label = "strength_segment")
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(p.track),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fill)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(accent),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Password strength: ${strengthLabel(score)}",
            style = MaterialTheme.typography.labelMedium,
            color = accent,
        )
    }
}
