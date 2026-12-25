package gita.pause.features.pause

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.DarkMode
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.Locales
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.then
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import gita.pause.designsystem.GitaTheme
import gita.pause.domain.VerseLanguage
import java.io.File
import org.junit.Rule
import org.junit.Test

/** Takes a picture of every state, to lay next to the Figma frames. Gradle puts them in `features/build/outputs`. */
class PausePictures {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun light() = takePictures("light", VerseLanguage.English)

    @Test
    fun dark() = takePictures("dark", VerseLanguage.English, DeviceConfigurationOverride.DarkMode(true))

    @Test
    fun hindi() = takePictures("hindi", VerseLanguage.Hindi, DeviceConfigurationOverride.Locales(LocaleList("hi")))

    @Test
    fun hindiLargestText() = takePictures(
        "hindi-200",
        VerseLanguage.Hindi,
        DeviceConfigurationOverride.Locales(LocaleList("hi")) then DeviceConfigurationOverride.FontScale(2f),
    )

    @Test
    fun onItsSide() = takePictures("side", VerseLanguage.English, size = DpSize(780.dp, 360.dp))

    @Test
    fun halfOfASplitScreenWithTheLargestText() =
        takePictures("low-200", VerseLanguage.English, DeviceConfigurationOverride.FontScale(2f), DpSize(360.dp, 400.dp))

    /** The frames in Figma are 412 wide, and 851 high without the bars of the phone. */
    private fun takePictures(
        name: String,
        language: VerseLanguage,
        look: DeviceConfigurationOverride? = null,
        size: DpSize = DpSize(412.dp, 851.dp),
    ) {
        val states = SampleReadings(language).all
        var shown by mutableStateOf(states.first())
        val sized = DeviceConfigurationOverride.ForcedSize(size)
        compose.setContent {
            DeviceConfigurationOverride(if (look == null) sized else sized then look) {
                WithoutBars {
                    GitaTheme { key(shown.first) { PauseScreen(shown.second, "YouTube", passMinutes = 15, onEvent = {}) } }
                }
            }
        }
        val folder = File(checkNotNull(InstrumentationRegistry.getArguments().getString("additionalTestOutputDir")))
        states.forEach { state ->
            shown = state
            compose.waitForIdle()
            File(folder, "$name-${state.first}.png").outputStream().use {
                compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }
}
