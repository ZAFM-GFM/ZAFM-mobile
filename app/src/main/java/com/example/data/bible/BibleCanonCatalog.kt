package com.example.data.bible

enum class BibleTestament(val displayLabel: String, val shonaLabel: String) {
    OLD("Old Testament", "Testamente Yekare"),
    NEW("New Testament", "Testamente Itsva")
}

data class CanonBookSpec(
    val number: Int,
    val testament: BibleTestament,
    val englishName: String,
    val englishShort: String,
    val shonaName: String,
    val shonaShort: String,
    val chapterCount: Int
)

/**
 * Full 66-book Protestant biblical canon with exact chapter counts and
 * separate English and Shona book names.
 */
object BibleCanonCatalog {
    const val TRANSLATION_EN_KJV = "en_kjv"
    const val TRANSLATION_SN_BHAIBHERI = "sn_bhaibheri"

    val books: List<CanonBookSpec> = listOf(
        // Old Testament (39 books)
        CanonBookSpec(1, BibleTestament.OLD, "Genesis", "Gen", "Genesisi", "Gen", 50),
        CanonBookSpec(2, BibleTestament.OLD, "Exodus", "Exo", "Eksodho", "Eks", 40),
        CanonBookSpec(3, BibleTestament.OLD, "Leviticus", "Lev", "Revhitiko", "Rev", 27),
        CanonBookSpec(4, BibleTestament.OLD, "Numbers", "Num", "Numeri", "Num", 36),
        CanonBookSpec(5, BibleTestament.OLD, "Deuteronomy", "Deut", "Dheuteronomio", "Dheu", 34),
        CanonBookSpec(6, BibleTestament.OLD, "Joshua", "Josh", "Joshua", "Josh", 24),
        CanonBookSpec(7, BibleTestament.OLD, "Judges", "Judg", "Vatongi", "Vat", 21),
        CanonBookSpec(8, BibleTestament.OLD, "Ruth", "Ruth", "Rute", "Rut", 4),
        CanonBookSpec(9, BibleTestament.OLD, "1 Samuel", "1 Sam", "1 Samueri", "1 Sam", 31),
        CanonBookSpec(10, BibleTestament.OLD, "2 Samuel", "2 Sam", "2 Samueri", "2 Sam", 24),
        CanonBookSpec(11, BibleTestament.OLD, "1 Kings", "1 Kgs", "1 Madzimambo", "1 Mad", 22),
        CanonBookSpec(12, BibleTestament.OLD, "2 Kings", "2 Kgs", "2 Madzimambo", "2 Mad", 25),
        CanonBookSpec(13, BibleTestament.OLD, "1 Chronicles", "1 Chr", "1 Makoronike", "1 Mak", 29),
        CanonBookSpec(14, BibleTestament.OLD, "2 Chronicles", "2 Chr", "2 Makoronike", "2 Mak", 36),
        CanonBookSpec(15, BibleTestament.OLD, "Ezra", "Ezra", "Ezra", "Ezr", 10),
        CanonBookSpec(16, BibleTestament.OLD, "Nehemiah", "Neh", "Nehemia", "Neh", 13),
        CanonBookSpec(17, BibleTestament.OLD, "Esther", "Est", "Esiteri", "Esi", 10),
        CanonBookSpec(18, BibleTestament.OLD, "Job", "Job", "Jobo", "Job", 42),
        CanonBookSpec(19, BibleTestament.OLD, "Psalms", "Ps", "Mapisarema", "Map", 150),
        CanonBookSpec(20, BibleTestament.OLD, "Proverbs", "Prov", "Zvirevo", "Zvi", 31),
        CanonBookSpec(21, BibleTestament.OLD, "Ecclesiastes", "Eccl", "Muparidzi", "Mup", 12),
        CanonBookSpec(22, BibleTestament.OLD, "Song of Solomon", "Song", "Rwiyo rwaSoromoni", "Rwi", 8),
        CanonBookSpec(23, BibleTestament.OLD, "Isaiah", "Isa", "Isaya", "Isa", 66),
        CanonBookSpec(24, BibleTestament.OLD, "Jeremiah", "Jer", "Jeremia", "Jer", 52),
        CanonBookSpec(25, BibleTestament.OLD, "Lamentations", "Lam", "Mariro", "Mar", 5),
        CanonBookSpec(26, BibleTestament.OLD, "Ezekiel", "Ezek", "Ezekieri", "Eze", 48),
        CanonBookSpec(27, BibleTestament.OLD, "Daniel", "Dan", "Dhanieri", "Dha", 12),
        CanonBookSpec(28, BibleTestament.OLD, "Hosea", "Hos", "Hosea", "Hos", 14),
        CanonBookSpec(29, BibleTestament.OLD, "Joel", "Joel", "Joeri", "Joe", 3),
        CanonBookSpec(30, BibleTestament.OLD, "Amos", "Amos", "Amosi", "Amo", 9),
        CanonBookSpec(31, BibleTestament.OLD, "Obadiah", "Obad", "Obhadhia", "Obh", 1),
        CanonBookSpec(32, BibleTestament.OLD, "Jonah", "Jonah", "Jona", "Jon", 4),
        CanonBookSpec(33, BibleTestament.OLD, "Micah", "Mic", "Mika", "Mik", 7),
        CanonBookSpec(34, BibleTestament.OLD, "Nahum", "Nah", "Nahumi", "Nah", 3),
        CanonBookSpec(35, BibleTestament.OLD, "Habakkuk", "Hab", "Habhakuki", "Hab", 3),
        CanonBookSpec(36, BibleTestament.OLD, "Zephaniah", "Zeph", "Zefania", "Zef", 3),
        CanonBookSpec(37, BibleTestament.OLD, "Haggai", "Hag", "Hagai", "Hag", 2),
        CanonBookSpec(38, BibleTestament.OLD, "Zechariah", "Zech", "Zekaria", "Zek", 14),
        CanonBookSpec(39, BibleTestament.OLD, "Malachi", "Mal", "Maraki", "Mal", 4),
        // New Testament (27 books)
        CanonBookSpec(40, BibleTestament.NEW, "Matthew", "Matt", "Mateo", "Mat", 28),
        CanonBookSpec(41, BibleTestament.NEW, "Mark", "Mark", "Mako", "Mak", 16),
        CanonBookSpec(42, BibleTestament.NEW, "Luke", "Luke", "Ruka", "Ruk", 24),
        CanonBookSpec(43, BibleTestament.NEW, "John", "John", "Johane", "Joh", 21),
        CanonBookSpec(44, BibleTestament.NEW, "Acts", "Acts", "Mabasa", "Mab", 28),
        CanonBookSpec(45, BibleTestament.NEW, "Romans", "Rom", "VaRoma", "VaR", 16),
        CanonBookSpec(46, BibleTestament.NEW, "1 Corinthians", "1 Cor", "1 VaKorinde", "1 VaK", 16),
        CanonBookSpec(47, BibleTestament.NEW, "2 Corinthians", "2 Cor", "2 VaKorinde", "2 VaK", 13),
        CanonBookSpec(48, BibleTestament.NEW, "Galatians", "Gal", "VaGaratia", "VaG", 6),
        CanonBookSpec(49, BibleTestament.NEW, "Ephesians", "Eph", "VaEfeso", "VaE", 6),
        CanonBookSpec(50, BibleTestament.NEW, "Philippians", "Phil", "VaFiripi", "VaF", 4),
        CanonBookSpec(51, BibleTestament.NEW, "Colossians", "Col", "VaKorose", "VaK", 4),
        CanonBookSpec(52, BibleTestament.NEW, "1 Thessalonians", "1 Thess", "1 VaTesaronika", "1 VaT", 5),
        CanonBookSpec(53, BibleTestament.NEW, "2 Thessalonians", "2 Thess", "2 VaTesaronika", "2 VaT", 3),
        CanonBookSpec(54, BibleTestament.NEW, "1 Timothy", "1 Tim", "1 Timotio", "1 Tim", 6),
        CanonBookSpec(55, BibleTestament.NEW, "2 Timothy", "2 Tim", "2 Timotio", "2 Tim", 4),
        CanonBookSpec(56, BibleTestament.NEW, "Titus", "Titus", "Tito", "Tit", 3),
        CanonBookSpec(57, BibleTestament.NEW, "Philemon", "Phlm", "Firimoni", "Fir", 1),
        CanonBookSpec(58, BibleTestament.NEW, "Hebrews", "Heb", "VaHebheru", "VaH", 13),
        CanonBookSpec(59, BibleTestament.NEW, "James", "Jas", "Jakobho", "Jak", 5),
        CanonBookSpec(60, BibleTestament.NEW, "1 Peter", "1 Pet", "1 Petro", "1 Pet", 5),
        CanonBookSpec(61, BibleTestament.NEW, "2 Peter", "2 Pet", "2 Petro", "2 Pet", 3),
        CanonBookSpec(62, BibleTestament.NEW, "1 John", "1 Jn", "1 Johane", "1 Joh", 5),
        CanonBookSpec(63, BibleTestament.NEW, "2 John", "2 Jn", "2 Johane", "2 Joh", 1),
        CanonBookSpec(64, BibleTestament.NEW, "3 John", "3 Jn", "3 Johane", "3 Joh", 1),
        CanonBookSpec(65, BibleTestament.NEW, "Jude", "Jude", "Judha", "Jud", 1),
        CanonBookSpec(66, BibleTestament.NEW, "Revelation", "Rev", "Zvakazarurwa", "Zva", 22)
    )

    fun bookByNumber(bookNumber: Int): CanonBookSpec? =
        books.firstOrNull { it.number == bookNumber }

    fun verseId(translationCode: String, bookNumber: Int, chapterNumber: Int, verseNumber: Int): String =
        "$translationCode:$bookNumber:$chapterNumber:$verseNumber"
}
