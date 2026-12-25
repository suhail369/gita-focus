# The Pause in Suhail's Design: Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** The pause looks like the approved Figma frames, and Open works only after the verse was read aloud or silently.

**Architecture:** `domain` holds the reading as a pure state machine. `speech` turns one microphone into what was heard so far. `designsystem` holds the Figma tokens and parts. `features` draws the pause from the state. `app` runs the effects, asks for the microphone and owns the reading together with the pause.

**Tech Stack:** what the project already uses, plus Compose UI tests, which the brief allows.

**Spec:** `docs/BRIEF.md` sections 5, 6, 9 and 13, notes 0001, 0005 and 0006, and Figma section `16:8` (eight states), `20:315` (dark, Hindi, largest text), `15:103` (parts) and `21:582` (look).

## Global Constraints

- The eleven rules and limits under "Global Constraints" in the [Milestone 1 plan](2026-12-25-milestone-1-risky-parts.md) hold here too.
- The only verse in the app is the example in section 12 of the brief, word for word, with its two placeholders. The sample sentences in Figma appear in screen tests only.
- Colours, type sizes, spacing and corners come from `designsystem` and keep their Figma names. None appear in `features`.
- Close works in every state. Open works only once the verse is read.
- Never tell the reader that they read it wrong.
- Nothing is installed on the Galaxy M32 before Suhail reports the night test.

## Review Focus

1. **Android asks for the microphone.** Its question must not count as another app that came up, or the watcher ends the pause. (Task 2)
2. **The speech library fails halfway through a reading.** The voice check must take over. (Task 3)
3. **A crowd talks in the background**, so it never gets quiet. The try must still end. (Task 1)
4. **The screen would go dark during a long verse**, because nobody touches it. It must stay on while listening or counting. (Task 5)
5. **A verse of 70 words at 200% text.** The buttons must stay in reach. (Task 5)

## Not in this plan

Saving which verses were read, the daily limit, the next verse, and bringing back a pause that an app jumped over (Milestone 2). "I can't read aloud" in Settings and the practice screen (Milestone 4). The listening test with its scores (Milestone 1, Task 10).

---

### Task 1: The reading rules (`domain`)

**Files:** create `Verse.kt`, `ReadingTime.kt`, `HeardSoFar.kt`, `Listening.kt`, `Reading.kt`, `ReadingStep.kt`, `ReadingEvent.kt`, `ReadingEffect.kt`, `ReadingMachine.kt`; change `VoiceCheck.kt` (adds `quietMillis`) and `VerseWords.kt` (adds `wordPlaces`); tests beside each.

**Produces:**

| Name | Holds or offers |
|---|---|
| `Verse` | `chapter`, `number`, `sanskrit`, `meaningHi`, `meaningEn`, `placeInBook`, `meaning(language)`; `VERSES_IN_BOOK` = 700 |
| `silentReadingMillis(words)` | words / 3 in seconds, from 5 to 15 |
| `HeardSoFar` | `text: String?` (null when the phone cannot tell words), `voicedMillis`, `quietMillis`, `noiseDb` |
| `Listening.listen(language)` | `Flow<HeardSoFar>` |
| `Reading` | `verse`, `language`, `step`, `honestTries`, `silentMillis` |
| `ReadingStep` | `ToRead(hint)`, `Listening(matched, voiceHeard, voiceNow)`, `Silent(because, millisLeft, millisInAll)`, `Done(matched)` |
| `ReadingEvent` | `MicrophoneTapped`, `Heard`, `MicrophoneMissing`, `CannotSpeakTapped`, `TimeSeen`, `LanguageChosen` |
| `ReadingEffect` | `StartListening(language)`, `StopListening` |
| `Reading.after(event)` | `ReadingChange(reading, effects)` |

- [ ] Tests first: every row of the table in section 5 that concerns reading, every rule of section 6, and Review Focus 3. Then the code. Commit.

### Task 2: The microphone question is not another app (`domain`)

- [ ] Test first in `FrontAppStateTest`: with a pause open over app A, `GrantPermissionsActivity` comes up and goes away; `front.behind` stays A and the pause rule leaves the pause alone. Then the code in `FrontAppState.kt`. Commit.

### Task 3: One microphone, two judges (`speech`)

**Files:** create `ListeningSession.kt`, `ScreenReaderSpeech.kt`; test `ListeningSessionTest.kt`.

- [ ] Tests first: words from several stretches are joined; without the language `text` is null; a failure turns `text` to null and the voice goes on; a listener that ends by itself is started again; leaving lets go of the microphone. Then the code. Commit.

### Task 4: The look (`designsystem`)

**Files:** create the module with `Colours.kt`, `Space.kt`, `Corners.kt`, `TextStyles.kt`, `GitaTheme.kt`, the parts `PauseButton.kt`, `QuietButton.kt`, `MicrophoneButton.kt`, `ChoiceSwitch.kt`, `AppTile.kt`, two typefaces with their licences and four icons.

- [ ] Test first: every text colour reaches 4.5:1 on what it stands on, in light and dark. Then the tokens and parts. Commit.

### Task 5: The pause screen (`features/pause`)

**Files:** create `PauseState.kt`, `PauseEvent.kt`, `PauseTexts.kt`, `VerseCard.kt`, `VerseText.kt`, `PauseControls.kt`, rewrite `PauseScreen.kt`; both string files; `docs/STRINGS.md`; screen tests in `src/androidTest`.

- [ ] Screen tests for the eight states: which words, which buttons work, touch targets of 48 dp, everything in reach at 200% with 70 words, language tags for TalkBack. Commit.

### Task 6: Everything connected (`app`, `data`)

**Files:** create `app/ReadingRun.kt`, `data/SampleVerse.kt`, `data/ReadingSettings.kt`, `domain/ReadingMemory.kt`; change `PauseActivityControl.kt`, `PauseActivity.kt`, `AppGraph.kt`, `MainActivity.kt` and the test screen, which gets a row to download each language.

- [ ] Tests first: Open does nothing before the verse is read; a pause that ends stops listening; time only counts while the pause is on the screen; the sample verse equals the text in the brief. Then the code. Commit.

### Task 7: Compare and check

- [ ] On the emulator: the eight states beside Figma, dark, Hindi, 200% text, 384 dp wide, turned sideways. A pause over a real app, read silently, with Open and with Close. The microphone question answered with yes and with no.
- [ ] `./gradlew check` and a release build that starts. README and `CLAUDE.md` match the code. Commit.
