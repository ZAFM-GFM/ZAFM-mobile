package com.example

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.UserPreferences
import com.example.media.AudioDownloadResult
import com.example.media.AudioSourceMode
import com.example.media.HymnAudioDownloadManager
import com.example.media.HymnAudioState
import com.example.media.HymnPlaybackService
import com.example.media.RemoteStreamPayload
import com.example.model.AudioDownloadStatus
import com.example.model.Hymn
import com.example.model.HymnSection
import com.example.model.SectionType
import com.example.ui.HymnUiState
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.screens.HymnReaderScreen
import com.example.ui.screens.HymnsScreen
import com.example.ui.theme.ZafmHymnsTheme
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.File
import java.nio.file.Files

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HymnalPlaybackAndOfflineTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val bundledHymn = Hymn(
        id = 25,
        pageNumber = 13,
        title = "Matakura Kuipa Jesu",
        category = "Praise",
        sections = listOf(
            HymnSection(SectionType.VERSE, listOf("Matakura kuipa Jesu pamuchinjikwa"))
        ),
        audioAsset = "audio/hymn_25.mp3"
    )

    private val remoteHymn = Hymn(
        id = 90,
        pageNumber = 40,
        title = "Tenda Mwari Wedu",
        category = "Thanksgiving",
        sections = listOf(
            HymnSection(SectionType.VERSE, listOf("Tinotenda zvose zvamaita"))
        ),
        audioUrl = "https://example.org/audio/tenda_mwari.mp3",
        downloadStatus = AudioDownloadStatus.REMOTE_ONLY
    )

    @Test
    fun playbackService_isRegisteredForMediaSessionService() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val intent = Intent("androidx.media3.session.MediaSessionService")
            .setPackage(context.packageName)
        val services = context.packageManager.queryIntentServices(intent, 0)
        assertTrue(
            "Expected HymnPlaybackService to handle MediaSessionService action",
            services.any { it.serviceInfo.name == HymnPlaybackService::class.java.name }
        )
    }

    @Test
    fun mediaItemBuilder_setsOfflineAndStreamingUrisAndMetadata() {
        val tempFile = File.createTempFile("hymn_90", ".mp3").apply {
            writeBytes(ByteArray(64) { 1 })
            deleteOnExit()
        }

        val bundledItem = HymnPlaybackService.buildMediaItem(bundledHymn, null)
        assertNotNull(bundledItem)
        assertEquals("asset:///audio/hymn_25.mp3", bundledItem!!.localConfiguration?.uri.toString())
        assertEquals("Matakura Kuipa Jesu", bundledItem.mediaMetadata.title.toString())
        assertEquals(
            "ZAFM Global Faith Ministries",
            bundledItem.mediaMetadata.artist.toString()
        )
        assertEquals(
            AudioSourceMode.BUNDLED_OFFLINE.name,
            bundledItem.mediaMetadata.extras?.getString(HymnPlaybackService.EXTRA_SOURCE_MODE)
        )

        val downloadedItem = HymnPlaybackService.buildMediaItem(remoteHymn, tempFile.absolutePath)
        assertNotNull(downloadedItem)
        assertTrue(downloadedItem!!.localConfiguration?.uri.toString().startsWith("file://"))
        assertEquals(
            AudioSourceMode.DOWNLOADED_OFFLINE.name,
            downloadedItem.mediaMetadata.extras?.getString(HymnPlaybackService.EXTRA_SOURCE_MODE)
        )

        val streamingItem = HymnPlaybackService.buildMediaItem(remoteHymn, null)
        assertNotNull(streamingItem)
        assertEquals(
            "https://example.org/audio/tenda_mwari.mp3",
            streamingItem!!.localConfiguration?.uri.toString()
        )
        assertEquals(
            AudioSourceMode.STREAMING_ONLINE.name,
            streamingItem.mediaMetadata.extras?.getString(HymnPlaybackService.EXTRA_SOURCE_MODE)
        )
    }

    @Test
    fun downloadManager_handlesBundledOfflineDownloadAndDelete() = runTest {
        val tempDir = Files.createTempDirectory("zafm_audio_test").toFile()
        try {
            val fakeAudioBytes = ByteArray(1024) { (it % 120).toByte() }
            val statuses = mutableListOf<Pair<AudioDownloadStatus, String?>>()
            val manager = HymnAudioDownloadManager(
                audioDirectory = tempDir,
                streamOpener = {
                    RemoteStreamPayload(
                        inputStream = ByteArrayInputStream(fakeAudioBytes),
                        contentLength = fakeAudioBytes.size.toLong()
                    )
                }
            )

            // Bundled asset reports AlreadyBundled
            val bundledResult = manager.downloadHymnAudio(bundledHymn, isOnline = false) { s, p ->
                statuses.add(s to p)
            }
            assertEquals(AudioDownloadResult.AlreadyBundled, bundledResult)

            // Offline remote download is rejected honestly
            val offlineResult = manager.downloadHymnAudio(remoteHymn, isOnline = false) { s, p ->
                statuses.add(s to p)
            }
            assertEquals(AudioDownloadResult.Offline, offlineResult)

            // Insecure http:// URL is rejected
            val insecureHymn = remoteHymn.copy(audioUrl = "http://example.org/insecure.mp3")
            val insecureResult = manager.downloadHymnAudio(insecureHymn, isOnline = true) { s, p ->
                statuses.add(s to p)
            }
            assertTrue(insecureResult is AudioDownloadResult.Error)

            // Real HTTPS stream writes file atomically
            val success = manager.downloadHymnAudio(remoteHymn, isOnline = true) { s, p ->
                statuses.add(s to p)
            }
            assertTrue(success is AudioDownloadResult.Success)
            val savedPath = (success as AudioDownloadResult.Success).localPath
            assertTrue(File(savedPath).exists())
            assertEquals(fakeAudioBytes.size.toLong(), File(savedPath).length())

            // Delete removes offline file and resets status to REMOTE_ONLY
            val downloaded = remoteHymn.copy(
                localAudioPath = savedPath,
                downloadStatus = AudioDownloadStatus.DOWNLOADED
            )
            val deleted = manager.deleteOfflineAudio(downloaded) { s, p ->
                statuses.add(s to p)
            }
            assertTrue(deleted)
            assertFalse(File(savedPath).exists())
            assertEquals(AudioDownloadStatus.REMOTE_ONLY to null, statuses.last())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun hymnsScreen_showsOfflineBannerAndCategoryEmptyState() {
        var cleared = false
        composeTestRule.setContent {
            ZafmHymnsTheme {
                HymnsScreen(
                    uiState = HymnUiState(
                        isLoading = false,
                        allHymns = listOf(bundledHymn),
                        displayedHymns = emptyList(),
                        selectedCategory = "Revival",
                        isOnline = false
                    ),
                    listState = rememberLazyListState(),
                    isBottomBarVisible = true,
                    floatingBarBottomSpace = true,
                    onBackToHome = {},
                    onSearchChange = {},
                    onSetBottomSearchVisible = {},
                    onCategorySelected = {},
                    onClearFilters = { cleared = true },
                    onRetryLoad = {},
                    onHymnClick = {},
                    onToggleFavorite = {},
                    onToggleSortMode = {},
                    onOpenJumpDialog = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hymns_offline_banner").assertIsDisplayed()
        composeTestRule.onNodeWithText("No Revival hymns yet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("empty_state_clear_button")
            .performScrollTo()
            .performClick()
        assertTrue(cleared)
    }

    @Test
    fun readerScreen_supportsPrevNextFavoriteAndDownloadControls() {
        var favToggledId: Int? = null
        var downloadRequested = false
        var pageChangedTo: Int? = null

        composeTestRule.setContent {
            ZafmHymnsTheme {
                HymnReaderScreen(
                    hymns = listOf(bundledHymn, remoteHymn),
                    initialHymnId = bundledHymn.id,
                    preferences = UserPreferences(),
                    audioState = HymnAudioState(),
                    isOnline = true,
                    onBack = {},
                    onPageChanged = { pageChangedTo = it },
                    onToggleFavorite = { favToggledId = it },
                    onOpenJumpDialog = {},
                    onToggleAudio = {},
                    onSeekAudio = {},
                    onSkipAudio = {},
                    onDownloadAudio = { downloadRequested = true },
                    onSetFontSize = {},
                    onSetThemeMode = {},
                    onSetKeepScreenOn = {},
                    onSetHighlightChorus = {},
                    onSetCenterLyrics = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("BUNDLED OFFLINE").assertIsDisplayed()

        // Favorite toggle on first hymn
        composeTestRule.onNodeWithTag("reader_favorite_button").performClick()
        assertEquals(bundledHymn.id, favToggledId)

        // Move to next hymn (remote downloadable audio)
        composeTestRule.onNodeWithTag("reader_next_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(remoteHymn.id, pageChangedTo)
        composeTestRule.onNodeWithTag("audio_download_button").performClick()
        assertTrue(downloadRequested)
    }

    @Test
    fun miniAudioPlayerBar_handlesOpenToggleAndClose() {
        var openedId: Int? = null
        var toggled = false
        var closed = false

        composeTestRule.setContent {
            ZafmHymnsTheme {
                MiniAudioPlayerBar(
                    audioState = HymnAudioState(
                        activeHymnId = 25,
                        activeHymnTitle = "Matakura Kuipa Jesu",
                        activeHymnPage = 13,
                        isPlaying = true,
                        sourceMode = AudioSourceMode.BUNDLED_OFFLINE,
                        positionMs = 10_000,
                        durationMs = 120_000
                    ),
                    onOpenHymn = { openedId = it },
                    onTogglePlayPause = { toggled = true },
                    onClose = { closed = true }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("mini_audio_player_bar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Matakura Kuipa Jesu").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mini_player_play_pause_button").performClick()
        assertTrue(toggled)
        composeTestRule.onNodeWithTag("mini_player_close_button").performClick()
        assertTrue(closed)
        composeTestRule.onNodeWithTag("mini_audio_player_bar").performClick()
        assertEquals(25, openedId)
    }
}
