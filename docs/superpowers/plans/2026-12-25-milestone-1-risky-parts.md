# Milestone 1: The Risky Parts Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Prove on three phone brands that a pause can open over a chosen app in under a second without disturbing payments or calls, and that the phone can tell when someone has read a verse aloud.

**Architecture:** A watcher service asks Android twice a second which app is in front. Plain Kotlin rules in `domain` decide whether a pause is due, and a normal screen shows it. For listening, the app owns the microphone and gives the same sound to two judges at once: Google's on-device word recogniser and our own voice check.

**Tech Stack:** Kotlin, Jetpack Compose with Material 3, coroutines, DataStore, ML Kit GenAI Speech Recognition in Basic mode, JUnit 4. Exact versions are under Global Constraints.

**Spec:** `docs/BRIEF.md`. Section numbers in this plan point to it. Four later answers change it, and they win where the two differ: `docs/decisions/0001-four-answers-that-change-the-brief.md`.

**Build style:** one session builds every task, then one fresh reviewer checks the whole branch (superpowers:executing-plans). Suhail chose this on 25 December 2026.

This plan holds no program code, because the brief asks for none before the yes. Names, types and values are exact, and tests are tables of input and expected result.

## What has to be settled first

On 25 December 2026 Suhail chose the Application ID and agreed to start with it alone. The phones and the verses are still needed before the tasks named here.

| Needed from Suhail | First used in |
|---|---|
| Application ID: `com.suhail369.gita` | Task 1 |
| Test phones with brand, model and Android version: at least three of vivo, Samsung, OPPO or realme, and Xiaomi, one of them with about 4 GB of memory | Task 6 |
| Ten test verses with Hindi and English meanings, and who translated them | Task 10 |
| Ten readers in India (section 14) | Task 11 |

Suhail agreed to these answers on 25 December 2026. The reasons are in note 0001.

| Question | Answer | What it means here |
|---|---|---|
| Keep Google's speech library? | Yes, with an audience of 18 and over, its reporting cut out of our app, and one promise: this app has no internet access | Tasks 7, 9 and 10 stay as written |
| Add a step for the extra background pop-up switch on Xiaomi, vivo, OPPO and realme? | Yes, on those brands only | The test screen has that row, and Task 6 records whether the switch was needed |
| How to recognise banking apps | A list Suhail approves, plus every app that answers UPI payment links | Nothing in this milestone depends on it |
| What follows the last verse in a 115-verse build | Start again at 2.1, with no finish screen | Nothing in this milestone depends on it |

## Where this plan moves work

- **The word matcher's first version moves here from Milestone 2.** The listening test cannot be scored without it. Milestone 2 still puts it through the 10,000 seeded runs.
- **This milestone's pause has no verse, and Open works straight away.** Blocking can then be tested on its own. Reading to unlock arrives in Milestone 3.
- **`designsystem`, Room and Navigation 3 wait** until something needs them. The plain screens use Material 3 as it comes, with no colours, type sizes or spacing of their own.
- **Passes live in memory**, so they are lost if Android stops the app. Milestone 2 saves them.
- **Waiting for TalkBack to stop speaking before listening** (section 9) comes with the real pause in Milestone 3.

## Global Constraints

- Minimum API 26, target API 36, compiled against API 37.2, because Compose 1.13.1 needs at least 37.1. Do not raise the target.
- The release manifest may hold only `PACKAGE_USAGE_STATS`, `SYSTEM_ALERT_WINDOW`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`, `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, `RECORD_AUDIO`, and AndroidX's own `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.
- Never use `AccessibilityService`, a window drawn over another app, the internet, online speech recognition, a wake lock, `QUERY_ALL_PACKAGES` or `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`.
- Never save, log or send a voice or the words that were heard. Only counts and times may be stored.
- Never write, change or invent scripture. Tests use everyday sentences. Verse text comes only from `content/`.
- `domain` imports nothing from Android and never reads the clock, `Random` or `delay()`. Time is passed in.
- `features`, `watcher`, `speech` and `data` depend on `domain` only, never on each other. Only `app` knows them all.
- Use no library outside the list in section 10. `activity-compose` is the small bridge Compose needs and counts as part of it. No `LiveData`, fragments, RxJava, `SharedPreferences` or Java.
- One main type per file, files under about 300 lines, composables under about 60. No file called `Utils`, `Helpers`, `Common` or `Manager`. Comments say why, not what. Leave no `TODO`.
- Commit after every working step, on the branch `milestone-1`.
- The Java on this Mac's path is version 8, which is too old. Run Gradle with Android Studio's own Java: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"`

Current stable versions, looked up on 25 December 2026:

| Tool or library | Version | Note |
|---|---|---|
| Gradle | 9.9.4 | Android Gradle Plugin 9.5 needs 9.6.0 or newer |
| Android Gradle Plugin | 9.5.3 | Works with the installed Android Studio 2026.2.3 |
| Kotlin, with its Compose, serialization and JVM plugins | 2.5.0 | Declaring these in the top build file lifts the plugin's built-in Kotlin from 2.2.10 |
| Compose BOM | 2026.12.00 | Material 3 1.5.0 |
| activity-compose | 1.13.1 | |
| Lifecycle | 2.11.1 | |
| DataStore | 1.3.0 | |
| Coroutines, and coroutines-test | 1.11.0 | |
| Serialization JSON | 1.13.0 | |
| ML Kit GenAI Speech Recognition | 1.0.0-beta1 | Beta since 8 December 2026. No stable version exists |
| JUnit | 4.13.2 | |

The first build downloads Gradle and these libraries from Gradle, Google and Maven Central.

