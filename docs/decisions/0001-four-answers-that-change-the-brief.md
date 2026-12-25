# 0001: Four answers that change the brief

Suhail agreed to these on 25 December 2026, before Milestone 1. The brief stays as Suhail wrote it. Where the two differ, this note wins.

## 1. Google's speech library stays, so the app is for adults

The audience is 18 and over, not 13 and over (section 15). Google's [terms for the library](https://developers.google.com/ml-kit/genai-terms) rule out apps likely to be used by anyone under 18.

The app makes one privacy promise: it has no internet access. That replaces "the app cannot send anything anywhere" on the permission screens (section 11) and the goal of "no data collected and none shared" (section 15). The library [reports its use to Google](https://developers.google.com/ml-kit/android-data-disclosure). Milestone 1 cuts the reporting parts out of our app, but we cannot see what Google's own speech app on the phone sends.

Two things stay open. The library is labelled beta, and the same terms bar preview services from public release, so check again before Milestone 8. What to declare on Google's data safety form is settled in Milestone 7.

## 2. One extra setup step on some brands

Xiaomi and vivo phones, and probably OPPO and realme, have their own switch for opening a screen from the background. With it off, the pause may never appear. Setup gets one extra step, shown only on those brands. The evidence comes from app makers and users, not from the brands, so Milestone 1 checks it on real phones.

## 3. How the app spots a bank

Android has no label for banking apps. The app uses a fixed list that Suhail approves, plus every app that answers UPI payment links. It hides these from the picker and never pauses them. That may also hide WhatsApp and Amazon. The list is needed by Milestone 4.

## 4. What follows 3.43 in the closed test

With only Chapters 2 and 3, the 115 verses run out on day 15 at 8 a day, or on day 8 at 16 a day. The app then starts again at 2.1 and shows no finish screen. In the full book, the finish screen still follows 18.78.
