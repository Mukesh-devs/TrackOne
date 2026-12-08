package com.dev.trackone.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.SpaceDashboard
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dev.trackone.core.navigation.ModuleEntry
import com.dev.trackone.core.ui.soft.IconTile
import com.dev.trackone.core.ui.soft.SoftSectionLabel
import com.dev.trackone.core.ui.soft.SoftTheme
import com.dev.trackone.ui.dashboard.DashboardScreen
import com.dev.trackone.ui.dashboard.DashboardViewModel
import com.dev.trackone.ui.settings.SettingsScreen
import kotlinx.coroutines.launch

/**
 * Root composable for TrackOne.
 *
 * Hosts the dashboard plus one full-screen page per feature module, with the
 * navigation drawer and the Settings overlay layered above them.
 */
@Composable
fun TrackOneApp(
    viewModel: MainViewModel,
) {
    val modules = viewModel.modules

    if (modules.isEmpty()) {
        // Fallback — shouldn't happen with proper module registration
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "No modules available",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    var showDashboard by remember { mutableStateOf(true) }
    var currentModuleIndex by remember { mutableIntStateOf(0) }

    // Dashboard ViewModel
    val dashboardViewModel: DashboardViewModel = hiltViewModel()
    val expiringTodayCount by dashboardViewModel.expiringTodayCount.collectAsStateWithLifecycle()
    val todayExpenseTotal by dashboardViewModel.todayExpenseTotal.collectAsStateWithLifecycle()
    val credentialCount by dashboardViewModel.credentialCount.collectAsStateWithLifecycle()

    // Persisted, because the Dashboard leaves the composition whenever a module
    // is opened — remembered state would reset the layout on every trip home.
    val userPreferences by viewModel.userPreferences.collectAsStateWithLifecycle()
    val appsGridView = userPreferences?.isAppsGridView ?: false

    // Sync state with ViewModel
    LaunchedEffect(currentModuleIndex) {
        viewModel.setCurrentPage(currentModuleIndex)
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    var showSettingsScreen by remember { mutableStateOf(false) }

    fun openModule(titleFragment: String) {
        showDashboard = false
        currentModuleIndex = modules.indexOfFirst { it.title.contains(titleFragment, ignoreCase = true) }.coerceAtLeast(0)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(
                modules = modules,
                showDashboard = showDashboard,
                currentModuleIndex = currentModuleIndex,
                onHome = {
                    coroutineScope.launch {
                        drawerState.close()
                        showDashboard = true
                    }
                },
                onModule = { index ->
                    coroutineScope.launch {
                        drawerState.close()
                        showDashboard = false
                        currentModuleIndex = index
                    }
                },
                onSettings = {
                    coroutineScope.launch {
                        drawerState.close()
                        showSettingsScreen = true
                    }
                },
            )
        },
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
        ) { _ ->
            Box(modifier = Modifier.fillMaxSize()) {
                if (showDashboard) {
                    DashboardScreen(
                        expiringTodayCount = expiringTodayCount,
                        todayExpenseTotal = todayExpenseTotal,
                        credentialCount = credentialCount,
                        onMenuClick = { coroutineScope.launch { drawerState.open() } },
                        onExpiryClick = { openModule("Expiry") },
                        onExpenseClick = { openModule("Expense") },
                        onCredentialClick = { openModule("Credential") },
                        isGridView = appsGridView,
                        onToggleViewMode = viewModel::setAppsGridView,
                        onProfileClick = { showSettingsScreen = true },
                    )
                } else {
                    // Back press returns to dashboard
                    BackHandler(enabled = true) {
                        showDashboard = true
                    }
                    // Full-screen module — each module owns its header + bottom nav.
                    // No app-level chrome (drawer / cloud / shared top bar) here.
                    AnimatedContent(
                        targetState = currentModuleIndex,
                        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(220)) },
                        modifier = Modifier.fillMaxSize(),
                        label = "ModuleTransition",
                    ) { targetIndex ->
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background,
                        ) {
                            modules[targetIndex].Content()
                        }
                    }
                }
            }
        }
    }

    // System back closes the Settings overlay instead of exiting the app.
    BackHandler(enabled = showSettingsScreen) {
        showSettingsScreen = false
    }

    AnimatedVisibility(
        visible = showSettingsScreen,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        ) + fadeIn(),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        ) + fadeOut(),
    ) {
        SettingsScreen(
            onNavigateBack = { showSettingsScreen = false },
        )
    }
}

// ── Sidebar ───────────────────────────────────────────────────────────────────

/**
 * The navigation drawer: brand at the top, every destination as a row with
 * an icon tile — the selected one turns forest green on a mint pill — and
 * Settings plus the version tucked at the bottom.
 */
@Composable
private fun AppDrawer(
    modules: List<ModuleEntry>,
    showDashboard: Boolean,
    currentModuleIndex: Int,
    onHome: () -> Unit,
    onModule: (Int) -> Unit,
    onSettings: () -> Unit,
) {
    val p = SoftTheme.palette
    val context = LocalContext.current
    val versionName = remember(context) {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        } catch (e: Exception) {
            "Unknown"
        }
    }

    ModalDrawerSheet(
        modifier = Modifier
            .fillMaxHeight()
            .width(300.dp),
        drawerShape = RoundedCornerShape(topEnd = 32.dp, bottomEnd = 32.dp),
        drawerContainerColor = p.card,
        drawerTonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
        ) {
            // Brand
            Row(
                modifier = Modifier.padding(start = 8.dp, top = 24.dp, bottom = 28.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconTile(
                    icon = Icons.Rounded.SpaceDashboard,
                    tint = p.onForest,
                    background = p.forest,
                    size = 48.dp,
                    iconSize = 24.dp,
                    shape = RoundedCornerShape(16.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "TrackOne",
                        style = MaterialTheme.typography.headlineSmall,
                        color = p.textPrimary,
                    )
                    Text(
                        text = "Everything in one place",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary,
                    )
                }
            }

            // The middle scrolls on short screens; Settings stays at the bottom.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                SoftSectionLabel(
                    text = "Menu",
                    modifier = Modifier.padding(start = 12.dp, bottom = 8.dp),
                )
                DrawerRow(
                    icon = Icons.Outlined.GridView,
                    label = "Home",
                    selected = showDashboard,
                    onClick = onHome,
                )
                modules.forEachIndexed { index, module ->
                    DrawerRow(
                        icon = module.icon,
                        label = module.title,
                        selected = !showDashboard && currentModuleIndex == index,
                        onClick = { onModule(index) },
                    )
                }
            }

            SoftSectionLabel(
                text = "General",
                modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp),
            )
            DrawerRow(
                icon = Icons.Outlined.Settings,
                label = "Settings",
                selected = false,
                onClick = onSettings,
            )

            Text(
                text = "Version $versionName",
                style = MaterialTheme.typography.labelMedium,
                color = p.textTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 20.dp),
            )
        }
    }
}

@Composable
private fun DrawerRow(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val p = SoftTheme.palette
    val rowColor by animateColorAsState(
        if (selected) p.mintSoft else Color.Transparent,
        label = "drawer_row",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(rowColor)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTile(
            icon = icon,
            tint = if (selected) p.onForest else p.textSecondary,
            background = if (selected) p.forest else p.track,
            size = 40.dp,
            iconSize = 20.dp,
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = if (selected && !p.isDark) p.forest else p.textPrimary,
            modifier = Modifier.weight(1f),
        )
    }
}
