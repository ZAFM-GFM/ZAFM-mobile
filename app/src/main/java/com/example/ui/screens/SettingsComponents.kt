package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zafm.worship.BuildConfig
import com.zafm.worship.R
import com.example.model.ThemeMode
import com.example.ui.components.ZafmLogoBadge
import com.example.ui.navigation.lightTap
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import kotlin.math.abs

@Composable
internal fun SanctuaryIdentityCard(
    hymnCount: Int,
    favoriteCount: Int,
    bookmarkCount: Int,
    onOpenFavorites: () -> Unit,
    onOpenBible: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gold = NeuTheme.colors.goldHighlight
    val emeraldStart = NeuTheme.colors.brandStart
    val canopyDark = NeuTheme.colors.canopyDark

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(emeraldStart, canopyDark),
                    start = Offset(0f, 0f),
                    end = Offset(900f, 600f)
                )
            )
            .border(0.9.dp, gold.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
    ) {
        // Subtle editorial sanctuary arch & warm radial ambient glow
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(gold.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.16f),
                    radius = size.width * 0.52f
                ),
                radius = size.width * 0.52f,
                center = Offset(size.width * 0.88f, size.height * 0.16f)
            )
            drawCircle(
                color = gold.copy(alpha = 0.11f),
                radius = size.minDimension * 0.72f,
                center = Offset(size.width * 0.96f, size.height * 0.92f),
                style = Stroke(width = 1.4.dp.toPx())
            )
            drawCircle(
                color = gold.copy(alpha = 0.08f),
                radius = size.minDimension * 0.92f,
                center = Offset(size.width * 0.96f, size.height * 0.92f),
                style = Stroke(width = 0.9.dp.toPx())
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .border(1.2.dp, gold.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    ZafmLogoBadge(size = 50.dp)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.more_member_sub),
                        style = MaterialTheme.typography.bodySmall.copy(
                            letterSpacing = 0.2.sp
                        ),
                        color = Color.White.copy(alpha = 0.78f)
                    )
                    Text(
                        text = stringResource(R.string.church_motto),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = LoraFontFamily,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        ),
                        color = gold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(
                thickness = 0.7.dp,
                color = gold.copy(alpha = 0.28f),
                modifier = Modifier.padding(horizontal = 18.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IdentityStatCell(
                    value = "$hymnCount",
                    label = stringResource(R.string.settings_stat_hymns),
                    gold = gold,
                    onClick = null,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(0.6.dp)
                        .height(28.dp)
                        .background(gold.copy(alpha = 0.28f))
                )
                IdentityStatCell(
                    value = "$favoriteCount",
                    label = stringResource(R.string.settings_stat_saved),
                    gold = gold,
                    onClick = onOpenFavorites,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(0.6.dp)
                        .height(28.dp)
                        .background(gold.copy(alpha = 0.28f))
                )
                IdentityStatCell(
                    value = "$bookmarkCount",
                    label = stringResource(R.string.settings_stat_bookmarks),
                    gold = gold,
                    onClick = onOpenBible,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun IdentityStatCell(
    value: String,
    label: String,
    gold: Color,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            ),
            color = gold
        )
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.5.sp,
                letterSpacing = 1.0.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = Color.White.copy(alpha = 0.78f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun ThemeSwatchGrid(
    selectedMode: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val gold = NeuTheme.colors.goldHighlight
    val entries = listOf(
        Triple(
            ThemeMode.SYSTEM,
            stringResource(R.string.theme_system),
            stringResource(R.string.settings_theme_system_sub)
        ),
        Triple(
            ThemeMode.LIGHT,
            stringResource(R.string.theme_light),
            stringResource(R.string.settings_theme_light_sub)
        ),
        Triple(
            ThemeMode.DARK,
            stringResource(R.string.theme_dark),
            stringResource(R.string.settings_theme_dark_sub)
        )
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("theme_selector"),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        entries.forEach { (mode, title, subtitle) ->
            val selected = mode == selectedMode
            val borderColor by animateColorAsState(
                targetValue = if (selected) gold else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "theme_border"
            )
            val containerBg by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = if (NeuTheme.colors.isDark) 0.16f else 0.08f)
                } else {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
                },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "theme_bg"
            )
            val scale by animateFloatAsState(
                targetValue = if (selected) 1f else 0.985f,
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                label = "theme_scale"
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .scale(scale)
                    .clip(RoundedCornerShape(16.dp))
                    .background(containerBg)
                    .border(if (selected) 1.5.dp else 0.75.dp, borderColor, RoundedCornerShape(16.dp))
                    .clickable {
                        haptics.lightTap()
                        onSelect(mode)
                    }
                    .padding(horizontal = 8.dp, vertical = 10.dp)
                    .testTag("theme_option_${mode.name.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(0.6.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                ) {
                    when (mode) {
                        ThemeMode.SYSTEM -> {
                            Row(modifier = Modifier.fillMaxSize()) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(Color(0xFFF3F6F0))
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(Color(0xFF0E1B13))
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.75f)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(gold)
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.55f)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(Color(0xFF1A6B38))
                                )
                            }
                        }

                        ThemeMode.LIGHT -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFFF5F8F2))
                                    .padding(8.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.55f)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(Color(0xFF0E5E2A))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.90f)
                                            .height(3.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(Color(0xFF8C9B8E).copy(alpha = 0.55f))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.68f)
                                            .height(3.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(gold.copy(alpha = 0.72f))
                                    )
                                }
                            }
                        }

                        ThemeMode.DARK -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xFF0D1A12))
                                    .padding(8.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.55f)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(gold)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.90f)
                                            .height(3.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(Color(0xFFE2ECE4).copy(alpha = 0.45f))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.68f)
                                            .height(3.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(Color(0xFF43A463).copy(alpha = 0.72f))
                                    )
                                }
                            }
                        }
                    }

                    if (selected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(gold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = Color(0xFF092211),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 11.5.sp
                    ),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
internal fun ReadingLivePreviewCard(
    fontSizeSp: Float,
    lineSpacingMultiplier: Float,
    readerToneKey: String,
    highlightChorus: Boolean,
    centerLyrics: Boolean,
    modifier: Modifier = Modifier
) {
    val gold = NeuTheme.colors.goldHighlight
    val emerald = NeuTheme.colors.brandStart
    val tone = BibleReaderTone.fromKey(readerToneKey)
    val previewBg = when (tone) {
        BibleReaderTone.DEFAULT -> MaterialTheme.colorScheme.surface
        BibleReaderTone.SEPIA -> Color(0xFFF6EEDC)
        BibleReaderTone.NIGHT -> Color(0xFF0B140E)
    }
    val previewInk = when (tone) {
        BibleReaderTone.DEFAULT -> MaterialTheme.colorScheme.onSurface
        BibleReaderTone.SEPIA -> Color(0xFF2E2417)
        BibleReaderTone.NIGHT -> Color(0xFFE6EEE7)
    }
    val previewMuted = when (tone) {
        BibleReaderTone.DEFAULT -> MaterialTheme.colorScheme.secondary
        BibleReaderTone.SEPIA -> Color(0xFF8A5E08)
        BibleReaderTone.NIGHT -> gold
    }
    val alignment = if (centerLyrics) TextAlign.Center else TextAlign.Start
    val horizontalAlign = if (centerLyrics) Alignment.CenterHorizontally else Alignment.Start

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(previewBg)
            .border(0.85.dp, gold.copy(alpha = 0.42f), RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = horizontalAlign,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.settings_live_preview).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.2.sp,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = previewMuted
            )
            Text(
                text = "${fontSizeSp.toInt()} sp · ${"%.2f".format(lineSpacingMultiplier)}x",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = previewInk.copy(alpha = 0.58f)
            )
        }

        Text(
            text = "Ishe taungana muno mumba yenyu,\nTikurembekedzei nerudo rwenyu.",
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = LoraFontFamily,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * lineSpacingMultiplier).sp
            ),
            color = previewInk,
            textAlign = alignment,
            modifier = Modifier.fillMaxWidth()
        )

        if (highlightChorus) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(emerald.copy(alpha = if (tone == BibleReaderTone.NIGHT) 0.16f else 0.08f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(26.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Brush.verticalGradient(listOf(gold, emerald)))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Chorus · Aleluya, mbiri kuna Mwari",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = LoraFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium,
                        fontSize = (fontSizeSp * 0.80f).coerceAtLeast(12f).sp
                    ),
                    color = previewInk.copy(alpha = 0.90f),
                    textAlign = alignment,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
internal fun PaperToneSelector(
    selectedToneKey: String,
    onSelectTone: (String) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val gold = NeuTheme.colors.goldHighlight
    val currentTone = BibleReaderTone.fromKey(selectedToneKey)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.bible_paper_tone),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BibleReaderTone.entries.forEach { tone ->
                val selected = tone == currentTone
                val swatchBg = when (tone) {
                    BibleReaderTone.DEFAULT -> NeuTheme.colors.surface
                    BibleReaderTone.SEPIA -> Color(0xFFF6EEDC)
                    BibleReaderTone.NIGHT -> Color(0xFF0C150F)
                }
                val swatchInk = when (tone) {
                    BibleReaderTone.DEFAULT -> MaterialTheme.colorScheme.onSurface
                    BibleReaderTone.SEPIA -> Color(0xFF2E2417)
                    BibleReaderTone.NIGHT -> Color(0xFFE6EEE7)
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(swatchBg)
                        .border(
                            width = if (selected) 1.6.dp else 0.75.dp,
                            color = if (selected) gold else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            haptics.lightTap()
                            onSelectTone(tone.key)
                        }
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                        .testTag("tone_option_${tone.key.lowercase()}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Aa",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (selected && tone == BibleReaderTone.NIGHT) gold else swatchInk
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(tone.labelRes),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = swatchInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
internal fun LineSpacingSelector(
    lineSpacingMultiplier: Float,
    onSelectSpacing: (Float) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val gold = NeuTheme.colors.goldHighlight
    val options = listOf(
        Triple("compact", 1.38f, stringResource(R.string.bible_spacing_compact)),
        Triple("normal", 1.58f, stringResource(R.string.bible_spacing_normal)),
        Triple("relaxed", 1.82f, stringResource(R.string.bible_spacing_relaxed))
    )
    val selectedOption = options.minByOrNull { abs(it.second - lineSpacingMultiplier) } ?: options[1]

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.bible_line_spacing),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.60f))
                .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.50f), RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { (key, value, label) ->
                val selected = key == selectedOption.first
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (selected) NeuTheme.colors.brandStart else Color.Transparent
                        )
                        .then(
                            if (selected) {
                                Modifier.border(0.75.dp, gold.copy(alpha = 0.50f), RoundedCornerShape(10.dp))
                            } else {
                                Modifier
                            }
                        )
                        .clickable {
                            haptics.lightTap()
                            onSelectSpacing(value)
                        }
                        .padding(horizontal = 6.dp, vertical = 10.dp)
                        .testTag("spacing_option_$key"),
                    contentAlignment = Alignment.Center
                ) {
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
        }
    }
}

