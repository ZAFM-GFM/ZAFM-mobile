package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.programs.CalendarDayChip
import com.example.data.programs.ChurchProgram
import com.example.data.programs.ProgramCategories
import com.example.data.programs.ProgramDateHelper
import com.example.data.programs.ProgramStatus
import com.example.programs.ProgramsUiState
import com.example.ui.components.NeuSheetGrabber
import com.example.ui.navigation.lightTap
import com.example.ui.screens.home.dashboardBorderColor
import com.example.ui.screens.home.dashboardCardColor
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily

/**
 * ZAFM Church Programs screen featuring Upcoming/Ongoing/Past filtering,
 * calendar-style date strip, ministry category chips, Room caching, Supabase
 * sync status, notification reminders, and honest empty/offline/error states.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgramsScreen(
    uiState: ProgramsUiState,
    floatingBarBottomSpace: Boolean,
    onBackToHome: () -> Unit,
    onOpenHymns: () -> Unit,
    onRefresh: () -> Unit,
    onSelectStatus: (ProgramStatus) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectDayKey: (String?) -> Unit,
    onClearFilters: () -> Unit,
    onOpenDetails: (String) -> Unit,
    onDismissDetails: () -> Unit,
    onToggleReminder: (ChurchProgram, Int) -> Unit,
    onClearStatusMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val canvasColor = if (NeuTheme.colors.isDark) Color(0xFF0F1712) else Color(0xFFF6F8F5)
    val canopyBg = if (NeuTheme.colors.isDark) Color(0xFF0A3317) else Color(0xFF0B5624)

    var pendingReminderProgram by remember { mutableStateOf<ChurchProgram?>(null) }
    var pendingLeadMinutes by remember { mutableIntStateOf(30) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val target = pendingReminderProgram
        pendingReminderProgram = null
        if (granted && target != null) {
            onToggleReminder(target, pendingLeadMinutes)
        }
    }

    val requestReminder: (ChurchProgram, Int) -> Unit = { program, leadMinutes ->
        if (!program.reminderEnabled &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            pendingReminderProgram = program
            pendingLeadMinutes = leadMinutes
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onToggleReminder(program, leadMinutes)
        }
    }

    LaunchedEffect(uiState.statusMessage) {
        if (!uiState.statusMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(uiState.statusMessage)
            onClearStatusMessage()
        }
    }

    BackHandler(onBack = onBackToHome)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(canvasColor)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Emerald header with Sync action + Upcoming / Ongoing / Past tabs
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = canopyBg,
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .align(Alignment.CenterHorizontally)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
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
                                tint = Color.White
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.nav_programs),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "Events & church schedule",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeuTheme.colors.goldHighlight
                            )
                        }
                        IconButton(
                            onClick = {
                                haptics.lightTap()
                                onRefresh()
                            },
                            enabled = !uiState.isSyncing,
                            modifier = Modifier.testTag("programs_refresh_button")
                        ) {
                            if (uiState.isSyncing) {
                                CircularProgressIndicator(
                                    color = NeuTheme.colors.limeAccent,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Refresh church programs",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Upcoming | Ongoing | Past segmented switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProgramStatus.entries.forEach { status ->
                            val selected = uiState.selectedStatus == status
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) NeuTheme.colors.limeAccent else Color.White.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        haptics.lightTap()
                                        onSelectStatus(status)
                                    }
                                    .testTag("programs_status_${status.name.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = status.label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        ),
                                        color = if (selected) NeuTheme.colors.limeInk else Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("programs_loading_state"),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .align(Alignment.CenterHorizontally)
                        .testTag("programs_list"),
                    contentPadding = PaddingValues(
                        top = 12.dp,
                        bottom = if (floatingBarBottomSpace) 114.dp else 32.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!uiState.isOnline) {
                        item(key = "programs_offline_banner") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = NeuTheme.colors.numberBadgeBg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .testTag("programs_offline_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.CloudOff, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "Offline mode · Showing cached church programs",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.errorMessage != null) {
                        item(key = "programs_error_banner") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .testTag("programs_error_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = uiState.errorMessage,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(onClick = onRefresh) {
                                        Text("Retry")
                                    }
                                }
                            }
                        }
                    }

                    // Calendar-style horizontal date strip
                    if (uiState.calendarDays.isNotEmpty()) {
                        item(key = "programs_calendar_strip") {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.testTag("programs_calendar_strip")
                            ) {
                                item(key = "all_dates") {
                                    val selected = uiState.selectedDayKey == null
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primary else dashboardCardColor(),
                                        border = BorderStroke(1.dp, if (selected) Color.Transparent else dashboardBorderColor()),
                                        modifier = Modifier
                                            .height(66.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { onSelectDayKey(null) }
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 14.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "ALL\nDATES",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    lineHeight = 14.sp
                                                ),
                                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                                items(uiState.calendarDays, key = { it.dayKey }) { day ->
                                    CalendarDatePill(
                                        day = day,
                                        selected = uiState.selectedDayKey == day.dayKey,
                                        onClick = { onSelectDayKey(day.dayKey) }
                                    )
                                }
                            }
                        }
                    }

                    // Category chips
                    item(key = "programs_categories") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(ProgramCategories.all, key = { it }) { category ->
                                val selected = uiState.selectedCategory == category
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (selected) MaterialTheme.colorScheme.secondary else dashboardCardColor(),
                                    border = BorderStroke(1.dp, if (selected) Color.Transparent else dashboardBorderColor()),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .padding(vertical = 5.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { onSelectCategory(category) }
                                        .testTag("programs_cat_${category.lowercase()}")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = category,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (uiState.filteredPrograms.isEmpty()) {
                        item(key = "programs_empty_card") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .testTag("programs_empty_state")
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = dashboardCardColor(),
                                    border = BorderStroke(1.dp, dashboardBorderColor()),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 24.dp, vertical = 30.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(60.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.secondaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CalendarToday,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                        val hasFilters = uiState.selectedCategory != "All" || uiState.selectedDayKey != null
                                        Text(
                                            text = when {
                                                hasFilters -> "No matching ${uiState.selectedStatus.label.lowercase()} programs"
                                                !uiState.isRemoteConfigured -> "No church programs published yet"
                                                else -> "No ${uiState.selectedStatus.label.lowercase()} programs"
                                            },
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = when {
                                                hasFilters -> "Try clearing your date or ministry filter to view all published schedules."
                                                !uiState.isRemoteConfigured -> "Official ZAFM Global Faith Ministries schedules sync from Supabase once configured in the Secrets panel. No fabricated dates or venues are shown."
                                                else -> "Published church events in this tab will appear here after syncing."
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        if (hasFilters) {
                                            Button(onClick = onClearFilters, modifier = Modifier.height(48.dp)) {
                                                Text("Clear Filters")
                                            }
                                        } else {
                                            Button(
                                                onClick = onOpenHymns,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("programs_open_hymns_cta")
                                            ) {
                                                Icon(Icons.Filled.MusicNote, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Explore Hymns")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        items(uiState.filteredPrograms, key = { it.id }) { program ->
                            ProgramEventCard(
                                program = program,
                                status = program.statusAt(uiState.nowEpochMs),
                                onClick = { onOpenDetails(program.id) },
                                onToggleReminder = { requestReminder(program, program.reminderLeadMinutes) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (floatingBarBottomSpace) 96.dp else 16.dp)
        )
    }

    // Program Details Bottom Sheet
    uiState.selectedProgram?.let { program ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val status = program.statusAt(uiState.nowEpochMs)
        var chosenLead by remember(program.id, program.reminderLeadMinutes) {
            mutableIntStateOf(program.reminderLeadMinutes)
        }
        ModalBottomSheet(
            onDismissRequest = onDismissDetails,
            sheetState = sheetState,
            containerColor = NeuTheme.colors.surface,
            dragHandle = { NeuSheetGrabber() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = when (status) {
                            ProgramStatus.ONGOING -> NeuTheme.colors.limeAccent
                            ProgramStatus.UPCOMING -> MaterialTheme.colorScheme.primaryContainer
                            ProgramStatus.PAST -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ) {
                        Text(
                            text = if (status == ProgramStatus.ONGOING) "LIVE NOW" else status.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = when (status) {
                                ProgramStatus.ONGOING -> NeuTheme.colors.limeInk
                                ProgramStatus.UPCOMING -> MaterialTheme.colorScheme.onPrimaryContainer
                                ProgramStatus.PAST -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "${program.ministry} · ${program.category}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Text(
                    text = program.title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(
                        text = ProgramDateHelper.formatDateRange(program.startEpochMs, program.endEpochMs),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(text = program.venue, style = MaterialTheme.typography.bodyMedium)
                }

                if (program.description.isNotBlank()) {
                    Text(
                        text = program.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (status != ProgramStatus.PAST) {
                    Text(
                        text = "Reminder lead time",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ProgramCategories.reminderLeadOptions) { (minutes, label) ->
                            val selected = chosenLead == minutes
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .height(48.dp)
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { chosenLead = minutes }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (status != ProgramStatus.PAST) {
                        Button(
                            onClick = { requestReminder(program, chosenLead) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("program_detail_reminder_button")
                        ) {
                            Icon(
                                imageVector = if (program.reminderEnabled) Icons.Filled.NotificationsActive else Icons.Outlined.Notifications,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (program.reminderEnabled) "Update / Cancel" else "Set Reminder")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            val shareText = buildString {
                                appendLine(program.title)
                                appendLine(ProgramDateHelper.formatDateRange(program.startEpochMs, program.endEpochMs))
                                appendLine(program.venue)
                                if (program.description.isNotBlank()) {
                                    appendLine()
                                    appendLine(program.description)
                                }
                                appendLine("— ZAFM Global Faith Ministries")
                            }
                            context.startActivity(
                                Intent.createChooser(
                                    Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    },
                                    "Share ${program.title}"
                                )
                            )
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share program", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share")
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDatePill(
    day: CalendarDayChip,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else dashboardCardColor(),
        border = BorderStroke(
            width = if (day.isToday && !selected) 1.5.dp else 1.dp,
            color = if (selected) Color.Transparent else if (day.isToday) MaterialTheme.colorScheme.secondary else dashboardBorderColor()
        ),
        modifier = Modifier
            .width(58.dp)
            .height(66.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("calendar_day_${day.dayKey}")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = day.dayOfWeekShort,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                color = if (selected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = day.dayNumber,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
            )
            if (day.programCount > 0) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (selected) NeuTheme.colors.limeAccent else MaterialTheme.colorScheme.secondary)
                )
            }
        }
    }
}

@Composable
private fun ProgramEventCard(
    program: ChurchProgram,
    status: ProgramStatus,
    onClick: () -> Unit,
    onToggleReminder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (monthShort, dayNum) = remember(program.startEpochMs) {
        ProgramDateHelper.formatDateBadge(program.startEpochMs)
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = dashboardCardColor(),
        border = BorderStroke(1.dp, dashboardBorderColor()),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("program_card_${program.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Bold emerald/gold calendar badge
            Box(
                modifier = Modifier
                    .width(58.dp)
                    .height(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = if (status == ProgramStatus.PAST) {
                                listOf(Color(0xFF6B726E), Color(0xFF4F5652))
                            } else {
                                listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd)
                            }
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = monthShort,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            fontSize = 10.sp
                        ),
                        color = NeuTheme.colors.goldHighlight
                    )
                    Text(
                        text = dayNum,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp
                        ),
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = when (status) {
                            ProgramStatus.ONGOING -> NeuTheme.colors.limeAccent
                            ProgramStatus.UPCOMING -> MaterialTheme.colorScheme.primaryContainer
                            ProgramStatus.PAST -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ) {
                        Text(
                            text = if (status == ProgramStatus.ONGOING) "LIVE" else program.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            ),
                            color = when (status) {
                                ProgramStatus.ONGOING -> NeuTheme.colors.limeInk
                                ProgramStatus.UPCOMING -> MaterialTheme.colorScheme.onPrimaryContainer
                                ProgramStatus.PAST -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = program.ministry,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = program.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${ProgramDateHelper.formatTimeOnly(program.startEpochMs)} · ${program.venue}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (status != ProgramStatus.PAST) {
                IconButton(
                    onClick = onToggleReminder,
                    modifier = Modifier.testTag("program_reminder_toggle_${program.id}")
                ) {
                    Icon(
                        imageVector = if (program.reminderEnabled) Icons.Filled.NotificationsActive else Icons.Outlined.Notifications,
                        contentDescription = if (program.reminderEnabled) "Cancel reminder" else "Set reminder",
                        tint = if (program.reminderEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
