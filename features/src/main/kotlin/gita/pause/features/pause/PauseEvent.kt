package gita.pause.features.pause

import gita.pause.domain.VerseLanguage

/** Everything the user can do on the pause. */
sealed interface PauseEvent {
    data object TapMicrophone : PauseEvent
    data object ReadSilently : PauseEvent
    data class ChooseLanguage(val language: VerseLanguage) : PauseEvent
    data object Open : PauseEvent
    data object Close : PauseEvent
}
