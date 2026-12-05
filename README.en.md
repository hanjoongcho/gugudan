[한국어](README.md) | **English** | [Wiki](https://github.com/hanjoongcho/gugudan/wiki/Home-en)

# Gugudan Game (Multiplication Tables)

[![GitHub Release](https://img.shields.io/github/v/release/hanjoongcho/gugudan?sort=semver&label=release)](https://github.com/hanjoongcho/gugudan/releases)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](./LICENSE)
[![Wiki](https://img.shields.io/badge/docs-wiki-blue)](https://github.com/hanjoongcho/gugudan/wiki/Home-en)

An offline Android multiplication-table game built with Jetpack Compose, for practicing the 2–9 times tables and, in the challenge range, the 10–19 tables. It offers three game modes (table practice, random quiz, and a 60-second time attack) and two ways to answer (four choices or a number pad), and shows your score, combo, accuracy, and the times table on a single screen. Correct answers, misses, combo milestones, and new records each play a short sound and vibration, and sound and vibration can be turned off separately on the home and play screens. Missed questions are saved to a wrong-answer notebook and can be solved again in focused practice, and 60-second time-attack results can be registered under a nickname in the on-device Hall of Fame to compete for a top 10 within each practice range and answer-input combination. Finishing table practice or the random quiz with all 10 answers correct also times the run and records it on the fastest-time top 10 of the same Hall of Fame. Every screen is available in Korean and English and follows the device language.

## Documentation

More detail on usage, rules, and internals lives in the [wiki](https://github.com/hanjoongcho/gugudan/wiki/Home-en). This README introduces the app and covers installation and building; the wiki goes deeper into the rules and the implementation.

| Page | What it covers |
| --- | --- |
| [Game Guide](https://github.com/hanjoongcho/gugudan/wiki/Game-Guide) | Practice ranges, answer input, game modes, the times table, screen-by-screen usage, the wrong-answer notebook, sound and vibration settings |
| [Scoring, Stars & Ranking](https://github.com/hanjoongcho/gugudan/wiki/Scoring-Stars-and-Ranking) | Score and combo formula, table-mastery star criteria, the 60-second time-attack Hall of Fame, and the fastest 10-question ranking rules |
| [Architecture & Database](https://github.com/hanjoongcho/gugudan/wiki/Architecture-and-Database) | Package structure and layer rules, manual DI, Room DB v1→v4 tables and migrations, test strategy, build and CI |
| [Release History](https://github.com/hanjoongcho/gugudan/wiki/Release-History) | Release tags, dates, and highlights |

## Download

[![Download APK](https://img.shields.io/badge/Download-APK-FF6B35)](https://github.com/hanjoongcho/gugudan/releases)

- The latest APK is on [GitHub Releases](https://github.com/hanjoongcho/gugudan/releases/latest). The latest release is [v0.9.0](https://github.com/hanjoongcho/gugudan/releases/tag/v0.9.0) and the first release is [v0.0.1](https://github.com/hanjoongcho/gugudan/releases/tag/v0.0.1); every release ships an `app-release.apk` file.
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

What follows is a feature summary. Screen-by-screen usage is in the [Game Guide](https://github.com/hanjoongcho/gugudan/wiki/Game-Guide), and the scoring, star, and ranking rules are in [Scoring, Stars & Ranking](https://github.com/hanjoongcho/gugudan/wiki/Scoring-Stars-and-Ranking).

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

- **A top 10 for each of four combinations** — Time-attack results are kept separately for the practice range (`2~9` / `10~19`) and answer input (`4 choices` / `number pad`), each with its own top 10 in the on-device Room DB (the `hall_of_fame_entries` table of `gugudan.db`). Records are ordered by score, then accuracy, then max combo, then the earlier achievement time.
- **Nickname on the result screen** — A time attack that ends above 0 points shows a `Hall of Fame entry` card on the result screen. Enter a nickname (up to 12 characters) and press `Register` to see the rank; the last nickname is stored in `SharedPreferences` (`gugudan_prefs` / `hall_of_fame_nickname`) and filled in next time. A round can be registered once, and a score outside the top 10 is answered with that fact only.
- **Hall of Fame screen** — The `Hall of Fame` card on the home screen opens a screen where the tabs at the top switch between the `60-second time attack` and `fastest 10 questions` boards, and the `2~9`/`10~19` and `4 choices`/`number pad` filters switch the top 10. Each time-attack row shows the rank, nickname, score, accuracy, max combo, and the achievement date in the device locale, with an empty-state card when nothing is recorded.
- **Clearing records** — `Clear all records` at the bottom asks for confirmation and then clears only the top 10 of the selected board and combination. The wrong-answer notebook and per-table mastery records stay.

### Fastest 10-question ranking

- **Timing a run** — Starting table practice or the random quiz (10 questions) shows the elapsed time at the top of the play screen, ticking every 0.1 seconds. The clock runs from the moment the first question appears to the moment the tenth answer is submitted, so the feedback delay after the last answer is not counted. It uses a monotonic clock (time since boot, `SystemClock.elapsedRealtime()`) so changing the device time never skews a record.
- **Perfect 10/10 only** — To keep fast runs from cutting corners with wrong answers, a time can be registered only when **all 10 questions are answered correctly**. With any miss the result screen still shows the time, with a note that a perfect run is required to register it.
- **Result screen** — A card shows this run's time and mode; after a perfect run you can enter a nickname and save it. A saved time that lands at #1 shows a `New fastest record!` badge, and a time outside the top 10 is answered with that fact only. The nickname is shared with the 60-second time attack (`SharedPreferences` / `hall_of_fame_nickname`).
- **A top 10 for each of four combinations** — Each practice range (`2~9` / `10~19`) × answer input (`4 choices` / `number pad`) combination keeps its own top 10 in the on-device Room DB (the `speed_ranking_entries` table of `gugudan.db`). Records are ordered by the shortest time, then the earlier achievement time on a tie.
- **Viewed from the Hall of Fame** — Choosing the `fastest 10 questions` tab at the top of the Hall of Fame screen shows that board's top 10 with the rank, nickname, mode (`Table practice`/`Random quiz`), achievement date, and elapsed time.

### Sound · vibration feedback

- A short synthesized sound and a vibration play on every correct answer, miss, combo milestone, and game end or new record. Correct answers rise through two clean notes, misses fall through two low notes, every 5-combo milestone (5, 10, 15…) gets a short arpeggio, finishing a game ends on a falling cadence, and beating a best score or best stars sounds a fanfare.
- The effects are 16-bit WAV files (`res/raw/sfx_*.wav`) synthesized inside the app with no external audio assets and played through `SoundPool` to keep latency low; vibration uses `VibrationEffect` waveforms. If the device has no sound or vibration hardware, or playback fails, the game carries on as usual.
- The speaker and vibration icons next to the home screen title and at the top of the play screen turn **sound** and **vibration** off and on separately. The settings are stored in `SharedPreferences` (`gugudan_prefs` / `feedback_sound_enabled` and `feedback_vibration_enabled`) and survive an app restart; with both off, no sound or vibration plays at all.

### Answer input

- **Four choices** — The correct answer and three different distractors appear in a 2×2 grid of buttons. Distractors are drawn from easily confused values such as the answer ±1, ±2, ±10 and the product of a neighboring table, so you have to calculate rather than guess by eye. In the 10–19 range, four different choices are built the same way even though the answer can reach `361`.
- **Number pad** — Enter the answer with the digits 0–9, delete (⌫), and the OK button. Up to three digits can be entered (enough for `19 × 19 = 361`), and the digits you entered are graded as they are.
- On the home screen, choose the answer-input mode for the next game from the split button.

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
- **Focused wrong-answer practice** — `Start wrong-answer practice` picks up to 10 questions from the notebook, shuffled without duplicates. Answering one correctly removes it from the notebook, and missing it adds to its count again. The four-choice or number-pad mode you chose stays the same, and when the round ends the `Wrong-answer practice result` screen shows your score and accuracy with paths on to `Wrong answers` or `Practice again`.

## Tech stack

| Area | Details |
| --- | --- |
| Language | Kotlin 2.4.21 |
| UI | Jetpack Compose (Compose BOM 2026.09.00), Material 3 1.4.0, material-icons-extended 1.7.8 |
| Architecture | MVVM — one-way state management built on `AndroidViewModel` + `StateFlow`; game rules live in `GugudanEngine` and the notebook and review rules in `WrongAnswerReview` |
| Build | Android Gradle Plugin 9.4.1, Gradle 9.6.0, JDK 17 |
| SDK | `compileSdk` 37 / `targetSdk` 37 / `minSdk` 26 |
| Package | `me.blog.korn123.gugudan` |
| Data | Room 2.8.5 (`room-runtime`, `room-ktx`, `room-compiler`) + KSP 2.3.15 — keeps the wrong-answer notebook, per-table mastery, Hall of Fame, and fastest-time records permanently in `gugudan.db` and exports the schema to `app/schemas` (current DB version 4, `MIGRATION_1_2`, `MIGRATION_2_3` and `MIGRATION_3_4`). |
| Feedback | `SoundPool` (synthesized WAV in `res/raw/sfx_*.wav`) + `VibrationEffect`, with settings in `SharedPreferences` |
| Tests | JUnit 4.13.2, Robolectric 4.18.1, `androidx.test:core` 1.7.0 — all under `app/src/test` (JVM), 24 test classes and 4 fake DAOs with 137 `@Test` methods |
| Localization | Screen text is split 1:1 between `res/values/strings.xml` (Korean) and `res/values-en/strings.xml` (English) and referenced through Compose `stringResource()` and `pluralStringResource()`. |
| CI | GitHub Actions — runs the tests, builds a signed APK, and publishes the Release on a `v*` tag push |
| License | GPL-3.0 |

## Project structure

Below is a folder summary. Per-package roles, layer rules, and the DB tables and migrations are in [Architecture & Database](https://github.com/hanjoongcho/gugudan/wiki/Architecture-and-Database).

```text
gugudan/
├── app/
│   ├── build.gradle.kts                     # app module setup (SDK, release signing, version, dependencies)
│   ├── schemas/
│   │   └── me.blog.korn123.gugudan.data.local.GugudanDatabase/
│   │       ├── 1.json                       # exported Room schema (migration history)
│   │       ├── 2.json                       # version that adds the per-table mastery table
│   │       ├── 3.json                       # version that adds the Hall of Fame table
│   │       └── 4.json                       # version that adds the fastest-time ranking table
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/me/blog/korn123/gugudan/
│       │   │   ├── GugudanApplication.kt     # manual DI entry point (creates the Room DB, wrong-answer, table-mastery and feedback repositories and players)
│       │   │   ├── MainActivity.kt           # Compose entry point, ViewModel wiring
│       │   │   ├── data/
│       │   │   │   ├── WrongAnswerRepository.kt  # save misses, clear on review, clear all
│       │   │   │   ├── TableMasteryRepository.kt # per-table best stars and accuracy
│       │   │   │   ├── HallOfFameRepository.kt   # time-attack submit, top-10 read and clear
│       │   │   │   ├── HallOfFameNicknameRepository.kt # last nickname storage (SharedPreferences)
│       │   │   │   ├── SpeedRankingRepository.kt # fastest-time submit, top-10 read and clear
│       │   │   │   ├── SystemElapsedTimeSource.kt # monotonic clock based on time since boot
│       │   │   │   ├── feedback/
│       │   │   │   │   ├── FeedbackPlayer.kt     # plays sound and vibration through SoundPool and VibrationEffect
│       │   │   │   │   └── FeedbackSettingsRepository.kt # stores the sound and vibration settings (SharedPreferences)
│       │   │   │   └── local/
│       │   │   │       ├── GugudanDatabase.kt    # Room DB (version 4, 1→2, 2→3 and 3→4 migrations)
│       │   │   │       ├── WrongAnswerDao.kt     # wrong-answer notebook SQL queries
│       │   │   │       ├── WrongAnswerEntity.kt  # wrong-answer entity (composite key left·right)
│       │   │   │       ├── TableMasteryDao.kt    # per-table mastery SQL queries
│       │   │   │       ├── TableMasteryEntity.kt # per-table mastery entity (key dan)
│       │   │   │       ├── HallOfFameDao.kt      # Hall of Fame ranking queries and top-10 trimming
│       │   │   │       ├── HallOfFameEntryEntity.kt # Hall of Fame record entity (auto-increment id)
│       │   │   │       ├── SpeedRankingDao.kt    # fastest-time ranking queries and top-10 trimming
│       │   │   │       └── SpeedRankingEntryEntity.kt # fastest-time record entity (auto-increment id)
│       │   │   ├── domain/
│       │   │   │   ├── GugudanEngine.kt      # question and choice generation, scoring rules
│       │   │   │   ├── FeedbackRules.kt      # decides correct, miss, combo and new-record feedback
│       │   │   │   ├── TableMasteryRules.kt  # star thresholds and best-record update rules
│       │   │   │   ├── HallOfFameRules.kt    # Hall of Fame ranking order, top-10 cutoff, nickname rules
│       │   │   │   ├── SpeedRankingRules.kt  # perfect-run condition, time formatting, ranking and top-10 rules
│       │   │   │   ├── SpeedStopwatch.kt     # elapsed-time measurement on a monotonic clock (ElapsedTimeSource)
│       │   │   │   └── WrongAnswerReview.kt  # review question composition rules (deduplicated, up to 10)
│       │   │   ├── model/
│       │   │   │   ├── GugudanModels.kt      # game mode, input mode, screens, UI state
│       │   │   │   ├── FeedbackSettings.kt   # feedback kinds, sound/vibration settings, playback plan model
│       │   │   │   ├── TableMastery.kt       # per-table best stars and accuracy model
│       │   │   │   ├── HallOfFame.kt         # Hall of Fame record, board, and submission models
│       │   │   │   ├── SpeedRanking.kt       # fastest-time record, board, and submission models
│       │   │   │   └── WrongAnswerSummary.kt # summary model for the notebook screen
│       │   │   └── ui/
│       │   │       ├── GugudanApp.kt         # home / times table / wrong answers / Hall of Fame / play / result screens
│       │   │       ├── GugudanViewModel.kt   # game flow, timer, best score, notebook and Hall of Fame wiring
│       │   │       └── theme/Theme.kt        # colours and Material 3 theme
│       │   └── res/                          # screen text (Korean/English), icons, theme, sound effects (raw/sfx_*.wav)
│       └── test/java/me/blog/korn123/gugudan/
│           ├── FakeHallOfFameDao.kt          # fake DAO for Hall of Fame tests
│           ├── FakeSpeedRankingDao.kt        # fake DAO for fastest-time ranking tests
│           ├── FakeTableMasteryDao.kt        # fake DAO for per-table mastery tests
│           ├── FakeWrongAnswerDao.kt         # fake DAO for DAO tests
│           ├── FeedbackRulesTest.kt          # correct, miss, combo and new-record feedback tests
│           ├── FeedbackSettingsRepositoryTest.kt # sound and vibration setting storage tests
│           ├── GugudanDatabaseMigrationTest.kt # version 1→2, 2→3 and 3→4 migration tests
│           ├── GugudanEngineTest.kt          # question generation and scoring unit tests
│           ├── HallOfFameNicknameRepositoryTest.kt # last nickname storage and normalization tests
│           ├── HallOfFameRepositoryTest.kt   # Hall of Fame submit, top-10 retention and board separation tests
│           ├── HallOfFameRoomTest.kt         # Hall of Fame persistence on Robolectric
│           ├── HallOfFameRulesTest.kt        # ranking order, top-10 cutoff and nickname rule tests
│           ├── HallOfFameSessionTest.kt      # Hall of Fame registration eligibility and accuracy tests
│           ├── MultiplicationTableTest.kt    # times table data tests
│           ├── SpeedRankingRepositoryTest.kt # fastest-time submit, top-10 retention and board separation tests
│           ├── SpeedRankingRoomTest.kt       # fastest-time persistence on Robolectric
│           ├── SpeedRankingRulesTest.kt      # time formatting, 10/10 condition, ordering and top-10 tests
│           ├── SpeedRankingSessionTest.kt    # timing and registration-eligibility state tests
│           ├── SpeedStopwatchTest.kt         # monotonic elapsed-time measurement tests
│           ├── TableMasteryRepositoryTest.kt # best-record update and mapping tests
│           ├── TableMasteryRoomTest.kt       # per-table mastery persistence on Robolectric
│           ├── TableMasteryRulesTest.kt      # star thresholds and no-regression rule tests
│           ├── TableMasterySessionTest.kt    # table-practice completion test
│           ├── TableScopeTest.kt             # practice range switching and 3-digit keypad tests
│           ├── WrongAnswerDaoTest.kt         # miss counting, reactivation, review clearing and ordering tests
│           ├── WrongAnswerRepositoryTest.kt  # entity→summary mapping tests
│           ├── WrongAnswerReviewTest.kt      # review question composition and session switching tests
│           └── WrongAnswerRoomTest.kt        # real Room DB persistence on Robolectric
├── docs/images/                              # README screenshots (home, wrong answers, play, result, Hall of Fame; Korean/English)
├── gradle/
│   ├── libs.versions.toml                    # dependency version catalog
│   └── wrapper/gradle-wrapper.properties
├── .github/workflows/gugudan-release-apk.yml # release APK build and publish workflow
├── AGENTS.md                                 # working conventions for AI coding agents
├── README.md                                 # README (Korean)
├── README.en.md                              # README (English)
├── LICENSE                                   # GPL-3.0
├── build.gradle.kts
├── settings.gradle.kts
└── gradlew / gradlew.bat
```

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

The version can be set with `-PversionCode` and `-PversionName`. Without them the build uses the current app version, `versionCode 10` and `versionName v0.9.0`.

```bash
./gradlew assembleRelease -PversionCode=8 -PversionName=v0.7.0
```

## Publishing a release

Release tags, dates, and highlights so far are collected in the [Release History](https://github.com/hanjoongcho/gugudan/wiki/Release-History).

Pushing a SemVer tag in the `v*` form runs the `.github/workflows/gugudan-release-apk.yml` workflow.

```bash
git tag v0.9.0
git push origin v0.9.0
```

1. It sets up JDK 17 and the Android SDK (platform 37) and recreates the keystore by decoding the `KEYSTORE_BASE64` secret.
2. It runs `./gradlew testDebugUnitTest assembleRelease`, using the tag name without `v` as `versionName` (`v0.9.0` → `versionName 0.9.0`).
3. It verifies the APK signature with `apksigner`, uploads `app-release.apk` as an artifact, and creates a GitHub Release under the tag name with the APK and auto-generated release notes attached.

To run the workflow by hand, put a tag in the `release_tag` input and it goes through the same steps to create a Release; leave it empty and only the APK artifact is uploaded. The secrets it needs are `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD`.

## License

This project is licensed under the [GNU General Public License v3.0](./LICENSE).
