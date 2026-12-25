package gita.pause.domain

import kotlinx.coroutines.flow.Flow

/** Where the user's way of reading is kept. */
interface ReadingMemory {

    val choices: Flow<ReadingChoices>

    suspend fun setLanguage(language: VerseLanguage)

    suspend fun setMicrophoneRefused(refused: Boolean)
}
