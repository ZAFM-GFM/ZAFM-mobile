package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

enum class TranslationSource {
    BUNDLED,
    HELLOAO,
    BOLLS
}

data class BibleTranslation(
    val code: String,
    val shortLabel: String,
    val fullName: String,
    val attribution: String,
    val languageName: String = "",
    val languageCode: String = "",
    val isBundled: Boolean = false,
    val source: TranslationSource = TranslationSource.BUNDLED,
    val remoteId: String = code,
    val numberOfBooks: Int = 66,
    val isRtl: Boolean = false,
    val sizeBytes: Long = 0L,
    val chapterCounts: Map<Int, Int> = emptyMap()
) {
    companion object {
        val ENGLISH = BibleTranslation(
            code = "en",
            shortLabel = "EN · KJV",
            fullName = "King James Version (KJV)",
            attribution = "Public Domain · 66 books · 1,189 chapters · 31,102 verses",
            languageName = "English",
            languageCode = "eng",
            isBundled = true,
            source = TranslationSource.BUNDLED,
            remoteId = "en",
            numberOfBooks = 66
        )

        val SHONA = BibleTranslation(
            code = "sn",
            shortLabel = "SN · Bhaibheri",
            fullName = "Biblica® Bhaibheri Dzvene Rakasununguka MuChiShona Chanhasi™",
            attribution = "Copyright © 2005, 2018 by Biblica, Inc. · CC BY-SA 4.0 · Original work available free at www.biblica.com and open.bible.",
            languageName = "ChiShona",
            languageCode = "sna",
            isBundled = true,
            source = TranslationSource.BUNDLED,
            remoteId = "sn",
            numberOfBooks = 66
        )

        val BUNDLED: List<BibleTranslation> = listOf(ENGLISH, SHONA)
    }
}

data class CatalogFetchResult(
    val translations: List<BibleTranslation>,
    val isSuccess: Boolean,
    val errorMessage: String? = null
)

/**
 * Fetches live, keyless, open-license Bible translations from HelloAO (Free Use Bible API)
 * and Bolls.life, prioritizing Southern & East African languages (including Ndebele, Shona,
 * Zulu, Xhosa, Chichewa, Sesotho, Setswana, Swahili, and Afrikaans), and downloads full
 * translations locally to app-private storage as compact per-book TSV files for 100% offline reading.
 */
class BibleTranslationCatalog(private val context: Context) {

    private val downloadsRoot: File
        get() = File(context.filesDir, DOWNLOADS_DIR_NAME)

    private val indexFile: File
        get() = File(downloadsRoot, INDEX_FILE_NAME)

