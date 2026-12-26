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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.Hymn
import com.example.ui.HymnUiState
import com.example.ui.components.EditorialIconButton
import com.example.ui.components.WorshipSticker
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

    val pagerState = rememberPagerState(pageCount = { HOME_FEATURED_VERSES.size })

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(surfaceColor)
    ) {
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(
                    top = 0.dp,
                    bottom = if (floatingBarBottomSpace) 118.dp else 36.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Airy sanctuary editorial masthead + clean typographic Daily Scripture card
                item(key = "home_canopy") {
                    val isDark = NeuTheme.colors.isDark
                    val accentGold = if (isDark) gold else MaterialTheme.colorScheme.secondary
                    val accentEmerald = MaterialTheme.colorScheme.primary
                    val verseCardBg = if (isDark) Color(0xFF16231A) else Color(0xFFFAFBF8)
                    val verseCardBorder = if (isDark) gold.copy(alpha = 0.24f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.90f)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawBehind {
                                // Whisper-soft radial atmospheric light — no heavy box edge
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            accentGold.copy(alpha = if (isDark) 0.11f else 0.08f),
                                            Color.Transparent
                                        ),
                                        center = Offset(size.width * 0.90f, size.height * 0.06f),
                                        radius = size.width * 0.72f
                                    ),
                                    radius = size.width * 0.72f,
                                    center = Offset(size.width * 0.90f, size.height * 0.06f)
                                )
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            accentEmerald.copy(alpha = if (isDark) 0.10f else 0.05f),
                                            Color.Transparent
                                        ),
                                        center = Offset(size.width * 0.08f, size.height * 0.22f),
                                        radius = size.width * 0.55f
                                    ),
                                    radius = size.width * 0.55f,
                                    center = Offset(size.width * 0.08f, size.height * 0.22f)
                                )
                            }
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 20.dp)
                            .padding(top = 12.dp, bottom = 6.dp)
                    ) {
                        // Clean top brand row: crest + tracked brand title + tonal search/settings circles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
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
                                    text = stringResource(R.string.church_motto),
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

                        Spacer(modifier = Modifier.height(14.dp))

                        // Delicate emerald-to-gold hairline rule separating masthead from greeting
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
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

                        Spacer(modifier = Modifier.height(18.dp))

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

                        // Swipeable typographic Daily Scripture card — crisp, calm, zero noisy photo overlay
                        val verseCardInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                                .neuPressScale(verseCardInteraction, pressedScale = 0.985f)
                                .neumorphicRaised(
                                    cornerRadius = 22.dp,
                                    offset = 4.dp,
                                    blurRadius = 11.dp,
                                    surfaceColor = verseCardBg
                                )
                                .clip(RoundedCornerShape(22.dp))
                                .background(verseCardBg)
                                .border(
                                    width = 0.9.dp,
                                    color = verseCardBorder,
                                    shape = RoundedCornerShape(22.dp)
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
                            // Subtle vertical emerald-to-gold spine bar on the leading edge
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .fillMaxHeight()
                                    .width(4.5.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(accentEmerald, accentGold)
                                        )
                                    )
                            )

                            // Oversized whisper-soft editorial quotation mark watermark
                            Text(
                                text = "\u201C",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 108.sp,
                                    lineHeight = 108.sp
                                ),
                                color = accentGold.copy(alpha = if (isDark) 0.14f else 0.16f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-14).dp, y = (-18).dp)
                            )

                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxSize()
                            ) { page ->
                                val verse = HOME_FEATURED_VERSES[page]
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 30.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "DAILY SCRIPTURE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.4.sp
                                        ),
                                        color = accentEmerald
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = verse.quote,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = LoraFontFamily,
                                            fontStyle = FontStyle.Italic,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 15.5.sp,
                                            lineHeight = 22.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(7.dp))
                                    Text(
                                        text = "— ${verse.reference}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = accentGold
                                    )
                                }
                            }

                            // Pager indicator dots with fluid width & color transitions
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(start = 22.dp, bottom = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(HOME_FEATURED_VERSES.size) { idx ->
                                    val isCurrent = pagerState.currentPage == idx
                                    val dotWidth by animateDpAsState(
                                        targetValue = if (isCurrent) 20.dp else 5.dp,
                                        animationSpec = spring(
                                            dampingRatio = 0.78f,
                                            stiffness = Spring.StiffnessMediumLow
                                        ),
                                        label = "verse_dot_width_$idx"
                                    )
                                    val dotColor by animateColorAsState(
                                        targetValue = if (isCurrent) accentEmerald
                                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
                                        animationSpec = tween(200),
                                        label = "verse_dot_color_$idx"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .height(5.dp)
                                            .width(dotWidth)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 18.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.home_banner_read),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = accentEmerald
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = accentEmerald,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                // 3x2 Jewel-Tone Quick Action Grid matching Reference Screen 2
                item(key = "home_quick_grid") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HomeJewelTile(
                                icon = Icons.Filled.MusicNote,
                                title = stringResource(R.string.tile_hymns_title),
                                subtitle = "${uiState.allHymns.size} Shona hymns",
                                gradientColors = listOf(Color(0xFF158A3A), Color(0xFF064219)),
                                onClick = {
                                    haptics.lightTap()
                                    onOpenAllHymns()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_tile_hymns")
                            )
                            HomeJewelTile(
                                icon = Icons.AutoMirrored.Filled.MenuBook,
                                title = stringResource(R.string.tile_bible_title),
                                subtitle = stringResource(R.string.tile_bible_sub),
                                gradientColors = listOf(Color(0xFF7B3BC4), Color(0xFF421975)),
                                onClick = {
                                    haptics.lightTap()
                                    onOpenBible()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_tile_bible")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HomeJewelTile(
                                icon = Icons.Filled.CalendarMonth,
                                title = stringResource(R.string.tile_programs_title),
                                subtitle = stringResource(R.string.tile_programs_sub),
                                gradientColors = listOf(Color(0xFFD99A14), Color(0xFF8C5B04)),
                                onClick = {
                                    haptics.lightTap()
                                    onOpenPrograms()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_tile_programs")
                            )
                            HomeJewelTile(
                                icon = Icons.Filled.Headphones,
                                title = stringResource(R.string.tile_audio_title),
                                subtitle = if (audioHymns.isNotEmpty()) {
                                    "${audioHymns.size} offline tracks"
                                } else {
                                    stringResource(R.string.tile_audio_sub)
                                },
                                gradientColors = listOf(Color(0xFF1E60B8), Color(0xFF0E346E)),
                                onClick = {
                                    haptics.lightTap()
                                    onOpenAudioHymns()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_tile_audio")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HomeJewelTile(
                                icon = Icons.Filled.Favorite,
                                title = stringResource(R.string.tile_favorites_title),
                                subtitle = if (uiState.favoriteHymns.isNotEmpty()) {
                                    "${uiState.favoriteHymns.size} saved"
                                } else {
                                    stringResource(R.string.tile_favorites_sub)
                                },
                                gradientColors = listOf(Color(0xFFC22E5A), Color(0xFF7A1535)),
                                onClick = {
                                    haptics.lightTap()
                                    onOpenFavorites()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_tile_favorites")
                            )
                            HomeJewelTile(
                                icon = Icons.Filled.Dialpad,
                                title = stringResource(R.string.tile_jump_title),
                                subtitle = stringResource(R.string.tile_jump_sub),
                                gradientColors = listOf(Color(0xFF147E96), Color(0xFF0A4759)),
                                onClick = {
                                    haptics.lightTap()
                                    onOpenJumpDialog()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_tile_jump")
                            )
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
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Headphones,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.more_offline_audio).uppercase(),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            letterSpacing = 1.0.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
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

                // Interactive Worship Sticker Emblems Showcase
                item(key = "home_worship_stickers") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.home_sticker_section).uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.0.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .neumorphicRaised(cornerRadius = 24.dp, offset = 5.dp, blurRadius = 12.dp)
                                .border(
                                    width = 0.85.dp,
                                    color = gold.copy(alpha = if (NeuTheme.colors.isDark) 0.28f else 0.34f),
                                    shape = RoundedCornerShape(24.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Top
                        ) {
                            StickerShortcutBadge(
                                drawableRes = R.drawable.img_sticker_hymnal_dove,
                                label = stringResource(R.string.sticker_hymnal),
                                imageScale = 1.24f,
                                onClick = {
                                    haptics.lightTap()
                                    onOpenAllHymns()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_sticker_hymnal")
                            )
                            StickerShortcutBadge(
                                drawableRes = R.drawable.img_sticker_bible_lamp,
                                label = stringResource(R.string.sticker_scripture),
                                imageScale = 1.20f,
                                onClick = {
                                    haptics.lightTap()
                                    onOpenBible()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_sticker_scripture")
                            )
                            StickerShortcutBadge(
                                drawableRes = R.drawable.img_sticker_worship_heart,
                                label = stringResource(R.string.sticker_favorites),
                                imageScale = 1.28f,
                                onClick = {
                                    haptics.lightTap()
                                    onOpenFavorites()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_sticker_favorites")
                            )
                            StickerShortcutBadge(
                                drawableRes = R.drawable.img_sticker_calendar_faith,
                                label = stringResource(R.string.sticker_programs),
                                imageScale = 1.26f,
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

@Composable
private fun StickerShortcutBadge(
    drawableRes: Int,
    label: String,
    imageScale: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .neuPressScale(interactionSource, pressedScale = 0.94f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        WorshipSticker(
            drawableRes = drawableRes,
            contentDescription = label,
            size = 64.dp,
            imageScale = imageScale
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HomeJewelTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(22.dp)
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .height(108.dp)
            .neuPressScale(interactionSource, pressedScale = 0.96f)
            .neumorphicRaised(cornerRadius = 22.dp, offset = 4.dp, blurRadius = 11.dp)
            .clip(shape)
            .background(Brush.linearGradient(colors = gradientColors))
            .drawBehind {
                // Soft upper-left glass highlight glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.20f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.16f, size.height * 0.12f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.16f, size.height * 0.12f)
                )
                // Delicate lower-right translucent medallion ring
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = size.height * 0.52f,
                    center = Offset(size.width * 0.92f, size.height * 0.95f)
                )
            }
            .border(
                width = 0.9.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.34f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(
                        width = 0.75.dp,
                        color = Color.White.copy(alpha = 0.28f),
                        shape = RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = Color.White.copy(alpha = 0.88f),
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
