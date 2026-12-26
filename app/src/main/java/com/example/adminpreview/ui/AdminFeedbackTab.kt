package com.example.adminpreview.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.adminpreview.model.DateFormatters
import com.example.adminpreview.model.FeedbackItem
import com.example.adminpreview.model.FeedbackStatus
import com.example.adminpreview.theme.AdminBrandColors
import com.example.adminpreview.ui.components.AdminBentoKpiCard
import com.example.adminpreview.ui.components.AdminEmptyState
import com.example.adminpreview.ui.components.AdminGradientButton
import com.example.adminpreview.ui.components.AdminPillBadge
import com.example.adminpreview.ui.components.AdminSectionHeader
import com.example.adminpreview.ui.components.adminTextFieldColors

@Composable
fun FeedbackTab(
    items: List<FeedbackItem>,
    onSelect: (FeedbackItem) -> Unit,
    onQuickMark: (FeedbackItem, FeedbackStatus) -> Unit,
    onDelete: (FeedbackItem) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    var statusFilter by remember { mutableStateOf("All") }
    var categoryFilter by remember { mutableStateOf("All") }

    val newCount = remember(items) { items.count { it.status == FeedbackStatus.NEW } }
    val reviewedCount = remember(items) { items.count { it.status == FeedbackStatus.REVIEWED } }
    val resolvedCount = remember(items) { items.count { it.status == FeedbackStatus.RESOLVED } }

    val shown = remember(items, statusFilter, categoryFilter) {
        items.filter { f ->
            val matchStatus = when (statusFilter) {
                "New" -> f.status == FeedbackStatus.NEW
                "Reviewed" -> f.status == FeedbackStatus.REVIEWED
                "Resolved" -> f.status == FeedbackStatus.RESOLVED
                else -> true
            }
            val matchCat = categoryFilter == "All" || f.category.equals(categoryFilter, ignoreCase = true)
            matchStatus && matchCat
        }.sortedByDescending { it.createdAtMs }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminBentoKpiCard(
                    label = "Unread",
                    value = newCount.toString(),
                    accentColor = if (isDark) AdminBrandColors.GoldSoft else AdminBrandColors.GoldInkLight,
                    icon = Icons.Filled.MarkEmailUnread,
                    modifier = Modifier.weight(1f)
                )
                AdminBentoKpiCard(
                    label = "Reviewed",
                    value = reviewedCount.toString(),
                    accentColor = Color(0xFF2B6CB0),
                    icon = Icons.Filled.MarkEmailRead,
                    modifier = Modifier.weight(1f)
                )
                AdminBentoKpiCard(
                    label = "Resolved",
                    value = resolvedCount.toString(),
                    accentColor = if (isDark) AdminBrandColors.EmeraldSoft else AdminBrandColors.BrandStart,
                    icon = Icons.Filled.CheckCircle,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(2.dp))
            AdminSectionHeader(
                title = "Member Feedback",
                subtitle = "Prayer requests, suggestions, and bug reports from ZAFM Worship",
                countLabel = "${shown.size}"
            )
        }

        item {
            val statusChips = listOf(
                "All" to items.size,
                "New" to newCount,
                "Reviewed" to reviewedCount,
                "Resolved" to resolvedCount
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(statusChips, key = { it.first }) { (label, count) ->
                    FeedbackFilterPill(
                        label = "$label · $count",
                        selected = statusFilter == label,
                        onClick = { statusFilter = label }
                    )
                }
            }
        }

        item {
            val cats = remember { listOf("All") + FeedbackItem.CATEGORIES }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(cats, key = { it }) { cat ->
                    FeedbackFilterPill(
                        label = cat,
                        selected = categoryFilter == cat,
                        onClick = { categoryFilter = cat }
                    )
                }
            }
        }

        if (shown.isEmpty()) {
            item {
                AdminEmptyState(
                    icon = Icons.Filled.Forum,
                    title = if (items.isEmpty()) "Inbox is quiet" else "No matching feedback",
                    body = if (items.isEmpty()) {
                        "When members send feedback or prayer requests from ZAFM Worship, they will appear privately here for admins."
                    } else {
                        "Try clearing the status or category filter above to see all messages."
                    }
                )
            }
        } else {
            items(shown, key = { "adm_fb_${it.id}" }) { item ->
                FeedbackInboxCard(
                    item = item,
                    onClick = { onSelect(item) },
                    onQuickMark = { next -> onQuickMark(item, next) },
                    onDelete = { onDelete(item) }
                )
            }
        }
    }
}

