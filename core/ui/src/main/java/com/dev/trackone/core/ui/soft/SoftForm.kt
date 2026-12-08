package com.dev.trackone.core.ui.soft

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ============================================================================
// Form pieces shared by every module's add / edit screen.
// ============================================================================

/** Field title with an optional "Required" / "Optional" hint on the right. */
@Composable
fun SoftFieldLabel(text: String, hint: String? = null) {
    val p = SoftTheme.palette
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = p.textPrimary,
            modifier = Modifier.weight(1f),
        )
        if (hint != null) {
            Text(text = hint, style = MaterialTheme.typography.labelSmall, color = p.textTertiary)
        }
    }
}

@Composable
fun SoftErrorText(message: String) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        color = SoftTheme.palette.negative,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp),
    )
}

/** Soft filled field: no outline until focused, then a forest-green ring. */
@Composable
fun SoftTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    error: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null,
) {
    val p = SoftTheme.palette
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        when {
            error != null -> p.negative
            focused -> p.forest
            else -> p.cardBorder
        },
        label = "field_border",
    )
    val shape = RoundedCornerShape(18.dp)
    val textStyle = MaterialTheme.typography.bodyLarge.copy(color = p.textPrimary)

    Column(modifier = modifier.fillMaxWidth()) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            interactionSource = interaction,
            singleLine = singleLine,
            minLines = minLines,
            textStyle = textStyle,
            cursorBrush = SolidColor(p.forest),
            visualTransformation = visualTransformation,
            keyboardOptions = KeyboardOptions(
                capitalization = capitalization,
                keyboardType = keyboardType,
                imeAction = imeAction,
            ),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(p.tile)
                        .border(if (focused || error != null) 1.5.dp else 1.dp, borderColor, shape)
                        .padding(
                            start = 14.dp,
                            end = if (trailing != null) 4.dp else 14.dp,
                            top = if (trailing != null) 4.dp else 14.dp,
                            bottom = if (trailing != null) 4.dp else 14.dp,
                        ),
                    verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = if (focused) p.forest else p.textSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(text = placeholder, style = textStyle.copy(color = p.textTertiary))
                        }
                        inner()
                    }
                    if (trailing != null) trailing()
                }
            },
        )
        error?.let { SoftErrorText(it) }
    }
}

/** Tappable date row that opens a picker. */
@Composable
fun SoftDateField(
    text: String?,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.CalendarMonth,
    hint: String = "Tap to change",
    error: String? = null,
) {
    val p = SoftTheme.palette
    val shape = RoundedCornerShape(18.dp)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(p.tile)
                .border(if (error != null) 1.5.dp else 1.dp, if (error != null) p.negative else p.cardBorder, shape)
                .clickable(onClickLabel = "Choose date", onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconTile(
                icon = icon,
                tint = p.forest,
                background = p.mintSoft,
                size = 40.dp,
                iconSize = 20.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = text ?: placeholder,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (text != null) p.textPrimary else p.textTertiary,
                )
                Text(text = hint, style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = p.textSecondary,
            )
        }
        error?.let { SoftErrorText(it) }
    }
}

/** Selectable pill with a tinted icon; turns forest green when chosen. */
@Composable
fun SoftSelectChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    accent: Color = SoftTheme.palette.forest,
) {
    val p = SoftTheme.palette
    val bg by animateColorAsState(if (selected) p.forest else p.tile, label = "chip_bg")
    val fg by animateColorAsState(if (selected) p.onForest else p.textPrimary, label = "chip_fg")
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, if (selected) Color.Transparent else p.cardBorder, CircleShape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(
                start = if (icon != null) 5.dp else 14.dp,
                end = 14.dp,
                top = if (icon != null) 5.dp else 9.dp,
                bottom = if (icon != null) 5.dp else 9.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (selected) p.onForest.copy(alpha = 0.18f) else accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) p.onForest else accent,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = fg)
    }
}

/** Rounded search bar used at the top of list screens. */
@Composable
fun SoftSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onSearchDone: () -> Unit = {},
) {
    val p = SoftTheme.palette
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val textStyle = MaterialTheme.typography.bodyLarge.copy(color = p.textPrimary)

    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        interactionSource = interaction,
        singleLine = true,
        textStyle = textStyle,
        cursorBrush = SolidColor(p.forest),
        // The results are already live as you type, so the IME key has nothing
        // to submit — it just puts the keyboard away.
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearchDone() }),
        modifier = modifier.fillMaxWidth(),
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .softShadow(CircleShape, 8.dp)
                    .clip(CircleShape)
                    .background(p.tile)
                    .border(if (focused) 1.5.dp else 1.dp, if (focused) p.forest else p.cardBorder, CircleShape)
                    .padding(start = 18.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = if (focused) p.forest else p.textSecondary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(text = placeholder, style = textStyle.copy(color = p.textTertiary))
                    }
                    inner()
                }
                if (query.isNotEmpty()) {
                    CircleIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        // Clearing is "done searching", so it drops the caret too.
                        onClick = { onQueryChange(""); onSearchDone() },
                        size = 40.dp,
                        iconSize = 18.dp,
                        containerColor = p.track,
                        contentColor = p.textSecondary,
                        elevated = false,
                    )
                }
            }
        },
    )
}

/**
 * A card whose body folds away behind its header — for the optional parts of
 * a form, so the screen opens short.
 */
