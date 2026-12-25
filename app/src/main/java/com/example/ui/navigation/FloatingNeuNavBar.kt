package com.example.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppTab
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.neumorphicInset
import com.example.ui.theme.neumorphicRaised

data class FloatingNavItem(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

data class TabShortcut(
    val label: String,
    val icon: ImageVector,
    val onSelect: () -> Unit
)

/**
 * Floating translucent neumorphic pill bottom navigation bar supporting:
 * - Floating frosted pill styling over scrolling edge-to-edge content
 * - Shrinks/tucks on scroll-down, reveals on scroll-up
 * - Animated spring bounce icons
 * - Light haptics on tap and long-press
 * - Numeric count badge on Favorites (only when > 0)
 * - Tap-to-top reselection callback
 * - Long-press shortcut popovers (with TalkBack customActions)
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FloatingNeuNavBar(
    items: List<FloatingNavItem>,
    selectedTab: AppTab,
    isBarVisible: Boolean,
    favoriteCount: Int,
    shortcutsForTab: (AppTab) -> List<TabShortcut>,
    onSelectTab: (AppTab) -> Unit,
    onReselectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()
    val haptics = LocalHapticFeedback.current

    val offsetY by animateDpAsState(
        targetValue = if (isBarVisible) 0.dp else 104.dp,
        animationSpec = if (reduceMotion) {
            tween(0)
        } else {
            spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
        },
        label = "floating_bar_offset"
    )
    val barScale by animateFloatAsState(
        targetValue = if (isBarVisible) 1f else 0.90f,
        animationSpec = if (reduceMotion) tween(0) else tween(220),
        label = "floating_bar_scale"
    )
    val barAlpha by animateFloatAsState(
        targetValue = if (isBarVisible) 1f else 0f,
        animationSpec = if (reduceMotion) tween(0) else tween(180),
        label = "floating_bar_alpha"
    )

    val isDark = NeuTheme.colors.isDark
    val pillSurface = if (isDark) {
        Color(0xFF16221A).copy(alpha = 0.96f)
    } else {
        Color.White.copy(alpha = 0.97f)
    }
    val pillBorder = if (isDark) {
        Color.White.copy(alpha = 0.10f)
    } else {
        Color(0xFFD5E1D2)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .offset(y = offsetY)
            .scale(barScale)
            .alpha(barAlpha),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .neumorphicRaised(
                    cornerRadius = 26.dp,
                    offset = 5.dp,
                    blurRadius = 16.dp,
                    surfaceColor = pillSurface
                )
                .clip(RoundedCornerShape(26.dp))
                .background(pillSurface)
                .border(
                    width = 0.85.dp,
                    color = pillBorder,
                    shape = RoundedCornerShape(26.dp)
                )
                .padding(horizontal = 5.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = selectedTab == item.tab
                val shortcuts = shortcutsForTab(item.tab)
                val badgeCount = if (item.tab == AppTab.FAVORITES) favoriteCount else 0
                val labelText = stringResource(item.labelRes)
                var menuExpanded by remember { mutableStateOf(false) }
                var bounceTrigger by remember { mutableIntStateOf(0) }
                val iconScale = remember { Animatable(1f) }

                LaunchedEffect(bounceTrigger) {
                    if (bounceTrigger > 0 && !reduceMotion) {
                        iconScale.snapTo(0.84f)
                        iconScale.animateTo(
                            targetValue = 1.16f,
                            animationSpec = tween(durationMillis = 110)
                        )
                        iconScale.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                }

                val tintColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        Color.White
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = tween(if (reduceMotion) 0 else 180),
                    label = "tab_tint_${item.tab.name}"
                )

                Box(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .then(
                                if (isSelected) {
                                    Modifier.background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color(0xFF147D33),
                                                NeuTheme.colors.brandStart,
                                                NeuTheme.colors.brandEnd
                                            )
                                        )
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .semantics {
                                role = Role.Tab
                                selected = isSelected
                                contentDescription = if (badgeCount > 0) {
                                    "$labelText, $badgeCount saved"
                                } else {
                                    labelText
                                }
                                if (shortcuts.isNotEmpty()) {
                                    customActions = shortcuts.map { sc ->
                                        CustomAccessibilityAction(sc.label) {
                                            sc.onSelect()
                                            true
                                        }
                                    }
                                }
                            }
                            .combinedClickable(
                                onClick = {
                                    haptics.lightTap()
                                    bounceTrigger++
                                    if (isSelected) {
                                        onReselectTab(item.tab)
                                    } else {
                                        onSelectTab(item.tab)
                                    }
                                },
                                onLongClick = if (shortcuts.isNotEmpty()) {
                                    {
                                        haptics.shortcutPress()
                                        menuExpanded = true
                                    }
                                } else {
                                    null
                                }
                            )
                            .testTag(item.testTag),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = null,
                                    tint = tintColor,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .scale(iconScale.value)
                                )
                                if (badgeCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .offset(x = 8.dp, y = (-4).dp)
                                            .border(1.dp, NeuTheme.colors.surface, CircleShape)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondary)
                                            .padding(horizontal = 4.5.dp, vertical = 1.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                lineHeight = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            Text(
                                text = labelText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 0.1.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = tintColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Long-press neumorphic shortcuts popover
                    if (shortcuts.isNotEmpty()) {
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            shape = RoundedCornerShape(18.dp),
                            containerColor = NeuTheme.colors.surface
                        ) {
                            shortcuts.forEach { shortcut ->
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = shortcut.icon,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = shortcut.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    },
                                    onClick = {
                                        haptics.lightTap()
                                        menuExpanded = false
                                        shortcut.onSelect()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
