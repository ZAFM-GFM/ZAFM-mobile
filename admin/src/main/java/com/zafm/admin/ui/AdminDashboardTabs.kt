package com.zafm.admin.ui

import com.zafm.admin.data.AdminReleaseInfo
import com.zafm.admin.ui.components.AdminUpdateCard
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
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zafm.admin.R
import com.zafm.admin.data.SupabaseConfig
import com.zafm.admin.model.AnnouncementPriority
import com.zafm.admin.model.AppRemoteContent
import com.zafm.admin.model.ChurchAnnouncement
import com.zafm.admin.model.ChurchMinistry
import com.zafm.admin.model.ChurchProgram
import com.zafm.admin.model.DateFormatters
import com.zafm.admin.theme.AdminBrandColors
import com.zafm.admin.theme.LoraFontFamily
import com.zafm.admin.ui.components.AdminBentoKpiCard
import com.zafm.admin.ui.components.AdminDrawableImage
import com.zafm.admin.ui.components.AdminEmptyState
import com.zafm.admin.ui.components.AdminGradientButton
import com.zafm.admin.ui.components.AdminPillBadge
import com.zafm.admin.ui.components.AdminSectionHeader
import com.zafm.admin.ui.components.AdminStatusPill
import com.zafm.admin.ui.components.AdminUrgentPill
import com.zafm.admin.ui.components.adminTextFieldColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val TabContentBottomPadding = 112.dp

@Composable
fun ProgramsTab(
    programs: List<ChurchProgram>,
    totalNotices: Int,
    totalMinistries: Int,
    newFeedbackCount: Int = 0,
    onOpenFeedback: () -> Unit = {},
    onAdd: () -> Unit,
    onEdit: (ChurchProgram) -> Unit,
    onDuplicate: (ChurchProgram) -> Unit,
    onTogglePublish: (ChurchProgram) -> Unit,
    onToggleFeatured: (ChurchProgram) -> Unit,
    onDelete: (ChurchProgram) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    var filter by remember { mutableStateOf("All") }
    var query by remember { mutableStateOf("") }

    val publishedCount = remember(programs) { programs.count { it.isPublished } }
    val draftCount = remember(programs) { programs.count { !it.isPublished } }
    val featuredCount = remember(programs) { programs.count { it.isFeatured } }

    val shown = remember(programs, filter, query) {
        val q = query.trim()
        programs.filter { p ->
            val matchesFilter = when (filter) {
                "Live" -> p.isPublished
                "Drafts" -> !p.isPublished
                "Featured" -> p.isFeatured
                else -> true
            }
            val matchesQuery = q.isEmpty() ||
                p.title.contains(q, ignoreCase = true) ||
                p.location.contains(q, ignoreCase = true) ||
                p.category.contains(q, ignoreCase = true) ||
                p.speakerOrHost.contains(q, ignoreCase = true)
            matchesFilter && matchesQuery
        }.sortedByDescending { it.startAtMs }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = TabContentBottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Bento KPI 2x2 overview
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminBentoKpiCard(
                        label = "Live Programs",
                        value = publishedCount.toString(),
                        accentColor = if (isDark) AdminBrandColors.EmeraldSoft else AdminBrandColors.BrandStart,
                        icon = Icons.Filled.EventAvailable,
                        modifier = Modifier.weight(1f)
                    )
                    AdminBentoKpiCard(
                        label = "Drafts",
                        value = draftCount.toString(),
                        accentColor = if (isDark) AdminBrandColors.GoldSoft else AdminBrandColors.GoldInkLight,
                        icon = Icons.Filled.PendingActions,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminBentoKpiCard(
                        label = "Notices",
                        value = totalNotices.toString(),
                        accentColor = Color(0xFF2B6CB0),
                        icon = Icons.Filled.Campaign,
                        modifier = Modifier.weight(1f)
                    )
                    AdminBentoKpiCard(
                        label = "Ministries",
                        value = totalMinistries.toString(),
                        accentColor = Color(0xFF7B5A28),
                        icon = Icons.Filled.Groups,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (newFeedbackCount > 0) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isDark) Color(0xFF28210E) else Color(0xFFFFF7E2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            0.9.dp,
                            AdminBrandColors.Gold.copy(alpha = 0.65f),
                            RoundedCornerShape(18.dp)
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenFeedback)
                        .testTag("admin_new_feedback_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AdminBrandColors.Gold.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Forum,
                                contentDescription = null,
                                tint = if (isDark) AdminBrandColors.GoldSoft else AdminBrandColors.GoldInkLight,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$newFeedbackCount new member message${if (newFeedbackCount == 1) "" else "s"}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tap to review feedback & prayer requests",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open feedback inbox",
                            tint = if (isDark) AdminBrandColors.GoldSoft else AdminBrandColors.GoldInkLight
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(2.dp))
            AdminSectionHeader(
                title = "Church Programs",
                subtitle = "Schedule services, conferences, and worship nights",
                countLabel = "${shown.size}"
            )
        }

        // Sleek Pill Search Field
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search title, venue, category, or host…") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = adminTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_program_search_input")
            )
        }

        // Filter chips with live counts
        item {
            val chips = listOf(
                "All" to programs.size,
                "Live" to publishedCount,
                "Drafts" to draftCount,
                "Featured" to featuredCount
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(chips, key = { it.first }) { (label, count) ->
                    val selected = filter == label
                    FilterPillChip(
                        label = "$label · $count",
                        selected = selected,
                        onClick = { filter = label }
                    )
                }
            }
        }

        if (shown.isEmpty()) {
            item {
                AdminEmptyState(
                    icon = Icons.AutoMirrored.Filled.EventNote,
                    title = if (query.isBlank()) "No programs scheduled" else "No matching programs",
                    body = if (query.isBlank()) {
                        "Publish your first service, conference, or youth fellowship to appear in ZAFM Worship."
                    } else {
                        "Try clearing your search term or switching the status filter."
                    },
                    actionLabel = if (query.isBlank()) "Create First Program" else null,
                    onAction = if (query.isBlank()) onAdd else null
                )
            }
        } else {
            items(shown, key = { "adm_prog_${it.id}" }) { p ->
                ProgramEditorialCard(
                    program = p,
                    onEdit = { onEdit(p) },
                    onDuplicate = { onDuplicate(p) },
                    onTogglePublish = { onTogglePublish(p) },
                    onToggleFeatured = { onToggleFeatured(p) },
                    onDelete = { onDelete(p) }
                )
            }
        }
    }
}

