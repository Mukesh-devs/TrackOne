package com.dev.trackone.feature.expense.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dev.trackone.feature.expense.presentation.ExpenseViewModel
import com.dev.trackone.feature.expense.presentation.components.ExpenseBackdrop
import com.dev.trackone.feature.expense.presentation.components.ExpenseFloatingNav
import com.dev.trackone.feature.expense.presentation.components.ExpenseNavItem
import com.dev.trackone.feature.expense.presentation.components.ExpenseTopBar
import com.dev.trackone.feature.expense.presentation.screen.ExpenseAddScreen
import com.dev.trackone.feature.expense.presentation.screen.ExpenseBreakdownDetailScreen
import com.dev.trackone.feature.expense.presentation.screen.ExpenseDetailScreen
import com.dev.trackone.feature.expense.presentation.screen.ExpenseHomeScreen
import com.dev.trackone.feature.expense.presentation.screen.ExpenseStatsScreen
import com.dev.trackone.feature.expense.presentation.screen.ExpenseTransactionsScreen
import com.dev.trackone.feature.expense.presentation.theme.ExpenseTheme
import com.dev.trackone.feature.expense.sms.presentation.detected.DetectedTransactionsScreen
import com.dev.trackone.feature.expense.sms.presentation.detected.DetectedTransactionsViewModel
import com.dev.trackone.feature.expense.sms.presentation.settings.SmsDetectionSettingsCard
import kotlinx.coroutines.launch

object ExpenseRoutes {
    const val MAIN = "expense_main"
    const val HOME = "expense_home"
    const val TRANSACTIONS = "expense_transactions"
    const val ADD = "expense_add"
    const val STATS = "expense_stats"
    const val SETTINGS = "expense_settings"
    const val DETAIL = "expense_detail"
    const val EDIT = "expense_edit"

    /** Transactions behind one slice of the Stats breakdown. */
    const val BREAKDOWN = "expense_breakdown"

    /** Bank SMS transactions waiting to be accepted or declined. */
    const val DETECTED = "expense_detected"
}

