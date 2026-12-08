package com.dev.trackone.feature.expense.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.trackone.core.ui.theme.LocalIsAmoled
import com.dev.trackone.feature.expense.R

// ============================================================================
// Expense module look: soft mint canvas, frosted cards, deep forest-green for
// anything selected or primary, and a warm peach for the one thing on screen
// that should draw the eye.
// ============================================================================

/** Colours the Material scheme has no slot for (peach accent, chart mint, card tiers). */
@Immutable
data class ExpensePalette(
    val isDark: Boolean,
    /** Top and bottom of the screen's background wash. */
    val backgroundTop: Color,
    val backgroundBottom: Color,
    /** Soft glow drawn behind content to keep the canvas from looking flat. */
    val glowPrimary: Color,
    val glowAccent: Color,
    /** Outer card surface. */
    val card: Color,
    val cardBorder: Color,
    /** A surface nested inside a card (rows, tiles, inputs). */
    val tile: Color,
    /** Unfilled part of a progress bar / segmented control. */
    val track: Color,
    /** Selected pills, primary buttons, the active nav item. */
    val forest: Color,
    val onForest: Color,
    /** Chart bars and positive accents. */
    val mint: Color,
    val mintSoft: Color,
    /** Highlight accent: the peak bar, the featured tile, the Add button. */
    val peach: Color,
    val peachSoft: Color,
    val onPeach: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val positive: Color,
    val negative: Color,
    val negativeSoft: Color,
    /** Tint for soft card shadows (only honoured on API 28+). */
    val shadow: Color,
)

private val LightPalette = ExpensePalette(
    isDark = false,
    backgroundTop = Color(0xFFF1F7F2),
    backgroundBottom = Color(0xFFE3EEE6),
    glowPrimary = Color(0xFFFFFFFF),
    glowAccent = Color(0xFFFBE3D3),
    card = Color(0xFFF7FBF8),
    cardBorder = Color(0xFFFFFFFF),
    tile = Color(0xFFFFFFFF),
    track = Color(0xFFE4EEE7),
    forest = Color(0xFF1E4D3B),
    onForest = Color(0xFFFFFFFF),
    mint = Color(0xFF8DC6A1),
    mintSoft = Color(0xFFDDEFE3),
    peach = Color(0xFFF5B795),
    peachSoft = Color(0xFFFDE5D7),
    onPeach = Color(0xFF5B2A12),
    textPrimary = Color(0xFF14201A),
    textSecondary = Color(0xFF66766C),
    textTertiary = Color(0xFF98A69D),
    positive = Color(0xFF2E8A57),
    negative = Color(0xFFCF5A43),
    negativeSoft = Color(0xFFFBE4DE),
    shadow = Color(0xFF1E4D3B),
)

private val DarkPalette = ExpensePalette(
    isDark = true,
    backgroundTop = Color(0xFF111B15),
    backgroundBottom = Color(0xFF0B120E),
    glowPrimary = Color(0xFF1C3326),
    glowAccent = Color(0xFF3A2A20),
    card = Color(0xFF17221B),
    cardBorder = Color(0x14FFFFFF),
    tile = Color(0xFF1F2C24),
    track = Color(0xFF26352C),
    forest = Color(0xFFA3D9B7),
    onForest = Color(0xFF0D2A1C),
    mint = Color(0xFF6DB68A),
    mintSoft = Color(0xFF1E3A2B),
    peach = Color(0xFFF2B08E),
    peachSoft = Color(0xFF3B2A21),
    onPeach = Color(0xFF3D1C0B),
    textPrimary = Color(0xFFE7F0EA),
    textSecondary = Color(0xFFA2B2A8),
    textTertiary = Color(0xFF718178),
    positive = Color(0xFF82D3A3),
    negative = Color(0xFFF28C74),
    negativeSoft = Color(0xFF3D221C),
    shadow = Color(0xFF000000),
)

private val AmoledPalette = DarkPalette.copy(
    backgroundTop = Color(0xFF000000),
    backgroundBottom = Color(0xFF000000),
    glowPrimary = Color(0xFF0C1A12),
    glowAccent = Color(0xFF1C130E),
    card = Color(0xFF0E1611),
    tile = Color(0xFF151F19),
    track = Color(0xFF1C2821),
)

