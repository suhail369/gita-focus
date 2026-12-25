# Bhagavad Gita pause app for Android

Read `docs/BRIEF.md` in full before you do anything else. It is the source of truth, and section numbers here point to it. "I" and "me" mean Suhail, who owns the product and its design.

My later answers are in `docs/decisions/`, and they win where they differ from the brief. So far, from [note 0001](docs/decisions/0001-four-answers-that-change-the-brief.md):

- The audience is 18 and over, not 13 and over.
- The only privacy promise is that this app has no internet access. Never say that it collects no data or cannot send anything.
- On Xiaomi, vivo, OPPO and realme phones, setup has one extra step for the brand's own background pop-up switch.
- Payment and banking apps are the ones on a list I approve, plus every app that answers UPI payment links.
- A build with only Chapters 2 and 3 goes from 3.43 back to 2.1, with no finish screen.
- The look in Figma is approved, and the real pause was built before Milestone 1 passed ([note 0006](docs/decisions/0006-the-look-is-approved-and-the-pause-comes-early.md)). The gate of Milestone 1 stays as it is.

Each milestone has a plan in `docs/superpowers/plans/`. Its ticked boxes show what is done.

## Rules you never break

This is section 3 of the brief, word for word. In rule 8, "this file" means the brief.

1. **Never write, translate, shorten or correct scripture.** Never take verses from memory, GitHub or an API. Many free Gita datasets include translations that are still in copyright. Use only the files I put in `content/`.
2. **Never use `AccessibilityService`.** Some UPI and banking apps in India refuse to open while one is on, and Android 17 blocks it for apps like ours in Advanced Protection mode.
3. **Never draw a window over another app.** Payment apps can refuse to work underneath one. The pause is a normal screen.
4. **Never let the app use the internet.** No `INTERNET` permission, analytics, ads, accounts or third-party SDK. The one exception is Google's on-device speech library, with its internet permissions removed (section 9).
5. **Never save, log or send a voice.** Listen only after the user taps the microphone, and only while the pause or practice screen is showing. Recognise speech on the phone, never online.
6. **Never trap the user.** Close works at every moment. When the app is unsure whether a verse was read, it lets the user through. Turning protection off takes two taps and carries no guilt message.
7. **Never pause** the phone app, SMS, contacts, Settings, the launcher, the keyboard, the camera, Google Play, or any payment or banking app. Hide them in the app picker.
8. **Never add a library, permission or feature** that is not in this file without asking me.
9. **Never say something works unless you ran it.** If only a real phone can prove it, give me the exact steps to test it.

## How we work

I am a senior UX/UI designer, not an Android developer. Explain choices in plain language. I work on a Mac. If a tool is missing, tell me exactly what to install.

- Work on one milestone at a time. Stop at its gate, show me the evidence and wait for my yes.
- If a detail in section 1 is still empty when its milestone starts, stop and ask me. Never fill one in yourself.
- Write the logic and its tests before the screen.
- Look up the current stable version of every tool and library. Do not rely on memory. For example, Android Gradle Plugin 9 has Kotlin built in, so the old `org.jetbrains.kotlin.android` plugin no longer belongs in Android modules.
- Commit after every working step. Keep signing keys and passwords out of the repository.
- Record each big decision as a half-page note in `docs/decisions/`.

## Architecture

Kotlin and Jetpack Compose, in seven modules and a content folder:

```
app/            entry points, wiring and navigation, kept nearly empty
features/       Compose screens, one folder each: onboarding, pause, today,
                library, settings, finish
designsystem/   colour, type and spacing tokens, shared components
watcher/        foreground service, front-app reader, restart receiver
speech/         microphone, speech library, voice check
data/           saved progress, settings, content loader
domain/         plain Kotlin: models, state machines, word matcher, interfaces,
                and their tests
content/        verse files and manifest.json
docs/           BRIEF.md, ARCHITECTURE.md, decisions/, play/
```

- `domain` imports nothing from Android.
- `features`, `watcher`, `speech` and `data` may use `domain`, and `features` may use `designsystem`. They never use each other.
- Only `app` knows every module and connects them.
- The pause and the journey are state machines: pure functions that take a state and an event, and return the new state and a list of effects. Use sealed interfaces, with no `else` branch when matching events.
- The word matcher is a pure function too: verse words and heard words go in, matched words and a yes or no come out.
- Pass in the clock, the date and randomness. Never call the system clock, `Random` or `delay()` inside `domain`.
- Save progress the moment a verse counts, because Android can stop the app at any time.
- Use Room for progress and DataStore for settings. Load verses one chapter at a time, and keep the next verse ready in memory.
- **Allowed libraries:** Compose with Material 3, Navigation 3, Lifecycle, Room, DataStore, Kotlin coroutines and serialization, ProfileInstaller, ML Kit GenAI Speech Recognition. For tests: JUnit, coroutines-test, Compose UI tests, Macrobenchmark.
- No `LiveData`, fragments, RxJava, `SharedPreferences` or Java.
- One main type per file. Split a file past about 300 lines and a composable past about 60. No file called `Utils`, `Helpers`, `Common` or `Manager`.
- Comments explain why, not what.
- `README.md` has a "To change this, open that" table, so a person can find any code within a minute.
- `./gradlew check` runs every test and every build check.
