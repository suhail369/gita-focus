package gita.pause.domain

/** One verse as it was supplied. Nothing in the app may change a letter of it. */
data class Verse(
    val chapter: Int,
    val number: Int,
    val sanskrit: String,
    val meaningHi: String,
    val meaningEn: String,
) {
    /** Verse 2.47 is 94 of 700. */
    val placeInBook: Int get() = versesInChapter.take(chapter - 1).sum() + number

    fun meaning(language: VerseLanguage): String = when (language) {
        VerseLanguage.Hindi -> meaningHi
        VerseLanguage.English -> meaningEn
    }
}

private val versesInChapter = listOf(47, 72, 43, 42, 29, 47, 30, 28, 34, 42, 55, 20, 34, 27, 20, 24, 28, 78)

val VERSES_IN_BOOK: Int = versesInChapter.sum()
