# 0004: Google's speech library, without the internet

**Date:** 25 December 2026. **Status:** built, not yet proven on a real phone.

## What we decided

The app recognises words with ML Kit GenAI Speech Recognition 1.0.0-beta1 in Basic mode, as section 9 of the brief says. It sits behind the interface `WordListener`, so another engine can take its place. The library only passes our sound to Google's own speech app on the phone and hands back the text.

We open the microphone ourselves and give the library a copy of the sound through memory. That way the voice check and the word match judge the same reading.

## What we took out

| The library brings | What we did |
|---|---|
| `INTERNET` and `ACCESS_NETWORK_STATE` | Removed in `app/src/main/AndroidManifest.xml` |
| Three parts that send usage reports to Google (`com.google.android.datatransport`) | Removed in the same file |

`./gradlew check` fails if any of them comes back, for example with an update. On the emulator the library still tries to report, and the log then says that there is nothing to send it with.

## What we learned

- **The release build crashed when listening started.** Our build tools removed a piece that the library looks up by name. The rule in `speech/consumer-rules.pro` keeps it. Tests and debug builds do not show this, so try every update of the library in a release build.
- **The emulator cannot recognise speech.** It answers "not on this phone", with and without internet access. The app then has the voice check.

## What we cannot see or promise

- What Google's own speech app on the phone sends. Our promise stays "this app has no internet access" (note 0001).
- That the library stays as it is. It is a beta, and Google may change it.

## Still to prove on real phones

Hindi and English download without internet access in our app. Text appears while someone is still speaking. Both work in airplane mode. The microphone light goes off the moment the screen is left. Until then, nobody may say that word recognition works.