## Review Focus

Five situations the brief implies and nobody listed as a test. Each is pinned to a task.

1. **Someone leaves a chosen app for a payment app just as the pass ends.** The pause must not land on the payment app or stay over it. (Tasks 2, 3 and 6)
2. **A reader starts speaking the instant the microphone opens**, with no quiet moment to measure the room. The voice must still count. (Task 8)
3. **The phone is turned, folded or unfolded while the pause is open.** The pause must stay. (Task 5)
4. **The Hindi recogniser writes a word differently**: joined, split, or दुख for दुःख. The word must still count. (Task 9)
5. **The phone's clock moves back while the watcher runs.** The watcher must not go blind. (Tasks 2 and 4)

---

## Files

Kotlin files live in `<module>/src/main/kotlin/gita/pause/<module>/` and tests in `<module>/src/test/kotlin/gita/pause/<module>/`. Tasks use the short form, such as `domain/FrontAppState.kt`. The code package `gita.pause` is internal and separate from the Application ID, which appears on one line only, in `app/build.gradle.kts`. Small companion types, such as `HeardText`, live in the file of the type that uses them.

| Folder | Files | Job |
|---|---|---|
| project root | `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `gradlew`, `gradlew.bat`, `gradle/wrapper/`, `.gitignore`, `CLAUDE.md`, `README.md`, and one `build.gradle.kts` in each module | Build setup and house rules |
| `buildSrc/` | `build.gradle.kts`, `src/main/kotlin/VerifyReleaseManifest.kt` | Fails the build on a forbidden permission |
| `docs/` | `BRIEF.md`, `ARCHITECTURE.md`, `MILESTONE-1-TEST.md`, `decisions/0001-four-answers-that-change-the-brief.md`, `decisions/0002-finding-the-front-app.md`, `decisions/0005-one-microphone-two-judges.md`, `decisions/0004-google-speech-library.md` | Brief, map of the code, phone test sheet, decisions |
| `content/` | `test-verses.json` | The ten test verses, text from Suhail |
| `domain/` | `AppEvent`, `Front`, `FrontAppState`, `Passes`, `PauseSituation`, `PauseDecision`, `PauseControl`, `PhoneClock`, `WatcherRecord`, `WatcherMemory`, `OpeningTimes`, `PopUpSwitch` | Blocking rules, no Android |
| `domain/` | `VerseLanguage`, `TestVerse`, `WordListener`, `Listening`, `Loudness`, `VoiceCheck`, `VerseWords`, `WordMatch`, `ReadingAttempt`, `ReadingScore` | Listening rules, no Android |
| `watcher/` | `AppEventSource`, `UsageEventReader`, `PhoneState`, `AndroidPhoneState`, `WatcherLoop`, `WatcherService`, `WatcherHost`, `WatcherStarter`, `RestartReceiver`, `WatcherNotices`, manifest, strings | Notices which app is in front and stays alive |
| `speech/` | `Microphone`, `GoogleWordListener`, `OtherAppsQuiet`, `ListeningSession`, manifest | Hears the reader |
| `data/` | `WatcherSettings`, `TestVerseFile`, `AttemptFile` | Saves settings and scores, loads the test verses |
| `features/` | `testscreen/TestScreen`, `pause/PauseScreen`, `listening/ListeningTestScreen`, `listening/ListeningTestModel`, strings | The three plain screens |
| `app/` | `PauseApplication`, `AppGraph`, `MainActivity`, `PauseActivity`, `PauseActivityControl`, `PhoneSwitches`, `PlainTheme`, manifest | Connects everything |

## Screens

Plain test screens, not the design. A yes to this plan covers these wireframes (section 13). English copy is as shown. The Hindi is drafted in everyday words, and Suhail checks the full table of strings before any reader sees it.

```
1. TEST SCREEN                          "Pause test"
   Protection                                [on | off]
     On. Last seen working 14:32. Stopped by the phone 0 times.
   App to pause            Instagram | YouTube | WhatsApp
   Usage access                    On | Off  [Open settings]
   Display over other apps         On | Off  [Open settings]
   Notifications                   On | Off  [Allow]
   Battery                                   [Open settings]
   Background pop-ups                        [Open app info]
     Shown only on Xiaomi, Redmi, POCO, vivo, iQOO, OPPO and realme.
   Timed opens   48 of 50 under 1 second, slowest 1.2 s   [Start again]
   Listening test                            [Open]
   Extra states: a needed switch is off / protection stopped /
                 "This phone blocked the pause. Check Background pop-ups."

2. PAUSE
   "Pause"      You opened Instagram.        [Open]   [Close]

3. LISTENING TEST
   Hindi | English            Verse 3 of 10  [Previous] [Next]
   Room: Normal | Fan or traffic | Soft voice
   [ ] The reader reads a different verse on purpose
   The meaning. Heard words turn bold and underlined, never colour alone.
   Words 7 of 14, needs 7          Voice 4.1 s, needs 3.7 s
   [Start listening] / [Stop]
   Result: Words unlocked. Voice unlocked. Waited 0.3 s.   [Save] [Discard]
   Scores so far, by language
   States: ready / listening / words lighting up / nothing heard /
           language not on phone [Download] / downloading 40% /
           microphone not allowed / word recognition not on this phone
