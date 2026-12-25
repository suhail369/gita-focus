package gita.pause.speech

import gita.pause.domain.DownloadProgress
import gita.pause.domain.HeardSoFar
import gita.pause.domain.HeardText
import gita.pause.domain.ListenerReadiness
import gita.pause.domain.MicrophoneUnavailable
import gita.pause.domain.VerseLanguage
import gita.pause.domain.WordListener
import gita.pause.domain.WordListenerFailed
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListeningSessionTest {

    private var microphoneOpen = false

    /** Half a second of a quiet room, then a voice that goes on. */
    private val sound: Flow<ShortArray> = flow {
        microphoneOpen = true
        try {
            repeat(25) { emitFrame(loudness = 5) }
            while (true) emitFrame(loudness = 3_000)
        } finally {
            microphoneOpen = false
        }
    }

    @Test
    fun `the voice is measured while the words come in`() = runTest {
        val last = heardAfter(2_000, words(HeardText("one two", isFinal = false)))

        assertEquals("one two", last.text)
        assertEquals(1_500, last.voicedMillis)
        assertEquals(0, last.quietMillis)
        assertEquals(2_000, last.lastedMillis)
        assertTrue("${last.noiseDb} dB", last.noiseDb < -60)
    }

    @Test
    fun `finished stretches are kept, and the one in progress is replaced`() = runTest {
        val last = heardAfter(
            2_000,
            words(
                HeardText("one", isFinal = false),
                HeardText("one two", isFinal = true),
                HeardText("three", isFinal = false),
                HeardText("three four", isFinal = false),
            ),
        )

        assertEquals("one two three four", last.text)
    }

    @Test
    fun `without the language the voice decides alone`() = runTest {
        val listener = PretendWordListener(ListenerReadiness.NeedsDownload) { error("must not be asked") }

        val last = heardAfter(2_000, listener)

        assertNull(last.text)
        assertEquals(1_500, last.voicedMillis)
    }

    @Test
    fun `a phone that never says whether it knows the language leaves it to the voice`() = runTest {
        val listener = object : PretendWordListener(listenTo = { error("must not be asked") }) {
            override suspend fun readiness(language: VerseLanguage): ListenerReadiness = awaitCancellation()
        }

        val last = heardAfter(3_100, listener)

        assertNull(last.text)
        assertEquals(2_600, last.voicedMillis)
    }

    @Test
    fun `when Google's library fails, the voice goes on alone`() = runTest {
        val listener = PretendWordListener {
            flow {
                emit(HeardText("one", isFinal = false))
                delay(1_000)
                throw WordListenerFailed(code = 5)
            }
        }

        assertEquals("one", heardAfter(900, listener).text)
        val last = heardAfter(2_000, listener)
        assertNull(last.text)
        assertEquals(1_500, last.voicedMillis)
    }

    @Test
    fun `a listener that stops by itself is started again`() = runTest {
        var round = 0
        val listener = PretendWordListener {
            round++
            if (round < 3) flow { emit(HeardText("part $round", isFinal = true)) } else flow { awaitCancellation() }
        }

        assertEquals("part 1 part 2", heardAfter(2_000, listener).text)
        assertEquals(3, round)
    }

    @Test
    fun `a listener that stops without a word is not asked forever`() = runTest {
        var round = 0
        val listener = PretendWordListener { round++; emptyFlow() }

        assertNull(heardAfter(2_000, listener).text)
        assertEquals(1, round)
    }

    @Test
    fun `the sound from before the language was checked is not lost`() = runTest {
        var frames = 0
        val slow = object : PretendWordListener(listenTo = { sound -> flow { sound.collect { frames++ } } }) {
            override suspend fun readiness(language: VerseLanguage): ListenerReadiness {
                delay(400)
                return super.readiness(language)
            }
        }

        heardAfter(1_000, slow)

        assertEquals(50, frames)
    }

    @Test
    fun `leaving lets go of the microphone at once`() = runTest {
        val job = launch { ListeningSession(sound, words()).listen(VerseLanguage.English).collect { } }
        advanceTimeBy(500)
        runCurrent()
        assertTrue(microphoneOpen)

        job.cancel()
        runCurrent()
        assertFalse(microphoneOpen)
    }

    @Test
    fun `the screen gets ten updates a second, not fifty`() = runTest {
        val start = testScheduler.currentTime
        ListeningSession(sound, words()).listen(VerseLanguage.English).take(10).toList()

        assertEquals(1_000, testScheduler.currentTime - start)
    }

    @Test
    fun `a microphone that is not given ends the try`() {
        val refused = flow<ShortArray> { throw MicrophoneUnavailable() }

        assertThrows(MicrophoneUnavailable::class.java) {
            runTest { ListeningSession(refused, words()).listen(VerseLanguage.English).collect { } }
        }
    }

    private fun words(vararg heard: HeardText) = PretendWordListener {
        flow {
            heard.forEach { emit(it) }
            awaitCancellation()
        }
    }

    private suspend fun TestScope.heardAfter(millis: Long, listener: WordListener): HeardSoFar {
        var last: HeardSoFar? = null
        val job = launch { ListeningSession(sound, listener).listen(VerseLanguage.English).collect { last = it } }
        advanceTimeBy(millis)
        runCurrent()
        job.cancel()
        runCurrent()
        return checkNotNull(last)
    }

    private suspend fun kotlinx.coroutines.flow.FlowCollector<ShortArray>.emitFrame(loudness: Int) {
        delay(20)
        emit(ShortArray(320) { if (it % 2 == 0) loudness.toShort() else (-loudness).toShort() })
    }

    private open class PretendWordListener(
        private val readiness: ListenerReadiness = ListenerReadiness.Ready,
        private val listenTo: (Flow<ShortArray>) -> Flow<HeardText>,
    ) : WordListener {
        override suspend fun readiness(language: VerseLanguage) = readiness
        override fun download(language: VerseLanguage): Flow<DownloadProgress> = emptyFlow()
        override fun listen(language: VerseLanguage, sound: Flow<ShortArray>) = listenTo(sound)
    }
}
