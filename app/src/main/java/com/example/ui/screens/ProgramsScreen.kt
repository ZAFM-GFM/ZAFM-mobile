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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.EditorialBadgePill
import com.example.ui.components.EditorialSegmentedTabs
import com.example.ui.components.EditorialSubScreenHeader
import com.example.ui.components.WorshipSticker
import com.example.ui.navigation.lightTap
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.neuPressScale
import com.example.ui.theme.neumorphicRaised
import java.util.Calendar
import java.util.Locale

private enum class ProgramBucket(val label: String) {
    UPCOMING("Upcoming"),
    ONGOING("Ongoing"),
    PAST("Past")
}

private val PROGRAM_CATEGORIES = listOf("All", "Worship", "Youth", "Prayer", "Outreach")

private data class CalendarStripDay(
    val offsetDays: Int,
    val dayShort: String,
    val dateNumber: String,
    val isToday: Boolean
)

@Composable
fun ProgramsScreen(
    listState: LazyListState,
    floatingBarBottomSpace: Boolean,
    onBackToHome: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val gold = NeuTheme.colors.goldHighlight
    val isDark = NeuTheme.colors.isDark

    var selectedBucket by remember { mutableStateOf(ProgramBucket.UPCOMING) }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedDayOffset by remember { mutableIntStateOf(0) }

    BackHandler(onBack = onBackToHome)

    val currentMonthLabel = remember {
        val cal = Calendar.getInstance()
        val month = cal.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.getDefault()) ?: ""
        val year = cal.get(Calendar.YEAR)
        "$month $year".uppercase(Locale.getDefault())
    }
    val weekDays = remember {
        val cal = Calendar.getInstance()
        (-1..5).map { offset ->
            val dayCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
            CalendarStripDay(
                offsetDays = offset,
                dayShort = dayCal.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.getDefault()) ?: "",
                dateNumber = dayCal.get(Calendar.DAY_OF_MONTH).toString(),
                isToday = offset == 0
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NeuTheme.colors.surface)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Fixed sanctuary editorial header — stays pinned while scrolling
            EditorialSubScreenHeader(
                eyebrow = stringResource(R.string.programs_subtitle),
                title = stringResource(R.string.programs_title),
                onBack = onBackToHome,
                backTestTag = "programs_back_home_button",
                trailing = {
                    EditorialBadgePill(
                        text = stringResource(R.string.programs_offline_badge),
                        goldTone = true,
                        modifier = Modifier.padding(end = 10.dp)
                    )
                },
                belowBar = {
                    EditorialSegmentedTabs(
                        items = ProgramBucket.entries,
                        selectedItem = selectedBucket,
                        labelFor = { it.label },
                        testTagFor = { "programs_tab_${it.name.lowercase()}" },
                        onSelect = { bucket ->
                            haptics.lightTap()
                            selectedBucket = bucket
                        },
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                }
            )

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

            // Interactive weekly calendar strip with Month/Year label
            item(key = "programs_calendar_strip") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(gold)
                        )
                        Text(
                            text = currentMonthLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.1.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp)
                    ) {
                    items(weekDays, key = { it.offsetDays }) { day ->
                        val isSelected = selectedDayOffset == day.offsetDays
                        val dayInteraction = remember { MutableInteractionSource() }
                        Column(
                            modifier = Modifier
                                .width(52.dp)
                                .height(72.dp)
                                .neuPressScale(dayInteraction, pressedScale = 0.93f)
                                .then(
                                    if (isSelected) {
                                        Modifier
                                            .neumorphicRaised(
                                                cornerRadius = 18.dp,
                                                offset = 3.dp,
                                                blurRadius = 8.dp,
                                                surfaceColor = NeuTheme.colors.brandStart
                                            )
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color(0xFF158A3A),
                                                        NeuTheme.colors.brandEnd
                                                    )
                                                )
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = gold.copy(alpha = 0.6f),
                                                shape = RoundedCornerShape(18.dp)
                                            )
                                    } else {
                                        Modifier
                                            .neumorphicRaised(cornerRadius = 18.dp, offset = 3.dp, blurRadius = 8.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                    }
                                )
                                .clickable(
                                    interactionSource = dayInteraction,
                                    indication = null
                                ) {
                                    haptics.lightTap()
                                    selectedDayOffset = day.offsetDays
                                }
                                .testTag("programs_day_${day.offsetDays}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = day.dayShort.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isSelected) gold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = day.dateNumber,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            if (day.isToday) {
                                Spacer(modifier = Modifier.height(3.dp))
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

            // Category chips
            item(key = "programs_categories") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp)
                ) {
                    items(PROGRAM_CATEGORIES, key = { it }) { cat ->
                        val isSelected = selectedCategory == cat
                        val chipInteraction = remember { MutableInteractionSource() }
                        val chipBg by animateColorAsState(
                            targetValue = if (isSelected) NeuTheme.colors.brandStart else NeuTheme.colors.surface,
                            animationSpec = tween(180),
                            label = "prog_chip_bg_$cat"
                        )
                        val chipFg by animateColorAsState(
                            targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            animationSpec = tween(180),
                            label = "prog_chip_fg_$cat"
                        )
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .padding(vertical = 4.dp)
                                .neuPressScale(chipInteraction, pressedScale = 0.94f)
                                .neumorphicRaised(
                                    cornerRadius = 999.dp,
                                    offset = if (isSelected) 2.5.dp else 2.dp,
                                    blurRadius = if (isSelected) 6.dp else 5.dp,
                                    surfaceColor = chipBg
                                )
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (isSelected) {
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0xFF168A39), NeuTheme.colors.brandEnd)
                                        )
                                    } else {
                                        Brush.verticalGradient(listOf(chipBg, chipBg))
                                    }
                                )
                                .border(
                                    width = if (isSelected) 0.8.dp else 0.dp,
                                    color = if (isSelected) gold.copy(alpha = 0.50f) else Color.Transparent,
                                    shape = RoundedCornerShape(999.dp)
                                )
                                .clickable(
                                    interactionSource = chipInteraction,
                                    indication = null
                                ) {
                                    haptics.lightTap()
                                    selectedCategory = cat
                                }
                                .padding(horizontal = 18.dp)
                                .testTag("programs_chip_${cat.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = chipFg
                            )
                        }
                    }
                }
            }

            // Honest empty state (no fabricated official church dates or venues)
            item(key = "programs_empty_card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .neumorphicRaised(cornerRadius = 24.dp, offset = 5.dp, blurRadius = 12.dp)
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        WorshipSticker(
                            drawableRes = R.drawable.img_sticker_calendar_faith,
                            contentDescription = stringResource(R.string.programs_empty_title),
                            size = 120.dp,
                            imageScale = 1.26f,
                            animateFloatMotion = true
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (selectedCategory == "All") {
                                "${selectedBucket.label}: ${stringResource(R.string.programs_empty_title)}"
                            } else {
                                "No $selectedCategory programs yet"
                            },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.programs_empty_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd)
                                    )
                                )
                                .testTag("programs_open_settings_button")
                                .clickable {
                                    haptics.lightTap()
                                    onOpenSettings()
                                }
                                .padding(horizontal = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.programs_open_settings),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Atmospheric "Join a Ministry" worship banner matching Reference Screen 6
            item(key = "programs_ministry_banner") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(156.dp)
                        .padding(horizontal = 18.dp)
                        .neumorphicRaised(cornerRadius = 24.dp, offset = 5.dp, blurRadius = 12.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            haptics.lightTap()
                            onOpenSettings()
                        }
                        .testTag("programs_ministry_banner")
                ) {
                    val ministryPreview = if (LocalInspectionMode.current) {
                        painterResource(id = R.drawable.img_3d_ministry_community)
                    } else {
                        null
                    }
                    AsyncImage(
                        model = R.drawable.img_3d_ministry_community,
                        contentDescription = null,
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
                                        Color(0xD8042410),
                                        Color(0x88063417),
                                        Color(0x28063417)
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
                                    fontSize = 23.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = stringResource(R.string.programs_ministry_sub),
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
                                .background(NeuTheme.colors.limeAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = stringResource(R.string.programs_ministry_title),
                                tint = NeuTheme.colors.limeInk,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
        }
    }
}
