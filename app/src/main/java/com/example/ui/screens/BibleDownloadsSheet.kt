package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.data.BibleTranslation
import com.example.data.BibleTranslationCatalog
import com.example.ui.components.NeuSheetGrabber
import com.example.ui.navigation.lightTap
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.neuPressScale
import com.example.ui.theme.neumorphicInset
import com.example.ui.theme.neumorphicRaised
import java.util.Locale

data class TranslationDownloadProgress(
    val progress: Float,
    val status: String
)

private enum class TranslationFilterTab(val label: String) {
    FEATURED("Featured"),
    AFRICAN("African"),
    DOWNLOADED("Installed"),
    ENGLISH("English"),
    ALL("All")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleDownloadsSheet(
    activeTranslation: BibleTranslation,
    downloadedTranslations: List<BibleTranslation>,
    remoteCatalog: List<BibleTranslation>,
    isCatalogLoading: Boolean,
    catalogError: String?,
    activeDownloads: Map<String, TranslationDownloadProgress>,
    onRefreshCatalog: () -> Unit,
    onDownload: (BibleTranslation) -> Unit,
    onCancelDownload: (String) -> Unit,
    onDelete: (BibleTranslation) -> Unit,
    onSelectTranslation: (BibleTranslation) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalHapticFeedback.current
    val gold = NeuTheme.colors.goldHighlight
    val isDark = NeuTheme.colors.isDark

    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(TranslationFilterTab.FEATURED) }

    val downloadedCodes = remember(downloadedTranslations) {
        downloadedTranslations.map { it.code }.toSet()
    }
    val bundledList = BibleTranslation.BUNDLED

    val displayedItems = remember(
        bundledList,
        downloadedTranslations,
        remoteCatalog,
        searchQuery,
        selectedTab,
        downloadedCodes
    ) {
        val merged = LinkedHashMap<String, BibleTranslation>()
        bundledList.forEach { merged[it.code] = it }
        downloadedTranslations.forEach { merged[it.code] = it }
        remoteCatalog.forEach { if (!merged.containsKey(it.code)) merged[it.code] = it }

        val q = searchQuery.trim().lowercase(Locale.ROOT)
        val filtered = merged.values.filter { item ->
            val matchesQuery = q.isEmpty() ||
                item.fullName.lowercase(Locale.ROOT).contains(q) ||
                item.shortLabel.lowercase(Locale.ROOT).contains(q) ||
                item.languageName.lowercase(Locale.ROOT).contains(q) ||
                item.languageCode.lowercase(Locale.ROOT).contains(q) ||
                item.remoteId.lowercase(Locale.ROOT).contains(q)

            if (!matchesQuery) return@filter false

            when (selectedTab) {
                TranslationFilterTab.ALL -> true
                TranslationFilterTab.DOWNLOADED -> item.isBundled || item.code in downloadedCodes
                TranslationFilterTab.AFRICAN -> item.code == "sn" || BibleTranslationCatalog.isAfricanTranslation(item)
                TranslationFilterTab.ENGLISH -> item.languageCode.lowercase(Locale.ROOT) in setOf("eng", "en") || item.code == "en"
                TranslationFilterTab.FEATURED -> {
                    item.isBundled ||
                        item.code in downloadedCodes ||
                        BibleTranslationCatalog.isNdebele(item) ||
                        BibleTranslationCatalog.isAfricanTranslation(item) ||
                        item.remoteId.uppercase(Locale.ROOT) in setOf("BSB", "WEB", "ASV", "YLT", "BBE", "KJV", "NKJV", "NIV", "ESV", "NLT")
                }
            }
        }
        if (selectedTab == TranslationFilterTab.FEATURED && q.isEmpty()) {
            filtered.take(120)
        } else {
            filtered
        }
    }

