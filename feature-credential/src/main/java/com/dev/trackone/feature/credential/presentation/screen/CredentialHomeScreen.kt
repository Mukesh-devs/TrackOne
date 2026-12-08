package com.dev.trackone.feature.credential.presentation.screen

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dev.trackone.core.ui.soft.ChipTone
import com.dev.trackone.core.ui.soft.IconTile
import com.dev.trackone.core.ui.soft.LetterAvatar
import com.dev.trackone.core.ui.soft.MiniStatTile
import com.dev.trackone.core.ui.soft.PillTabs
import com.dev.trackone.core.ui.soft.SectionHeader
import com.dev.trackone.core.ui.soft.SoftCard
import com.dev.trackone.core.ui.soft.SoftEmptyState
import com.dev.trackone.core.ui.soft.SoftSearchField
import com.dev.trackone.core.ui.soft.SoftTheme
import com.dev.trackone.core.ui.soft.SoftTopBar
import com.dev.trackone.core.ui.soft.ToneChip
import com.dev.trackone.feature.credential.domain.model.CredentialItem
import com.dev.trackone.feature.credential.presentation.CredentialUiState

private val Gutter = Modifier.padding(horizontal = 20.dp)

/**
 * Credential home — self-contained (own header), matching the Expiry and
 * Expense modules: header, persistent search, category pills, a quick health
 * check, and a list of services grouped by title.
 */
@Composable
fun CredentialHomeScreen(
    uiState: CredentialUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategoryFilterChange: (String?) -> Unit,
    onGroupClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = SoftTheme.palette
    val focusManager = LocalFocusManager.current

    // Group accounts by service name; a service may hold several logins.
    val groups = remember(uiState.items) {
        uiState.items
            .groupBy { it.title }
            .toSortedMap(String.CASE_INSENSITIVE_ORDER)
            .map { (title, items) -> title to items }
    }
    val weakCount = remember(uiState.items) {
        uiState.items.count { it.password.isNotBlank() && isWeakPassword(it.password) }
    }
    val filtering = uiState.searchQuery.isNotBlank() || uiState.selectedCategory != null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 130.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SoftTopBar(
                title = "Credential Manager",
                subtitle = "${uiState.items.size} saved ${if (uiState.items.size == 1) "account" else "accounts"}",
                leading = {
                    IconTile(
                        icon = Icons.Rounded.VpnKey,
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
                placeholder = "Search accounts…",
                onSearchDone = { focusManager.clearFocus() },
                modifier = Gutter,
            )
        }

        if (uiState.categories.isNotEmpty()) {
            item {
                PillTabs(
                    options = listOf<String?>(null) + uiState.categories,
                    selected = uiState.selectedCategory,
                    label = { it ?: "All" },
                    // Tapping the active category again clears the filter.
                    onSelect = { category ->
                        onCategoryFilterChange(if (category == uiState.selectedCategory) null else category)
                    },
                    fillWidth = false,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                )
            }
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

            groups.isEmpty() -> item {
                SoftCard(modifier = Gutter.fillMaxWidth()) {
                    if (filtering) {
                        SoftEmptyState(
                            icon = Icons.Rounded.SearchOff,
                            title = "No matches",
                            subtitle = "Nothing matches the current search or filter.",
                        )
                    } else {
                        SoftEmptyState(
                            icon = Icons.Rounded.VpnKey,
                            title = "No credentials saved",
                            subtitle = "Tap + to securely store your first account.",
                        )
                    }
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
                            icon = Icons.Rounded.Key,
                            value = uiState.items.size.toString(),
                            label = "Accounts",
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                        MiniStatTile(
                            icon = Icons.Rounded.Star,
                            value = uiState.favoriteItems.size.toString(),
                            label = "Favourites",
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                        MiniStatTile(
                            icon = Icons.Rounded.Lock,
                            value = weakCount.toString(),
                            label = "Weak",
                            highlighted = weakCount > 0,
                            valueColor = if (weakCount > 0) p.negative else p.textPrimary,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                }

                item {
                    SectionHeader(
                        title = if (filtering) "Results" else "All accounts",
                        modifier = Gutter.padding(top = 4.dp),
                    )
                }

                items(items = groups, key = { it.first }) { (title, items) ->
                    CredentialGroupRow(
                        title = title,
                        items = items,
                        onClick = {
                            focusManager.clearFocus()
                            onGroupClick(title)
                        },
                        modifier = Gutter.animateItem(),
                    )
                }
            }
        }
    }
}

// ── Group row ─────────────────────────────────────────────────────────────────

@Composable
private fun CredentialGroupRow(
    title: String,
    items: List<CredentialItem>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = SoftTheme.palette
    val first = items.first()
    val hasFavorite = items.any { it.isFavorite }
    val subtitle = when {
        items.size > 1 -> "${items.size} accounts"
        first.email.isNotBlank() -> first.email
        first.username.isNotBlank() -> first.username
        first.category.isNotBlank() -> first.category
        else -> "1 account"
    }

    SoftCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = p.tile,
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LetterAvatar(name = title)

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = p.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (hasFavorite) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Favourite",
                            tint = p.peach,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (first.category.isNotBlank() && items.size == 1) {
                Spacer(modifier = Modifier.width(8.dp))
                ToneChip(text = first.category, tone = ChipTone.Neutral)
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconTile(
                icon = Icons.Rounded.ChevronRight,
                tint = p.textSecondary,
                background = p.track,
                size = 32.dp,
                iconSize = 20.dp,
            )
        }
    }
}