private val expenseTabs = listOf(
    ExpenseNavItem("Home", Icons.Outlined.GridView, ExpenseRoutes.HOME),
    ExpenseNavItem("Transactions", Icons.AutoMirrored.Outlined.ReceiptLong, ExpenseRoutes.TRANSACTIONS),
    ExpenseNavItem("Add", Icons.Rounded.Add, ExpenseRoutes.ADD, accent = true),
    ExpenseNavItem("Stats", Icons.Outlined.BarChart, ExpenseRoutes.STATS),
    ExpenseNavItem("Settings", Icons.Outlined.Settings, ExpenseRoutes.SETTINGS),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    viewModel: ExpenseViewModel = hiltViewModel(),
    detectedViewModel: DetectedTransactionsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val pendingDetectedCount by detectedViewModel.pendingCount.collectAsStateWithLifecycle()
    // Reading the observed uiState fields here keeps the label reactive to
    // period/date changes (getDateLabel() reading _uiState.value would be stale).
    val dateLabel = viewModel.dateLabelFor(uiState.selectedPeriod, uiState.currentDate)

    var currentTab by remember { mutableStateOf(ExpenseRoutes.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    fun showMessage(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    // Writes are cloud-first, so a failed save/delete means nothing changed
    // anywhere. Surface it rather than letting the action look like it worked.
    LaunchedEffect(uiState.actionMessage) {
        uiState.actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearActionMessage()
        }
    }
    LaunchedEffect(formState.saveError) {
        formState.saveError?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSaveError()
        }
    }

    // The whole module — including dialogs and pickers opened from it — draws
    // with the expense palette and type.
    ExpenseTheme {
        Box(modifier = modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = ExpenseRoutes.MAIN,
                enterTransition = { fadeIn(tween(200)) },
                exitTransition = { fadeOut(tween(200)) },
            ) {
                composable(ExpenseRoutes.MAIN) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 14 }) togetherWith
                                    fadeOut(tween(160))
                            },
                            modifier = Modifier.fillMaxSize(),
                            label = "expense_tabs",
                        ) { tab ->
                            ExpenseBackdrop {
                                when (tab) {
                                    ExpenseRoutes.HOME -> ExpenseHomeScreen(
                                        uiState = uiState,
                                        dateLabel = dateLabel,
                                        onPeriodChange = viewModel::setTimePeriod,
                                        onNavigateDate = viewModel::navigateDate,
                                        onPickDate = viewModel::jumpToDate,
                                        onItemClick = { item ->
                                            viewModel.selectItem(item)
                                            navController.navigate(ExpenseRoutes.DETAIL)
                                        },
                                        onViewAllClick = { currentTab = ExpenseRoutes.TRANSACTIONS },
                                        isRefreshing = uiState.isRefreshing,
                                        onRefresh = { viewModel.refresh() },
                                        pendingDetectedCount = pendingDetectedCount,
                                        onDetectedTransactionsClick = { navController.navigate(ExpenseRoutes.DETECTED) },
                                        onStatsClick = { currentTab = ExpenseRoutes.STATS },
                                    )

                                    ExpenseRoutes.TRANSACTIONS -> ExpenseTransactionsScreen(
                                        uiState = uiState,
                                        dateLabel = dateLabel,
                                        onPeriodChange = { viewModel.setTimePeriod(it) },
                                        onNavigateDate = { viewModel.navigateDate(it) },
                                        onPickDate = viewModel::jumpToDate,
                                        onItemClick = { item ->
                                            viewModel.selectItem(item)
                                            navController.navigate(ExpenseRoutes.DETAIL)
                                        },
                                        onBack = { currentTab = ExpenseRoutes.HOME },
                                        isRefreshing = uiState.isRefreshing,
                                        onRefresh = { viewModel.refresh() },
                                    )

                                    ExpenseRoutes.ADD -> Column(modifier = Modifier.fillMaxSize()) {
                                        ExpenseTopBar(title = "Add Transaction", subtitle = "New entry")
                                        ExpenseAddScreen(
                                            formState = formState,
                                            onTitleChange = viewModel::updateFormTitle,
                                            onAmountChange = viewModel::updateFormAmount,
                                            onTypeChange = viewModel::updateFormType,
                                            onCategoryChange = viewModel::updateFormCategory,
                                            onPaymentModeChange = viewModel::updateFormPaymentMode,
                                            onDateChange = viewModel::updateFormDate,
                                            onNotesChange = viewModel::updateFormNotes,
                                            onSave = viewModel::saveForm,
                                            onSaveSuccess = {
                                                viewModel.resetSaveSuccess()
                                                currentTab = ExpenseRoutes.HOME
                                            },
                                        )
                                    }

                                    ExpenseRoutes.STATS -> ExpenseStatsScreen(
                                        uiState = uiState,
                                        dateLabel = dateLabel,
                                        onPeriodChange = viewModel::setTimePeriod,
                                        onNavigateDate = viewModel::navigateDate,
                                        onPickDate = viewModel::jumpToDate,
                                        getCsvData = viewModel::generateCsvForCurrentPeriod,
                                        onSliceClick = { filter ->
                                            viewModel.selectSpendingFilter(filter)
                                            navController.navigate(ExpenseRoutes.BREAKDOWN)
                                        },
                                        onMessage = ::showMessage,
                                    )

                                    ExpenseRoutes.SETTINGS -> Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState()),
                                    ) {
                                        ExpenseTopBar(title = "Settings", subtitle = "Expense preferences")
                                        SettingsSectionLabel("Automation")
                                        SmsDetectionSettingsCard(
                                            modifier = Modifier.padding(horizontal = 20.dp),
                                        )
                                    }

                                    else -> Unit
                                }
                            }
                        }

                        ExpenseFloatingNav(
                            items = expenseTabs,
                            selectedRoute = currentTab,
                            onSelect = { route ->
                                if (route == ExpenseRoutes.ADD) viewModel.initAddForm()
                                currentTab = route
                            },
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }

                composable(ExpenseRoutes.BREAKDOWN) {
                    ExpenseBackdrop {
                        uiState.spendingFilter?.let { filter ->
                            ExpenseBreakdownDetailScreen(
                                filter = filter,
                                // Already narrowed to the period the chart was showing.
                                items = uiState.expenseItems,
                                periodLabel = dateLabel,
                                periodTotal = uiState.totalExpense,
                                onItemClick = { item ->
                                    viewModel.selectItem(item)
                                    navController.navigate(ExpenseRoutes.DETAIL)
                                },
                                onBack = {
                                    viewModel.clearSpendingFilter()
                                    navController.popBackStack()
                                },
                            )
                        }
                    }
                }

                composable(ExpenseRoutes.DETECTED) {
                    ExpenseBackdrop {
                        val detectedItems by detectedViewModel.items.collectAsStateWithLifecycle()
                        DetectedTransactionsScreen(
                            items = detectedItems,
                            onAccept = detectedViewModel::accept,
                            onDecline = detectedViewModel::decline,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }

                composable(ExpenseRoutes.DETAIL) {
                    ExpenseBackdrop {
                        uiState.selectedItem?.let { item ->
                            ExpenseDetailScreen(
                                item = item,
                                onEdit = {
                                    viewModel.initEditForm(item)
                                    navController.navigate(ExpenseRoutes.EDIT)
                                },
                                onDelete = {
                                    viewModel.deleteItem(item)
                                    viewModel.clearSelectedItem()
                                    navController.popBackStack()
                                },
                                onBack = {
                                    viewModel.clearSelectedItem()
                                    navController.popBackStack()
                                },
                            )
                        }
                    }
                }

                composable(ExpenseRoutes.EDIT) {
                    ExpenseBackdrop {
                        Column(modifier = Modifier.fillMaxSize()) {
                            ExpenseTopBar(
                                title = "Edit Transaction",
                                onBack = { navController.popBackStack() },
                            )
                            ExpenseAddScreen(
                                formState = formState,
                                onTitleChange = viewModel::updateFormTitle,
                                onAmountChange = viewModel::updateFormAmount,
                                onTypeChange = viewModel::updateFormType,
                                onCategoryChange = viewModel::updateFormCategory,
                                onPaymentModeChange = viewModel::updateFormPaymentMode,
                                onDateChange = viewModel::updateFormDate,
                                onNotesChange = viewModel::updateFormNotes,
                                onSave = viewModel::saveForm,
                                onSaveSuccess = {
                                    viewModel.resetSaveSuccess()
                                    navController.popBackStack()
                                },
                            )
                        }
                    }
                }
            }

            // Above the floating nav so messages are never covered by it.
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 96.dp),
            )
        }
    }
}

// ── Small pieces ──────────────────────────────────────────────────────────────

@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        letterSpacing = 1.2.sp,
        color = ExpenseTheme.palette.textTertiary,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 10.dp),
    )
}
