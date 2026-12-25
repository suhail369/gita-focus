# Milestone 1: blocking test

Section 16 of the brief says what has to pass, on at least three phone brands. If any row fails on any brand, we stop and look at the options.

| Phone | Android | Memory | Status |
|---|---|---|---|
| Samsung Galaxy M32 (SM-M325F) | 13, One UI 5.1, security patch May 2025 | 4 GB | Test app installed on 25 December 2026. Tests below |
| vivo, or iQOO | | | No phone yet |
| Xiaomi, Redmi or POCO, or else OPPO or realme | | | No phone yet |

Write what you saw in the last column. "OK" is enough when it matches. When it does not, write what happened instead.

## Samsung Galaxy M32

The names in steps 1 to 4, and the pages from **Background usage limits** on, were read from this phone. The phone locked before the others could be checked: **Battery and device care**, **Developer options**, **Don't keep activities** and **Auto rotate** are Samsung's usual names. If one differs, write down what your phone says.

### A. Set up, about 3 minutes

| # | Do this | What should happen | What happened |
|---|---|---|---|
| 1 | Open **Pause test**. Beside "Usage access", tap **Open settings**. Turn on **Allow usage tracking**. Go back | "Usage access" says On | OK. The phone reports it on |
| 2 | Beside "Display over other apps", tap **Open settings**. Samsung calls this page **Appear on top**. Turn on **Pause test**. Go back | "Display over other apps" says On | OK. The phone reports it on |
| 3 | Beside "Notifications", tap **Allow**, then **Allow** again | "Notifications" says On | OK. The phone reports it on |
| 4 | Leave the app. Hold the **Pause test** icon, tap **App info** (the "i"), then **Battery**, then **Unrestricted**. Do not use the Battery button inside the app. On this phone it opens a list that does not show our app | "Unrestricted" is selected | OK, Unrestricted. The phone saved it only when the page was left. Before that, the Battery button inside the app was tapped three times and led to the wrong list |
| 5 | Open the phone's Settings, **Battery and device care**, **Battery**, **Background usage limits**, **Never auto sleeping apps**. Add **Pause test** | "Pause test" is in the list | Not possible. The list to add from does not offer Pause test, probably because it is Unrestricted already. Android counts it among the apps it never puts to sleep, and it is in neither of Samsung's two sleeping lists |
| 6 | Back in **Pause test**, choose **Instagram** and turn on **Protection** | It says "On." and a notice says "Protection is on" | OK |

### B. First look, about 2 minutes

Do not tap Open yet. It lets the chosen app stay open for 15 minutes, and part C needs the pause.

Done on 25 December 2026, read from the phone's log. The first try was with Instagram: the pause came after 0.7 s, Open was tapped, and Instagram then stayed open for its 15 minutes as intended. The steps were repeated with YouTube.

| # | Do this | What should happen | What happened |
|---|---|---|---|
| 7 | Go to the home screen and tap Instagram | "You opened Instagram." covers the screen within about a second | OK with YouTube. In front after 0.6 s |
| 8 | Tap **Close** | The home screen. Instagram does not flash up | OK with YouTube. The log shows home first, and YouTube never in front again |
| 9 | Tap Instagram again, then swipe back | The home screen. Instagram does not flash up | OK with YouTube. In front after 0.5 s, then home, and YouTube never in front again |
| 10 | Tap Instagram again, swipe up to go home, then tap Instagram once more | The pause appears again | OK with YouTube. In front after 0.3 s, and again after 0.6 s |

### C. 50 timed opens, about 3 minutes

Claude runs this from the Mac. Keep the phone plugged in and unlocked, and do not touch it. This phone locks after 30 seconds without a touch, so the command presses Home each time, which counts as one. It uses YouTube, which has to be the chosen app. Every second open starts YouTube from nothing.

