# 0003: The pause stops other sound

Suhail decided this on 25 December 2026, after the first test on a Galaxy M32.

## What went wrong

A YouTube video was playing when the 15 minutes ended. As the pause came up, YouTube shrank the video into a small window (picture-in-picture). The video played on over the pause, and over the home screen after Close. The window covered the Close button, and rule 6 says that Close works at every moment.

## What the pause does now

Android lets apps take turns with sound. The pause uses that, and it needs no new permission.

| Moment | Other sound |
|---|---|
| Just before the pause opens | Asked to stop. If something is playing, the pause waits 0.15 seconds, so the video has stopped before it is covered |
| Open | Goes on by itself |
| Close, Back, Home or the screen going off | Stays stopped until someone presses play |
| A call | Goes on after the call, unless a pause is due |

On the M32, YouTube stopped 0.02 seconds after it was asked. In 7 of 7 tries with a playing video no small window appeared. Open went back to YouTube all 4 times it was tapped.

## What it cannot do

- **It stops all sound, not only the chosen app's.** Android does not say which app is playing. Someone who listens to music and opens Instagram hears it stop at the pause. After Open it goes on. After Close it stays stopped.
- **A stopped video can still shrink into a small window.** Shortly after someone returns to YouTube, Android may do this by itself. We saw it in 4 of 32 quick openings, and a longer wait did not help.
- **Android can be asked to keep small windows off our buttons.** We ask, but this Samsung (Android 13) ignores it. Such a window lands at the bottom right, so Close is on the left and Open on the right. The real pause design needs the same order.
- An app that ignores Android's turn-taking plays on.

## Not tried yet

The screen going off during a pause, a WhatsApp call with this version, other video apps, and other phone brands.
