package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ZafmDatabase
import com.example.data.programs.ChurchProgram
import com.example.data.programs.ProgramDateHelper
import com.example.data.programs.ProgramStatus
import com.example.data.programs.ProgramSyncResult
import com.example.data.programs.ProgramsRemoteDataSource
import com.example.data.programs.ProgramsRepository
import com.example.data.programs.SupabaseProgramsDataSource
import com.example.programs.AlarmBackend
import com.example.programs.ProgramReminderScheduler
import com.example.programs.ProgramsUiState
import com.example.programs.ReminderScheduleResult
import com.example.ui.screens.ProgramsScreen
import com.example.ui.theme.ZafmHymnsTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ProgramsModuleTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var database: ZafmDatabase

    private val nowMs = 1_767_225_600_000L // 2026-01-01T00:00:00Z
    private val oneHourMs = 3_600_000L
    private val oneDayMs = 86_400_000L

    private val pastProgram = ChurchProgram(
        id = "p_past",
        title = "Past Prayer Meeting",
        description = "Completed prayer night",
        category = "Prayer",
        ministry = "Intercession",
        venue = "Main Hall",
        startEpochMs = nowMs - 2 * oneDayMs,
        endEpochMs = nowMs - 2 * oneDayMs + 2 * oneHourMs
    )
    private val ongoingProgram = ChurchProgram(
        id = "p_live",
        title = "Ongoing Worship Service",
        description = "In progress",
        category = "Worship",
        ministry = "Worship Team",
        venue = "Sanctuary",
        startEpochMs = nowMs - oneHourMs,
        endEpochMs = nowMs + oneHourMs
    )
    private val upcomingProgram = ChurchProgram(
        id = "p_up",
        title = "Upcoming Youth Fellowship",
        description = "Youth gathering",
        category = "Youth",
        ministry = "Youth Ministry",
        venue = "Youth Center",
        startEpochMs = nowMs + 2 * oneDayMs,
        endEpochMs = nowMs + 2 * oneDayMs + 3 * oneHourMs
    )

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = ZafmDatabase.createInMemory(context)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun dateHelper_classifiesFiltersAndBuildsCalendarStrip() {
        assertEquals(ProgramStatus.PAST, pastProgram.statusAt(nowMs))
        assertEquals(ProgramStatus.ONGOING, ongoingProgram.statusAt(nowMs))
        assertEquals(ProgramStatus.UPCOMING, upcomingProgram.statusAt(nowMs))

        val all = listOf(pastProgram, ongoingProgram, upcomingProgram)
        assertEquals(
            listOf("p_up"),
            ProgramDateHelper.filterPrograms(all, ProgramStatus.UPCOMING, "All", null, nowMs).map { it.id }
        )
        assertEquals(
            listOf("p_live"),
            ProgramDateHelper.filterPrograms(all, ProgramStatus.ONGOING, "Worship", null, nowMs).map { it.id }
        )
        assertTrue(
            ProgramDateHelper.filterPrograms(all, ProgramStatus.UPCOMING, "Prayer", null, nowMs).isEmpty()
        )
        assertEquals(
            listOf("p_past"),
            ProgramDateHelper.filterPrograms(all, ProgramStatus.PAST, "Intercession", null, nowMs).map { it.id }
        )

        val strip = ProgramDateHelper.buildCalendarStrip(all, nowMs, TimeZone.getTimeZone("UTC"))
        assertTrue(strip.any { it.isToday })
        assertTrue(strip.any { it.programCount == 1 })

        val parsed = ProgramDateHelper.parseIso8601ToEpochMs("2026-01-01T00:00:00Z")
        assertNotNull(parsed)
        assertEquals(nowMs, parsed)
    }

    @Test
    fun supabaseSource_handlesUnconfiguredAndParsesAuthorizedJson() = runTest {
        val unconfigured = SupabaseProgramsDataSource(supabaseUrl = "", supabaseAnonKey = "")
        assertFalse(unconfigured.isConfigured)
        assertEquals(ProgramSyncResult.NotConfigured, unconfigured.fetchPublishedPrograms())

        val json = """
            [
              {
                "id": "evt_1",
                "title": "Published Worship Gathering",
                "description": "Authorized event",
                "category": "Worship",
                "ministry": "ZAFM",
                "venue": "Central Sanctuary",
                "start_time": "2026-01-05T09:00:00Z",
                "end_time": "2026-01-05T11:30:00Z",
                "is_official": true
              }
            ]
        """.trimIndent()
        val configured = SupabaseProgramsDataSource(
            supabaseUrl = "https://example.supabase.co",
            supabaseAnonKey = "public-anon-test-key",
            httpFetcher = { _, _ -> json }
        )
        assertTrue(configured.isConfigured)
        val result = configured.fetchPublishedPrograms()
        assertTrue(result is ProgramSyncResult.Success)
        val items = (result as ProgramSyncResult.Success).programs
        assertEquals(1, items.size)
        assertEquals("Published Worship Gathering", items.first().title)
        assertEquals("Central Sanctuary", items.first().venue)
    }

    @Test
    fun repository_cachesProgramsAndPreservesReminderSettingsAcrossSync() = runTest {
        val fakeRemote = object : ProgramsRemoteDataSource {
            override val isConfigured: Boolean = true
            var payload = listOf(upcomingProgram)
            override suspend fun fetchPublishedPrograms(): ProgramSyncResult =
                ProgramSyncResult.Success(payload)
        }
        val repo = ProgramsRepository(
            programDao = database.programDao(),
            remoteDataSource = fakeRemote,
            nowMillis = { nowMs }
        )

        assertEquals(ProgramSyncResult.Offline, repo.syncWithBackend(isOnline = false))
        assertTrue(repo.syncWithBackend(isOnline = true) is ProgramSyncResult.Success)

        repo.setReminder(upcomingProgram.id, enabled = true, leadMinutes = 60)
        // Re-sync with updated title should keep local reminder enabled & leadMinutes = 60
        fakeRemote.payload = listOf(upcomingProgram.copy(title = "Updated Youth Fellowship"))
        repo.syncWithBackend(isOnline = true)

        val cached = repo.observePrograms().first()
        assertEquals(1, cached.size)
        assertEquals("Updated Youth Fellowship", cached.first().title)
        assertTrue(cached.first().reminderEnabled)
        assertEquals(60, cached.first().reminderLeadMinutes)
    }

    @Test
    fun reminderScheduler_schedulesFutureCancelsAndRejectsPast() {
        val scheduled = mutableMapOf<String, Long>()
        val backend = object : AlarmBackend {
            override fun schedule(program: ChurchProgram, triggerEpochMs: Long) {
                scheduled[program.id] = triggerEpochMs
            }

            override fun cancel(programId: String) {
                scheduled.remove(programId)
            }
        }
        val scheduler = ProgramReminderScheduler(backend, nowMillis = { nowMs })

        val pastResult = scheduler.scheduleReminder(pastProgram, leadMinutes = 30)
        assertEquals(ReminderScheduleResult.PastTriggerTime, pastResult)
        assertTrue(scheduled.isEmpty())

        val futureResult = scheduler.scheduleReminder(upcomingProgram, leadMinutes = 60)
        assertTrue(futureResult is ReminderScheduleResult.Scheduled)
        val expectedTrigger = upcomingProgram.startEpochMs - 60 * 60_000L
        assertEquals(expectedTrigger, scheduled[upcomingProgram.id])

        val cancelResult = scheduler.cancelReminder(upcomingProgram.id)
        assertEquals(ReminderScheduleResult.Cancelled, cancelResult)
        assertFalse(scheduled.containsKey(upcomingProgram.id))
    }

    @Test
    fun programsScreen_rendersEmptyOfflineAndEventCardStates() {
        var openedId: String? = null
        var statusSelected: ProgramStatus? = null

        composeTestRule.setContent {
            ZafmHymnsTheme {
                ProgramsScreen(
                    uiState = ProgramsUiState(
                        isLoading = false,
                        isOnline = false,
                        isRemoteConfigured = false,
                        allPrograms = listOf(upcomingProgram),
                        filteredPrograms = listOf(upcomingProgram),
                        calendarDays = ProgramDateHelper.buildCalendarStrip(listOf(upcomingProgram), nowMs),
                        selectedStatus = ProgramStatus.UPCOMING,
                        nowEpochMs = nowMs
                    ),
                    floatingBarBottomSpace = true,
                    onBackToHome = {},
                    onOpenHymns = {},
                    onRefresh = {},
                    onSelectStatus = { statusSelected = it },
                    onSelectCategory = {},
                    onSelectDayKey = {},
                    onClearFilters = {},
                    onOpenDetails = { openedId = it },
                    onDismissDetails = {},
                    onToggleReminder = { _, _ -> },
                    onClearStatusMessage = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("programs_offline_banner").assertIsDisplayed()
        composeTestRule.onNodeWithText("Upcoming Youth Fellowship").assertIsDisplayed()
        composeTestRule.onNodeWithTag("program_card_p_up").performClick()
        assertEquals("p_up", openedId)

        composeTestRule.onNodeWithTag("programs_status_ongoing").performClick()
        assertEquals(ProgramStatus.ONGOING, statusSelected)
    }
}