| # | Do this | What should happen | What happened |
|---|---|---|---|
| 11 | In **Pause test**, choose **YouTube**. Beside "Timed opens", tap **Start again**. Then tell Claude to start | "Timed opens" shows at least 48 of 50 under 1 second, and "Goal reached." | OK with YouTube. 50 of 50 under 1 second, slowest 0.8 s, "Goal reached." No open without a pause, no crash. Counted from the launch instead of from the app being in front: 50 launches, middle 0.66 s, slowest 0.8 s, 50 under 1 second |

```bash
for i in $(seq 50); do [ $((i % 2)) = 0 ] && adb shell am force-stop com.google.android.youtube; adb shell monkey -p com.google.android.youtube -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1; sleep 2; adb shell input keyevent KEYCODE_HOME; sleep 0.5; done
```

### D. Going on to the app, about 17 minutes

| # | Do this | What should happen | What happened |
|---|---|---|---|
| 12 | In **Pause test**, choose **YouTube**. Go home, tap YouTube, then tap **Open** | YouTube opens and stays | OK. Opened at 15:38:12 during the call test, and YouTube stayed |
| 13 | Go home and tap YouTube again | No pause | OK. No pause at 15:40:43, and none in the 12 minutes YouTube then stayed in front |
| 14 | Keep watching YouTube until 15 minutes have passed since you tapped Open | The pause appears by itself | OK. The pause came at 15:53:12, 15 minutes after Open. The video then went on in a small floating window, which is fixed now. See "Found while testing" |

### E. Turning the phone, and strict memory, about 3 minutes

| # | Do this | What should happen | What happened |
|---|---|---|---|
| 15 | In **Pause test**, choose **Instagram**. Turn on Auto rotate. Open Instagram and turn the phone sideways while the pause shows | The pause stays and turns with the phone | OK with YouTube. The pause turned sideways and back and stayed in front. Close and Open were both free, next to a small window with a stopped video |
| 16 | In Settings, **Developer options**, turn on **Don't keep activities**. Repeat steps 7 to 10 | The same results as before | OK with YouTube. In front after 0.97, 0.73, 0.70 and 0.62 s. Close, swiping back and going home led to the home screen, and YouTube was never in front again. Open went back to YouTube, with no second pause. No crash |
| 17 | Turn **Don't keep activities** off again | It is off | OK, it is off |

### F. Restart, about 3 minutes

| # | Do this | What should happen | What happened |
|---|---|---|---|
| 18 | Restart the phone and unlock it. Do not open **Pause test**. Wait one minute, then tap Instagram | The pause appears | OK with YouTube. Protection started by itself 50 seconds after unlocking. The pause was in front 0.6 s after YouTube. Pause test was not opened, and nothing crashed |

### G. WhatsApp calls, about 5 minutes

You need a second person or phone to call you on WhatsApp.

First try on 25 December 2026: six WhatsApp calls came in with protection on and YouTube chosen. Five were answered and none was covered by a pause. All of them came while the home screen was showing, so they do not count for steps 19 to 22. A second round, with the Mac opening the right screen before each call, gave the results in the table. The phone does report "ringing" the moment a WhatsApp call comes in, and our app holds the pause back on that signal.

| # | Do this | What should happen | What happened |
|---|---|---|---|
| 19 | Open Instagram so the pause shows. Receive a WhatsApp call | It rings, you see it, and you can answer | OK with YouTube. The pause left the screen 0.1 s after the ringing began. Answered after 7 s. When the call ended, the pause came back over YouTube after 0.5 s |
| 20 | Open Instagram, tap **Open**, and receive a call while Instagram shows | It rings, you see it, and you can answer | OK with YouTube. Answered, and YouTube came back afterwards. No pause |
| 21 | In **Pause test**, choose **WhatsApp**. Go home and receive a call | It rings, you can answer, and no pause covers the call | OK. Answered, and no pause during or after the call |
| 22 | Lock the phone and receive a call, with WhatsApp still chosen | It rings, you can answer, and no pause covers the call | Still open. The phone had been unlocked by fingerprint 3 s before the call, so this call came to the home screen. It was answered and no pause appeared |

### H. One night with battery saver

