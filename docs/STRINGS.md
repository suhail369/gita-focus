# Every text in the app

Hindi is a first draft in everyday language. Suhail checks it before a reader sees it.

- `%1$s` stands for an app name or a time, and `%1$d` for a number. Hindi may need them in another order.
- Two versions with a slash between them are for one and for more than one.
- To change a text, open `features/src/main/res/values/strings.xml` for English or `values-hi/strings.xml` for Hindi, and change it here too. A test fails when the two differ.

## The pause

| Name | English | Hindi |
|---|---|---|
| `pause_app_opened` | You opened %1$s | आपने %1$s खोला |
| `pause_verse_language` | Verse language | श्लोक की भाषा |
| `pause_verse_place` | Verse %1$d.%2$d, number %3$d of %4$d | श्लोक %1$d.%2$d, %4$d में से %3$dवाँ |
| `pause_read_aloud` | Read this aloud | इसे बोलकर पढ़ें |
| `pause_read_silently` | Read this silently | इसे मन में पढ़ें |
| `pause_verse_read` | Verse read | श्लोक पढ़ लिया |
| `pause_tap_and_read_hindi` | Tap, then read the Hindi words | टैप करें, फिर हिंदी शब्द पढ़ें |
| `pause_tap_and_read_english` | Tap, then read the English words | टैप करें, फिर अंग्रेज़ी शब्द पढ़ें |
| `pause_listening` | Listening | सुन रहे हैं |
| `pause_hearing_you` | Hearing you. Keep going | सुन रहे हैं। पढ़ते रहें |
| `pause_nothing_heard` | I heard nothing. Hold the phone closer, then tap again | कुछ सुनाई नहीं दिया। फ़ोन पास लाएँ, फिर टैप करें |
| `pause_too_noisy` | It is loud here. Move closer and tap again, or read silently | यहाँ शोर है। फ़ोन पास लाकर फिर टैप करें, या मन में पढ़ें |
| `pause_once_more` | Tap, then read it once more | टैप करें, फिर एक बार और पढ़ें |
| `pause_seconds_left` | Seconds until you can open | इतने सेकंड बाद खोल सकते हैं |
| `pause_microphone_off` | The microphone is off. You can open in %1$d second / The microphone is off. You can open in %1$d seconds | माइक बंद है। %1$d सेकंड बाद खोल सकते हैं / माइक बंद है। %1$d सेकंड बाद खोल सकते हैं |
| `pause_open_or_leave` | Open %1$s for %2$d minutes, or leave it closed | %1$s को %2$d मिनट के लिए खोलें, या बंद रहने दें |
| `pause_cannot_speak` | I can’t speak now | अभी बोलना मुमकिन नहीं |
| `pause_silently` | Read silently | मन में पढ़ें |
| `pause_aloud_instead` | Read aloud instead | बोलकर पढ़ें |
| `pause_turn_microphone_on` | Turn the microphone on | माइक चालू करें |
| `pause_start_listening` | Start listening | सुनना शुरू करें |
| `pause_stop_listening` | Stop listening | सुनना बंद करें |
| `pause_close` | Close | बंद करें |
| `pause_open` | Open | खोलें |

## The test screen, only until Milestone 4

| Name | English | Hindi |
|---|---|---|
| `test_title` | Pause test | पॉज़ टेस्ट |
| `test_protection` | Protection | सुरक्षा |
| `test_protection_on` | On. | चालू है। |
| `test_protection_off` | Off. | बंद है। |
| `test_protection_stopped` | Protection stopped. | सुरक्षा रुक गई। |
| `test_last_seen` | Last seen working %1$s. | पिछली बार चलती दिखी: %1$s। |
| `test_times_stopped` | Stopped by the phone %1$d time. / Stopped by the phone %1$d times. | फ़ोन ने इसे %1$d बार रोका। / फ़ोन ने इसे %1$d बार रोका। |
| `test_switch_missing` | A switch below is off, so no pause can open. | नीचे एक स्विच बंद है, इसलिए पॉज़ स्क्रीन नहीं खुल सकती। |
| `test_blocked` | This phone blocked the pause. | इस फ़ोन ने पॉज़ स्क्रीन को खुलने नहीं दिया। |
| `test_check_pop_ups` | Check Background pop-ups. | बैकग्राउंड पॉप-अप देखें। |
| `test_app_to_pause` | App to pause | किस ऐप से पहले पॉज़ आए |
| `test_usage_access` | Usage access | ऐप के इस्तेमाल से जुड़ा डेटा |
| `test_display_over_apps` | Display over other apps | दूसरे ऐप्लिकेशन के ऊपर दिखाएं |
| `test_notifications` | Notifications | सूचनाएं |
| `test_battery` | Battery | बैटरी |
| `test_battery_text` | Let this app run without limits. | इस ऐप को बिना रोक-टोक चलने दें। |
| `test_pop_ups` | Background pop-ups | बैकग्राउंड पॉप-अप |
| `test_pop_ups_text` | This phone has its own switch for them. | इस फ़ोन में इनका अलग स्विच है। |
| `test_on` | On | चालू है |
| `test_off` | Off | बंद है |
| `test_open_settings` | Open settings | सेटिंग खोलें |
| `test_open_app_info` | Open app info | ऐप की जानकारी |
| `test_allow` | Allow | अनुमति दें |
| `test_words_hindi` | Hindi words light up | हिंदी शब्दों का चमकना |
| `test_words_english` | English words light up | अंग्रेज़ी शब्दों का चमकना |
| `test_words_ready` | Ready. Works without internet. | तैयार है। बिना इंटरनेट के चलता है। |
| `test_words_missing` | Google’s speech service on this phone has to fetch this language once. | इस फ़ोन पर Google की स्पीच सेवा को यह भाषा एक बार डाउनलोड करनी होगी। |
| `test_words_coming` | Downloading. | डाउनलोड हो रहा है। |
| `test_words_percent` | Downloading, %1$d%%. | डाउनलोड हो रहा है, %1$d%%। |
| `test_words_impossible` | Not possible on this phone. Hearing your voice is enough here. | इस फ़ोन पर मुमकिन नहीं। यहाँ आपकी आवाज़ सुनाई देना काफ़ी है। |
| `test_words_failed` | The download did not work. | डाउनलोड नहीं हो पाया। |
| `test_download` | Download | डाउनलोड करें |
| `test_timed_opens` | Timed opens | पॉज़ खुलने का समय |
| `test_openings` | %1$d of %2$d under 1 second, slowest %3$.1f s. | %2$d में से %1$d बार 1 सेकंड से कम, सबसे धीमा %3$.1f सेकंड। |
| `test_openings_goal` | The goal is 50 opens, with 19 in 20 under 1 second. | लक्ष्य: 50 बार खोलना, जिसमें 20 में से 19 बार 1 सेकंड से कम लगे। |
| `test_openings_passed` | Goal reached. | लक्ष्य पूरा हुआ। |
| `test_start_again` | Start again | फिर से शुरू करें |
