package com.example.ui.components

import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zafm.worship.R
import com.example.model.Hymn
import com.example.ui.navigation.lightTap
import com.example.ui.navigation.shortcutPress
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.neuPressScale
import com.example.ui.theme.neumorphicCircleRaised
import com.example.ui.theme.neumorphicInset
import com.example.ui.theme.neumorphicRaised
import kotlin.math.roundToInt

/**
 * High-contrast Material bottom sheet grabber styled softly to match the neumorphic surface.
 */
@Composable
fun NeuSheetGrabber(modifier: Modifier = Modifier) {
    val grabberDesc = stringResource(R.string.sheet_grabber_desc)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 6.dp)
            .semantics { contentDescription = grabberDesc },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.36f))
        )
    }
}

/**
 * Discrete font-size slider (15..28 sp) paired with 48dp - / + stepper buttons for exact selection.
 */
@Composable
fun FontSizeStepperSlider(
    fontSizeSp: Float,
    onSetFontSize: (Float) -> Unit,
    modifier: Modifier = Modifier,
    minSp: Int = 15,
    maxSp: Int = 28,
    testTagPrefix: String = "font_size"
) {
    val haptics = LocalHapticFeedback.current
    val currentSp = fontSizeSp.roundToInt().coerceIn(minSp, maxSp)
    val canDecrease = currentSp > minSp
    val canIncrease = currentSp < maxSp

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.font_size_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$currentSp sp",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = {
                    if (canDecrease) {
                        haptics.lightTap()
                        onSetFontSize((currentSp - 1).toFloat())
                    }
                },
                enabled = canDecrease,
                modifier = Modifier.testTag("${testTagPrefix}_decrease")
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .then(
                            if (canDecrease) {
                                Modifier.neumorphicCircleRaised(offset = 2.5.dp, blurRadius = 5.dp)
                            } else {
                                Modifier.neumorphicInset(cornerRadius = 18.dp)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = stringResource(R.string.decrease_font_size),
                        tint = if (canDecrease) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                        },
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Slider(
                value = currentSp.toFloat(),
                onValueChange = { onSetFontSize(it.roundToInt().toFloat()) },
                valueRange = minSp.toFloat()..maxSp.toFloat(),
                steps = (maxSp - minSp) - 1,
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_slider"),
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    activeTickColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.55f),
                    inactiveTickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                )
            )

            IconButton(
                onClick = {
                    if (canIncrease) {
                        haptics.lightTap()
                        onSetFontSize((currentSp + 1).toFloat())
                    }
                },
                enabled = canIncrease,
                modifier = Modifier.testTag("${testTagPrefix}_increase")
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .then(
                            if (canIncrease) {
                                Modifier.neumorphicCircleRaised(offset = 2.5.dp, blurRadius = 5.dp)
                            } else {
                                Modifier.neumorphicInset(cornerRadius = 18.dp)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.increase_font_size),
                        tint = if (canIncrease) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                        },
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ZafmLogoBadge(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(id = R.drawable.zafm_logo)
    } else {
        null
    }
    AsyncImage(
        model = R.drawable.zafm_logo,
        contentDescription = stringResource(R.string.zafm_logo_desc),
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HymnListRowCard(
    hymn: Hymn,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    var showContextMenu by remember { mutableStateOf(false) }

    val openLabel = stringResource(R.string.open_hymn)
    val favLabel = stringResource(if (isFavorite) R.string.remove_favorite else R.string.add_favorite)
    val shareLabel = stringResource(R.string.share_hymn)

    val shareHymn: () -> Unit = {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, hymn.title)
            putExtra(Intent.EXTRA_TEXT, hymn.toShareText())
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share ${hymn.title}"))
    }

    val heartScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.14f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "heart_scale"
    )
    val heartColor by animateColorAsState(
        targetValue = if (isFavorite) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
        },
        label = "heart_color"
    )

    val cardInteraction = remember { MutableInteractionSource() }
    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neuPressScale(cardInteraction, pressedScale = 0.98f)
                .neumorphicRaised(
                    cornerRadius = 20.dp,
                    offset = 5.dp,
                    blurRadius = 11.dp
                )
                .then(
                    if (isFavorite) {
                        Modifier.border(
                            width = 0.9.dp,
                            color = NeuTheme.colors.goldHighlight.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(20.dp)
                        )
                    } else {
                        Modifier
                    }
                )
                .clip(RoundedCornerShape(20.dp))
                .semantics {
                    customActions = listOf(
                        CustomAccessibilityAction(openLabel) {
                            onClick()
                            true
                        },
                        CustomAccessibilityAction(favLabel) {
                            onToggleFavorite()
                            true
                        },
                        CustomAccessibilityAction(shareLabel) {
                            shareHymn()
                            true
                        }
                    )
                }
                .combinedClickable(
                    interactionSource = cardInteraction,
                    indication = ripple(),
                    onClick = onClick,
                    onLongClick = {
                        haptics.shortcutPress()
                        showContextMenu = true
                    }
                )
                .testTag("hymn_item_card_${hymn.id}")
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Editorial hymnal folio number with delicate emerald-to-gold hairline rule
                Column(
                    modifier = Modifier.width(50.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "%03d".format(hymn.pageNumber),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            letterSpacing = 0.2.sp
                        ),
                        color = if (isFavorite) {
                            NeuTheme.colors.goldHighlight
                        } else if (NeuTheme.colors.isDark) {
                            NeuTheme.colors.goldHighlight.copy(alpha = 0.90f)
                        } else {
                            NeuTheme.colors.brandEnd
                        }
                    )
                    Text(
                        text = "PAGE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(42.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    if (isFavorite) NeuTheme.colors.goldHighlight.copy(alpha = 0.65f)
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = hymn.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.5.sp,
                            lineHeight = 22.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = hymn.previewLine,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = LoraFontFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = 12.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = hymn.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.9.sp,
                                fontSize = 9.5.sp
                            ),
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1
                        )
                        Text(
                            text = "·",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                        Text(
                            text = hymn.verseCountLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (hymn.hasAudio) {
                            Text(
                                text = "·",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            Icon(
                                imageVector = Icons.Filled.MusicNote,
                                contentDescription = stringResource(R.string.audio_badge),
                                tint = if (NeuTheme.colors.isDark) NeuTheme.colors.goldHighlight else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = stringResource(R.string.audio_badge).uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.6.sp,
                                    fontSize = 9.sp
                                ),
                                color = if (NeuTheme.colors.isDark) NeuTheme.colors.goldHighlight else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Raised circular soft favorite button (keeps full 48dp touch target)
                IconButton(
                    onClick = {
                        haptics.lightTap()
                        onToggleFavorite()
                    },
                    modifier = Modifier
                        .testTag("favorite_toggle_button_${hymn.id}")
                        .semantics {
                            contentDescription = favLabel
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .then(
                                if (isFavorite) {
                                    Modifier.neumorphicInset(cornerRadius = 18.dp)
                                } else {
                                    Modifier.neumorphicCircleRaised(offset = 3.dp, blurRadius = 6.dp)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = heartColor,
                            modifier = Modifier
                                .size(18.dp)
                                .scale(heartScale)
                        )
                    }
                }
            }
        }

        // Long-press context menu (all actions remain visibly reachable on the card / reader)
        DropdownMenu(
            expanded = showContextMenu,
            onDismissRequest = { showContextMenu = false },
            shape = RoundedCornerShape(18.dp),
            containerColor = NeuTheme.colors.surface
        ) {
            DropdownMenuItem(
                text = { Text(openLabel, style = MaterialTheme.typography.labelLarge) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                onClick = {
                    showContextMenu = false
                    haptics.lightTap()
                    onClick()
                }
            )
            DropdownMenuItem(
                text = { Text(favLabel, style = MaterialTheme.typography.labelLarge) },
                leadingIcon = {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                },
                onClick = {
                    showContextMenu = false
                    haptics.lightTap()
                    onToggleFavorite()
                }
            )
            DropdownMenuItem(
                text = { Text(shareLabel, style = MaterialTheme.typography.labelLarge) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                onClick = {
                    showContextMenu = false
                    haptics.lightTap()
                    shareHymn()
                }
            )
        }
    }
}

/**
 * Thumb-zone Jump-to-Page Bottom Sheet with grabber for one-handed reach and swipe-to-dismiss.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JumpToPageDialog(
    allHymns: List<Hymn>,
    errorText: String?,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val haptics = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val previewHymns = remember(input, allHymns) {
        val page = input.toIntOrNull()
        if (page != null) allHymns.filter { it.pageNumber == page } else emptyList()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NeuTheme.colors.surface,
        dragHandle = { NeuSheetGrabber() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.jump_to_page_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.jump_to_page_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Soft recessed number readout well
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .neumorphicInset(cornerRadius = 18.dp)
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (input.isEmpty()) "—" else input,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = PlayfairDisplayFontFamily
                        ),
                        color = if (input.isEmpty()) {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                    val hintText = when {
                        errorText != null -> errorText
                        previewHymns.isNotEmpty() -> previewHymns.joinToString(" · ") { it.title }
                        input.isNotEmpty() -> "No hymn on page $input"
                        else -> " "
                    }
                    Text(
                        text = hintText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (errorText != null || (input.isNotEmpty() && previewHymns.isEmpty())) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.secondary
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("C", "0", "DEL")
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { key ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .neumorphicRaised(
                                        cornerRadius = 15.dp,
                                        offset = 3.5.dp,
                                        blurRadius = 7.dp
                                    )
                                    .clip(RoundedCornerShape(15.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(color = MaterialTheme.colorScheme.primary)
                                    ) {
                                        haptics.lightTap()
                                        when (key) {
                                            "C" -> input = ""
                                            "DEL" -> if (input.isNotEmpty()) input = input.dropLast(1)
                                            else -> if (input.length < 2) input += key
                                        }
                                    }
                                    .testTag("keypad_key_$key"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (key == "DEL") {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                                        contentDescription = "Delete digit",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Text(
                                        text = key,
                                        style = if (key == "C") {
                                            MaterialTheme.typography.titleMedium
                                        } else {
                                            MaterialTheme.typography.headlineSmall
                                        },
                                        color = if (key == "C") {
                                            MaterialTheme.colorScheme.secondary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .neumorphicRaised(
                            cornerRadius = 15.dp,
                            offset = 3.dp,
                            blurRadius = 7.dp
                        )
                        .clip(RoundedCornerShape(15.dp))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.cancel),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                val enabled = input.isNotEmpty()
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .then(
                            if (enabled) {
                                Modifier.neumorphicRaised(
                                    cornerRadius = 15.dp,
                                    offset = 3.dp,
                                    blurRadius = 8.dp
                                )
                            } else {
                                Modifier.neumorphicInset(cornerRadius = 15.dp)
                            }
                        )
                        .clip(RoundedCornerShape(15.dp))
                    .background(
                        if (enabled) {
                            Brush.linearGradient(
                                colors = listOf(
                                    NeuTheme.colors.brandStart,
                                    NeuTheme.colors.brandEnd
                                )
                            )
                        } else {
                            Brush.linearGradient(
                                colors = listOf(Color.Transparent, Color.Transparent)
                            )
                        }
                    )
                    .clickable(enabled = enabled) { onSubmit(input) }
                    .testTag("jump_submit_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.open_hymn_number),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (enabled) {
                        Color.White
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    }
                )
            }
            }
        }
    }
}
