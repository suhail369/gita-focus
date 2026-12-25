# Build brief: Bhagavad Gita pause app for Android

You are the Android engineer on this project. Read this whole file before doing anything else. It is the source of truth. "I" and "me" mean Suhail, who owns the product and its design.

## 1. Details I fill in

| Detail | Value | Needed before |
|---|---|---|
| Application ID, such as `com.yourname.appname`. It can never change after publishing | `com.suhail369.gita` | Milestone 1 |
| Android phones I can test on, with brand and model | [ ] | Milestone 1 |
| Ten test verses in Hindi and in English, for the listening test | [ ] | Milestone 1 |
| Link to my Figma file | [ ] | Milestone 3 |
| Short prologue for Chapter 1 in Hindi and English, about 150 words each | [ ] | Milestone 5 |
| Hindi and English meanings for Chapters 2 and 3, each with translator, edition and proof that we may use them | [ ] | Milestone 6 |
| Name of the Sanskrit scholar who checked the text | [ ] | Milestone 6 |
| App name | [ ] | Milestone 7 |
| Support email and privacy policy web address | [ ] | Milestone 7 |
| Hindi and English meanings for all other chapters | [ ] | Milestone 8 |

If a detail is still empty when its milestone starts, stop and ask me. Never fill one in yourself.

## 2. The app

**One job:** every time someone opens an app they want to use less, they first read the next verse of the Bhagavad Gita aloud. Verse by verse, they finish the whole book.

**First user:** someone in India who reads Hindi or English, on a mid-range Android phone with about 4 GB of memory.

**It works if** at least half of the testers still read a verse a day on day 14.

**It fails, even with perfect code, if** people tap through without reading, someone who read the verse properly stays locked out, a payment app stops working, or a verse is wrong or used without permission.

## 3. Rules you never break

1. **Never write, translate, shorten or correct scripture.** Never take verses from memory, GitHub or an API. Many free Gita datasets include translations that are still in copyright. Use only the files I put in `content/`.
2. **Never use `AccessibilityService`.** Some UPI and banking apps in India refuse to open while one is on, and Android 17 blocks it for apps like ours in Advanced Protection mode.
3. **Never draw a window over another app.** Payment apps can refuse to work underneath one. The pause is a normal screen.
4. **Never let the app use the internet.** No `INTERNET` permission, analytics, ads, accounts or third-party SDK. The one exception is Google's on-device speech library, with its internet permissions removed (section 9).
5. **Never save, log or send a voice.** Listen only after the user taps the microphone, and only while the pause or practice screen is showing. Recognise speech on the phone, never online.
6. **Never trap the user.** Close works at every moment. When the app is unsure whether a verse was read, it lets the user through. Turning protection off takes two taps and carries no guilt message.
7. **Never pause** the phone app, SMS, contacts, Settings, the launcher, the keyboard, the camera, Google Play, or any payment or banking app. Hide them in the app picker.
8. **Never add a library, permission or feature** that is not in this file without asking me.
9. **Never say something works unless you ran it.** If only a real phone can prove it, give me the exact steps to test it.

## 4. How we work

I am a senior UX/UI designer, not an Android developer. Explain choices in plain language. I work on a Mac. If a tool is missing, tell me exactly what to install.

**Your first reply contains no code.** Send me:

1. The app in your own words, in five lines or fewer.
2. Anything in this file that Google's current pages (section 18) contradict.
3. Up to five questions whose answers would change what you build, most important first.
4. The files you would create for Milestone 1.

Then wait for my yes. After that:

- Save this file as `docs/BRIEF.md`. Write a `CLAUDE.md` of under 150 lines that holds section 3, these working rules and the architecture rules in section 10, so every new session starts with them.
- Work on one milestone at a time. Stop at its gate, show me the evidence and wait for my yes.
- Write the logic and its tests before the screen.
- Look up the current stable version of every tool and library. Do not rely on memory. For example, Android Gradle Plugin 9 has Kotlin built in, so the old `org.jetbrains.kotlin.android` plugin no longer belongs in Android modules.
- Commit after every working step. Keep signing keys and passwords out of the repository.
- Record each big decision as a half-page note in `docs/decisions/`.

## 5. How the pause works

- **Chosen app:** an app the user picked to use less.
- **Pause:** the full-screen verse that appears when a chosen app opens.
- **Pass:** the time a chosen app stays open after a verse. It covers that one app only.
- **Watcher:** the background part that notices which app is in front.

**One rule decides when to pause.** Show the pause whenever a chosen app is in front, it has no valid pass, protection is on and no call is active. Check this on every tick, not only when an app opens. Expired passes, ended calls and restarts then need no special handling.

