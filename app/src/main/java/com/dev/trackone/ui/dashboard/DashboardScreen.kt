package com.dev.trackone.ui.dashboard

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dev.trackone.core.common.util.DateUtils
import com.dev.trackone.core.ui.soft.AutoSizeText
import com.dev.trackone.core.ui.soft.ChipTone
import com.dev.trackone.core.ui.soft.CircleIconButton
import com.dev.trackone.core.ui.soft.IconTile
import com.dev.trackone.core.ui.soft.LetterAvatar
import com.dev.trackone.core.ui.soft.SoftBackdrop
import com.dev.trackone.core.ui.soft.SoftCard
import com.dev.trackone.core.ui.soft.SoftTheme
import com.dev.trackone.core.ui.soft.ToneChip
import com.dev.trackone.core.ui.soft.formatMoney
import java.util.Calendar

private val Gutter = Modifier.padding(horizontal = 20.dp)

/** Lavender accent for the Credential Manager, matching its avatar palette. */
private val CredentialAccent = Color(0xFF9D86CC)

/**
 * One entry in the Apps section: the module plus the one number worth knowing
 * about it today. Built once and rendered by whichever layout is selected, so
 * list and grid can never drift apart.
 */
@Immutable
private data class AppEntry(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val metricValue: String,
    val metricLabel: String,
    val accent: Color,
    val accentSoft: Color,
    /** Something needs attention today — gets the peach wash. */
    val highlighted: Boolean,
    val onClick: () -> Unit,
)

/**
 * Dashboard — the app's home hub.
 *
 * Every module is one card (or tile) carrying its own today's-metric, rather
 * than a separate overview strip repeating the same three destinations.
 */
@Composable
fun DashboardScreen(
    expiringTodayCount: Int,
    todayExpenseTotal: Double,
    credentialCount: Int,
    onMenuClick: () -> Unit,
    onExpiryClick: () -> Unit,
    onExpenseClick: () -> Unit,
    onCredentialClick: () -> Unit,
    isGridView: Boolean,
    onToggleViewMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onProfileClick: () -> Unit = {},
    // Preserves the previous hardcoded greeting; hoisted to a parameter so it
    // can be driven from preferences later without touching this screen.
    userName: String = "Mukesh",
) {
    val p = SoftTheme.palette
    val warm = MaterialTheme.colorScheme.tertiary
    val apps = remember(expiringTodayCount, todayExpenseTotal, credentialCount, p, warm) {
        listOf(
            AppEntry(
                icon = Icons.Rounded.HourglassTop,
                title = "Expiry Tracker",
                subtitle = "Track items before they expire",
                metricValue = "$expiringTodayCount",
                metricLabel = "expiring today",
                accent = warm,
                accentSoft = p.peachSoft,
                highlighted = expiringTodayCount > 0,
                onClick = onExpiryClick,
            ),
            AppEntry(
                icon = Icons.Rounded.AccountBalanceWallet,
                title = "Expense Tracker",
                subtitle = "Manage spending and stay on budget",
                metricValue = formatMoney(todayExpenseTotal),
                metricLabel = "spent today",
                accent = p.forest,
                accentSoft = p.mintSoft,
                highlighted = false,
                onClick = onExpenseClick,
            ),
            AppEntry(
                icon = Icons.Rounded.VpnKey,
                title = "Credential Manager",
                subtitle = "Securely store and manage accounts",
                metricValue = "$credentialCount",
                metricLabel = "saved accounts",
                accent = CredentialAccent,
                accentSoft = CredentialAccent.copy(alpha = if (p.isDark) 0.22f else 0.16f),
                highlighted = false,
                onClick = onCredentialClick,
            ),
        )
    }

    SoftBackdrop(modifier = modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                bottom = 32.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item { TopBar(userName = userName, onMenuClick = onMenuClick, onProfileClick = onProfileClick) }

            item { GreetingSection(userName = userName) }

            item {
                AppsSectionHeader(
                    isGridView = isGridView,
                    onToggleViewMode = onToggleViewMode,
                )
            }

            if (isGridView) {
                // Only three modules, so the grid is laid out by hand: a
                // LazyVerticalGrid nested in a LazyColumn has no bounded height
                // to measure against.
                items(apps.chunked(GRID_COLUMNS)) { rowApps ->
                    Row(
                        modifier = Gutter
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowApps.forEach { app ->
                            AppTile(
                                app = app,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                            )
                        }
                        // Keeps a short final row's tiles the same width as a full one.
                        repeat(GRID_COLUMNS - rowApps.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(apps) { app ->
                    AppCard(app = app, modifier = Gutter)
                }
            }
        }
    }
}

private const val GRID_COLUMNS = 2

// ─── Top bar ────────────────────────────────────────────────────────────────────

@Composable
private fun TopBar(userName: String, onMenuClick: () -> Unit, onProfileClick: () -> Unit) {
    val p = SoftTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircleIconButton(
            icon = Icons.Rounded.Menu,
            contentDescription = "Open menu",
            onClick = onMenuClick,
        )
        Spacer(modifier = Modifier.weight(1f))
        LetterAvatar(
            name = userName,
            size = 46.dp,
            shape = CircleShape,
            tint = p.onForest,
            background = p.forest,
            modifier = Modifier
                .clip(CircleShape)
                .clickable(
                    onClickLabel = "Open settings",
                    role = Role.Button,
                    onClick = onProfileClick,
                ),
        )
    }
}

// ─── Greeting ───────────────────────────────────────────────────────────────────

@Composable
private fun GreetingSection(userName: String) {
    val p = SoftTheme.palette
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 0..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
    }
    val today = remember { DateUtils.formatDate(System.currentTimeMillis(), "EEEE, dd MMMM") }

    Column(modifier = Gutter.padding(top = 4.dp)) {
        Text(
            text = greeting,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = p.textSecondary,
        )
        Text(
            text = userName,
            style = MaterialTheme.typography.displaySmall,
            color = p.textPrimary,
        )
        Spacer(modifier = Modifier.height(10.dp))
        ToneChip(text = today, icon = Icons.Rounded.CalendarToday, tone = ChipTone.Positive)
    }
}

