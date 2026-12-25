package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.home.DevotionalPreview
import com.example.home.HomeUiState
import com.example.home.WorshipNotice
import com.example.ui.components.NeuSheetGrabber
import com.example.ui.components.ZafmLogoBadge
import com.example.ui.navigation.lightTap
import com.example.ui.screens.home.DailyVerseCard
import com.example.ui.screens.home.DevotionalPreviewCard
import com.example.ui.screens.home.FeaturedWorshipBanner
import com.example.ui.screens.home.HomeErrorState
import com.example.ui.screens.home.HomeLoadingState
import com.example.ui.screens.home.QuickAccessCard
import com.example.ui.screens.home.RecentHymnsEmptyState
import com.example.ui.screens.home.RecentPlayedHymnCompactCard
import com.example.ui.screens.home.TodayProgramCard
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme

/**
 * Clean, youth-friendly ZAFM Home dashboard driven by [HomeUiState] StateFlow.
 * Avoids heavy stacked gradients while highlighting emerald green and gold branding.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeState: HomeUiState,
    listState: LazyListState,
    floatingBarBottomSpace: Boolean,
    onRetry: () -> Unit,
    onOpenHymns: () -> Unit,
    onOpenAudioHymns: () -> Unit,
    onOpenBible: () -> Unit,
    onOpenPrograms: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenProfileSettings: () -> Unit,
    onHymnClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var activeDevotional by remember { mutableStateOf<DevotionalPreview?>(null) }

    val canvasColor = if (NeuTheme.colors.isDark) Color(0xFF0F1712) else Color(0xFFF6F8F5)
    val canopyBg = if (NeuTheme.colors.isDark) Color(0xFF0A3317) else Color(0xFF0B5624)
    val gold = NeuTheme.colors.goldHighlight

    val unreadCount = (homeState as? HomeUiState.Success)?.data?.unreadNoticeCount ?: 0
    val notices: List<WorshipNotice> = (homeState as? HomeUiState.Success)?.data?.notices.orEmpty()
    val greetingText = (homeState as? HomeUiState.Success)?.data?.greeting ?: "Welcome"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(canvasColor)
    ) {
        // Solid emerald brand header with logo, greeting, notification & profile actions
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
                    .padding(start = 18.dp, end = 12.dp, top = 10.dp, bottom = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ZafmLogoBadge(size = 44.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.church_motto),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = LoraFontFamily,
                                fontStyle = FontStyle.Italic
                            ),
                            color = gold,
                            maxLines = 1
                        )
                    }

                    IconButton(
                        onClick = {
                            haptics.lightTap()
                            showNotificationsSheet = true
                        },
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(0.75.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (unreadCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(containerColor = gold) {
                                            Text(
                                                text = unreadCount.toString(),
                                                color = Color(0xFF1F1602)
                                            )
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Notifications,
                                        contentDescription = "Notifications",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = "Notifications",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            haptics.lightTap()
                            onOpenProfileSettings()
                        },
                        modifier = Modifier.testTag("home_profile_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(0.75.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Profile and settings",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = greetingText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp
                    ),
                    color = Color.White,
                    modifier = Modifier.testTag("home_greeting_text")
                )
                Text(
                    text = stringResource(R.string.home_welcome_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.84f)
                )
            }
        }

        when (homeState) {
            is HomeUiState.Loading -> {
                HomeLoadingState(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }

            is HomeUiState.Error -> {
                HomeErrorState(
                    message = homeState.message,
                    onRetry = {
                        haptics.lightTap()
                        onRetry()
                    },
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }

            is HomeUiState.Success -> {
                val data = homeState.data
                val snapshot = data.hymnSnapshot

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .align(Alignment.CenterHorizontally)
                        .testTag("home_dashboard_list"),
                    contentPadding = PaddingValues(
                        top = 18.dp,
                        bottom = if (floatingBarBottomSpace) 112.dp else 32.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Featured Worship Banner
                    item(key = "featured_banner") {
                        FeaturedWorshipBanner(
                            title = data.featuredTitle,
                            subtitle = data.featuredSubtitle,
                            audioCount = snapshot.offlineAudioCount,
                            onExploreHymns = {
                                haptics.lightTap()
                                onOpenHymns()
                            },
                            onListenOffline = {
                                haptics.lightTap()
                                onOpenAudioHymns()
                            },
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                    }

                    // Daily Bible Verse
                    item(key = "daily_verse") {
                        DailyVerseCard(
                            verse = data.dailyVerse,
                            onReadScripture = {
                                haptics.lightTap()
                                onOpenBible()
                            },
                            onShareVerse = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "\"${data.dailyVerse.quote}\"\n— ${data.dailyVerse.reference}\n\nShared from ZAFM Hymns"
                                    )
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Bible Verse"))
                            },
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                    }

                    // Four Quick-Access Cards (Hymns, Bible, Programs, Favorites)
                    item(key = "quick_access_grid") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "QUICK ACCESS",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    letterSpacing = 1.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                QuickAccessCard(
                                    icon = Icons.Filled.MusicNote,
                                    iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    iconBg = MaterialTheme.colorScheme.primaryContainer,
                                    title = stringResource(R.string.tile_hymns_title),
                                    subtitle = if (snapshot.totalHymns > 0) {
                                        "${snapshot.totalHymns} hymns"
                                    } else {
                                        "Browse catalog"
                                    },
                                    onClick = {
                                        haptics.lightTap()
                                        onOpenHymns()
                                    },
                                    modifier = Modifier.weight(1f),
                                    testTag = "home_tile_hymns"
                                )
                                QuickAccessCard(
                                    icon = Icons.Filled.MenuBook,
                                    iconTint = if (NeuTheme.colors.isDark) Color(0xFFD2F5DC) else Color(0xFF0A4720),
                                    iconBg = if (NeuTheme.colors.isDark) Color(0xFF1A4226) else Color(0xFFDCEEE0),
                                    title = stringResource(R.string.nav_bible),
                                    subtitle = "Scripture & notes",
                                    onClick = {
                                        haptics.lightTap()
                                        onOpenBible()
                                    },
                                    modifier = Modifier.weight(1f),
                                    testTag = "home_tile_bible"
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                QuickAccessCard(
                                    icon = Icons.Filled.CalendarToday,
                                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    iconBg = MaterialTheme.colorScheme.secondaryContainer,
                                    title = stringResource(R.string.nav_programs),
                                    subtitle = "Church schedule",
                                    onClick = {
                                        haptics.lightTap()
                                        onOpenPrograms()
                                    },
                                    modifier = Modifier.weight(1f),
                                    testTag = "home_tile_programs"
                                )
                                QuickAccessCard(
                                    icon = Icons.Filled.Favorite,
                                    iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    iconBg = MaterialTheme.colorScheme.tertiaryContainer,
                                    title = stringResource(R.string.tile_favorites_title),
                                    subtitle = if (snapshot.favoriteCount > 0) {
                                        "${snapshot.favoriteCount} saved"
                                    } else {
                                        "Saved hymns"
                                    },
                                    onClick = {
                                        haptics.lightTap()
                                        onOpenFavorites()
                                    },
                                    modifier = Modifier.weight(1f),
                                    testTag = "home_tile_favorites"
                                )
                            }
                        }
                    }

                    // Today's Church Program (honest empty state when unpublished)
                    item(key = "today_program") {
                        TodayProgramCard(
                            program = data.todayProgram,
                            onOpenPrograms = {
                                haptics.lightTap()
                                onOpenPrograms()
                            },
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                    }

                    // Recently Played / Sung Hymns (with clean empty state)
                    item(key = "recent_hymns") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "RECENTLY PLAYED HYMNS",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        letterSpacing = 1.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (snapshot.recentHymns.isNotEmpty()) {
                                    TextButton(
                                        onClick = {
                                            haptics.lightTap()
                                            onOpenHymns()
                                        },
                                        modifier = Modifier.testTag("home_recent_see_all")
                                    ) {
                                        Text("See all")
                                    }
                                }
                            }

                            if (snapshot.recentHymns.isEmpty()) {
                                RecentHymnsEmptyState(
                                    onBrowseHymns = {
                                        haptics.lightTap()
                                        onOpenHymns()
                                    },
                                    modifier = Modifier.padding(horizontal = 18.dp)
                                )
                            } else {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(horizontal = 18.dp)
                                ) {
                                    items(
                                        items = snapshot.recentHymns.take(6),
                                        key = { "home_recent_${it.id}" }
                                    ) { hymn ->
                                        RecentPlayedHymnCompactCard(
                                            hymn = hymn,
                                            onClick = {
                                                haptics.lightTap()
                                                onHymnClick(hymn.id)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Daily Devotional Preview
                    data.devotional?.let { devotional ->
                        item(key = "daily_devotional") {
                            DevotionalPreviewCard(
                                devotional = devotional,
                                onReadMore = {
                                    haptics.lightTap()
                                    activeDevotional = devotional
                                },
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = { NeuSheetGrabber() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 28.dp)
                    .testTag("notifications_sheet"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Notifications",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (notices.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "No new announcements",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Official church updates from ZAFM Global Faith Ministries will appear here once published.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    notices.forEach { notice ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = notice.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = notice.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    activeDevotional?.let { dev ->
        ModalBottomSheet(
            onDismissRequest = { activeDevotional = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = { NeuSheetGrabber() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 28.dp)
                    .testTag("devotional_sheet"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (dev.isSampleContent) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "Scripture-based sample reflection",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = dev.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "“${dev.scriptureQuote}”",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = LoraFontFamily,
                        fontStyle = FontStyle.Italic
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = dev.scriptureReference,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = dev.reflectionBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "${dev.title}\n\"${dev.scriptureQuote}\" — ${dev.scriptureReference}\n\n${dev.reflectionBody}"
                            )
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Reflection"))
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share Reflection")
                }
            }
        }
    }
}