    suspend fun loadDownloadedTranslations(): List<BibleTranslation> = withContext(Dispatchers.IO) {
        if (!indexFile.exists()) return@withContext emptyList()
        runCatching {
            val arr = JSONArray(indexFile.readText(Charsets.UTF_8))
            val result = ArrayList<BibleTranslation>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val code = sanitizeCode(obj.optString("code")) ?: continue
                val dir = File(downloadsRoot, code)
                if (!dir.isDirectory || dir.listFiles()?.any { it.extension == "tsv" } != true) {
                    continue
                }
                val chMap = HashMap<Int, Int>()
                val chObj = obj.optJSONObject("chapterCounts")
                if (chObj != null) {
                    val keys = chObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val bNum = k.toIntOrNull() ?: continue
                        chMap[bNum] = chObj.optInt(k, 1).coerceAtLeast(1)
                    }
                }
                val src = runCatching {
                    TranslationSource.valueOf(obj.optString("source", TranslationSource.HELLOAO.name))
                }.getOrDefault(TranslationSource.HELLOAO)
                result.add(
                    BibleTranslation(
                        code = code,
                        shortLabel = obj.optString("shortLabel").ifBlank { code.uppercase(Locale.ROOT) },
                        fullName = obj.optString("fullName").ifBlank { code },
                        attribution = obj.optString("attribution").ifBlank { "Downloaded for offline reading." },
                        languageName = obj.optString("languageName"),
                        languageCode = obj.optString("languageCode"),
                        isBundled = false,
                        source = src,
                        remoteId = obj.optString("remoteId").ifBlank { code },
                        numberOfBooks = obj.optInt("numberOfBooks", 66).coerceAtLeast(1),
                        isRtl = obj.optBoolean("isRtl", false),
                        sizeBytes = obj.optLong("sizeBytes", directorySize(dir)),
                        chapterCounts = chMap
                    )
                )
            }
            result
        }.getOrDefault(emptyList())
    }

    suspend fun fetchRemoteCatalog(): CatalogFetchResult = withContext(Dispatchers.IO) {
        supervisorScope {
            val helloDeferred = async { runCatching { fetchHelloAoCatalog() }.getOrElse { emptyList() } }
            val bollsDeferred = async { runCatching { fetchBollsCatalog() }.getOrElse { emptyList() } }

            val helloItems = helloDeferred.await()
            val bollsItems = bollsDeferred.await()

            val merged = LinkedHashMap<String, BibleTranslation>()
            helloItems.forEach { merged[it.code.lowercase(Locale.ROOT)] = it }
            bollsItems.forEach { item ->
                val key = item.code.lowercase(Locale.ROOT)
                if (!merged.containsKey(key)) {
                    merged[key] = item
                }
            }

            if (merged.isEmpty()) {
                return@supervisorScope CatalogFetchResult(
                    translations = emptyList(),
                    isSuccess = false,
                    errorMessage = "Unable to reach translation servers. Check your internet connection and retry."
                )
            }

            val sorted = merged.values.sortedWith(
                compareBy<BibleTranslation> { priorityScore(it) }
                    .thenBy { it.languageName.ifBlank { "zzz" }.lowercase(Locale.ROOT) }
                    .thenBy { it.fullName.lowercase(Locale.ROOT) }
            )

            CatalogFetchResult(
                translations = sorted,
                isSuccess = true
            )
        }
    }

    private fun fetchHelloAoCatalog(): List<BibleTranslation> {
        val body = httpGetString(HELLOAO_CATALOG_URL, connectTimeoutMs = 12_000, readTimeoutMs = 20_000)
        val root = JSONObject(body)
        val arr = root.optJSONArray("translations") ?: return emptyList()
        val list = ArrayList<BibleTranslation>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val rawId = obj.optString("id").trim()
            val safeId = sanitizeCode(rawId) ?: continue
            val langCode = obj.optString("language").trim().lowercase(Locale.ROOT)
            val langName = obj.optString("languageEnglishName")
                .ifBlank { obj.optString("languageName") }
                .ifBlank { friendlyLanguageName(langCode) }
            val englishTitle = obj.optString("englishName").ifBlank { obj.optString("name") }.ifBlank { rawId }
            val shortName = obj.optString("shortName").ifBlank { safeId.take(6).uppercase(Locale.ROOT) }
            val licenseUrl = obj.optString("licenseUrl").ifBlank { "https://bible.helloao.org" }
            val numBooks = obj.optInt("numberOfBooks", 66).coerceAtLeast(1)
            val isRtl = obj.optString("textDirection").equals("rtl", ignoreCase = true)
            val labelPrefix = shortLangTag(langCode, safeId)
            val shortLabel = if (shortName.equals(labelPrefix, ignoreCase = true)) {
                shortName.uppercase(Locale.ROOT)
            } else {
                "$labelPrefix · $shortName"
            }
            list.add(
                BibleTranslation(
                    code = "ha_$safeId",
                    shortLabel = shortLabel.take(18),
                    fullName = englishTitle,
                    attribution = "$langName · Free Use Bible API (bible.helloao.org) · $numBooks books · $licenseUrl",
                    languageName = langName,
                    languageCode = langCode,
                    isBundled = false,
                    source = TranslationSource.HELLOAO,
                    remoteId = rawId,
                    numberOfBooks = numBooks,
                    isRtl = isRtl
                )
            )
        }
        return list
    }

    private fun fetchBollsCatalog(): List<BibleTranslation> {
        val body = httpGetString(BOLLS_CATALOG_URL, connectTimeoutMs = 12_000, readTimeoutMs = 20_000)
        val arr = JSONArray(body)
        val list = ArrayList<BibleTranslation>()
        for (i in 0 until arr.length()) {
            val langGroup = arr.optJSONObject(i) ?: continue
            val groupLang = langGroup.optString("language").trim()
            val translations = langGroup.optJSONArray("translations") ?: continue
            for (j in 0 until translations.length()) {
                val obj = translations.optJSONObject(j) ?: continue
                val rawShort = obj.optString("short_name").trim()
                val safeShort = sanitizeCode(rawShort) ?: continue
                val fullName = obj.optString("full_name").ifBlank { rawShort }
                val isRtl = obj.optString("dir").equals("rtl", ignoreCase = true)
                val inferredCode = inferLanguageCode(groupLang)
                val tag = shortLangTag(inferredCode, safeShort)
                val shortLabel = "$tag · $rawShort".take(18)
                list.add(
                    BibleTranslation(
                        code = "bl_$safeShort",
                        shortLabel = shortLabel,
                        fullName = fullName,
                        attribution = "$groupLang · Bolls.life open catalog · Offline copy saved on device.",
                        languageName = groupLang,
                        languageCode = inferredCode,
                        isBundled = false,
                        source = TranslationSource.BOLLS,
                        remoteId = rawShort,
                        numberOfBooks = 66,
                        isRtl = isRtl
                    )
                )
            }
        }
        return list
    }

    suspend fun downloadTranslation(
        item: BibleTranslation,
        onProgress: (Float, String) -> Unit
    ): Result<BibleTranslation> = withContext(Dispatchers.IO) {
        runCatching {
            val safeCode = sanitizeCode(item.code)
                ?: throw IllegalArgumentException("Invalid translation identifier")
            val targetDir = File(downloadsRoot, safeCode)
            val tempDir = File(downloadsRoot, "${safeCode}.tmp")
            if (tempDir.exists()) tempDir.deleteRecursively()
            if (!downloadsRoot.exists()) downloadsRoot.mkdirs()
            tempDir.mkdirs()

            try {
                val chapterCounts = when (item.source) {
                    TranslationSource.HELLOAO -> downloadHelloAoToDir(item, tempDir, onProgress)
                    TranslationSource.BOLLS -> downloadBollsToDir(item, tempDir, onProgress)
                    TranslationSource.BUNDLED -> throw IllegalArgumentException("Translation is already bundled.")
                }

                currentCoroutineContext().ensureActive()

                if (chapterCounts.isEmpty()) {
                    throw IllegalStateException("No scripture chapters were returned for ${item.fullName}.")
                }

                onProgress(0.96f, "Saving offline library…")
                if (targetDir.exists()) targetDir.deleteRecursively()
                if (!tempDir.renameTo(targetDir)) {
                    tempDir.copyRecursively(targetDir, overwrite = true)
                    tempDir.deleteRecursively()
                }

                val savedSize = directorySize(targetDir)
                val finalized = item.copy(
                    code = safeCode,
                    numberOfBooks = chapterCounts.size,
                    sizeBytes = savedSize,
                    chapterCounts = chapterCounts
                )
                upsertIndexEntry(finalized)
                onProgress(1f, "Ready offline")
                finalized
            } catch (t: Throwable) {
                if (tempDir.exists()) tempDir.deleteRecursively()
                throw t
            }
        }
    }

    private suspend fun downloadHelloAoToDir(
        item: BibleTranslation,
        destDir: File,
        onProgress: (Float, String) -> Unit
    ): Map<Int, Int> {
        val encodedId = URLEncoder.encode(item.remoteId, "UTF-8")
        onProgress(0.08f, "Contacting scripture server…")

        // Try single-request complete.json first for speed & minimal round trips
        val completeUrl = "https://bible.helloao.org/api/$encodedId/complete.json"
        val completeCounts = runCatching {
            val payload = httpGetString(completeUrl, connectTimeoutMs = 15_000, readTimeoutMs = 45_000)
            onProgress(0.55f, "Indexing books for offline search…")
            parseHelloAoComplete(payload, destDir)
        }.getOrNull()

        if (!completeCounts.isNullOrEmpty()) {
            return completeCounts
        }

        // Fallback: fetch books.json and pull chapter-by-chapter with live progress
        val booksUrl = "https://bible.helloao.org/api/$encodedId/books.json"
        val booksJson = JSONObject(httpGetString(booksUrl, connectTimeoutMs = 15_000, readTimeoutMs = 25_000))
        val booksArr = booksJson.optJSONArray("books")
            ?: throw IllegalStateException("Translation book list was empty.")

        val chapterCounts = HashMap<Int, Int>()
        val totalBooks = booksArr.length().coerceAtLeast(1)

        for (i in 0 until booksArr.length()) {
            currentCoroutineContext().ensureActive()
            val bookObj = booksArr.optJSONObject(i) ?: continue
            val usfm = bookObj.optString("id").uppercase(Locale.ROOT)
            val bookNum = USFM_BOOK_NUMBERS[usfm] ?: continue
            val numChapters = bookObj.optInt("numberOfChapters", 0).coerceAtLeast(0)
            if (numChapters <= 0) continue

            val sb = StringBuilder(8192)
            var savedChapters = 0
            for (ch in 1..numChapters) {
                currentCoroutineContext().ensureActive()
                val chUrl = "https://bible.helloao.org/api/$encodedId/${URLEncoder.encode(usfm, "UTF-8")}/$ch.json"
                val chPayload = runCatching {
                    httpGetString(chUrl, connectTimeoutMs = 12_000, readTimeoutMs = 20_000)
                }.getOrNull() ?: continue
                val verses = extractHelloAoChapterVerses(chPayload)
                if (verses.isNotEmpty()) {
                    savedChapters++
                    verses.forEach { (vsNum, text) ->
                        sb.append(ch).append('\t').append(vsNum).append('\t').append(text).append('\n')
                    }
                }
            }
            if (sb.isNotEmpty()) {
                val outFile = File(destDir, "${bookNum.toString().padStart(2, '0')}.tsv")
                outFile.writeText(sb.toString(), Charsets.UTF_8)
                chapterCounts[bookNum] = maxOf(savedChapters, numChapters)
            }
            val pct = 0.12f + (0.80f * (i + 1).toFloat() / totalBooks.toFloat())
            val bName = bookObj.optString("englishName").ifBlank { usfm }
            onProgress(pct.coerceIn(0.12f, 0.92f), "Downloaded $bName (${i + 1}/$totalBooks)")
        }
        return chapterCounts
    }

    private suspend fun parseHelloAoComplete(payload: String, destDir: File): Map<Int, Int> {
        val root = JSONObject(payload)
        val booksArr = root.optJSONArray("books") ?: return emptyMap()
        val chapterCounts = HashMap<Int, Int>()
        for (i in 0 until booksArr.length()) {
            currentCoroutineContext().ensureActive()
            val bookObj = booksArr.optJSONObject(i) ?: continue
            val usfm = bookObj.optString("id").uppercase(Locale.ROOT)
            val bookNum = USFM_BOOK_NUMBERS[usfm] ?: continue
            val chaptersArr = bookObj.optJSONArray("chapters") ?: continue
            val sb = StringBuilder(16384)
            var maxCh = 0
            for (c in 0 until chaptersArr.length()) {
                val chObj = chaptersArr.optJSONObject(c) ?: continue
                val chNum = chObj.optInt("number", 0)
                if (chNum <= 0) continue
                val verses = parseHelloAoContentArray(chObj.optJSONArray("content"))
                if (verses.isNotEmpty()) {
                    if (chNum > maxCh) maxCh = chNum
                    verses.forEach { (vsNum, text) ->
                        sb.append(chNum).append('\t').append(vsNum).append('\t').append(text).append('\n')
                    }
                }
            }
            if (sb.isNotEmpty()) {
                File(destDir, "${bookNum.toString().padStart(2, '0')}.tsv").writeText(sb.toString(), Charsets.UTF_8)
                chapterCounts[bookNum] = maxCh
            }
        }
        return chapterCounts
    }

    private fun extractHelloAoChapterVerses(chPayload: String): List<Pair<Int, String>> {
        val root = JSONObject(chPayload)
        val chObj = root.optJSONObject("chapter") ?: return emptyList()
        return parseHelloAoContentArray(chObj.optJSONArray("content"))
    }

    private fun parseHelloAoContentArray(contentArr: JSONArray?): List<Pair<Int, String>> {
        if (contentArr == null) return emptyList()
        val out = ArrayList<Pair<Int, String>>(contentArr.length())
        for (i in 0 until contentArr.length()) {
            val block = contentArr.optJSONObject(i) ?: continue
            if (block.optString("type") != "verse") continue
            val vsNum = block.optInt("number", 0)
            if (vsNum <= 0) continue
            val plain = block.optString("text").trim()
            val text = if (plain.isNotEmpty()) {
                cleanWhitespace(plain)
            } else {
                flattenVerseContent(block.optJSONArray("content"))
            }
            if (text.isNotEmpty()) {
                out.add(vsNum to text)
            }
        }
        return out
    }

    private fun flattenVerseContent(arr: JSONArray?): String {
        if (arr == null) return ""
        val sb = StringBuilder()
        for (i in 0 until arr.length()) {
            when (val elem = arr.opt(i)) {
                is String -> sb.append(elem).append(' ')
                is JSONObject -> {
                    val type = elem.optString("type")
                    if (type == "note" || elem.has("noteId")) continue
                    val t = elem.optString("text")
                    if (t.isNotEmpty()) sb.append(t).append(' ')
                }
            }
        }
        return cleanWhitespace(sb.toString())
    }

    private suspend fun downloadBollsToDir(
        item: BibleTranslation,
        destDir: File,
        onProgress: (Float, String) -> Unit
    ): Map<Int, Int> {
        val encodedId = URLEncoder.encode(item.remoteId, "UTF-8")
        val url = "https://bolls.life/static/translations/$encodedId.json"
        onProgress(0.15f, "Downloading ${item.remoteId}…")
        val payload = httpGetString(url, connectTimeoutMs = 15_000, readTimeoutMs = 45_000)
        onProgress(0.60f, "Organizing 66 books offline…")

        val arr = JSONArray(payload)
        val perBook = HashMap<Int, StringBuilder>()
        val maxChapters = HashMap<Int, Int>()

        for (i in 0 until arr.length()) {
            if (i % 1500 == 0) currentCoroutineContext().ensureActive()
            val obj = arr.optJSONObject(i) ?: continue
            val bookNum = obj.optInt("book", 0)
            if (bookNum !in 1..66) continue
            val ch = obj.optInt("chapter", 0)
            val vs = obj.optInt("verse", 0)
            if (ch <= 0 || vs <= 0) continue
            val rawText = obj.optString("text")
            val cleaned = cleanWhitespace(stripBasicHtml(rawText))
            if (cleaned.isEmpty()) continue
            perBook.getOrPut(bookNum) { StringBuilder(8192) }
                .append(ch).append('\t').append(vs).append('\t').append(cleaned).append('\n')
            val prevMax = maxChapters[bookNum] ?: 0
            if (ch > prevMax) maxChapters[bookNum] = ch
        }

        perBook.forEach { (bookNum, sb) ->
            File(destDir, "${bookNum.toString().padStart(2, '0')}.tsv").writeText(sb.toString(), Charsets.UTF_8)
        }
        onProgress(0.92f, "Finalizing books…")
        return maxChapters
    }

    suspend fun deleteDownloadedTranslation(code: String): Boolean = withContext(Dispatchers.IO) {
        val safeCode = sanitizeCode(code) ?: return@withContext false
        val dir = File(downloadsRoot, safeCode)
        val deleted = if (dir.exists()) dir.deleteRecursively() else true
        val remaining = loadDownloadedTranslations().filterNot { it.code == safeCode }
        writeIndex(remaining)
        deleted
    }

    fun getDownloadedBookFile(code: String, bookNumber: Int): File? {
        val safeCode = sanitizeCode(code) ?: return null
        val padded = bookNumber.toString().padStart(2, '0')
        val file = File(File(downloadsRoot, safeCode), "$padded.tsv")
        return file.takeIf { it.isFile }
    }

    private suspend fun upsertIndexEntry(item: BibleTranslation) {
        val existing = loadDownloadedTranslations().filterNot { it.code == item.code }.toMutableList()
        existing.add(item)
        writeIndex(existing)
    }

    private fun writeIndex(items: List<BibleTranslation>) {
        if (!downloadsRoot.exists()) downloadsRoot.mkdirs()
        val arr = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
                .put("code", item.code)
                .put("shortLabel", item.shortLabel)
                .put("fullName", item.fullName)
                .put("attribution", item.attribution)
                .put("languageName", item.languageName)
                .put("languageCode", item.languageCode)
                .put("source", item.source.name)
                .put("remoteId", item.remoteId)
                .put("numberOfBooks", item.numberOfBooks)
                .put("isRtl", item.isRtl)
                .put("sizeBytes", item.sizeBytes)
            val chObj = JSONObject()
            item.chapterCounts.forEach { (b, count) -> chObj.put(b.toString(), count) }
            obj.put("chapterCounts", chObj)
            arr.put(obj)
        }
        val tmp = File(downloadsRoot, "$INDEX_FILE_NAME.tmp")
        tmp.writeText(arr.toString(), Charsets.UTF_8)
        if (!tmp.renameTo(indexFile)) {
            indexFile.writeText(arr.toString(), Charsets.UTF_8)
            tmp.delete()
        }
    }

    private fun httpGetString(
        urlString: String,
        connectTimeoutMs: Int,
        readTimeoutMs: Int
    ): String {
        val url = URL(urlString)
        require(url.protocol.equals("https", ignoreCase = true)) { "Only HTTPS endpoints are allowed." }
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "ZAFM-Worship-Android/1.0")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code from ${url.host}")
            }
            return BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        private const val DOWNLOADS_DIR_NAME = "bible_downloads"
        private const val INDEX_FILE_NAME = "index.json"
        private const val HELLOAO_CATALOG_URL = "https://bible.helloao.org/api/available_translations.json"
        private const val BOLLS_CATALOG_URL = "https://bolls.life/static/bolls/app/views/languages.json"

        private val SAFE_CODE_REGEX = Regex("^[A-Za-z0-9_-]{1,32}$")
        private val HTML_TAG_REGEX = Regex("<[^>]+>")
        private val WHITESPACE_REGEX = Regex("[\\t\\r\\n ]+")

        val AFRICAN_LANG_CODES = setOf(
            "nde", "nbl", "nd", "nr",
            "sna", "sn",
            "zul", "zu",
            "xho", "xh",
            "nya", "ny",
            "sot", "st",
            "tsn", "tn",
            "tso", "ts",
            "ven", "ve",
            "ssw", "ss",
            "swh", "swa", "sw",
            "afr", "af",
            "bem", "lug", "kin", "run", "lin", "hau", "yor", "ibo", "amh", "orm", "tir", "mlg", "wol"
        )

        fun isAfricanTranslation(item: BibleTranslation): Boolean {
            val lc = item.languageCode.lowercase(Locale.ROOT)
            val ln = item.languageName.lowercase(Locale.ROOT)
            val fn = item.fullName.lowercase(Locale.ROOT)
            return lc in AFRICAN_LANG_CODES ||
                ln.contains("ndebele") || fn.contains("ndebele") ||
                ln.contains("shona") || fn.contains("shona") ||
                ln.contains("zulu") || fn.contains("zulu") ||
                ln.contains("xhosa") || fn.contains("xhosa") ||
                ln.contains("swahili") || ln.contains("chichewa") ||
                ln.contains("nyanja") || ln.contains("sotho") ||
                ln.contains("tswana") || ln.contains("afrikaans") ||
                ln.contains("tsonga") || ln.contains("venda") ||
                ln.contains("swati") || ln.contains("bemba") ||
                ln.contains("luganda") || ln.contains("yoruba") ||
                ln.contains("igbo") || ln.contains("hausa") ||
                ln.contains("amharic")
        }

        fun isNdebele(item: BibleTranslation): Boolean {
            val lc = item.languageCode.lowercase(Locale.ROOT)
            val ln = item.languageName.lowercase(Locale.ROOT)
            val fn = item.fullName.lowercase(Locale.ROOT)
            return lc in setOf("nde", "nbl", "nd", "nr") ||
                ln.contains("ndebele") || fn.contains("ndebele")
        }

        private fun priorityScore(item: BibleTranslation): Int {
            val lc = item.languageCode.lowercase(Locale.ROOT)
            val ln = item.languageName.lowercase(Locale.ROOT)
            val fn = item.fullName.lowercase(Locale.ROOT)
            return when {
                isNdebele(item) -> 0
                lc in setOf("sna", "sn") || ln.contains("shona") || fn.contains("shona") -> 1
                lc in setOf("zul", "zu") || ln.contains("zulu") -> 2
                lc in setOf("xho", "xh") || ln.contains("xhosa") -> 3
                lc in setOf("nya", "ny") || ln.contains("chichewa") || ln.contains("nyanja") -> 4
                lc in setOf("sot", "st", "tsn", "tn", "tso", "ts", "ven", "ve", "ssw", "ss") -> 5
                lc in setOf("swh", "swa", "sw") || ln.contains("swahili") -> 6
                lc in setOf("afr", "af") || ln.contains("afrikaans") -> 7
                isAfricanTranslation(item) -> 8
                lc in setOf("eng", "en") && item.remoteId.uppercase(Locale.ROOT) in setOf("BSB", "WEB", "ASV", "KJV", "YLT", "BBE", "NKJV", "NIV", "ESV", "NLT") -> 10
                lc in setOf("eng", "en") -> 12
                lc in setOf("por", "pt", "fra", "fr", "spa", "es") -> 15
                else -> 25
            }
        }

        private fun sanitizeCode(raw: String): String? {
            val trimmed = raw.trim().replace(' ', '_')
            return if (SAFE_CODE_REGEX.matches(trimmed)) trimmed else null
        }

        private fun shortLangTag(langCode: String, fallback: String): String {
            return when {
                langCode.length in 2..3 -> langCode.uppercase(Locale.ROOT)
                fallback.length >= 2 -> fallback.take(2).uppercase(Locale.ROOT)
                else -> "BI"
            }
        }

        private fun friendlyLanguageName(code: String): String = when (code.lowercase(Locale.ROOT)) {
            "nde", "nd" -> "isiNdebele (Zimbabwe)"
            "nbl", "nr" -> "isiNdebele (South Africa)"
            "sna", "sn" -> "ChiShona"
            "zul", "zu" -> "isiZulu"
            "xho", "xh" -> "isiXhosa"
            "swh", "swa", "sw" -> "Kiswahili"
            "nya", "ny" -> "Chichewa"
            "afr", "af" -> "Afrikaans"
            "eng", "en" -> "English"
            "por", "pt" -> "Português"
            "fra", "fr" -> "Français"
            "spa", "es" -> "Español"
            else -> code.uppercase(Locale.ROOT)
        }

        private fun inferLanguageCode(groupName: String): String {
            val l = groupName.lowercase(Locale.ROOT)
            return when {
                l.contains("ndebele") -> "nde"
                l.contains("shona") -> "sna"
                l.contains("zulu") -> "zul"
                l.contains("xhosa") -> "xho"
                l.contains("swahili") -> "swh"
                l.contains("chichewa") || l.contains("nyanja") -> "nya"
                l.contains("afrikaans") -> "afr"
                l.contains("english") -> "eng"
                l.contains("portug") -> "por"
                l.contains("french") || l.contains("fran") -> "fra"
                l.contains("spanish") || l.contains("espa") -> "spa"
                l.contains("german") || l.contains("deutsch") -> "deu"
                l.contains("arabic") -> "ara"
                l.contains("hindi") -> "hin"
                l.contains("chinese") -> "zho"
                else -> l.take(3).filter { it.isLetter() }
            }
        }

        private fun stripBasicHtml(raw: String): String {
            return raw
                .replace("<br/>", " ")
                .replace("<br>", " ")
                .replace(HTML_TAG_REGEX, "")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&nbsp;", " ")
        }

        private fun cleanWhitespace(raw: String): String =
            WHITESPACE_REGEX.replace(raw, " ").trim()

        private fun directorySize(dir: File): Long {
            if (!dir.exists()) return 0L
            return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }

        fun formatMegabytes(bytes: Long): String {
            if (bytes <= 0L) return ""
            val mb = bytes.toDouble() / (1024.0 * 1024.0)
            return String.format(Locale.US, "%.1f MB", mb.coerceAtLeast(0.1))
        }

        private val USFM_BOOK_NUMBERS: Map<String, Int> = mapOf(
            "GEN" to 1, "EXO" to 2, "LEV" to 3, "NUM" to 4, "DEU" to 5,
            "JOS" to 6, "JDG" to 7, "RUT" to 8, "1SA" to 9, "2SA" to 10,
            "1KI" to 11, "2KI" to 12, "1CH" to 13, "2CH" to 14, "EZR" to 15,
            "NEH" to 16, "EST" to 17, "JOB" to 18, "PSA" to 19, "PRO" to 20,
            "ECC" to 21, "SNG" to 22, "ISA" to 23, "JER" to 24, "LAM" to 25,
            "EZK" to 26, "DAN" to 27, "HOS" to 28, "JOL" to 29, "AMO" to 30,
            "OBA" to 31, "JON" to 32, "MIC" to 33, "NAM" to 34, "HAB" to 35,
            "ZEP" to 36, "HAG" to 37, "ZEC" to 38, "MAL" to 39,
            "MAT" to 40, "MRK" to 41, "LUK" to 42, "JHN" to 43, "ACT" to 44,
            "ROM" to 45, "1CO" to 46, "2CO" to 47, "GAL" to 48, "EPH" to 49,
            "PHP" to 50, "COL" to 51, "1TH" to 52, "2TH" to 53, "1TI" to 54,
            "2TI" to 55, "TIT" to 56, "PHM" to 57, "HEB" to 58, "JAS" to 59,
            "1PE" to 60, "2PE" to 61, "1JN" to 62, "2JN" to 63, "3JN" to 64,
            "JUD" to 65, "REV" to 66
        )
    }
}
