package com.dev.trackone.feature.credential.presentation.screen

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.dev.trackone.core.ui.soft.ChipTone
import com.dev.trackone.core.ui.soft.SoftTheme

/**
 * A rough 0–4 strength score. Purely advisory — it never blocks saving; it
 * only colours the meter on the form and flags weak passwords on Home.
 */
internal fun passwordScore(password: String): Int {
    if (password.length < 4) return 0
    var score = 0
    if (password.length >= 8) score++
    if (password.length >= 12) score++
    if (password.any { it.isDigit() } && password.any { it.isLetter() }) score++
    if (password.any { !it.isLetterOrDigit() }) score++
    return score.coerceIn(0, 4)
}

/** Weak enough to be worth replacing. */
internal fun isWeakPassword(password: String): Boolean = passwordScore(password) <= 1

internal fun strengthLabel(score: Int): String = when (score) {
    0, 1 -> "Weak"
    2 -> "Fair"
    3 -> "Good"
    else -> "Strong"
}

internal fun strengthTone(score: Int): ChipTone = when (score) {
    0, 1 -> ChipTone.Negative
    2 -> ChipTone.Accent
    else -> ChipTone.Positive
}

@Composable
internal fun strengthColor(score: Int): Color {
    val p = SoftTheme.palette
    return when (score) {
        0, 1 -> p.negative
        2 -> MaterialTheme.colorScheme.tertiary
        3 -> p.mint
        else -> p.positive
    }
}
