# 0002: Finding the front app and opening the pause

Section 8 of the brief decided this. Milestone 1 built it on 25 December 2026. This note says why, and what the first build taught us.

## Why the app looks twice a second

Android does not tell an app like ours that another app came to the front. The one service that does is `AccessibilityService`, which rule 2 forbids. So the watcher reads Android's list of screen changes every 500 ms, and only while the screen is on and unlocked.

Android can add a change to that list late. The watcher therefore reads the last 3 seconds again each time and replays them in order. A change that is read twice does no harm, and a late one lands in its right place.

## Why the pause is a normal screen

A window drawn over another app can stop a payment app from working (rule 3), so the pause is a normal screen. It has a task of its own, so ending it uncovers the chosen app and never one of our screens. We ask for "Display over other apps" only because Android then lets an app in the background open a screen.

**Every request is a pause of its own.** Android can say "this screen was left" after the next pause was already asked for. In the first build that late message ended the new pause. The chosen app flashed up, and one pause took 2.6 seconds. Now a late message can only end the pause it belongs to.

**A pause on its way can be called off.** If the watcher sees another app come to the front before the pause has opened, the pause does not open.

**One gap remains.** Someone can switch to another app in the same split second that the pause opens. Android then puts the pause on top before the other app has come to the front, so that app never enters the list and the watcher cannot know about it. On the emulator this happened in 2 of 26 tries aimed at that moment. The pause then covers the other app, which could be a payment app, until the user taps Close, Back or Open. We know of no permitted way to see it coming. Task 6 tries it with real payment apps.

## What brings a stopped watcher back

| What stopped it | What brings it back | Tried on the emulator |
|---|---|---|
| The phone restarted, or the app was updated | It starts by itself | Yes, both |
| The phone ended our app, for example to free memory | Android starts it again after about 1 second. After several stops in a row Android waits longer each time: 4, 16, then 64 seconds in our test | Yes |
| The phone ended our app and Android refuses to start it again | The "Protection stopped" notice appears. Tapping it starts the watcher | Yes, with a refusal we faked |
| "Force stop" or a battery saver | Nothing, until someone opens the app. The app then starts it and counts one stop | "Force stop" only |

**While Android waits, no pause opens and nothing says so.** Once, when we ended the app again while it was still starting, Android did not try again at all. Opening the app brought it back. We accept this for now, because it takes several stops within a minute or two. Task 6 shows whether real phones do that.

## What only real phones can show

The emulator runs plain Android. It cannot show the extra switches and battery savers of vivo, Samsung, OPPO, realme and Xiaomi, or how payment apps and WhatsApp calls behave. Task 6 of the plan tests those.
