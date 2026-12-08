package com.dev.trackone.ui.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dev.trackone.core.ui.soft.IconTile
import com.dev.trackone.core.ui.soft.PrimaryPillButton
import com.dev.trackone.core.ui.soft.SoftBackdrop
import com.dev.trackone.core.ui.soft.SoftTheme
import kotlinx.coroutines.launch

/** Lavender accent for the Credential Manager, matching the home screen. */
private val CredentialAccent = Color(0xFF9D86CC)

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
) {
    val p = SoftTheme.palette
    val warm = MaterialTheme.colorScheme.tertiary
    val pagerState = rememberPagerState(pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()

    val pages = listOf(
        OnboardingPage(
            title = "Track Expiries",
            description = "Never miss an expiration date again. Keep track of your food, documents, and subscriptions.",
            icon = Icons.Rounded.HourglassTop,
            accent = warm,
            wash = p.peachSoft,
        ),
        OnboardingPage(
            title = "Manage Expenses",
            description = "Stay on top of your budget. Log your daily expenses and view intuitive analytics.",
            icon = Icons.Rounded.AccountBalanceWallet,
            accent = p.forest,
            wash = p.mintSoft,
        ),
        OnboardingPage(
            title = "Secure Credentials",
            description = "Store your passwords securely in one place and access them whenever you need.",
            icon = Icons.Rounded.VpnKey,
            accent = CredentialAccent,
            wash = CredentialAccent.copy(alpha = if (p.isDark) 0.22f else 0.16f),
        ),
    )
    val isLast = pagerState.currentPage == pages.size - 1

    SoftBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Skip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, end = 12.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onComplete) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge,
                        color = p.forest,
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) { pageIndex ->
                OnboardingPageContent(page = pages[pageIndex])
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PageIndicator(count = pages.size, current = pagerState.currentPage)

                PrimaryPillButton(
                    text = if (isLast) "Get started" else "Next",
                    icon = if (isLast) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = {
                        if (isLast) {
                            onComplete()
                        } else {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                )
            }
        }
    }
}

/** Selected page is a stretched forest pill; the rest are small dots. */
@Composable
private fun PageIndicator(count: Int, current: Int) {
    val p = SoftTheme.palette
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { index ->
            val selected = index == current
            val width by animateDpAsState(if (selected) 28.dp else 10.dp, label = "indicator_width")
            val color by animateColorAsState(
                if (selected) p.forest else p.textTertiary.copy(alpha = 0.4f),
                label = "indicator_color",
            )
            Box(
                modifier = Modifier
                    .height(10.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    val p = SoftTheme.palette
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // Layered rings around the module's icon.
        Box(
            modifier = Modifier
                .size(250.dp)
                .clip(CircleShape)
                .background(page.wash),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .clip(CircleShape)
                    .background(p.tile.copy(alpha = if (p.isDark) 0.18f else 0.65f)),
                contentAlignment = Alignment.Center,
            ) {
                IconTile(
                    icon = page.icon,
                    tint = if (p.isDark) p.backgroundBottom else Color.White,
                    background = page.accent,
                    size = 112.dp,
                    iconSize = 52.dp,
                )
            }
        }

        Spacer(modifier = Modifier.height(44.dp))

        Text(
            text = page.title,
            style = MaterialTheme.typography.headlineMedium,
            color = p.textPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = page.description,
            style = MaterialTheme.typography.bodyLarge,
            color = p.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

private data class OnboardingPage(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accent: Color,
    val wash: Color,
)
