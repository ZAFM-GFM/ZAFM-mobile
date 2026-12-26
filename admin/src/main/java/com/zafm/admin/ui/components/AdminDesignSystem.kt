package com.zafm.admin.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zafm.admin.R
import com.zafm.admin.theme.AdminBrandColors

enum class AdminTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    PROGRAMS("Programs", Icons.AutoMirrored.Filled.EventNote, Icons.AutoMirrored.Outlined.EventNote),
    NOTICES("Notices", Icons.Filled.Campaign, Icons.Outlined.Campaign),
    MINISTRIES("Ministries", Icons.Filled.Groups, Icons.Outlined.Groups),
    FEEDBACK("Inbox", Icons.Filled.Forum, Icons.Outlined.Forum),
    DAILY_WORD("Word", Icons.Filled.AutoStories, Icons.Outlined.AutoStories),
    STATUS("System", Icons.Filled.Settings, Icons.Outlined.Settings)
}

private data class CompactNavItem(
    val tab: AdminTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val isSelected: (AdminTab) -> Boolean
)

private val COMPACT_NAV_ITEMS = listOf(
    CompactNavItem(AdminTab.PROGRAMS, "Programs", Icons.AutoMirrored.Filled.EventNote, Icons.AutoMirrored.Outlined.EventNote) { it == AdminTab.PROGRAMS },
    CompactNavItem(AdminTab.NOTICES, "Notices", Icons.Filled.Campaign, Icons.Outlined.Campaign) { it == AdminTab.NOTICES },
    CompactNavItem(AdminTab.MINISTRIES, "Ministries", Icons.Filled.Groups, Icons.Outlined.Groups) { it == AdminTab.MINISTRIES },
    CompactNavItem(AdminTab.FEEDBACK, "Inbox", Icons.Filled.Forum, Icons.Outlined.Forum) { it == AdminTab.FEEDBACK },
    CompactNavItem(AdminTab.DAILY_WORD, "Studio", Icons.Filled.DashboardCustomize, Icons.Outlined.DashboardCustomize) {
        it == AdminTab.DAILY_WORD || it == AdminTab.STATUS
    }
)

@Composable
fun AdminDrawableImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun AdminCrestMark(
    size: Dp = 46.dp,
    borderColor: Color = AdminBrandColors.Gold.copy(alpha = 0.72f),
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation = 8.dp, shape = CircleShape, spotColor = Color.Black.copy(alpha = 0.42f))
            .clip(CircleShape)
            .background(AdminBrandColors.CanopyDark)
            .border(1.2.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        AdminDrawableImage(
            resId = R.drawable.img_zafm_admin_logo,
            contentDescription = "ZAFM Admin logo crest",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}

@Composable
fun AdminHeroBackdrop(
    @DrawableRes imageRes: Int = R.drawable.img_admin_sanctuary_hero,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier.fillMaxWidth()) {
        AdminDrawableImage(
            resId = imageRes,
            contentDescription = null,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to AdminBrandColors.CanopyAbyss.copy(alpha = 0.80f),
                        0.45f to AdminBrandColors.CanopyDark.copy(alpha = 0.72f),
                        1f to AdminBrandColors.CanopyAbyss.copy(alpha = 0.94f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        0f to AdminBrandColors.Gold.copy(alpha = 0.14f),
                        0.5f to Color.Transparent,
                        1f to AdminBrandColors.BrandStart.copy(alpha = 0.25f)
                    )
                )
        )
        content()
    }
}

@Composable
fun AdminPillBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    dotColor: Color? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                letterSpacing = 0.7.sp
            ),
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun AdminStatusPill(
    label: String,
    isLive: Boolean,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val bg = when {
        isLive && isDark -> AdminBrandColors.LiveBgDark
        isLive -> AdminBrandColors.LiveBgLight
        isDark -> AdminBrandColors.DraftBgDark
        else -> AdminBrandColors.DraftBgLight
    }
    val ink = when {
        isLive && isDark -> AdminBrandColors.LiveInkDark
        isLive -> AdminBrandColors.LiveInkLight
        isDark -> AdminBrandColors.DraftInkDark
        else -> AdminBrandColors.DraftInkLight
    }
    AdminPillBadge(
        text = label,
        containerColor = bg,
        contentColor = ink,
        dotColor = ink,
        modifier = modifier
    )
}

@Composable
fun AdminUrgentPill(
    label: String = "Urgent",
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    AdminPillBadge(
        text = label,
        containerColor = if (isDark) AdminBrandColors.UrgentBgDark else AdminBrandColors.UrgentBgLight,
        contentColor = if (isDark) AdminBrandColors.UrgentInkDark else AdminBrandColors.UrgentInkLight,
        dotColor = if (isDark) AdminBrandColors.UrgentInkDark else AdminBrandColors.UrgentInkLight,
        modifier = modifier
    )
}

