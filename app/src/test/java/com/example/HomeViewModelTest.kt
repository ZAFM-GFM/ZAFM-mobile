package com.example

import com.example.home.DailyVerse
import com.example.home.DevotionalPreview
import com.example.home.HomeContentSource
import com.example.home.HomeHymnSnapshot
import com.example.home.HomeUiState
import com.example.home.HomeViewModel
import com.example.home.ProgramSummary
import com.example.home.WorshipNotice
import com.example.model.Hymn
import com.example.model.HymnSection
import com.example.model.SectionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakeHomeContentSource(
        var shouldFail: Boolean = false,
        var program: ProgramSummary? = null,
        var notices: List<WorshipNotice> = emptyList()
    ) : HomeContentSource {
        override suspend fun loadDailyVerse(): DailyVerse {
            if (shouldFail) throw IllegalStateException("Network offline")
            return DailyVerse(
                quote = "For with God nothing shall be impossible.",
                reference = "Luke 1:37",
                theme = "Faith"
            )
        }

        override suspend fun loadTodayProgram(): ProgramSummary? = program

        override suspend fun loadDailyDevotional(): DevotionalPreview = DevotionalPreview(
            id = "dev_1",
            title = "A Heart Ready for Worship",
            scriptureReference = "Colossians 3:16",
            scriptureQuote = "Let the word of Christ dwell in you richly.",
            reflectionBody = "Pause and sing with gratitude today.",
            isSampleContent = true
        )

        override suspend fun loadNotices(): List<WorshipNotice> = notices

        override fun greetingForCurrentTime(): String = "Good Morning"
    }

    @Test
    fun `initial load emits Loading then Success with honest empty program`() = runTest {
        val vm = HomeViewModel(FakeHomeContentSource())
        assertTrue(vm.uiState.value is HomeUiState.Loading)

        advanceUntilIdle()
        val state = vm.uiState.value as HomeUiState.Success
        assertEquals("Good Morning", state.data.greeting)
        assertEquals("Luke 1:37", state.data.dailyVerse.reference)
        assertNull(state.data.todayProgram)
        assertTrue(state.data.notices.isEmpty())
    }

    @Test
    fun `failed load emits Error and retry recovers to Success`() = runTest {
        val fake = FakeHomeContentSource(shouldFail = true)
        val vm = HomeViewModel(fake)
        advanceUntilIdle()

        val errorState = vm.uiState.value as HomeUiState.Error
        assertTrue(errorState.message.contains("offline"))

        fake.shouldFail = false
        vm.retry()
        advanceUntilIdle()

        assertTrue(vm.uiState.value is HomeUiState.Success)
    }

    @Test
    fun `updateHymnSnapshot updates catalog counts and recent hymns live`() = runTest {
        val vm = HomeViewModel(FakeHomeContentSource())
        advanceUntilIdle()

        val sampleHymn = Hymn(
            id = 25,
            pageNumber = 13,
            title = "Matakura Kuipa Jesu",
            category = "Worship",
            sections = listOf(HymnSection(SectionType.VERSE, listOf("Matakura kuipa Jesu"))),
            audioAsset = "audio/hymn_25.mp3"
        )
        vm.updateHymnSnapshot(
            HomeHymnSnapshot(
                totalHymns = 88,
                offlineAudioCount = 2,
                favoriteCount = 5,
                recentHymns = listOf(sampleHymn)
            )
        )

        val state = vm.uiState.value as HomeUiState.Success
        assertEquals(88, state.data.hymnSnapshot.totalHymns)
        assertEquals(2, state.data.hymnSnapshot.offlineAudioCount)
        assertEquals(5, state.data.hymnSnapshot.favoriteCount)
        assertEquals(1, state.data.hymnSnapshot.recentHymns.size)
    }
}
