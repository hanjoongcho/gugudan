**English** | [한국어](README_ko.md) | [Wiki](https://github.com/hanjoongcho/gugudan/wiki/Home-en)

# Times Table

[![GitHub Release](https://img.shields.io/github/v/release/hanjoongcho/gugudan?sort=semver&label=release)](https://github.com/hanjoongcho/gugudan/releases)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](./LICENSE)
[![Wiki](https://img.shields.io/badge/docs-wiki-blue)](https://github.com/hanjoongcho/gugudan/wiki/Home-en)

<img src="screenshots/ic_launcher.png" >

**Times Table** (Korean: 구구단 게임, repository: gugudan) is an offline Android multiplication-table game built with Jetpack Compose, for practicing the 2–9 times tables and, in the challenge range, the 10–19 tables. It offers three game modes (table practice, random quiz, and a 60-second time attack) and four ways to answer (a 2×2, 3×3, or 4×4 choice grid, or a number pad), and shows your score, combo, accuracy, and the times table on a single screen. Correct answers, misses, combo milestones, and new records each play a short sound and vibration, and sound and vibration can be turned off separately on the home and play screens. Missed questions are saved to a wrong-answer notebook and can be solved again in focused practice, and 60-second time-attack results can be registered under a nickname in the on-device Hall of Fame to compete for a top 10 within each practice range and answer-input combination. Finishing table practice or the random quiz with all 10 answers correct also times the run and records it on the fastest-time top 10 of the same Hall of Fame. Every screen is available in Korean and English and follows the device language.

## Documentation

The canonical documents live in this repository under `docs/` and are the single source of truth; the [wiki](https://github.com/hanjoongcho/gugudan/wiki/Home-en) is a reading mirror kept in step with them. This README introduces the app and covers installation and building; the docs under `docs/` go deeper into the rules and the implementation.

| Page | What it covers |
| --- | --- |
| [Game Guide](./docs/game-guide.en.md) | Practice ranges, answer input, game modes, the times table, screen-by-screen usage, the wrong-answer notebook, sound and vibration settings |
| [Scoring, Stars & Ranking](./docs/scoring-stars-and-ranking.en.md) | Score and combo formula, table-mastery star criteria, the 60-second time-attack Hall of Fame, and the fastest 10-question ranking rules |
| [Architecture & Database](./docs/architecture.en.md) | Tech stack, repository and package layout with layer rules, manual DI, Room DB v1→v4 tables and migrations, test strategy, build and CI |
| [Release History](./docs/release-history.en.md) | Release tags, dates, and highlights |

## Download

[![Download APK](https://img.shields.io/badge/Download-APK-FF6B35)](https://github.com/hanjoongcho/gugudan/releases)

- The latest APK is on [GitHub Releases](https://github.com/hanjoongcho/gugudan/releases/latest). The latest release is [v0.12.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.12.0) and the first release is [v0.0.1](https://github.com/hanjoongcho/gugudan/releases/tag/v0.0.1); every release ships an `app-release.apk` file.
- Releases are published as SemVer `v*` tags. Pushing a tag makes GitHub Actions run the unit tests and build a signed release APK, then attach the APK to the GitHub Release automatically.
- The minimum supported version is Android 8.0 (API 26).

## Screenshots

<table>
  <tr>
    <td align="center" width="20%"><img src="./docs/images/en-01-home.png" height="420" alt="Home screen - times table, wrong answers, and Hall of Fame cards with practice range and game mode"></td>
    <td align="center" width="20%"><img src="./docs/images/en-02-wrong-answers.png" height="420" alt="Wrong answers - the questions to review and focused practice"></td>
    <td align="center" width="20%"><img src="./docs/images/en-03-play.png" height="420" alt="Play screen - score, combo, progress, and the number pad"></td>
    <td align="center" width="20%"><img src="./docs/images/en-04-result.png" height="420" alt="Result screen - score, correct, accuracy, max combo, and Table 5 mastered"></td>
    <td align="center" width="20%"><img src="./docs/images/en-05-hall-of-fame.png" height="420" alt="Hall of Fame - 60-second time-attack and fastest-10 top 10s with practice range and answer-input filters"></td>
  </tr>
  <tr>
    <td align="center" width="20%"><b>Home · mode selection</b><br>Practice range and game mode,<br>times table and Hall of Fame</td>
    <td align="center" width="20%"><b>Wrong answers</b><br>Missed questions and<br>focused practice</td>
    <td align="center" width="20%"><b>Play · number pad</b><br>Score, combo, progress<br>and the number pad</td>
    <td align="center" width="20%"><b>Result · table mastery</b><br>Score, accuracy, combo<br>and stars earned</td>
    <td align="center" width="20%"><b>Hall of Fame</b><br>Time attack and fastest time<br>top 10s with filters</td>
  </tr>
</table>

## Features

What follows is a feature summary. Screen-by-screen usage is in the [Game Guide](./docs/game-guide.en.md), and the scoring, star, and ranking rules are in [Scoring, Stars & Ranking](./docs/scoring-stars-and-ranking.en.md).

### Game modes

- **Practice range** — On the home screen, pick either `2~9` (default) or `10~19` (extended) under `Practice range`. Choosing `10~19` switches the table chips to `×10`–`×19`, and table practice, random quiz, and the 60-second time attack all draw from that range. The extended range goes up to `19 × 19 = 361`, and the times table shows `10 × 1` through `19 × 19` as well.
- **Table practice (10 questions)** — Pick the tables you want within the selected range (2–9 or 10–19) and solve 10 questions. Several tables can be selected at once, and at least one table always stays selected. `Select all` picks every table in that range in one tap.
- **Times table (study chart)** — The `Times table` card on the home screen opens the tables of the practice range chosen there (2–9 or 10–19); you can read every expression and answer from `N × 1` to `N × 9` (up to `N × 19` for 10–19) on one screen. Tapping a row highlights it, and the `Practice this table` button below starts 10 questions for that table with the answer-input mode you already chose.
- **Random quiz (10 questions)** — 10 questions are drawn at random from the whole selected range (2–9 or 10–19).
- **60-second time attack** — Questions keep coming for 60 seconds within the selected range, and the time badge turns red once 10 seconds or less remain. The best score is stored in `SharedPreferences` (`gugudan_prefs` / `best_time_attack_score`) and shown on the home screen card; when you beat it, the result screen title changes to `New record!`.
- Table practice and random quiz move to the result screen automatically after all 10 questions.

### Table mastery · stars

- Finish all 10 questions with a single table selected and you earn stars for that table based on accuracy: 100% `★★★`, 80% or above `★★☆`, anything else `★☆☆` just for finishing.
- Stars and best accuracy per table are stored as that table's best record in the on-device Room DB (the `table_mastery` table of `gugudan.db`). A later run with lower accuracy never lowers the stars or best accuracy you already earned — only the practice count goes up.
- The `×2`–`×9` chips on the home screen show the stars earned for each table, and below the chips you see the stars collected across all of 2–9 (`N / 24`) with a progress bar.
- The table-practice result screen shows a `Table N mastered` card with this run's accuracy, the best accuracy, whether the best record was beaten, and the star total.
- Practice with several tables selected, the random quiz, the 60-second time attack, and focused wrong-answer practice can't be scored for a single table, so they don't count toward stars.
- Stars are a 2–9 mastery measure, so they are not awarded for practice in the `10–19` extended range. In the extended range the chips show only table names, and the star progress stays at the 2–9 total (`N / 24`).

### Local Hall of Fame

- **A top 10 for each of eight combinations** — Time-attack results are kept separately for the practice range (`2~9` / `10~19`) and answer input (`2×2` / `3×3` / `4×4` / `Keypad`), each with its own top 10 in the on-device Room DB (the `hall_of_fame_entries` table of `gugudan.db`). Records are ordered by score, then accuracy, then max combo, then the earlier achievement time.
- **Nickname on the result screen** — A time attack that ends above 0 points shows a `Hall of Fame entry` card on the result screen. Enter a nickname (up to 12 characters) and press `Register` to see the rank; the last nickname is stored in `SharedPreferences` (`gugudan_prefs` / `hall_of_fame_nickname`) and filled in next time. A round can be registered once, and a score outside the top 10 is answered with that fact only.
- **Hall of Fame screen** — The `Hall of Fame` card on the home screen opens a screen where the tabs at the top switch between the `60-second time attack` and `fastest 10 questions` boards, and the `2~9`/`10~19` and `2×2`/`3×3`/`4×4`/`Keypad` filters switch the top 10. Each time-attack row shows the rank, nickname, score, accuracy, max combo, and the achievement date in the device locale, with an empty-state card when nothing is recorded.
- **Clearing records** — `Clear all records` at the bottom asks for confirmation and then clears only the top 10 of the selected board and combination. The wrong-answer notebook and per-table mastery records stay.

### Fastest 10-question ranking

- **Timing a run** — Starting table practice or the random quiz (10 questions) shows the elapsed time at the top of the play screen, ticking every 0.1 seconds. The clock runs from the moment the first question appears to the moment the tenth answer is submitted, so the feedback delay after the last answer is not counted. It uses a monotonic clock (time since boot, `SystemClock.elapsedRealtime()`) so changing the device time never skews a record.
- **Perfect 10/10 only** — To keep fast runs from cutting corners with wrong answers, a time can be registered only when **all 10 questions are answered correctly**. With any miss the result screen still shows the time, with a note that a perfect run is required to register it.
- **Result screen** — A card shows this run's time and mode; after a perfect run you can enter a nickname and save it. A saved time that lands at #1 shows a `New fastest record!` badge, and a time outside the top 10 is answered with that fact only. The nickname is shared with the 60-second time attack (`SharedPreferences` / `hall_of_fame_nickname`).
- **A top 10 for each of eight combinations** — Each practice range (`2~9` / `10~19`) × answer input (`2×2` / `3×3` / `4×4` / `Keypad`) combination keeps its own top 10 in the on-device Room DB (the `speed_ranking_entries` table of `gugudan.db`). Records are ordered by the shortest time, then the earlier achievement time on a tie.
- **Viewed from the Hall of Fame** — Choosing the `fastest 10 questions` tab at the top of the Hall of Fame screen shows that board's top 10 with the rank, nickname, mode (`Table practice`/`Random quiz`), achievement date, and elapsed time.

### Sound · vibration feedback

- A short synthesized sound and a vibration play on every correct answer, miss, combo milestone, and game end or new record. Correct answers rise through two clean notes, misses fall through two low notes, every 5-combo milestone (5, 10, 15…) gets a short arpeggio, finishing a game ends on a falling cadence, and beating a best score or best stars sounds a fanfare.
- The effects are 16-bit WAV files (`res/raw/sfx_*.wav`) synthesized inside the app with no external audio assets and played through `SoundPool` to keep latency low; vibration uses `VibrationEffect` waveforms. If the device has no sound or vibration hardware, or playback fails, the game carries on as usual.
- The speaker and vibration icons next to the home screen title and at the top of the play screen turn **sound** and **vibration** off and on separately. The settings are stored in `SharedPreferences` (`gugudan_prefs` / `feedback_sound_enabled` and `feedback_vibration_enabled`) and survive an app restart; with both off, no sound or vibration plays at all.

### Answer input

- **2×2** — The correct answer and three different distractors appear in a 2×2 grid of four buttons. Distractors are drawn from easily confused values such as the answer ±1, ±2, ±10 and the product of a neighboring table, so you have to calculate rather than guess by eye. In the 10–19 range, four different choices are built the same way even though the answer can reach `361`.
- **3×3** — One correct answer and eight unique wrong answers fill a 3×3 grid of nine buttons, freshly shuffled for every question.
- **4×4** — One correct answer and fifteen unique wrong answers fill a 4×4 grid of sixteen buttons, freshly shuffled for every question, so all sixteen cells change to new numbers after each correct answer.
- **Keypad** — Enter the answer with the digits 0–9, delete (⌫), and the OK button. Up to three digits can be entered (enough for `19 × 19 = 361`), and the digits you entered are graded as they are.
- Across every grid mode the choices never repeat and always contain exactly one correct answer; when the usual distractors run short, nearby positive integers fill the rest.
- On the home screen, choose the answer-input mode for the next game from the 2-column × 2-row `Answer input` buttons (a mini grid icon plus label for the three grid modes, label only for `Keypad`).

### Score · combo

- Each correct answer is worth a base **10 points** plus a combo bonus of **(`combo` − 1) × 2 points**.
- The combo bonus caps at **+10 points** (6 combo and above), so a question is worth at most **20 points**.
- A miss scores nothing and resets the combo to 0. Getting all 10 questions right while keeping the combo going is worth at most **170 points**.
- Correct choices and the feedback banner turn green, wrong ones red; the next question appears after 0.32 seconds for a correct answer and 0.7 seconds for a miss. On a miss the correct answer is shown too.

### Result · wrong-answer review

- The result screen collects **score · correct answers · accuracy · max combo** in a single card. Accuracy is `correct ÷ questions answered`, shown as a percentage.
- The encouragement message changes with accuracy (100%, 80% or above, and everything else).
- Missed questions are listed under `Review these (N)` as `7 × 4 = 28` with `Your answer: 27`, ready for review.
- `Play again` starts a new game with the same settings, and `Back to home` reopens the setup screen.

### Wrong-answer notebook · focused practice

- **Wrong-answer notebook (stored permanently in Room)** — Questions missed in table practice, the random quiz, or the time attack are stored in the on-device Room DB (the `wrong_answers` table of `gugudan.db`), so they survive closing and reopening the app. Missing the same question again updates the accumulated miss count, the most recent answer, and the last-missed time; a question cleared by answering it correctly in review comes back to the list if you miss it again.
- **Home screen badge** — The `Wrong answers` card on the home screen shows how many wrong answers are waiting as `N`, with `N wrong answers collected — solve them again`. With nothing to review it reads `Nothing to review right now`.
- **Wrong-answer notebook screen** — The list is ordered by how often you missed each question, and each entry shows the expression and answer such as `7 × 8 = 56`, `Missed N times`, the most recent answer, and the last-missed date. Each entry can be marked as reviewed, and `Clear all` empties the review list only after a confirmation dialog; the accumulated history stays.
- **Focused wrong-answer practice** — `Start wrong-answer practice` picks up to 10 questions from the notebook, shuffled without duplicates. Answering one correctly removes it from the notebook, and missing it adds to its count again. The answer-input mode you chose stays the same, and when the round ends the `Wrong-answer practice result` screen shows your score and accuracy with paths on to `Wrong answers` or `Practice again`.

## Tech stack

An MVVM app on Kotlin 2.4.21 and Jetpack Compose (Material 3): the game rules live in `domain`, and every record is kept only on the device, in Room 2.8.5 (DB v4) and `SharedPreferences`. The build uses Android Gradle Plugin 9.4.1, Gradle 9.6.0 and JDK 17 with `compileSdk` 37 / `minSdk` 26, and the JVM unit tests are 26 test classes across 25 files (147 `@Test` methods), with four in-memory fake DAOs alongside them.

The full table, covering dependency versions, the DB schema, tests and CI, is in [Architecture & Database › Tech stack](./docs/architecture.en.md#2-tech-stack).

## Project structure

A single `app` module split into `ui` / `domain` / `data` / `model`: pure Kotlin rules in `domain`, Room entities, DAOs and repository implementations in `data`, and Compose screens and the ViewModel in `ui`.

The whole folder layout is in [Architecture & Database › Repository layout](./docs/architecture.en.md#3-repository-layout), and the per-package files and layer rules are in [Package structure](./docs/architecture.en.md#4-package-structure). Working conventions for coding agents are in [AGENTS.md](./AGENTS.md) (in Korean).

## Build and test

Android SDK (platform 37) and JDK 17 are required.

```bash
# unit tests (question generation, duplicate choices, scoring rules, feedback decisions, settings storage, Hall of Fame ranking)
./gradlew testDebugUnitTest

# debug APK → app/build/outputs/apk/debug/
./gradlew assembleDebug

# release APK → app/build/outputs/apk/release/
./gradlew assembleRelease
```

The release build is signed only when all four environment variables below are present. Without them an unsigned APK is produced.

```bash
export ANDROID_KEYSTORE_PATH=/path/to/release.jks
export ANDROID_KEYSTORE_PASSWORD=********
export ANDROID_KEY_ALIAS=********
export ANDROID_KEY_PASSWORD=********
./gradlew assembleRelease
```

The version can be set with `-PversionCode` and `-PversionName`. Without them the build uses the current app version, `versionCode 13` and `versionName v0.12.0`.

```bash
./gradlew assembleRelease -PversionCode=12 -PversionName=v0.11.0
```

## Publishing a release

Release tags, dates, and highlights so far are collected in the [Release History](./docs/release-history.en.md).

Pushing a SemVer tag in the `v*` form runs the `.github/workflows/gugudan-release-apk.yml` workflow.

```bash
git tag v0.12.0
git push origin v0.12.0
```

1. It sets up JDK 17 and the Android SDK (platform 37) and recreates the keystore by decoding the `KEYSTORE_BASE64` secret.
2. It runs `./gradlew testDebugUnitTest assembleRelease`, using the tag name without `v` as `versionName` (`v0.12.0` → `versionName 0.12.0`).
3. It verifies the APK signature with `apksigner`, uploads `app-release.apk` as an artifact, and creates a GitHub Release under the tag name with the APK and auto-generated release notes attached.

To run the workflow by hand, put a tag in the `release_tag` input and it goes through the same steps to create a Release; leave it empty and only the APK artifact is uploaded. The secrets it needs are `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD`.

## License

This project is licensed under the [GNU General Public License v3.0](./LICENSE).