| State | What happens | Next state | Result |
|---|---|---|---|
| Watching | The rule above becomes true | Reading | Show the verse in the user's verse language |
| Reading | The verse has been read, aloud or silently (section 6) | Ready | Stop listening, save the verse as read, then switch on Open |
| Reading | Close, Back, Home, screen off, a call, or another app opens | Watching | Stop listening. The verse is not counted and returns next time |
| Ready | Open | Watching | Give the pass and return to the chosen app |
| Ready | Close, Back, Home, screen off, a call, or another app opens | Watching | No pass. The next pause shows the next verse |
| Any | Protection is turned off | Watching | End the pause. Show no more until protection is back on |

- **Never open the chosen app by itself** after a reading. Being able to walk away is the point of the app.
- **Close and Back** go to the phone's home screen, so the chosen app never flashes up.
- **Pass length:** 15 minutes. Settings offers 5, 15 and 30.
- **Daily limit:** 8 new verses. Later pauses that day repeat one of that day's verses, the least-shown first. Settings offers 4, 8 and 16. Without a limit, someone who opens Instagram 50 times a day rushes through the book in about 17 days.
- **Order:** pauses run from 2.1 to 18.78 without skipping. That is 653 verses, about 12 weeks at 8 a day.
- **Chapter 1** is mostly a roll-call of warriors. Onboarding tells it as a short prologue, and the full chapter is in the library.
- **After 18.78:** show the finish screen once, offer Chapter 1 if it is unread, then start a second reading from 2.1.
- **Counter:** show the verse's place in the whole book. Verse 2.47 is 94 of 700.
- **An app that jumps back:** some apps open a second screen at launch and cover the pause. If the same chosen app returns within 2 seconds, bring back the same pause where it was.
- **A day** is the phone's local calendar day.

## 6. Reading the verse

**Reading aloud is the standard way to unlock.**

1. The pause shows the meaning in the user's verse language, Hindi or English, with the Sanskrit above it. A switch on the pause changes the language and starts the reading again.
2. The user taps the microphone and reads the meaning aloud. The Sanskrit does not have to be spoken.
3. Words light up as the phone hears them. Open switches on once enough has been heard.

**What counts as enough:**

- **Word match**, where the phone can recognise the language offline: half of the verse's words, heard in the right order. In a simulation on full Hindi and English translations, about 97% of verses still passed with 40% of the words misheard, and a different verse never passed. A mark of 60% cut that to 78%. Keep it at half unless real voices show otherwise.
- **Voice check**, on every other phone: a voice heard for at least 60% of the time the verse takes to read aloud, at 2.3 words a second.
- **Two honest tries:** if a voice was heard for long enough twice but the words did not match, count the verse as read. Never tell the user they read it wrong.
- Ignore punctuation, capital letters and spelling variants, such as nukta marks, anusvara against a nasal letter, or US against UK English.

**Reading silently:**

- "I can't speak now" is always visible on the pause. The verse then counts after twice the silent reading time.
- Silent reading time is the number of words divided by 3, in seconds, never under 5 or over 15. It runs only while the pause is visible.
- If the microphone is refused or unavailable, use the silent reading time without doubling it.
- "I can't read aloud", in Settings and on the practice screen, makes silent reading the standard at normal time. It is for anyone who cannot use their voice.

## 7. Screens in version 1

1. **Language:** Hindi or English for the interface, and Hindi or English for the verses. These are separate choices. Ask first, because a phone set to English does not mean its owner prefers English.
2. **Promise:** what the app does, on one screen.
3. **Choose apps:** social and video apps first, then the rest. Nothing is preselected. Warn that choosing a messaging app can delay urgent messages.
4. **Permissions:** one screen for each (section 11).
5. **Practice:** read one verse aloud to see how unlocking works. Ask for the microphone here.
6. **Prologue:** Chapter 1 as a short story. It can be skipped.
7. **Today:** protection status, place in the journey, today's verses.
8. **Pause:** verse number, Sanskrit, meaning, language switch, microphone, "I can't speak now", Close, Open.
9. **Library:** chapters, then verses, with the language switch. Always open, with no pause.
10. **Settings:** chosen apps, pass length, daily limit, interface language, verse language, "I can't read aloud", text size, theme, share my report, and protection off (until tomorrow, or until I turn it back on).
11. **About:** translators, editions, reviewer, privacy policy.
12. **Finish.**

