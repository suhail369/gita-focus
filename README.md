# Gita pause

An Android app. When someone opens an app they want to use less, they first read the next verse of the Bhagavad Gita aloud. "Gita pause" is a working title. The real name is chosen in Milestone 7.

The full brief is in [docs/BRIEF.md](docs/BRIEF.md), and later decisions are in [docs/decisions](docs/decisions/). The project is in Milestone 1, the risky parts. Ticked steps in its [plan](docs/superpowers/plans/2026-12-25-milestone-1-risky-parts.md) are done.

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
