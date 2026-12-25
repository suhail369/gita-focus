package gita.pause.app

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts

/** Android's own question about the microphone. It comes on the first tap on the microphone and never earlier. */
class MicrophoneQuestion(
    private val activity: ComponentActivity,
    private val pause: () -> AskedPause?,
    private val onAnswer: (Answer) -> Unit,
) {

    /** [PutAside] is going back without an answer. [NotAsked] is that too, or Android no longer shows the question. */
    enum class Answer { Allowed, Refused, PutAside, NotAsked }

    private val question = activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        val couldAskAgain = pause()?.openQuestion?.couldAskAgain == true
        pause()?.openQuestion = null
        onAnswer(answerOf(allowed, couldAskAgain, canAskAgain = mayExplain()))
    }

    val isAllowed: Boolean
        get() = activity.checkSelfPermission(MICROPHONE) == PackageManager.PERMISSION_GRANTED

    fun ask() {
        val pause = pause() ?: return
        // After a quick second tap Android would answer no at once, with the question still on the screen.
        if (pause.openQuestion != null) return
        pause.openQuestion = OpenQuestion(couldAskAgain = mayExplain())
        question.launch(MICROPHONE)
    }

    /** True between the first and the second refusal. After the second one Android answers no without asking. */
    private fun mayExplain() = activity.shouldShowRequestPermissionRationale(MICROPHONE)

    companion object {
        private const val MICROPHONE = Manifest.permission.RECORD_AUDIO

        /** Android only says "not allowed". A real no shows in what Android would do next: the first turns asking again on, the second off. */
        fun answerOf(allowed: Boolean, couldAskAgain: Boolean, canAskAgain: Boolean): Answer = when {
            allowed -> Answer.Allowed
            couldAskAgain != canAskAgain -> Answer.Refused
            canAskAgain -> Answer.PutAside
            else -> Answer.NotAsked
        }
    }
}
