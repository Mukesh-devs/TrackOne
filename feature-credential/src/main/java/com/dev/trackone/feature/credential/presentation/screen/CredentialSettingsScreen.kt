package com.dev.trackone.feature.credential.presentation.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dev.trackone.core.ui.soft.IconTile
import com.dev.trackone.core.ui.soft.PrimaryPillButton
import com.dev.trackone.core.ui.soft.SoftCard
import com.dev.trackone.core.ui.soft.SoftSectionLabel
import com.dev.trackone.core.ui.soft.SoftTheme
import com.dev.trackone.core.ui.soft.SoftTopBar

/**
 * Credential module settings.
 *
 * The CSV write lives here rather than in the ViewModel: `Uri`/`Context` are UI
 * concerns, so the ViewModel only supplies the payload via [csvProvider] and the
 * outcome is surfaced through [onMessage] (a Snackbar, not a Toast).
 */
@Composable
fun CredentialSettingsScreen(
    csvProvider: () -> String,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = SoftTheme.palette
    val context = LocalContext.current

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val csv = csvProvider()
        if (csv.isBlank()) {
            onMessage("No credentials to export")
            return@rememberLauncherForActivityResult
        }
        runCatching {
            context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray()) }
        }.onSuccess {
            onMessage("Exported successfully")
        }.onFailure {
            onMessage("Export failed: ${it.message ?: "unknown error"}")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        SoftTopBar(title = "Settings", subtitle = "Credential preferences")

        SoftSectionLabel(
            text = "Data & export",
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 10.dp),
        )

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            SoftCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconTile(
                        icon = Icons.Rounded.Download,
                        tint = p.forest,
                        background = p.mintSoft,
                        size = 48.dp,
                        iconSize = 22.dp,
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Export credentials",
                            style = MaterialTheme.typography.titleSmall,
                            color = p.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Save every account as a CSV file.",
                            style = MaterialTheme.typography.bodySmall,
                            color = p.textSecondary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                PrimaryPillButton(
                    text = "Export CSV",
                    icon = Icons.Rounded.Download,
                    onClick = { exportLauncher.launch("credentials_export.csv") },
                    height = 50.dp,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // The export is plaintext — say so plainly rather than letting the
            // user discover it after the fact.
            SoftCard(
                modifier = Modifier.fillMaxWidth(),
                brush = Brush.linearGradient(listOf(p.peachSoft, p.card)),
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    IconTile(
                        icon = Icons.Rounded.WarningAmber,
                        tint = MaterialTheme.colorScheme.tertiary,
                        background = p.tile,
                        size = 40.dp,
                        iconSize = 20.dp,
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Exports are unencrypted",
                            style = MaterialTheme.typography.titleSmall,
                            color = p.textPrimary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "The CSV contains your passwords in plain text. " +
                                "Store it somewhere safe and delete it when you're done.",
                            style = MaterialTheme.typography.bodySmall,
                            color = p.textSecondary,
                        )
                    }
                }
            }

            // Clears the floating navigation.
            Spacer(modifier = Modifier.height(140.dp))
        }
    }
}
