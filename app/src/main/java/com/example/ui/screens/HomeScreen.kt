package com.example.ui.screens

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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.example.model.AnnouncementPriority
import com.example.model.DateFormatters
import com.example.model.Hymn
import com.example.model.ProgramBucket
import com.example.ui.HymnUiState
import com.example.ui.MinistryUiState
import com.example.ui.components.EditorialIconButton
import com.example.ui.components.ZafmLogoBadge
import com.example.ui.navigation.lightTap
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.neuPressScale
import com.example.ui.theme.neumorphicRaised
import java.util.Calendar

private data class FeaturedVerse(
    val quote: String,
    val reference: String
)

private val HOME_FEATURED_VERSES = listOf(
    FeaturedVerse(
        quote = "\"For with God nothing shall be impossible.\"",
        reference = "Luke 1:37"
    ),
    FeaturedVerse(
        quote = "\"Let the Word of Christ dwell in you richly, singing psalms and hymns with grace in your hearts.\"",
        reference = "Colossians 3:16"
    ),
    FeaturedVerse(
        quote = "\"Speaking to one another in psalms and hymns and spiritual songs, making melody in your heart.\"",
        reference = "Ephesians 5:19"
    )
)

@Composable
fun HomeScreen(
    uiState: HymnUiState,
    ministryState: MinistryUiState = MinistryUiState(),
    listState: LazyListState,
    floatingBarBottomSpace: Boolean,
    onOpenAllHymns: () -> Unit,
    onOpenAudioHymns: () -> Unit,
    onOpenBible: () -> Unit,
    onOpenPrograms: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenJumpDialog: () -> Unit,
    onOpenSearch: () -> Unit,
    onHymnClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val surfaceColor = NeuTheme.colors.surface
    val gold = NeuTheme.colors.goldHighlight
    val audioHymns = remember(uiState.allHymns) { uiState.allHymns.filter { it.hasAudio } }
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    val featuredVerses = remember(ministryState.appContent) {
        val remote = ministryState.appContent
        if (remote != null && remote.dailyVerseQuote.isNotBlank()) {
            val remoteItem = FeaturedVerse(
                quote = "\"${remote.dailyVerseQuote.trim().trim('"')}\"",
                reference = remote.dailyVerseRef.ifBlank { "ZAFM Daily Word" }
            )
            listOf(remoteItem) + HOME_FEATURED_VERSES.drop(1)
        } else {
            HOME_FEATURED_VERSES
        }
    }
    val nextProgram = remember(ministryState.programs) {
        val now = System.currentTimeMillis()
        ministryState.programs
            .filter {
                val b = it.bucketAt(now)
                b == ProgramBucket.ONGOING || b == ProgramBucket.UPCOMING
            }
            .minByOrNull { it.startAtMs }
    }
    val topAnnouncement = remember(ministryState.announcements) {
        ministryState.activeAnnouncements.firstOrNull()
    }
    val mottoText = ministryState.appContent?.churchMotto?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.church_motto)

    val pagerState = rememberPagerState(pageCount = { featuredVerses.size })

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(surfaceColor)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            val isDark = NeuTheme.colors.isDark
            val accentGold = if (isDark) gold else MaterialTheme.colorScheme.secondary
            val accentEmerald = MaterialTheme.colorScheme.primary

            // Fixed sanctuary masthead bar — never scrolls away
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(surfaceColor)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accentGold.copy(alpha = if (isDark) 0.11f else 0.08f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.90f, 0f),
                                radius = size.width * 0.68f
                            ),
                            radius = size.width * 0.68f,
                            center = Offset(size.width * 0.90f, 0f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accentEmerald.copy(alpha = if (isDark) 0.10f else 0.05f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.08f, size.height * 0.5f),
                                radius = size.width * 0.52f
                            ),
                            radius = size.width * 0.52f,
                            center = Offset(size.width * 0.08f, size.height * 0.5f)
                        )
                    }
                    .windowInsetsPadding(WindowInsets.statusBars),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .padding(horizontal = 20.dp)
                        .padding(top = 12.dp, bottom = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ZafmLogoBadge(size = 40.dp)
                    Spacer(modifier = Modifier.width(11.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_name).uppercase(),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.4.sp,
                                fontSize = 12.5.sp
                            ),
                            color = accentEmerald,
                            maxLines = 1
                        )
                        Text(
                            text = mottoText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = LoraFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 11.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    EditorialIconButton(
                        icon = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.search_hymns_desc),
                        onClick = {
                            haptics.lightTap()
                            onOpenSearch()
                        },
                        testTag = "home_search_button"
                    )
                    EditorialIconButton(
                        icon = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.nav_settings),
                        onClick = {
                            haptics.lightTap()
                            onOpenSettings()
                        },
                        testTag = "home_settings_button"
                    )
                }

                // Delicate emerald-to-gold hairline rule separating fixed header from content
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .padding(horizontal = 20.dp)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    accentEmerald.copy(alpha = if (isDark) 0.35f else 0.22f),
                                    accentGold.copy(alpha = if (isDark) 0.32f else 0.26f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .align(Alignment.CenterHorizontally),
                    contentPadding = PaddingValues(
                        top = 14.dp,
                        bottom = if (floatingBarBottomSpace) 118.dp else 36.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Editorial photographic greeting + Daily Scripture hero
                    item(key = "home_canopy") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .padding(bottom = 6.dp)
                        ) {

                        // Refined editorial greeting
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(2.dp)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(accentGold)
                            )
                            Text(
                                text = stringResource(R.string.home_family_subtitle).uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.4.sp,
                                    fontSize = 10.5.sp
                                ),
                                color = accentGold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 32.sp,
                                lineHeight = 36.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Editorial Photographic Daily Scripture Hero (real sunrise worship art)
                        val verseCardInteraction = remember { MutableInteractionSource() }
                        val sunrisePreview = if (LocalInspectionMode.current) {
                            painterResource(id = R.drawable.img_worship_sunrise)
                        } else null
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(186.dp)
                                .neuPressScale(verseCardInteraction, pressedScale = 0.985f)
                                .neumorphicRaised(
                                    cornerRadius = 26.dp,
                                    offset = 5.dp,
                                    blurRadius = 13.dp
                                )
                                .clip(RoundedCornerShape(26.dp))
                                .border(
                                    width = 0.9.dp,
                                    color = gold.copy(alpha = 0.42f),
                                    shape = RoundedCornerShape(26.dp)
                                )
                                .clickable(
                                    interactionSource = verseCardInteraction,
                                    indication = null
                                ) {
                                    haptics.lightTap()
                                    onOpenBible()
                                }
                                .testTag("home_featured_verse_banner")
                        ) {
                            AsyncImage(
                                model = R.drawable.img_worship_sunrise,
                                contentDescription = null,
                                placeholder = sunrisePreview,
                                error = sunrisePreview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                            // Architectural deep-emerald scrim keeps serif copy luminous & legible
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color(0x45052010),
                                                Color(0xA6052010),
                                                Color(0xE8041A0C)
                                            )
                                        )
                                    )
                            )

                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxSize()
                            ) { page ->
                                val verse = featuredVerses[page]
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 34.dp),
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(16.dp)
                                                .height(1.5.dp)
                                                .background(gold)
                                        )
                                        Text(
                                            text = "DAILY SCRIPTURE",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 1.6.sp
                                            ),
                                            color = gold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = verse.quote,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = PlayfairDisplayFontFamily,
                                            fontStyle = FontStyle.Italic,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 19.sp,
                                            lineHeight = 25.sp
                                        ),
                                        color = Color.White,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "— ${verse.reference}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.4.sp
                                        ),
                                        color = gold
                                    )
                                }
                            }

                            // Fluid pager dots on dark emerald scrim
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(start = 22.dp, bottom = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(featuredVerses.size) { idx ->
                                    val isCurrent = pagerState.currentPage == idx
                                    val dotWidth by animateDpAsState(
                                        targetValue = if (isCurrent) 22.dp else 5.dp,
                                        animationSpec = spring(
                                            dampingRatio = 0.78f,
                                            stiffness = Spring.StiffnessMediumLow
                                        ),
                                        label = "verse_dot_width_$idx"
                                    )
                                    val dotColor by animateColorAsState(
                                        targetValue = if (isCurrent) gold
                                        else Color.White.copy(alpha = 0.36f),
                                        animationSpec = tween(200),
                                        label = "verse_dot_color_$idx"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .height(4.dp)
                                            .width(dotWidth)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 18.dp, bottom = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.home_banner_read),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.4.sp
                                    ),
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = gold,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                // Asymmetric Sanctuary Photo Bento (replaces generic 3x2 rainbow tile grid)
                item(key = "home_quick_grid") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(206.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Tall Left Feature: Shona Hymnal with real worship hands photograph
                            EditorialPhotoBentoCard(
                                imageRes = R.drawable.img_worship_hands,
                                eyebrow = "HYMNAL",
                                title = stringResource(R.string.tile_hymns_title),
                                subtitle = "${uiState.allHymns.size} Shona hymns",
                                watermark = "01",
                                onClick = {
                                    haptics.lightTap()
                                    onOpenAllHymns()
                                },
                                modifier = Modifier
                                    .weight(1.22f)
                                    .fillMaxHeight()
                                    .testTag("home_tile_hymns")
                            )

                            // Right Column: Holy Bible photo card + architectural Jump-to-Number tile
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                EditorialPhotoBentoCard(
                                    imageRes = R.drawable.img_open_bible,
                                    eyebrow = "SCRIPTURE",
                                    title = stringResource(R.string.tile_bible_title),
                                    subtitle = "EN · SN · Live",
                                    watermark = null,
                                    compact = true,
                                    onClick = {
                                        haptics.lightTap()
                                        onOpenBible()
                                    },
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .fillMaxWidth()
                                        .testTag("home_tile_bible")
                                )

                                // Sculpted Emerald Index Tile — Jump to Hymn #
                                val jumpInteraction = remember { MutableInteractionSource() }
                                Box(
                                    modifier = Modifier
                                        .weight(0.95f)
                                        .fillMaxWidth()
                                        .neuPressScale(jumpInteraction, pressedScale = 0.96f)
                                        .neumorphicRaised(cornerRadius = 22.dp, offset = 4.dp, blurRadius = 11.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(Color(0xFF0E5326), Color(0xFF062912))
                                            )
                                        )
                                        .border(
                                            width = 0.85.dp,
                                            color = gold.copy(alpha = 0.40f),
                                            shape = RoundedCornerShape(22.dp)
                                        )
                                        .clickable(
                                            interactionSource = jumpInteraction,
                                            indication = null
                                        ) {
                                            haptics.lightTap()
                                            onOpenJumpDialog()
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("home_tile_jump")
                                ) {
                                    Text(
                                        text = "#",
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontFamily = PlayfairDisplayFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 54.sp
                                        ),
                                        color = gold.copy(alpha = 0.16f),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .offset(x = 4.dp, y = 10.dp)
                                    )
                                    Column(
                                        modifier = Modifier.align(Alignment.CenterStart),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Dialpad,
                                                contentDescription = null,
                                                tint = gold,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "QUICK OPEN",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 8.5.sp,
                                                    letterSpacing = 1.1.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = gold
                                            )
                                        }
                                        Text(
                                            text = stringResource(R.string.tile_jump_title),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = PlayfairDisplayFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.5.sp
                                            ),
                                            color = Color.White,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        // Quiet Editorial Ledger Bar (Programs · Audio · Saved) with hairline dividers
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .neumorphicRaised(cornerRadius = 20.dp, offset = 3.5.dp, blurRadius = 10.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    width = 0.75.dp,
                                    color = if (isDark) gold.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EditorialLedgerAction(
                                icon = Icons.Filled.CalendarMonth,
                                title = stringResource(R.string.tile_programs_title),
                                caption = "Gatherings",
                                onClick = {
                                    haptics.lightTap()
                                    onOpenPrograms()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_tile_programs")
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(34.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                            )
                            EditorialLedgerAction(
                                icon = Icons.Filled.Headphones,
                                title = stringResource(R.string.tile_audio_title),
                                caption = if (audioHymns.isNotEmpty()) "${audioHymns.size} tracks" else "Offline",
                                onClick = {
                                    haptics.lightTap()
                                    onOpenAudioHymns()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_tile_audio")
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(34.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                            )
                            EditorialLedgerAction(
                                icon = Icons.Filled.Favorite,
                                title = stringResource(R.string.tile_favorites_title),
                                caption = if (uiState.favoriteHymns.isNotEmpty()) "${uiState.favoriteHymns.size} saved" else "Empty",
                                onClick = {
                                    haptics.lightTap()
                                    onOpenFavorites()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_tile_favorites")
                            )
                        }
                    }
                }

                // Live Announcement & Next Upcoming Program from Supabase
                if (topAnnouncement != null || nextProgram != null) {
                    item(key = "home_live_church_updates") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            topAnnouncement?.let { notice ->
                                val urgent = notice.priority == AnnouncementPriority.URGENT
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (urgent) MaterialTheme.colorScheme.error.copy(alpha = 0.11f)
                                            else gold.copy(alpha = if (isDark) 0.14f else 0.16f)
                                        )
                                        .border(
                                            0.8.dp,
                                            if (urgent) MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                                            else gold.copy(alpha = 0.45f),
                                            RoundedCornerShape(16.dp)
                                        )
                                        .clickable {
                                            haptics.lightTap()
                                            onOpenPrograms()
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                        .testTag("home_announcement_card"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = if (urgent) "URGENT" else "NOTICE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 9.5.sp,
                                            letterSpacing = 0.8.sp
                                        ),
                                        color = if (urgent) MaterialTheme.colorScheme.error
                                        else if (isDark) gold else Color(0xFF7D5804)
                                    )
                                    Text(
                                        text = notice.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            nextProgram?.let { prog ->
                                val (monthLabel, dayLabel) = DateFormatters.formatMonthDayBadge(prog.startAtMs)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .neumorphicRaised(cornerRadius = 20.dp, offset = 3.5.dp, blurRadius = 10.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .border(0.75.dp, gold.copy(alpha = 0.34f), RoundedCornerShape(20.dp))
                                        .clickable {
                                            haptics.lightTap()
                                            onOpenPrograms()
                                        }
                                        .padding(14.dp)
                                        .testTag("home_next_program_card"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .width(50.dp)
                                            .height(54.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Brush.verticalGradient(listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd))),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(monthLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = gold)
                                        Text(dayLabel, style = MaterialTheme.typography.titleMedium.copy(fontFamily = PlayfairDisplayFontFamily, fontWeight = FontWeight.Bold), color = Color.White)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "NEXT PROGRAM · ${prog.category.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.9.sp),
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = prog.title,
                                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = PlayfairDisplayFontFamily, fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = prog.formattedTimeRange() + if (prog.location.isNotBlank()) " · ${prog.location}" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Open programs",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Listen Offline Spotlight (direct one-tap access to real bundled MP3 hymns)
                if (audioHymns.isNotEmpty()) {
                    item(key = "home_audio_spotlight") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    val audioPreview = if (LocalInspectionMode.current) {
                                        painterResource(id = R.drawable.img_3d_audio_headphones)
                                    } else null
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(
                                                0.9.dp,
                                                NeuTheme.colors.goldHighlight.copy(alpha = 0.55f),
                                                RoundedCornerShape(12.dp)
                                            )
                                    ) {
                                        AsyncImage(
                                            model = R.drawable.img_3d_audio_headphones,
                                            contentDescription = stringResource(R.string.more_offline_audio),
                                            placeholder = audioPreview,
                                            error = audioPreview,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = stringResource(R.string.more_offline_audio).uppercase(),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                letterSpacing = 1.0.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "${audioHymns.size} bundled offline tracks",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            haptics.lightTap()
                                            onOpenAudioHymns()
                                        }
                                        .padding(horizontal = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "See all",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }

                            audioHymns.forEach { hymn ->
                                AudioSpotlightRow(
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

                // Recently Sung horizontal carousel
                if (uiState.recentHymns.isNotEmpty()) {
                    item(key = "home_recents") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.History,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.recently_sung).uppercase(),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            letterSpacing = 1.0.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Text(
                                    text = "${uiState.recentHymns.take(6).size} recent",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)
                            ) {
                                items(uiState.recentHymns.take(6), key = { "home_recent_${it.id}" }) { recent ->
                                    RecentHymnTile(
                                        hymn = recent,
                                        onClick = { onHymnClick(recent.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Sanctuary Highlights — dual editorial visual feature cards (replaces sticker strip)
                item(key = "home_worship_stickers") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "EXPLORE SANCTUARY",
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SanctuaryHighlightCard(
                                imageRes = R.drawable.img_3d_bible_downloads,
                                tag = "LANGUAGES",
                                title = "Global Bibles",
                                subtitle = "Ndebele, Zulu & more",
                                onClick = {
                                    haptics.lightTap()
                                    onOpenBible()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_sticker_scripture")
                            )
                            SanctuaryHighlightCard(
                                imageRes = R.drawable.img_3d_ministry_community,
                                tag = "FELLOWSHIP",
                                title = "Church Life",
                                subtitle = "Services & gatherings",
                                onClick = {
                                    haptics.lightTap()
                                    onOpenPrograms()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_sticker_programs")
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun EditorialPhotoBentoCard(
    imageRes: Int,
    eyebrow: String,
    title: String,
    subtitle: String,
    watermark: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val gold = NeuTheme.colors.goldHighlight
    val shape = RoundedCornerShape(24.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val preview = if (LocalInspectionMode.current) painterResource(id = imageRes) else null

    Box(
        modifier = modifier
            .neuPressScale(interactionSource, pressedScale = 0.965f)
            .neumorphicRaised(cornerRadius = 24.dp, offset = 4.5.dp, blurRadius = 12.dp)
            .clip(shape)
            .border(
                width = 0.9.dp,
                color = gold.copy(alpha = 0.36f),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        AsyncImage(
            model = imageRes,
            contentDescription = title,
            placeholder = preview,
            error = preview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x28052010),
                            Color(0x88052010),
                            Color(0xEC03180B)
                        )
                    )
                )
        )
        if (!watermark.isNullOrBlank()) {
            Text(
                text = watermark,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 64.sp,
                    lineHeight = 64.sp
                ),
                color = Color.White.copy(alpha = 0.14f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 12.dp)
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 15.dp, vertical = if (compact) 12.dp else 15.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = eyebrow,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.5.sp,
                    letterSpacing = 1.3.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = gold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 17.sp else 21.sp,
                            lineHeight = if (compact) 20.sp else 24.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = Color.White.copy(alpha = 0.86f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!compact) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(gold.copy(alpha = 0.22f))
                            .border(0.75.dp, gold.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = gold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialLedgerAction(
    icon: ImageVector,
    title: String,
    caption: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .heightIn(min = 66.dp)
            .neuPressScale(interactionSource, pressedScale = 0.95f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SanctuaryHighlightCard(
    imageRes: Int,
    tag: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gold = NeuTheme.colors.goldHighlight
    val shape = RoundedCornerShape(22.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val preview = if (LocalInspectionMode.current) painterResource(id = imageRes) else null

    Column(
        modifier = modifier
            .neuPressScale(interactionSource, pressedScale = 0.965f)
            .neumorphicRaised(cornerRadius = 22.dp, offset = 4.dp, blurRadius = 11.dp)
            .clip(shape)
            .border(
                width = 0.8.dp,
                color = gold.copy(alpha = 0.30f),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(15.dp))
        ) {
            AsyncImage(
                model = imageRes,
                contentDescription = title,
                placeholder = preview,
                error = preview,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.5.sp,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = if (NeuTheme.colors.isDark) gold else Color(0xFF8C5B04)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AudioSpotlightRow(
    hymn: Hymn,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val lime = NeuTheme.colors.limeAccent
    val limeInk = NeuTheme.colors.limeInk
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .neuPressScale(interactionSource, pressedScale = 0.975f)
            .neumorphicRaised(cornerRadius = 18.dp, offset = 4.dp, blurRadius = 10.dp)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("home_audio_track_${hymn.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(lime, Color(0xFF4BB403))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = stringResource(R.string.audio_play),
                tint = limeInk,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = hymn.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Page ${hymn.pageNumber} · Offline recording",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = NeuTheme.colors.numberBadgeBg
        ) {
            Text(
                text = "%03d".format(hymn.pageNumber),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.ExtraBold
                ),
                color = if (NeuTheme.colors.isDark) NeuTheme.colors.goldHighlight else NeuTheme.colors.brandEnd,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
            )
        }
    }
}

/**
 * Uniform-height editorial ZAFM Recently Sung card with emerald-to-obsidian sheen,
 * delicate metallic gold rim, oversized watermark page number, lyric preview, and Resume cue.
 */
@Composable
fun RecentHymnTile(
    hymn: Hymn,
    onClick: () -> Unit
) {
    val gold = NeuTheme.colors.goldHighlight
    val shape = RoundedCornerShape(22.dp)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .width(214.dp)
            .height(144.dp)
            .neuPressScale(interactionSource, pressedScale = 0.965f)
            .neumorphicRaised(
                cornerRadius = 22.dp,
                offset = 5.dp,
                blurRadius = 11.dp
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF137332),
                        NeuTheme.colors.brandStart,
                        NeuTheme.colors.brandEnd
                    )
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            gold.copy(alpha = 0.20f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.14f, size.height * 0.08f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.14f, size.height * 0.08f)
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        gold.copy(alpha = 0.55f),
                        Color.White.copy(alpha = 0.12f),
                        gold.copy(alpha = 0.22f)
                    )
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("recent_hymn_tile_${hymn.id}")
    ) {
        Text(
            text = hymn.pageNumber.toString(),
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 72.sp,
                lineHeight = 72.sp
            ),
            color = Color.White.copy(alpha = 0.09f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-8).dp, y = 12.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "PAGE ${hymn.pageNumber}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.9.sp,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = gold
                    )
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                    Text(
                        text = hymn.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.6.sp,
                            fontSize = 10.sp
                        ),
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1
                    )
                    if (hymn.hasAudio) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = stringResource(R.string.audio_badge),
                            tint = gold,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                ZafmLogoBadge(size = 24.dp)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = hymn.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    lineHeight = 21.sp
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = hymn.previewLine,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = LoraFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = 12.sp
                ),
                color = Color.White.copy(alpha = 0.76f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Resume",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.4.sp
                    ),
                    color = gold
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = gold,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}