@Composable
private fun FeedbackInboxCard(
    item: FeedbackItem,
    onClick: () -> Unit,
    onQuickMark: (FeedbackStatus) -> Unit,
    onDelete: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val accentColor = when (item.status) {
        FeedbackStatus.NEW -> AdminBrandColors.Gold
        FeedbackStatus.REVIEWED -> Color(0xFF2B6CB0)
        FeedbackStatus.RESOLVED -> AdminBrandColors.BrandStart
    }
    val statusBg = when (item.status) {
        FeedbackStatus.NEW -> if (isDark) Color(0xFF3E3010) else Color(0xFFFFF4D6)
        FeedbackStatus.REVIEWED -> if (isDark) Color(0xFF1A2D45) else Color(0xFFE7F0FD)
        FeedbackStatus.RESOLVED -> if (isDark) AdminBrandColors.LiveBgDark else AdminBrandColors.LiveBgLight
    }
    val statusInk = when (item.status) {
        FeedbackStatus.NEW -> if (isDark) AdminBrandColors.GoldSoft else Color(0xFF8A5D00)
        FeedbackStatus.REVIEWED -> if (isDark) Color(0xFF90C2FF) else Color(0xFF1C5391)
        FeedbackStatus.RESOLVED -> if (isDark) AdminBrandColors.LiveInkDark else AdminBrandColors.LiveInkLight
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (isDark) 0.dp else 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (item.status == FeedbackStatus.NEW) 1.dp else 0.8.dp,
                color = if (item.status == FeedbackStatus.NEW) AdminBrandColors.Gold.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(20.dp)
            )
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("admin_feedback_card_${item.id}")
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .heightIn(min = 128.dp)
                    .background(accentColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AdminPillBadge(
                            text = item.status.label,
                            containerColor = statusBg,
                            contentColor = statusInk,
                            dotColor = statusInk
                        )
                        AdminPillBadge(
                            text = item.category,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = DateFormatters.formatShortDateTime(item.createdAtMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = item.displayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = item.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = item.displaySender,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    item.rating?.let { stars ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            repeat(5) { idx ->
                                Icon(
                                    imageVector = if (idx < stars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = null,
                                    tint = if (idx < stars) AdminBrandColors.Gold else MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                if (item.adminNote.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    ) {
                        Text(
                            text = "Note: ${item.adminNote}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (item.status != FeedbackStatus.RESOLVED) {
                            val target = if (item.status == FeedbackStatus.NEW) FeedbackStatus.REVIEWED else FeedbackStatus.RESOLVED
                            val btnLabel = if (target == FeedbackStatus.REVIEWED) "Mark Reviewed" else "Mark Resolved"
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .padding(vertical = 6.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .clickable { onQuickMark(target) }
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = btnLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Resolved",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Open",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onClick)
                                .padding(horizontal = 10.dp, vertical = 12.dp)
                        )
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete feedback",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackDetailSheet(
    item: FeedbackItem,
    isBusy: Boolean,
    onSave: (FeedbackStatus, String) -> Unit,
    onCopy: (String, String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var status by remember(item) { mutableStateOf(item.status) }
    var note by remember(item) { mutableStateOf(item.adminNote) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AdminPillBadge(
                    text = item.category,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = DateFormatters.formatShortDateTime(item.createdAtMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = item.displayTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Person, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text(
                            text = item.displaySender,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (item.contactInfo.isNotBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Phone, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Text(
                                    text = item.contactInfo,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onCopy("Contact", item.contactInfo) }) {
                                Icon(Icons.Filled.ContentCopy, "Copy contact info", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    item.rating?.let { stars ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Rating: ",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            repeat(5) { idx ->
                                Icon(
                                    imageVector = if (idx < stars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = null,
                                    tint = if (idx < stars) AdminBrandColors.Gold else MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "STATUS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 1.1.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FeedbackStatus.entries.forEach { st ->
                    val selected = status == st
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) AdminBrandColors.BrandStart
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            )
                            .border(
                                0.8.dp,
                                if (selected) AdminBrandColors.Gold.copy(alpha = 0.6f)
                                else MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { status = st }
                            .testTag("admin_feedback_status_${st.wireValue}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = st.label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 1000) note = it },
                label = { Text("Internal Admin Note (private)") },
                supportingText = { Text("${note.length}/1000 · Only visible to admins") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = adminTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_feedback_note_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { onCopy("Feedback", "${item.displayTitle}\n${item.message}") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy")
                }
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.DeleteOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            }

            AdminGradientButton(
                text = "Save Update",
                icon = Icons.Filled.Check,
                isLoading = isBusy,
                enabled = !isBusy,
                onClick = { onSave(status, note.trim()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_feedback_save_button")
            )
        }
    }
}

@Composable
private fun FeedbackFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(50))
            .background(
                when {
                    selected -> AdminBrandColors.BrandStart
                    isDark -> AdminBrandColors.DarkSurface
                    else -> Color.White
                }
            )
            .border(
                width = 0.8.dp,
                color = if (selected) AdminBrandColors.Gold.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
