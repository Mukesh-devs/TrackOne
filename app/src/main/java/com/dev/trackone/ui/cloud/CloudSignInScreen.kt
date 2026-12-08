package com.dev.trackone.ui.cloud

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dev.trackone.core.ui.soft.CircleIconButton
import com.dev.trackone.core.ui.soft.IconTile
import com.dev.trackone.core.ui.soft.PrimaryPillButton
import com.dev.trackone.core.ui.soft.SoftBackdrop
import com.dev.trackone.core.ui.soft.SoftCard
import com.dev.trackone.core.ui.soft.SoftFieldLabel
import com.dev.trackone.core.ui.soft.SoftTextField
import com.dev.trackone.core.ui.soft.SoftTheme

/**
 * Gate in front of the app: TrackOne now keeps its data in the cloud, so there
 * is an account to sign into before there is anything to show.
 *
 * A stored token lasts 7 days, so this appears on first launch and then about
 * weekly — the [CloudAuthState.Checking] branch keeps the UI still while a
 * restored token is validated rather than flashing the form at a signed-in user.
 */
@Composable
fun CloudAccountGate(
    modifier: Modifier = Modifier,
    viewModel: CloudAuthViewModel = hiltViewModel(),
    content: @Composable () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (state) {
        CloudAuthState.Checking -> SoftBackdrop(modifier = modifier) {
            CircularProgressIndicator(
                color = SoftTheme.palette.forest,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        CloudAuthState.SignedOut -> CloudSignInScreen(viewModel = viewModel, modifier = modifier)

        is CloudAuthState.SignedIn -> content()
    }
}

@Composable
private fun CloudSignInScreen(
    viewModel: CloudAuthViewModel,
    modifier: Modifier = Modifier,
) {
    val p = SoftTheme.palette
    val form by viewModel.form.collectAsStateWithLifecycle()
    var passwordVisible by remember { mutableStateOf(false) }

    SoftBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(48.dp))

            IconTile(
                icon = Icons.Rounded.CloudQueue,
                tint = p.onForest,
                background = p.forest,
                size = 76.dp,
                iconSize = 36.dp,
                shape = RoundedCornerShape(26.dp),
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = if (form.isRegistering) "Create your account" else "Welcome back",
                style = MaterialTheme.typography.headlineMedium,
                color = p.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (form.isRegistering) {
                    "Your expiries, expenses and credentials sync to your own cloud account."
                } else {
                    "Sign in to sync your TrackOne data across devices."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = p.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp),
            )

            Spacer(Modifier.height(28.dp))

            SoftCard(modifier = Modifier.fillMaxWidth()) {
                SoftFieldLabel("Email")
                Spacer(Modifier.height(10.dp))
                SoftTextField(
                    value = form.email,
                    onValueChange = viewModel::setEmail,
                    placeholder = "you@example.com",
                    leadingIcon = Icons.Rounded.AlternateEmail,
                    keyboardType = KeyboardType.Email,
                    capitalization = KeyboardCapitalization.None,
                    imeAction = ImeAction.Next,
                    enabled = !form.isSubmitting,
                )

                Spacer(Modifier.height(16.dp))

                SoftFieldLabel("Password", hint = if (form.isRegistering) "At least 8 characters" else null)
                Spacer(Modifier.height(10.dp))
                SoftTextField(
                    value = form.password,
                    onValueChange = viewModel::setPassword,
                    placeholder = "Password",
                    leadingIcon = Icons.Rounded.Lock,
                    keyboardType = KeyboardType.Password,
                    capitalization = KeyboardCapitalization.None,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(onDone = { viewModel.submit() }),
                    enabled = !form.isSubmitting,
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailing = {
                        CircleIconButton(
                            icon = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            onClick = { passwordVisible = !passwordVisible },
                            size = 42.dp,
                            iconSize = 20.dp,
                            containerColor = p.track,
                            contentColor = p.textSecondary,
                            elevated = false,
                        )
                    },
                )

                AnimatedVisibility(
                    visible = form.error != null,
                    enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconTile(
                            icon = Icons.Rounded.ErrorOutline,
                            tint = p.negative,
                            background = p.negativeSoft,
                            size = 32.dp,
                            iconSize = 18.dp,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = form.error.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.negative,
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            PrimaryPillButton(
                text = if (form.isRegistering) "Create account" else "Sign in",
                onClick = viewModel::submit,
                loading = form.isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(8.dp))

            TextButton(onClick = viewModel::toggleMode, enabled = !form.isSubmitting) {
                Text(
                    text = if (form.isRegistering) {
                        "Already have an account? Sign in"
                    } else {
                        "New here? Create an account"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = p.forest,
                )
            }

            Spacer(Modifier.height(48.dp))
        }
    }
}
