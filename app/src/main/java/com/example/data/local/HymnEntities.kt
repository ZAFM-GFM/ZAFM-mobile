package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.AudioDownloadStatus
import com.example.model.Hymn
import com.example.model.HymnSection
import com.example.model.SectionType
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "hymns")
data class HymnEntity(
    @PrimaryKey
    val id: Int,
    @ColumnInfo(name = "page_number")
    val pageNumber: Int,
    val title: String,
    val category: String,
    @ColumnInfo(name = "sections_json")
    val sectionsJson: String,
    @ColumnInfo(name = "searchable_text")
    val searchableText: String,
    @ColumnInfo(name = "audio_asset")
    val audioAsset: String? = null,
    @ColumnInfo(name = "audio_url")
    val audioUrl: String? = null,
    @ColumnInfo(name = "local_audio_path")
    val localAudioPath: String? = null,
    @ColumnInfo(name = "download_status")
    val downloadStatus: String = AudioDownloadStatus.NONE.name,
    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false,
    @ColumnInfo(name = "last_played_at")
    val lastPlayedAt: Long? = null,
    @ColumnInfo(name = "last_position_ms")
    val lastPositionMs: Int = 0
)

object HymnSectionJsonCodec {
    fun encode(sections: List<HymnSection>): String {
        val array = JSONArray()
        sections.forEach { section ->
            val obj = JSONObject().apply {
                put("type", if (section.type == SectionType.CHORUS) "chorus" else "verse")
                put("lines", JSONArray(section.lines))
            }
            array.put(obj)
        }
        return array.toString()
    }

    fun decode(json: String): List<HymnSection> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val type = if (obj.optString("type") == "chorus") {
                        SectionType.CHORUS
                    } else {
                        SectionType.VERSE
                    }
                    val linesArr = obj.optJSONArray("lines") ?: JSONArray()
                    val lines = buildList(linesArr.length()) {
                        for (l in 0 until linesArr.length()) {
                            add(linesArr.getString(l))
                        }
                    }
                    add(HymnSection(type = type, lines = lines))
                }
            }
        }.getOrDefault(emptyList())
    }
}

fun HymnEntity.toDomain(): Hymn {
    val resolvedStatus = when {
        !audioAsset.isNullOrBlank() -> AudioDownloadStatus.BUNDLED
        else -> AudioDownloadStatus.fromName(downloadStatus).let { status ->
            if (status == AudioDownloadStatus.NONE && !audioUrl.isNullOrBlank()) {
                AudioDownloadStatus.REMOTE_ONLY
            } else {
                status
            }
        }
    }
    return Hymn(
        id = id,
        pageNumber = pageNumber,
        title = title,
        category = category,
        sections = HymnSectionJsonCodec.decode(sectionsJson),
        audioAsset = audioAsset,
        audioUrl = audioUrl,
        localAudioPath = localAudioPath,
        downloadStatus = resolvedStatus,
        isFavorite = isFavorite,
        lastPlayedAt = lastPlayedAt,
        lastPositionMs = lastPositionMs
    )
}

fun Hymn.toEntity(
    isFavoriteOverride: Boolean = isFavorite,
    lastPlayedAtOverride: Long? = lastPlayedAt,
    lastPositionMsOverride: Int = lastPositionMs
): HymnEntity = HymnEntity(
    id = id,
    pageNumber = pageNumber,
    title = title,
    category = category,
    sectionsJson = HymnSectionJsonCodec.encode(sections),
    searchableText = searchableText,
    audioAsset = audioAsset,
    audioUrl = audioUrl,
    localAudioPath = localAudioPath,
    downloadStatus = downloadStatus.name,
    isFavorite = isFavoriteOverride,
    lastPlayedAt = lastPlayedAtOverride,
    lastPositionMs = lastPositionMsOverride
)