**Not in version 1:** payments, ads, accounts, sync, AI chat or AI-written text, mood matching, chanting or other audio playback, Sanskrit pronunciation checks, commentary, streaks, points, reminders, widgets, social sharing, website blocking, iOS.

## 8. How blocking works on Android

This is decided. If you think it is wrong, say so in your first reply.

1. **Finding the front app.** Use `UsageStatsManager.queryEvents` about every 500 ms. Events can arrive late, so overlap the queries and ignore repeats. Run only while the screen is on and unlocked. Hold no wake lock.
2. **Staying alive.** Use a foreground service of type `specialUse`. Start it while the app is visible, after a phone restart and after an app update. If Android refuses the start, catch the error, show a "Protection stopped" notice and do not crash. The same applies when the system restarts the service by itself.
3. **Opening the pause.** `PauseActivity` is a normal activity in its own task. It is not exported, stays out of recent apps and closes when it leaves the screen. Ask for "display over other apps" (`SYSTEM_ALERT_WINDOW`) only because Android then lets a background app open a screen.
4. **Who owns the pause.** The state machine owns it. The activity only draws it, so a pause can be reopened where it was.
5. **Time.** Measure passes with `SystemClock.elapsedRealtime()`, so changing the phone's clock cannot extend one. A phone restart clears all passes.
6. **App list.** Declare a `<queries>` filter for launcher apps. Do not request `QUERY_ALL_PACKAGES`.
7. **Calls.** Do not pause while `AudioManager.mode` shows a ringing or active call. If testing shows that a pause can ever cover an incoming WhatsApp call, remove calling apps from the picker.
8. **Battery savers.** vivo, Samsung, OPPO, realme and Xiaomi phones can stop the watcher. Show the steps for the user's brand and open Android's own battery settings page. Do not use `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`. Record when the watcher was last alive, and tell the user plainly if the phone stopped it.
9. **Phones that cannot do this.** Some Android Go phones do not offer "display over other apps". There, offer the library and say that pausing is not available.
10. **Android versions.** Minimum API 26, target API 36. Do not raise the target to 37 until the pause has been tested on Android 17, which has stricter rules about opening screens over other apps.
11. **Known limits.** Picture-in-picture video and cloned apps are not covered in version 1. List them in the README.

## 9. How listening works on Android

1. **Engine for word match.** Use ML Kit GenAI Speech Recognition in Basic mode. It runs on the phone, needs Android 12 (API 31) and lists Hindi and US English. It is still an early release, so keep it behind an interface that can be swapped.
2. **Do not rely on `createOnDeviceSpeechRecognizer()`.** It works on Samsung, is often missing on Xiaomi, and has crashed an app on a OnePlus phone.
3. **Keep it offline.** The library adds `INTERNET` and `ACCESS_NETWORK_STATE` to the manifest. Remove both, and prove on a real phone that recognition and the language download still work.
4. **Language download.** Google's speech service on the phone fetches each language once. Ask the user first, show progress, and use the voice check until it is ready.
5. **Voice check.** Read the microphone in memory, measure the background noise first, then detect speech. Propose the simplest method that passes the test in section 14.
6. **Sound.** Ask for audio focus so that other apps go quiet while listening. With TalkBack on, start listening only after it stops speaking, or the phone will hear itself.
7. **Who may listen.** Only the pause and the practice screen. The watcher never touches the microphone. Listening stops the moment the screen is left.
8. **If word match misses its budget** for a phone or a language, use the voice check there. If it misses on most phones, propose a bundled offline engine such as Vosk, whose small Hindi model is about 45 MB, and ask me first.

## 10. Architecture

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

## 11. Permissions and privacy

