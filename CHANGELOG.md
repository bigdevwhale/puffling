# Changelog

<!--
Telegram: end each version's section with a hidden block for the StillCraft chat. Start it with a
line "<!-- tg", then 2-4 short lines in Russian for users (what is new, what is fixed), no markdown,
then close it like any HTML comment. The release notes carry it, and the chat bot posts those lines.
-->

## [1.5.0] - 2026-12-30

### Added
- **Affirmations your way (#8).** Choose how many phrases (3, 5, 10 or the whole deck) and the background sound. Swipe the phrases forward and back, or let them turn by themselves every 10, 20 or 30 seconds.
- **The phrases can be read aloud.** The built-in ones are recorded by the same calm voice as the guided steps. Your own phrases are read by the phone's voice. Tap a phrase to hear it again.
- **Guided practices can be shorter or longer.** Pick the minutes before the start; the voice always finishes a step before the next one.

### Fixed
- Today's mix has as many phrases as it says, even without your own or favourite ones: it used to deal three.

<!-- tg
Puffling: слова дня – как вам удобно
Перед началом можно выбрать, сколько будет фраз, и фон: море, дождь, ветер, костёр или тишину. Фразы листаются пальцем в обе стороны или сменяются сами.
Фразы можно слушать: встроенные записаны спокойным голосом, а свои читает голос телефона.
У практик с шагами теперь выбирается длительность.
-->

## [1.4.0] - 2026-12-19

### Added
- **Breathing that grows.** In your own practice a phase lasts fixed seconds or a share of another phase: «out = 2 × in» keeps the out-breath twice the in-breath, while a hold in seconds stays the same. «Growth» makes one phase or the whole round longer or shorter by a step every few rounds, up to a limit; a ladder goes back again. A practice can also end after a set number of rounds. The editor draws how the rounds will go.
- **«Make your own from this one»** on the page of any breathing practice: its phases, growth, family and length, ready to change.
- **Templates** to start your own breathing practice from (or to swap an older one for): plain seconds, out twice the in, a growing round, one phase growing, a ladder, the CO₂ and O₂ tables (set from your longest hold).
- **New practices:** «One to two, ever deeper» (the round grows from 3+6 to 6+12 s), «The ladder» (a box from 4 to 8 s and back), and the apnea tables **CO₂** (the hold stays at half your longest, the rest shrinks from 2:00 to 0:15) and **O₂** (two minutes of rest, the hold grows to four fifths of your longest). The tables ask for your longest hold, can measure it on the spot, and remember it.
- **Rest** – a new phase: breathe as you like between holds. Ten seconds before a hold the rest says «get ready» with a soft bell.
- **«Breathe in»** during a long hold lets it go early; the round goes on and the hold counts as far as it went.
- A growing practice shows the current round under the pet.
- Holds of 30 s and longer in breathing practices count like Wim Hof's: the pet dives, the pufferfish is glad.
- **More pictures.** Every practice has its own picture: in the family lists, on the practice tiles, on the start page, in the «What do you need right now?» sheet and on the home screen. Every course has a banner. The hold test and «My words» have their own pictures, and while you practise the pet sits in a quiet scene of the practice's family: a cliff at dusk, the deep sea, a moonlit lake, a forest, a lantern garden, a starry sky.

### Changed
- The breathing editor is more compact: a phase's kind and the phase it is tied to are picked from a short list, and the two holds are named «hold, full» and «hold, empty».
- «+ Make your own» is always there in a family, even when it already has your own practices.
- «The out-breath slowly grows» is now part of growth: older own practices with it keep growing the same way, as the out-breath growing by half a second about every minute. The long exhale practice grows by rounds too.
- Slow breathing, a long exhale and the box are judged over the whole session, not just the first round, so the sloth, the tortoise and the seal see growing practices right.

<!-- tg
Puffling: дыхание, которое растёт
В своих практиках фазы можно связывать («выдох = 2 × вдох») и растить: одну фазу или весь круг, до предела или лестницей вверх и обратно. Для начала есть шаблоны, а любую дыхательную практику можно взять за основу своей.
У каждой практики и курса теперь своя картинка, а во время практики питомец сидит в тихом пейзаже своей стихии.
Новые практики: «Один к двум, всё глубже», «Лестница», таблицы CO₂ и O₂ по вашей самой долгой задержке – её можно измерить прямо там.
Из долгой задержки можно выйти кнопкой «Вдохнуть», а за 10 секунд до задержки приложение предупредит.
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
