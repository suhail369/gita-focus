# 0005: One microphone, two judges

Decided on 25 December 2026, while building the pause.

A phone can judge a reading in two ways: by the words (Google's speech library) or by the voice alone (our own voice check). Two parts of an app cannot reliably use the microphone at once, so the app opens it once and gives the same sound to both.

- **The words decide wherever the phone can recognise them.** Half of the verse, in order, switches Open on.
- **The voice decides everywhere else:** on Android 11 and older, before the language is downloaded, and from the moment the speech library fails, even halfway through a reading. A failure in Google's library can therefore never lock a reader out.
- **The voice check also runs beside the words.** It tells when a reading has ended, whether the room was too loud, and whether a try was honest. Two honest tries count as read.

The sound stays in memory, and both judges drop it as soon as they have heard it. Only the number of matched words and the time a voice was heard leave the `speech` module, together with the words themselves, which the pause compares and forgets.

## Starting values

Nobody has tested these with real readers yet. The listening test may change them.

| Value | Set to | Why |
|---|---|---|
| Nothing heard | 6 seconds without any voice | Long enough to find the first word |
| End of a try | 4 seconds of quiet after a voice | Longer than a breath or a hard word |
| Loud room | Room noise above -40 dB | A normal voice then stands out by less than the voice check needs |
| Longest try | A voice for twice the reading time | A crowd in the background never goes quiet, so the try has to end by itself |