**The only permissions allowed:** `PACKAGE_USAGE_STATS`, `SYSTEM_ALERT_WINDOW`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`, `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED` and `RECORD_AUDIO`.

Add a build check that fails if the merged release manifest holds any other permission. The one exception is the `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` that AndroidX adds for itself. This is also why WorkManager stays out: it brings in network and wake-lock permissions.

Before each Android permission page, show one screen that says what it is for, what the app can see or hear, and that the app cannot send anything anywhere. Offer Continue and Not now. The order is usage access, display over other apps, notifications, battery, then the microphone on the practice screen.

**This set of permissions looks like the set spyware asks for.** So the first of these screens says that the app has no internet access, and shows where to check that in Android's settings.

Not now must leave a working app. The library still opens, and Today shows what is missing with one button to fix it. Show the same state if a permission is removed later.

- Crash reports come from Play Console, so no crash SDK is needed.
- **Share my report** opens a plain-text summary that the user reads before sending it. It holds days active, pauses shown, verses read, pauses left early, closed and opened, how each verse was read (word match, voice check, two tries, silent), and how often the phone stopped the watcher. It never names an app or holds anything the microphone heard.
- Let Android's built-in backup keep reading progress and settings, so a new phone does not erase three months of reading. Keep the chosen apps and usage records in separate files that are excluded from backup. Explain this in the privacy policy.

## 12. Content

Use one JSON file per chapter, plus `manifest.json`. For the Hindi and the English text separately, the manifest holds translator, edition, year, permission or public-domain basis, reviewer and review date.

```json
{
  "chapter": 2,
  "verse": 47,
  "sanskrit": "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन ।\nमा कर्मफलहेतुर्भूर्मा ते सङ्गोऽस्त्वकर्मणि ॥",
  "meaningHi": "[Hindi meaning of 2.47]",
  "meaningEn": "[English meaning of 2.47]"
}
```

- Until I supply the text, debug builds use my ten test verses, and placeholders like the ones above for the rest.
- Verses per chapter: 47, 72, 43, 42, 29, 47, 30, 28, 34, 42, 55, 20, 34, 27, 20, 24, 28, 78. That makes 700. Some editions give Chapter 13 a 35th verse. If my files do not match, tell me and do not adjust them.
- Check on every build: verse counts, no gaps or repeats, no empty fields, no Latin letters in the Sanskrit or Hindi, no Devanagari in the English, and normalised Unicode (NFC).
- A release build must fail if any check fails, if a placeholder is left, or if either language has no reviewer or no permission basis.
- The closed test can ship with Chapters 2 and 3 only. Their 115 verses cover 14 days at 8 a day. The library then shows only those chapters.

## 13. Design, language and accessibility

- I own the visual design. For each screen, send a text wireframe with every state, then wait for my Figma frame or my yes.
- The pause has these states to design: ready to listen, listening, words lighting up, nothing heard, too noisy, silent countdown, no microphone, and Open available.
- Every colour, type size and spacing value lives in `designsystem`, named as in my Figma file. None appear in feature code.
- The interface uses everyday spoken Hindi, not formal Hindi. Give me every string in one Hindi and English table to check.
- Bundle a Devanagari font with an open licence, such as Noto Serif Devanagari, because system fonts differ by phone brand. Check that marks above and below the letters never clip.
- A typical meaning is about 26 words, but a few pass 70. Test the pause with the longest verse at the largest text size. Long text scrolls, while the microphone, "I can't speak now", Close and Open stay visible.
- Tag Sanskrit as `sa`, Hindi as `hi` and English as `en`, so TalkBack picks the right voice.
- Support TalkBack, 200% text, 48 dp touch targets, 4.5:1 contrast and reduced motion. TalkBack announces when Open becomes available. Never show progress by colour alone.
- Support light and dark themes, gesture and button navigation, content behind the system bars, tablets and foldables.
- Use no pictures of deities and no AI-made art unless I supply them.

## 14. Performance budgets

Measure release builds on a real phone with about 4 GB of memory.

| What | Budget | How to prove it |
|---|---|---|
| Pause appears after a chosen app opens | Under 1 second, 19 times out of 20 | 50 timed opens |
| Proper readings that unlock on the first try | At least 9 in 10, for Hindi and English separately | 10 people in India read 10 verses each. Half are read with a fan or traffic running, and some quietly |
| A different verse read aloud that unlocks by word match | Fewer than 1 in 20 | The same people |
| Open switches on after enough has been heard | Under 1 second | Timings from the same test. No voice is recorded |
| App start to first screen | Under 1 second | Macrobenchmark |
| Battery | Under 2% a day, with no wake locks | Android battery settings after a full day |
| Memory with only the watcher running | Under 100 MB | `adb shell dumpsys meminfo` |
| Download size | Under 10 MB | Play Console |
| Crashes users notice | Aim for 0.1% of daily users. Google's limit is 1.09% | Android vitals |
| Freezes users notice | Aim for 0.1% of daily users. Google's limit is 0.47% | Android vitals |

Use R8 full mode, resource shrinking and a Baseline Profile. Check 16 KB page alignment for any native library. Optimise only what a measurement shows is slow. If memory goes over budget, propose a separate process for the watcher and ask me first.

## 15. Ready for Google Play

Draft these in `docs/play/`, in plain language, for me to review:

- Data safety answers. The goal is no data collected and none shared. Google does not count data handled only on the phone as collected. Check what the speech library itself reports to Google before I sign this.
- The foreground service declaration, with a script for its demo video.
- The privacy policy, with a section on the microphone.
- The store listing in Hindi and English, and the content rating answers. The target audience is 13 and over.
- A release checklist: signed `.aab`, Play App Signing, a backed-up upload key, the version number and a staged rollout.

A personal developer account opened after 13 November 2023 needs a closed test with at least 12 testers, opted in for 14 days in a row, before it can publish. Internal testing does not count. I will recruit about 20 people.

The name, icon and listing must not resemble BibleScroll or any other app.

## 16. Milestones

| # | Build | Gate: continue only when |
|---|---|---|
| 0 | Your first reply (section 4) | I say yes |
| 1 | **The risky parts.** One chosen app, a plain pause screen and a plain listening test | Both tests below pass on three phone brands |
| 2 | **The logic.** Both state machines, the word matcher and their tests | 10,000 seeded runs hold the rules below |
| 3 | **The pause**, in my design, read aloud and silently, with my ten test verses | I use it for two days without a bug |
| 4 | Onboarding, permissions, practice, Today, Settings | Someone new sets it up in under 3 minutes without help |
| 5 | Library, prologue, finish, both languages, accessibility | Every screen passes section 13 |
| 6 | Real text for Chapters 2 and 3, in Hindi and English | Every content check passes |
| 7 | Release build and closed test | 12 or more testers stay for 14 days, at least half still read daily on day 14, and most unlocks are read aloud |
| 8 | All chapters, fixes and production | Section 15 is complete and Google's pre-launch report shows no crashes |

Use at least three of vivo, Samsung, OPPO or realme, and Xiaomi for Milestone 1. Install from Android Studio or Play's internal testing, because Android can block these permissions for app files sent by message.

**Milestone 1 blocking test:**

- The pause opens in under 1 second.
- It still works after a phone restart, and after a night with battery saver on.
- Google Pay, PhonePe, Paytm, BHIM and one bank app open and pay normally.
- An incoming WhatsApp call rings and can be answered normally.

**Milestone 1 listening test:**

- My ten test verses in each language meet the reading budgets in section 14, by word match or by voice check.
- Reading works in airplane mode once the language is downloaded.
- The microphone indicator goes off the moment the screen is left.

If blocking fails, or no way of listening passes, stop. Tell me what failed and what the options are. Do not switch to `AccessibilityService` or to online speech recognition.

**Milestone 2 rules.** The simulation uses one seed per run and throws in random app kills, phone restarts, calls, day changes, language switches, misheard words and a refused microphone. These must always hold:

- New verses count in order. None is skipped or counted twice.
- No day counts more new verses than the daily limit.
- Open never works before the verse has been read in one of the ways in section 6.
- Every verse can be finished by word match, by voice check and silently. Nothing dead-ends.
- A verse left early is the next new verse shown.
- No pause appears with protection off, during a call or with a valid pass.
- With protection on and no call, a chosen app never stays in front without a pass for longer than one tick.
- Listening is never on outside the pause and the practice screen.

**If Milestone 7 misses its gate,** we change the product before adding anything. If most unlocks are silent, reading aloud is not working as the standard, and we rethink it.

## 17. What "done" means

A milestone is done when:

- the tests pass and you have shown me the output
- it survives Android stopping the app halfway, with "Don't keep activities" switched on
- both languages, both themes and the largest text size work
- no unused code, half-built code or `TODO` is left in it
- the README, `CLAUDE.md` and decision notes match the code

## 18. Pages to check before relying on a rule

Checked on 25 December 2026. Google changes these several times a year.

- [Target API level](https://developer.android.com/google/play/requirements/target-sdk)
- [Closed testing for new personal accounts](https://support.google.com/googleplay/android-developer/answer/14151465)
- [Foreground service declaration](https://support.google.com/googleplay/android-developer/answer/13392821)
- [Data safety form](https://support.google.com/googleplay/android-developer/answer/10787469)
- [Starting a foreground service from the background](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start)
- [Opening a screen from the background](https://developer.android.com/guide/components/activities/background-starts)
- [ML Kit speech recognition](https://developers.google.com/ml-kit/genai/speech-recognition/android)
- [Android vitals limits](https://developer.android.com/google/play/vitals)
- [Spam and copycat apps](https://support.google.com/googleplay/android-developer/answer/9899034)
- [Accessibility API policy, the route we are not using](https://support.google.com/googleplay/android-developer/answer/10964491)
- [Report of UPI apps blocking accessibility services](https://github.com/celzero/rethink-app/issues/2861)
- [Report of speech recognition missing on Xiaomi phones](https://github.com/Funput/Funput/pull/532)
