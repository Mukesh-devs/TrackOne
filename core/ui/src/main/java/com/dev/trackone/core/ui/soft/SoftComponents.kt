package com.dev.trackone.core.ui.soft

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dev.trackone.core.common.util.CurrencyUtils
import java.util.Locale
import kotlin.math.abs

// ============================================================================
// Canvas & cards
// ============================================================================

/**
 * Full-screen backdrop: a soft mint wash with two out-of-focus glows, so the
 * frosted cards on top have something to sit on.
 */
@Composable
fun SoftBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val p = SoftTheme.palette
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(Brush.verticalGradient(listOf(p.backgroundTop, p.backgroundBottom)))
                val topGlow = Offset(size.width * 0.92f, size.height * 0.06f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(p.glowPrimary.copy(alpha = 0.9f), Color.Transparent),
                        center = topGlow,
                        radius = size.width * 0.8f,
                    ),
                    radius = size.width * 0.8f,
                    center = topGlow,
                )
                val sideGlow = Offset(size.width * 0.05f, size.height * 0.58f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(p.glowAccent.copy(alpha = 0.55f), Color.Transparent),
                        center = sideGlow,
                        radius = size.width * 0.7f,
                    ),
                    radius = size.width * 0.7f,
                    center = sideGlow,
                )
            },
        content = content,
    )
}

/**
 * Soft, green-tinted shadow. Coloured shadows only exist on API 28+; older
 * devices would draw a heavy grey one, so they get a barely-there lift instead.
 */
@Composable
fun Modifier.softShadow(shape: Shape, elevation: Dp = 16.dp): Modifier {
    val p = SoftTheme.palette
    if (p.isDark) return this
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = p.shadow.copy(alpha = 0.10f),
            spotColor = p.shadow.copy(alpha = 0.16f),
        )
    } else {
        shadow(elevation = 2.dp, shape = shape, clip = false)
    }
}

/** The frosted outer card every section sits in. */
@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    color: Color = SoftTheme.palette.card,
    brush: Brush? = null,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = SoftTheme.palette
    val base = modifier
        .softShadow(shape)
        .clip(shape)
        .then(if (brush != null) Modifier.background(brush) else Modifier.background(color))
        .border(1.dp, p.cardBorder, shape)
    Column(
        modifier = (if (onClick != null) base.clickable(onClick = onClick) else base)
            .padding(contentPadding),
        content = content,
    )
}

// ============================================================================
// Buttons & headers
// ============================================================================

@Composable
fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    iconSize: Dp = 22.dp,
    containerColor: Color = SoftTheme.palette.tile,
    contentColor: Color = SoftTheme.palette.textPrimary,
    elevated: Boolean = true,
    badge: (@Composable BoxScope.() -> Unit)? = null,
) {
    val p = SoftTheme.palette
    Box(modifier = modifier) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = containerColor,
            contentColor = contentColor,
            border = if (containerColor == p.tile) BorderStroke(1.dp, p.cardBorder) else null,
            modifier = Modifier
                .size(size)
                .then(if (elevated) Modifier.softShadow(CircleShape, 10.dp) else Modifier),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = contentColor,
                    modifier = Modifier.size(iconSize),
                )
            }
        }
        if (badge != null) {
            Box(modifier = Modifier.align(Alignment.TopEnd)) { badge() }
        }
    }
}

/**
 * Screen header.
 *
 * With [onBack] it is the pushed-screen layout from the reference: round back
 * button, centred title, optional round action on the right. Without it, it is
 * a tab root: a large left-aligned title and trailing actions.
 */
@Composable
fun SoftTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val p = SoftTheme.palette
    if (onBack != null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 10.dp),
        ) {
            CircleIconButton(
                icon = Icons.Rounded.ChevronLeft,
                contentDescription = "Back",
                onClick = onBack,
                iconSize = 26.dp,
                modifier = Modifier.align(Alignment.CenterStart),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 58.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = p.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                leading()
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = p.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
    }
}

/** Full-width primary action: the dark-green pill. */
@Composable
fun PrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    containerColor: Color = SoftTheme.palette.forest,
    contentColor: Color = SoftTheme.palette.onForest,
    height: Dp = 56.dp,
) {
    Surface(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = CircleShape,
        color = if (enabled) containerColor else containerColor.copy(alpha = 0.5f),
        contentColor = contentColor,
        modifier = modifier
            .height(height)
            .softShadow(CircleShape, 12.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            if (loading) {
                CircularProgressIndicator(
                    color = contentColor,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
            } else if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = if (height < 52.dp) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium,
                color = contentColor,
            )
        }
    }
}

