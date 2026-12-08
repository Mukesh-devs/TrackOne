package com.dev.trackone.ui.settings

import androidx.activity.compose.BackHandler
import androidx.biometric.BiometricManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dev.trackone.core.ui.soft.ChipTone
import com.dev.trackone.core.ui.soft.IconTile
import com.dev.trackone.core.ui.soft.LetterAvatar
import com.dev.trackone.core.ui.soft.PrimaryPillButton
import com.dev.trackone.core.ui.soft.SoftBackdrop
import com.dev.trackone.core.ui.soft.SoftCard
import com.dev.trackone.core.ui.soft.SoftDashedDivider
import com.dev.trackone.core.ui.soft.SoftDetailRow
import com.dev.trackone.core.ui.soft.SoftSectionLabel
import com.dev.trackone.core.ui.soft.SoftTextField
import com.dev.trackone.core.ui.soft.SoftTheme
import com.dev.trackone.core.ui.soft.SoftTopBar
import com.dev.trackone.core.ui.soft.ToneChip
import com.dev.trackone.core.ui.soft.softSwitchColors
import com.dev.trackone.ui.cloud.CloudAuthState
import com.dev.trackone.ui.cloud.CloudAuthViewModel
import kotlinx.coroutines.launch

/**
 * Settings — the app's own card idiom rather than a stack of list rows.
 *
 * Three fixed bands: who you are at the top, everything adjustable in the
 * scrolling middle, and the one destructive action pinned to the bottom where
 * it can't be hit by accident on the way to a switch.
 */
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
    cloudViewModel: CloudAuthViewModel = hiltViewModel(),
) {
    val p = SoftTheme.palette
    val isAppLockEnabled by viewModel.isAppLockEnabled.collectAsStateWithLifecycle()
    val cloudState by cloudViewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showPinSetupDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val email = (cloudState as? CloudAuthState.SignedIn)?.email
    val versionName = remember(context) {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "Unknown"
        } catch (e: Exception) {
            "Unknown"
        }
    }

    BackHandler { onNavigateBack() }

    SoftBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            SoftTopBar(
                title = "Settings",
                subtitle = "Account & security",
                onBack = onNavigateBack,
            )

            // Only the middle band scrolls, so the account stays visible at the
            // top and Sign out stays put at the bottom on any screen height.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                AccountCard(email = email)

                Spacer(modifier = Modifier.height(24.dp))
                SoftSectionLabel("Security", modifier = Modifier.padding(start = 4.dp, bottom = 10.dp))

                AppLockCard(
                    enabled = isAppLockEnabled,
                    onToggle = { isChecked ->
                        if (!isChecked) {
                            viewModel.disableAppLock()
                            return@AppLockCard
                        }
                        val canAuthenticate = BiometricManager.from(context).canAuthenticate(
                            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                                BiometricManager.Authenticators.BIOMETRIC_WEAK,
                        )
                        if (canAuthenticate == BiometricManager.BIOMETRIC_SUCCESS) {
                            showPinSetupDialog = true
                        } else {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "No fingerprint or screen lock is set up on this device.",
                                )
                            }
                        }
                    },
                )

                Spacer(modifier = Modifier.height(24.dp))
                SoftSectionLabel("About", modifier = Modifier.padding(start = 4.dp, bottom = 10.dp))

                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    SoftDetailRow(Icons.Rounded.Info, p.forest, "Version", versionName)
                    SoftDashedDivider(modifier = Modifier.padding(vertical = 14.dp))
                    SoftDetailRow(
                        icon = if (email != null) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                        tint = if (email != null) p.forest else p.textSecondary,
                        label = "Cloud sync",
                        value = if (email != null) "On" else "Off",
                        valueColor = if (email != null) p.positive else p.textSecondary,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            PrimaryPillButton(
                text = "Sign out",
                icon = Icons.AutoMirrored.Rounded.Logout,
                onClick = { showSignOutDialog = true },
                enabled = cloudState is CloudAuthState.SignedIn,
                containerColor = p.negativeSoft,
                contentColor = p.negative,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 88.dp),
        )
    }

    if (showPinSetupDialog) {
        PinSetupDialog(
            onDismiss = { showPinSetupDialog = false },
            onPinSet = { pin ->
                viewModel.enableAppLockWithPin(pin)
                showPinSetupDialog = false
            },
        )
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            icon = { Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = p.negative) },
            title = { Text("Sign out?") },
            text = {
                Text(
                    "Your data stays safe on the server. The offline copy on this device is " +
                        "cleared and downloaded again next time you sign in.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    cloudViewModel.signOut()
                    showSignOutDialog = false
                }) { Text("Sign out", color = p.negative) }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) { Text("Cancel", color = p.forest) }
            },
        )
    }
}

