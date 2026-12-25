package gita.pause.app

import gita.pause.app.MicrophoneQuestion.Answer
import org.junit.Assert.assertEquals
import org.junit.Test

class MicrophoneQuestionTest {

    @Test
    fun `a yes is a yes`() = assertEquals(Answer.Allowed, answer(allowed = true, before = false, after = false))

    @Test
    fun `the first and the second no each change whether Android would ask again`() {
        assertEquals(Answer.Refused, answer(before = false, after = true))
        assertEquals(Answer.Refused, answer(before = true, after = false))
    }

    @Test
    fun `going back from the second question is not a no`() =
        assertEquals(Answer.PutAside, answer(before = true, after = true))

    @Test
    fun `without a change Android did not ask, or someone went back from the first question`() =
        assertEquals(Answer.NotAsked, answer(before = false, after = false))

    private fun answer(allowed: Boolean = false, before: Boolean, after: Boolean) =
        MicrophoneQuestion.answerOf(allowed, couldAskAgain = before, canAskAgain = after)
}