@Composable
private fun AppsSectionHeader(isGridView: Boolean, onToggleViewMode: (Boolean) -> Unit) {
    val p = SoftTheme.palette
    Row(
        modifier = Gutter
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Your apps",
            style = MaterialTheme.typography.titleLarge,
            color = p.textPrimary,
            modifier = Modifier.weight(1f),
        )
        CircleIconButton(
            // Shows the layout you'd switch *to*, which is how every gallery
            // app's toggle reads.
            icon = if (isGridView) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
            contentDescription = if (isGridView) "Switch to list view" else "Switch to grid view",
            onClick = { onToggleViewMode(!isGridView) },
            size = 42.dp,
            iconSize = 20.dp,
            elevated = false,
        )
    }
}

// ─── App card (shared chrome) ───────────────────────────────────────────────────

/**
 * The press-to-shrink card both layouts sit in, so a tile and a row feel
 * identical under the finger.
 */
@Composable
private fun AppSurface(
    app: AppEntry,
    pressedScale: Float,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = SoftTheme.palette
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "app_scale",
    )

    SoftCard(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClickLabel = "Open ${app.title}",
                onClick = app.onClick,
            ),
        brush = if (app.highlighted) Brush.linearGradient(listOf(p.peachSoft, p.card)) else null,
        content = content,
    )
}

// ─── List layout ────────────────────────────────────────────────────────────────

/** Icon, name and a jump arrow on top; today's number large underneath. */
@Composable
private fun AppCard(app: AppEntry, modifier: Modifier = Modifier) {
    val p = SoftTheme.palette
    AppSurface(app = app, pressedScale = 0.98f, modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(icon = app.icon, tint = app.accent, background = app.accentSoft, size = 48.dp, iconSize = 24.dp)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = p.textPrimary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = app.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            IconTile(
                icon = Icons.Rounded.NorthEast,
                tint = p.textPrimary,
                background = p.tile,
                size = 40.dp,
                iconSize = 18.dp,
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            AutoSizeText(
                text = app.metricValue,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = p.textPrimary,
                modifier = Modifier.weight(1f, fill = false),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = app.metricLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = p.textSecondary,
                maxLines = 1,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
    }
}

// ─── Grid layout ────────────────────────────────────────────────────────────────

/**
 * The same entry as a tile. No subtitle — at half the width it would wrap to
 * three lines and bury the number, which is the point of the tile.
 */
@Composable
private fun AppTile(app: AppEntry, modifier: Modifier = Modifier) {
    val p = SoftTheme.palette
    AppSurface(app = app, pressedScale = 0.96f, modifier = modifier) {
        IconTile(icon = app.icon, tint = app.accent, background = app.accentSoft, size = 44.dp, iconSize = 22.dp)

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = app.title,
            style = MaterialTheme.typography.titleSmall,
            color = p.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(14.dp))

        AutoSizeText(
            text = app.metricValue,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = p.textPrimary,
        )
        Text(
            text = app.metricLabel,
            style = MaterialTheme.typography.bodySmall,
            color = p.textSecondary,
            maxLines = 1,
        )
    }
}