@Composable
internal fun SanctuarySubsectionLabel(text: String) {
    val gold = NeuTheme.colors.goldHighlight
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
    ) {
        Text(
            text = "✦",
            fontSize = 8.sp,
            color = gold
        )
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 1.3.sp,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp
            ),
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
internal fun SanctuarySettingsCard(
    title: String,
    trailingBadge: String? = null,
    content: @Composable () -> Unit
) {
    val gold = NeuTheme.colors.goldHighlight
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f), RoundedCornerShape(22.dp))
            .padding(18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Text(
                text = title.uppercase(),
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
                    .height(0.6.dp)
                    .background(gold.copy(alpha = 0.36f))
            )
            if (trailingBadge != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(gold.copy(alpha = if (NeuTheme.colors.isDark) 0.16f else 0.14f))
                        .border(0.6.dp, gold.copy(alpha = 0.42f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = trailingBadge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (NeuTheme.colors.isDark) gold else Color(0xFF7A5506)
                    )
                }
            }
        }
        content()
    }
}

@Composable
internal fun SanctuaryMenuRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    onClick: () -> Unit,
    testTag: String
) {
    val gold = NeuTheme.colors.goldHighlight
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(14.dp))
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconTint.copy(alpha = if (NeuTheme.colors.isDark) 0.20f else 0.12f))
                .border(0.7.dp, iconTint.copy(alpha = 0.30f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(gold.copy(alpha = 0.15f))
                    .border(0.6.dp, gold.copy(alpha = 0.42f), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (NeuTheme.colors.isDark) gold else Color(0xFF7A5506)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
internal fun SanctuaryToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val gold = NeuTheme.colors.goldHighlight
    val emerald = NeuTheme.colors.brandStart
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp, horizontal = 2.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = emerald,
                checkedBorderColor = gold.copy(alpha = 0.55f),
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                uncheckedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
        )
    }
}

