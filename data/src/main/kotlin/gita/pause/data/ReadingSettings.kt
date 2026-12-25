package gita.pause.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import gita.pause.domain.ReadingChoices
import gita.pause.domain.ReadingMemory
import gita.pause.domain.VerseLanguage
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Keeps how the user likes to read in a small file on the phone. */
class ReadingSettings(private val file: DataStore<Preferences>) : ReadingMemory {

    override val choices: Flow<ReadingChoices> = file.data.map { saved ->
        ReadingChoices(
            language = VerseLanguage.entries.find { it.name == saved[LANGUAGE] },
            microphoneRefused = saved[MICROPHONE_REFUSED] ?: false,
        )
    }

    override suspend fun setLanguage(language: VerseLanguage) {
        file.edit { it[LANGUAGE] = language.name }
    }

    override suspend fun setMicrophoneRefused(refused: Boolean) {
        file.edit { it[MICROPHONE_REFUSED] = refused }
    }

    companion object {
        fun on(context: Context): ReadingSettings =
            on(CoroutineScope(Dispatchers.IO + SupervisorJob())) { context.preferencesDataStoreFile("reading") }

        internal fun on(scope: CoroutineScope, file: () -> File) = ReadingSettings(settingsFile(scope, file))

        private val LANGUAGE = stringPreferencesKey("language")
        private val MICROPHONE_REFUSED = booleanPreferencesKey("microphone_refused")
    }
}
