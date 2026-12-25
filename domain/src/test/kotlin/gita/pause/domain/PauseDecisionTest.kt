package gita.pause.domain

import gita.pause.domain.PauseDecision.Hide
import gita.pause.domain.PauseDecision.LeaveAlone
import gita.pause.domain.PauseDecision.Show
import org.junit.Assert.assertEquals
import org.junit.Test

class PauseDecisionTest {

    @Test
    fun `chosen app without a pass`() = assertEquals(Show(A), decidePause(situation(inFront(A))))

    @Test
    fun `any other app`() = assertEquals(LeaveAlone, decidePause(situation(inFront(PAYMENT))))

    @Test
    fun `nothing in front`() = assertEquals(LeaveAlone, decidePause(situation(inFront(null))))

    @Test
    fun `pass still running`() =
        assertEquals(LeaveAlone, decidePause(situation(inFront(A), passes = passForA, nowMillis = 899_999)))

    @Test
    fun `pass just ended`() =
        assertEquals(Show(A), decidePause(situation(inFront(A), passes = passForA, nowMillis = 900_000)))

    @Test
    fun `a pass covers one app only`() =
        assertEquals(Show(B), decidePause(situation(inFront(B), passes = passForA)))

    @Test
    fun `protection off`() =
        assertEquals(LeaveAlone, decidePause(situation(inFront(A), protectionOn = false)))

    @Test
    fun `protection turned off during a pause`() =
        assertEquals(Hide, decidePause(situation(pauseOver(A), showingFor = A, protectionOn = false)))

    @Test
    fun `call active`() = assertEquals(LeaveAlone, decidePause(situation(inFront(A), callActive = true)))

    @Test
    fun `a call starts during a pause`() =
        assertEquals(Hide, decidePause(situation(pauseOver(A), showingFor = A, callActive = true)))

    @Test
    fun `the pause is where it should be`() =
        assertEquals(LeaveAlone, decidePause(situation(pauseOver(A), showingFor = A)))

    @Test
    fun `the chosen app covered the pause`() =
        assertEquals(Show(A), decidePause(situation(inFront(A), showingFor = A)))

    @Test
    fun `a payment app slipped in underneath`() =
        assertEquals(Hide, decidePause(situation(pauseOver(PAYMENT), showingFor = A)))

    @Test
    fun `our own app over a chosen app is no reason to pause`() =
        assertEquals(LeaveAlone, decidePause(situation(pauseOver(A))))

    private val passForA = Passes().grant(A, nowMillis = 0, lengthMillis = 900_000)

    private fun inFront(app: String?) = Front(app = app, screen = null, sinceMillis = 0, behind = app)

    private fun pauseOver(app: String) = Front(app = OURS, screen = null, sinceMillis = 0, behind = app)

    private fun situation(
        front: Front,
        showingFor: String? = null,
        passes: Passes = Passes(),
        protectionOn: Boolean = true,
        callActive: Boolean = false,
        nowMillis: Long = 1_000,
    ) = PauseSituation(
        front = front,
        showingFor = showingFor,
        ownApp = OURS,
        chosenApps = setOf(A, B),
        passes = passes,
        protectionOn = protectionOn,
        callActive = callActive,
        nowMillis = nowMillis,
    )

    private companion object {
        const val A = "chosen.a"
        const val B = "chosen.b"
        const val PAYMENT = "payment.app"
        const val OURS = "our.app"
    }
}
