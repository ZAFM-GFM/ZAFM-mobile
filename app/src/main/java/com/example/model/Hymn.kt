package com.example.model

enum class SectionType {
    VERSE,
    CHORUS
}

data class HymnSection(
    val type: SectionType,
    val lines: List<String>
)

enum class AudioDownloadStatus {
    NONE,
    BUNDLED,
    REMOTE_ONLY,
    DOWNLOADING,
    DOWNLOADED,
    ERROR;

    companion object {
        fun fromName(raw: String?): AudioDownloadStatus =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

data class Hymn(
    val id: Int,
    val pageNumber: Int,
    val title: String,
    val category: String,
    val sections: List<HymnSection>,
    val audioAsset: String? = null,
    val audioUrl: String? = null,
    val localAudioPath: String? = null,
    val downloadStatus: AudioDownloadStatus = when {
        !audioAsset.isNullOrBlank() -> AudioDownloadStatus.BUNDLED
        !audioUrl.isNullOrBlank() -> AudioDownloadStatus.REMOTE_ONLY
        else -> AudioDownloadStatus.NONE
    },
    val isFavorite: Boolean = false,
    val lastPlayedAt: Long? = null,
    val lastPositionMs: Int = 0
) {
    val hasAudio: Boolean
        get() = !audioAsset.isNullOrBlank() || !audioUrl.isNullOrBlank() || !localAudioPath.isNullOrBlank()

    val isBundledAudio: Boolean
        get() = !audioAsset.isNullOrBlank()

    val isDownloadedOffline: Boolean
        get() = downloadStatus == AudioDownloadStatus.DOWNLOADED && !localAudioPath.isNullOrBlank()

    val isOfflineAudio: Boolean
        get() = isBundledAudio || isDownloadedOffline

    val canDownloadAudio: Boolean
        get() = !isBundledAudio && !audioUrl.isNullOrBlank()

    val firstLine: String
        get() = sections.firstOrNull()?.lines?.firstOrNull().orEmpty()

    /**
     * Returns the first lyric line that differs meaningfully from the hymn title,
     * avoiding redundant "Ishe Taungana / Ishe Taungana" cards in lists.
     */
    val previewLine: String
        get() {
            val normalizedTitle = title.trim().lowercase().replace(Regex("[^a-z0-9 ]"), "")
            val allLines = sections.flatMap { it.lines }
            val distinct = allLines.firstOrNull { line ->
                val norm = line.trim().lowercase().replace(Regex("[^a-z0-9 ]"), "")
                norm.isNotEmpty() && norm != normalizedTitle
            }
            return (distinct ?: firstLine).trim()
        }

    val verseCountLabel: String
        get() {
            val verses = sections.count { it.type == SectionType.VERSE }
            val hasChorus = sections.any { it.type == SectionType.CHORUS }
            return when {
                verses > 0 && hasChorus -> "$verses verses · Chorus"
                verses == 1 -> "1 verse"
                verses > 1 -> "$verses verses"
                hasChorus -> "Chorus"
                else -> "Page $pageNumber"
            }
        }

    val searchableText: String by lazy {
        buildString {
            append(pageNumber)
            append(' ')
            append(title)
            append(' ')
            append(category)
            sections.forEach { section ->
                section.lines.forEach { line ->
                    append(' ')
                    append(line)
                }
            }
        }.lowercase()
    }

    fun toShareText(): String = buildString {
        appendLine("$title (Page $pageNumber)")
        appendLine("ZAFM Global Faith Ministries — Faith Moves Mountains")
        appendLine()
        sections.forEachIndexed { idx, section ->
            if (section.type == SectionType.CHORUS) {
                appendLine("[Chorus]")
            }
            section.lines.forEach { appendLine(it) }
            if (idx < sections.lastIndex) appendLine()
        }
    }
}

enum class SortMode {
    NUMERICAL,
    ALPHABETICAL
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class ScriptureNote(
    val quote: String,
    val reference: String
)

object HymnBookContent {
    val categories: List<String> = listOf(
        "All",
        "Audio",
        "Praise",
        "Worship",
        "Thanksgiving",
        "Prayer",
        "Revival"
    )

    val lordsPrayerLines: List<List<String>> = listOf(
        listOf("Baba Wedu Vari Kudenga"),
        listOf("Zita Renyu Ngarikudzwe Novutsvene"),
        listOf("Vushe Hwenyu Ngahuvuye"),
        listOf(
            "Kuda Kwenyu Ngakuitwe Panyika",
            "Sezvakunoitwa Kudenga"
        ),
        listOf(
            "Mutipei Nhasi Zvokudya Zvedu",
            "Zvinotiringana"
        ),
        listOf(
            "Mutikanganwirei Mhosva Dzedu",
            "Sezvatinokanganwirawo",
            "Vane Mhosva Nesu"
        ),
        listOf(
            "Regai Kutiisa Pakuidzwa",
            "Asi Mutirwirei Pane Vakaipa"
        ),
        listOf(
            "(Nokuti Vushe Ndobgenyu,",
            "Nesimba, Nokubginya, Nokusingaperi)"
        ),
        listOf("AMEN!!!  (Matthew 6:9–13)")
    )

    val scriptureNotes: List<ScriptureNote> = listOf(
        ScriptureNote(
            quote = "\"Let the Word of Christ dwell in you richly in all wisdom, teaching and admonishing one another in psalms and hymns and spiritual songs, singing with grace in your hearts to the Lord.\"",
            reference = "Colossians 3:16"
        ),
        ScriptureNote(
            quote = "\"...speaking to one another in psalms and hymns and spiritual songs, singing and making melody in your heart...\"",
            reference = "Ephesians 5:19"
        ),
        ScriptureNote(
            quote = "\"...Is anyone cheerful? Let him sing psalms.\"",
            reference = "James 5:13"
        ),
        ScriptureNote(
            quote = "\"...and they had two hundred and women singers...\"",
            reference = "Ezra 2:65"
        ),
        ScriptureNote(
            quote = "\"So I brought the leaders of Judah up on the wall, and appointed two large thanksgiving choirs... So two thanksgiving choirs stood in the house of God... The singers sang loudly with Jezrahiah the director.\"",
            reference = "Nehemiah 12:31, 40, 42"
        ),
        ScriptureNote(
            quote = "\"Behold, My servants shall sing for joy of heart...\"",
            reference = "Isaiah 65:14"
        ),
        ScriptureNote(
            quote = "\"But at midnight Paul and Silas were praying and singing hymns to God...\"",
            reference = "Acts 16:25"
        ),
        ScriptureNote(
            quote = "\"David was clothed with a robe of fine linen, as were... the singers, and Chenaniah the music master with the singers.\"",
            reference = "1 Chronicles 15:27"
        ),
        ScriptureNote(
            quote = "\"I will declare Your name to My brethren; in the midst of the assembly I will sing praise to You.\"",
            reference = "Hebrews 2:12"
        ),
        ScriptureNote(
            quote = "\"...the song of the Lord also began... So all the assembly worshiped, the singers sang...\"",
            reference = "2 Chronicles 29:27–28"
        ),
        ScriptureNote(
            quote = "\"And when they had sung a hymn, they went out to the Mount of Olives.\"",
            reference = "Matthew 26:30"
        ),
        ScriptureNote(
            quote = "\"They sang as it were a new song before the throne, before the four living creatures, and the elders, and no one could learn that song except the hundred and forty-four thousand who were redeemed from the earth.\"",
            reference = "Revelation 14:3"
        )
    )

    val ministryParagraphs: List<String> = listOf(
        "HALLELUYAH to the Almighty God! His love is great, rich and pure, measureless and strong, greater than tongue and pen could ever tell. It cuts across nations and languages, Heaven and earth, hills and valleys, the sea and the land, to whom all nations and creeds give praise.",
        "This digital hymn book brings together beloved Shona hymns, The Lord's Prayer, and Scripture notes on worship and praise for ZAFM Global Faith Ministries congregations everywhere.",
        "May the Lord richly bless you as we lift our voices together in faith, unity, and joyful praise. Faith Moves Mountains!"
    )
}
