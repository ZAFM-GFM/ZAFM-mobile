package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zafm.worship.R
import com.example.ui.navigation.lightTap
import com.example.ui.navigation.rememberReduceMotion
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.neuPressScale
import com.example.ui.theme.neumorphicCircleRaised
import com.example.ui.theme.neumorphicInset
import com.example.ui.theme.neumorphicRaised

/**
 * Clean, photo-free sanctuary editorial top header shared across primary screens.
 * Sits seamlessly on the app canvas with refined serif typography, sculpted neumorphic
 * icon buttons, whisper-soft ambient lighting, and a fine bottom hairline rule.
 */
@Composable
fun EditorialSubScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    backTestTag: String? = null,
    showBottomRule: Boolean = true,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    belowBar: (@Composable ColumnScope.() -> Unit)? = null
) {
    val haptics = LocalHapticFeedback.current
    val isDark = NeuTheme.colors.isDark
    val surface = NeuTheme.colors.surface
    val accentGold = if (isDark) NeuTheme.colors.goldHighlight else MaterialTheme.colorScheme.secondary
    val accentEmerald = MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(surface)
            .drawBehind {
                // Soft, borderless ambient glow in upper-right corner for quiet depth
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentEmerald.copy(alpha = if (isDark) 0.11f else 0.055f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.92f, 0f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.92f, 0f)
                )
            }
            .windowInsetsPadding(WindowInsets.statusBars),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .padding(top = 8.dp, bottom = if (belowBar != null) 14.dp else 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (onBack != null) 10.dp else 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    EditorialIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.navigate_back),
                        onClick = {
                            haptics.lightTap()
                            onBack()
                        },
                        testTag = backTestTag
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    if (!eyebrow.isNullOrBlank()) {
                        Text(
                            text = eyebrow.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.4.sp
                            ),
                            color = accentGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 25.sp,
                            lineHeight = 29.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = LoraFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 12.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (trailing != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(0.dp),
                        content = trailing
                    )
                }
            }

            if (belowBar != null) {
                Spacer(modifier = Modifier.height(12.dp))
                belowBar()
            }
        }

        if (showBottomRule) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                accentEmerald.copy(alpha = if (isDark) 0.30f else 0.17f),
                                accentGold.copy(alpha = if (isDark) 0.32f else 0.26f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}

/**
 * Circular sculpted neumorphic action button with guaranteed 48.dp touch target
 * and spring press-scale feedback.
 */
@Composable
fun EditorialIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    testTag: String? = null
) {
    val isDark = NeuTheme.colors.isDark
    val interactionSource = remember { MutableInteractionSource() }
    val tint by animateColorAsState(
        targetValue = if (isActive) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(160),
        label = "editorial_icon_tint"
    )
    val activeBg by animateColorAsState(
        targetValue = if (isActive) MaterialTheme.colorScheme.primary else NeuTheme.colors.surface,
        animationSpec = tween(180),
        label = "editorial_icon_bg"
    )

    IconButton(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = (if (testTag != null) modifier.testTag(testTag) else modifier)
            .neuPressScale(interactionSource, pressedScale = 0.91f)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .then(
                    if (isActive) {
                        Modifier
                            .neumorphicCircleRaised(
                                offset = 2.5.dp,
                                blurRadius = 6.dp,
                                surfaceColor = activeBg
                            )
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF168A39),
                                        NeuTheme.colors.brandEnd
                                    )
                                )
                            )
                            .border(
                                width = 0.8.dp,
                                color = NeuTheme.colors.goldHighlight.copy(alpha = 0.45f),
                                shape = CircleShape
                            )
                    } else {
                        Modifier
                            .neumorphicCircleRaised(
                                offset = if (isDark) 2.5.dp else 3.dp,
                                blurRadius = if (isDark) 6.dp else 7.dp
                            )
                            .clip(CircleShape)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

/**
 * Understated sculpted editorial badge pill (e.g., "66 Books", "4 saved", "Local View").
 */
@Composable
fun EditorialBadgePill(
    text: String,
    modifier: Modifier = Modifier,
    goldTone: Boolean = false
) {
    val isDark = NeuTheme.colors.isDark
    val bg = when {
        goldTone && isDark -> NeuTheme.colors.goldHighlight.copy(alpha = 0.14f)
        goldTone -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
        isDark -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
        else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    }
    val border = when {
        goldTone && isDark -> NeuTheme.colors.goldHighlight.copy(alpha = 0.34f)
        goldTone -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f)
        isDark -> MaterialTheme.colorScheme.primary.copy(alpha = 0.34f)
        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
    }
    val fg = when {
        goldTone && isDark -> NeuTheme.colors.goldHighlight
        goldTone -> MaterialTheme.colorScheme.onSecondaryContainer
        isDark -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    Box(
        modifier = modifier
            .neumorphicInset(
                cornerRadius = 999.dp,
                surfaceColor = bg
            )
            .clip(RoundedCornerShape(999.dp))
            .border(0.8.dp, border, RoundedCornerShape(999.dp))
            .padding(horizontal = 11.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp
            ),
            color = fg,
            maxLines = 1
        )
    }
}

/**
 * Recessed neumorphic segmented pill track with a fluid spring-sliding emerald indicator.
 */
@Composable
fun <T> EditorialSegmentedTabs(
    items: List<T>,
    selectedItem: T,
    labelFor: (T) -> String,
    testTagFor: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()
    val gold = NeuTheme.colors.goldHighlight
    val selectedIndex = items.indexOf(selectedItem).coerceAtLeast(0)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .neumorphicInset(cornerRadius = 16.dp)
            .padding(4.dp)
    ) {
        val count = items.size.coerceAtLeast(1)
        val slotWidth = maxWidth / count
        val indicatorOffsetX by animateDpAsState(
            targetValue = slotWidth * selectedIndex,
            animationSpec = if (reduceMotion) {
                tween(0)
            } else {
                spring(
                    dampingRatio = 0.80f,
                    stiffness = Spring.StiffnessMediumLow
                )
            },
            label = "editorial_seg_indicator_x"
        )

        // Sliding sculpted emerald active pill
        Box(
            modifier = Modifier
                .offset(x = indicatorOffsetX)
                .width(slotWidth)
                .height(48.dp)
                .padding(horizontal = 1.dp)
                .neumorphicRaised(
                    cornerRadius = 12.dp,
                    offset = 2.dp,
                    blurRadius = 6.dp,
                    surfaceColor = NeuTheme.colors.brandStart
                )
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF168A39),
                            NeuTheme.colors.brandStart,
                            NeuTheme.colors.brandEnd
                        )
                    )
                )
                .border(
                    width = 0.8.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            gold.copy(alpha = 0.55f),
                            Color.White.copy(alpha = 0.10f)
                        )
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            items.forEach { item ->
                val isSelected = item == selectedItem
                val interactionSource = remember { MutableInteractionSource() }
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        Color.White
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = tween(if (reduceMotion) 0 else 180),
                    label = "seg_tab_fg"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .neuPressScale(interactionSource, pressedScale = 0.96f)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onSelect(item) }
                        )
                        .testTag(testTagFor(item)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelFor(item),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        ),
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