@Composable
fun SoftExpandableCard(
    title: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = SoftTheme.palette
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "expand_chevron")
    SoftCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(
                    onClickLabel = if (expanded) "Collapse $title" else "Expand $title",
                    onClick = onToggle,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconTile(icon = icon, tint = p.forest, background = p.mintSoft, size = 40.dp, iconSize = 20.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
                if (subtitle != null) {
                    Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                }
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(p.track),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = p.textSecondary,
                    modifier = Modifier.rotate(rotation),
                )
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column(modifier = Modifier.padding(top = 16.dp), content = content)
        }
    }
}

// ============================================================================
// Read-only pieces for detail screens.
// ============================================================================

/** Icon tile, label on the left, value on the right. */
@Composable
fun SoftDetailRow(
    icon: ImageVector,
    tint: Color,
    label: String,
    value: String,
    valueColor: Color = SoftTheme.palette.textPrimary,
) {
    val p = SoftTheme.palette
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconTile(
            icon = icon,
            tint = tint,
            background = tint.copy(alpha = if (p.isDark) 0.22f else 0.14f),
            size = 40.dp,
            iconSize = 20.dp,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = p.textSecondary,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = valueColor,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SoftDashedDivider(
    modifier: Modifier = Modifier,
    color: Color = SoftTheme.palette.textTertiary.copy(alpha = 0.35f),
    thickness: Dp = 1.dp,
    dashLength: Dp = 6.dp,
) {
    Canvas(modifier = modifier.fillMaxWidth().height(thickness)) {
        drawLine(
            color = color,
            start = Offset(0f, size.height / 2),
            end = Offset(size.width, size.height / 2),
            strokeWidth = thickness.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashLength.toPx(), dashLength.toPx()), 0f),
        )
    }
}

/** Small uppercase caption above a group of settings. */
@Composable
fun SoftSectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        letterSpacing = 1.2.sp,
        color = SoftTheme.palette.textTertiary,
        modifier = modifier,
    )
}

@Composable
fun softSwitchColors(): SwitchColors {
    val p = SoftTheme.palette
    return SwitchDefaults.colors(
        checkedThumbColor = p.onForest,
        checkedTrackColor = p.forest,
        uncheckedThumbColor = p.textTertiary,
        uncheckedTrackColor = p.track,
        uncheckedBorderColor = p.track,
    )
}

/**
 * Compact count tile for a row of three ("Active 12 / Soon 3 / Expired 1").
 * [highlighted] gives it the peach wash.
 */
@Composable
fun MiniStatTile(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    valueColor: Color = SoftTheme.palette.textPrimary,
) {
    val p = SoftTheme.palette
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                if (highlighted) {
                    Brush.linearGradient(
                        listOf(p.peachSoft, p.peach.copy(alpha = if (p.isDark) 0.35f else 0.75f)),
                    )
                } else {
                    SolidColor(p.tile)
                },
            )
            .border(1.dp, p.cardBorder, shape)
            .padding(14.dp),
    ) {
        IconTile(
            icon = icon,
            tint = p.textPrimary,
            background = if (highlighted) p.tile.copy(alpha = if (p.isDark) 0.25f else 0.7f) else p.track,
            size = 32.dp,
            iconSize = 17.dp,
        )
        Spacer(modifier = Modifier.height(12.dp))
        AutoSizeText(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = p.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Round tile with a name's first letter, tinted with a colour picked
 * deterministically from the name — so "Netflix" is always the same colour.
 */
@Composable
fun LetterAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    tint: Color = avatarColorFor(name),
    shape: Shape = RoundedCornerShape(16.dp),
    background: Color? = null,
) {
    val p = SoftTheme.palette
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(background ?: tint.copy(alpha = if (p.isDark) 0.24f else 0.17f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.trim().take(1).uppercase().ifBlank { "•" },
            style = if (size >= 64.dp) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = tint,
        )
    }
}

private val AvatarColors = listOf(
    Color(0xFF3F8A63),
    Color(0xFF6A9FC6),
    Color(0xFF9D86CC),
    Color(0xFFEE9A6C),
    Color(0xFFD685AE),
    Color(0xFF4FAEA2),
    Color(0xFFE2B24F),
    Color(0xFF7A8BD6),
)

fun avatarColorFor(name: String): Color =
    AvatarColors[Math.floorMod(name.trim().lowercase().hashCode(), AvatarColors.size)]

/**
 * A stored value with a copy button — and, for [secret] values, an eye toggle
 * that keeps it masked until asked, so a shoulder-surfer doesn't get it free.
 */
@Composable
fun SoftCopyField(
    icon: ImageVector,
    label: String,
    value: String,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
    secret: Boolean = false,
) {
    val p = SoftTheme.palette
    var revealed by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(p.tile)
            .border(1.dp, p.cardBorder, shape)
            .padding(start = 10.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTile(icon = icon, tint = p.forest, background = p.mintSoft, size = 38.dp, iconSize = 18.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = p.textSecondary)
            Text(
                text = if (secret && !revealed) "•".repeat(value.length.coerceIn(8, 16)) else value,
                style = MaterialTheme.typography.titleSmall,
                color = p.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (secret) {
            CircleIconButton(
                icon = if (revealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                contentDescription = if (revealed) "Hide $label" else "Show $label",
                onClick = { revealed = !revealed },
                size = 38.dp,
                iconSize = 18.dp,
                containerColor = p.track,
                contentColor = p.textSecondary,
                elevated = false,
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        CircleIconButton(
            icon = Icons.Rounded.ContentCopy,
            contentDescription = "Copy $label",
            onClick = onCopy,
            size = 38.dp,
            iconSize = 18.dp,
            containerColor = p.mintSoft,
            contentColor = p.forest,
            elevated = false,
        )
    }
}
