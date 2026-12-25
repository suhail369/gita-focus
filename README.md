# Gita pause

An Android app. When someone opens an app they want to use less, they first read the next verse of the Bhagavad Gita aloud. "Gita pause" is a working title. The real name is chosen in Milestone 7.

The full brief is in [docs/BRIEF.md](docs/BRIEF.md), and later decisions are in [docs/decisions](docs/decisions/). The project is in Milestone 1, the risky parts. Ticked steps in its [plan](docs/superpowers/plans/2026-12-25-milestone-1-risky-parts.md) are done. The [pause in its real design](docs/superpowers/plans/2026-12-25-the-pause-in-the-design.md) was built early, on Suhail's word.

The only verse in the app so far is the example from the brief, with placeholders for its meaning.

## Build, check and install

You need Android Studio, which brings Java and Android's build tools. Open Terminal in this folder and run these two lines first, once for each new window:

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export ANDROID_HOME="$HOME/Library/Android/sdk"
```

Run every test and build check:

```bash
./gradlew check
```

Install the release build on a connected phone or a running emulator:

```bash
./gradlew :app:installRelease
```

Run the screen tests. They start the pause on every phone and emulator that is connected, so unplug a phone that is in the middle of a test:

```bash
./gradlew :features:connectedDebugAndroidTest
```

They also leave a picture of the pause in each state, in both languages, light, dark, at 200% text and on its side, in `features/build/outputs/connected_android_test_additional_output/`.

## To change this, open that

| To change | Open |
|---|---|
| A text, in English or Hindi | `features/src/main/res/values/strings.xml`, `values-hi/strings.xml` and [docs/STRINGS.md](docs/STRINGS.md) |
| A colour | `designsystem/…/Colours.kt` |
| A type size, line height or typeface | `designsystem/…/TextStyles.kt` |
| Spacing, corners or the smallest touch size | `designsystem/…/Space.kt`, `Corners.kt`, `Sizes.kt` |
| A button, the microphone, the language switch, the verse card | `designsystem/…/GitaButton.kt`, `MicrophoneButton.kt`, `ChoiceSwitch.kt`, `VerseCard.kt` |
| How the pause is laid out | `features/…/pause/PauseScreen.kt`, `VersePart.kt`, `PauseControls.kt` |
| Which text the pause shows when | `features/…/pause/PauseTexts.kt` |
| When a verse counts as read | `domain/…/ReadingMachine.kt` |
| How many words have to match | `domain/…/WordMatch.kt` |
| How long reading takes, aloud and silently | `domain/…/ReadingTime.kt` |
| When a pause appears | `domain/…/PauseDecision.kt` |
| How long an app stays open after a verse | `app/…/PauseActivityControl.kt` |
| How the front app is found | `watcher/…/WatcherLoop.kt` |
| How the phone listens | `speech/…/ListeningSession.kt`, `GoogleWordListener.kt` |
| The question about the microphone | `app/…/MicrophoneQuestion.kt` |
| The sample verse | `data/…/SampleVerse.kt` |

`…` stands for `src/main/kotlin/gita/pause/` and the name of the module.
