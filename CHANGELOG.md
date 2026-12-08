# Changelog

<!--
Telegram: end each version's section with a hidden block for the StillCraft chat. Start it with a
line "<!-- tg", then 2-4 short lines in Russian for users (what is new, what is fixed), no markdown,
then close it like any HTML comment. The release notes carry it, and the chat bot posts those lines.
-->

## [1.3.0] - 2026-12-08

### Added
- **A voice for guided practices (#6):** the body scan and every other guided practice read their steps aloud, so the eyes can stay closed. The built-in steps are recorded by a calm studio voice; your own steps are read by the phone's voice. «Voice» on the start page turns it off.

### Fixed
- **Tapping the pet does something (#7):** it hops at any age; a grown-up pet also goes through its poses, and the line under it says which. A young one is told it will show its poses when grown.

<!-- tg
Puffling 1.3.0
Сканирование тела и другие практики с шагами теперь читаются вслух – можно закрыть глаза. Выключается переключателем «Голос».
Питомец откликается на нажатие: подпрыгивает, а взрослый показывает позы.
-->

## [1.2.2] - 2026-11-29

### Fixed
- **The village from Google Play sees this app:** Lingvale installed from Google Play is signed with Google's key, and the bridge answered only the one from GitHub, so its house stood with "signed differently". Now both are answered.

<!-- tg
Lingvale из Google Play теперь видит это приложение: раньше дом в деревне стоял с пометкой «собран другим ключом».
-->

## [1.2.1] - 2026-11-25

### Fixed
- **The mindfulness bell rang once a day, or late, or not at all,** while the app kept naming the next time. The app never asked for exact alarms, so Android took each bell as a hint: it could move it by up to three quarters of the wait, hold it while the phone lay still, and give an app it thinks is rarely used one such alarm a day. Now the bell settings ask to allow «alarms & reminders» and to keep the battery saver off the app (on Xiaomi: autostart and «No restrictions»). Until that is done, the bell sheet says the bell may come late, and opens the bell settings straight away. (#4)

<!-- tg
Колокольчик звонил раз в день или вовсе молчал, хотя приложение исправно показывало время следующего звонка. Android считал его необязательным и откладывал.
Теперь в настройках колокольчика можно разрешить «будильники и напоминания» и снять экономию батареи, и он будет звонить вовремя. Пока это не сделано, приложение честно предупреждает, что звонок может опоздать.
-->

## [1.2.0] - 2026-11-18

### Added
- **A bell when the hold reaches its target** in Wim Hof practices, to hold with eyes closed. It rings even with breath sounds off. (#2)
- **The breath ball breathes as in SwissZen:** a solid lit sphere that fills the ring on full lungs and shrinks to about a third between breaths, smaller still on empty lungs. The pet breathes inside it, growing and shrinking with it.
- **«Ring now»** in the bell settings, to hear the bell and see its notification at once.
- **A backup in one file:** Settings → More → Backup saves the practices, the diary, own practices and affirmations, the bottles, the pets, the tea house and the settings to a file, and loads them back on another phone. Before loading, the app says what is in the file; loading replaces what is on the phone.
- **Lingvale can move Puffling to another phone:** the village may ask for the same backup file and bring it back, together with the other apps of the family. It asks you before it loads anything.

### Fixed
- **The mindfulness bell was never heard.** It sounded on the media volume, which many keep at zero, and its notification is silent. Now it rings on the notification volume, and buzzes where that volume is down. After an update of the app or a change of the clock the next bell is set again, and the bell is no longer cut short. (#4)
- **The rock garden hung in the air,** and the bonsai and the candles with it: they now stand on the window sill. (#3)

<!-- tg
В настройках появилась резервная копия: практики, дневник, питомцы и чайная сохраняются в один файл и загружаются на другом телефоне.
Lingvale теперь может перенести Puffling на новый телефон вместе с остальными приложениями семейства.
Колокольчик теперь звучит на громкости уведомлений, а не медиа – раньше его часто было просто не слышно. В настройках колокольчика появилась кнопка «Позвонить сейчас» для проверки.
В Вим Хофе звучит сигнал, когда задержка дошла до цели. Шар дыхания сжимается и растёт, как в SwissZen.
Сад камней, бонсай и свечи больше не висят в воздухе, а стоят на подоконнике.
-->

## [1.1.1] - 2026-11-16

### Fixed
- **Practices were not saved.** Pressing «Save» after a practice closed the session before it was written down, so the minutes, the calm for the pets, the shells and the tide were lost. Now the practice is saved first and the result screen opens as it should.

<!-- tg
Исправили важную ошибку: практики не сохранялись после нажатия «Сохранить» – минуты, ракушки и рост питомцев терялись.
Теперь всё засчитывается, а после практики открывается экран итогов.
Практики, сделанные до обновления, к сожалению, вернуть не получится.
-->

## [1.1.0] - 2026-11-16

### Added
- **Lingvale, the village of the pets from all our apps:** Puffling now has a small read-only bridge, so in Lingvale you can build the tea house and its residents move in with their days. The bridge answers only Lingvale signed with our key; it changes nothing and nothing leaves the phone.

<!-- tg
Питомцы Puffling теперь могут жить в Lingvale – общей деревне наших приложений.
В Lingvale для них можно построить чайный домик, и жильцы переедут туда сами вместе со своими днями.
Данные остаются в Puffling: деревня их только читает.
-->

## [1.0.0] - 2026-11-11

The first release of Puffling.

- Paced breathing with the leading pet as the pacer: eight techniques (box, 4-7-8, coherent, physiological sigh, long exhale, triangle, alternate nostril, humming), breath sounds, haptics, and a «phone on your belly» mode that counts real breaths a minute.
- Wim Hof with the SwissZen engine: four levels with hold targets and your own tempo; the hold is a dive, and 16 sea finds fill an aquarium.
- Silent sitting with interval bells, guided practices (body scan, walking, grounding, a cup of tea, candle, noting, listening, the sky, gratitude, loving-kindness) and the «Rough sea» button for hard moments.
- A mindfulness bell at random times of the day that opens three breaths; quiet during calls and in silent mode.
- 120 affirmations in eight themes plus your own, said aloud and heard by the phone; every phrase sails off in a bottle and washes back weeks later.
- A diary of feelings: six families with exact words, strength, causes and text; a mood map in the summary.
- Own practices of every kind; six courses; a breath-hold test.
- 23 pets with abilities and natures, eggs found by how you practise, growth at night; a cliff tea house with the real sky and weather, a weekly tide and 16 things to buy with shells.
- A summary of minutes, what helps (tension before and after), holds, breaths a minute and times of day; seven kinds of share cards; first-visit hints on every screen.

<!-- tg
Puffling – дыхание, тишина и птенец тупика, который дышит вместе с вами: на вдохе надувается, на выдохе сдувается.
Дыхательные практики, Вим Хоф с нырками на глубину, тихое сидение, колокольчик среди дня, аффирмации вслух и дневник чувств.
23 питомца растут ночью, пока спят, а яйца находятся по тому, как вы практикуете.
-->
