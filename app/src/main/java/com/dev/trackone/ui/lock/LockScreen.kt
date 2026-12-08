package com.dev.trackone.ui.lock

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.dev.trackone.R
import com.dev.trackone.core.ui.soft.PrimaryPillButton
import com.dev.trackone.core.ui.soft.SoftBackdrop
import com.dev.trackone.core.ui.soft.SoftTheme
import com.dev.trackone.core.ui.soft.softShadow
import com.dev.trackone.security.SecurityManager

@Composable
fun LockScreen(
    hashedPin: String,
    onUnlocked: () -> Unit,
    viewModel: LockViewModel = hiltViewModel(),
) {
    val p = SoftTheme.palette
    val context = LocalContext.current
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var hasShownBiometric by remember { mutableStateOf(false) }
    var showResetWarning by remember { mutableStateOf(false) }

    // Automatically show biometric prompt on first render if available
    LaunchedEffect(Unit) {
        if (!hasShownBiometric) {
            hasShownBiometric = true
            val biometricManager = BiometricManager.from(context)
            if (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS) {
                showBiometricPrompt(
                    activity = context as FragmentActivity,
                    onSuccess = { onUnlocked() },
                )
            }
        }
    }

    // Check PIN whenever it changes
    LaunchedEffect(pin) {
        if (pin.length == 4) {
            val enteredHash = SecurityManager.hashPin(pin)
            if (enteredHash == hashedPin) {
                onUnlocked()
            } else {
                error = "Incorrect PIN"
                pin = ""
            }
        }
    }

    SoftBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // The logo artwork has a white background, so it sits on a white
            // rounded badge rather than straight on the tinted canvas.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.trackone_home),
                    contentDescription = "TrackOne",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .padding(vertical = 16.dp)
                        .softShadow(RoundedCornerShape(36.dp), 14.dp)
                        .clip(RoundedCornerShape(36.dp))
                        .background(Color.White)
                        .padding(18.dp)
                        .size(width = 190.dp, height = 170.dp),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Enter PIN to unlock",
                    style = MaterialTheme.typography.titleMedium,
                    color = p.textPrimary,
                    modifier = Modifier.padding(bottom = 20.dp),
                )

                PinDots(filled = pin.length, isError = error != null)

                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .padding(top = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    error?.let {
                        Text(
                            text = it,
                            color = p.negative,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                NumberPad(
                    onNumberClick = { number ->
                        if (pin.length < 4) {
                            error = null
                            pin += number
                        }
                    },
                    onBackspaceClick = {
                        if (pin.isNotEmpty()) {
                            error = null
                            pin = pin.dropLast(1)
                        }
                    },
                    onBiometricClick = {
                        showBiometricPrompt(
                            activity = context as FragmentActivity,
                            onSuccess = { onUnlocked() },
                        )
                    },
                )

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = { showResetWarning = true }) {
                    Text(
                        text = "Forgot PIN?",
                        style = MaterialTheme.typography.labelLarge,
                        color = p.forest,
                    )
                }
            }
        }

        if (showResetWarning) {
            AlertDialog(
                onDismissRequest = { showResetWarning = false },
                icon = { Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = p.negative) },
                title = { Text("Reset App?") },
                text = {
                    Text(
                        "Resetting the app erases the copy of your data on this device, signs you out and disables App Lock. Your data stays in your TrackOne cloud account — sign in again afterwards to download it.\n\nAre you sure you want to proceed?",
                    )
                },
                confirmButton = {
                    PrimaryPillButton(
                        text = "Reset App",
                        onClick = {
                            showResetWarning = false
                            viewModel.resetApp {
                                val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                                intent?.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                context.startActivity(intent)
                                (context as? android.app.Activity)?.finish()
                            }
                        },
                        containerColor = p.negative,
                        contentColor = Color.White,
                        height = 44.dp,
                    )
                },
                dismissButton = {
                    TextButton(onClick = { showResetWarning = false }) {
                        Text("Cancel", color = p.forest)
                    }
                },
            )
        }
    }
}

/** Four dots that fill forest green as digits go in, and flash red on a miss. */
@Composable
private fun PinDots(filled: Int, isError: Boolean) {
    val p = SoftTheme.palette
    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
        repeat(4) { i ->
            val color by animateColorAsState(
                when {
                    isError -> p.negative.copy(alpha = 0.6f)
                    i < filled -> p.forest
                    // Darker than the track so an empty slot still shows on the canvas.
                    else -> p.textTertiary.copy(alpha = 0.4f)
                },
                label = "pin_dot",
            )
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
fun NumberPad(
    onNumberClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onBiometricClick: () -> Unit,
) {
    val p = SoftTheme.palette
    val context = LocalContext.current
    val hasBiometrics = remember {
        BiometricManager.from(context).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
        )

        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                row.forEach { number ->
                    NumberPadButton(text = number, onClick = { onNumberClick(number) })
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(22.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Fingerprint
            if (hasBiometrics) {
                val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                val scale by infiniteTransition.animateFloat(
                    initialValue = 0.9f,
                    targetValue = 1.12f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1200, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse,
                    ),
                    label = "scale",
                )
                PadKey(
                    onClick = onBiometricClick,
                    container = p.mintSoft,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fingerprint,
                        contentDescription = "Unlock with fingerprint",
                        tint = p.forest,
                        modifier = Modifier
                            .size(34.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            },
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(72.dp))
            }

            NumberPadButton(text = "0", onClick = { onNumberClick("0") })

            PadKey(onClick = onBackspaceClick, container = Color.Transparent, bordered = false) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "Backspace",
                    modifier = Modifier.size(26.dp),
                    tint = p.textSecondary,
                )
            }
        }
    }
}

@Composable
fun NumberPadButton(text: String, onClick: () -> Unit) {
    val p = SoftTheme.palette
    PadKey(onClick = onClick, container = p.tile) {
        Text(
            text = text,
            style = MaterialTheme.typography.headlineMedium,
            color = p.textPrimary,
        )
    }
}

/** A round key on the pad. */
@Composable
private fun PadKey(
    onClick: () -> Unit,
    container: Color,
    bordered: Boolean = true,
    content: @Composable () -> Unit,
) {
    val p = SoftTheme.palette
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = container,
        border = if (bordered) BorderStroke(1.dp, p.cardBorder) else null,
        modifier = Modifier
            .size(72.dp)
            .then(if (bordered) Modifier.softShadow(CircleShape, 8.dp) else Modifier),
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

private fun showBiometricPrompt(
    activity: FragmentActivity,
    onSuccess: () -> Unit,
) {
    val executor = ContextCompat.getMainExecutor(activity)
    val biometricPrompt = BiometricPrompt(
        activity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }
        },
    )

    val promptInfo = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Unlock TrackOne")
        .setSubtitle("Use your fingerprint or face to unlock")
        .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK)
        .setNegativeButtonText("Use PIN")
        .build()

    biometricPrompt.authenticate(promptInfo)
}
