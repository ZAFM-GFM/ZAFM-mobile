package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.HymnLocalRepository
import com.example.data.local.ZafmDatabase
import com.example.model.AudioDownloadStatus
import com.example.model.Hymn
import com.example.model.HymnBookContent
import com.example.model.HymnSection
import com.example.model.SectionType
import com.example.model.SortMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HymnRoomRepositoryTest {

    private lateinit var database: ZafmDatabase
    private lateinit var repository: HymnLocalRepository
    private var fakeClock = 1_000L

    private val sampleHymns = listOf(
        Hymn(
            id = 1,
            pageNumber = 1,
            title = "Ishe Taungana",
            category = "Worship",
            sections = listOf(
                HymnSection(SectionType.VERSE, listOf("Ishe taungana pamberi penyu")),
                HymnSection(SectionType.CHORUS, listOf("Halleluya kuna Mwari"))
            )
        ),
        Hymn(
            id = 2,
            pageNumber = 13,
            title = "Matakura Kuipa Jesu",
            category = "Praise",
            sections = listOf(
                HymnSection(SectionType.VERSE, listOf("Matakura kuipa kwedu pamuchinjikwa"))
            ),
            audioAsset = "audio/hymn_25.mp3"
        ),
        Hymn(
            id = 3,
            pageNumber = 22,
            title = "Mweya Mutsvene WaBaba",
            category = "Prayer",
            sections = listOf(
                HymnSection(SectionType.VERSE, listOf("Burukai Mweya mutsvene mutitungamirire"))
            ),
            audioAsset = "audio/hymn_38.mp3"
        ),
        Hymn(
            id = 4,
            pageNumber = 30,
            title = "Tinokutendai Tenzi",
            category = "Thanksgiving",
            sections = listOf(
                HymnSection(SectionType.VERSE, listOf("Tinopa kutenda nekugara kwamaiita"))
            ),
            audioUrl = "https://example.org/audio/thanksgiving.mp3"
        ),
        Hymn(
            id = 5,
            pageNumber = 35,
            title = "Mutsai Vana Venyu",
            category = "Revival",
            sections = listOf(
                HymnSection(SectionType.VERSE, listOf("Mutsai moto wemweya mukati medu"))
            )
        )
    )

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = ZafmDatabase.createInMemory(context)
        fakeClock = 1_000L
        repository = HymnLocalRepository(
            hymnDao = database.hymnDao(),
            seedLoader = { sampleHymns },
            legacyFavoritesProvider = { setOf(2) },
            legacyRecentsProvider = { listOf(3, 1) },
            nowMillis = { fakeClock++ }
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun seedDatabase_migratesLegacyFavoritesAndRecents() = runTest {
        val count = repository.ensureSeeded()
        assertEquals(5, count)

        val favorites = repository.observeFavorites().first()
        assertEquals(listOf(2), favorites.map { it.id })

        val recents = repository.observeRecentlyPlayed().first()
        assertEquals(listOf(3, 1), recents.map { it.id })
    }

    @Test
    fun search_matchesTitleNumberAndLyrics() = runTest {
        repository.ensureSeeded()

        val byTitle = repository.searchHymns("Mweya").first()
        assertEquals(listOf(3, 5), byTitle.map { it.id })

        val byPageNumber = repository.searchHymns("13").first()
        assertEquals(listOf(2), byPageNumber.map { it.id })

        val byPagePrefix = repository.searchHymns("page 22").first()
        assertEquals(listOf(3), byPagePrefix.map { it.id })

        val byLyric = repository.searchHymns("pamuchinjikwa").first()
        assertEquals(listOf(2), byLyric.map { it.id })

        val byChorusLyric = repository.searchHymns("Halleluya").first()
        assertEquals(listOf(1), byChorusLyric.map { it.id })
    }

    @Test
    fun categories_filterAllFiveRequestedCategoriesAndAudio() = runTest {
        repository.ensureSeeded()

        assertTrue(
            HymnBookContent.categories.containsAll(
                listOf("All", "Audio", "Praise", "Worship", "Thanksgiving", "Prayer", "Revival")
            )
        )

        assertEquals(listOf(2), repository.searchHymns("", "Praise").first().map { it.id })
        assertEquals(listOf(1), repository.searchHymns("", "Worship").first().map { it.id })
        assertEquals(listOf(4), repository.searchHymns("", "Thanksgiving").first().map { it.id })
        assertEquals(listOf(3), repository.searchHymns("", "Prayer").first().map { it.id })
        assertEquals(listOf(5), repository.searchHymns("", "Revival").first().map { it.id })
        assertEquals(listOf(2, 3, 4), repository.searchHymns("", "Audio").first().map { it.id })
    }

    @Test
    fun favorites_addAndRemovePersistInRoom() = runTest {
        repository.ensureSeeded()

        val added = repository.toggleFavorite(1)
        assertTrue(added)
        assertEquals(listOf(1, 2), repository.observeFavorites().first().map { it.id })

        val removed = repository.toggleFavorite(2)
        assertFalse(removed)
        assertEquals(listOf(1), repository.observeFavorites().first().map { it.id })
    }

    @Test
    fun recents_recordClearAndRestoreWorkInOrder() = runTest {
        repository.ensureSeeded()

        repository.recordRecent(5, positionMs = 4500)
        val afterRecord = repository.observeRecentlyPlayed().first()
        assertEquals(5, afterRecord.first().id)
        assertEquals(4500, afterRecord.first().lastPositionMs)

        val snapshotIds = afterRecord.map { it.id }
        repository.clearRecents()
        assertTrue(repository.observeRecentlyPlayed().first().isEmpty())

        repository.restoreRecents(snapshotIds)
        assertEquals(snapshotIds, repository.observeRecentlyPlayed().first().map { it.id })
    }

    @Test
    fun offlineDownloadMetadata_persistsLocalPathAndStatus() = runTest {
        repository.ensureSeeded()

        repository.updateAudioDownload(
            hymnId = 4,
            status = AudioDownloadStatus.DOWNLOADED,
            localPath = "/data/user/0/app/files/hymn_audio/hymn_4.mp3"
        )

        val loaded = repository.getHymnById(4)!!
        assertEquals(AudioDownloadStatus.DOWNLOADED, loaded.downloadStatus)
        assertEquals("/data/user/0/app/files/hymn_audio/hymn_4.mp3", loaded.localAudioPath)
        assertTrue(loaded.isDownloadedOffline)

        repository.updateAudioDownload(4, AudioDownloadStatus.REMOTE_ONLY, null)
        val cleared = repository.getHymnById(4)!!
        assertEquals(AudioDownloadStatus.REMOTE_ONLY, cleared.downloadStatus)
        assertNull(cleared.localAudioPath)
        assertFalse(cleared.isDownloadedOffline)
    }

    @Test
    fun sortMode_ordersNumericallyAndAlphabetically() = runTest {
        repository.ensureSeeded()

        val byPage = repository.observeAllHymns(SortMode.NUMERICAL).first()
        assertEquals(listOf(1, 13, 22, 30, 35), byPage.map { it.pageNumber })

        val byTitle = repository.observeAllHymns(SortMode.ALPHABETICAL).first()
        assertEquals(
            listOf(
                "Ishe Taungana",
                "Matakura Kuipa Jesu",
                "Mutsai Vana Venyu",
                "Mweya Mutsvene WaBaba",
                "Tinokutendai Tenzi"
            ),
            byTitle.map { it.title }
        )
    }
}
