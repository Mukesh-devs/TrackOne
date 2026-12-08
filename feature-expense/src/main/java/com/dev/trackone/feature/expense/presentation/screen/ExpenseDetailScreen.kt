package com.dev.trackone.feature.expense.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dev.trackone.core.common.util.DateUtils
import com.dev.trackone.core.ui.component.TrackOneDeleteDialog
import com.dev.trackone.feature.expense.domain.model.ExpenseItem
import com.dev.trackone.core.ui.soft.AutoSizeText
import com.dev.trackone.core.ui.soft.ChipTone
import com.dev.trackone.core.ui.soft.SoftCard
import com.dev.trackone.core.ui.soft.SoftTopBar
import com.dev.trackone.core.ui.soft.IconTile
import com.dev.trackone.core.ui.soft.SoftDashedDivider
import com.dev.trackone.core.ui.soft.SoftDetailRow
import com.dev.trackone.core.ui.soft.PrimaryPillButton
import com.dev.trackone.core.ui.soft.ToneChip
import com.dev.trackone.core.ui.soft.signedMoney
import com.dev.trackone.core.ui.soft.SoftTheme

@Composable
fun ExpenseDetailScreen(
    item: ExpenseItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = SoftTheme.palette
    var showDeleteDialog by remember { mutableStateOf(false) }
    val accent = categoryColor(item.category)
    val isIncome = item.isIncome

    Column(modifier = modifier.fillMaxSize()) {
        SoftTopBar(
            title = "Transaction",
            subtitle = if (isIncome) "Income" else "Expense",
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Hero
            SoftCard(
                modifier = Modifier.fillMaxWidth(),
                brush = Brush.verticalGradient(
                    listOf(if (isIncome) p.mintSoft else p.peachSoft, p.card),
                ),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 20.dp,
                    vertical = 28.dp,
                ),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    IconTile(
                        icon = categoryIcon(item.category),
                        tint = accent,
                        background = p.tile,
                        size = 72.dp,
                        iconSize = 34.dp,
                        shape = RoundedCornerShape(24.dp),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (isIncome) "Received from" else "Paid to",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = p.textPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    AutoSizeText(
                        text = signedMoney(item.amount, isIncome),
                        style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isIncome) p.positive else p.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ToneChip(
                        text = if (isIncome) "Money in" else "Money out",
                        icon = if (isIncome) Icons.Rounded.SouthWest else Icons.Rounded.NorthEast,
                        tone = if (isIncome) ChipTone.Positive else ChipTone.Accent,
                        filled = true,
                    )
                }
            }

            // Details
            SoftCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Details",
                    style = MaterialTheme.typography.titleMedium,
                    color = p.textPrimary,
                )
                Spacer(modifier = Modifier.height(16.dp))
                SoftDetailRow(
                    icon = Icons.Rounded.CalendarMonth,
                    tint = p.forest,
                    label = "Date & time",
                    value = DateUtils.formatDate(item.date, "dd MMM yyyy, h:mm a"),
                )
                SoftDashedDivider(modifier = Modifier.padding(vertical = 14.dp))
                SoftDetailRow(
                    icon = categoryIcon(item.category),
                    tint = accent,
                    label = "Category",
                    value = item.category.displayName,
                )
                SoftDashedDivider(modifier = Modifier.padding(vertical = 14.dp))
                SoftDetailRow(
                    icon = paymentModeIcon(item.paymentMode),
                    tint = paymentModeColor(item.paymentMode),
                    label = "Payment mode",
                    value = item.paymentMode.displayName,
                )
                if (!item.notes.isNullOrBlank()) {
                    SoftDashedDivider(modifier = Modifier.padding(vertical = 14.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        IconTile(
                            icon = Icons.AutoMirrored.Rounded.Notes,
                            tint = p.textSecondary,
                            background = p.track,
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Notes", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(item.notes, style = MaterialTheme.typography.bodyLarge, color = p.textPrimary)
                        }
                    }
                }
            }
        }

        // Actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                onClick = { showDeleteDialog = true },
                shape = CircleShape,
                color = p.negativeSoft,
                contentColor = p.negative,
                border = BorderStroke(1.dp, p.negative.copy(alpha = 0.25f)),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
            ) {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Delete", style = MaterialTheme.typography.titleMedium, color = p.negative)
                }
            }
            PrimaryPillButton(
                text = "Edit",
                icon = Icons.Rounded.Edit,
                onClick = onEdit,
                modifier = Modifier.weight(1.4f),
            )
        }
    }

    if (showDeleteDialog) {
        TrackOneDeleteDialog(
            itemName = item.title,
            onConfirm = {
                showDeleteDialog = false
                onDelete()
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
}
