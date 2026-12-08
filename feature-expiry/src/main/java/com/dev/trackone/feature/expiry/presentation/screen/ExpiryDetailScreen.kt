package com.dev.trackone.feature.expiry.presentation.screen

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Update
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dev.trackone.core.common.util.CurrencyUtils
import com.dev.trackone.core.common.util.DateUtils
import com.dev.trackone.core.ui.component.TrackOneDeleteDialog
import com.dev.trackone.core.ui.soft.AutoSizeText
import com.dev.trackone.core.ui.soft.ComparisonBar
import com.dev.trackone.core.ui.soft.LetterAvatar
import com.dev.trackone.core.ui.soft.PrimaryPillButton
import com.dev.trackone.core.ui.soft.SoftCard
import com.dev.trackone.core.ui.soft.SoftCopyField
import com.dev.trackone.core.ui.soft.SoftDashedDivider
import com.dev.trackone.core.ui.soft.SoftDetailRow
import com.dev.trackone.core.ui.soft.SoftTheme
import com.dev.trackone.core.ui.soft.SoftTopBar
import com.dev.trackone.core.ui.soft.ToneChip
import com.dev.trackone.feature.expiry.domain.model.ExpiryItem
import kotlin.math.roundToInt

/**
 * Detail screen for a single expiry item (self-contained: own back button).
 * Edit and Delete sit in a bar that clears the system navigation bar, so no
 * gesture or button mode can cover them.
 */
