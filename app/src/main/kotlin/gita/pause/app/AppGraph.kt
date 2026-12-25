package gita.pause.app

import android.Manifest.permission.RECORD_AUDIO
import android.content.Context
import android.content.pm.PackageManager
import android.os.SystemClock
import gita.pause.data.ReadingSettings
import gita.pause.data.WatcherSettings
import gita.pause.data.sampleVerse
import gita.pause.domain.PhoneClock
import gita.pause.domain.Reading
import gita.pause.domain.ReadingMemory
import gita.pause.domain.VerseLanguage
import gita.pause.domain.WatcherMemory
import gita.pause.speech.GoogleWordListener
import gita.pause.speech.ListeningSession
import gita.pause.speech.Microphone
import gita.pause.speech.ScreenReaderSpeech
import gita.pause.watcher.WatcherHost
import gita.pause.watcher.WatcherStarter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first

/** Builds each part of the app once and connects them. Only this file knows every module. */
class AppGraph(context: Context, host: WatcherHost) {

    /** For work that must be finished even when the screen that started it is gone. */
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val clock: PhoneClock = AndroidClock
    val memory: WatcherMemory = WatcherSettings.on(context)
    val readingMemory: ReadingMemory = ReadingSettings.on(context)
    val pauseControl = PauseActivityControl(clock, PhoneOtherSound(context), { newReading(context) }) {
        context.startActivity(PauseActivity.intent(context))
    }
    val watcher = WatcherStarter(context, host)

    private val wordListener = GoogleWordListener()
    val languageDownloads = LanguageDownloads(wordListener, scope)

    /** The only thing in the app that can open the microphone. Only a reading gets it. */
    private val listening =
        ListeningSession(ScreenReaderSpeech(context).thenSound(Microphone().frames), wordListener, Dispatchers.Default)
    private val readings = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private suspend fun newReading(context: Context): ReadingRun {
        val choices = readingMemory.choices.first()
        // Somebody who said no may have changed their mind in Android's settings.
        val microphoneAllowed = context.checkSelfPermission(RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        val start = Reading.start(
            sampleVerse,
            choices.language ?: languageOfThePhone(context),
            microphoneRefused = choices.microphoneRefused && !microphoneAllowed,
        )
        return ReadingRun(start, listening, clock, readings)
    }

    private fun languageOfThePhone(context: Context): VerseLanguage =
        if (context.resources.configuration.locales[0].language == "hi") VerseLanguage.Hindi else VerseLanguage.English

    private object AndroidClock : PhoneClock {
        override fun wallMillis(): Long = System.currentTimeMillis()
        override fun sinceStartMillis(): Long = SystemClock.elapsedRealtime()
    }
}