    val searchingNdebele = searchQuery.trim().lowercase(Locale.ROOT).let {
        it.contains("ndeb") || it == "nde" || it == "nbl" || it == "nd"
    }
    val hasNdebeleMatch = remember(displayedItems) {
        displayedItems.any { BibleTranslationCatalog.isNdebele(it) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { NeuSheetGrabber() },
        containerColor = NeuTheme.colors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.90f)
                .navigationBarsPadding()
        ) {
            // Sculpted Hero Header with 3D Bible & Globe illustration
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 4.dp, bottom = 14.dp)
                    .neumorphicRaised(cornerRadius = 24.dp, offset = 4.dp, blurRadius = 12.dp)
                    .border(
                        width = 0.85.dp,
                        color = gold.copy(alpha = if (isDark) 0.30f else 0.42f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_3d_bible_downloads)
                } else {
                    null
                }
                AsyncImage(
                    model = R.drawable.img_3d_bible_downloads,
                    contentDescription = stringResource(R.string.bible_downloads_title),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, gold.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = stringResource(R.string.bible_downloads_title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (remoteCatalog.isNotEmpty()) {
                            "${bundledList.size + downloadedTranslations.size} installed · ${remoteCatalog.size} online"
                        } else {
                            "${bundledList.size + downloadedTranslations.size} installed offline"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.bible_downloads_subtitle),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = LoraFontFamily,
                            fontStyle = FontStyle.Italic,
                            lineHeight = 16.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = {
                        haptics.lightTap()
                        onRefreshCatalog()
                    },
                    modifier = Modifier.testTag("bible_downloads_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Refresh translation catalog",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Recessed Neumorphic Search Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(48.dp)
                    .neumorphicInset(cornerRadius = 16.dp)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.bible_downloads_search_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bible_downloads_search_input")
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.clear),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 20.dp)
            ) {
                items(TranslationFilterTab.entries, key = { it.name }) { tab ->
                    val selected = tab == selectedTab
                    val chipInteraction = remember { MutableInteractionSource() }
                    val bgColor by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary else NeuTheme.colors.surface,
                        animationSpec = tween(170),
                        label = "dl_chip_bg_${tab.name}"
                    )
                    val fgColor by animateColorAsState(
                        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        animationSpec = tween(170),
                        label = "dl_chip_fg_${tab.name}"
                    )
                    val labelText = if (tab == TranslationFilterTab.DOWNLOADED) {
                        "${tab.label} (${bundledList.size + downloadedTranslations.size})"
                    } else {
                        tab.label
                    }
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(vertical = 6.dp)
                            .neuPressScale(chipInteraction, pressedScale = 0.94f)
                            .neumorphicRaised(
                                cornerRadius = 999.dp,
                                offset = 2.dp,
                                blurRadius = 5.dp,
                                surfaceColor = bgColor
                            )
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (selected) {
                                    Brush.verticalGradient(
                                        listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd)
                                    )
                                } else {
                                    Brush.verticalGradient(listOf(bgColor, bgColor))
                                }
                            )
                            .clickable(
                                interactionSource = chipInteraction,
                                indication = null
                            ) {
                                haptics.lightTap()
                                selectedTab = tab
                            }
                            .padding(horizontal = 15.dp)
                            .testTag("bible_dl_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = labelText,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            color = fgColor,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Main translation list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                if (isCatalogLoading && remoteCatalog.isEmpty()) {
                    item(key = "catalog_loading") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = stringResource(R.string.bible_downloads_loading),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (catalogError != null && selectedTab != TranslationFilterTab.DOWNLOADED) {
                    item(key = "catalog_error") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .neumorphicRaised(cornerRadius = 18.dp, offset = 3.dp, blurRadius = 8.dp)
                                .border(
                                    width = 0.8.dp,
                                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WifiOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = catalogError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        haptics.lightTap()
                                        onRefreshCatalog()
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = stringResource(R.string.retry),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                if ((searchingNdebele && !hasNdebeleMatch) || (selectedTab == TranslationFilterTab.AFRICAN && remoteCatalog.isNotEmpty())) {
                    item(key = "ndebele_info_note") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(gold.copy(alpha = if (isDark) 0.14f else 0.16f))
                                .border(0.8.dp, gold.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                .padding(13.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Language,
                                contentDescription = null,
                                tint = if (isDark) gold else Color(0xFF7D5804),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.bible_downloads_ndebele_note),
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (!isCatalogLoading && displayedItems.isEmpty()) {
                    item(key = "dl_empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.bible_downloads_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(displayedItems, key = { it.code }) { item ->
                        val isInstalled = item.isBundled || item.code in downloadedCodes
                        val isActive = item.code == activeTranslation.code
                        val dlProgress = activeDownloads[item.code]
                        TranslationDownloadCard(
                            item = item,
                            isActive = isActive,
                            isInstalled = isInstalled,
                            progress = dlProgress,
                            onRead = {
                                haptics.lightTap()
                                onSelectTranslation(item)
                                onDismiss()
                            },
                            onDownload = {
                                haptics.lightTap()
                                onDownload(item)
                            },
                            onCancel = {
                                haptics.lightTap()
                                onCancelDownload(item.code)
                            },
                            onDelete = {
                                haptics.lightTap()
                                onDelete(item)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TranslationDownloadCard(
    item: BibleTranslation,
    isActive: Boolean,
    isInstalled: Boolean,
    progress: TranslationDownloadProgress?,
    onRead: () -> Unit,
    onDownload: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit
) {
    val gold = NeuTheme.colors.goldHighlight
    val isDark = NeuTheme.colors.isDark
    val interaction = remember { MutableInteractionSource() }
    val badgeCode = item.languageCode.ifBlank { item.code }.take(3).uppercase(Locale.ROOT)
    val sizeText = BibleTranslationCatalog.formatMegabytes(item.sizeBytes)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .neuPressScale(interaction, pressedScale = 0.985f)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isActive) 0.48f else 0.28f))
            .border(
                width = if (isActive) 1.2.dp else 0.75.dp,
                color = when {
                    isActive -> MaterialTheme.colorScheme.primary
                    BibleTranslationCatalog.isNdebele(item) -> gold.copy(alpha = 0.72f)
                    else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                },
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = isInstalled,
                onClick = onRead
            )
            .padding(horizontal = 13.dp, vertical = 12.dp)
            .testTag("bible_translation_card_${item.code}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        if (isInstalled) {
                            Brush.linearGradient(
                                listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd)
                            )
                        } else if (BibleTranslationCatalog.isNdebele(item) || BibleTranslationCatalog.isAfricanTranslation(item)) {
                            Brush.linearGradient(
                                listOf(Color(0xFFD99A14), Color(0xFF8C5B04))
                            )
                        } else {
                            Brush.linearGradient(
                                listOf(
                                    NeuTheme.colors.numberBadgeBg,
                                    NeuTheme.colors.numberBadgeBg.copy(alpha = 0.75f)
                                )
                            )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeCode,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    ),
                    color = if (isInstalled || BibleTranslationCatalog.isAfricanTranslation(item)) {
                        Color.White
                    } else if (isDark) {
                        gold
                    } else {
                        NeuTheme.colors.brandEnd
                    }
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.fullName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = buildString {
                    if (item.languageName.isNotBlank()) append(item.languageName)
                    if (item.numberOfBooks > 0) {
                        if (isNotEmpty()) append(" · ")
                        append("${item.numberOfBooks} books")
                    }
                    if (sizeText.isNotEmpty()) {
                        if (isNotEmpty()) append(" · ")
                        append(sizeText)
                    } else if (item.isBundled) {
                        append(" · Built-in")
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            AnimatedContent(
                targetState = when {
                    progress != null -> "LOADING"
                    isInstalled -> "INSTALLED"
                    else -> "GET"
                },
                transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(100)) },
                label = "dl_btn_state_${item.code}"
            ) { state ->
                when (state) {
                    "LOADING" -> {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onCancel)
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${((progress?.progress ?: 0f) * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    "INSTALLED" -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isActive) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onRead)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = if (isActive) Color.White else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (isActive) "Active" else stringResource(R.string.bible_downloads_read),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isActive) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            if (!item.isBundled) {
                                IconButton(
                                    onClick = onDelete,
                                    modifier = Modifier.testTag("bible_delete_${item.code}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = stringResource(R.string.bible_downloads_delete),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(NeuTheme.colors.brandStart, NeuTheme.colors.brandEnd)
                                    )
                                )
                                .clickable(onClick = onDownload)
                                .padding(horizontal = 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDownload,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.bible_downloads_get),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        if (progress != null) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { progress.progress.coerceIn(0.04f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                )
                Text(
                    text = progress.status,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
