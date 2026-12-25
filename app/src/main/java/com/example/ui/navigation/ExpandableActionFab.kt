package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.neumorphicCircleRaised
import com.example.ui.theme.neumorphicRaised

/**
 * Morphing neumorphic FAB that expands smoothly into quick worship actions:
 * Jump to Page #, Search Hymns, and Random Hymn.
 */
@Composable
fun ExpandableActionFab(
    expanded: Boolean,
    onToggle: () -> Unit,
    onDismiss: () -> Unit,
    onJumpToPage: () -> Unit,
    onSearch: () -> Unit,
    onRandomHymn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()
    val haptics = LocalHapticFeedback.current

    if (expanded) {
        BackHandler(onBack = onDismiss)
    }

    val iconRotation by animateFloatAsState(
        targetValue = if (expanded) 45f else 0f,
        animationSpec = if (reduceMotion) {
            tween(0)
        } else {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        },
        label = "fab_rotation"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AnimatedVisibility(
            visible = expanded,
            enter = if (reduceMotion) {
                fadeIn(tween(0))
            } else {
                fadeIn(tween(180)) +
                    slideInVertically(tween(220)) { it / 2 } +
                    scaleIn(tween(220), initialScale = 0.85f)
            },
            exit = if (reduceMotion) {
                fadeOut(tween(0))
            } else {
                fadeOut(tween(150)) +
                    slideOutVertically(tween(160)) { it / 2 } +
                    scaleOut(tween(160), targetScale = 0.88f)
            }
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FabMenuItem(
                    label = "Random Hymn",
                    icon = Icons.Filled.Shuffle,
                    testTag = "fab_action_random",
                    onClick = {
                        haptics.lightTap()
                        onDismiss()
                        onRandomHymn()
                    }
                )
                FabMenuItem(
                    label = "Search Hymns",
                    icon = Icons.Filled.Search,
                    testTag = "fab_action_search",
                    onClick = {
                        haptics.lightTap()
                        onDismiss()
                        onSearch()
                    }
                )
                FabMenuItem(
                    label = "Jump to Page #",
                    icon = Icons.Filled.Dialpad,
                    testTag = "fab_action_jump",
                    highlighted = true,
                    onClick = {
                        haptics.lightTap()
                        onDismiss()
                        onJumpToPage()
                    }
                )
            }
        }

        // Main circular morphing trigger
        Box(
            modifier = Modifier
                .size(56.dp)
                .neumorphicCircleRaised(offset = 5.dp, blurRadius = 12.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            NeuTheme.colors.brandStart,
                            NeuTheme.colors.brandEnd
                        )
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    haptics.lightTap()
                    onToggle()
                }
                .semantics {
                    contentDescription = if (expanded) "Close quick actions menu" else "Open quick actions menu"
                }
                .testTag("jump_to_page_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .size(26.dp)
                    .rotate(iconRotation)
            )
        }
    }
}

@Composable
private fun FabMenuItem(
    label: String,
    icon: ImageVector,
    testTag: String,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .height(48.dp)
            .neumorphicRaised(
                cornerRadius = 16.dp,
                offset = 4.dp,
                blurRadius = 9.dp
            )
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (highlighted) {
                    Brush.linearGradient(
                        colors = listOf(
                            NeuTheme.colors.brandStart,
                            NeuTheme.colors.brandEnd
                        )
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(Color.Transparent, Color.Transparent)
                    )
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (highlighted) NeuTheme.colors.goldHighlight else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = if (highlighted) Color.White else MaterialTheme.colorScheme.onSurface
        )
    }
}
