package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowUp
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
import androidx.compose.ui.draw.shadow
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
import com.zafm.worship.R
import com.example.ui.AppTab
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.neuPressScale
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
 * Top-notch emerald-and-gold floating glassmorphic navigation pill featuring:
 * - Fluid spring-animated sliding active pill indicator across all 5 destinations
 * - Intelligent auto-hide on downward scroll with instant peek restore pill
 * - Subtle gold active indicator shimmer dot & hairline rim
 * - Spring bounce icon micro-interactions + light haptics
 * - Long-press shortcut menus with TalkBack customActions
 * - Full edge-to-edge WindowInsets.navigationBars protection & 48.dp+ touch targets
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FloatingNeuNavBar(
    items: List<FloatingNavItem>,
    selectedTab: AppTab,
    isBarVisible: Boolean,
    settingsBadgeCount: Int,
    shortcutsForTab: (AppTab) -> List<TabShortcut>,
    onSelectTab: (AppTab) -> Unit,
    onReselectTab: (AppTab) -> Unit,
    onRevealBar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotion()
    val haptics = LocalHapticFeedback.current
    val gold = NeuTheme.colors.goldHighlight
    val isDark = NeuTheme.colors.isDark

    val offsetY by animateDpAsState(
        targetValue = if (isBarVisible) 0.dp else 108.dp,
        animationSpec = if (reduceMotion) {
            tween(0)
        } else {
            spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
        },
        label = "floating_bar_offset"
    )
    val barScale by animateFloatAsState(
        targetValue = if (isBarVisible) 1f else 0.92f,
        animationSpec = if (reduceMotion) tween(0) else tween(220),
        label = "floating_bar_scale"
    )
    val barAlpha by animateFloatAsState(
        targetValue = if (isBarVisible) 1f else 0f,
        animationSpec = if (reduceMotion) tween(0) else tween(180),
        label = "floating_bar_alpha"
    )

    val pillSurface = if (isDark) {
        Color(0xFF0E1E15).copy(alpha = 0.94f)
    } else {
        Color(0xFFFCFDFB).copy(alpha = 0.96f)
    }
    val pillBorderBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                gold.copy(alpha = 0.36f),
                Color.White.copy(alpha = 0.12f),
                NeuTheme.colors.emeraldAccent.copy(alpha = 0.30f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                gold.copy(alpha = 0.44f),
                Color(0xFFCDE0CE),
                NeuTheme.colors.brandStart.copy(alpha = 0.24f)
            )
        )
    }

    val selectedIndex = items.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0)
    val activeItemLabel = items.getOrNull(selectedIndex)?.let { stringResource(it.labelRes) } ?: ""

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Slim emerald-and-gold peek pill when main bar is intelligently tucked away
        AnimatedVisibility(
            visible = !isBarVisible,
            enter = if (reduceMotion) fadeIn(tween(0)) else {
                slideInVertically(
                    initialOffsetY = { it / 2 },
                    animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium)
                ) + fadeIn(tween(200))
            },
            exit = if (reduceMotion) fadeOut(tween(0)) else {
                slideOutVertically(
                    targetOffsetY = { it / 2 },
                    animationSpec = tween(140)
                ) + fadeOut(tween(120))
            },
            modifier = Modifier.padding(bottom = 10.dp)
        ) {
            val restoreNavLabel = stringResource(R.string.nav_peek_restore)
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clickable(onClick = {
                        haptics.lightTap()
                        onRevealBar()
                    })
                    .padding(horizontal = 12.dp)
                    .semantics {
                        role = Role.Button
                        contentDescription = restoreNavLabel
                    }
                    .testTag("nav_peek_restore_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(999.dp),
                            ambientColor = Color.Black.copy(alpha = 0.28f),
                            spotColor = NeuTheme.colors.brandStart.copy(alpha = 0.35f)
                        )
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    NeuTheme.colors.brandStart,
                                    NeuTheme.colors.brandEnd
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = gold.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(999.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(gold)
                    )
                    Text(
                        text = activeItemLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = null,
                        tint = gold,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Main floating emerald-and-gold glass navigation capsule
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .offset(y = offsetY)
                .scale(barScale)
                .alpha(barAlpha),
            contentAlignment = Alignment.Center
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp)
                    .neumorphicRaised(
                        cornerRadius = 28.dp,
                        offset = if (isDark) 4.dp else 5.dp,
                        blurRadius = if (isDark) 14.dp else 16.dp,
                        surfaceColor = pillSurface
                    )
                    .clip(RoundedCornerShape(28.dp))
                    .background(pillSurface)
                    .border(
                        width = 1.dp,
                        brush = pillBorderBrush,
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val itemCount = items.size.coerceAtLeast(1)
                val slotWidth = maxWidth / itemCount
                val indicatorTargetX = slotWidth * selectedIndex
                val indicatorOffsetX by animateDpAsState(
                    targetValue = indicatorTargetX,
                    animationSpec = if (reduceMotion) {
                        tween(0)
                    } else {
                        spring(
                            dampingRatio = 0.78f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    },
                    label = "sliding_nav_indicator_x"
                )

                // Fluid sliding emerald gradient active capsule behind icons
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffsetX)
                        .width(slotWidth)
                        .height(54.dp)
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(21.dp))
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
                            width = 0.85.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    gold.copy(alpha = 0.65f),
                                    Color.White.copy(alpha = 0.14f)
                                )
                            ),
                            shape = RoundedCornerShape(21.dp)
                        )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEach { item ->
                        val isSelected = selectedTab == item.tab
                        val shortcuts = shortcutsForTab(item.tab)
                        val badgeCount = if (item.tab == AppTab.SETTINGS) settingsBadgeCount else 0
                        val labelText = stringResource(item.labelRes)
                        var menuExpanded by remember { mutableStateOf(false) }
                        var bounceTrigger by remember { mutableIntStateOf(0) }
                        val iconScale = remember { Animatable(1f) }
                        val tabInteraction = remember { MutableInteractionSource() }

                        LaunchedEffect(bounceTrigger) {
                            if (bounceTrigger > 0 && !reduceMotion) {
                                iconScale.snapTo(0.84f)
                                iconScale.animateTo(
                                    targetValue = 1.15f,
                                    animationSpec = tween(durationMillis = 100)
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
                            } else if (isDark) {
                                Color(0xFFA9BFB0)
                            } else {
                                Color(0xFF3F5747)
                            },
                            animationSpec = tween(if (reduceMotion) 0 else 180),
                            label = "tab_tint_${item.tab.name}"
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .neuPressScale(tabInteraction, pressedScale = 0.94f)
                                    .clip(RoundedCornerShape(21.dp))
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
                                        interactionSource = tabInteraction,
                                        indication = null,
                                        enabled = isBarVisible,
                                        onClick = {
                                            haptics.lightTap()
                                            bounceTrigger++
                                            if (isSelected) {
                                                onReselectTab(item.tab)
                                            } else {
                                                onSelectTab(item.tab)
                                            }
                                        },
                                        onLongClick = if (isBarVisible && shortcuts.isNotEmpty()) {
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
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(contentAlignment = Alignment.TopEnd) {
                                        Icon(
                                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = null,
                                            tint = tintColor,
                                            modifier = Modifier
                                                .size(21.dp)
                                                .scale(iconScale.value)
                                        )
                                        if (badgeCount > 0 && !isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .offset(x = 5.dp, y = (-2).dp)
                                                    .size(7.dp)
                                                    .border(1.dp, pillSurface, CircleShape)
                                                    .clip(CircleShape)
                                                    .background(gold)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = labelText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            lineHeight = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            letterSpacing = if (isSelected) 0.1.sp else 0.sp
                                        ),
                                        color = tintColor,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val underlineWidth by animateDpAsState(
                                        targetValue = if (isSelected) 12.dp else 0.dp,
                                        animationSpec = if (reduceMotion) tween(0) else spring(
                                            dampingRatio = 0.78f,
                                            stiffness = Spring.StiffnessMediumLow
                                        ),
                                        label = "active_underline_width"
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(underlineWidth)
                                            .height(2.dp)
                                            .clip(CircleShape)
                                            .background(gold)
                                    )
                                }
                            }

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
    }
}
