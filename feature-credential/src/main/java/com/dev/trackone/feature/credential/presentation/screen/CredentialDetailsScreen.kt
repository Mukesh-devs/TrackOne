package com.dev.trackone.feature.credential.presentation.screen

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dev.trackone.core.ui.component.TrackOneDeleteDialog
import com.dev.trackone.core.ui.soft.ChipTone
import com.dev.trackone.core.ui.soft.LetterAvatar
import com.dev.trackone.core.ui.soft.PrimaryPillButton
import com.dev.trackone.core.ui.soft.SoftCard
import com.dev.trackone.core.ui.soft.SoftCopyField
import com.dev.trackone.core.ui.soft.SoftTheme
import com.dev.trackone.core.ui.soft.SoftTopBar
import com.dev.trackone.core.ui.soft.ToneChip
import com.dev.trackone.feature.credential.domain.model.CredentialItem
import com.dev.trackone.feature.credential.presentation.CredentialUiState

/**
 * All accounts stored under one service name. Self-contained: owns its back
 * header, matching the Expiry and Expense detail screens.
 */
@Composable
fun CredentialDetailsScreen(
    groupTitle: String,
    uiState: CredentialUiState,
    onBack: () -> Unit,
    onEditItem: (CredentialItem) -> Unit,
    onDeleteItem: (CredentialItem) -> Unit,
    onCopied: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var itemToDelete by remember { mutableStateOf<CredentialItem?>(null) }

    val items = uiState.items.filter { it.title == groupTitle }

    Column(modifier = modifier.fillMaxSize()) {
        SoftTopBar(
            title = groupTitle,
            subtitle = if (items.size == 1) "1 account" else "${items.size} accounts",
            onBack = onBack,
        )

        LazyColumn(
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = 32.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
                AccountCard(
                    item = item,
                    index = index,
                    total = items.size,
                    onEdit = { onEditItem(item) },
                    onDelete = { itemToDelete = item },
                    onCopy = { text, label ->
                        copyToClipboard(context, text, label)
                        onCopied("$label copied")
                    },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }

    itemToDelete?.let { item ->
        TrackOneDeleteDialog(
            itemName = item.title,
            onConfirm = {
                onDeleteItem(item)
                itemToDelete = null
            },
            onDismiss = { itemToDelete = null },
        )
    }
}

@Composable
private fun AccountCard(
    item: CredentialItem,
    index: Int,
    total: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCopy: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = SoftTheme.palette
    val score = remember(item.password) { passwordScore(item.password) }

    SoftCard(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LetterAvatar(name = item.title, size = 46.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (total > 1) "Account ${index + 1} of $total" else "Account",
                    style = MaterialTheme.typography.titleSmall,
                    color = p.textPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (item.category.isNotBlank()) {
                        ToneChip(text = item.category, tone = ChipTone.Neutral)
                    }
                    if (item.password.isNotBlank()) {
                        ToneChip(text = strengthLabel(score), tone = strengthTone(score))
                    }
                }
            }
            if (item.isFavorite) {
                ToneChip(text = "Favourite", icon = Icons.Rounded.Star, tone = ChipTone.Accent)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (item.username.isNotBlank()) {
                SoftCopyField(Icons.Rounded.Person, "Username", item.username, onCopy = { onCopy(item.username, "Username") })
            }
            if (item.email.isNotBlank()) {
                SoftCopyField(Icons.Rounded.AlternateEmail, "Email", item.email, onCopy = { onCopy(item.email, "Email") })
            }
            if (item.password.isNotBlank()) {
                SoftCopyField(
                    Icons.Rounded.Key,
                    "Password",
                    item.password,
                    onCopy = { onCopy(item.password, "Password") },
                    secret = true,
                )
            }
            if (item.url.isNotBlank()) {
                SoftCopyField(Icons.Rounded.Link, "Website", item.url, onCopy = { onCopy(item.url, "URL") })
            }
        }

        if (!item.notes.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            val shape = RoundedCornerShape(18.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(p.tile)
                    .border(1.dp, p.cardBorder, shape)
                    .padding(14.dp),
            ) {
                Text(text = "Notes", style = MaterialTheme.typography.labelMedium, color = p.textSecondary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = item.notes, style = MaterialTheme.typography.bodyMedium, color = p.textPrimary)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PrimaryPillButton(
                text = "Delete",
                icon = Icons.Rounded.DeleteOutline,
                onClick = onDelete,
                containerColor = p.negativeSoft,
                contentColor = p.negative,
                height = 48.dp,
                modifier = Modifier.weight(1f),
            )
            PrimaryPillButton(
                text = "Edit",
                icon = Icons.Rounded.Edit,
                onClick = onEdit,
                height = 48.dp,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

private fun copyToClipboard(context: Context, text: String, label: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}
