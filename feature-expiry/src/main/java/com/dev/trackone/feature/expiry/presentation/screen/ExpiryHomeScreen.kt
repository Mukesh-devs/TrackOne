package com.dev.trackone.feature.expiry.presentation.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dev.trackone.core.common.util.DateUtils
import com.dev.trackone.core.ui.soft.AutoSizeText
import com.dev.trackone.core.ui.soft.CircleIconButton
import com.dev.trackone.core.ui.soft.ComparisonBar
import com.dev.trackone.core.ui.soft.IconTile
import com.dev.trackone.core.ui.soft.LetterAvatar
import com.dev.trackone.core.ui.soft.MiniStatTile
import com.dev.trackone.core.ui.soft.SegmentedTabs
import com.dev.trackone.core.ui.soft.SoftCard
import com.dev.trackone.core.ui.soft.SoftEmptyState
import com.dev.trackone.core.ui.soft.SoftSearchField
import com.dev.trackone.core.ui.soft.SoftTheme
import com.dev.trackone.core.ui.soft.SoftTopBar
import com.dev.trackone.core.ui.soft.ToneChip
import com.dev.trackone.feature.expiry.domain.model.ExpiryItem
import com.dev.trackone.feature.expiry.presentation.ExpiryUiState
import kotlin.math.roundToInt

private val Gutter = Modifier.padding(horizontal = 20.dp)

/** Which slice of the list the tabs show. */
private enum class ExpiryFilter(val label: String) {
    ALL("All"),
    SOON("Soon"),
    EXPIRED("Expired"),
}