| # | Do this | What should happen | What happened |
|---|---|---|---|
| 23 | In the evening, choose **Instagram** in **Pause test**. Write down the number in "Stopped by the phone" | You have a number | YouTube chosen. "Stopped by the phone 0 times" at 16:43 on 25 December 2026 |
| 24 | Turn on **Power saving** in the phone's Battery page. Unplug the phone and leave it overnight | | |
| 25 | In the morning, tap the chosen app **before** you open **Pause test**. Opening our app would start a stopped watcher again and hide a failure | The pause appears | |
| 26 | Now open **Pause test** | "Stopped by the phone" shows the same number as last night | |
| 27 | Turn **Power saving** off | It is off | |

### I. Payment apps, waiting

Google Pay, PhonePe, Paytm and BHIM are not on this phone, so this part cannot be done here yet. It fits best on a phone where you already pay with them. You make every payment yourself.

| # | Do this | What should happen | What happened |
|---|---|---|---|
| 28 | With protection on, open Google Pay, PhonePe, Paytm, BHIM and one bank app, one at a time. Make a small payment in each | Each works as usual, with no warning and no pause | |
| 29 | Tap **Open** on a pause and stay in that app. When the 15 minutes end, switch to a payment app at that moment. Try five times | The pause never stays over the payment app | |

### J. The pause in the new design, about 8 minutes

Only after the night test is written down, because installing a new version starts the watcher again. From this version on, Open works only once the verse is read. The verse is the example from the brief, and its meaning is still a placeholder.

| # | Do this | What should happen | What happened |
|---|---|---|---|
| 30 | In **Pause test**, look at "Hindi words light up" and "English words light up". If there is a **Download** button, tap it on Wi-Fi | It counts up and ends with "Ready" | |
| 31 | Open YouTube. Tap **Open** at once | Nothing happens. The verse has not been read | |
| 32 | Tap the blue microphone. Allow it with **While using the app** | It turns yellow and says "Listening" | |
| 33 | Read the English words aloud | The words light up, or it says "Hearing you". Then **Open** turns black | |
| 34 | Open YouTube again after the 15 minutes, or choose another app. Tap the microphone and say nothing | After 6 seconds it says "I heard nothing" | |
| 35 | Tap the microphone, then go home | Android's green microphone sign at the top goes off at once | |
| 36 | On a pause, tap **I can't speak now** and wait | The seconds count down, then **Open** turns black | |
| 37 | Turn on airplane mode and repeat step 33 | The same as with internet | |
| 38 | Turn on **TalkBack**, open a pause and tap the microphone twice | It listens only after TalkBack stops speaking | |

### When you are finished

Turn **Protection** off in **Pause test**. Check that **Don't keep activities** and **Power saving** are off. You can turn off **USB debugging** in Developer options too.

## Found while testing

- **The Battery button opens the wrong place on this Samsung.** It shows "Apps not optimised (0)", without our app in it. The app info page leads to the right switch. To be fixed in the app.
- **The test screen does not say that a 15-minute wait is running.** After Open, the chosen app shows no pause for 15 minutes, which looks like a fault to someone testing.
- **A playing video escaped the pause. Fixed.** YouTube shrank the video into a small window that played on over the pause and covered Close. Now the pause stops the video before it opens, Open lets it go on, and Close leaves it stopped. In 7 of 7 tries with a playing video no small window appeared. [Note 0003](decisions/0003-the-pause-stops-other-sound.md) has the limits. The app was changed after steps 7 to 22, so 8 openings were timed again: slowest 0.49 s.
- **Play Protect can ask about our app.** After several installs in a row, Google Play Protect put a question on the screen, and the installation waited until it was gone. Testers who get the app outside Google Play may see it too.
- **Samsung's "Never auto sleeping apps" did not offer our app once it was Unrestricted.** So setup on Samsung phones may need one battery step, not two. The overnight test shows whether that one step is enough.
- **After a restart, nothing is paused for the first 50 seconds or so.** Android tells our app that the phone has started only some time after the unlock, and protection starts within a second of that. The other phones will show whether this differs by brand.
