package com.dev.trackone.feature.expiry.navigation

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dev.trackone.core.ui.soft.SoftBackdrop
import com.dev.trackone.core.ui.soft.SoftFloatingNav
import com.dev.trackone.core.ui.soft.SoftNavItem
import com.dev.trackone.core.ui.soft.SoftTheme
import com.dev.trackone.core.ui.soft.SoftTopBar
import com.dev.trackone.feature.expiry.presentation.ExpiryViewModel
import com.dev.trackone.feature.expiry.presentation.screen.ExpiryAddScreen
import com.dev.trackone.feature.expiry.presentation.screen.ExpiryDetailScreen
import com.dev.trackone.feature.expiry.presentation.screen.ExpiryExpiredScreen
import com.dev.trackone.feature.expiry.presentation.screen.ExpiryHomeScreen
import kotlinx.coroutines.launch

/** Route constants for Expiry module internal navigation. */
object ExpiryRoutes {
    const val MAIN = "expiry_main"
    const val HOME = "expiry_home"
    const val ADD = "expiry_add"
    const val EXPIRED = "expiry_expired"
    const val DETAIL = "expiry_detail"
    const val EDIT = "expiry_edit"
}

private val expiryTabs = listOf(
    SoftNavItem("Home", Icons.Outlined.GridView, ExpiryRoutes.HOME),
    SoftNavItem("Add", Icons.Rounded.Add, ExpiryRoutes.ADD, accent = true),
    SoftNavItem("Expired", Icons.Outlined.EventBusy, ExpiryRoutes.EXPIRED),
)

/**
 * Root of the Expiry module. Fully self-contained (own header + floating bottom
 * nav). Sections switch purely by the bottom nav — only the selected section is
 * composed, so there's no swipe gesture and no page fly-through.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpiryNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    viewModel: ExpiryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()

    var currentRoute by remember { mutableStateOf(ExpiryRoutes.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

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
    // with the shared soft palette and type.
    SoftTheme {
        Box(modifier = modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = ExpiryRoutes.MAIN,
                enterTransition = { fadeIn(tween(200)) },
                exitTransition = { fadeOut(tween(200)) },
            ) {
                composable(ExpiryRoutes.MAIN) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Animated section switch (fade + subtle slide, single page).
                        AnimatedContent(
                            targetState = currentRoute,
                            transitionSpec = {
                                (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 14 }) togetherWith
                                    fadeOut(tween(160))
                            },
                            modifier = Modifier.fillMaxSize(),
                            label = "expiry_tabs",
                        ) { route ->
                            SoftBackdrop {
                                when (route) {
                                    ExpiryRoutes.HOME -> ExpiryHomeScreen(
                                        uiState = uiState,
                                        onItemClick = { item ->
                                            viewModel.selectItem(item)
                                            navController.navigate(ExpiryRoutes.DETAIL)
                                        },
                                        onTrashItem = { item ->
                                            viewModel.trashItem(item)
                                            // Swiping is easy to do by accident — always
                                            // offer a way back.
                                            scope.launch {
                                                val result = snackbarHostState.showSnackbar(
                                                    message = "Moved to trash",
                                                    actionLabel = "Undo",
                                                    duration = SnackbarDuration.Short,
                                                )
                                                if (result == SnackbarResult.ActionPerformed) {
                                                    viewModel.restoreItem(item)
                                                }
                                            }
                                        },
                                        onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
                                    )

                                    ExpiryRoutes.ADD -> Column(modifier = Modifier.fillMaxSize()) {
                                        SoftTopBar(title = "Add Item", subtitle = "Track a renewal")
                                        ExpiryAddScreen(
                                            formState = formState,
                                            onNameChange = viewModel::updateFormName,
                                            onProviderChange = viewModel::updateFormProvider,
                                            onLabelChange = viewModel::updateFormLabel,
                                            onPurchasedDateChange = viewModel::updateFormPurchasedDate,
                                            onExpiryDateChange = viewModel::updateFormExpiryDate,
                                            onNotesChange = viewModel::updateFormNotes,
                                            onAmountChange = viewModel::updateFormAmount,
                                            onUsernameChange = viewModel::updateFormUsername,
                                            onEmailChange = viewModel::updateFormEmail,
                                            onPasswordChange = viewModel::updateFormPassword,
                                            onSave = viewModel::saveForm,
                                            onSaveSuccess = {
                                                viewModel.resetSaveSuccess()
                                                currentRoute = ExpiryRoutes.HOME
                                            },
                                        )
                                    }

                                    ExpiryRoutes.EXPIRED -> ExpiryExpiredScreen(
                                        items = uiState.allItems.filter { it.id in uiState.trashedIds },
                                        onRestore = { viewModel.restoreItem(it) },
                                        onDeleteForever = { viewModel.deleteForever(it) },
                                    )

                                    else -> Unit
                                }
                            }
                        }

                        SoftFloatingNav(
                            items = expiryTabs,
                            selectedRoute = currentRoute,
                            onSelect = { route ->
                                if (route == ExpiryRoutes.ADD) viewModel.initAddForm()
                                currentRoute = route
                            },
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }

                composable(ExpiryRoutes.DETAIL) {
                    SoftBackdrop {
                        uiState.selectedItem?.let { item ->
                            ExpiryDetailScreen(
                                item = item,
                                onBack = {
                                    viewModel.clearItemSelection()
                                    navController.popBackStack()
                                },
                                onEdit = { edited ->
                                    viewModel.initEditForm(edited)
                                    navController.navigate(ExpiryRoutes.EDIT)
                                },
                                onDelete = { deleted ->
                                    viewModel.deleteItem(deleted)
                                    navController.popBackStack()
                                },
                            )
                        }
                    }
                }

                composable(ExpiryRoutes.EDIT) {
                    SoftBackdrop {
                        Column(modifier = Modifier.fillMaxSize()) {
                            SoftTopBar(
                                title = "Edit Item",
                                onBack = { navController.popBackStack() },
                            )
                            ExpiryAddScreen(
                                formState = formState,
                                onNameChange = viewModel::updateFormName,
                                onProviderChange = viewModel::updateFormProvider,
                                onLabelChange = viewModel::updateFormLabel,
                                onPurchasedDateChange = viewModel::updateFormPurchasedDate,
                                onExpiryDateChange = viewModel::updateFormExpiryDate,
                                onNotesChange = viewModel::updateFormNotes,
                                onAmountChange = viewModel::updateFormAmount,
                                onUsernameChange = viewModel::updateFormUsername,
                                onEmailChange = viewModel::updateFormEmail,
                                onPasswordChange = viewModel::updateFormPassword,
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

            // Hoisted out of the NavHost so a failed save on the Edit screen (or a
            // failed delete on Detail) still has somewhere to show. Padded to sit
            // above the floating nav on the main screen.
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
