package gita.pause.app

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts

/** Android's own question about the microphone. It comes on the first tap on the microphone and never earlier. */
class MicrophoneQuestion(private val activity: ComponentActivity, private val onAnswer: (Answer) -> Unit) {

    enum class Answer { Allowed, Refused, NotAskedAgain }

    /** The question covers the pause for a moment. That is not leaving the pause. */
    var isOpen = false
        private set

    private var couldAskAgain = false

    private val question = activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        isOpen = false
        onAnswer(
            when {
                allowed -> Answer.Allowed
                couldAskAgain || mayExplain() -> Answer.Refused
                else -> Answer.NotAskedAgain
            },
        )
    }

    val isAllowed: Boolean
        get() = activity.checkSelfPermission(MICROPHONE) == PackageManager.PERMISSION_GRANTED

    fun ask() {
        isOpen = true
        couldAskAgain = mayExplain()
        question.launch(MICROPHONE)
    }

    /** True between the first and the second refusal. After the second one Android answers no without asking. */
    private fun mayExplain() = activity.shouldShowRequestPermissionRationale(MICROPHONE)

    private companion object {
        const val MICROPHONE = Manifest.permission.RECORD_AUDIO
    }
}