@Composable
fun AdminGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    icon: ImageVector? = null,
    isDestructive: Boolean = false
) {
    val gradient = if (isDestructive) {
        Brush.horizontalGradient(listOf(Color(0xFF9F221A), Color(0xFFC5342A)))
    } else {
        Brush.horizontalGradient(
            listOf(AdminBrandColors.BrandStart, AdminBrandColors.EmeraldGlow, AdminBrandColors.BrandEnd)
        )
    }
    val alpha = if (enabled) 1f else 0.55f
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .shadow(
                elevation = if (enabled) 6.dp else 0.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = if (isDestructive) Color(0xFF9F221A).copy(alpha = 0.35f)
                else AdminBrandColors.BrandStart.copy(alpha = 0.35f)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(gradient, alpha = alpha)
            .border(
                width = 0.8.dp,
                color = if (isDestructive) Color.White.copy(alpha = 0.18f)
                else AdminBrandColors.Gold.copy(alpha = 0.42f * alpha),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(enabled = enabled && !isLoading, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                strokeWidth = 2.dp,
                color = Color.White,
                modifier = Modifier.size(20.dp)
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isDestructive) Color.White else AdminBrandColors.GoldSoft,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.25.sp
                    ),
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun adminTextFieldColors(): TextFieldColors {
    val isDark = isSystemInDarkTheme()
    return OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        focusedContainerColor = if (isDark) AdminBrandColors.DarkSurfaceVar else Color(0xFFFAF9F5),
        unfocusedContainerColor = if (isDark) AdminBrandColors.DarkSurfaceVar.copy(alpha = 0.6f) else Color(0xFFFAF9F5),
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun AdminSectionHeader(
    title: String,
    subtitle: String? = null,
    countLabel: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (!countLabel.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = countLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun AdminBentoKpiCard(
    label: String,
    value: String,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (isDark) 2.dp else 0.dp,
        shadowElevation = if (isDark) 0.dp else 2.dp,
        modifier = modifier.border(
            0.8.dp,
            MaterialTheme.colorScheme.outlineVariant,
            RoundedCornerShape(18.dp)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.25.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AdminEmptyState(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val isDark = isSystemInDarkTheme()
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxWidth()
            .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                AdminBrandColors.Gold.copy(alpha = if (isDark) 0.24f else 0.18f),
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            )
                        )
                    )
                    .border(1.dp, AdminBrandColors.Gold.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 320.dp)
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(6.dp))
                AdminGradientButton(
                    text = actionLabel,
                    onClick = onAction,
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
    }
}

@Composable
fun AdminFloatingBottomNav(
    activeTab: AdminTab,
    newFeedbackCount: Int = 0,
    onSelectTab: (AdminTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val barBg = if (isDark) Color(0xFF101A13) else Color(0xFFFFFFFF)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = barBg,
            shadowElevation = if (isDark) 10.dp else 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .border(
                    width = 0.8.dp,
                    color = if (isDark) AdminBrandColors.Gold.copy(alpha = 0.28f)
                    else AdminBrandColors.LightHairline,
                    shape = RoundedCornerShape(26.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                COMPACT_NAV_ITEMS.forEach { item ->
                    val selected = item.isSelected(activeTab)
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) AdminBrandColors.BrandStart else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_pill_bg"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "nav_pill_ink"
                    )
                    val verticalPad by animateDpAsState(
                        targetValue = if (selected) 7.dp else 6.dp,
                        label = "nav_pill_pad"
                    )
                    val badgeCount = if (item.tab == AdminTab.FEEDBACK) newFeedbackCount else 0
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(pillColor)
                            .clickable { onSelectTab(item.tab) }
                            .padding(vertical = verticalPad, horizontal = 2.dp)
                            .testTag("admin_tab_${item.tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                tint = if (selected) AdminBrandColors.GoldSoft else contentColor,
                                modifier = Modifier
                                    .padding(horizontal = 6.dp)
                                    .size(20.dp)
                            )
                            if (badgeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(AdminBrandColors.Gold)
                                        .border(1.dp, if (selected) AdminBrandColors.BrandStart else barBg, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = AdminBrandColors.CanopyAbyss,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 10.sp,
                                letterSpacing = 0.1.sp
                            ),
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSideNavRail(
    activeTab: AdminTab,
    newFeedbackCount: Int = 0,
    onSelectTab: (AdminTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    Column(
        modifier = modifier
            .width(96.dp)
            .fillMaxHeight()
            .background(if (isDark) AdminBrandColors.DarkSurface else Color.White)
            .border(width = 0.8.dp, color = MaterialTheme.colorScheme.outlineVariant)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AdminCrestMark(size = 46.dp)
        Spacer(modifier = Modifier.height(6.dp))
        AdminTab.entries.forEach { tab ->
            val selected = activeTab == tab
            val badgeCount = if (tab == AdminTab.FEEDBACK) newFeedbackCount else 0
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (selected) AdminBrandColors.BrandStart else Color.Transparent)
                    .clickable { onSelectTab(tab) }
                    .padding(vertical = 8.dp, horizontal = 4.dp)
                    .testTag("admin_tab_${tab.name.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                        tint = if (selected) AdminBrandColors.GoldSoft else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .size(21.dp)
                    )
                    if (badgeCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(AdminBrandColors.Gold),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = AdminBrandColors.CanopyAbyss,
                                maxLines = 1
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 10.sp
                    ),
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