private fun ExpensePalette.toColorScheme(): ColorScheme =
    if (isDark) {
        darkColorScheme(
            primary = forest,
            onPrimary = onForest,
            primaryContainer = mintSoft,
            onPrimaryContainer = textPrimary,
            secondary = mint,
            onSecondary = onForest,
            secondaryContainer = mintSoft,
            onSecondaryContainer = textPrimary,
            tertiary = peach,
            onTertiary = onPeach,
            tertiaryContainer = peachSoft,
            onTertiaryContainer = peach,
            error = negative,
            onError = Color(0xFF3D0D05),
            errorContainer = negativeSoft,
            onErrorContainer = negative,
            background = backgroundBottom,
            onBackground = textPrimary,
            surface = card,
            onSurface = textPrimary,
            surfaceVariant = track,
            onSurfaceVariant = textSecondary,
            surfaceTint = Color.Transparent,
            outline = textTertiary,
            outlineVariant = track,
            inverseSurface = textPrimary,
            inverseOnSurface = backgroundBottom,
            inversePrimary = Color(0xFF1E4D3B),
            surfaceBright = tile,
            surfaceDim = backgroundBottom,
            surfaceContainerLowest = backgroundBottom,
            surfaceContainerLow = card,
            surfaceContainer = card,
            surfaceContainerHigh = tile,
            surfaceContainerHighest = track,
        )
    } else {
        lightColorScheme(
            primary = forest,
            onPrimary = onForest,
            primaryContainer = mintSoft,
            onPrimaryContainer = forest,
            secondary = Color(0xFF4F8E69),
            onSecondary = Color.White,
            secondaryContainer = mintSoft,
            onSecondaryContainer = forest,
            tertiary = Color(0xFFC9784F),
            onTertiary = Color.White,
            tertiaryContainer = peachSoft,
            onTertiaryContainer = onPeach,
            error = negative,
            onError = Color.White,
            errorContainer = negativeSoft,
            onErrorContainer = Color(0xFF6E1E10),
            background = backgroundBottom,
            onBackground = textPrimary,
            surface = card,
            onSurface = textPrimary,
            surfaceVariant = track,
            onSurfaceVariant = textSecondary,
            surfaceTint = Color.Transparent,
            outline = Color(0xFFB9C7BE),
            outlineVariant = track,
            inverseSurface = Color(0xFF1C2A22),
            inverseOnSurface = Color(0xFFEFF6F1),
            inversePrimary = mint,
            surfaceBright = tile,
            surfaceDim = backgroundBottom,
            surfaceContainerLowest = tile,
            surfaceContainerLow = card,
            surfaceContainer = card,
            surfaceContainerHigh = tile,
            surfaceContainerHighest = track,
        )
    }

// ============================================================================
// Type: Plus Jakarta Sans — geometric, friendly, and its figures stay crisp at
// the large sizes the money amounts use.
// ============================================================================

val ExpenseFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold),
)

private fun style(weight: FontWeight, size: Int, line: Int, tracking: Double = 0.0) = TextStyle(
    fontFamily = ExpenseFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.sp,
)

private val ExpenseTypography = Typography(
    displayLarge = style(FontWeight.Bold, 52, 60, -1.2),
    displayMedium = style(FontWeight.Bold, 42, 50, -1.0),
    displaySmall = style(FontWeight.Bold, 34, 42, -0.8),
    headlineLarge = style(FontWeight.Bold, 30, 38, -0.6),
    headlineMedium = style(FontWeight.Bold, 26, 34, -0.5),
    headlineSmall = style(FontWeight.SemiBold, 22, 30, -0.3),
    titleLarge = style(FontWeight.SemiBold, 20, 28, -0.2),
    titleMedium = style(FontWeight.SemiBold, 16, 22, -0.1),
    titleSmall = style(FontWeight.SemiBold, 14, 20),
    bodyLarge = style(FontWeight.Normal, 16, 24),
    bodyMedium = style(FontWeight.Normal, 14, 20),
    bodySmall = style(FontWeight.Normal, 12, 16),
    labelLarge = style(FontWeight.SemiBold, 14, 20),
    labelMedium = style(FontWeight.Medium, 12, 16),
    labelSmall = style(FontWeight.Medium, 11, 14, 0.1),
)

private val ExpenseShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

private val LocalExpensePalette = staticCompositionLocalOf { LightPalette }

object ExpenseTheme {
    val palette: ExpensePalette
        @Composable
        @ReadOnlyComposable
        get() = LocalExpensePalette.current
}

/**
 * Re-themes everything inside the expense module. Light/dark follows whatever
 * the app theme already resolved to (it has its own Light/Dark/AMOLED/System
 * setting), so this only swaps the palette, never the mode.
 */
@Composable
fun ExpenseTheme(content: @Composable () -> Unit) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val palette = when {
        isDark && LocalIsAmoled.current -> AmoledPalette
        isDark -> DarkPalette
        else -> LightPalette
    }
    CompositionLocalProvider(LocalExpensePalette provides palette) {
        MaterialTheme(
            colorScheme = palette.toColorScheme(),
            typography = ExpenseTypography,
            shapes = ExpenseShapes,
            content = content,
        )
    }
}