@Composable
private fun ProgramEditorialCard(
    program: ChurchProgram,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onTogglePublish: () -> Unit,
    onToggleFeatured: () -> Unit,
    onDelete: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val dayNum = remember(program.startAtMs) { SimpleDateFormat("dd", Locale.getDefault()).format(Date(program.startAtMs)) }
    val monthLbl = remember(program.startAtMs) { SimpleDateFormat("MMM", Locale.getDefault()).format(Date(program.startAtMs)).uppercase() }
    val weekdayLbl = remember(program.startAtMs) { SimpleDateFormat("EEE", Locale.getDefault()).format(Date(program.startAtMs)).uppercase() }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (isDark) 0.dp else 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 0.8.dp,
                color = if (program.isFeatured) AdminBrandColors.Gold.copy(alpha = 0.55f)
                else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(22.dp)
            )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (program.bannerUrl.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    AsyncImage(
                        model = program.bannerUrl,
                        contentDescription = "${program.title} banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (program.isFeatured) {
                        AdminPillBadge(
                            text = "Featured",
                            containerColor = AdminBrandColors.CanopyAbyss.copy(alpha = 0.82f),
                            contentColor = AdminBrandColors.GoldSoft,
                            dotColor = AdminBrandColors.Gold,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                // Editorial Calendar Date Tear-Off Tile
                Column(
                    modifier = Modifier
                        .width(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (program.isPublished) AdminBrandColors.BrandStart
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = monthLbl,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = if (program.isPublished) AdminBrandColors.GoldSoft
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = dayNum,
                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 23.sp, lineHeight = 25.sp),
                        color = if (program.isPublished) Color.White
                        else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = weekdayLbl,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.6.sp),
                        color = if (program.isPublished) Color.White.copy(alpha = 0.72f)
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AdminStatusPill(
                            label = if (program.isPublished) "Live" else "Draft",
                            isLive = program.isPublished
                        )
                        AdminPillBadge(
                            text = program.category,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = program.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    MetaIconLine(Icons.Filled.Schedule, program.formattedTimeRange())
                    if (program.location.isNotBlank()) {
                        MetaIconLine(Icons.Filled.LocationOn, program.location)
                    }
                    if (program.speakerOrHost.isNotBlank()) {
                        MetaIconLine(Icons.Filled.Person, program.speakerOrHost)
                    }
                }

                IconButton(onClick = onToggleFeatured) {
                    Icon(
                        imageVector = if (program.isFeatured) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = if (program.isFeatured) "Unfeature program" else "Feature program",
                        tint = if (program.isFeatured) AdminBrandColors.Gold else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Switch(
                        checked = program.isPublished,
                        onCheckedChange = { onTogglePublish() },
                        colors = emeraldSwitchColors()
                    )
                    Text(
                        text = if (program.isPublished) "Published" else "Hidden draft",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (program.isPublished) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDuplicate) {
                        Icon(
                            imageVector = Icons.Filled.ContentPaste,
                            contentDescription = "Duplicate program",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Edit program",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete program",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NoticesTab(
    items: List<ChurchAnnouncement>,
    onAdd: () -> Unit,
    onEdit: (ChurchAnnouncement) -> Unit,
    onTogglePublish: (ChurchAnnouncement) -> Unit,
    onDelete: (ChurchAnnouncement) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    var filter by remember { mutableStateOf("All") }
    val shown = remember(items, filter) {
        when (filter) {
            "Urgent" -> items.filter { it.priority == AnnouncementPriority.URGENT }
            "Live" -> items.filter { it.isPublished }
            else -> items
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = TabContentBottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminSectionHeader(
                title = "Church Notices",
                subtitle = "Announcements and urgent alerts for the congregation",
                countLabel = "${items.size}"
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterPillChip("All · ${items.size}", filter == "All") { filter = "All" }
                FilterPillChip("Urgent · ${items.count { it.priority == AnnouncementPriority.URGENT }}", filter == "Urgent") { filter = "Urgent" }
                FilterPillChip("Live · ${items.count { it.isPublished }}", filter == "Live") { filter = "Live" }
            }
        }

        if (shown.isEmpty()) {
            item {
                AdminEmptyState(
                    icon = Icons.Filled.Campaign,
                    title = "No announcements yet",
                    body = "Share service updates, prayer alerts, and ministry news straight to ZAFM Worship.",
                    actionLabel = "Post Announcement",
                    onAction = onAdd
                )
            }
        } else {
            items(shown, key = { "adm_notice_${it.id}" }) { item ->
                val isUrgent = item.priority == AnnouncementPriority.URGENT
                val stripeColor = if (isUrgent) MaterialTheme.colorScheme.error else AdminBrandColors.BrandStart

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = if (isDark) 0.dp else 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .heightIn(min = 120.dp)
                                .background(stripeColor)
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isUrgent) {
                                    AdminUrgentPill("Urgent")
                                } else {
                                    AdminPillBadge(
                                        text = "Notice",
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                AdminStatusPill(
                                    label = if (item.isPublished) "Live" else "Draft",
                                    isLive = item.isPublished
                                )
                            }
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (item.body.isNotBlank()) {
                                Text(
                                    text = item.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            item.expiresAtMs?.let { exp ->
                                MetaIconLine(Icons.Filled.Schedule, "Expires ${DateFormatters.formatDate(exp)}")
                            }
                            HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outlineVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Switch(
                                        checked = item.isPublished,
                                        onCheckedChange = { onTogglePublish(item) },
                                        colors = emeraldSwitchColors()
                                    )
                                    Text(
                                        text = if (item.isPublished) "Visible" else "Hidden",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(onClick = { onEdit(item) }) {
                                        Icon(Icons.Filled.Edit, "Edit announcement", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                                    }
                                    IconButton(onClick = { onDelete(item) }) {
                                        Icon(Icons.Filled.DeleteOutline, "Delete announcement", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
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

@Composable
fun MinistriesTab(
    items: List<ChurchMinistry>,
    onAdd: () -> Unit,
    onEdit: (ChurchMinistry) -> Unit,
    onToggleActive: (ChurchMinistry) -> Unit,
    onDelete: (ChurchMinistry) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = TabContentBottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminSectionHeader(
                title = "Ministries",
                subtitle = "Departments and fellowship groups visible to members",
                countLabel = "${items.size}"
            )
        }
        if (items.isEmpty()) {
            item {
                AdminEmptyState(
                    icon = Icons.Filled.Groups,
                    title = "No ministries listed",
                    body = "Add worship choir, youth, intercession, hospitality, and outreach teams.",
                    actionLabel = "Add First Ministry",
                    onAction = onAdd
                )
            }
        } else {
            items(items, key = { "adm_min_${it.id}" }) { m ->
                val initials = remember(m.name) {
                    m.name.split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .joinToString("") { it.first().uppercase() }
                        .ifBlank { "M" }
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = if (isDark) 0.dp else 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(AdminBrandColors.BrandStart, AdminBrandColors.BrandEnd)
                                        )
                                    )
                                    .border(0.9.dp, AdminBrandColors.Gold.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AdminBrandColors.GoldSoft
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AdminStatusPill(
                                        label = if (m.isActive) "Active" else "Hidden",
                                        isLive = m.isActive
                                    )
                                    AdminPillBadge(
                                        text = "#${m.sortOrder}",
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = m.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        if (m.meetingSchedule.isNotBlank()) MetaIconLine(Icons.Filled.Schedule, m.meetingSchedule)
                        if (m.leaderName.isNotBlank()) MetaIconLine(Icons.Filled.Person, "Led by ${m.leaderName}")
                        if (m.contactInfo.isNotBlank()) MetaIconLine(Icons.Filled.Phone, m.contactInfo)
                        if (m.description.isNotBlank()) {
                            Text(
                                text = m.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        HorizontalDivider(thickness = 0.7.dp, color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Switch(
                                    checked = m.isActive,
                                    onCheckedChange = { onToggleActive(m) },
                                    colors = emeraldSwitchColors()
                                )
                                Text(
                                    text = if (m.isActive) "Open to join" else "Paused",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row {
                                IconButton(onClick = { onEdit(m) }) {
                                    Icon(Icons.Filled.Edit, "Edit ministry", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                                }
                                IconButton(onClick = { onDelete(m) }) {
                                    Icon(Icons.Filled.DeleteOutline, "Delete ministry", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyWordTab(
    current: AppRemoteContent?,
    isBusy: Boolean,
    onSave: (AppRemoteContent) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    var quote by remember(current) { mutableStateOf(current?.dailyVerseQuote.orEmpty()) }
    var reference by remember(current) { mutableStateOf(current?.dailyVerseRef.orEmpty()) }
    var motto by remember(current) {
        mutableStateOf(current?.churchMotto?.ifBlank { "Faith Moves Mountains" } ?: "Faith Moves Mountains")
    }

    val previewQuote = quote.trim().ifBlank { "For nothing will be impossible with God." }
    val previewRef = reference.trim().ifBlank { "Luke 1:37" }
    val previewMotto = motto.trim().ifBlank { "Faith Moves Mountains" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = TabContentBottomPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AdminSectionHeader(
            title = "Daily Word",
            subtitle = "Live scripture banner synced to every ZAFM Worship home screen"
        )

        // LIVE Editorial Scripture Preview Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 210.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, AdminBrandColors.Gold.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
        ) {
            AdminDrawableImage(
                resId = R.drawable.img_admin_daily_word_bg,
                contentDescription = "Daily scripture card preview backdrop",
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                AdminBrandColors.CanopyAbyss.copy(alpha = 0.72f),
                                AdminBrandColors.CanopyDark.copy(alpha = 0.80f),
                                AdminBrandColors.CanopyAbyss.copy(alpha = 0.90f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = AdminBrandColors.GoldSoft,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "LIVE PREVIEW · WORSHIP APP",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = AdminBrandColors.GoldSoft
                    )
                }

                Text(
                    text = "“$previewQuote”",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = LoraFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 18.sp,
                        lineHeight = 26.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(1.5.dp)
                        .background(AdminBrandColors.Gold)
                )

                Text(
                    text = previewRef.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 1.6.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = AdminBrandColors.GoldSoft
                )

                Text(
                    text = previewMotto,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Composer Form Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = if (isDark) 0.dp else 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = quote,
                    onValueChange = { quote = it },
                    label = { Text("Daily Scripture Quote") },
                    supportingText = { Text("${quote.length} characters") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    colors = adminTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = reference,
                    onValueChange = { reference = it },
                    label = { Text("Scripture Reference (e.g. Luke 1:37)") },
                    leadingIcon = {
                        Icon(Icons.Filled.AutoStories, null, tint = MaterialTheme.colorScheme.primary)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = adminTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = motto,
                    onValueChange = { motto = it },
                    label = { Text("Ministry Motto") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = adminTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(2.dp))
                AdminGradientButton(
                    text = "Publish to Worship App",
                    icon = Icons.AutoMirrored.Filled.Send,
                    isLoading = isBusy,
                    enabled = !isBusy,
                    onClick = {
                        onSave(
                            AppRemoteContent(
                                id = "default",
                                dailyVerseQuote = quote.trim(),
                                dailyVerseRef = reference.trim(),
                                churchMotto = motto.trim().ifBlank { "Faith Moves Mountains" }
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_publish_daily_word_button")
                )
            }
        }
    }
}

@Composable
fun StatusTab(
    email: String,
    role: String,
    lastSyncedAtMs: Long?,
    connectionStatus: String?,
    programCount: Int,
    noticeCount: Int,
    ministryCount: Int,
    feedbackCount: Int = 0,
    updateState: AdminUpdateUiState = AdminUpdateUiState(),
    onCheckForUpdates: () -> Unit = {},
    onOpenUpdateDialog: () -> Unit = {},
    onDownloadUpdate: (AdminReleaseInfo) -> Unit = {},
    onInstallUpdate: () -> Unit = {},
    onTestConnection: () -> Unit,
    onRefreshAll: () -> Unit,
    onSignOut: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val initial = remember(email) { email.firstOrNull()?.uppercase() ?: "A" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = TabContentBottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AdminSectionHeader(
            title = "System & Account",
            subtitle = "Infrastructure health and administrator identity"
        )

        // Executive Identity Hero Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        listOf(AdminBrandColors.BrandStart, AdminBrandColors.BrandEnd, AdminBrandColors.CanopyDark)
                    )
                )
                .border(0.9.dp, AdminBrandColors.Gold.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(AdminBrandColors.Gold.copy(alpha = 0.22f))
                        .border(1.5.dp, AdminBrandColors.Gold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.headlineSmall,
                        color = AdminBrandColors.GoldSoft
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AdminPillBadge(
                        text = "Verified $role",
                        containerColor = AdminBrandColors.Gold.copy(alpha = 0.24f),
                        contentColor = AdminBrandColors.GoldSoft,
                        dotColor = AdminBrandColors.Gold
                    )
                    Text(
                        text = email,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Full publishing rights enabled",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
            }
        }

        // Supabase Telemetry Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = if (isDark) 0.dp else 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TelemetryRow(Icons.Filled.Shield, "Supabase Host", SupabaseConfig.projectHost)
                HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outlineVariant)
                TelemetryRow(
                    Icons.Filled.Schedule,
                    "Last Synced",
                    lastSyncedAtMs?.let { DateFormatters.formatShortDateTime(it) } ?: "Not synced yet"
                )
                HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outlineVariant)
                TelemetryRow(
                    Icons.Filled.CloudDone,
                    "Cached Records",
                    "$programCount programs · $noticeCount notices · $ministryCount ministries · $feedbackCount feedback"
                )
                connectionStatus?.let {
                    HorizontalDivider(thickness = 0.6.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        AdminUpdateCard(
            updateState = updateState,
            onCheckForUpdates = onCheckForUpdates,
            onOpenPrompt = onOpenUpdateDialog,
            onDownload = onDownloadUpdate,
            onInstallOrPermission = onInstallUpdate
        )

        AdminGradientButton(
            text = "Test Supabase Connection",
            icon = Icons.Filled.CloudDone,
            onClick = onTestConnection,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedButton(
            onClick = onRefreshAll,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
        ) {
            Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sync All Admin Records")
        }
        OutlinedButton(
            onClick = onSignOut,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sign Out", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun TelemetryRow(icon: ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, letterSpacing = 0.8.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FilterPillChip(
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

@Composable
private fun MetaIconLine(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.78f),
            modifier = Modifier.size(13.5.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun StudioSectionSwitch(
    isSystemSelected: Boolean,
    onSelectDailyWord: () -> Unit,
    onSelectSystem: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isDark) AdminBrandColors.DarkSurface else Color(0xFFECEAE2),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .border(0.7.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StudioSegmentButton(
                label = "Daily Word",
                icon = Icons.Filled.AutoStories,
                selected = !isSystemSelected,
                onClick = onSelectDailyWord,
                modifier = Modifier
                    .weight(1f)
                    .testTag("admin_studio_daily_word_tab")
            )
            StudioSegmentButton(
                label = "System & Account",
                icon = Icons.Filled.Settings,
                selected = isSystemSelected,
                onClick = onSelectSystem,
                modifier = Modifier
                    .weight(1f)
                    .testTag("admin_studio_system_tab")
            )
        }
    }
}

@Composable
private fun StudioSegmentButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) AdminBrandColors.BrandStart else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) AdminBrandColors.GoldSoft else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun emeraldSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = Color.White,
    checkedTrackColor = AdminBrandColors.BrandStart,
    checkedBorderColor = AdminBrandColors.Gold.copy(alpha = 0.55f),
    uncheckedThumbColor = MaterialTheme.colorScheme.outline,
    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
)
