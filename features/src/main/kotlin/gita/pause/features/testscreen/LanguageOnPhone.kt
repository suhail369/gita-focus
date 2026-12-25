package gita.pause.features.testscreen

import gita.pause.domain.ListenerReadiness

/** Whether this phone can recognise the words of one language. */
sealed interface LanguageOnPhone {

    val canBeFetched: Boolean get() = this == Known(ListenerReadiness.NeedsDownload) || this == Failed

    data class Known(val readiness: ListenerReadiness) : LanguageOnPhone

    /** The value is empty while the phone does not say how large the download is. */
    data class Coming(val percent: Int?) : LanguageOnPhone

    data object Failed : LanguageOnPhone
}
