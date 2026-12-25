package com.example.home

import com.example.model.Hymn
import com.example.model.HymnBookContent
import java.util.Calendar

data class DailyVerse(
    val quote: String,
    val reference: String,
    val theme: String
)

data class ProgramSummary(
    val id: String,
    val title: String,
    val timeLabel: String,
    val location: String,
    val description: String,
    val isOfficial: Boolean = true
)

data class DevotionalPreview(
    val id: String,
    val title: String,
    val scriptureReference: String,
    val scriptureQuote: String,
    val reflectionBody: String,
    val isSampleContent: Boolean = true
)

data class WorshipNotice(
    val id: String,
    val title: String,
    val body: String,
    val timestampLabel: String,
    val isUnread: Boolean = false
)

data class HomeHymnSnapshot(
    val totalHymns: Int = 0,
    val offlineAudioCount: Int = 0,
    val favoriteCount: Int = 0,
    val recentHymns: List<Hymn> = emptyList()
)

data class HomeDashboardData(
    val greeting: String,
    val featuredTitle: String,
    val featuredSubtitle: String,
    val dailyVerse: DailyVerse,
    val todayProgram: ProgramSummary?,
    val devotional: DevotionalPreview?,
    val notices: List<WorshipNotice>,
    val hymnSnapshot: HomeHymnSnapshot
) {
    val unreadNoticeCount: Int
        get() = notices.count { it.isUnread }
}

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Error(val message: String) : HomeUiState
    data class Success(val data: HomeDashboardData) : HomeUiState
}

/**
 * Source interface for Home dashboard content so local defaults, Supabase sync,
 * and test fakes can be swapped cleanly without changing ViewModel or UI code.
 */
interface HomeContentSource {
    suspend fun loadDailyVerse(): DailyVerse
    suspend fun loadTodayProgram(): ProgramSummary?
    suspend fun loadDailyDevotional(): DevotionalPreview?
    suspend fun loadNotices(): List<WorshipNotice>
    fun greetingForCurrentTime(): String
}

/**
 * Honest offline-first content source using verified Scripture quotes from
 * [HymnBookContent] and zero invented church schedules or official announcements.
 */
class DefaultHomeContentSource(
    private val hourProvider: () -> Int = {
        Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    },
    private val dayOfYearProvider: () -> Int = {
        Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    }
) : HomeContentSource {

    private val dailyVerses: List<DailyVerse> = listOf(
        DailyVerse(
            quote = "For with God nothing shall be impossible.",
            reference = "Luke 1:37",
            theme = "Faith"
        ),
        DailyVerse(
            quote = "Let the word of Christ dwell in you richly in all wisdom, teaching and admonishing one another in psalms and hymns and spiritual songs.",
            reference = "Colossians 3:16",
            theme = "Worship"
        ),
        DailyVerse(
            quote = "Speaking to one another in psalms and hymns and spiritual songs, singing and making melody in your heart to the Lord.",
            reference = "Ephesians 5:19",
            theme = "Praise"
        ),
        DailyVerse(
            quote = "Is any among you afflicted? Let him pray. Is any merry? Let him sing psalms.",
            reference = "James 5:13",
            theme = "Joy"
        ),
        DailyVerse(
            quote = "And at midnight Paul and Silas prayed, and sang praises unto God.",
            reference = "Acts 16:25",
            theme = "Perseverance"
        )
    )

    override suspend fun loadDailyVerse(): DailyVerse {
        val index = dayOfYearProvider().mod(dailyVerses.size)
        return dailyVerses[index]
    }

    /**
     * Intentionally returns null until an official ZAFM church schedule
     * is connected via Supabase or entered by ministry administrators.
     */
    override suspend fun loadTodayProgram(): ProgramSummary? = null

    /**
     * Returns a clearly labeled Scripture reflection derived from existing
     * bundled worship notes rather than fabricating an official pastoral message.
     */
    override suspend fun loadDailyDevotional(): DevotionalPreview? {
        val notes = HymnBookContent.scriptureNotes
        if (notes.isEmpty()) return null
        val selected = notes[dayOfYearProvider().mod(notes.size)]
        val cleanedQuote = selected.quote.trim().removeSurrounding("\"")
        return DevotionalPreview(
            id = "reflection_${selected.reference.lowercase().replace(" ", "_")}",
            title = "A Heart Ready for Worship",
            scriptureReference = selected.reference,
            scriptureQuote = cleanedQuote,
            reflectionBody = "Pause for a quiet moment before singing today. Reflect on how worship strengthens faith, steadies the heart in difficult seasons, and unites believers in gratitude.",
            isSampleContent = true
        )
    }

    /**
     * Intentionally empty until official church announcements are connected.
     */
    override suspend fun loadNotices(): List<WorshipNotice> = emptyList()

    override fun greetingForCurrentTime(): String = when (hourProvider()) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        else -> "Good Evening"
    }
}
