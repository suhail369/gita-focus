package gita.pause.domain

import kotlinx.coroutines.flow.Flow

/** Where the watcher's record is kept. Every change is saved at once, because Android can stop the app at any time. */
interface WatcherMemory {

    val record: Flow<WatcherRecord>

    suspend fun setProtection(on: Boolean)

    suspend fun setChosenApp(app: String)

    suspend fun markAlive(atMillis: Long)

    /** Counts one stop, and forgets the last sign of life so that the same stop is not counted again. */
    suspend fun markStopped()

    /** Counts one time that the phone refused to open the pause. */
    suspend fun markOpenBlocked()
}
