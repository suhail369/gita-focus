package gita.pause.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import gita.pause.domain.WatcherMemory
import gita.pause.domain.WatcherRecord
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Keeps the watcher's record in a small file on the phone. */
class WatcherSettings(private val file: DataStore<Preferences>) : WatcherMemory {

    override val record: Flow<WatcherRecord> = file.data.map { saved ->
        WatcherRecord(
            protectionOn = saved[PROTECTION_ON] ?: false,
            chosenApp = saved[CHOSEN_APP],
            lastAliveAtMillis = saved[LAST_ALIVE_AT] ?: 0,
            timesStopped = saved[TIMES_STOPPED] ?: 0,
            openBlocked = saved[OPEN_BLOCKED] ?: false,
        )
    }

    override suspend fun setProtection(on: Boolean) = save { it[PROTECTION_ON] = on }

    override suspend fun setChosenApp(app: String) = save { it[CHOSEN_APP] = app }

    override suspend fun markAlive(atMillis: Long) = save { it[LAST_ALIVE_AT] = atMillis }

    override suspend fun markStopped() = save {
        it[TIMES_STOPPED] = (it[TIMES_STOPPED] ?: 0) + 1
        it.remove(LAST_ALIVE_AT)
    }

    override suspend fun setOpenBlocked(blocked: Boolean) = save { it[OPEN_BLOCKED] = blocked }

    private suspend fun save(change: (MutablePreferences) -> Unit) {
        file.edit { change(it) }
    }

    companion object {
        fun on(context: Context): WatcherSettings =
            on(CoroutineScope(Dispatchers.IO + SupervisorJob())) { context.preferencesDataStoreFile("watcher") }

        /** A damaged file would stop the app at every start, so an empty one takes its place. */
        internal fun on(scope: CoroutineScope, file: () -> File) = WatcherSettings(
            PreferenceDataStoreFactory.create(
                corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
                scope = scope,
                produceFile = file,
            ),
        )

        private val PROTECTION_ON = booleanPreferencesKey("protection_on")
        private val CHOSEN_APP = stringPreferencesKey("chosen_app")
        private val LAST_ALIVE_AT = longPreferencesKey("last_alive_at")
        private val TIMES_STOPPED = intPreferencesKey("times_stopped")
        private val OPEN_BLOCKED = booleanPreferencesKey("open_blocked")
    }
}
