package gita.pause.features.pause

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextAlign
import gita.pause.designsystem.AppPill
import gita.pause.designsystem.ChoiceSwitch
import gita.pause.designsystem.GitaTheme
import gita.pause.designsystem.Space
import gita.pause.designsystem.TextStyles
import gita.pause.designsystem.VerseCard
import gita.pause.domain.Reading
import gita.pause.domain.ReadingStep
import gita.pause.domain.VERSES_IN_BOOK
import gita.pause.domain.VerseLanguage
import gita.pause.features.R

/** Everything above the controls. It scrolls when it is longer than the screen, and the card fills what is left. */
@Composable
internal fun VersePart(
    reading: Reading,
    appName: String,
    stacked: Boolean,
    onEvent: (PauseEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier) {
        val room = maxHeight
        Column(Modifier.verticalScroll(rememberScrollState()).heightIn(min = room).height(IntrinsicSize.Min)) {
            TopRow(reading.language, appName, stacked, onEvent)
            Heading(reading)
            VerseCard(
                sanskrit = inLanguage(reading.verse.sanskrit, SANSKRIT),
                meaning = inLanguage(reading.verse.meaning(reading.language), reading.language.tag),
                lit = rememberLit(reading),
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = Space.s16),
            )
        }
    }
}

@Composable
private fun TopRow(language: VerseLanguage, appName: String, stacked: Boolean, onEvent: (PauseEvent) -> Unit) {
    val space = Modifier.fillMaxWidth().padding(start = Space.s16, top = Space.s4, end = Space.s16, bottom = Space.s8)
    val pill = @Composable { modifier: Modifier ->
        AppPill(appName, stringResource(R.string.pause_app_opened, appName), modifier)
    }
    val switch = @Composable {
        ChoiceSwitch(
            label = stringResource(R.string.pause_verse_language),
            options = VerseLanguage.entries.map { inLanguage(it.ownName, it.tag) },
            chosen = language.ordinal,
            onChoose = { onEvent(PauseEvent.ChooseLanguage(VerseLanguage.entries[it])) },
        )
    }
    if (stacked) {
        Column(space, Arrangement.spacedBy(Space.s8)) {
            pill(Modifier)
            switch()
        }
    } else {
        Row(space, Arrangement.spacedBy(Space.s12), Alignment.CenterVertically) {
            Row(Modifier.weight(1f)) { pill(Modifier) }
            switch()
        }
    }
}

@Composable
private fun Heading(reading: Reading) {
    val colours = GitaTheme.colours
    val verse = reading.verse
    Column(
        Modifier.fillMaxWidth().padding(start = Space.s20, top = Space.s8, end = Space.s20, bottom = Space.s16),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(R.string.pause_verse_place, verse.chapter, verse.number, verse.placeInBook, VERSES_IN_BOOK),
            color = colours.inkMuted,
            style = TextStyles.caption,
            textAlign = TextAlign.Center,
        )
        Text(
            headingText(reading.step),
            // Without the full width, Android measures tight letters too narrow and breaks a line that fits.
            Modifier.fillMaxWidth().semantics { heading() },
            color = colours.ink,
            style = TextStyles.headline,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun rememberLit(reading: Reading) = when (val step = reading.step) {
    is ReadingStep.Listening -> step.matched
    is ReadingStep.Done -> step.matched
    is ReadingStep.ToRead, is ReadingStep.Silent -> emptySet()
}.let { matched ->
    val text = reading.verse.meaning(reading.language)
    remember(text, matched) { litRanges(text, reading.language, matched) }
}

/** The tag lets TalkBack pick the right voice, and the typeface the right letters. */
private fun inLanguage(text: String, tag: String) = AnnotatedString(text, SpanStyle(localeList = LocaleList(tag)))

private const val SANSKRIT = "sa"

private val VerseLanguage.tag: String
    get() = when (this) {
        VerseLanguage.Hindi -> "hi"
        VerseLanguage.English -> "en"
    }

/** A language is always written in its own letters, whatever language the app speaks. */
private val VerseLanguage.ownName: String
    get() = when (this) {
        VerseLanguage.Hindi -> "हिंदी"
        VerseLanguage.English -> "English"
    }