// ── Account ───────────────────────────────────────────────────────────────────

/**
 * Who you're signed in as. No display name exists on the account, so the
 * address itself is the headline and its first letter the avatar.
 */
@Composable
private fun AccountCard(email: String?) {
    val p = SoftTheme.palette
    SoftCard(
        modifier = Modifier.fillMaxWidth(),
        brush = Brush.linearGradient(listOf(p.mintSoft, p.card)),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LetterAvatar(
                name = email ?: "?",
                size = 64.dp,
                shape = CircleShape,
                tint = p.onForest,
                background = p.forest,
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = email ?: "Not signed in",
                    style = MaterialTheme.typography.titleMedium,
                    color = p.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (email != null) {
                        "Synced to your TrackOne cloud account"
                    } else {
                        "Sign in to sync across devices"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(8.dp))
                ToneChip(
                    text = if (email != null) "Signed in" else "Offline",
                    icon = if (email != null) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                    tone = if (email != null) ChipTone.Positive else ChipTone.Neutral,
                )
            }
        }
    }
}

// ── Security ──────────────────────────────────────────────────────────────────

@Composable
private fun AppLockCard(enabled: Boolean, onToggle: (Boolean) -> Unit) {
    val p = SoftTheme.palette
    SoftCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(
                icon = Icons.Rounded.Fingerprint,
                tint = p.forest,
                background = p.mintSoft,
                size = 48.dp,
                iconSize = 24.dp,
                shape = RoundedCornerShape(16.dp),
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "App Lock",
                    style = MaterialTheme.typography.titleSmall,
                    color = p.textPrimary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Require fingerprint or PIN to open TrackOne",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(checked = enabled, onCheckedChange = onToggle, colors = softSwitchColors())
        }
    }
}

// ── PIN setup ─────────────────────────────────────────────────────────────────

@Composable
fun PinSetupDialog(
    onDismiss: () -> Unit,
    onPinSet: (String) -> Unit,
) {
    val p = SoftTheme.palette
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var isConfirming by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun next() {
        if (!isConfirming) {
            if (pin.length == 4) {
                isConfirming = true
            } else {
                error = "PIN must be 4 digits"
            }
        } else {
            if (confirmPin == pin) {
                onPinSet(pin)
            } else {
                error = "PINs do not match"
                confirmPin = ""
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = p.card,
            border = BorderStroke(1.dp, p.cardBorder),
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                IconTile(
                    icon = Icons.Rounded.Lock,
                    tint = p.forest,
                    background = p.mintSoft,
                    size = 64.dp,
                    iconSize = 30.dp,
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (isConfirming) "Confirm PIN" else "Set a PIN",
                    style = MaterialTheme.typography.headlineSmall,
                    color = p.textPrimary,
                )
                Text(
                    text = "Used as a fallback if fingerprint fails",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp, bottom = 20.dp),
                )

                SoftTextField(
                    value = if (isConfirming) confirmPin else pin,
                    onValueChange = {
                        if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                            if (isConfirming) confirmPin = it else pin = it
                            error = null
                        }
                    },
                    placeholder = "4-digit PIN",
                    leadingIcon = Icons.Rounded.Password,
                    keyboardType = KeyboardType.NumberPassword,
                    capitalization = KeyboardCapitalization.None,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(onDone = { next() }),
                    visualTransformation = PasswordVisualTransformation(),
                    error = error,
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancel", style = MaterialTheme.typography.labelLarge, color = p.forest)
                        }
                    }
                    PrimaryPillButton(
                        text = if (isConfirming) "Save" else "Next",
                        onClick = { next() },
                        height = 48.dp,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
