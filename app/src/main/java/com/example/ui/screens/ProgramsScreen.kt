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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.ui.navigation.lightTap
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.neuPressScale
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
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                                letterSpacing = 1.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = MaterialTheme.colorScheme.secondary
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
                            .padding(end = 12.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(gold.copy(alpha = if (NeuTheme.colors.isDark) 0.14f else 0.16f))
                            .border(0.75.dp, gold.copy(alpha = 0.50f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.programs_offline_badge),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = if (NeuTheme.colors.isDark) gold else Color(0xFF7D5804)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProgramBucket.entries.forEach { bucket ->
                        val selected = selectedBucket == bucket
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
                                text = bucket.label,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = if (selected) PlayfairDisplayFontFamily else MaterialTheme.typography.labelLarge.fontFamily,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = labelColor,
                                maxLines = 1
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.62f)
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
                    top = 16.dp,
                    bottom = if (floatingBarBottomSpace) 120.dp else 36.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Refined weekly calendar strip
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
                                    letterSpacing = 1.5.sp,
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
                        }
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp)
                        ) {
                            items(weekDays, key = { it.offsetDays }) { day ->
                                val isSelected = selectedDayOffset == day.offsetDays
                                val dayInteraction = remember { MutableInteractionSource() }
                                Column(
                                    modifier = Modifier
                                        .width(52.dp)
                                        .height(72.dp)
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
                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                            shape = RoundedCornerShape(16.dp)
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
                                        text = day.dayShort.uppercase(Locale.getDefault()),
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
                                            fontFamily = PlayfairDisplayFontFamily,
                                            fontWeight = FontWeight.Bold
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

                // Minimal category filter chips
                item(key = "programs_categories") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp)
                    ) {
                        items(PROGRAM_CATEGORIES, key = { it }) { cat ->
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

                // Editorial framed empty state (zero cartoon stickers)
                item(key = "programs_empty_card") {
                    val sunrisePreview = if (LocalInspectionMode.current) {
                        painterResource(id = R.drawable.img_worship_sunrise)
                    } else null
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.34f))
                            .border(0.75.dp, gold.copy(alpha = 0.32f), RoundedCornerShape(24.dp))
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(104.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .border(1.dp, gold.copy(alpha = 0.50f), RoundedCornerShape(22.dp))
                        ) {
                            AsyncImage(
                                model = R.drawable.img_worship_sunrise,
                                contentDescription = stringResource(R.string.programs_empty_title),
                                placeholder = sunrisePreview,
                                error = sunrisePreview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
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
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = LoraFontFamily,
                                fontStyle = FontStyle.Italic
                            ),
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
                                .border(0.75.dp, gold.copy(alpha = 0.48f), RoundedCornerShape(14.dp))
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

                // Refined Ministry Banner with antique-gold focal button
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
                                onOpenSettings()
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
}