```

---

### Task 1: A project that builds and refuses extra permissions

**Files:** everything in the project root and `buildSrc/` rows, `docs/BRIEF.md`, `docs/decisions/0001-four-answers-that-change-the-brief.md`, `app/MainActivity.kt`, the `app` manifest, `domain/build.gradle.kts`

**Interfaces:**
- Produces: modules `:app` and `:domain`; the build task `verifyReleaseManifest`, which runs as part of `./gradlew check`

- [x] **Step 1: Start the repository.** Run `git init`, save the brief word for word as `docs/BRIEF.md`, commit on `main`, then create the branch `milestone-1`.
- [x] **Step 2: Write `CLAUDE.md`** with section 3, the working rules in section 4, the architecture rules in section 10 and the four later answers. Run `wc -l CLAUDE.md`. Expected: under 150.
- [x] **Step 3: Add the Gradle wrapper.** Copy `gradlew`, `gradlew.bat` and `gradle-wrapper.jar` from Android Studio's own project template, inside `/Applications/Android Studio.app/Contents/plugins/android/lib/android.jar`. Point it at Gradle 9.9.4. Run `./gradlew --version`. Expected: `Gradle 9.9.4` on a version 25 JVM.
- [x] **Step 4: Create `app` and `domain`.** `MainActivity` shows "Pause test", which is a working label and not the app name. The release build uses R8 full mode and resource shrinking, and is signed with this Mac's debug key for this milestone only. Backup is off until Milestone 4 writes the backup rules. Turn on parallel builds, the build cache and the configuration cache in `gradle.properties` so checks stay quick.
- [x] **Step 5: Write `VerifyReleaseManifest`.** It reads the merged release manifest and fails, naming every permission outside the list in Global Constraints.
- [x] **Step 6: Prove that it bites.** Add `INTERNET` to the app manifest and run `./gradlew check`. Expected: FAILED, naming `android.permission.INTERNET`. Remove it and run again. Expected: BUILD SUCCESSFUL.
- [x] **Step 7: Start `README.md`** with how to build, install and run the checks, using only commands that have just worked. Commit as `build: add project shell with permission check`.

### Task 2: Know which app is in front

**Files:** create `domain/AppEvent.kt`, `domain/Front.kt`, `domain/FrontAppState.kt`; test `domain/FrontAppStateTest.kt`

**Interfaces, produces:**

| Name | Holds or takes | Gives |
|---|---|---|
| `AppEvent` | `app: String`, `screen: String?`, `kind` (`Resumed` or `Paused`), `atMillis: Long` | |
| `Front` | `app: String?`, `screen: String?`, `sinceMillis: Long`, `behind: String?` (the last app in front that is not ours) | |
| `FrontAppState` | `readFromMillis: Long`, `current: Front` | |
| `FrontAppState.startingAt` | `nowMillis: Long`, `phoneStartedAtMillis: Long` | `FrontAppState` |
| `FrontAppState.after` | `events: List<AppEvent>`, `nowMillis: Long`, `ownApp: String` | `FrontAppState` |
| `FrontAppState.clockWentBack` | `nowMillis: Long` | `Boolean` |

- [x] **Step 1: Write the failing tests.** A is the chosen app, P a payment app, "ours" our own app. Times are in milliseconds.

| Test name | Events or call | Expected |
|---|---|---|
| newest resumed app is in front | A resumed 100, P resumed 200 | front P |
| a paused app is not in front | A resumed 100, A paused 200 | front none, behind A |
| changing screens keeps the app in front | A/one resumed 100, A/one paused 200, A/two resumed 210 | front A, since 100 |
| coming back later is a new visit | A/one resumed 100, A/one paused 200, A/one resumed 5,000 | front A, since 5,000 |
| events are sorted by time | P resumed 250, A resumed 100 | front P |
| a late pause does not clear the new app | A resumed 100, P resumed 250, A paused 200 | front P |
| our pause remembers the app behind it | A resumed 100, A paused 200, ours resumed 210 | front ours, behind A |
| a late event takes its right place | read at 600: A resumed 100, ours resumed 500. Read at 1,100: the same plus P resumed 450 | front ours, behind P |
| reading the same events twice changes nothing | A resumed 100, A paused 200, P resumed 250, read at 600 and at 1,100 | same `current` both times |
| the picture survives a quiet spell | A resumed 100, read at 600 and 3,600, then no events at 4,200 | front A, `readFromMillis` 1,200 |
| the first read looks back to the phone's start | now 100,000,000, started 40,000,000 | `readFromMillis` 40,000,000 |
| the first read looks back a day at most | now 200,000,000, started 40,000,000 | `readFromMillis` 113,600,000 |
| the clock moved back | `readFromMillis` 7,000, now 4,000 | `clockWentBack` is true |

- [x] **Step 2: Run** `./gradlew :domain:test`. Expected: FAILED, unresolved reference `FrontAppState`.
- [x] **Step 3: Implement.** The state keeps a settled picture from before its reading window. On every read it replays all events in the window on top of that picture, in time order. Reading an event twice is then harmless, and a late one lands in its right place. The window is the last 3,000 ms. A gap of up to 1,000 ms between two screens of one app counts as the same visit.
- [x] **Step 4: Run** `./gradlew :domain:test`. Expected: PASSED.
- [x] **Step 5: Commit** as `feat(domain): track the app in front`.

### Task 3: Decide when a pause is due

**Files:** create `domain/Passes.kt`, `domain/PauseSituation.kt`, `domain/PauseDecision.kt`; test `domain/PauseDecisionTest.kt`, which also covers passes

**Interfaces:**
- Consumes: `Front` from Task 2
- Produces:

| Name | Holds or takes | Gives |
|---|---|---|
| `Passes.grant` | `app: String`, `nowMillis: Long`, `lengthMillis: Long` | `Passes` |
| `Passes.covers` | `app: String`, `nowMillis: Long` | `Boolean` |
| `PauseSituation` | `front: Front`, `showingFor: String?`, `ownApp: String`, `chosenApps: Set<String>`, `passes: Passes`, `protectionOn: Boolean`, `callActive: Boolean`, `nowMillis: Long` | |
| `decidePause` | `situation: PauseSituation` | `PauseDecision`: `Show(app)`, `Hide` or `LeaveAlone` |

Pass times come from the phone's running time since it started, never from the clock on the wall.

- [x] **Step 1: Write the failing tests.** A and B are chosen apps, P is not. Protection is on and no call is active unless the row says so.

| Test name | Situation | Expected |
|---|---|---|
| chosen app without a pass | front A | `Show(A)` |
| any other app | front P | `LeaveAlone` |
| nothing in front | front none | `LeaveAlone` |
| pass still running | front A, pass for A ends at 900,000, now 899,999 | `LeaveAlone` |
| pass just ended | the same, now 900,000 | `Show(A)` |
| a pass covers one app only | front B, pass for A | `Show(B)` |
| protection off | front A | `LeaveAlone` |
| protection turned off during a pause | front ours, behind A, showing for A | `Hide` |
| call active | front A | `LeaveAlone` |
| a call starts during a pause | front ours, behind A, showing for A | `Hide` |
| the pause is where it should be | front ours, behind A, showing for A | `LeaveAlone` |
| the chosen app covered the pause | front A, showing for A | `Show(A)` |
| a payment app slipped in underneath | front ours, behind P, showing for A | `Hide` |

- [x] **Step 2: Run** `./gradlew :domain:test`. Expected: FAILED, unresolved reference `decidePause`.
- [x] **Step 3: Implement** all three files. `PauseDecision` is a sealed interface.
- [x] **Step 4: Run** `./gradlew :domain:test`. Expected: PASSED.
- [x] **Step 5: Commit** as `feat(domain): decide when a pause is due`.

### Task 4: The watcher

**Files:** create `domain/PauseControl.kt`, `domain/PhoneClock.kt`, `domain/WatcherRecord.kt`, `domain/WatcherMemory.kt`, every file in the `watcher/` row, `data/WatcherSettings.kt`, `app/PauseApplication.kt`, `app/AppGraph.kt`; tests `watcher/WatcherLoopTest.kt`, `domain/WatcherRecordTest.kt`

**Interfaces:**
- Consumes: Tasks 2 and 3
- Produces:

| Name | Holds or offers |
|---|---|
| `PauseControl` (interface) | `showingFor: String?`, `show(app: String, dueSinceMillis: Long)`, `hide()` |
| `PhoneClock` (interface) | `wallMillis(): Long`, `sinceStartMillis(): Long` |
| `WatcherRecord` | `protectionOn: Boolean`, `chosenApp: String?`, `lastAliveAtMillis: Long`, `timesStopped: Int`, `openBlocked: Boolean` |
| `WatcherRecord.wasStoppedByPhone` | takes `phoneStartedAtMillis: Long`, `watcherRunning: Boolean`, gives `Boolean` |
| `WatcherMemory` (interface) | `record: Flow<WatcherRecord>`, `setProtection(on: Boolean)`, `setChosenApp(app: String)`, `markAlive(atMillis: Long)`, `markStopped()`, `setOpenBlocked(blocked: Boolean)`. All writes are `suspend` |
| `AppEventSource` (interface) | `read(fromMillis: Long, toMillis: Long): List<AppEvent>` |
| `PhoneState` (interface) | `inUse: StateFlow<Boolean>` (screen on and unlocked), `callActive(): Boolean` |
| `WatcherHost` (interface, implemented by `PauseApplication`) | `memory: WatcherMemory`, `pauseControl: PauseControl`, `passes: StateFlow<Passes>`, `clock: PhoneClock` |
| `WatcherLoop` | built from `source: AppEventSource`, `phone: PhoneState`, `host: WatcherHost`, `ownApp: String`. Its `run()` goes on until cancelled |
| `WatcherStarter` | `start()`, `startFromScreen()`, `reportStopped()`. A refused start shows the "Protection stopped" notice |

- [x] **Step 1: Write the failing tests.** `WatcherLoopTest` uses virtual time, so it takes no real seconds.

| Test name | Setup | Expected |
|---|---|---|
| rests while the phone is not in use | screen off for 10 s | 0 reads |
| rests while protection is off | 10 s | 0 reads |
| turning protection off ends an open pause | the pause shows for the chosen app, then protection goes off | `hide` by the next tick |
| one tick is enough | chosen app resumed at 1,000 ms | `show` by 1,500 ms |
| no news is not a crash | the source returns an empty list for 10 s | keeps running |
| survives the clock moving back | wall clock drops from 10,000 to 4,000, then the chosen app resumes | reads again from the look-back, `show` by the next tick |
| notices a phone that blocks the pause | chosen app in front, `showingFor` stays empty for 5 s | `setOpenBlocked(true)` once, after the 4th `show` in a row |
| leaves a sign of life | in use for 3 minutes | `markAlive` at 0, 1, 2 and 3 minutes |

| `wasStoppedByPhone` | Expected |
|---|---|
| protection on, not running, last alive after the phone started | true |
| protection on, not running, last alive before the phone started | false, because the phone was restarted |
| protection on and running, or protection off | false |

- [x] **Step 2: Run** `./gradlew :watcher:testDebugUnitTest :domain:test`. Expected: FAILED, unresolved references.
- [x] **Step 3: Implement the loop and its readers.** Tick every 500 ms, only while `inUse` is true. `UsageEventReader` uses `UsageStatsManager.queryEvents` and treats a null answer as no news. `AndroidPhoneState` follows screen on, screen off and unlock. A call is active in the audio modes ringtone, in call, in communication, call screening, call redirect and communication redirect.
- [x] **Step 4: Run the same tests.** Expected: PASSED.
- [x] **Step 5: Build the service around it.**
  - `WatcherService` is a `specialUse` foreground service. Its declared purpose reads: "Shows a reading pause when the user opens an app they chose to use less."
  - `WatcherStarter` starts it when the test screen is visible and protection is on. `RestartReceiver` starts it after a phone restart and after an app update.
  - If Android refuses a start, including when it restarts the service by itself, catch the error, call `markStopped` and show the "Protection stopped" notice. Tapping the notice opens the app, which may start the service again.
  - `WatcherNotices` holds both notices: the lasting "Protection is on" one and "Protection stopped".
  - `WatcherSettings` keeps the record in DataStore.
- [x] **Step 6: Check on the emulator** `Medium_Phone_API_37.0`, which runs Android 17. Install the release build, then run `adb shell appops set <Application ID> GET_USAGE_STATS allow` and the same with `SYSTEM_ALERT_WINDOW`.
  - `adb shell dumpsys activity services` shows `isForeground=true` for `WatcherService`.
  - After `adb reboot` and an unlock, it shows the same without the app being opened.
  - With a debug build, end the process with `adb shell run-as <Application ID> kill -9 <process number>`. There is no crash in `adb logcat`. Either the service is back or the "Protection stopped" notice shows.
- [x] **Step 7: Run** `./gradlew check`. Expected: BUILD SUCCESSFUL. Commit as `feat(watcher): watch the app in front`.

### Task 5: The pause and its stopwatch

**Files:** create `domain/OpeningTimes.kt`, `features/pause/PauseScreen.kt`, `features/testscreen/TestScreen.kt`, both `features` string files, `app/PauseActivity.kt`, `app/PauseActivityControl.kt`, `docs/decisions/0002-finding-the-front-app.md`; modify `app/MainActivity.kt`, `app/AppGraph.kt`; test `domain/OpeningTimesTest.kt`

**Interfaces:**
- Consumes: `PauseControl`, `Passes`, `WatcherMemory`, `WatcherStarter`
- Produces: `OpeningTimes.plus(millis: Long): OpeningTimes`; `OpeningTimes.summary(): OpeningSummary` with `count: Int`, `underOneSecond: Int`, `slowestMillis: Long`, `passes: Boolean`

- [x] **Step 1: Write the failing tests.**

| Test name | Samples | Expected |
|---|---|---|
| 19 in 20 is enough | 50 samples, 48 under 1,000 ms | passes |
| below 19 in 20 fails | 50 samples, 47 under 1,000 ms | does not pass |
| too few opens prove nothing | 49 samples, all fast | does not pass |
| exactly one second is not under | one sample of 1,000 ms | `underOneSecond` is 0 |

- [x] **Step 2: Run** `./gradlew :domain:test`. Expected: FAILED. Implement `OpeningTimes`, run again. Expected: PASSED.
- [x] **Step 3: Build `PauseActivity` and `PauseScreen`.** The activity runs in its own task, is not exported, stays out of recent apps and exists only once.

| What happens | Result |
|---|---|
| First frame is drawn | One stopwatch sample: now minus the moment the chosen app came to the front. Asking twice adds no second sample |
| Close or Back | Phone's home screen, then the pause ends |
| Open | 15-minute pass for that app only, then the pause ends with the chosen app underneath |
| Leaves the screen for any other reason, or `hide()` | The pause ends |
| Phone turned, folded or unfolded | The pause stays |

- [x] **Step 4: Build `TestScreen`** from wireframe 1 and connect it in `MainActivity`. The three apps are `com.instagram.android`, `com.google.android.youtube` and `com.whatsapp`. The battery button opens Android's own battery settings page. "Start again" clears the stopwatch.
- [x] **Step 5: Check on the emulator with YouTube chosen.** `adb shell dumpsys activity activities` names the screen on top.
  - Opening YouTube puts `PauseActivity` on top.
  - Close and Back both land on the launcher, and YouTube never shows.
  - Open shows YouTube, and it stays free of pauses.
  - Turning the phone keeps `PauseActivity` on top: `adb shell settings put system accelerometer_rotation 0`, then `user_rotation 1` the same way.
  - So does a fold or unfold, imitated with `adb shell wm size 2208x1840` and `adb shell wm size reset`.
  - All of this still holds with `adb shell settings put global always_finish_activities 1`.
  - Both languages, light and dark, and the largest text size show every button.
- [x] **Step 6: Write decision note 0002**: why we poll, why the pause is a normal screen, and what brings a stopped watcher back.
- [x] **Step 7: Run** `./gradlew check`. Expected: BUILD SUCCESSFUL. Commit as `feat: open a plain pause over a chosen app`.

### Task 6: Blocking test on three phones (Suhail)

**Files:** create `docs/MILESTONE-1-TEST.md`

- [ ] **Step 1: Write the test sheet** for the exact phones Suhail names, one numbered action per line with the expected result and a box for what happened. Start with these switches and correct the menu names on each phone.

| Brand | Switches reported by other app makers |
|---|---|
| Xiaomi, Redmi, POCO | Autostart. Battery: No restrictions. "Display pop-up windows while running in the background" |
| vivo, iQOO | Autostart. High background power consumption. "Background pop-ups" |
| OPPO, realme | Auto launch. Allow background activity. "Display pop-ups while in background", where present |
| Samsung | Battery: Unrestricted. Not in the sleeping apps list |

- [ ] **Step 2: Suhail runs the sheet on each phone**, installed from Android Studio as a release build.

| Test | Passes when |
|---|---|
| Open the chosen app before and after turning on the pop-up switch | The sheet records whether the pause needs it |
| 50 timed opens, using the command below with the phone plugged in | The test screen shows at least 48 of 50 under 1 second |
| Restart the phone, then open the chosen app without opening ours | The pause appears |
| Leave battery saver on overnight, then open the chosen app | The pause appears, and "Stopped by the phone" has not gone up |
| Google Pay, PhonePe, Paytm, BHIM and one bank app each open and make a small payment. Suhail makes these payments | Each works as usual with protection on |
| Press Open, wait for the 15-minute pass to end inside the chosen app, and switch to a payment app at that moment. Try five times | The pause never stays over the payment app |
| Receive a WhatsApp call while the pause shows, while the chosen app is open, and with WhatsApp itself as the chosen app | It rings and can be answered each time |
| Repeat the first test with "Don't keep activities" on, and turn the phone while the pause shows | Same results |

```bash
for i in $(seq 50); do [ $((i % 2)) = 0 ] && adb shell am force-stop com.instagram.android; adb shell monkey -p com.instagram.android -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1; sleep 2; adb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME >/dev/null; sleep 0.5; done
```

Every second open starts Instagram cold, because apps that show a splash screen are the ones that can cover the pause. The stopwatch starts when Android reports the app in front, a moment after the tap.

- [ ] **Step 3: Record the results and commit** as `docs: record blocking test results`. **If any row fails on any brand, stop.** Tell Suhail what failed and what the options are. `AccessibilityService` is not an option. If a pause ever covered a WhatsApp call, calling apps leave the picker (section 8).

Tasks 7 to 10 do not depend on this one and can go ahead while the overnight test runs.

### Task 7: The microphone and Google's word listener

**Files:** create `domain/VerseLanguage.kt`, `domain/WordListener.kt`, `speech/Microphone.kt`, `speech/GoogleWordListener.kt`, the `speech` manifest, `docs/decisions/0005-one-microphone-two-judges.md`, `docs/decisions/0004-google-speech-library.md`; modify the `app` manifest, `buildSrc/src/main/kotlin/VerifyReleaseManifest.kt`

**Interfaces, produces:**

| Name | Holds or offers |
|---|---|
| `VerseLanguage` | `Hindi` (hi-IN), `English` (en-US, the only English that Basic mode lists) |
| `Microphone.frames` | gives `Flow<ShortArray>`: 320 samples, which is 20 ms, at 16 kHz, one channel, 16-bit. Opens when collected and is released when cancelled |
| `WordListener` (interface) | `readiness(language): ListenerReadiness`, `download(language): Flow<DownloadProgress>`, `listen(language, sound: Flow<ShortArray>): Flow<HeardText>` |
| `ListenerReadiness` | `Ready`, `NeedsDownload`, `Downloading`, `NotOnThisPhone` |
| `DownloadProgress` | `Percent(value: Int?)`, `Done`, `Failed` |
| `HeardText` | `text: String`, `isFinal: Boolean` |

- [x] **Step 1: Add the library and see what it brings.** Run `./gradlew check`. Expected: FAILED, naming `INTERNET` and `ACCESS_NETWORK_STATE`. Remove both in the `app` manifest.
- [x] **Step 2: Cut out its reporting.** The library ships Google's reporting parts, whose names start with `com.google.android.datatransport`. Remove each one from the merged manifest, and make `verifyReleaseManifest` fail if one returns. Run `./gradlew check`. Expected: BUILD SUCCESSFUL.
- [x] **Step 3: Implement `Microphone` and `GoogleWordListener`.** Use Basic mode and feed it our own sound with `AudioSource.fromPfd` in streaming mode. Pass on partial and final text. Below API 31, `readiness` is `NotOnThisPhone`. Text is shown and forgotten, never logged.
- [ ] **Step 4: Prove it on a real phone of each brand**, with the heard text shown briefly on the test screen. This cannot be proven on the emulator.

| Check | Expected |
|---|---|
| Download Hindi, then English | Progress moves and ends in `Ready`, although our app has no internet permission |
| Read an everyday sentence in each language | Text appears while the person is still speaking |
| The same in airplane mode | The same result |
| Leave the screen while listening | The microphone indicator goes off at once |

- [ ] **Step 5: If our own sound is refused** on a phone, use the library's own microphone source there. Voice time is then the time between the first and the last heard word. If the download or airplane mode fails, that phone uses the voice check only.
- [ ] **Step 6: Remove the temporary text view and write note 0005 and finish note 0004.** Note 0005 says why one microphone feeds two judges: the "two honest tries" rule needs voice time and words from the same reading. Note 0004 records the 18-and-over term, what the library reports, what we removed, whether its beta label allows a public release, and what we cannot see, which is what Google's own speech app on the phone may send. It also records that Play counts handing data to another app on the same phone as sharing.
- [ ] **Step 7: Commit** as `feat(speech): hear words on the phone, offline`.

### Task 8: The voice check

**Files:** create `domain/Loudness.kt`, `domain/VoiceCheck.kt`; tests `domain/LoudnessTest.kt`, `domain/VoiceCheckTest.kt`

**Interfaces, produces:** `Loudness.levelDb(frame: ShortArray): Float`; `VoiceCheck.after(levelDb: Float): VoiceCheck` with `voicedMillis: Long` and `noiseDb: Float`; `voiceNeededMillis(words: Int): Long`

- [x] **Step 1: Write the failing tests.** Each level stands for 20 ms. "Reading at −30 over −65" means 34 rounds of ten levels at −30 and five at −65.

| Test name | Levels in dB | Expected `voicedMillis` |
|---|---|---|
| silence | 500 at −70 | 0 |
| a steady fan is not a voice | 500 moving between −37 and −33 | 0 |
| reading in a quiet room | 25 at −65, then reading at −30 over −65 | 10,100 |
| speaking the instant the microphone opens | reading at −30 over −65, no lead-in | 9,800 |
| reading over a fan | 25 at −45, then reading at −30 over −45 | 10,100 |
| a soft voice | 25 at −60, then reading at −48 over −60 | 10,100 |
| a door slam is not a voice | 50 at −70, 2 at −10, 50 at −70 | 0 |
| a fan switched on halfway | 250 at −70, 250 at −45 | at most 3,000 |
| long silences do not count | 25 at −65, then 5 rounds of 50 at −30 and 50 at −65 | 5,000 |

| Other tests | Expected |
|---|---|
| `voiceNeededMillis` for 5, 26 and 70 words | 1,304, 6,783 and 18,261 |
| `levelDb` of a silent frame | −90 |
| `levelDb` of a 1,000 Hz tone with peak 16,000 | −17.5, give or take 0.5 |
| `levelDb` of a 100 Hz hum with the same peak | at least 15 dB lower than the tone |

- [x] **Step 2: Run** `./gradlew :domain:test`. Expected: FAILED, unresolved reference `VoiceCheck`.
- [x] **Step 3: Implement.** This is the simplest method that fits section 9: voice is whatever stands clearly above the room.
  - `Loudness` first subtracts 0.97 of the previous sample, which quiets fan and traffic rumble, then takes the average power of the frame in dB.
  - The room's noise is the level at position ⌊0.1 × (n − 1)⌋ of the last 150 levels, sorted from quiet to loud.
  - A level is loud when it is at least 9 dB above the noise. Voice starts after 3 loud levels in a row, and those three count.
  - A gap shorter than 15 levels counts once the voice returns. A longer gap does not.
  - `voiceNeededMillis` is 60% of the words at 2.3 words a second.
- [x] **Step 4: Run** `./gradlew :domain:test`. Expected: PASSED. The 9 dB mark is a starting value that Task 11 may change.
- [x] **Step 5: Commit** as `feat(domain): tell a voice from room noise`.

### Task 9: Matching the words

**Files:** create `domain/VerseWords.kt`, `domain/WordMatch.kt`; tests `domain/VerseWordsTest.kt`, `domain/WordMatchTest.kt`

**Interfaces:**
- Consumes: `VerseLanguage` from Task 7
- Produces: `wordsOf(text: String, language: VerseLanguage): List<String>`; `matchWords(verse: List<String>, heard: List<String>): WordMatch` with `matched: Set<Int>` and `enough: Boolean`

- [x] **Step 1: Write the failing tests** with everyday words, never verses.

| `wordsOf` must treat these as the same | Hindi | English |
|---|---|---|
| Nukta, nasal letters, visarga | ज़रूर = जरूर, पढ़ना = पढना, हिन्दी = हिंदी, सम्बन्ध = संबंध, चाँद = चांद, दुःख = दुख | |
| Endings | गये = गए, नयी = नई | realise = realize, colour = color, favourite = favorite, centre = center, travelling = traveling, defence = defense, grey = gray |
| Punctuation, capitals, digits | "सुख-दुःख।" = "सुख दुख", १० = 10 | Don't = dont, "COLOUR," = color, well-known = "well known" |
| These must stay different | कल and काल, दिन and दीन, प्यास and पास | four and for, hour and or, there and three |

| `matchWords`: verse | Heard | Matched places | Enough |
|---|---|---|---|
| a b c d | a b | 0, 1 | yes, half is enough |
| a b c d | a | 0 | no |
| a b c d | b a | one place | no, order matters |
| a b c d e | a b | 0, 1 | no |
| a b c d e | a b c | 0, 1, 2 | yes |
| a b c d | x a y c z | 0, 2 | yes, extra words are ignored |
| a b c d | nothing | none | no |
| ab c | a b c | 0, 1 | yes, a split word counts |
| a b c | ab c | 0, 1, 2 | yes, a joined word counts |
| a a b | a b | 0, 2 | yes, the earliest place lights up |

- [x] **Step 2: Run** `./gradlew :domain:test`. Expected: FAILED, unresolved reference `matchWords`.
- [x] **Step 3: Implement.** Change both sides by the same spelling rules, then find the longest run of words that appears in the same order in both, skipping what does not fit. Two neighbours may join to equal one word on the other side. `enough` means matched words times two is at least the number of verse words.
- [x] **Step 4: Run** `./gradlew :domain:test`. Expected: PASSED.
- [x] **Step 5: Commit** as `feat(domain): match spoken words to a verse`.

### Task 10: The listening test screen

**Files:** create `domain/TestVerse.kt`, `domain/Listening.kt`, `domain/ReadingAttempt.kt`, `domain/ReadingScore.kt`, `speech/OtherAppsQuiet.kt`, `speech/ListeningSession.kt`, `data/TestVerseFile.kt`, `data/AttemptFile.kt`, `features/listening/ListeningTestModel.kt`, `features/listening/ListeningTestScreen.kt`, `content/test-verses.json`; modify `app/AppGraph.kt`, `app/MainActivity.kt` and both `features` string files; tests `domain/ReadingScoreTest.kt`, `data/TestVerseFileTest.kt`, `features/listening/ListeningTestModelTest.kt`

**Interfaces:**
- Consumes: Tasks 7, 8 and 9
- Produces:

| Name | Holds or offers |
|---|---|
| `TestVerse` | `chapter: Int`, `verse: Int`, `meaningHi: String`, `meaningEn: String` |
| `Listening.listen` (interface) | takes `language: VerseLanguage`, gives `Flow<HeardSoFar>` |
| `HeardSoFar` | `text: String`, `voicedMillis: Long`, `noiseDb: Float`, `voiceNow: Boolean` |
| `ReadingAttempt` | `language`, `chapter`, `verse`, `room: RoomSound` (`Normal`, `FanOrTraffic`, `SoftVoice`), `differentVerse: Boolean`, `wordsInVerse: Int`, `wordsMatched: Int`, `unlockedByWords: Boolean`, `wordsWaitMillis: Long?`, `voicedMillis: Long`, `unlockedByVoice: Boolean`, `noiseDb: Float`, `atMillis: Long` |
| `scoreOf` | takes `attempts: List<ReadingAttempt>`, `language: VerseLanguage`, `method: ListeningMethod` (`Words` or `Voice`), gives `ReadingScore` |
| `ReadingScore` | `proper: Int`, `properUnlocked: Int`, `different: Int`, `differentUnlocked: Int`, `slowestWaitMillis: Long`, `meetsBudget: Boolean` |

- [ ] **Step 1: Write the failing tests.**

| `scoreOf` | Expected `meetsBudget` |
|---|---|
| Words: 100 proper, 90 unlocked; 40 different, 1 unlocked; slowest wait 999 ms | true |
| Words: 100 proper, 89 unlocked | false |
| Words: 20 different, 1 unlocked, which is exactly 1 in 20 | false |
| Words: slowest wait 1,000 ms | false |
| Words: no different-verse readings yet | false, not measured |
| Voice: 100 proper, 90 unlocked; different verses unlock too | true, that limit is for word match only |

| `ListeningTestModel` | Expected |
|---|---|
| Enough words heard while the reader is still speaking | `wordsWaitMillis` is 0 |
| Enough words arrive 400 ms after the voice stopped | `wordsWaitMillis` is 400 |
| Word recognition is not on this phone | the voice check still runs and can unlock |
| Leaving the screen | listening is cancelled and nothing is saved |

| `TestVerseFile` | Expected |
|---|---|
| Ten complete entries | ten verses in file order |
| Nine entries, or a blank meaning | an error that names the missing entry |

- [ ] **Step 2: Run** `./gradlew :domain:test :data:testDebugUnitTest :features:testDebugUnitTest`. Expected: FAILED, unresolved references.
- [ ] **Step 3: Implement.** `ListeningSession` opens the microphone once, asks other apps to go quiet, runs `VoiceCheck` on every frame and passes the same frames to `WordListener` when it is `Ready`. Both judges run until Stop, so each reading scores both. `AttemptFile` stores the fields of `ReadingAttempt` and nothing else.
- [ ] **Step 4: Run the same tests.** Expected: PASSED.
- [ ] **Step 5: Add the verses.** Create `content/test-verses.json` as an empty form with ten entries, each with `chapter`, `verse`, `meaningHi` and `meaningEn`. Suhail supplies the text. Do not change a letter of it.
- [ ] **Step 6: Build `ListeningTestScreen`** from wireframe 3. Ask for the microphone on the first tap of Start listening. Listening stops when the screen is left. Check both languages, light and dark, and the largest text size on the emulator. Send Suhail the table of all strings in Hindi and English.
- [ ] **Step 7: Run** `./gradlew check`. Expected: BUILD SUCCESSFUL. Commit as `feat: add the listening test`.

### Task 11: Listening test with ten readers, then the gate

**Files:** modify `docs/MILESTONE-1-TEST.md`, `docs/decisions/0004-google-speech-library.md`, `README.md`, `CLAUDE.md`; create `docs/ARCHITECTURE.md`

- [ ] **Step 1: Suhail runs the readings.** Ten readers, spread over the three brands with at least three on each. Each reads all ten verses in every language they read: five with a fan or traffic running, two in a soft voice, three normally. Each then reads four different verses on purpose per language.
- [ ] **Step 2: Compare with the budgets in section 14**, for each language and each method.

| Budget | Passes when |
|---|---|
| Proper readings that unlock on the first try | at least 90 of 100 |
| A different verse that unlocks by word match | at most 1 of 40 |
| Open switches on after enough was heard | every wait under 1 second. The wait is measured from the moment the reader goes quiet |
| Airplane mode, and leaving the screen while listening, on the finished screen | reading still works, and the microphone indicator goes off at once |

- [ ] **Step 3: Tune once if needed.** Change only the 9 dB mark, from the stored noise and voice numbers, then repeat the readings that failed. The half-the-words mark stays unless Suhail agrees.
- [ ] **Step 4: Choose the method** for each language and brand: word match where it meets its budget, the voice check elsewhere. Write the numbers and the choice into note 0004. If word match misses on most phones, propose Vosk and ask first. **If neither method passes, stop** and give Suhail the options. Online recognition is not one of them.
- [ ] **Step 5: Finish the milestone (section 17).** `README.md` has the "To change this, open that" table and the known limits: picture-in-picture, cloned apps, and split screen if Task 6 shows a gap. `docs/ARCHITECTURE.md` explains on half a page how the modules talk. `grep -rn TODO --include='*.kt' .` finds nothing. Run `./gradlew check`. Expected: BUILD SUCCESSFUL.
- [ ] **Step 6: Commit and stop at the gate.** Show Suhail the test output, the filled test sheet and the four decision notes, then wait for the yes. Milestone 2 gets its own plan.
