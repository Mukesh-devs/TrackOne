package com.dev.trackone.feature.expiry.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dev.trackone.core.common.util.DateUtils
import com.dev.trackone.core.ui.component.TrackOneDeleteDialog
import com.dev.trackone.core.ui.soft.CircleIconButton
import com.dev.trackone.core.ui.soft.LetterAvatar
import com.dev.trackone.core.ui.soft.SoftCard
import com.dev.trackone.core.ui.soft.SoftEmptyState
import com.dev.trackone.core.ui.soft.SoftTheme
import com.dev.trackone.core.ui.soft.SoftTopBar
import com.dev.trackone.feature.expiry.domain.model.ExpiryItem

/**
 * Expired / Trash tab — lists the items the user swiped to trash on Home.
 * Each item can be restored back to Home or permanently deleted.
 */
@Composable
fun ExpiryExpiredScreen(
    items: List<ExpiryItem>,
    onRestore: (ExpiryItem) -> Unit,
    onDeleteForever: (ExpiryItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = SoftTheme.palette
    var toDelete by remember { mutableStateOf<ExpiryItem?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        SoftTopBar(
            title = "Expired",
            subtitle = if (items.isEmpty()) {
                "Items you moved to trash"
            } else {
                "${items.size} ${if (items.size == 1) "item" else "items"} in trash"
            },
        )

        if (items.isEmpty()) {
            SoftCard(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .fillMaxWidth(),
            ) {
                SoftEmptyState(
                    icon = Icons.Rounded.EventBusy,
                    title = "Trash is empty",
                    subtitle = "Swipe an expired item left on Home to move it here.",
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 130.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text(
                        text = "Restore an item to bring it back to Home, or delete it for good.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                    )
                }
                items(items = items, key = { it.id }) { item ->
                    TrashRow(
                        item = item,
                        onRestore = { onRestore(item) },
                        onDelete = { toDelete = item },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }

    toDelete?.let { item ->
        TrackOneDeleteDialog(
            itemName = item.displayName,
            onConfirm = {
                onDeleteForever(item)
                toDelete = null
            },
            onDismiss = { toDelete = null },
        )
    }
}

@Composable
private fun TrashRow(
    item: ExpiryItem,
    onRestore: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = SoftTheme.palette
    SoftCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = p.tile,
        contentPadding = PaddingValues(start = 12.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LetterAvatar(name = item.provider.ifBlank { item.name }, tint = p.negative)

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = p.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Expired ${DateUtils.formatDate(item.expiryDate, "dd MMM yyyy")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            CircleIconButton(
                icon = Icons.Rounded.RestoreFromTrash,
                contentDescription = "Restore ${item.displayName}",
                onClick = onRestore,
                size = 42.dp,
                iconSize = 20.dp,
                containerColor = p.mintSoft,
                contentColor = p.forest,
                elevated = false,
            )
            Spacer(modifier = Modifier.width(8.dp))
            CircleIconButton(
                icon = Icons.Rounded.DeleteForever,
                contentDescription = "Delete ${item.displayName} forever",
                onClick = onDelete,
                size = 42.dp,
                iconSize = 20.dp,
                containerColor = p.negativeSoft,
                contentColor = p.negative,
                elevated = false,
            )
        }
    }
}