@Composable
internal fun SanctuaryBrandFooter(modifier: Modifier = Modifier) {
    val gold = NeuTheme.colors.goldHighlight
    val emeraldStart = NeuTheme.colors.brandStart
    val emeraldEnd = NeuTheme.colors.canopyDark

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(0.85.dp, gold.copy(alpha = 0.42f), RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(colors = listOf(emeraldStart, emeraldEnd))
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                val goldRibbon = Path().apply {
                    moveTo(0f, h * 0.42f)
                    cubicTo(w * 0.28f, h * 0.08f, w * 0.65f, h * 0.72f, w, h * 0.28f)
                    lineTo(w, h * 0.42f)
                    cubicTo(w * 0.62f, h * 0.86f, w * 0.28f, h * 0.22f, 0f, h * 0.56f)
                    close()
                }
                drawPath(goldRibbon, color = gold.copy(alpha = 0.34f))

                val mountainPath = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, h * 0.72f)
                    lineTo(w * 0.24f, h * 0.52f)
                    lineTo(w * 0.42f, h * 0.68f)
                    lineTo(w * 0.62f, h * 0.46f)
                    lineTo(w * 0.82f, h * 0.66f)
                    lineTo(w, h * 0.55f)
                    lineTo(w, h)
                    close()
                }
                drawPath(mountainPath, color = Color(0xFF0A4D20).copy(alpha = 0.72f))
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                ZafmLogoBadge(size = 52.dp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.church_name),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.2.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.church_motto),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = LoraFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = gold,
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_version_format, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp
                ),
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = stringResource(R.string.settings_colophon_attribution),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                textAlign = TextAlign.Center
            )
        }
    }
}