// ============================================================================
// Selection controls
// ============================================================================

/**
 * A row of pills; the selected one turns solid forest green. With
 * [fillWidth] off the pills keep their natural width and the row scrolls
 * sideways — for an open-ended list such as user-made categories.
 */
@Composable
fun <T> PillTabs(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    fillWidth: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val p = SoftTheme.palette
    Row(
        modifier = modifier
            .then(
                if (fillWidth) Modifier.fillMaxWidth() else Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            )
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val bg by animateColorAsState(if (isSelected) p.forest else p.tile, label = "pill_bg")
            val fg by animateColorAsState(if (isSelected) p.onForest else p.textPrimary, label = "pill_fg")
            Surface(
                onClick = { onSelect(option) },
                shape = CircleShape,
                color = bg,
                border = if (isSelected) null else BorderStroke(1.dp, p.cardBorder),
                modifier = Modifier
                    .then(if (fillWidth) Modifier.weight(1f) else Modifier)
                    .height(44.dp)
                    .semantics { this.selected = isSelected },
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = label(option),
                        style = MaterialTheme.typography.labelLarge,
                        color = fg,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * Track with a sliding thumb (the reference's "Daily / Weekly / Monthly").
 * Defaults to a white thumb; pass forest colours for a stronger switch.
 */
@Composable
fun <T> SegmentedTabs(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 46.dp,
    thumbColor: Color = SoftTheme.palette.tile,
    selectedTextColor: Color = SoftTheme.palette.textPrimary,
    trackColor: Color = SoftTheme.palette.track,
) {
    val p = SoftTheme.palette
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(trackColor)
            .padding(4.dp),
    ) {
        val itemWidth = maxWidth / options.size.coerceAtLeast(1)
        val index = options.indexOf(selected).coerceAtLeast(0)
        val thumbOffset by animateDpAsState(
            targetValue = itemWidth * index,
            animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
            label = "segment_thumb",
        )
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .width(itemWidth)
                .fillMaxHeight()
                .softShadow(CircleShape, 6.dp)
                .clip(CircleShape)
                .background(thumbColor),
        )
        Row(modifier = Modifier.fillMaxSize()) {
            options.forEach { option ->
                val isSelected = option == selected
                val fg by animateColorAsState(
                    if (isSelected) selectedTextColor else p.textSecondary,
                    label = "segment_fg",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                        ) { onSelect(option) }
                        .semantics { this.selected = isSelected },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label(option),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

// ============================================================================
// Small building blocks
// ============================================================================

@Composable
fun IconTile(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    background: Color = tint.copy(alpha = 0.16f),
    size: Dp = 44.dp,
    iconSize: Dp = size * 0.5f,
    shape: Shape = CircleShape,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

enum class ChipTone { Positive, Negative, Neutral, Accent }

/** Small rounded label, e.g. "↗ +9.6%" or a payment mode. */
@Composable
fun ToneChip(
    text: String,
    modifier: Modifier = Modifier,
    tone: ChipTone = ChipTone.Neutral,
    icon: ImageVector? = null,
    filled: Boolean = false,
) {
    val p = SoftTheme.palette
    val (bg, fg) = when (tone) {
        ChipTone.Positive ->
            if (filled) (if (p.isDark) p.mint else Color(0xFF4E9E72)) to (if (p.isDark) p.onForest else Color.White)
            else p.mintSoft to p.positive
        ChipTone.Negative ->
            if (filled) p.negative to Color.White else p.negativeSoft to p.negative
        ChipTone.Accent ->
            if (filled) p.peach to p.onPeach else p.peachSoft to (if (p.isDark) p.peach else Color(0xFFA95A33))
        ChipTone.Neutral ->
            if (filled) p.forest to p.onForest else p.track to p.textSecondary
    }
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .padding(start = if (icon != null) 8.dp else 10.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            maxLines = 1,
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val p = SoftTheme.palette
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = p.textPrimary,
            modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onAction != null) {
            Surface(
                onClick = onAction,
                shape = CircleShape,
                color = p.tile,
                border = BorderStroke(1.dp, p.cardBorder),
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = p.forest,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                )
            }
        }
    }
}

/** "This week ₹87,320" with a rounded bar under it. */
@Composable
fun ComparisonBar(
    label: String,
    value: String,
    fraction: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val p = SoftTheme.palette
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "comparison_bar",
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = p.textSecondary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = p.textPrimary,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(p.track),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

/**
 * KPI tile from the reference's 2×2 grid. [highlighted] gives it the warm
 * peach wash used for the one number that matters most on the screen.
 */
@Composable
fun StatTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    valueColor: Color = SoftTheme.palette.textPrimary,
    caption: String? = null,
) {
    val p = SoftTheme.palette
    val shape = RoundedCornerShape(24.dp)
    val brush = if (highlighted) {
        Brush.linearGradient(listOf(p.peachSoft, p.peach.copy(alpha = if (p.isDark) 0.35f else 0.75f)))
    } else {
        Brush.linearGradient(listOf(p.tile, p.tile))
    }
    Column(
        modifier = modifier
            .clip(shape)
            .background(brush)
            .border(1.dp, p.cardBorder, shape)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(
                icon = icon,
                tint = p.textPrimary,
                background = if (highlighted) p.tile.copy(alpha = if (p.isDark) 0.25f else 0.7f) else p.track,
                size = 34.dp,
                iconSize = 18.dp,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = p.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        AutoSizeText(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
        )
        if (caption != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = p.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Single-line text that steps its size down until it fits (long amounts). */
@Composable
fun AutoSizeText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    minFontSize: TextUnit = 12.sp,
) {
    var scaled by remember(text, style) { mutableStateOf(style) }
    var ready by remember(text, style) { mutableStateOf(false) }
    Text(
        text = text,
        style = scaled,
        color = color,
        maxLines = 1,
        softWrap = false,
        modifier = modifier.drawWithContent { if (ready) drawContent() },
        onTextLayout = { result ->
            if (result.didOverflowWidth && scaled.fontSize > minFontSize) {
                scaled = scaled.copy(fontSize = scaled.fontSize * 0.9f)
            } else {
                ready = true
            }
        },
    )
}

@Composable
fun SoftEmptyState(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val p = SoftTheme.palette
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IconTile(
            icon = icon,
            tint = p.forest,
            background = p.mintSoft,
            size = 72.dp,
            iconSize = 32.dp,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = p.textPrimary,
            textAlign = TextAlign.Center,
        )
        if (subtitle != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = p.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

// ============================================================================
// Trend bar chart
// ============================================================================

@Immutable
data class BarDatum(val label: String, val value: Double)

/**
 * Pill-shaped bars. The selected bar (the peak, until the user taps another)
 * turns peach with diagonal hatching and shows its value in a bubble above.
 */
@Composable
fun TrendBarChart(
    bars: List<BarDatum>,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 150.dp,
    valueLabel: (Double) -> String = ::compactAmount,
) {
    val p = SoftTheme.palette
    val peakIndex = remember(bars) { bars.indices.maxByOrNull { bars[it].value }?.takeIf { bars[it].value > 0 } ?: -1 }
    var selected by remember(bars) { mutableIntStateOf(peakIndex) }
    val maxValue = remember(bars) { bars.maxOfOrNull { it.value }?.takeIf { it > 0 } ?: 1.0 }

    val grow = remember(bars) { Animatable(0f) }
    LaunchedEffect(bars) { grow.animateTo(1f, tween(750, easing = FastOutSlowInEasing)) }

    val minBar = 10.dp
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(chartHeight + 64.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        bars.forEachIndexed { index, bar ->
            val isSelected = index == selected
            val fraction = (bar.value / maxValue).toFloat().coerceIn(0f, 1f)
            val barHeight = minBar + (chartHeight - minBar) * fraction * grow.value
            val description = "${bar.label}: ${valueLabel(bar.value)}"
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { selected = index }
                    .semantics(mergeDescendants = true) { contentDescription = description },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .bubblePlacement(isFirst = index == 0, isLast = index == bars.lastIndex)
                            .clip(CircleShape)
                            .background(p.peachSoft)
                            .border(1.dp, p.peach.copy(alpha = 0.6f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = valueLabel(bar.value),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (p.isDark) p.peach else p.onPeach,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.64f)
                        .widthIn(max = 36.dp)
                        .height(barHeight)
                        .clip(CircleShape)
                        .drawBehind {
                            when {
                                bar.value <= 0.0 -> drawRect(p.track)
                                isSelected -> {
                                    drawRect(Brush.verticalGradient(listOf(p.peachSoft, p.peach)))
                                    val step = 7.dp.toPx()
                                    val stroke = 2.dp.toPx()
                                    var x = -size.height
                                    while (x < size.width) {
                                        drawLine(
                                            color = Color.White.copy(alpha = if (p.isDark) 0.18f else 0.45f),
                                            start = Offset(x, size.height),
                                            end = Offset(x + size.height, 0f),
                                            strokeWidth = stroke,
                                        )
                                        x += step
                                    }
                                }
                                else -> drawRect(
                                    Brush.verticalGradient(listOf(p.mint.copy(alpha = 0.7f), p.mint)),
                                )
                            }
                            // The small highlight dot at the top of each bar.
                            if (bar.value > 0.0 && size.height > size.width) {
                                drawCircle(
                                    color = Color.White.copy(alpha = if (p.isDark) 0.35f else 0.8f),
                                    radius = 2.dp.toPx(),
                                    center = Offset(size.width / 2f, size.width / 2f),
                                )
                            }
                        },
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = bar.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) p.textPrimary else p.textTertiary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Visible,
                )
            }
        }
    }
}

/**
 * Centres the value bubble over its bar, but when the bubble is wider than the
 * bar's slot it is pushed inwards at the first and last bar so it never pokes
 * out past the chart's edge (12 narrow slots in the Year view).
 */
private fun Modifier.bubblePlacement(isFirst: Boolean, isLast: Boolean): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(Constraints())
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else placeable.width
        var x = (width - placeable.width) / 2
        if (isFirst) x = maxOf(x, 0)
        if (isLast) x = minOf(x, width - placeable.width)
        layout(width, placeable.height) { placeable.place(x, 0) }
    }

// ============================================================================
// Floating navigation
// ============================================================================

data class SoftNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String,
    /** The peach call-to-action circle (Add). */
    val accent: Boolean = false,
)

/** The compact white pill floating above the content, as in the reference. */
@Composable
fun SoftFloatingNav(
    items: List<SoftNavItem>,
    selectedRoute: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = SoftTheme.palette
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(bottom = 14.dp)
            .softShadow(CircleShape, 22.dp)
            .clip(CircleShape)
            .background(p.tile)
            .border(1.dp, p.cardBorder, CircleShape)
            .padding(7.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            val isSelected = item.route == selectedRoute
            val bg by animateColorAsState(
                when {
                    isSelected -> p.forest
                    item.accent -> p.peachSoft
                    else -> Color.Transparent
                },
                label = "nav_bg",
            )
            val fg by animateColorAsState(
                when {
                    isSelected -> p.onForest
                    item.accent -> if (p.isDark) p.peach else p.onPeach
                    else -> p.textSecondary
                },
                label = "nav_fg",
            )
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(bg)
                    .clickable(role = Role.Tab) { onSelect(item.route) }
                    .semantics {
                        contentDescription = item.label
                        this.selected = isSelected
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(if (item.accent) 26.dp else 23.dp),
                )
            }
        }
    }
}

// ============================================================================
// Formatting
// ============================================================================

/** "₹1,250" for whole amounts, "₹1,250.50" otherwise — the ".00" is just noise. */
fun formatMoney(amount: Double): String =
    CurrencyUtils.formatAmount(amount).removeSuffix(".00")

/** "+₹1,250" / "−₹1,250" — the sign never relies on colour alone. */
fun signedMoney(amount: Double, isIncome: Boolean): String =
    (if (isIncome) "+" else "−") + formatMoney(abs(amount))

/** Short form for chart bubbles: ₹950, ₹12.8K, ₹4.2L, ₹1.1Cr. */
fun compactAmount(value: Double): String {
    val symbol = CurrencyUtils.getCurrencySymbol()
    val a = abs(value)
    val sign = if (value < 0) "−" else ""
    fun fmt(x: Double): String =
        if (x >= 100 || x % 1.0 == 0.0) String.format(Locale.US, "%.0f", x)
        else String.format(Locale.US, "%.1f", x).removeSuffix(".0")
    val body = when {
        a >= 1e7 -> fmt(a / 1e7) + "Cr"
        a >= 1e5 -> fmt(a / 1e5) + "L"
        a >= 1e3 -> fmt(a / 1e3) + "K"
        else -> fmt(a)
    }
    return sign + symbol + body
}