/**
 * Expiry home — a self-contained screen (own header, no shared app chrome):
 * search, a count of where things stand, the next item to run out, and every
 * item sorted soonest-first. Tap an item for its detail; swipe an expired item
 * left to trash it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpiryHomeScreen(
    uiState: ExpiryUiState,
    onItemClick: (ExpiryItem) -> Unit,
    onTrashItem: (ExpiryItem) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = SoftTheme.palette
    val now = System.currentTimeMillis()
    val query = uiState.searchQuery.trim()
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    var filter by rememberSaveable { mutableStateOf(ExpiryFilter.ALL) }

    // Trashed items are hidden from Home (they live in the Expired tab). The
    // sort puts whatever runs out first at the top and anything already expired
    // at the bottom.
    val tracked = remember(uiState.allItems, uiState.trashedIds) {
        uiState.allItems
            .filterNot { it.id in uiState.trashedIds }
            .sortedWith(compareBy({ it.expiryDate < now }, { it.expiryDate }))
    }
    val visible = remember(tracked, query, filter) {
        tracked
            .filter { query.isBlank() || it.matchesQuery(query) }
            .filter {
                when (filter) {
                    ExpiryFilter.ALL -> true
                    ExpiryFilter.SOON -> it.state(now) == ExpiryState.SOON || it.state(now) == ExpiryState.URGENT
                    ExpiryFilter.EXPIRED -> it.state(now) == ExpiryState.EXPIRED
                }
            }
    }
    val expiredCount = tracked.count { it.state(now) == ExpiryState.EXPIRED }
    val soonCount = tracked.count { it.state(now) == ExpiryState.SOON || it.state(now) == ExpiryState.URGENT }
    val nextUp = tracked.firstOrNull { it.expiryDate >= now }

    // Scrolling means the user has moved on from the search field. Without this
    // the caret keeps blinking and the keyboard stays up over the results until
    // they leave the screen entirely.
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) focusManager.clearFocus()
    }

    // Opening a detail is one of the "moved on" moments too — otherwise the
    // caret is still live on the way back.
    val open: (ExpiryItem) -> Unit = {
        focusManager.clearFocus()
        onItemClick(it)
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 130.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SoftTopBar(
                title = "Expiry Tracker",
                subtitle = "Stay ahead of renewals",
                leading = {
                    IconTile(
                        icon = Icons.Rounded.HourglassTop,
                        tint = p.onForest,
                        background = p.forest,
                        size = 46.dp,
                        iconSize = 22.dp,
                    )
                },
            )
        }

        item {
            SoftSearchField(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = "Search items…",
                onSearchDone = { focusManager.clearFocus() },
                modifier = Gutter,
            )
        }

        when {
            uiState.isLoading -> item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = p.forest)
                }
            }

            tracked.isEmpty() -> item {
                SoftCard(modifier = Gutter.fillMaxWidth()) {
                    SoftEmptyState(
                        icon = Icons.Rounded.Inbox,
                        title = if (uiState.allItems.isEmpty()) "No expiry items yet" else "Nothing on Home",
                        subtitle = if (uiState.allItems.isEmpty()) {
                            "Tap + to track your first subscription, membership, or bill."
                        } else {
                            "Everything you're tracking is in the Expired tab."
                        },
                    )
                }
            }

            else -> {
                item {
                    Row(
                        modifier = Gutter
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MiniStatTile(
                            icon = Icons.Rounded.EventAvailable,
                            value = (tracked.size - expiredCount).toString(),
                            label = "Active",
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                        MiniStatTile(
                            icon = Icons.Rounded.Schedule,
                            value = soonCount.toString(),
                            label = "Due soon",
                            highlighted = true,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                        MiniStatTile(
                            icon = Icons.Rounded.EventBusy,
                            value = expiredCount.toString(),
                            label = "Expired",
                            valueColor = if (expiredCount > 0) p.negative else p.textPrimary,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                }

                if (nextUp != null && query.isBlank() && filter == ExpiryFilter.ALL) {
                    item {
                        NextUpCard(item = nextUp, now = now, onOpen = { open(nextUp) }, modifier = Gutter)
                    }
                }

                item {
                    SegmentedTabs(
                        options = ExpiryFilter.entries,
                        selected = filter,
                        label = { it.label },
                        onSelect = { filter = it },
                        thumbColor = p.forest,
                        selectedTextColor = p.onForest,
                        modifier = Gutter,
                    )
                }

                if (visible.isEmpty()) {
                    item {
                        SoftCard(modifier = Gutter.fillMaxWidth()) {
                            SoftEmptyState(
                                icon = Icons.Rounded.SearchOff,
                                title = "Nothing here",
                                subtitle = when {
                                    query.isNotBlank() -> "No items match \"$query\"."
                                    filter == ExpiryFilter.SOON -> "Nothing runs out in the next $SOON_DAYS days."
                                    else -> "No expired items on Home."
                                },
                            )
                        }
                    }
                } else {
                    items(items = visible, key = { it.id }) { item ->
                        Box(modifier = Gutter.animateItem()) {
                            if (item.expiryDate < now) {
                                SwipeToTrash(onDelete = { onTrashItem(item) }) {
                                    ExpiryRow(item = item, now = now, onClick = { open(item) })
                                }
                            } else {
                                ExpiryRow(item = item, now = now, onClick = { open(item) })
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Next up ───────────────────────────────────────────────────────────────────

@Composable
private fun NextUpCard(item: ExpiryItem, now: Long, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val p = SoftTheme.palette
    val state = item.state(now)
    val days = DateUtils.daysUntil(item.expiryDate)
    val used = item.termUsed(now)

    SoftCard(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(
                icon = Icons.Rounded.Event,
                tint = p.textPrimary,
                background = p.tile,
                size = 46.dp,
                iconSize = 22.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Next to expire", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                Text(
                    text = item.provider.ifBlank { item.name },
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            CircleIconButton(
                icon = Icons.Rounded.NorthEast,
                contentDescription = "Open ${item.displayName}",
                onClick = onOpen,
                size = 44.dp,
                iconSize = 20.dp,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            AutoSizeText(
                text = if (days == 0L) "Today" else days.toString(),
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                color = p.textPrimary,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (days != 0L) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (days == 1L) "day left" else "days left",
                    style = MaterialTheme.typography.titleMedium,
                    color = p.textSecondary,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            ToneChip(
                text = DateUtils.formatDate(item.expiryDate, "dd MMM yyyy"),
                tone = state.tone(),
                filled = true,
                modifier = Modifier.padding(bottom = 10.dp),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        val innerShape = RoundedCornerShape(22.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(innerShape)
                .background(p.tile)
                .border(1.dp, p.cardBorder, innerShape)
                .padding(16.dp),
        ) {
            Text(
                text = item.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = p.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(10.dp))
            ComparisonBar(
                label = "Term used",
                value = "${(used * 100).roundToInt()}%",
                fraction = used,
                color = if (state == ExpiryState.ACTIVE) p.mint else p.peach,
            )
        }
    }
}

// ── Item row ──────────────────────────────────────────────────────────────────

@Composable
private fun ExpiryRow(item: ExpiryItem, now: Long, onClick: () -> Unit) {
    val p = SoftTheme.palette
    val state = item.state(now)
    val used by animateFloatAsState(
        targetValue = item.termUsed(now),
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "term_used",
    )

    SoftCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = p.tile,
        contentPadding = PaddingValues(start = 12.dp, end = 14.dp, top = 12.dp, bottom = 14.dp),
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LetterAvatar(name = item.provider.ifBlank { item.name })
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
                    text = listOf(item.provider, DateUtils.formatDate(item.expiryDate, "dd MMM yyyy"))
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            ToneChip(
                text = item.daysLeftLabel(now),
                tone = state.tone(),
                icon = Icons.Rounded.Schedule,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(p.track),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(used)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(
                        when (state) {
                            ExpiryState.ACTIVE -> p.mint
                            ExpiryState.SOON -> p.peach
                            else -> p.negative.copy(alpha = 0.7f)
                        },
                    ),
            )
        }
    }
}

// ── Swipe-to-trash (expired items) ────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToTrash(onDelete: () -> Unit, content: @Composable () -> Unit) {
    val p = SoftTheme.palette
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete(); true
            } else {
                false
            }
        },
    )
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            val color by animateColorAsState(
                targetValue = when (dismissState.targetValue) {
                    SwipeToDismissBoxValue.EndToStart -> p.negativeSoft
                    else -> Color.Transparent
                },
                label = "trash_bg",
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
                    .background(color)
                    .padding(end = 24.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Move to trash",
                    tint = p.negative,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Trash",
                    style = MaterialTheme.typography.labelLarge,
                    color = p.negative,
                )
            }
        },
        content = { content() },
    )
}

private fun ExpiryItem.matchesQuery(q: String): Boolean {
    val s = q.lowercase()
    return name.lowercase().contains(s) ||
        provider.lowercase().contains(s) ||
        label.lowercase().contains(s) ||
        (email?.lowercase()?.contains(s) == true) ||
        (username?.lowercase()?.contains(s) == true)
}
