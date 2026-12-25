package gita.pause.app

import gita.pause.domain.DownloadProgress
import gita.pause.domain.VerseLanguage
import gita.pause.domain.WordListener
import gita.pause.features.testscreen.LanguageOnPhone
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Knows for which languages this phone can recognise words, and lets it fetch one when the user asks for it. */
class LanguageDownloads(private val phone: WordListener, private val scope: CoroutineScope) {

    private val known = MutableStateFlow<Map<VerseLanguage, LanguageOnPhone>>(emptyMap())
    val languages: StateFlow<Map<VerseLanguage, LanguageOnPhone>> = known.asStateFlow()

    fun lookAgain() {
        VerseLanguage.entries.filter { known.value[it] !is LanguageOnPhone.Coming }.forEach { language ->
            scope.launch { set(language, LanguageOnPhone.Known(phone.readiness(language))) }
        }
    }

    fun start(language: VerseLanguage) {
        if (known.value[language] is LanguageOnPhone.Coming) return
        set(language, LanguageOnPhone.Coming(percent = null))
        scope.launch {
            phone.download(language).collect { progress ->
                when (progress) {
                    is DownloadProgress.Percent -> set(language, LanguageOnPhone.Coming(progress.value))
                    DownloadProgress.Done -> set(language, LanguageOnPhone.Known(phone.readiness(language)))
                    DownloadProgress.Failed -> set(language, LanguageOnPhone.Failed)
                }
            }
        }
    }

    private fun set(language: VerseLanguage, state: LanguageOnPhone) = known.update { it + (language to state) }
}
