package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zafm.worship.R
import com.example.data.MinistryRepository
import com.example.model.AnnouncementPriority
import com.example.model.ChurchProgram
import com.example.model.DateFormatters
import com.example.model.ProgramBucket
import com.example.model.SyncStatus
import com.example.model.sanitizeHttpUrl
import com.example.ui.MinistryUiState
import com.example.ui.navigation.lightTap
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.neuPressScale
import com.example.ui.theme.neumorphicInset
import com.example.ui.theme.neumorphicRaised
import java.util.Calendar
import java.util.Locale

private val PROGRAM_FILTER_CATEGORIES = listOf("All") + ChurchProgram.CATEGORIES

private data class CalendarStripDay(
    val offsetDays: Int,
    val year: Int,
    val dayOfYear: Int,
    val dayShort: String,
    val dateNumber: String,
    val isToday: Boolean
)

@Composable
fun ProgramsScreen(
    ministryState: MinistryUiState,
    savedProgramIds: Set<String>,
    listState: LazyListState,
    floatingBarBottomSpace: Boolean,
    onRefresh: () -> Unit,
    onToggleSaveProgram: (String) -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val gold = NeuTheme.colors.goldHighlight
    val isDark = NeuTheme.colors.isDark

    var selectedBucket by remember { mutableStateOf(ProgramBucket.UPCOMING) }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedDayOffset by remember { mutableStateOf<Int?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedProgram by remember { mutableStateOf<ChurchProgram?>(null) }
    var showMinistriesSheet by remember { mutableStateOf(false) }
    var showAnnouncementsSheet by remember { mutableStateOf(false) }

    BackHandler(onBack = onBackToHome)

    val currentMonthLabel = remember {
        val cal = Calendar.getInstance()
        val month = cal.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.getDefault()) ?: ""
        val year = cal.get(Calendar.YEAR)
        "$month $year".uppercase(Locale.getDefault())
    }
    val weekDays = remember {
        val cal = Calendar.getInstance()
        (-1..12).map { offset ->
            val dayCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
            CalendarStripDay(
                offsetDays = offset,
                year = dayCal.get(Calendar.YEAR),
                dayOfYear = dayCal.get(Calendar.DAY_OF_YEAR),
                dayShort = dayCal.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.getDefault()) ?: "",
                dateNumber = dayCal.get(Calendar.DAY_OF_MONTH).toString(),
                isToday = offset == 0
            )
        }
    }

    val nowMs = System.currentTimeMillis()
    val publishedPrograms = ministryState.programs
    val selectedDay = weekDays.firstOrNull { it.offsetDays == selectedDayOffset }
    val q = searchQuery.trim().lowercase(Locale.ROOT)

    val filteredPrograms = remember(publishedPrograms, selectedBucket, selectedCategory, selectedDay, q, savedProgramIds) {
        publishedPrograms.filter { program ->
            val matchesBucket = when (selectedBucket) {
                ProgramBucket.SAVED -> program.id in savedProgramIds
                else -> program.bucketAt(nowMs) == selectedBucket
            }
            val matchesCat = selectedCategory == "All" || program.category.equals(selectedCategory, ignoreCase = true)
            val matchesDay = selectedDay == null || program.isOnSameDay(selectedDay.year, selectedDay.dayOfYear)
            val matchesQuery = q.isEmpty() ||
                program.title.lowercase(Locale.ROOT).contains(q) ||
                program.location.lowercase(Locale.ROOT).contains(q) ||
                program.speakerOrHost.lowercase(Locale.ROOT).contains(q) ||
                program.description.lowercase(Locale.ROOT).contains(q) ||
                program.category.lowercase(Locale.ROOT).contains(q)
            matchesBucket && matchesCat && matchesDay && matchesQuery
        }.let { list ->
            if (selectedBucket == ProgramBucket.PAST) list.sortedByDescending { it.startAtMs }
            else list.sortedBy { it.startAtMs }
        }
    }

    val featuredProgram = remember(filteredPrograms, selectedDay, q) {
        if (selectedDay == null && q.isEmpty()) filteredPrograms.firstOrNull { it.isFeatured } else null
    }
    val activeAnnouncements = ministryState.activeAnnouncements

    val badgeLabel = when (ministryState.syncStatus) {
        SyncStatus.LIVE -> "Live"
        SyncStatus.CACHED -> "Cached"
        SyncStatus.OFFLINE -> "Offline"
        SyncStatus.UNCONFIGURED -> "Setup"
    }
    val badgeColor = when (ministryState.syncStatus) {
        SyncStatus.LIVE -> if (isDark) Color(0xFF66C783) else Color(0xFF0E6B30)
        SyncStatus.CACHED -> if (isDark) gold else Color(0xFF7D5804)
        SyncStatus.OFFLINE -> MaterialTheme.colorScheme.error
        SyncStatus.UNCONFIGURED -> if (isDark) gold else Color(0xFF7D5804)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NeuTheme.colors.surface)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Pinned editorial masthead + underline tabs
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NeuTheme.colors.surface)
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = {
                            haptics.lightTap()
                            onBackToHome()
                        },
                        modifier = Modifier.testTag("programs_back_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_back),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.programs_subtitle).uppercase(Locale.ROOT),
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.programs_title),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 26.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(badgeColor.copy(alpha = 0.14f))
                            .border(0.75.dp, badgeColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = badgeColor
                        )
                    }
                    IconButton(
                        onClick = {
                            haptics.lightTap()
                            onRefresh()
                        },
                        enabled = !ministryState.isRefreshing,
                        modifier = Modifier.testTag("programs_refresh_button")
                    ) {
                        if (ministryState.isRefreshing) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Refresh programs",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ProgramBucket.entries.forEach { bucket ->
                        val selected = selectedBucket == bucket
                        val count = when (bucket) {
                            ProgramBucket.SAVED -> publishedPrograms.count { it.id in savedProgramIds }
                            else -> publishedPrograms.count { it.bucketAt(nowMs) == bucket }
                        }
                        val labelColor by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            label = "prog_tab_color"
                        )
                        val indicatorColor by animateColorAsState(
                            targetValue = if (selected) gold else Color.Transparent,
                            label = "prog_tab_indicator"
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable {
                                    haptics.lightTap()
                                    selectedBucket = bucket
                                }
                                .testTag("programs_tab_${bucket.name.lowercase(Locale.ROOT)}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (count > 0) "${bucket.label} ($count)" else bucket.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = if (selected) PlayfairDisplayFontFamily else MaterialTheme.typography.labelLarge.fontFamily,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.5.sp
                                ),
                                color = labelColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.68f)
                                    .height(2.5.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(indicatorColor)
                            )
                        }
                    }
                }
                HorizontalDivider(
                    thickness = 0.75.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                )
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(
                    top = 14.dp,
                    bottom = if (floatingBarBottomSpace) 120.dp else 36.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Active Church Announcement Strip
                if (activeAnnouncements.isNotEmpty()) {
                    item(key = "programs_announcements") {
                        val top = activeAnnouncements.first()
                        val isUrgent = top.priority == AnnouncementPriority.URGENT
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isUrgent) MaterialTheme.colorScheme.error.copy(alpha = 0.11f)
                                    else gold.copy(alpha = if (isDark) 0.14f else 0.16f)
                                )
                                .border(
                                    0.85.dp,
                                    if (isUrgent) MaterialTheme.colorScheme.error.copy(alpha = 0.50f)
                                    else gold.copy(alpha = 0.50f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    haptics.lightTap()
                                    showAnnouncementsSheet = true
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("programs_announcement_banner"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Campaign,
                                contentDescription = null,
                                tint = if (isUrgent) MaterialTheme.colorScheme.error
                                else if (isDark) gold else Color(0xFF7D5804),
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (activeAnnouncements.size > 1) {
                                        "${top.priority.label.uppercase()} · ${activeAnnouncements.size} notices"
                                    } else {
                                        top.priority.label.uppercase()
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp,
                                        letterSpacing = 0.9.sp
                                    ),
                                    color = if (isUrgent) MaterialTheme.colorScheme.error
                                    else if (isDark) gold else Color(0xFF7D5804)
                                )
                                Text(
                                    text = top.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "View announcements",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Weekly Calendar Strip with event dots
                item(key = "programs_calendar_strip") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = currentMonthLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.4.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(0.7.dp)
                                    .background(gold.copy(alpha = 0.40f))
                            )
                            val syncText = MinistryRepository.formatLastSync(ministryState.lastSyncedAtMs)
                            if (selectedDayOffset != null) {
                                Text(
                                    text = "Show all days",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { selectedDayOffset = null }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            } else if (syncText.isNotEmpty()) {
                                Text(
                                    text = syncText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp)
                        ) {
                            items(weekDays, key = { it.offsetDays }) { day ->
                                val isSelected = selectedDayOffset == day.offsetDays
                                val hasEvents = publishedPrograms.any { it.isOnSameDay(day.year, day.dayOfYear) }
                                val dayInteraction = remember { MutableInteractionSource() }
                                Column(
                                    modifier = Modifier
                                        .width(52.dp)
                                        .height(74.dp)
                                        .neuPressScale(dayInteraction, pressedScale = 0.94f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (isSelected) {
                                                Brush.verticalGradient(
                                                    listOf(NeuTheme.colors.brandStart, NeuTheme.colors.canopyDark)
                                                )
                                            } else {
                                                Brush.verticalGradient(
                                                    listOf(
                                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.34f),
                                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.24f)
                                                    )
                                                )
                                            }
                                        )
                                        .border(
                                            width = if (isSelected) 0.9.dp else 0.7.dp,
                                            color = if (isSelected) gold.copy(alpha = 0.65f)
                                            else if (day.isToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable(
                                            interactionSource = dayInteraction,
                                            indication = null
                                        ) {
                                            haptics.lightTap()
                                            selectedDayOffset = if (isSelected) null else day.offsetDays
                                        }
                                        .testTag("programs_day_${day.offsetDays}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = day.dayShort.uppercase(Locale.getDefault()),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isSelected) gold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = day.dateNumber,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = PlayfairDisplayFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        if (hasEvents) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(gold)
                                            )
                                        } else if (day.isToday) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) gold else MaterialTheme.colorScheme.primary)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Search bar + category filter chips
                item(key = "programs_search_and_categories") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (publishedPrograms.isNotEmpty() || searchQuery.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp)
                                    .height(48.dp)
                                    .neumorphicInset(cornerRadius = 15.dp)
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    decorationBox = { inner ->
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            if (searchQuery.isEmpty()) {
                                                Text(
                                                    text = "Search events, speakers, or venues…",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            inner()
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("programs_search_input")
                                )
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { searchQuery = "" },
                                        modifier = Modifier.testTag("programs_clear_search")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Clear search",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp)
                        ) {
                            items(PROGRAM_FILTER_CATEGORIES, key = { it }) { cat ->
                                val isSelected = selectedCategory == cat
                                val chipInteraction = remember { MutableInteractionSource() }
                                val fgColor by animateColorAsState(
                                    targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    animationSpec = tween(160),
                                    label = "prog_chip_fg_$cat"
                                )
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .padding(vertical = 5.dp)
                                        .neuPressScale(chipInteraction, pressedScale = 0.95f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSelected) NeuTheme.colors.brandEnd
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f)
                                        )
                                        .border(
                                            width = if (isSelected) 0.85.dp else 0.7.dp,
                                            color = if (isSelected) gold.copy(alpha = 0.55f)
                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable(
                                            interactionSource = chipInteraction,
                                            indication = null
                                        ) {
                                            haptics.lightTap()
                                            selectedCategory = cat
                                        }
                                        .padding(horizontal = 16.dp)
                                        .testTag("programs_chip_${cat.lowercase(Locale.ROOT)}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = fgColor
                                    )
                                }
                            }
                        }
                    }
                }

                // Error hint when offline/failed (keeps cached programs visible below!)
                if (!ministryState.publicError.isNullOrBlank()) {
                    item(key = "programs_error_banner") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.09f))
                                .border(0.75.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = ministryState.publicError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Retry",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .clickable { onRefresh() }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Featured Hero Program Card
                if (featuredProgram != null) {
                    item(key = "featured_program_${featuredProgram.id}") {
                        FeaturedProgramHeroCard(
                            program = featuredProgram,
                            isSaved = featuredProgram.id in savedProgramIds,
                            onClick = {
                                haptics.lightTap()
                                selectedProgram = featuredProgram
                            },
                            onToggleSave = {
                                haptics.lightTap()
                                onToggleSaveProgram(featuredProgram.id)
                            }
                        )
                    }
                }

                // Program List or Honest Empty State
                val listItems = if (featuredProgram != null) {
                    filteredPrograms.filterNot { it.id == featuredProgram.id }
                } else {
                    filteredPrograms
                }

                if (filteredPrograms.isEmpty()) {
                    item(key = "programs_empty_card") {
                        ProgramsEmptyStateCard(
                            syncStatus = ministryState.syncStatus,
                            selectedBucket = selectedBucket,
                            selectedCategory = selectedCategory,
                            hasFilters = selectedCategory != "All" || selectedDayOffset != null || searchQuery.isNotEmpty(),
                            onClearFilters = {
                                selectedCategory = "All"
                                selectedDayOffset = null
                                searchQuery = ""
                            },
                            onRefresh = onRefresh
                        )
                    }
                } else {
                    items(listItems, key = { "prog_${it.id}" }) { program ->
                        ProgramScheduleCard(
                            program = program,
                            isSaved = program.id in savedProgramIds,
                            onClick = {
                                haptics.lightTap()
                                selectedProgram = program
                            },
                            onToggleSave = {
                                haptics.lightTap()
                                onToggleSaveProgram(program.id)
                            }
                        )
                    }
                }

                // Join a Ministry Banner → live Supabase Ministries sheet
                item(key = "programs_ministry_banner") {
                    val ministryPreview = if (LocalInspectionMode.current) {
                        painterResource(id = R.drawable.img_3d_ministry_community)
                    } else null
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp)
                            .padding(horizontal = 18.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .border(0.85.dp, gold.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                            .clickable {
                                haptics.lightTap()
                                showMinistriesSheet = true
                            }
                            .testTag("programs_ministry_banner")
                    ) {
                        AsyncImage(
                            model = R.drawable.img_3d_ministry_community,
                            contentDescription = stringResource(R.string.programs_ministry_title),
                            placeholder = ministryPreview,
                            error = ministryPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xDC042410),
                                            Color(0x94063417),
                                            Color(0x30063417)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.programs_ministry_title),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = PlayfairDisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = if (ministryState.ministries.isNotEmpty()) {
                                        "${ministryState.ministries.size} active departments · Tap to explore"
                                    } else {
                                        stringResource(R.string.programs_ministry_sub)
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = LoraFontFamily,
                                        fontStyle = FontStyle.Italic
                                    ),
                                    color = gold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(gold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = stringResource(R.string.programs_ministry_title),
                                    tint = Color(0xFF0A2814),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedProgram?.let { program ->
        ProgramDetailSheet(
            program = program,
            isSaved = program.id in savedProgramIds,
            onToggleSaved = { onToggleSaveProgram(program.id) },
            onDismiss = { selectedProgram = null }
        )
    }

    if (showMinistriesSheet) {
        MinistriesDirectorySheet(
            ministries = ministryState.ministries,
            onDismiss = { showMinistriesSheet = false }
        )
    }

    if (showAnnouncementsSheet) {
        AnnouncementsSheet(
            announcements = activeAnnouncements,
            onDismiss = { showAnnouncementsSheet = false }
        )
    }
}

@Composable
private fun FeaturedProgramHeroCard(
    program: ChurchProgram,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit
) {
    val gold = NeuTheme.colors.goldHighlight
    val safeBanner = sanitizeHttpUrl(program.bannerUrl).orEmpty()
    val sunrisePreview = if (LocalInspectionMode.current) {
        painterResource(id = R.drawable.img_worship_sunrise)
    } else null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .height(210.dp)
            .neumorphicRaised(cornerRadius = 24.dp, offset = 4.dp, blurRadius = 12.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(0.95.dp, gold.copy(alpha = 0.50f), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("featured_program_card")
    ) {
        AsyncImage(
            model = safeBanner.ifBlank { R.drawable.img_worship_sunrise },
            contentDescription = program.title,
            placeholder = sunrisePreview,
            error = sunrisePreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x40052010), Color(0x9E052010), Color(0xEC03180B))
                    )
                )
        )
        IconButton(
            onClick = onToggleSave,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.35f))
                    .border(0.75.dp, gold.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isSaved) "Remove saved program" else "Save program",
                    tint = if (isSaved) gold else Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "FEATURED · ${program.category.uppercase()}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    fontSize = 10.sp
                ),
                color = gold
            )
            Text(
                text = program.title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = buildString {
                    append(program.formattedDate())
                    append(" · ")
                    append(program.formattedTimeRange())
                    if (program.location.isNotBlank()) append(" · ${program.location}")
                },
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProgramScheduleCard(
    program: ChurchProgram,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit
) {
    val gold = NeuTheme.colors.goldHighlight
    val (monthLabel, dayLabel) = remember(program.startAtMs) {
        DateFormatters.formatMonthDayBadge(program.startAtMs)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .neumorphicRaised(cornerRadius = 20.dp, offset = 3.5.dp, blurRadius = 10.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(0.75.dp, gold.copy(alpha = 0.28f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag("program_card_${program.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Sculpted Date Badge
        Column(
            modifier = Modifier
                .width(56.dp)
                .height(64.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd))
                )
                .border(0.75.dp, gold.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = monthLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                ),
                color = gold
            )
            Text(
                text = dayLabel,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = program.category.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = program.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = program.formattedTimeRange(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            if (program.location.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = program.location,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        IconButton(
            onClick = onToggleSave,
            modifier = Modifier.testTag("program_save_${program.id}")
        ) {
            Icon(
                imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = if (isSaved) "Remove saved program" else "Save program",
                tint = if (isSaved) gold else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun ProgramsEmptyStateCard(
    syncStatus: SyncStatus,
    selectedBucket: ProgramBucket,
    selectedCategory: String,
    hasFilters: Boolean,
    onClearFilters: () -> Unit,
    onRefresh: () -> Unit
) {
    val gold = NeuTheme.colors.goldHighlight
    val haptics = LocalHapticFeedback.current
    val sunrisePreview = if (LocalInspectionMode.current) {
        painterResource(id = R.drawable.img_worship_sunrise)
    } else null

    val title = when {
        syncStatus == SyncStatus.UNCONFIGURED -> "Live schedule coming soon"
        hasFilters -> "No matching programs"
        selectedBucket == ProgramBucket.SAVED -> "No saved programs yet"
        selectedCategory != "All" -> "No $selectedCategory programs yet"
        else -> "${selectedBucket.label}: ${stringResource(R.string.programs_empty_title)}"
    }
    val body = when {
        syncStatus == SyncStatus.UNCONFIGURED ->
            "Church programs, notices, and ministries are published by ZAFM administrators through the standalone ZAFM Admin app once Supabase is connected."
        hasFilters -> "Try clearing your date, category, or search filter to view more church activities."
        selectedBucket == ProgramBucket.SAVED -> "Tap the bookmark icon on any program to keep it ready here for offline viewing."
        else -> stringResource(R.string.programs_empty_body)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.34f))
            .border(0.75.dp, gold.copy(alpha = 0.32f), RoundedCornerShape(24.dp))
            .padding(26.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, gold.copy(alpha = 0.50f), RoundedCornerShape(22.dp))
        ) {
            AsyncImage(
                model = R.drawable.img_worship_sunrise,
                contentDescription = title,
                placeholder = sunrisePreview,
                error = sunrisePreview,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = LoraFontFamily,
                fontStyle = FontStyle.Italic
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (hasFilters) {
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(NeuTheme.colors.brandStart)
                        .clickable {
                            haptics.lightTap()
                            onClearFilters()
                        }
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Clear Filters",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd)
                            )
                        )
                        .border(0.75.dp, gold.copy(alpha = 0.48f), RoundedCornerShape(14.dp))
                        .testTag("programs_empty_refresh_button")
                        .clickable {
                            haptics.lightTap()
                            onRefresh()
                        }
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Refresh Schedule",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }
}
