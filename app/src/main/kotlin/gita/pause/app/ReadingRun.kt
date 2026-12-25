package gita.pause.app

import gita.pause.domain.Listening
import gita.pause.domain.MicrophoneUnavailable
import gita.pause.domain.PhoneClock
import gita.pause.domain.Reading
import gita.pause.domain.ReadingEffect
import gita.pause.domain.ReadingEvent
import gita.pause.domain.ReadingStep
import gita.pause.domain.VerseLanguage
import gita.pause.domain.after
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * One reading on one pause. It hands taps, sound and time to the rules in `domain` and does what they answer. The
 * scope has to run on the main thread, where the taps come from, so that nothing can happen at the same moment.
 */
class ReadingRun(
    start: Reading,
    private val listening: Listening,
    private val clock: PhoneClock,
    parent: CoroutineScope,
) {
    private val current = MutableStateFlow(start)
    val now: StateFlow<Reading> = current.asStateFlow()

    private val scope = CoroutineScope(parent.coroutineContext + SupervisorJob(parent.coroutineContext[Job]))
    val hasEnded: Boolean get() = !scope.isActive

    private var microphone: Job? = null
    private var counting: Job? = null

    fun act(event: ReadingEvent) {
        if (hasEnded) return
        val change = current.value.after(event)
        current.value = change.reading
        change.effects.forEach { effect ->
            when (effect) {
                is ReadingEffect.StartListening -> microphone = scope.launch { listen(effect.language) }
                ReadingEffect.StopListening -> microphone?.cancel()
            }
        }
    }

    /** The pause is on the screen. Silent time counts from here on, because nobody can read what is not there yet. */
    fun seen() {
        if (counting != null) return
        counting = scope.launch {
            now.map { it.step is ReadingStep.Silent }.distinctUntilChanged().collectLatest { if (it) count() }
        }
    }

    /** The watcher can end a pause from another thread, and this is safe there too. */
    fun end() = scope.cancel()

    private suspend fun listen(language: VerseLanguage) {
        try {
            listening.listen(language).collect { act(ReadingEvent.Heard(it)) }
        } catch (_: MicrophoneUnavailable) {
            act(ReadingEvent.MicrophoneMissing)
        }
    }

    private suspend fun count() {
        var last = clock.sinceStartMillis()
        while (true) {
            delay(TICK_MILLIS)
            val moment = clock.sinceStartMillis()
            act(ReadingEvent.TimeSeen(moment - last))
            last = moment
        }
    }

    private companion object {
        /** Often enough for the ring to move without jumps. */
        const val TICK_MILLIS = 100L
    }
}
