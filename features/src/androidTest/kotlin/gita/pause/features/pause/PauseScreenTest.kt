package gita.pause.features.pause

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.then
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import gita.pause.designsystem.GitaTheme
import gita.pause.domain.Reading
import gita.pause.domain.VerseLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PauseScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private val english = SampleReadings(VerseLanguage.English)
    private val events = mutableListOf<PauseEvent>()
    private var reading by mutableStateOf(english.ready)

    @Test
    fun closeAlwaysWorksAndOpenOnlyAfterTheVerse() {
        show()
        english.all.forEach { (name, state) ->
            reading = state
            compose.onNodeWithText("Close").assertIsEnabled()
            if (name == "8-open") compose.onNodeWithText("Open").assertIsEnabled()
            else compose.onNodeWithText("Open").assertIsNotEnabled()
        }
    }

    @Test
    fun everyStateSaysWhatIsHappening() {
        show()
        val texts = mapOf(
            "1-ready" to listOf("Read this aloud", "Tap, then read the English words", "I can’t speak now"),
            "2-listening" to listOf("Read this aloud", "Listening", "I can’t speak now"),
            "3-words-lit" to listOf("Read this aloud", "Hearing you. Keep going", "I can’t speak now"),
            "4-nothing-heard" to
                listOf("I heard nothing. Hold the phone closer, then tap again", "I can’t speak now"),
            "5-too-noisy" to
                listOf("It is loud here. Move closer and tap again, or read silently", "Read silently"),
            "6-silent" to listOf("Read this silently", "Seconds until you can open", "Read aloud instead", "12"),
            "7-no-microphone" to listOf("Read this silently", "Turn the microphone on"),
            "8-open" to listOf("Verse read", "Open YouTube for 15 minutes, or leave it closed"),
        )
        english.all.forEach { (name, state) ->
            reading = state
            texts.getValue(name).forEach { compose.onNodeWithText(it).assertIsDisplayed() }
            compose.onNodeWithText("Verse 2.47, number 94 of 700").assertIsDisplayed()
        }
    }

    @Test
    fun tapsReachTheApp() {
        show()
        compose.onNodeWithContentDescription("Start listening").performClick()
        compose.onNodeWithText("I can’t speak now").performClick()
        compose.onNodeWithText("English").assertIsSelected()
        compose.onNodeWithText("हिंदी").performClick()
        compose.onNodeWithText("Open").performClick()
        compose.onNodeWithText("Close").performClick()
        reading = english.listening
        compose.onNodeWithContentDescription("Stop listening").assertHasClickAction()

        val expected = listOf(
            PauseEvent.TapMicrophone,
            PauseEvent.ReadSilently,
            PauseEvent.ChooseLanguage(VerseLanguage.Hindi),
            PauseEvent.Close,
        )
        assertEquals(expected, events)
    }

    @Test
    fun everythingThatCanBeTappedIsLargeEnough() {
        show()
        english.all.forEach { (name, state) ->
            reading = state
            compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().forEach { node ->
                val touch = with(compose.density) { node.touchBoundsInRoot.run { DpSize(width.toDp(), height.toDp()) } }
                assertTrue("$name: ${node.config} is $touch", touch.width >= 47.9.dp && touch.height >= 47.9.dp)
            }
        }
    }

    @Test
    fun theLongestVerseAtTheLargestTextLeavesTheControlsInReach() {
        val long = SampleReadings(VerseLanguage.English, SampleReadings.longSample)
        show(DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 720.dp)) then DeviceConfigurationOverride.FontScale(2f))
        long.all.forEach { (_, state) ->
            reading = state
            compose.onNodeWithText("Close").assertIsDisplayed()
            compose.onNodeWithText("Open").assertIsDisplayed()
        }
        reading = long.ready
        compose.onNodeWithContentDescription("Start listening").assertIsDisplayed()
        compose.onNodeWithText("I can’t speak now").assertIsDisplayed()
    }

    /** Half of a small screen, and a small phone on its side. */
    @Test
    fun aLowWindowWithTheLargestTextKeepsVerseAndMicrophone() {
        var size by mutableStateOf(DpSize(360.dp, 400.dp))
        show({ DeviceConfigurationOverride.ForcedSize(size) then DeviceConfigurationOverride.FontScale(2f) })
        listOf(DpSize(360.dp, 400.dp), DpSize(640.dp, 320.dp)).forEach {
            size = it
            val verse = compose.onAllNodes(hasScrollAction()).onFirst().getBoundsInRoot()
            val microphone = compose.onNodeWithContentDescription("Start listening").getBoundsInRoot()
            assertTrue("$it: verse is ${verse.height}", verse.height >= 100.dp)
            assertTrue("$it: microphone is ${microphone.height}", microphone.height >= 48.dp)
            compose.onNodeWithText("Close").assertIsDisplayed()
            compose.onNodeWithText("Open").assertIsDisplayed()
        }
    }

    @Test
    fun talkBackCallsEveryButtonAButton() {
        show()
        listOf("Close", "Open", "I can’t speak now").forEach { compose.onNodeWithText(it).assert(isButton) }
        compose.onNodeWithContentDescription("Start listening").assert(isButton)
    }

    @Test
    fun onItsSideThePhoneStillShowsEverything() {
        show(DeviceConfigurationOverride.ForcedSize(DpSize(780.dp, 360.dp)))
        english.all.forEach { (_, state) ->
            reading = state
            compose.onNodeWithText("Close").assertIsDisplayed()
            compose.onNodeWithText("Open").assertIsDisplayed()
        }
        reading = english.ready
        compose.onNodeWithContentDescription("Start listening").assertIsDisplayed()
        compose.onNodeWithText("I can’t speak now").assertIsDisplayed()
    }

    @Test
    fun talkBackGetsTheRightVoiceForEachLanguage() {
        show()
        assertEquals("sa", languageOf("कर्मण्येवाधिकारस्ते"))
        assertEquals("en", languageOf("This is sample"))
        assertEquals("hi", languageOf("हिंदी"))
    }

    private fun languageOf(text: String): String? {
        val node = compose.onNode(hasText(text, substring = true)).fetchSemanticsNode()
        val tagged = node.config[SemanticsProperties.Text].single()
        return tagged.spanStyles.firstNotNullOfOrNull { it.item.localeList?.firstOrNull()?.language }
    }

    private val isButton = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)

    private fun show(look: DeviceConfigurationOverride = DeviceConfigurationOverride.ForcedSize(DpSize(384.dp, 800.dp))) =
        show { look }

    private fun show(look: () -> DeviceConfigurationOverride) {
        compose.setContent {
            DeviceConfigurationOverride(look()) {
                WithoutBars {
                    GitaTheme { PauseScreen(reading, appName = "YouTube", passMinutes = 15, onEvent = { events += it }) }
                }
            }
        }
    }
}