@Composable
fun ExpiryDetailScreen(
    item: ExpiryItem,
    onBack: () -> Unit,
    onEdit: (ExpiryItem) -> Unit,
    onDelete: (ExpiryItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = SoftTheme.palette
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    val now = System.currentTimeMillis()
    val state = item.state(now)
    val days = DateUtils.daysUntil(item.expiryDate)
    val used = item.termUsed(now)
    val hasCredentials = !item.username.isNullOrBlank() || !item.email.isNullOrBlank() || !item.password.isNullOrBlank()

    Column(modifier = modifier.fillMaxSize()) {
        SoftTopBar(
            title = "Details",
            subtitle = item.provider.ifBlank { null },
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ── Hero ────────────────────────────────────────────────────────
            SoftCard(
                modifier = Modifier.fillMaxWidth(),
                brush = Brush.verticalGradient(listOf(state.wash(), p.card)),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 26.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    LetterAvatar(
                        name = item.provider.ifBlank { item.name },
                        size = 72.dp,
                        shape = RoundedCornerShape(24.dp),
                        // A plain tile reads cleaner on the tinted hero.
                        background = p.tile,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = item.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = p.textPrimary,
                        textAlign = TextAlign.Center,
                    )
                    if (item.label.isNotBlank() && item.label != item.name) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.textSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    AutoSizeText(
                        text = when {
                            state == ExpiryState.EXPIRED -> "Expired"
                            days == 0L -> "Today"
                            days == 1L -> "1 day"
                            else -> "$days days"
                        },
                        style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (state == ExpiryState.EXPIRED || state == ExpiryState.URGENT) {
                            p.negative
                        } else {
                            p.textPrimary
                        },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ToneChip(
                        text = if (state == ExpiryState.EXPIRED) {
                            "Expired on ${DateUtils.formatDate(item.expiryDate, "EEE, dd MMM yyyy")}"
                        } else {
                            "Expires ${DateUtils.formatDate(item.expiryDate, "EEE, dd MMM yyyy")}"
                        },
                        tone = state.tone(),
                        filled = true,
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    val innerShape = RoundedCornerShape(22.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(innerShape)
                            .background(p.tile)
                            .border(1.dp, p.cardBorder, innerShape)
                            .padding(16.dp),
                    ) {
                        ComparisonBar(
                            label = "Term used",
                            value = "${(used * 100).roundToInt()}%",
                            fraction = used,
                            color = when (state) {
                                ExpiryState.ACTIVE -> p.mint
                                ExpiryState.SOON -> p.peach
                                else -> p.negative.copy(alpha = 0.7f)
                            },
                        )
                    }
                }
            }

            // ── Overview ────────────────────────────────────────────────────
            SoftCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("Overview")
                // Optional rows first, each followed by a divider; the two
                // dates are always present and close the card.
                if (item.provider.isNotBlank()) {
                    SoftDetailRow(Icons.Rounded.Storefront, p.forest, "Provider", item.provider)
                    RowDivider()
                }
                if (item.label.isNotBlank()) {
                    SoftDetailRow(Icons.AutoMirrored.Rounded.Label, p.forest, "Label", item.label)
                    RowDivider()
                }
                item.amount?.let { amount ->
                    SoftDetailRow(Icons.Rounded.Payments, p.forest, "Amount", CurrencyUtils.formatAmount(amount))
                    RowDivider()
                }
                SoftDetailRow(
                    Icons.Rounded.EventAvailable,
                    p.forest,
                    "Purchased on",
                    DateUtils.formatDate(item.purchasedDate, "dd MMM yyyy"),
                )
                RowDivider()
                SoftDetailRow(
                    Icons.Rounded.EventBusy,
                    state.color(),
                    "Expires on",
                    DateUtils.formatDate(item.expiryDate, "dd MMM yyyy"),
                    valueColor = state.color(),
                )
            }

            // ── Notes ───────────────────────────────────────────────────────
            if (!item.notes.isNullOrBlank()) {
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    CardTitle("Notes")
                    Text(
                        text = item.notes,
                        style = MaterialTheme.typography.bodyLarge,
                        color = p.textPrimary,
                    )
                }
            }

            // ── Sign-in details, only if present ────────────────────────────
            if (hasCredentials) {
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    CardTitle("Sign-in details")
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item.username?.takeIf { it.isNotBlank() }?.let {
                            SoftCopyField(Icons.Rounded.Person, "Username", it, onCopy = { copyToClipboard(context, it, "Username") })
                        }
                        item.email?.takeIf { it.isNotBlank() }?.let {
                            SoftCopyField(Icons.Rounded.AlternateEmail, "Email", it, onCopy = { copyToClipboard(context, it, "Email") })
                        }
                        item.password?.takeIf { it.isNotBlank() }?.let {
                            SoftCopyField(
                                Icons.Rounded.Lock,
                                "Password",
                                it,
                                onCopy = { copyToClipboard(context, it, "Password") },
                                secret = true,
                            )
                        }
                    }
                }
            }

            // ── History ─────────────────────────────────────────────────────
            SoftCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("History")
                SoftDetailRow(Icons.Rounded.History, p.textSecondary, "Added", DateUtils.formatDate(item.createdAt, "dd MMM yyyy"))
                RowDivider()
                SoftDetailRow(Icons.Rounded.Update, p.textSecondary, "Last updated", DateUtils.formatDate(item.updatedAt, "dd MMM yyyy"))
            }

            Spacer(modifier = Modifier.height(4.dp))
        }

        // ── Actions ─────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PrimaryPillButton(
                text = "Delete",
                icon = Icons.Rounded.DeleteOutline,
                onClick = { showDeleteDialog = true },
                containerColor = p.negativeSoft,
                contentColor = p.negative,
                modifier = Modifier.weight(1f),
            )
            PrimaryPillButton(
                text = "Edit",
                icon = Icons.Rounded.Edit,
                onClick = { onEdit(item) },
                modifier = Modifier.weight(1.4f),
            )
        }
    }

    if (showDeleteDialog) {
        TrackOneDeleteDialog(
            itemName = item.displayName,
            onConfirm = { onDelete(item); showDeleteDialog = false },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

@Composable
private fun RowDivider() {
    SoftDashedDivider(modifier = Modifier.padding(vertical = 14.dp))
}

@Composable
private fun CardTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = SoftTheme.palette.textPrimary,
        modifier = Modifier.padding(bottom = 16.dp),
    )
}

private fun copyToClipboard(context: Context, text: String, label: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}
