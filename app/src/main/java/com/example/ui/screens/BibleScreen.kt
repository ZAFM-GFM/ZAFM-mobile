package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.bible.BibleHubTab
import com.example.bible.BibleUiState
import com.example.data.bible.BibleBookEntity
import com.example.data.bible.BibleCanonCatalog
import com.example.data.bible.BibleTestament
import com.example.data.bible.BibleVerseWithMeta
import com.example.ui.components.NeuSheetGrabber
import com.example.ui.navigation.lightTap
import com.example.ui.screens.bible.BibleReaderView
import com.example.ui.screens.home.dashboardBorderColor
import com.example.ui.screens.home.dashboardCardColor
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily

/**
 * ZAFM Bilingual Bible module supporting separate English (KJV) and Shona (Bhaibheri)
 * datasets, OT/NT 66-book navigation, verse-by-verse reading, search, bookmarks,
 * favourites, reading history, daily verse, typography prefs, and honest offline/licensing states.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleScreen(
    uiState: BibleUiState,
    listState: LazyListState,
    floatingBarBottomSpace: Boolean,
    onBackToHome: () -> Unit,
    onRetry: () -> Unit,
    onSelectTranslation: (String) -> Unit,
    onSelectTestament: (BibleTestament) -> Unit,
    onSelectHubTab: (BibleHubTab) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenChapter: (Int, Int) -> Unit,
    onCloseReader: () -> Unit,
    onPreviousChapter: () -> Unit,
    onNextChapter: () -> Unit,
    onToggleBookmark: (BibleVerseWithMeta, String) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onToggleFavorite: (BibleVerseWithMeta) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onClearHistory: () -> Unit,
    onSetFontSize: (Float) -> Unit,
    onSetLineSpacing: (Float) -> Unit,
    onSetShowVerseNumbers: (Boolean) -> Unit,
    onClearStatusMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.isReaderOpen) {
        BibleReaderView(
            uiState = uiState,
            onBack = onCloseReader,
            onSelectTranslation = onSelectTranslation,
            onOpenChapter = onOpenChapter,
            onPreviousChapter = onPreviousChapter,
            onNextChapter = onNextChapter,
            onToggleBookmark = onToggleBookmark,
            onToggleFavorite = onToggleFavorite,
            onSetFontSize = onSetFontSize,
            onSetLineSpacing = onSetLineSpacing,
            onSetShowVerseNumbers = onSetShowVerseNumbers,
            onClearStatusMessage = onClearStatusMessage,
            modifier = modifier
        )
        return
    }

    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val canvasColor = if (NeuTheme.colors.isDark) Color(0xFF0F1712) else Color(0xFFF6F8F5)
    val canopyBg = if (NeuTheme.colors.isDark) Color(0xFF0A3317) else Color(0xFF0B5624)
    var chapterPickerBook by remember { mutableStateOf<BibleBookEntity?>(null) }

    BackHandler(onBack = onBackToHome)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(canvasColor)
    ) {
        // Header with Language Switcher + Hub Tabs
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
                        modifier = Modifier.testTag("bible_back_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_back),
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.nav_bible),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = uiState.activeTranslation?.name ?: "English & Shona Scriptures",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeuTheme.colors.goldHighlight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Separate English / Shona translation selector pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val options = listOf(
                        BibleCanonCatalog.TRANSLATION_EN_KJV to "English · KJV",
                        BibleCanonCatalog.TRANSLATION_SN_BHAIBHERI to "Shona · Bhaibheri"
                    )
                    options.forEach { (code, label) ->
                        val selected = uiState.activeTranslationCode == code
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
                                    onSelectTranslation(code)
                                }
                                .testTag("bible_lang_${code}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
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

                // Read | Search | Saved tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        BibleHubTab.BOOKS to "Read",
                        BibleHubTab.SEARCH to "Search",
                        BibleHubTab.SAVED to "Saved"
                    ).forEach { (tab, label) ->
                        val selected = uiState.activeHubTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) Color.White.copy(alpha = 0.18f) else Color.Transparent)
                                .clickable {
                                    haptics.lightTap()
                                    onSelectHubTab(tab)
                                }
                                .testTag("bible_tab_${tab.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.72f)
                            )
                        }
                    }
                }
            }
        }

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("bible_loading_state"),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            uiState.loadError != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .testTag("bible_error_state"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = uiState.loadError,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        Button(onClick = onRetry, modifier = Modifier.height(48.dp)) {
                            Text("Retry")
                        }
                    }
                }
            }
            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .align(Alignment.CenterHorizontally)
                        .testTag("bible_screen_list"),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 14.dp,
                        bottom = if (floatingBarBottomSpace) 114.dp else 32.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Offline & Licensing notice
                    item(key = "bible_status_banner") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (uiState.isOnline) {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                            } else {
                                NeuTheme.colors.numberBadgeBg
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (uiState.isOnline) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = uiState.activeTranslation?.let {
                                        "${if (uiState.isOnline) "Offline ready" else "Offline mode"} · ${it.importedVerseCount} verified verses · ${it.licenseStatus}"
                                    } ?: "Separate English & Shona datasets",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    when (uiState.activeHubTab) {
                        BibleHubTab.BOOKS -> {
                            // Hero banner + Daily Verse from active translation
                            item(key = "bible_daily_verse") {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = NeuTheme.colors.canopyDark,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            uiState.dailyVerse?.let {
                                                onOpenChapter(it.bookNumber, it.chapterNumber)
                                            }
                                        }
                                        .testTag("bible_daily_verse_card")
                                ) {
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_open_bible),
                                            contentDescription = "Open Bible at sunrise",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.matchParentSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .matchParentSize()
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(Color(0xE0062C13), Color(0x99062C13))
                                                    )
                                                )
                                        )
                                        Column(
                                            modifier = Modifier.padding(18.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "DAILY VERSE · ${uiState.activeTranslation?.shortName.orEmpty()}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    letterSpacing = 1.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = NeuTheme.colors.goldHighlight
                                            )
                                            val dv = uiState.dailyVerse
                                            if (dv != null) {
                                                Text(
                                                    text = "\"${dv.text}\"",
                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                        fontFamily = LoraFontFamily,
                                                        fontStyle = FontStyle.Italic,
                                                        lineHeight = 23.sp
                                                    ),
                                                    color = Color.White,
                                                    maxLines = 4,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = "${dv.reference} · Tap to read",
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = NeuTheme.colors.limeAccent
                                                    )
                                                    IconButton(
                                                        onClick = {
                                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                                type = "text/plain"
                                                                putExtra(Intent.EXTRA_TEXT, "\"${dv.text}\"\n— ${dv.reference}")
                                                            }
                                                            context.startActivity(Intent.createChooser(intent, "Share Daily Verse"))
                                                        }
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Share,
                                                            contentDescription = "Share daily verse",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Old / New Testament switcher
                            item(key = "bible_testament_switch") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    val isShona = uiState.activeTranslationCode == BibleCanonCatalog.TRANSLATION_SN_BHAIBHERI
                                    BibleTestament.entries.forEach { testament ->
                                        val selected = uiState.selectedTestament == testament
                                        val count = if (testament == BibleTestament.OLD) 39 else 27
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (selected) MaterialTheme.colorScheme.primary else dashboardCardColor(),
                                            border = BorderStroke(1.dp, if (selected) Color.Transparent else dashboardBorderColor()),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable { onSelectTestament(testament) }
                                                .testTag("bible_testament_${testament.name.lowercase()}")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "${if (isShona) testament.shonaLabel else testament.displayLabel} ($count)",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            items(uiState.books, key = { "${it.translationCode}_${it.bookNumber}" }) { book ->
                                val bundledChapters = remember(uiState.availableBookChapters, book.bookNumber) {
                                    uiState.availableBookChapters.count { it.first == book.bookNumber }
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = dashboardCardColor(),
                                    border = BorderStroke(1.dp, dashboardBorderColor()),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { chapterPickerBook = book }
                                        .testTag("bible_book_card_${book.bookNumber}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (bundledChapters > 0) MaterialTheme.colorScheme.primaryContainer
                                                    else MaterialTheme.colorScheme.surfaceVariant
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = book.bookNumber.toString(),
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = if (bundledChapters > 0) MaterialTheme.colorScheme.onPrimaryContainer
                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = book.name,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = if (bundledChapters > 0) {
                                                    "${book.chapterCount} chapters · $bundledChapters bundled offline"
                                                } else {
                                                    "${book.chapterCount} chapters"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (bundledChapters > 0) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (bundledChapters > 0) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = NeuTheme.colors.limeAccent.copy(alpha = 0.22f)
                                            ) {
                                                Text(
                                                    text = "OFFLINE",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.sp
                                                    ),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        BibleHubTab.SEARCH -> {
                            item(key = "bible_search_input") {
                                OutlinedTextField(
                                    value = uiState.searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    leadingIcon = {
                                        Icon(Icons.Filled.Search, contentDescription = null)
                                    },
                                    placeholder = {
                                        Text(
                                            if (uiState.activeTranslationCode == BibleCanonCatalog.TRANSLATION_SN_BHAIBHERI) {
                                                "Search Shona verses…"
                                            } else {
                                                "Search English verses…"
                                            }
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("bible_search_field")
                                )
                            }
                            if (uiState.searchQuery.isNotBlank() && uiState.searchResults.isEmpty()) {
                                item(key = "bible_search_empty") {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = dashboardCardColor(),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("No matching verses in ${uiState.activeTranslation?.shortName.orEmpty()}")
                                        }
                                    }
                                }
                            } else {
                                items(uiState.searchResults, key = { it.id }) { verse ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = dashboardCardColor(),
                                        border = BorderStroke(1.dp, dashboardBorderColor()),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenChapter(verse.bookNumber, verse.chapterNumber) }
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(
                                                text = verse.reference,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = verse.text,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = LoraFontFamily),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        BibleHubTab.SAVED -> {
                            item(key = "saved_bookmarks_hdr") {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                    Text("BOOKMARKS (${uiState.bookmarks.size})", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                            if (uiState.bookmarks.isEmpty()) {
                                item(key = "bookmarks_empty") {
                                    Text("Tap any verse while reading to bookmark it.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            } else {
                                items(uiState.bookmarks, key = { "bm_${it.verseId}" }) { bm ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = dashboardCardColor(),
                                        border = BorderStroke(1.dp, dashboardBorderColor()),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenChapter(bm.bookNumber, bm.chapterNumber) }
                                    ) {
                                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${bm.bookName} ${bm.chapterNumber}:${bm.verseNumber}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                                Text(bm.verseText, style = MaterialTheme.typography.bodySmall.copy(fontFamily = LoraFontFamily), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                                if (bm.note.isNotBlank()) {
                                                    Text("Note: ${bm.note}", style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic), color = MaterialTheme.colorScheme.secondary)
                                                }
                                            }
                                            IconButton(onClick = { onRemoveBookmark(bm.verseId) }) {
                                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove bookmark")
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "saved_favorites_hdr") {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Text("FAVOURITES (${uiState.favorites.size})", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                            if (uiState.favorites.isEmpty()) {
                                item(key = "favs_empty") {
                                    Text("No favourite verses saved in this translation yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            } else {
                                items(uiState.favorites, key = { "fv_${it.verseId}" }) { fv ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = dashboardCardColor(),
                                        border = BorderStroke(1.dp, dashboardBorderColor()),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenChapter(fv.bookNumber, fv.chapterNumber) }
                                    ) {
                                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${fv.bookName} ${fv.chapterNumber}:${fv.verseNumber}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                                Text(fv.verseText, style = MaterialTheme.typography.bodySmall.copy(fontFamily = LoraFontFamily), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            }
                                            IconButton(onClick = { onRemoveFavorite(fv.verseId) }) {
                                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove favourite")
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "saved_history_hdr") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                        Text("READING HISTORY", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                    }
                                    if (uiState.history.isNotEmpty()) {
                                        TextButton(onClick = onClearHistory) { Text("Clear") }
                                    }
                                }
                            }
                            if (uiState.history.isEmpty()) {
                                item(key = "history_empty") {
                                    Text("Chapters you open will appear here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            } else {
                                items(uiState.history, key = { "hist_${it.id}" }) { entry ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = dashboardCardColor(),
                                        border = BorderStroke(1.dp, dashboardBorderColor()),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenChapter(entry.bookNumber, entry.chapterNumber) }
                                    ) {
                                        Text(
                                            text = "${entry.bookName} ${entry.chapterNumber}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Chapter Picker Bottom Sheet
    chapterPickerBook?.let { book ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val availableSet = remember(uiState.availableBookChapters, book.bookNumber) {
            uiState.availableBookChapters
                .filter { it.first == book.bookNumber }
                .map { it.second }
                .toSet()
        }
        ModalBottomSheet(
            onDismissRequest = { chapterPickerBook = null },
            sheetState = sheetState,
            containerColor = NeuTheme.colors.surface,
            dragHandle = { NeuSheetGrabber() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 26.dp)
            ) {
                Text(
                    text = book.name,
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = PlayfairDisplayFontFamily),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (availableSet.isNotEmpty()) {
                        "Highlighted chapters are bundled offline"
                    } else {
                        "Select any chapter to view availability"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 56.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(260.dp)
                ) {
                    items((1..book.chapterCount).toList()) { chapter ->
                        val isOffline = chapter in availableSet
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isOffline) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    chapterPickerBook = null
                                    onOpenChapter(book.bookNumber, chapter)
                                }
                                .testTag("bible_chapter_pick_${book.bookNumber}_$chapter")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = chapter.toString(),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isOffline) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
