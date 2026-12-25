package com.example.data

import android.content.Context
import com.example.model.Hymn
import com.example.model.HymnSection
import com.example.model.SectionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

class HymnRepository(private val context: Context) {

    @Volatile
    private var cachedHymns: List<Hymn>? = null

    suspend fun loadHymns(): List<Hymn> = withContext(Dispatchers.IO) {
        cachedHymns?.let { return@withContext it }

        val jsonText = context.assets.open("hymns.json").bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val array = JSONArray(jsonText)
        val hymns = buildList(array.length()) {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val sectionsArr = obj.getJSONArray("sections")
                val sections = buildList(sectionsArr.length()) {
                    for (s in 0 until sectionsArr.length()) {
                        val sObj = sectionsArr.getJSONObject(s)
                        val typeStr = sObj.getString("type")
                        val linesArr = sObj.getJSONArray("lines")
                        val lines = buildList(linesArr.length()) {
                            for (l in 0 until linesArr.length()) {
                                add(linesArr.getString(l))
                            }
                        }
                        add(
                            HymnSection(
                                type = if (typeStr == "chorus") SectionType.CHORUS else SectionType.VERSE,
                                lines = lines
                            )
                        )
                    }
                }
                val audioAsset = obj.optString("audioAsset").takeIf { it.isNotBlank() }
                val audioUrl = obj.optString("audioUrl").takeIf { it.isNotBlank() }
                add(
                    Hymn(
                        id = obj.getInt("id"),
                        pageNumber = obj.getInt("pageNumber"),
                        title = obj.getString("title"),
                        category = obj.getString("category"),
                        sections = sections,
                        audioAsset = audioAsset,
                        audioUrl = audioUrl
                    )
                )
            }
        }
        cachedHymns = hymns
        hymns
    }
}
