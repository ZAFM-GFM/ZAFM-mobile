package com.example

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import com.example.home.DailyVerse
import com.example.home.DevotionalPreview
import com.example.home.HomeDashboardData
import com.example.home.HomeHymnSnapshot
import com.example.home.HomeUiState
import com.example.home.ProgramSummary
import com.example.model.Hymn
import com.example.model.HymnSection
import com.example.model.SectionType
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.ZafmHymnsTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomeDashboardTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun sampleData(
        program: ProgramSummary? = null,
        recents: List<Hymn> = emptyList()
    ) = HomeDashboardData(
        greeting = "Good Morning",
        featuredTitle = "Lift Your Voice in Worship",
        featuredSubtitle = "Sing offline Shona hymns and listen anytime.",
        dailyVerse = DailyVerse(
            quote = "For with God nothing shall be impossible.",
            reference = "Luke 1:37",
            theme = "Faith"
        ),
        todayProgram = program,
        devotional = DevotionalPreview(
            id = "dev_1",
            title = "A Heart Ready for Worship",
            scriptureReference = "Colossians 3:16",
            scriptureQuote = "Let the word of Christ dwell in you richly.",
            reflectionBody = "Pause and sing with gratitude today.",
            isSampleContent = true
        ),
        notices = emptyList(),
        hymnSnapshot = HomeHymnSnapshot(
            totalHymns = 88,
            offlineAudioCount = 2,
            favoriteCount = 3,
            recentHymns = recents
        )
    )

    @Test
    fun loadingState_displaysSkeletonLoader() {
        composeTestRule.setContent {
            ZafmHymnsTheme {
                HomeScreen(
                    homeState = HomeUiState.Loading,
                    listState = rememberLazyListState(),
                    floatingBarBottomSpace = true,
                    onRetry = {},
                    onOpenHymns = {},
                    onOpenAudioHymns = {},
                    onOpenBible = {},
                    onOpenPrograms = {},
                    onOpenFavorites = {},
                    onOpenProfileSettings = {},
                    onHymnClick = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_loading_state").assertIsDisplayed()
    }

    @Test
    fun errorState_displaysMessageAndTriggersRetry() {
        var retried = false
        composeTestRule.setContent {
            ZafmHymnsTheme {
                HomeScreen(
                    homeState = HomeUiState.Error("Unable to reach server"),
                    listState = rememberLazyListState(),
                    floatingBarBottomSpace = true,
                    onRetry = { retried = true },
                    onOpenHymns = {},
                    onOpenAudioHymns = {},
                    onOpenBible = {},
                    onOpenPrograms = {},
                    onOpenFavorites = {},
                    onOpenProfileSettings = {},
                    onHymnClick = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_error_state").assertIsDisplayed()
        composeTestRule.onNodeWithText("Unable to reach server").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_retry_button").performClick()
        assertTrue(retried)
    }

    @Test
    fun successState_rendersAllSectionsAndTriggersNavigationCallbacks() {
        val clickedRoutes = mutableListOf<String>()
        var openedHymnId = -1
        val recentHymn = Hymn(
            id = 38,
            pageNumber = 22,
            title = "Mweya Mutsvene WaBaba",
            category = "Worship",
            sections = listOf(HymnSection(SectionType.VERSE, listOf("Mweya Mutsvene huyai"))),
            audioAsset = "audio/hymn_38.mp3"
        )

        composeTestRule.setContent {
            ZafmHymnsTheme {
                HomeScreen(
                    homeState = HomeUiState.Success(sampleData(recents = listOf(recentHymn))),
                    listState = rememberLazyListState(),
                    floatingBarBottomSpace = true,
                    onRetry = {},
                    onOpenHymns = { clickedRoutes.add("hymns") },
                    onOpenAudioHymns = { clickedRoutes.add("audio") },
                    onOpenBible = { clickedRoutes.add("bible") },
                    onOpenPrograms = { clickedRoutes.add("programs") },
                    onOpenFavorites = { clickedRoutes.add("favorites") },
                    onOpenProfileSettings = { clickedRoutes.add("profile") },
                    onHymnClick = { openedHymnId = it }
                )
            }
        }
        composeTestRule.waitForIdle()

        // Top branding, greeting, profile & notification controls
        composeTestRule.onNodeWithTag("home_greeting_text").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_notifications_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_profile_button").performClick()
        assertEquals("profile", clickedRoutes.last())

        // Featured banner & daily verse
        composeTestRule.onNodeWithTag("home_featured_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_dashboard_list").performScrollToKey("daily_verse")
        composeTestRule.onNodeWithTag("home_daily_verse_card").assertIsDisplayed()

        // 4 Quick-access cards
        composeTestRule.onNodeWithTag("home_dashboard_list").performScrollToKey("quick_access_grid")
        composeTestRule.onNodeWithTag("home_tile_hymns").performClick()
        composeTestRule.onNodeWithTag("home_tile_bible").performClick()
        composeTestRule.onNodeWithTag("home_tile_programs").performClick()
        composeTestRule.onNodeWithTag("home_tile_favorites").performClick()
        assertEquals(listOf("profile", "hymns", "bible", "programs", "favorites"), clickedRoutes)

        // Today's program empty state (no fake schedule)
        composeTestRule.onNodeWithTag("home_dashboard_list").performScrollToKey("today_program")
        composeTestRule.onNodeWithText("No official program published").assertIsDisplayed()

        // Recently played hymns card click
        composeTestRule.onNodeWithTag("home_dashboard_list").performScrollToKey("recent_hymns")
        composeTestRule.onNodeWithTag("home_recent_hymn_38").performClick()
        assertEquals(38, openedHymnId)

        // Daily devotional preview opens sheet
        composeTestRule.onNodeWithTag("home_dashboard_list").performScrollToKey("daily_devotional")
        composeTestRule.onNodeWithTag("home_devotional_card").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("devotional_sheet").assertIsDisplayed()
    }

    @Test
    fun notificationsButton_opensHonestEmptySheet() {
        composeTestRule.setContent {
            ZafmHymnsTheme {
                HomeScreen(
                    homeState = HomeUiState.Success(sampleData()),
                    listState = rememberLazyListState(),
                    floatingBarBottomSpace = true,
                    onRetry = {},
                    onOpenHymns = {},
                    onOpenAudioHymns = {},
                    onOpenBible = {},
                    onOpenPrograms = {},
                    onOpenFavorites = {},
                    onOpenProfileSettings = {},
                    onHymnClick = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_notifications_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("notifications_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithText("No new announcements").assertIsDisplayed()
    }

    @Test
    fun emptyRecentHymns_displaysEmptyStateCard() {
        composeTestRule.setContent {
            ZafmHymnsTheme {
                HomeScreen(
                    homeState = HomeUiState.Success(sampleData(recents = emptyList())),
                    listState = rememberLazyListState(),
                    floatingBarBottomSpace = true,
                    onRetry = {},
                    onOpenHymns = {},
                    onOpenAudioHymns = {},
                    onOpenBible = {},
                    onOpenPrograms = {},
                    onOpenFavorites = {},
                    onOpenProfileSettings = {},
                    onHymnClick = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_dashboard_list").performScrollToKey("recent_hymns")
        composeTestRule.onNodeWithTag("home_recent_empty").assertIsDisplayed()
        composeTestRule.onNodeWithText("No recently played hymns yet").assertIsDisplayed()
    }

    @Test
    fun populatedTodayProgram_displaysTitleTimeAndLocation() {
        val program = ProgramSummary(
            id = "prog_1",
            title = "Youth Worship Fellowship",
            timeLabel = "14:00 – 16:00",
            location = "Main Sanctuary",
            description = "Praise, Scripture reading, and choir practice.",
            isOfficial = true
        )
        composeTestRule.setContent {
            ZafmHymnsTheme {
                HomeScreen(
                    homeState = HomeUiState.Success(sampleData(program = program)),
                    listState = rememberLazyListState(),
                    floatingBarBottomSpace = true,
                    onRetry = {},
                    onOpenHymns = {},
                    onOpenAudioHymns = {},
                    onOpenBible = {},
                    onOpenPrograms = {},
                    onOpenFavorites = {},
                    onOpenProfileSettings = {},
                    onHymnClick = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_dashboard_list").performScrollToKey("today_program")
        composeTestRule.onNodeWithText("Youth Worship Fellowship").assertIsDisplayed()
        composeTestRule.onNodeWithText("14:00 – 16:00").assertIsDisplayed()
        composeTestRule.onNodeWithText("Main Sanctuary").assertIsDisplayed()
    }

    @Test
    fun bottomNavBar_switchesBetweenAllFiveTabs() {
        val selectedTabState = androidx.compose.runtime.mutableStateOf(com.example.ui.AppTab.HOME)
        val items = listOf(
            com.example.ui.navigation.FloatingNavItem(
                tab = com.example.ui.AppTab.HOME,
                labelRes = R.string.nav_home,
                selectedIcon = androidx.compose.material.icons.Icons.Filled.Home,
                unselectedIcon = androidx.compose.material.icons.Icons.Outlined.Home,
                testTag = "nav_home"
            ),
            com.example.ui.navigation.FloatingNavItem(
                tab = com.example.ui.AppTab.HYMNS,
                labelRes = R.string.nav_hymns,
                selectedIcon = androidx.compose.material.icons.Icons.Filled.MusicNote,
                unselectedIcon = androidx.compose.material.icons.Icons.Outlined.MusicNote,
                testTag = "nav_hymns"
            ),
            com.example.ui.navigation.FloatingNavItem(
                tab = com.example.ui.AppTab.BIBLE,
                labelRes = R.string.nav_bible,
                selectedIcon = androidx.compose.material.icons.Icons.Filled.MenuBook,
                unselectedIcon = androidx.compose.material.icons.Icons.Outlined.MenuBook,
                testTag = "nav_bible"
            ),
            com.example.ui.navigation.FloatingNavItem(
                tab = com.example.ui.AppTab.PROGRAMS,
                labelRes = R.string.nav_programs,
                selectedIcon = androidx.compose.material.icons.Icons.Filled.CalendarToday,
                unselectedIcon = androidx.compose.material.icons.Icons.Outlined.CalendarToday,
                testTag = "nav_programs"
            ),
            com.example.ui.navigation.FloatingNavItem(
                tab = com.example.ui.AppTab.FAVORITES,
                labelRes = R.string.nav_favorites,
                selectedIcon = androidx.compose.material.icons.Icons.Filled.Favorite,
                unselectedIcon = androidx.compose.material.icons.Icons.Outlined.FavoriteBorder,
                testTag = "nav_favorites"
            )
        )

        composeTestRule.setContent {
            ZafmHymnsTheme {
                com.example.ui.navigation.FloatingNeuNavBar(
                    items = items,
                    selectedTab = selectedTabState.value,
                    isBarVisible = true,
                    favoriteCount = 2,
                    shortcutsForTab = { emptyList() },
                    onSelectTab = { selectedTabState.value = it },
                    onReselectTab = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_hymns").performClick()
        assertEquals(com.example.ui.AppTab.HYMNS, selectedTabState.value)
        composeTestRule.onNodeWithTag("nav_bible").performClick()
        assertEquals(com.example.ui.AppTab.BIBLE, selectedTabState.value)
        composeTestRule.onNodeWithTag("nav_programs").performClick()
        assertEquals(com.example.ui.AppTab.PROGRAMS, selectedTabState.value)
        composeTestRule.onNodeWithTag("nav_favorites").performClick()
        assertEquals(com.example.ui.AppTab.FAVORITES, selectedTabState.value)
        composeTestRule.onNodeWithTag("nav_home").performClick()
        assertEquals(com.example.ui.AppTab.HOME, selectedTabState.value)
    }
}
