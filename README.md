# COMPX202 Assignment Two — Whack-a-Mole

An Android implementation of the classic Whack-a-Mole arcade game, built to the
specification in *COMPX202/Y05853 Assignment Two: Android, UML, and Design Patterns*
(activities, layouts, UML class diagram and state diagram all follow the appendices).

A 3x3 grid of mole holes is shown for 30 seconds. A mole pops up in a random hole every
~700 ms and disappears if it is not tapped. Each tap on a mole scores one point. When the
countdown finishes the player enters a name, chooses an avatar colour, and the result is
added to a top-five leaderboard.

## Screenshots (Pixel 6, API 35)

| MainActivity | GameActivity |
|---|---|
| ![Main](docs/screenshots/01_main.png) | ![Game](docs/screenshots/02_game.png) |

| PlayerActivity | LeaderboardActivity |
|---|---|
| ![Player](docs/screenshots/03_player.png) | ![Leaderboard](docs/screenshots/04_leaderboard.png) |

## Building and running

Requirements: Android Studio (or a JDK 17 + Android SDK), SDK platform 35.

```
git clone <repository-url>
cd <StudentID>-AssignmentTwo
./gradlew assembleDebug            # Windows: gradlew.bat assembleDebug
```

Then either open the project in Android Studio and press **Run**, or install the APK:

```
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.example.whackamole/.MainActivity
```

* `minSdk 24`, `targetSdk 35`, `compileSdk 35`, Java 17.
* No third-party libraries beyond AndroidX AppCompat / Material / ConstraintLayout.

## Activity flow (Appendix C — UML state diagram)

```
Application launched ──► MainActivity ──"Play Game"──► GameActivity
                              ▲                            │ countdown finishes
                              │ back                       ▼
                              │                       PlayerActivity
                              │                            │ "Submit"
                              └──── back ──────── LeaderboardActivity
```

`GameActivity` and `PlayerActivity` declare `android:noHistory="true"`, so a finished
game and the result screen are removed from the back stack. Back from
`LeaderboardActivity` therefore returns straight to `MainActivity`, exactly as drawn in
the state diagram.

## Project structure

```
app/src/main/java/com/example/whackamole/
├── MainActivity.java           menu: Play Game / Leaderboard
├── GameActivity.java           builds the nine ImageViews and owns one GameLogic
├── PlayerActivity.java         score, name entry, avatar choice, submit
├── LeaderboardActivity.java    binds the five result rows to the Leaderboard
├── GameLogic.java              mole loop, countdown, score, end-of-game transition
├── Mole.java                   one hole: index, ImageView, visible state
├── Player.java                 one result: name, avatar drawable, score
└── Leaderboard.java            singleton holding the sorted top five

app/src/main/res/layout/
├── activity_main.xml           LinearLayout + two ConstraintLayouts (weights 8 : 2 : 2)
├── activity_game.xml           header (weight 1) + three hole rows (weight 1 each)
├── activity_player.xml         banner, score, name field, RadioGroup, Submit
└── activity_leaderboard.xml    banner, title, five result rows
```

## Mapping to the UML class diagram (Appendix D)

| UML element | Implementation |
|---|---|
| `MainActivity.onCreate / onClickPlay / onClickLeaderboard` | `MainActivity` — the `onClick` attribute of a view requires a `View` parameter, so the handlers are `onClickPlay(View)` / `onClickLeaderboard(View)` |
| `GameActivity - gameLogic : GameLogic` | one `GameLogic` field created in `onCreate` with the nine hole views |
| `GameLogic` attributes | `MOLE_DISPLAY_TIME`, `GAME_DURATION`, `currentScore`, `timeRemaining`, `currentMoleIndex`, `moleHandler`, `moleRunnable`, `gameTimer`, `random`, `moles`, `scoreText`, `timerText`, `isGameRunning`, `context` |
| `GameLogic.startGame / startTimer / startMoleLoop / stopMoleLoop / showMole / hideMole / updateScoreText` | public methods with the same names |
| `Mole` (0..9) | `index`, `imageView`, `isVisible`, `getIndex`, `getImageView`, `isVisible`, `setVisible` |
| `Player` | `playerName`, `playerAvatar`, `playerScore` + getters |
| `Leaderboard` (singleton) | `leaderboardInstance`, `leaderboard`, `MAX_LEADERBOARD_SIZE`, `getInstance`, `updateLeaderboard`, `getLeaderboard` |
| `PlayerActivity - leaderboardInstance : Leaderboard` | obtained from `Leaderboard.getInstance()` |

Two deliberate, documented differences from the class diagram:

* `Leaderboard()` is **private** (the diagram shows it public) so that the singleton can
  only be reached through `getInstance()`; both activities then share one list.
* `GameLogic` also has a few private helpers (`nextMoleIndex`, `onMoleTapped`, `endGame`)
  and an `isMoleUp` flag used by the mole loop. They are private, so the public API of the
  class still matches the diagram.

Other small, purely visual adjustments (the widget tree, ids and weights are otherwise as
drawn):

* `activity_player.xml`: the name/heading container uses `android:layout_weight="2"`
  instead of `1`; at weight `1` on a 1080x2400 screen the "Avatar Colour" heading was
  clipped by the next container.
* `activity_leaderboard.xml`: each result row has `android:minHeight="42dp"` so the
  `match_parent` avatar is drawn as a square, as in the reference screenshot.

## Design notes

* **Mole loop — `Handler`, not `Thread`/`Timer`.** `moleRunnable` re-posts itself with
  `moleHandler.postDelayed(...)`, which schedules work on the UI thread without blocking
  the app (Appendix E, snippet 1). The loop alternates "mole up" (700 ms) and "mole
  down" (250 ms) so the player actually has to react, and it never picks the same hole
  twice in a row.
* **Countdown — `CountDownTimer`.** `startTimer()` runs one 30 s `CountDownTimer` ticking
  every second; `onFinish()` calls `endGame()`, which stops the mole loop and starts
  `PlayerActivity` with the score in an Intent extra (Appendix E, snippet 2).
* **Scoring.** The nine hole `ImageView`s get their click listeners from `GameLogic`; a
  tap only scores if the tapped hole is the hole that currently holds a visible mole, so
  tapping empty holes or double-tapping cannot inflate the score.
* **Leaderboard — singleton + sorting.** `updateLeaderboard()` adds the new result, sorts
  descending by score and trims the list to `MAX_LEADERBOARD_SIZE` (5). Empty rows are set
  to `GONE` by `LeaderboardActivity`.
* **Lifecycle.** `GameActivity.onDestroy()` calls `stopMoleLoop()` so no handler callback
  or timer survives the activity; `endGame()` is guarded by `isGameRunning` so a stopped
  game never navigates.
* **Theme.** Material 3 (`#6750A4` purple) with no action bar, purple status bar and a
  white navigation bar. Because `targetSdk 35` forces edge-to-edge on Android 15, the
  theme opts out of edge-to-edge so the bottom row of holes is not hidden by the
  navigation bar.

## Not implemented

The optional bonus challenge (`ListView` + custom `ArrayAdapter` leaderboard) is not
implemented; the leaderboard uses the five `LinearLayout` rows required by Appendix A.

## Commit history

The work is committed in the order it was built, one commit per major addition:
project skeleton → assets → MainActivity → GameActivity layout → Mole/GameLogic →
Player/Leaderboard model → PlayerActivity → LeaderboardActivity → fixes diagnosed while
testing on the emulator → README.
